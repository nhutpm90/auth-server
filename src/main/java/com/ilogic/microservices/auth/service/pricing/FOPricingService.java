package com.ilogic.microservices.auth.service.pricing;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.ilogic.microservices.auth.model.VehicleType;
import com.ilogic.microservices.auth.model.order.ParcelDimension;
import com.ilogic.microservices.auth.model.pricing.PricingRule;
import com.ilogic.microservices.auth.util.ConditionUtil;
import com.ilogic.microservices.auth.util.MathUtil;
import com.ilogic.microservices.model.order.OrderType;

@Service
public class FOPricingService {
	// The logger
	private static Logger logger = LoggerFactory
			.getLogger(FOPricingService.class);

	@Autowired
	private PricingRuleService pricingRuleService;

	private Map<String, List<PricingRule>> pricingMap;

	public FOPricingService() {
		this.pricingMap = new HashMap<String, List<PricingRule>>();
	}
	
	private String getKey(VehicleType vehicleType, ParcelDimension size){
		return vehicleType.name() + "_" + size.name();
	}
	
	public int loadPricingRule(String templateName, VehicleType vehicleType, ParcelDimension size){		
		List<PricingRule> lst = pricingRuleService
				.findPricingRules(templateName, OrderType.FO, vehicleType, size);
		int count = ((lst != null) ? lst.size() : 0);
		if (count > 0) {
			this.pricingMap.put(getKey(vehicleType, size), lst);
		}		
		//logger.info("Load rules of vehicle type {} - size {} - #rules {}", 
		//		vehicleType, size, count);
		return count;
	}

	/**
	 * Pricing is round up to 1000 VND
	 * @param distance
	 *            Unit is meter
	 * @param size
	 * 
	 */
	public Long getShippingFee(String templateName, VehicleType vehicleType, Long distance, ParcelDimension size) {
		int countRules = this.loadPricingRule(templateName, vehicleType, size);
		
		String key = getKey(vehicleType, size);
		//logger.info("Count #rules {} - vehicleType {} - parcel size {} - key {}", 
		//		countRules, vehicleType, size, key);
		List<PricingRule> pricingChain = this.pricingMap.get(key);
		if (pricingChain != null) { 
			//logger.info("key {} - #rules {}", key, pricingChain.size());
			for (PricingRule rule : pricingChain) {
				Long shippingFee = applyRule(rule, distance);
				if (shippingFee != null) {
					return MathUtil.roundUp(shippingFee, (long)1000);
				}
			}
		}

		return null;
	}

	/**
	 * Calculate pricing base on a specific rule
	 * 
	 * Base distance & Distance Limit - Unit is meter
	 * 
	 * @param rule
	 * @param distance
	 *            Unit is meter
	 * @return
	 */
	private Long applyRule(PricingRule rule, Long distance) {
		boolean isMatch = ConditionUtil.isMatch(rule.getCondition(), distance, rule.getDistanceLimit());
		if (isMatch) {
			Double kmPricing = rule.getPricePerKm().doubleValue() * 
					(distance.doubleValue() - rule.getBaseDistance().doubleValue())/1000;
			Double estimatedPricing = (rule.getBasePrice() + kmPricing) * rule.getFactor();
			Long retPricing = Math.round(estimatedPricing);
			//logger.info("applyRule {} - EstimatedPricing {} - BasePrice {} - BaseDistance {} - PricePerKm {} - Factor {} - Distance {}", 
			//		retPricing, estimatedPricing, rule.getBasePrice(), rule.getBaseDistance(), rule.getPricePerKm(), rule.getFactor(), distance);
		    return retPricing;
		}
		return null;
	}
}