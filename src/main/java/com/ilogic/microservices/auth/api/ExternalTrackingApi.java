package com.ilogic.microservices.auth.api;


import java.lang.reflect.UndeclaredThrowableException;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

import com.ilogic.microservices.ResponseWrapper;
import com.ilogic.microservices.auth.model.external.ExternalApiKey;
import com.ilogic.microservices.auth.model.external.ExternalOrderTracking;
import com.ilogic.microservices.auth.model.external.wrapper.ExternalTrackingOrderWrapper;
import com.ilogic.microservices.auth.service.exception.ApiKeyException;
import com.ilogic.microservices.auth.service.exception.TrackingException;
import com.ilogic.microservices.auth.service.externalapikey.ExternalApiKeyService;
import com.ilogic.microservices.auth.service.externalorder.ExternalOrderTrackingService;
import com.ilogic.microservices.auth.util.AuthConstant;

@RestController
@RequestMapping(value = "/api/v1/trackings")
public class ExternalTrackingApi {
	
	@Autowired
	ExternalApiKeyService externalApiKeyService;
	
	@Autowired
	ExternalOrderTrackingService externalTrackingService;
	
	/**
	 * Tracking an external order by using tracking code.
	 */
	@GetMapping("/{trackingCode}")
	public @ResponseBody ResponseWrapper trackByTrackingCode(
			@RequestHeader(value="ilogic-api-key") String apiKey,
			@PathVariable(value = "trackingCode") String trackingCode) {
		ResponseWrapper resp = new ResponseWrapper(true);
		try {
			resp.setData(externalTrackingService.trackByTrackingCode(apiKey, trackingCode));
		} catch (ApiKeyException apiEx) {
			resp.setError(apiEx.getErrorCode());
		} catch (TrackingException trEx) {
			resp.setError(trEx.getErrorCode());
		} catch (UndeclaredThrowableException e) {
			resp.setError(e.getUndeclaredThrowable().getMessage());
		}
		return resp;
	}
	
	/**
	 * Tracking an external order by using tracking number.
	 */
	@GetMapping("/number/{trackingNumber}")
	public @ResponseBody ResponseWrapper trackByTrackingNumber(
			@RequestHeader(value="ilogic-api-key") String apiKey,
			@PathVariable(value = "trackingNumber") String trackingNumber) {
		ResponseWrapper resp = new ResponseWrapper(true);
		try {
			resp.setData(externalTrackingService.trackByTrackingNumber(
					apiKey, trackingNumber));
		} catch (ApiKeyException apiEx) {
			resp.setError(apiEx.getErrorCode());
		} catch (TrackingException trEx) {
			resp.setError(trEx.getErrorCode());
		} catch (UndeclaredThrowableException e) {
			resp.setError(e.getUndeclaredThrowable().getMessage());
		}
		return resp;
	}
	
	/**
	 * Tracking an external order by using order code.
	 */
	@GetMapping("/order/{orderCode}")
	public @ResponseBody ResponseWrapper trackByOrderCode(
			@RequestHeader(value="ilogic-api-key") String apiKey,
			@PathVariable(value = "orderCode") String orderCode) {
		ResponseWrapper resp = new ResponseWrapper(true);        
		try {
			resp.setData(externalTrackingService.trackByOrderCode(
					apiKey, orderCode));
		} catch (ApiKeyException apiEx) {
			resp.setError(apiEx.getErrorCode());
		} catch (TrackingException trEx) {
			resp.setError(trEx.getErrorCode());
		} catch (UndeclaredThrowableException e) {
			resp.setError(e.getUndeclaredThrowable().getMessage());
		}     
		return resp;
	}
	
	/**
	 * Update tracking order by tracking number
	 * @return
	 */
	@RequestMapping(value = "/{trackingNumber}", produces = "application/json", method = RequestMethod.POST,
					consumes = MediaType.APPLICATION_JSON_VALUE)
	public @ResponseBody ResponseWrapper updateTrackingExternalOrder(@RequestHeader(value="ilogic-api-key") String apiKey,
			@PathVariable(value = "trackingNumber") String trackingNumber,
			@RequestBody ExternalTrackingOrderWrapper trackingOrderWrapper) {
		ResponseWrapper resp = new ResponseWrapper(true);
        
		//Check existed of api-key from service
		ExternalApiKey externalApiKey = externalApiKeyService.findByApiKey(apiKey);
		if(externalApiKey != null) {
			ExternalOrderTracking externalOrderTracking = externalTrackingService.findByTrackingNumber(trackingNumber);
			if(externalOrderTracking != null) {
				//Update Tracking Order
				externalTrackingService.updateExternalTrackingOrder(trackingOrderWrapper, externalOrderTracking);
				resp.setData(externalOrderTracking);
			} else {
				resp.setError(AuthConstant.ERR_TRACKING_NOT_FOUND);
			}
		} else {
			resp.setError(AuthConstant.ERR_APIKEY_NOT_FOUND);
		}
		return resp;
	}

}
