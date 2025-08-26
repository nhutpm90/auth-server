package com.ilogic.microservices.auth.service.pricing;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.ilogic.microservices.auth.model.District;
import com.ilogic.microservices.auth.model.order.ParcelDimension;
import com.ilogic.microservices.auth.model.pricing.EoPricingRule;
import com.ilogic.microservices.auth.model.pricing.MileType;
import com.ilogic.microservices.auth.model.pricing.SpecialPricingRule;
import com.ilogic.microservices.auth.model.route.Route;
import com.ilogic.microservices.auth.model.wrapper.HubLocationWrapper;
import com.ilogic.microservices.auth.repo.DistrictRepo;
import com.ilogic.microservices.auth.service.HubService;
import com.ilogic.microservices.auth.service.route.RouteService;
import com.ilogic.microservices.auth.util.AuthConstant;
import com.ilogic.microservices.auth.util.MathUtil;
import com.ilogic.microservices.auth.util.StringUtil;
import com.ilogic.microservices.model.location.WardLevel;

@Service
public class EOPricingService {
	// The logger
	private static Logger logger = LoggerFactory
			.getLogger(EOPricingService.class);

	@Autowired
	private PricingRuleService pricingRuleService;

	@Autowired
	private DistrictRepo wardCodeRepo;

	private Map<String, EoPricingRule> pricingMap = new HashMap<String, EoPricingRule>();
	
	@Autowired
	private HubService hubService;
	
	@Autowired
	private RouteService routeService;
	
	private String getKey(String source, String destination, 
			ParcelDimension size, MileType mileType){
		return source + "_" + destination + "_" 
			+ size.name() + "_" + mileType.name();
	}
	
	private String getKey(String source, String destination, 
			ParcelDimension size, MileType mileType, WardLevel wardLevel){
		return source + "_" + destination + "_" 
			+ size.name() + "_" + mileType.name() + "_" + wardLevel.name();
	}
	
	public int loadPricingRule(String templateName,
			String source, String destination, ParcelDimension size){	
		templateName = StringUtil.pricingTemplate(templateName);
		List<EoPricingRule> lst = pricingRuleService
				.findEOPricingRules(templateName, source, destination, size);
		int count = (lst != null) ? lst.size() : 0;
		if (count > 0) {
			for (EoPricingRule r : lst) {
				String k = "";
				if (MileType.MIDDLE_MILE.equals(r.getMileType())) {
					k = getKey(source, destination, size, r.getMileType());
				} else {
					k = getKey(source, destination, size, r.getMileType(), r.getWardLevel());
				}
				logger.info("Put EO key '{}' - rule id {}", k, r.getId());
				this.pricingMap.put(k, r);
			}
		}		
		logger.info("Load EO pricing rules of source {} - destination {} - size {} - #rules {}", 
				source, destination, size, count);
		return count;
	}
	
	public Long calculateDriverEarning(MileType mileType, ParcelDimension size,
			String pickupLevel2, String pickupLevel1, 
			String dropOffLevel2, String dropOffLevel1,
			Double distance){
		// TODO: Waiting for confirmation from BD
		return this.calculateDriverEarning(new Double(0));
	}
	
	private Long calculateDriverEarning(Double fee){
		// TODO: Waiting for confirmation from BD
		Long driverEarning = pricingRuleService.applySpecialRule(fee.longValue(), AuthConstant.DRIVER_EARNING);
		List<SpecialPricingRule> rl = pricingRuleService.getSpecialRules(AuthConstant.ROUND_UP_DRIVER_EARNING);
		if ((rl != null) && (rl.size() > 0)) {
			Long roundUpVal = rl.get(0).getRuleValue();
			driverEarning = MathUtil.roundUp(driverEarning, roundUpVal);
		}
		return driverEarning;
	}
	
	private District retrieveMatchingWard(String province, String ward){
		List<District> lst = wardCodeRepo.findActiveDistrictByProvinceAndDistrict(province, ward);
		if ((lst == null) || (lst.size() == 0)) {
			logger.warn("No matching ward {} at province {}", ward, province);
			return null;
		}
		if (lst.size() > 1) {
			logger.warn("Found #{} matching ward {} at province {}", lst.size(), ward, province);
		}
		return lst.get(0);
	}
	
	private WardLevel getWardLevel(String province, String ward){
		District w = this.retrieveMatchingWard(province, ward);
		if (w == null){
			return WardLevel.SUBURB_1;
		}
		logger.info("Ward level of {}-{} is {}", ward, province, w.getWardLevel());
		return w.getWardLevel();
	}
	
	private EoPricingRule getMatchingRule(MileType mileType, ParcelDimension size,
			String pickupLevel2, String pickupLevel1, 
			String dropOffLevel2, String dropOffLevel1) {
		String k = "";
		WardLevel wl = WardLevel.INTRACITY;
		switch (mileType) {
		case FIRST_MILE:			
			wl = getWardLevel(pickupLevel1, pickupLevel2);
			k = this.getKey(pickupLevel1, dropOffLevel1, size, mileType, wl);
			break;
		case MIDDLE_MILE:			
			k = this.getKey(pickupLevel1, dropOffLevel1, size, mileType);
			break;
		case LAST_MILE:
			wl = getWardLevel(pickupLevel1, pickupLevel2);			
			k = this.getKey(pickupLevel1, dropOffLevel1, size, mileType, wl);
			break;
		default:
			break;
		}
		logger.info("Calculate EO shipping fee with key '{}'", k);
		return this.pricingMap.get(k);	
	}
	
	// Only apply for FIRST MILE & LAST MILE
	private Double calculateShippingFee(EoPricingRule rule) {
		return rule.getBasePrice() * rule.getFactor();
	}

	
	private List<Object> getMileShippingFee(Route rt, MileType mileType, ParcelDimension size,
			Long D, Long R, Long C,
			String pickupHubCode, Double pickupLat, Double pickupLng, String pickupLevel1, String pickupLevel2,
			String dropOffHubCode, Double dropOffLat, Double dropOffLng, String dropOffLevel1, String dropOffLevel2) {
		EoPricingRule r = this.getMatchingRule(mileType, size, pickupLevel2, pickupLevel1, dropOffLevel2, dropOffLevel1);
		if (r == null) {
			// Not found matching EO pricing rule - Not support EO
			logger.info("{} - Not found matching EO pricing rule - source {}-{} - destination {}-{} - parcel size {}",
					mileType, pickupLevel2, pickupLevel1, dropOffLevel2, dropOffLevel1, size);
			return null;
		}
		
		List<Object> eoPricing = new ArrayList<Object>();
		Double shippingFee = new Double(0);	
		Double distance = new Double(0);	
		switch (mileType) {
			case FIRST_MILE:
				shippingFee = this.calculateShippingFee(r);	
				// Find nearest sorting
				List<HubLocationWrapper> fsl = hubService.nearbySorting(pickupLevel1, pickupLat, pickupLng, 1);
				if ((fsl != null) && (fsl.size() > 0)) {
					HubLocationWrapper sorting = fsl.get(0);
					distance = sorting.getDistance();									
					logger.info("FIRST_MILE - Found nearby sorting - shippingFee {} - pickupLat {} - pickupLng {} - distance {} - factor {}",
							shippingFee, pickupLat, pickupLng, distance, r.getFactor());
				} else { // Nearest zone hub 	
					List<HubLocationWrapper> zhl = hubService.nearbyZoneHub(pickupLevel1, pickupLevel2, pickupLat, pickupLng, 1);
					if ((zhl != null) && (zhl.size() > 0)) {
						HubLocationWrapper zoneHub = zhl.get(0);
						distance = zoneHub.getDistance();
						logger.info("FIRST_MILE - Found nearby zone hub - shippingFee {} - pickupLat {} - pickupLng {} - distance {} - factor {}",
								shippingFee, pickupLat, pickupLng, distance, r.getFactor());
					} else { // Not support EO
						logger.info("FIRST_MILE - No nearby sorting hub - pickupLat {} - pickupLng {}",
								pickupLat, pickupLng);
						return null;
					}
				}				
				break;
			case LAST_MILE:
				List<HubLocationWrapper> zhl = hubService.nearbyZoneHub(
						dropOffLevel1, dropOffLevel2, dropOffLat, dropOffLng, 1);
				HubLocationWrapper zoneHub = null;
				if ((zhl != null) && (zhl.size() > 0)) {
					zoneHub = zhl.get(0);
				}				
				List<HubLocationWrapper> lsl = hubService.nearbySorting(dropOffLevel1, dropOffLat, dropOffLng, 1);
				if ((lsl != null) && (lsl.size() > 0)) {
					HubLocationWrapper sorting = lsl.get(0);
					distance = sorting.getDistance();
					logger.info("LAST_MILE - Found nearby sorting {} distance {}", 
							sorting.getName(), distance);
					if (zoneHub != null) {
						eoPricing.add(AuthConstant.IS_ZONE_HUB);
						eoPricing.add(zoneHub);
						logger.info("LAST_MILE - Found nearby ZONE hub {}", zoneHub.getName());
					} else {
						eoPricing.add(AuthConstant.IS_SORTING);
					}
				} else if (zoneHub != null) {
					distance = zoneHub.getDistance();
					eoPricing.add(AuthConstant.IS_ZONE_HUB);
					eoPricing.add(zoneHub);
					logger.info("LAST_MILE - Found nearby zone hub {} distance {}", 
							zoneHub.getName(), distance);
				} else { // No nearby sorting/zone hub -> choose bus station
					logger.info("LAST_MILE - No nearby sorting - Bus station {}", rt.getProvider());
					distance = routeService.calculateDistance(rt.getDesLocation().getLat(), rt.getDesLocation().getLng(), 
							dropOffLat, dropOffLng);
					eoPricing.add(AuthConstant.IS_BUS);
				}	
				shippingFee = this.calculateShippingFee(r);				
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
				logger.info("{} - shippingFee {} - pickupLevel1 {} - dropOffLevel1 {} - basePrice {} - pricePerkg {} - factor {}",
						mileType, shippingFee, pickupLevel1, dropOffLevel1, 
						r.getBasePrice(), r.getPricePerKg(), r.getFactor());
				break;
		}
		
		// Wrap shipping fee & distance		
		eoPricing.add(shippingFee);
		eoPricing.add(distance);
		return eoPricing;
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
	 * @param pickupLevel1
	 * @param dropOffHubCode
	 * @param dropOffLat
	 * @param dropOffLng
	 * @param dropOffLevel1
	 * @return  & distance of last mile
	 */
	public Map<MileType, List<Object>> getShippingFee(
			String templateName, 
			Route bus, Long distance, ParcelDimension size,
			Long D, Long R, Long C,
			String pickupHubCode, Double pickupLat, Double pickupLng, String pickupLevel1, String pickupLevel2,
			String dropOffHubCode, Double dropOffLat, Double dropOffLng, String dropOffLevel1, String dropOffLevel2) {
		// Load on-demand rules
		this.loadPricingRule(templateName, pickupLevel1, dropOffLevel1, size);
		List<Object> fsf = this.getMileShippingFee(bus, MileType.FIRST_MILE, size, D, R, C,
				pickupHubCode, pickupLat, pickupLng, pickupLevel1, pickupLevel2,
				dropOffHubCode, dropOffLat, dropOffLng, dropOffLevel1, dropOffLevel2);
		List<Object> msf = this.getMileShippingFee(bus, MileType.MIDDLE_MILE, size, D, R, C,
				pickupHubCode, pickupLat, pickupLng, pickupLevel1, pickupLevel2,
				dropOffHubCode, dropOffLat, dropOffLng, dropOffLevel1, dropOffLevel2);
		List<Object> lsf = this.getMileShippingFee(bus, MileType.LAST_MILE, size, D, R, C,
				pickupHubCode, pickupLat, pickupLng, pickupLevel1, pickupLevel2,
				dropOffHubCode, dropOffLat, dropOffLng, dropOffLevel1, dropOffLevel2);
		if ((fsf != null) && (msf != null) && (lsf != null)){
			Map<MileType, List<Object>> soPricing = new HashMap<MileType, List<Object>>();
			soPricing.put(MileType.FIRST_MILE, fsf);
			soPricing.put(MileType.MIDDLE_MILE, msf);
			soPricing.put(MileType.LAST_MILE, lsf);
			return soPricing;
		}
		return null;
	}
}