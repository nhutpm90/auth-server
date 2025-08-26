package com.ilogic.microservices.auth.service.pricing;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import com.ilogic.microservices.auth.model.order.ParcelDimension;
import com.ilogic.microservices.auth.model.pricing.MileType;
import com.ilogic.microservices.auth.model.pricing.SeoPricingRule;
import com.ilogic.microservices.auth.model.route.AreaCode;
import com.ilogic.microservices.auth.model.wrapper.HubLocationWrapper;
import com.ilogic.microservices.auth.service.AreaCodeService;
import com.ilogic.microservices.auth.service.DistrictService;
import com.ilogic.microservices.auth.service.HubService;
import com.ilogic.microservices.auth.service.route.RouteService;
import com.ilogic.microservices.auth.util.AuthConstant;
import com.ilogic.microservices.model.location.WardLevel;

@Service
public class SEOPricingService {
	// The logger
	private static Logger logger = LoggerFactory
			.getLogger(SEOPricingService.class);

	@Autowired
	private PricingRuleService pricingRuleService;

	@Autowired
	private DistrictService districtService;

	private Map<String, SeoPricingRule> pricingMap = new HashMap<String, SeoPricingRule>();
	
	@Autowired
	private HubService hubService;
	
	@Autowired
	private AreaCodeService areaService;
	
	@Autowired
	private RouteService routeService;
	
	private String getKey(String source, String destination, 
			ParcelDimension size, MileType mileType){
		return source + "_" + destination + "_" 
			+ size.name() + "_" + mileType.name();
	}
	
	private String getKey(MileType mileType, WardLevel wardLevel, ParcelDimension size){
		return size.name() + "_" + mileType.name() + "_" + wardLevel.name();
	}
	
	public int loadPricingRule(String templateName, ParcelDimension size){		
		List<SeoPricingRule> lst = pricingRuleService.findSEOPricingRules(templateName, size);
		int count = (lst != null) ? lst.size() : 0;
		if (count > 0) {
			for (SeoPricingRule r : lst) {
				String k = "";
				if (MileType.MIDDLE_MILE.equals(r.getMileType())) {
					k = this.getKey(r.getSource(), r.getDestination(), r.getParcelSize(), r.getMileType());
				} else {
					k = this.getKey(r.getMileType(), r.getWardLevel(), r.getParcelSize());
				}
				logger.info("Put SEO key '{}' - rule id {}", k, r.getId());
				this.pricingMap.put(k, r);
			}
		}		
		logger.info("Load SEO pricing rules of size {} - #rules {}", size, count);
		return count;
	}
	
	// Applied for first mile or last mile
	public Long calculateDriverEarning(){
		// TODO: Waiting for confirmation from BD
		return new Long(0);
	}
	
	private SeoPricingRule getMatchingRule(MileType mileType, ParcelDimension size,
			String pickupDistrict, String pickupProvince, 
			String dropOffDistrict, String dropOffProvince) {
		String k = "";
		WardLevel wl = WardLevel.INTRACITY;
		switch (mileType) {
		case FIRST_MILE:			
			wl = districtService.getWardLevel(pickupProvince, pickupDistrict);
			k = this.getKey(mileType, wl, size);
			break;
		case MIDDLE_MILE:	
			// Same province
			if (!StringUtils.isEmpty(pickupProvince)
				&& !StringUtils.isEmpty(dropOffProvince) 
				&& (pickupProvince.equalsIgnoreCase(dropOffProvince))) {
				k = this.getKey(pickupProvince, dropOffProvince, size, mileType);
			} 
			// No rule on same sepcific province
			if (StringUtils.isEmpty(k)) {
				AreaCode pickupArea = areaService.findMatchingProvince(pickupProvince);
				AreaCode dropOffArea = areaService.findMatchingProvince(dropOffProvince);
				if ((pickupArea != null) && (dropOffArea != null)) {
					// Same main region
					if (pickupArea.getMainZone().equals(dropOffArea.getMainZone())) {
						k = this.getKey(pickupArea.getMainZone(), dropOffArea.getMainZone(), size, mileType);
					} else if (pickupArea.interchange() && dropOffArea.interchange()) {
						// Interchange provinces
						k = this.getKey(pickupArea.getAreaName(), dropOffArea.getAreaName(), size, mileType);
					} else {
						// Different region
						k = this.getKey(pickupArea.getMainZone(), dropOffArea.getMainZone(), size, mileType);
					}
				}
			}
			break;
		case LAST_MILE:
			wl = districtService.getWardLevel(dropOffProvince, dropOffDistrict);			
			k = this.getKey(mileType, wl, size);
			break;
		default:
			break;
		}
		logger.info("SEO pricing rule key '{}'", k);
		return this.pricingMap.get(k);	
	}
	
	// Only apply for FIRST MILE & LAST MILE
	private Double getFirstLastMileShippingFee(SeoPricingRule rule) {
		return rule.getBasePrice() * rule.getFactor();
	}
	
	private List<Object> getMileShippingFee(
			MileType mileType,
			ParcelDimension size,
			Long D, Long R, Long C,
			String pickupHubCode, Double pickupLat, Double pickupLng, 
			String pickupProvince, String pickupDistrict,
			String dropOffHubCode, Double dropOffLat, Double dropOffLng, 
			String dropOffProvince, String dropOffDistrict) {
		SeoPricingRule r = this.getMatchingRule(mileType, size, pickupDistrict, pickupProvince, dropOffDistrict, dropOffProvince);
        if (r == null) {
			// Not found matching SEO pricing rule 
			logger.info("{} Not found matching SEO pricing rule *** source {} - {} *** destination {} - {} *** parcel size {}",
					mileType, pickupDistrict, pickupProvince, dropOffDistrict, dropOffProvince, size);
			return null;
		}
		
		List<Object> seoPricing = new ArrayList<Object>();
		Double shippingFee = new Double(0);	
		Double distance = new Double(0);	
		switch (mileType) {
			case FIRST_MILE:
				shippingFee = this.getFirstLastMileShippingFee(r);	
				// Find nearest sorting
				List<HubLocationWrapper> fsl = hubService.nearbySorting(pickupProvince, pickupLat, pickupLng, 1);
				if ((fsl != null) && (fsl.size() > 0)) {
					HubLocationWrapper sorting = fsl.get(0);
					distance = sorting.getDistance();									
					logger.info("FIRST_MILE - Found nearby sorting - shippingFee {} - pickupLat {} - pickupLng {} - distance {} - factor {}",
							shippingFee, pickupLat, pickupLng, distance, r.getFactor());
				} else { // Nearest zone hub 	
					List<HubLocationWrapper> zhl = hubService.nearbyZoneHub(pickupProvince, pickupDistrict, pickupLat, pickupLng, 1);
					if ((zhl != null) && (zhl.size() > 0)) {
						HubLocationWrapper zoneHub = zhl.get(0);
						distance = zoneHub.getDistance();
						logger.info("FIRST_MILE - Found nearby zone hub - shippingFee {} - pickupLat {} - pickupLng {} - distance {} - factor {}",
								shippingFee, pickupLat, pickupLng, distance, r.getFactor());
					} 
				}				
				break;
			case LAST_MILE:
				List<HubLocationWrapper> zhl = hubService.nearbyZoneHub(
						dropOffProvince, dropOffDistrict, dropOffLat, dropOffLng, 1);
				HubLocationWrapper zoneHub = null;
				if ((zhl != null) && (zhl.size() > 0)) {
					zoneHub = zhl.get(0);
				}				
				List<HubLocationWrapper> lsl = hubService.nearbySorting(dropOffProvince, dropOffLat, dropOffLng, 1);
				if ((lsl != null) && (lsl.size() > 0)) {
					HubLocationWrapper sorting = lsl.get(0);
					distance = sorting.getDistance();
					logger.info("LAST_MILE - Found nearby sorting {} distance {}", 
							sorting.getName(), distance);
					if (zoneHub != null) {
						seoPricing.add(AuthConstant.IS_ZONE_HUB);
						seoPricing.add(zoneHub);
						logger.info("LAST_MILE - Found nearby ZONE hub {}", zoneHub.getName());
					} else {
						seoPricing.add(AuthConstant.IS_SORTING);
					}
				} else if (zoneHub != null) {
					distance = zoneHub.getDistance();
					seoPricing.add(AuthConstant.IS_ZONE_HUB);
					seoPricing.add(zoneHub);
					logger.info("LAST_MILE - Found nearby zone hub {} distance {}", 
							zoneHub.getName(), distance);
				} else {
					seoPricing.add(AuthConstant.IS_BUS);
				}
				shippingFee = this.getFirstLastMileShippingFee(r);				
				logger.info("LAST_MILE - shippingFee {} - dropOffLat {} - dropOffLng {} - distance {} - factor {}",
						shippingFee, dropOffLat, dropOffLng, distance, r.getFactor());
				break;
			default: // Middle mile
				Double basePrice = new Double(r.getBasePrice());
				if (ParcelDimension.BULKY.equals(size)) {
					Double W = new Double(D * R * C) / 6000;
					basePrice = basePrice + (W - 1) * r.getPricePerKg();
				}
				shippingFee = basePrice * r.getFactor();
				logger.info("{} - shippingFee {} - pickup province {} - dropOff province {} - basePrice {} - pricePerkg {} - factor {}",
						mileType, shippingFee, pickupProvince, dropOffProvince, 
						r.getBasePrice(), r.getPricePerKg(), r.getFactor());
				break;
		}
		
		// Wrap shipping fee & distance		
		seoPricing.add(shippingFee);
		seoPricing.add(distance);
		return seoPricing;
	}

	/**
	 * 
	 * @param distance
	 * @param size
	 * @param D
	 * @param R
	 * @param C
	 * @param pickupHubCode
	 * @param pickupLat
	 * @param pickupLng
	 * @param pickupProvince
	 * @param dropOffHubCode
	 * @param dropOffLat
	 * @param dropOffLng
	 * @param dropOffProvince
	 * @return  & distance of last mile
	 */
	public Map<MileType, List<Object>> getShippingFee(
			String templateName,
			ParcelDimension size,
			Long D, Long R, Long C,
			String pickupHubCode, Double pickupLat, Double pickupLng, String pickupProvince, String pickupDistrict,
			String dropOffHubCode, Double dropOffLat, Double dropOffLng, String dropOffProvince, String dropOffDistrict) {
		// Load on-demand rules
		this.loadPricingRule(templateName, size);
		List<Object> fsf = this.getMileShippingFee(MileType.FIRST_MILE, size, D, R, C,
				pickupHubCode, pickupLat, pickupLng, pickupProvince, pickupDistrict,
				dropOffHubCode, dropOffLat, dropOffLng, dropOffProvince, dropOffDistrict);
		List<Object> msf = this.getMileShippingFee(MileType.MIDDLE_MILE, size, D, R, C,
				pickupHubCode, pickupLat, pickupLng, pickupProvince, pickupDistrict,
				dropOffHubCode, dropOffLat, dropOffLng, dropOffProvince, dropOffDistrict);
		List<Object> lsf = this.getMileShippingFee(MileType.LAST_MILE, size, D, R, C,
				pickupHubCode, pickupLat, pickupLng, pickupProvince, pickupDistrict,
				dropOffHubCode, dropOffLat, dropOffLng, dropOffProvince, dropOffDistrict);
		if ((fsf != null) && (msf != null) && (lsf != null)){
			Map<MileType, List<Object>> seoPricing = new HashMap<MileType, List<Object>>();
			seoPricing.put(MileType.FIRST_MILE, fsf);
			seoPricing.put(MileType.MIDDLE_MILE, msf);
			seoPricing.put(MileType.LAST_MILE, lsf);
			return seoPricing;
		}
		return null;
	}
}