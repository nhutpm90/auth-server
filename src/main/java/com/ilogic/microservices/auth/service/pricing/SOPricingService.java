package com.ilogic.microservices.auth.service.pricing;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.ilogic.microservices.auth.model.order.ParcelDimension;
import com.ilogic.microservices.auth.model.pricing.MileType;
import com.ilogic.microservices.auth.model.pricing.SoPricingRule;
import com.ilogic.microservices.auth.model.pricing.SpecialPricingRule;
import com.ilogic.microservices.auth.model.route.Route;
import com.ilogic.microservices.auth.model.wrapper.HubLocationWrapper;
import com.ilogic.microservices.auth.service.HubService;
import com.ilogic.microservices.auth.service.route.RouteService;
import com.ilogic.microservices.auth.util.AuthConstant;
import com.ilogic.microservices.auth.util.MathUtil;

@Service
public class SOPricingService {
	// The logger
	private static Logger logger = LoggerFactory
			.getLogger(SOPricingService.class);

	@Autowired
	private PricingRuleService pricingRuleService;

	private Map<String, SoPricingRule> pricingMap;
	
	@Autowired
	private HubService hubService;
	
	@Autowired
	private RouteService routeService;
	
	@Value("${so.hub.maxDistance}")
	private Double maxDistance;
	
	@Value("${so.firstMile.maxDistance}")
	private Double fmMaxDistance;
	
	@Value("${so.lastMile.maxDistance}")
	private Double lmMaxDistance;

	public SOPricingService() {
		this.pricingMap = new HashMap<String, SoPricingRule>();
	}
	
	private String getKey(String source, String destination, 
			ParcelDimension size, MileType mileType){
		return source + "_" + destination + "_" + size.name() + "_" + mileType.name();
	}
	
	public int loadPricingRule(String templateName, String source, String destination, ParcelDimension size){		
		List<SoPricingRule> lst = pricingRuleService
				.findSOPricingRules(templateName, source, destination, size);
		int count = (lst != null) ? lst.size() : 0;
		if (count > 0) {
			for (SoPricingRule r : lst) {
				this.pricingMap.put(getKey(source, destination, size, r.getMileType()), r);
			}
		}		
		//logger.info("Load SO pricing rules of source {} - destination {} - size {} - #rules {}", 
		//		source, destination, size, count);
		return count;
	}
	
	public Long calculateDriverEarning(MileType mileType, ParcelDimension size,
			String pickupLevel1, String dropOffLevel1,
			Double distance){
		Double shippingFee = this.calculateShippingFee(mileType, size, pickupLevel1, dropOffLevel1, distance);
		return this.calculateDriverEarning(shippingFee);
	}
	
	private Long calculateDriverEarning(Double fee){
		Long driverEarning = pricingRuleService.applySpecialRule(fee.longValue(), AuthConstant.DRIVER_EARNING);
		List<SpecialPricingRule> rl = pricingRuleService.getSpecialRules(AuthConstant.ROUND_UP_DRIVER_EARNING);
		if ((rl != null) && (rl.size() > 0)) {
			Long roundUpVal = rl.get(0).getRuleValue();
			driverEarning = MathUtil.roundUp(driverEarning, roundUpVal);
		}
		return driverEarning;
	}
	
	private Double calculateShippingFee(MileType mileType, ParcelDimension size,
			String pickupLevel1, String dropOffLevel1,
			Double distance) {
		String k = getKey(pickupLevel1, dropOffLevel1, size, mileType);
		SoPricingRule r = this.pricingMap.get(k);
		
		return this.calculateShippingFee(r, distance);
	}
	
	private Double calculateShippingFee(SoPricingRule r, Double distance) {
		if (r == null){
			return new Double(0);
		}		
		if (distance == 0) {
			return new Double(0);
		}
		if (distance > fmMaxDistance) {
			distance = fmMaxDistance;
		}
		Double shippingFee = distance * r.getPricePerKm() * r.getFactor();		
		Long minShippingFee = pricingRuleService.applySpecialRule(shippingFee.longValue(), AuthConstant.MIN_SHIPPING_FEE);
		logger.info("SO: calculateShippingFee - distance {}, shippingFee{}, minShippingFee {]", 
				distance, shippingFee, minShippingFee);
		if (minShippingFee > shippingFee) {
			shippingFee = minShippingFee.doubleValue();
		}		
		
		return shippingFee;
	}
	
	private List<Object> getMileShippingFee(Route rt, MileType mileType, ParcelDimension size,
			Long D, Long R, Long C,
			String pickupHubCode, Double pickupLat, Double pickupLng, String pickupLevel1, String pickupLevel2,
			String dropOffHubCode, Double dropOffLat, Double dropOffLng, String dropOffLevel1, String dropOffLevel2) {
		String k = getKey(pickupLevel1, dropOffLevel1, size, mileType);
		SoPricingRule r = this.pricingMap.get(k);
		if (r == null) {
			// Not found matching SO pricing rule - Not support SO
			//logger.info("{} - Not found matching SO pricing rule - source {} - destination {} - parcel size {}",
			//		mileType, pickupLevel1, dropOffLevel1, size);
			return null;
		}
		
		List<Object> soPricing = new ArrayList<Object>();
		Double shippingFee = new Double(0);	
		Double distance = new Double(0);	
		switch (mileType) {
			case FIRST_MILE:
				// Find nearest sorting
				List<HubLocationWrapper> fsl = hubService.nearbySorting(pickupLevel1, pickupLat, pickupLng, 1);
				if ((fsl != null) && (fsl.size() > 0)) {
					HubLocationWrapper sorting = fsl.get(0);
					distance = sorting.getDistance();
					shippingFee = this.calculateShippingFee(r, distance);					
					logger.info("FIRST_MILE - Found nearby sorting - shippingFee {} - pickupLat {} - pickupLng {} - distance {} - pricePerKm {} - factor {}",
							shippingFee, pickupLat, pickupLng, distance, r.getPricePerKm(), r.getFactor());
				} else { // Nearest zone hub 	
					List<HubLocationWrapper> zhl = hubService.nearbyZoneHub(pickupLevel1, pickupLevel2, pickupLat, pickupLng, 1);
					if ((zhl != null) && (zhl.size() > 0)) {
						HubLocationWrapper zoneHub = zhl.get(0);
						distance = zoneHub.getDistance();
						shippingFee = this.calculateShippingFee(r, distance);		
						logger.info("FIRST_MILE - Found nearby zone hub - shippingFee {} - pickupLat {} - pickupLng {} - distance {} - pricePerKm {} - factor {}",
								shippingFee, pickupLat, pickupLng, distance, r.getPricePerKm(), r.getFactor());
					} else { // Not support SO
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
						soPricing.add(AuthConstant.IS_ZONE_HUB);
						soPricing.add(zoneHub);
						logger.info("LAST_MILE - Found nearby ZONE hub {}", zoneHub.getName());
					} else {
						soPricing.add(AuthConstant.IS_SORTING);
					}
				} else if (zoneHub != null) {
					distance = zoneHub.getDistance();
					soPricing.add(AuthConstant.IS_ZONE_HUB);
					soPricing.add(zoneHub);
					logger.info("LAST_MILE - Found nearby zone hub {} distance {}", 
							zoneHub.getName(), distance);
				} else { // No nearby sorting/zone hub -> choose bus station
					logger.info("LAST_MILE - No nearby sorting - Bus station {}", rt.getProvider());
					distance = routeService.calculateDistance(rt.getDesLocation().getLat(), rt.getDesLocation().getLng(), 
							dropOffLat, dropOffLng);
					soPricing.add(AuthConstant.IS_BUS);
				}	
				shippingFee = this.calculateShippingFee(r, distance);				
				logger.info("LAST_MILE - shippingFee {} - dropOffLat {} - dropOffLng {} - distance {} - pricePerKm {} - factor {}",
						shippingFee, dropOffLat, dropOffLng, distance, r.getPricePerKm(), r.getFactor());

				break;
			default: // Middle mile
				Double basePrice = new Double(r.getBasePrice());
				if (ParcelDimension.BULKY.equals(size)) {
					Double W = new Double(D * R * C) / 6000;
					basePrice = basePrice + (W - 1) * r.getPricePerKm();
				}
				shippingFee = basePrice * r.getFactor();
				logger.info("{} - shippingFee{} - pickupLevel1 {} - dropOffLevel1 {} - basePrice {} - factor {}",
						mileType, shippingFee, pickupLevel1, dropOffLevel1, r.getBasePrice(), r.getFactor());
				break;
		}
		
		// Wrap shipping fee & distance		
		soPricing.add(shippingFee);
		soPricing.add(distance);
		return soPricing;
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