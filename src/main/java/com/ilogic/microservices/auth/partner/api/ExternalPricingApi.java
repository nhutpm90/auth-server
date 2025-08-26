package com.ilogic.microservices.auth.partner.api;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

import com.ilogic.microservices.ResponseWrapper;
import com.ilogic.microservices.auth.model.BoxSize;
import com.ilogic.microservices.auth.model.ConditionType;
import com.ilogic.microservices.auth.model.pricing.BoxPricingType;
import com.ilogic.microservices.auth.service.BoxService;

@RestController
@RequestMapping(value = "/api/v1/pricing")
public class ExternalPricingApi {	
	
	@Autowired
	private BoxService boxService;
	
	@GetMapping()
	public @ResponseBody ResponseWrapper getPricing(
		@RequestHeader(value="ilogic-api-key") String apiKey,
		@RequestParam(required = false) String hubCode,
		@RequestParam BoxSize boxSize){
		ResponseWrapper resp = new ResponseWrapper(true);
		resp.setData(boxService.getPricing(BoxPricingType.RENT_BOX, hubCode, boxSize, 
				ConditionType.LESS_OR_EQUAL, apiKey));
		return resp;
	}

}
