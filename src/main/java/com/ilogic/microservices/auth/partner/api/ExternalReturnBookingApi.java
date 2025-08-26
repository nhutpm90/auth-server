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
import com.ilogic.microservices.auth.service.exception.BoxException;
import com.ilogic.microservices.auth.service.exception.OrderException;
import com.ilogic.microservices.model.order.OrderType;

@RestController
@RequestMapping(value = "/api/v1/return-booking")
public class ExternalReturnBookingApi {
	
	private static Logger logger = LoggerFactory.getLogger(ExternalReturnBookingApi.class);
	
	@Autowired
	private Gson gs;
	
	@Autowired
	private ExternalDropOffBoxBookingService externalDropOffBoxBookingService;
	
	@PostMapping("/submit")
	public @ResponseBody ResponseWrapper submitReturnBoxBooking(
			@RequestHeader(value="ilogic-api-key") String apiKey,
			@RequestParam String waybillNo,
			@RequestParam String consigneePhone,
			@RequestParam(required=false) String consigneeEmail,
			@RequestParam(required=false) String hubCode,
			@RequestParam(required = false, defaultValue = "0") Long codAmount,
			@RequestParam(required=false, defaultValue = "MULTI_ORDER_BOX_BOOKING") OrderType orderType) {
		logger.info("ExternalReturnBookingApi:: submitReturnBoxBooking:: "
				+ "apiKey {} - waybillNo {} - orderType {} - consigneePhone {} - consigneeEmail {} - hubCode {} - codAmount {}", 
				apiKey, waybillNo, orderType, consigneePhone, consigneeEmail, hubCode, codAmount);
		ResponseWrapper resp = new ResponseWrapper(true);
		try {
			resp.setData(this.externalDropOffBoxBookingService.createExternalOrderBookingPartial(
					apiKey, waybillNo, orderType, consigneePhone, consigneeEmail, hubCode, codAmount));
		} catch (OrderException oEx) {
			resp.setError(oEx.getErrorCode());
		} catch (UndeclaredThrowableException e) {
			resp.setError(e.getUndeclaredThrowable().getMessage());
		}
		return resp;
	}
	
	@PostMapping("/cancel")
	public @ResponseBody ResponseWrapper cancelReturnBoxBooking(
			@RequestHeader(value="ilogic-api-key") String apiKey,
			@RequestParam String waybillNo,
			@RequestParam(required=false, defaultValue = "MULTI_ORDER_BOX_BOOKING") OrderType orderType) {
		logger.info("ExternalReturnBookingApi:: cancelReturnBoxBooking:: "
				+ "apiKey {} - waybillNo {} - orderType {}", apiKey, waybillNo, orderType);
		ResponseWrapper resp = new ResponseWrapper(true);
		try {
			resp.setData(this.externalDropOffBoxBookingService.cancelOrder(apiKey, waybillNo, orderType));
		} catch (OrderException oEx) {
			resp.setError(oEx.getErrorCode());
		} catch (UndeclaredThrowableException e) {
			resp.setError(e.getUndeclaredThrowable().getMessage());
		}
		return resp;
	}
	
	@PostMapping("/info")
	public @ResponseBody ResponseWrapper updateOrderInfo(
			@RequestHeader(value="ilogic-api-key") String apiKey,
			@RequestParam String waybillNo,
			@RequestParam(required=false) String consigneePhone,
			@RequestParam(required=false) String consigneeEmail,
			@RequestParam(required=false) String hubCode,
			@RequestParam(required = false) Long codAmount,
			@RequestParam(required=false, defaultValue = "MULTI_ORDER_BOX_BOOKING") OrderType orderType) {
		logger.info("ExternalReturnBookingApi:: updateOrderInfo:: "
				+ "apiKey {} - waybillNo {} - orderType {} - consigneePhone {} - consigneeEmail {} - hubCode {} - codAmount {}", 
				apiKey, waybillNo, orderType, consigneePhone, consigneeEmail, hubCode, codAmount);
		ResponseWrapper resp = new ResponseWrapper(true);
		try {
			resp.setData(this.externalDropOffBoxBookingService.updateOrderInfo(apiKey, waybillNo, orderType,
					consigneePhone, consigneeEmail, hubCode, codAmount));
		} catch (OrderException oEx) {
			resp.setError(oEx.getErrorCode());
		} catch (UndeclaredThrowableException e) {
			resp.setError(e.getUndeclaredThrowable().getMessage());
		}
		return resp;
	}
}