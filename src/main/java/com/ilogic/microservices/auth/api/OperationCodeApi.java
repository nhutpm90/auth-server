package com.ilogic.microservices.auth.api;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

import com.ilogic.microservices.ResponseWrapper;
import com.ilogic.microservices.auth.service.KeyService;
import com.ilogic.microservices.auth.service.stamp.StampService;

@RestController
@PreAuthorize("hasRole('ADMIN') or hasRole('LOG_MANAGER') or hasRole('OPERATION_MANAGER') or hasRole('OPERATION_STAFF') or hasRole('CS_MANAGER') or hasRole('CS_STAFF')")
@RequestMapping("/operation/code")
public class OperationCodeApi {
	
	@Autowired
	KeyService keyService;
	
	@Autowired
	StampService stampService;

	/**
	 * Generate QRCode of box 
	 */	
	@GetMapping("/stamp")
	public @ResponseBody ResponseWrapper generateStampLabel(
			@RequestParam String licensePlate,
			@RequestParam String type,
			@RequestParam int numLabel) {
		ResponseWrapper resp = new ResponseWrapper(true);
		resp.setData(keyService.generateStampLabel(licensePlate, type, numLabel));
		return resp;
	}
	
	@GetMapping("/stamp/filter")
	public @ResponseBody ResponseWrapper searchStampLabel(
			@RequestParam(required = false) String keyword,
			@RequestParam(required = false) Boolean available,
			@RequestParam(defaultValue = "0") int page, 
			@RequestParam(defaultValue = "50") int size) {
		ResponseWrapper resp = new ResponseWrapper(true);
		resp.setData(stampService.filterStamp(keyword, available, page, size));
		return resp;
	}
}
