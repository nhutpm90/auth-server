package com.ilogic.microservices.auth.api;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

import com.ilogic.microservices.ResponseWrapper;
import com.ilogic.microservices.auth.model.Role;
import com.ilogic.microservices.auth.model.wrapper.AppInfoWrapper;
import com.ilogic.microservices.auth.service.AccountService;
import com.ilogic.microservices.auth.service.DriverService;
import com.ilogic.microservices.auth.service.OrderBookingService;
import com.ilogic.microservices.auth.service.app.AppInfoService;
import com.ilogic.microservices.auth.service.audit.ActionTrackingService;
import com.ilogic.microservices.auth.service.dispatching.DispatchingService;
import com.ilogic.microservices.auth.util.AuthConstant;
import com.ilogic.microservices.model.audit.ActionType;
import com.ilogic.microservices.model.order.OrderStatus;
import com.ilogic.microservices.model.order.OrderType;

@RestController
@RequestMapping("/system")
public class SystemApi {
	// The logger
	private static Logger logger = LoggerFactory.getLogger(SystemApi.class);
	
	@Autowired
	ActionTrackingService auditService;
	
	@Autowired
	DriverService driverService;
	
	@Autowired
	OrderBookingService orderBookingService;
	
	@Autowired
	DispatchingService dispatchingService;
	
	@Autowired
	AccountService accountService;
	
	@Autowired
	AppInfoService appInfoService;
	
	@PostMapping("/order/{id}")
	public @ResponseBody ResponseWrapper changeOrderStatus(
		@PathVariable Long id,
		@RequestParam(defaultValue = "FO_DISPATCHED") OrderStatus status,
		@RequestParam(required = false, defaultValue = "") String assignee) {
		//logger.info("System changes order ... ID {} - status {} - assignee {}", 
		//		id, status, assignee);
		ResponseWrapper resp = new ResponseWrapper(true);
		try {
			boolean makeChange = orderBookingService.canMakeChange(status, Role.ROLE_SYSTEM);
			String errorCode = AuthConstant.ERR_NOPERMISSION;
			if (makeChange) {
				errorCode = dispatchingService.dispatchedOrder(id, status, assignee);
			} 
			if (errorCode != null) {
				resp.setError(errorCode);
			} else {
				resp.setData(status);
			}
		} catch (Exception ex) {
			resp.setError(AuthConstant.ERR_UNKNOWN);
			logger.error("Change order status by system", ex);
		}
		return resp;
	}
	
	
	@PostMapping("/filter/drivers")
	public @ResponseBody ResponseWrapper filterDispatchingDrivers(
		@RequestParam OrderType	orderType,
		@RequestParam List<String> driverList,
		@RequestParam(defaultValue = "0") Long totalFee,
		@RequestParam(defaultValue = "0") Long codAmount) {
		ResponseWrapper resp = new ResponseWrapper(true);		
		try {
			String filtered = driverService
					.filterDispatchingDrivers(orderType, driverList, totalFee, codAmount);
			resp.setData(filtered);
		} catch (Exception ex) {
			resp.setError(AuthConstant.ERR_UNKNOWN);
			logger.error("Filter drivers by system", ex);
		}
		return resp;
	}
	
	@PostMapping("/audit")
	public @ResponseBody ResponseWrapper auditAction(
			@RequestParam ActionType actionType,
			@RequestParam(required = false, defaultValue = "") String phoneNumber,
			@RequestParam String content,
			@RequestParam(required = false, defaultValue = "") String result,
			@RequestParam(required = false, defaultValue = "") String actedBy){
		ResponseWrapper resp = new ResponseWrapper(true);
		resp.setData(auditService.saveAction(actionType, phoneNumber, content, result, actedBy));
		return resp;
	}	
	
	@GetMapping("/status")
	public @ResponseBody ResponseWrapper getSystemStatus() {
		ResponseWrapper resp = new ResponseWrapper(true);
		AppInfoWrapper app = appInfoService.getSystemInfo();
		if (app != null) {
			resp.setData(app);
		} else {
			resp.setError(AuthConstant.ERR_NO_ENTITY);
		}
		return resp;
	}
}
