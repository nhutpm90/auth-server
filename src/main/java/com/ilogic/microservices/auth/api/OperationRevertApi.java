package com.ilogic.microservices.auth.api;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

import com.ilogic.microservices.ResponseWrapper;
import com.ilogic.microservices.auth.service.HubService;
import com.ilogic.microservices.auth.service.revert.RevertPartnerService;

@RestController
@PreAuthorize("hasRole('ADMIN') or hasRole('LOG_MANAGER') or hasRole('OPERATION_MANAGER') or hasRole('OPERATION_STAFF') or hasRole('CS_MANAGER') or hasRole('CS_STAFF')")
@RequestMapping("/operation/revert")
public class OperationRevertApi {
	@Autowired
	private RevertPartnerService revertService;
	
	@Autowired
	private HubService hubService;
	
	@GetMapping("/filter")
	public @ResponseBody ResponseWrapper filterRevertAddresses(
		@RequestParam(defaultValue = "0") int page, 
		@RequestParam(defaultValue = "50") int size,
		@RequestParam(required = false) String serviceId) {
		ResponseWrapper resp = new ResponseWrapper(true);		
		resp.setData(revertService.filterRevertAddresses(serviceId, page, size));
		return resp;
	}
	
	@GetMapping("/lostFoundAddress")
	public @ResponseBody ResponseWrapper lostFoundAddresses(
		@RequestParam(required = false) String keyword) {
		ResponseWrapper resp = new ResponseWrapper(true);		
		resp.setData(hubService.lostFoundAddresses(keyword));
		return resp;
	}
	
	@PostMapping("/save")
	public @ResponseBody ResponseWrapper saveRevertAddress(
		@RequestParam String serviceId,
		@RequestParam Long locationId,
		@RequestParam String revertAddress) {
		ResponseWrapper resp = new ResponseWrapper(true);		
		resp.setData(revertService.save(serviceId, locationId, revertAddress));
		return resp;
	}
}