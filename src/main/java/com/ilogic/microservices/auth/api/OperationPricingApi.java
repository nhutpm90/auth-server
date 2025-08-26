package com.ilogic.microservices.auth.api;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

import com.ilogic.microservices.ResponseWrapper;
import com.ilogic.microservices.auth.model.BoxSize;
import com.ilogic.microservices.auth.model.ConditionType;
import com.ilogic.microservices.auth.model.LocationType;
import com.ilogic.microservices.auth.model.OperatorType;
import com.ilogic.microservices.auth.model.order.ParcelDimension;
import com.ilogic.microservices.auth.model.pricing.BoxPricingRule;
import com.ilogic.microservices.auth.model.pricing.BoxPricingType;
import com.ilogic.microservices.auth.model.pricing.EoPricingRule;
import com.ilogic.microservices.auth.model.pricing.MileType;
import com.ilogic.microservices.auth.model.pricing.PricingRule;
import com.ilogic.microservices.auth.model.pricing.ReturnPricingRule;
import com.ilogic.microservices.auth.model.pricing.SeoPricingRule;
import com.ilogic.microservices.auth.model.pricing.SmsPricingRule;
import com.ilogic.microservices.auth.model.pricing.SoPricingRule;
import com.ilogic.microservices.auth.model.pricing.SpecialPricingRule;
import com.ilogic.microservices.auth.model.route.Route;
import com.ilogic.microservices.auth.service.pricing.BoxPricingRuleService;
import com.ilogic.microservices.auth.service.pricing.PricingRuleService;
import com.ilogic.microservices.auth.service.pricing.ReturnPricingRuleService;
import com.ilogic.microservices.auth.service.pricing.SmsPricingRuleService;
import com.ilogic.microservices.auth.util.AuthConstant;
import com.ilogic.microservices.model.location.WardLevel;

@RestController
@PreAuthorize("hasRole('ADMIN') or hasRole('LOG_MANAGER') or hasRole('OPERATION_MANAGER')")
@RequestMapping("/operation/pricing")
public class OperationPricingApi {	
	@Autowired
	private PricingRuleService pricingRuleService;
	
	@Autowired
	private BoxPricingRuleService boxPricingRuleService;
	
	@Autowired
	private SmsPricingRuleService smsPricingService;
	
	@Autowired
	private ReturnPricingRuleService returnPricingService;

	@PostMapping("/fo/rules/{id}")
	public @ResponseBody ResponseWrapper updateFOPricingRule(
		@PathVariable Long id,
		@RequestParam(required = false) String vehicles,
		@RequestParam(required = false) ConditionType conditionType,
		@RequestParam(defaultValue = "0") Long baseDistance,
		@RequestParam(defaultValue = "20000") Long distanceLimit, 
		@RequestParam(defaultValue = "0") Long basePrice, 
		@RequestParam(defaultValue = "4000") Long pricePerKm,
		@RequestParam(defaultValue = "1") Double factor,
		@RequestParam(required = false) Integer ruleChainNo) {
		ResponseWrapper resp = new ResponseWrapper(true);	
		
		PricingRule rule = pricingRuleService.saveFOPricingRule(
				id, vehicles, 
				conditionType, baseDistance, distanceLimit, 
				basePrice, pricePerKm, factor, ruleChainNo);
		if (rule == null) {
			resp.setError(AuthConstant.ERR_NO_ENTITY);
		} else {
			resp.setData(rule);
		}
		return resp;
	}
	
	@PostMapping("/fo/rules")
	public @ResponseBody ResponseWrapper newFOPricingRule(
		@RequestParam(required = false) String templateName,
		@RequestParam(defaultValue = "LESS_OR_EQUAL") ConditionType condition,
		@RequestParam(defaultValue = "SMALL_SIZED") ParcelDimension size,
		@RequestParam String vehicles,
		@RequestParam(defaultValue = "20000") Long distanceLimit, 
		@RequestParam(defaultValue = "4000") Long pricePerKm,
		@RequestParam(defaultValue = "0") Long baseDistance,
		@RequestParam(defaultValue = "0") Long basePrice, 
		@RequestParam(defaultValue = "1") Double factor,
		@RequestParam(defaultValue = "1") Integer ruleChainNo) {
		ResponseWrapper resp = new ResponseWrapper(true);
		
		PricingRule rule = pricingRuleService.newFOPricingRule(
				templateName,
				condition, size, vehicles, 
				distanceLimit, pricePerKm, 
				baseDistance, basePrice, factor, ruleChainNo);
		if (rule != null) {
			resp.setData(rule);
		} else {
			resp.setError(AuthConstant.ERR_FO_PRICING_RULE_EXISTING);
		}
		return resp;
	}
	
	/**
	 * Get list of FO pricing rules.
	 * @param orderType
	 * @param size
	 * @param condition
	 * @param distanceLimit
	 * @param pricePerKm
	 * @param baseDistance
	 * @param basePrice
	 * @param factor
	 * @param ruleChainNo
	 * @return
	 */
	@GetMapping("/fo/rules")
	public @ResponseBody ResponseWrapper filterFOPricingRules(
		@RequestParam(required = false) ParcelDimension size,
		@RequestParam(required = false) String vehicles) {
		ResponseWrapper resp = new ResponseWrapper(true);
		List<PricingRule> rules = pricingRuleService.filterFOPricingRules(size, vehicles);
		resp.setData(rules);
		return resp;
	}
	
	/**
	 * Add/update a special pricing rule.
	 * Only Operation Manager can make changes on Pricing Policy
	 * @param goodsProperty
	 * @param operator
	 * @param value
	 * @return
	 */
	@PostMapping("/specialRules")
	public @ResponseBody ResponseWrapper specialPricingRule(
			@RequestParam(defaultValue = "HIGH_VALUE") String ruleName,
			@RequestParam(defaultValue = "PERCENTAGE") OperatorType operator,	
			@RequestParam Long ruleValue) {
		ResponseWrapper resp = new ResponseWrapper(true);			
		SpecialPricingRule rule = pricingRuleService.saveSpecialRule(ruleName, 
				operator, ruleValue);		
		resp.setData(rule);
		return resp;
	}	
	
	@GetMapping("/sms/templates")
	public @ResponseBody ResponseWrapper getSmsPricingTemplates(){
		ResponseWrapper resp = new ResponseWrapper(true);			
		resp.setData(smsPricingService.getSmsPricingTemplates());
		return resp;
	}
	
	@GetMapping("/sms/rules")
	public @ResponseBody ResponseWrapper filterSmsPricingRules(
			@RequestParam(required=false) String pricingTemplate,
			@RequestParam(defaultValue = "0") int page, 
			@RequestParam(defaultValue = "50") int size) {
		ResponseWrapper resp = new ResponseWrapper(true);			
		resp.setData(smsPricingService.filterPricingRules(pricingTemplate, page, size));
		return resp;
	}	

	@GetMapping("/return/templates")
	public @ResponseBody ResponseWrapper getReturnPricingTemplates(){
		ResponseWrapper resp = new ResponseWrapper(true);			
		resp.setData(returnPricingService.getReturnPricingTemplates());
		return resp;
	}
	
	@GetMapping("/return/rules")
	public @ResponseBody ResponseWrapper filterReturnPricingRules(
			@RequestParam(required=false) ParcelDimension parcelSize,
			@RequestParam(required=false) String pricingTemplate,
			@RequestParam(defaultValue = "0") int page, 
			@RequestParam(defaultValue = "50") int size) {
		ResponseWrapper resp = new ResponseWrapper(true);			
		resp.setData(returnPricingService.filterPricingRules(pricingTemplate, parcelSize, page, size));
		return resp;
	}	
	
	@GetMapping("/box/templates")
	public @ResponseBody ResponseWrapper getBoxPricingTemplates(){
		ResponseWrapper resp = new ResponseWrapper(true);			
		resp.setData(boxPricingRuleService.getBoxPricingTemplates());
		return resp;
	}

	@GetMapping("/box/rules")
	public @ResponseBody ResponseWrapper filterBoxPricingRules(
			@RequestParam(required=false) BoxPricingType type,
			@RequestParam(required=false) BoxSize boxSize,
			@RequestParam(required=false) Long hours,
			@RequestParam(required=false) LocationType locationType,
			@RequestParam(required=false) String pricingTemplate,
			@RequestParam(defaultValue = "0") int page, 
			@RequestParam(defaultValue = "50") int size) {
		ResponseWrapper resp = new ResponseWrapper(true);			
		resp.setData(boxPricingRuleService.filterPricingRules(
				type, boxSize, hours, locationType, pricingTemplate, page, size));
		return resp;
	}
	
	@PostMapping("/box/rules")
	public @ResponseBody ResponseWrapper newBoxPricingRule(
			@RequestParam(defaultValue = "RENT_BOX") BoxPricingType type,
			@RequestParam(defaultValue = "B_SMALL") BoxSize boxSize,
			@RequestParam(defaultValue = "LESS_OR_EQUAL") ConditionType condition,
			@RequestParam(defaultValue = "2") Long hourLimit,
			@RequestParam(defaultValue = "0") Long basePrice, 
			@RequestParam(defaultValue = "1") Double factor,
			@RequestParam(defaultValue = "1") Integer ruleChainNo) {
		ResponseWrapper resp = new ResponseWrapper(true);			
		resp.setData(boxPricingRuleService.newPricingRule(type, boxSize, condition,
				hourLimit, basePrice, factor, ruleChainNo));
		return resp;
	}
	
	@PostMapping("/box/rules/{id}")
	public @ResponseBody ResponseWrapper updateBoxPricingRule(
			@PathVariable Long id,
			@RequestParam(defaultValue = "RENT_BOX") BoxPricingType type,
			@RequestParam(defaultValue = "B_SMALL") BoxSize boxSize,
			@RequestParam(required = false, defaultValue = "LESS_OR_EQUAL") ConditionType conditionType,
			@RequestParam(required = false) Long hourLimit,
			@RequestParam(defaultValue = "0") Long basePrice, 
			@RequestParam(defaultValue = "1") Double factor,
			@RequestParam(required = false, defaultValue = "1") Integer ruleChainNo) {
		ResponseWrapper resp = new ResponseWrapper(true);	
		BoxPricingRule rule = boxPricingRuleService.savePricingRule(
				id, type, boxSize, conditionType,
				hourLimit, basePrice, factor, ruleChainNo);
		if (rule == null) {
			resp.setError(AuthConstant.ERR_NO_ENTITY);
		} else {
			resp.setData(rule);
		}
		return resp;
	}
	
	@PostMapping("/sms/rules/{id}")
	public @ResponseBody ResponseWrapper updateSmsPricingRule(
			@PathVariable Long id,
			@RequestParam String templateName,
			@RequestParam(defaultValue = "0") Long basePrice, 
			@RequestParam(defaultValue = "1") Double factor,
			@RequestParam(required = false, defaultValue = "1") Integer ruleChainNo) {
		ResponseWrapper resp = new ResponseWrapper(true);	
		SmsPricingRule rule = smsPricingService.savePricingRule(
				id, templateName, basePrice, factor, ruleChainNo);
		if (rule == null) {
			resp.setError(AuthConstant.ERR_NO_ENTITY);
		} else {
			resp.setData(rule);
		}
		return resp;
	}
	
	@PostMapping("/return/rules/{id}")
	public @ResponseBody ResponseWrapper updateReturnPricingRule(
			@PathVariable Long id,
			@RequestParam String templateName,
			@RequestParam ParcelDimension parcelSize,
			@RequestParam(defaultValue = "0") Long basePrice, 
			@RequestParam(defaultValue = "1") Double factor,
			@RequestParam(required = false, defaultValue = "1") Integer ruleChainNo) {
		ResponseWrapper resp = new ResponseWrapper(true);	
		ReturnPricingRule rule = returnPricingService.savePricingRule(
				id, templateName, parcelSize, basePrice, factor, ruleChainNo);
		if (rule == null) {
			resp.setError(AuthConstant.ERR_NO_ENTITY);
		} else {
			resp.setData(rule);
		}
		return resp;
	}
	
	/**
	 * Get list of special pricing rule.
	 * Only Operation Manager or Admin can view these rules.
	 * @return
	 */
	@GetMapping("/specialRules")
	public @ResponseBody ResponseWrapper getSpecialPricingRules() {
		ResponseWrapper resp = new ResponseWrapper(true);			
		List<SpecialPricingRule> rules = pricingRuleService.findSpecialPricingRules();		
		resp.setData(rules);
		return resp;
	}
	
	/**
	 * Filter SO pricing rules.
	 */
	@GetMapping("/so/rules")
	public @ResponseBody ResponseWrapper filterSOPricingRules(
			@RequestParam(required = false) String source, 
			@RequestParam(required = false) String destination,
			@RequestParam(required = false) MileType mileType,
			@RequestParam(defaultValue = "0") int page, 
			@RequestParam(defaultValue = "50") int size) {
		ResponseWrapper resp = new ResponseWrapper(true);
		List<SoPricingRule> rules = pricingRuleService.filterSOPricingRules(
				source, destination, mileType, page, size);
		resp.setData(rules);
		return resp;
	}

	@PostMapping("/so/rules")
	public @ResponseBody ResponseWrapper newSOPricingRule(
		@RequestParam(required = false) String templateName,
		@RequestParam String source, 
		@RequestParam String destination,
		@RequestParam MileType mileType,
		@RequestParam ParcelDimension size,
		@RequestParam(defaultValue = "0") Long basePrice,
		@RequestParam(defaultValue = "0") Long pricePerKm,
		@RequestParam(defaultValue = "1") Double factor) {
		ResponseWrapper resp = new ResponseWrapper(true);	
		
		SoPricingRule rule = pricingRuleService.newSOPricingRule(templateName, 
				source, destination, mileType, size, 
				basePrice, pricePerKm, factor);
		if (rule != null) {
			resp.setData(rule);
		} else {
			resp.setError(AuthConstant.ERR_SO_PRICING_RULE_EXISTING);
		}
		return resp;
	}
	
	@PostMapping("/so/rules/{id}")
	public @ResponseBody ResponseWrapper updateSOPricingRule(
		@PathVariable Long id,
		@RequestParam(required = false) String source, 
		@RequestParam(required = false) String destination,
		@RequestParam(required = false) MileType mileType,
		@RequestParam(defaultValue = "0") Long basePrice,
		@RequestParam(defaultValue = "0") Long pricePerKm,
		@RequestParam(defaultValue = "1") Double factor) {
		ResponseWrapper resp = new ResponseWrapper(true);			
		SoPricingRule rule = pricingRuleService.updateSOPricingRule(
				id, source, destination, mileType, basePrice, pricePerKm, factor);
		if (rule == null) {
			resp.setError(AuthConstant.ERR_NO_ENTITY);
		} else {
			resp.setData(rule);
		}
		return resp;
	}
	
	/**
	 * Filter EO pricing rules.
	 */
	@GetMapping("/eo/rules")
	public @ResponseBody ResponseWrapper filterEOPricingRules(
			@RequestParam(required = false) String source, 
			@RequestParam(required = false) String destination,
			@RequestParam(required = false) WardLevel wardLevel,
			@RequestParam(required = false) MileType mileType,
			@RequestParam(defaultValue = "0") int page, 
			@RequestParam(defaultValue = "50") int size) {
		ResponseWrapper resp = new ResponseWrapper(true);
		List<EoPricingRule> rules = pricingRuleService.filterEOPricingRules(
				source, destination, wardLevel, mileType, page, size);
		resp.setData(rules);
		return resp;
	}

	@PostMapping("/eo/rules")
	public @ResponseBody ResponseWrapper newEOPricingRule(
		@RequestParam(required = false) String templateName,
		@RequestParam String source, 
		@RequestParam String destination,
		@RequestParam(required = false) WardLevel wardLevel,
		@RequestParam MileType mileType,
		@RequestParam ParcelDimension size,
		@RequestParam(defaultValue = "0") Long basePrice,
		@RequestParam(defaultValue = "0") Long pricePerKg,
		@RequestParam(defaultValue = "1") Double factor) {
		ResponseWrapper resp = new ResponseWrapper(true);	
		
		EoPricingRule rule = pricingRuleService.newEOPricingRule(templateName, 
				source, destination, wardLevel, mileType, size, 
				basePrice, pricePerKg, factor);
		if (rule != null) {
			resp.setData(rule);
		} else {
			resp.setError(AuthConstant.ERR_EO_PRICING_RULE_EXISTING);
		}
		return resp;
	}
	
	@PostMapping("/eo/rules/{id}")
	public @ResponseBody ResponseWrapper updateEOPricingRule(
		@PathVariable Long id,
		@RequestParam(required = false) String source, 
		@RequestParam(required = false) String destination,
		@RequestParam(required = false) WardLevel wardLevel,
		@RequestParam(required = false) MileType mileType,
		@RequestParam(defaultValue = "0") Long basePrice,
		@RequestParam(defaultValue = "0") Long pricePerKg,
		@RequestParam(defaultValue = "1") Double factor) {
		ResponseWrapper resp = new ResponseWrapper(true);			
		EoPricingRule rule = pricingRuleService.updateEOPricingRule(
				id, source, destination, wardLevel, mileType, basePrice, pricePerKg, factor);
		if (rule == null) {
			resp.setError(AuthConstant.ERR_NO_ENTITY);
		} else {
			resp.setData(rule);
		}
		return resp;
	}
	
	@GetMapping("/seo/rules")
	public @ResponseBody ResponseWrapper filterSEOPricingRules(
			@RequestParam(required = false) String source, 
			@RequestParam(required = false) String destination,
			@RequestParam(required = false) WardLevel wardLevel,
			@RequestParam(required = false) MileType mileType,
			@RequestParam(defaultValue = "0") int page, 
			@RequestParam(defaultValue = "50") int size) {
		ResponseWrapper resp = new ResponseWrapper(true);
		List<SeoPricingRule> rules = pricingRuleService.filterSEOPricingRules(
				source, destination, wardLevel, mileType, page, size);
		resp.setData(rules);
		return resp;
	}

	@PostMapping("/seo/rules")
	public @ResponseBody ResponseWrapper newSEOPricingRule(
	    @RequestParam(required = false) String templateName,
		@RequestParam String source, 
		@RequestParam String destination,
		@RequestParam(required = false) WardLevel wardLevel,
		@RequestParam MileType mileType,
		@RequestParam ParcelDimension size,
		@RequestParam(defaultValue = "0") Long basePrice,
		@RequestParam(defaultValue = "0") Long pricePerKg,
		@RequestParam(defaultValue = "1") Double factor) {
		ResponseWrapper resp = new ResponseWrapper(true);			
		SeoPricingRule rule = pricingRuleService.newSEOPricingRule(templateName, source, 
				destination, wardLevel, mileType, size, 
				basePrice, pricePerKg, factor);
		if (rule != null) {
			resp.setData(rule);
		} else {
			resp.setError(AuthConstant.ERR_EO_PRICING_RULE_EXISTING);
		}
		return resp;
	}
	
	@PostMapping("/seo/rules/{id}")
	public @ResponseBody ResponseWrapper updateSEOPricingRule(
		@PathVariable Long id,
		@RequestParam(required = false) String source, 
		@RequestParam(required = false) String destination,
		@RequestParam(required = false) WardLevel wardLevel,
		@RequestParam(required = false) MileType mileType,
		@RequestParam(defaultValue = "0") Long basePrice,
		@RequestParam(defaultValue = "0") Long pricePerKg,
		@RequestParam(defaultValue = "1") Double factor) {
		ResponseWrapper resp = new ResponseWrapper(true);			
		SeoPricingRule rule = pricingRuleService.updateSEOPricingRule(
				id, source, destination, wardLevel, mileType, basePrice, pricePerKg, factor);
		if (rule == null) {
			resp.setError(AuthConstant.ERR_NO_ENTITY);
		} else {
			resp.setData(rule);
		}
		return resp;
	}
	
	/**
	 * Filter routes
	 */
	@GetMapping("/routes")
	public @ResponseBody ResponseWrapper filterRoutes(
			@RequestParam(required = false) String source, 
			@RequestParam(required = false) String destination,
			@RequestParam(required = false) String provider,
			@RequestParam(defaultValue = "0") int page, 
			@RequestParam(defaultValue = "50") int size) {
		ResponseWrapper resp = new ResponseWrapper(true);
		List<Route> rules = pricingRuleService.filterRoutes(
				source, destination, provider, page, size);
		resp.setData(rules);
		return resp;
	}
}