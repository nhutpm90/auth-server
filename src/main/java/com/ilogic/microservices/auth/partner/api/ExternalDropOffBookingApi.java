package com.ilogic.microservices.auth.partner.api;

import java.lang.reflect.UndeclaredThrowableException;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

import com.google.gson.Gson;
import com.ilogic.microservices.ResponseWrapper;
import com.ilogic.microservices.auth.partner.service.ExternalDropOffBoxBookingService;
import com.ilogic.microservices.auth.service.exception.OrderException;
import com.ilogic.microservices.model.order.OrderType;

@RestController
@RequestMapping(value = "/api/v1/drop-off-booking")
public class ExternalDropOffBookingApi {
	
	private static Logger logger = LoggerFactory.getLogger(ExternalDropOffBookingApi.class);
	
	@Autowired
	private Gson gs;
	
	@Autowired
	private ExternalDropOffBoxBookingService externalDropOffBoxBookingService;
	
	@PostMapping("/submit")
	public @ResponseBody ResponseWrapper submitDropOffBoxBooking(
			@RequestHeader(value="ilogic-api-key") String apiKey,
			@RequestParam String waybillNo,
			@RequestParam(required=false) String consigneePhone,
			@RequestParam(required=false) String consigneeEmail,
			@RequestParam(required=false) String hubCode,
			@RequestParam(required=false, defaultValue = "DROP_OFF_BOX_BOOKING") OrderType orderType) {
		logger.info("submitDropOffBoxBooking:: apiKey {} - waybillNo {} - orderType {} - hubCode {}", 
				apiKey, waybillNo, orderType, hubCode);
		ResponseWrapper resp = new ResponseWrapper(true);
		try {
			resp.setData(this.externalDropOffBoxBookingService.createExternalOrderBookingPartial(
					apiKey, waybillNo, orderType, consigneePhone, consigneeEmail, hubCode));
		} catch (OrderException oEx) {
			resp.setError(oEx.getErrorCode());
		} catch (UndeclaredThrowableException e) {
			resp.setError(e.getUndeclaredThrowable().getMessage());
		}
		return resp;
	}
	
//	@PostMapping("/submit-return-booking")
//	public @ResponseBody ResponseWrapper submitReturnBoxBooking(
//			@RequestHeader(value="ilogic-api-key") String apiKey,
//			@RequestParam String waybillNo,
//			@RequestParam(required=false) String consigneePhone,
//			@RequestParam(required=false) String consigneeEmail,
//			@RequestParam(required=false, defaultValue = "RETURN_BOX_BOOKING") OrderType orderType) {
//		logger.info("submitDropOffBoxBooking:: apiKey {} - waybillNo {} - orderType {}", 
//				apiKey, waybillNo, orderType);
//		ExternalApiKey externalApiKey = externalApiKeyService.findByApiKey(apiKey);
//		ResponseWrapper resp = new ResponseWrapper(true);
//		resp.setData(externalBoxBookingService.createExternalOrderBookingPartial(
//				externalApiKey.getServiceId(), waybillNo, orderType, consigneePhone, consigneeEmail));
//		return resp;
//	}
}