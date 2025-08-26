package com.ilogic.microservices.auth.api;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

import com.ilogic.microservices.ResponseWrapper;
import com.ilogic.microservices.auth.service.BoxTokenService;
import com.ilogic.microservices.auth.service.HubService;
import com.ilogic.microservices.auth.service.exception.BoxException;

@RestController
@PreAuthorize("hasRole('ADMIN') or hasRole('SHUTTLE_STAFF') or hasRole('LINEHAUL_STAFF') or hasRole('SORTING_STAFF') or hasRole('STATION_STAFF')")
@RequestMapping("/staff/locker")
public class StaffLockerApi {

	@Autowired
	HubService hubService;	
	
	@Autowired
	BoxTokenService boxTokenService;	
	
	@GetMapping("/overtime/{hubCode}")
	public @ResponseBody ResponseWrapper overtimeOrders(
			@PathVariable(name = "hubCode") String hubCode ){
		ResponseWrapper resp = new ResponseWrapper(true);
		resp.setData(hubService.overtimeOrders(hubCode));
		return resp;
	}
	
	@GetMapping("/overtime/token/{hubCode}")
	public @ResponseBody ResponseWrapper returnOvertimeOrders(
			@PathVariable(name = "hubCode") String hubCode){
		ResponseWrapper resp = new ResponseWrapper(true);
		resp.setData(hubService.generateReturnedToken(hubCode));
		return resp;
	}
	
	@GetMapping("/token/{hubCode}/{orderCode}")
	public @ResponseBody ResponseWrapper getReturnedToken(
			@PathVariable(name = "hubCode") String hubCode,
			@PathVariable(name = "orderCode") String orderCode){
		ResponseWrapper resp = new ResponseWrapper(true);
		try {
			resp.setData(boxTokenService.generateReturnedToken(hubCode, orderCode));
		} catch (BoxException bex) {
			resp.setError(bex.getErrorCode());
		}
		return resp;
    }	
	
	/**
	 * Only enable to clean up empty boxes.
	 * @param hubCode
	 * @return
	 */
	@GetMapping("/clean/{hubCode}")
	public @ResponseBody ResponseWrapper cleanUpLocker(
			@PathVariable(name = "hubCode") String hubCode){
		ResponseWrapper resp = new ResponseWrapper(true);
		resp.setData(hubService.cleanUpLocker(hubCode));
		return resp;
	}
}
