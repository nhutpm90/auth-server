package com.ilogic.microservices.auth.api;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

import com.ilogic.microservices.ResponseWrapper;
import com.ilogic.microservices.model.audit.ActionType;
import com.ilogic.microservices.auth.service.audit.ActionTrackingService;

@RestController
@PreAuthorize("hasRole('ADMIN') or hasRole('LOG_MANAGER') or hasRole('OPERATION_MANAGER')")
@RequestMapping("/operation/audit")
public class OperationAuditApi {
	@Autowired
	private ActionTrackingService auditService;

	@GetMapping("/action")
	public @ResponseBody ResponseWrapper filterActionTracking(
		@RequestParam(required = false) ActionType actionType,
		@RequestParam(required = false) String actedBy,
		@RequestParam(required = false) String keyword,
		@RequestParam(defaultValue = "0") int page, 
		@RequestParam(defaultValue = "50") int size) {
		ResponseWrapper resp = new ResponseWrapper(true);		
		resp.setData(auditService.filterActionTracking(actionType, actedBy, keyword, null, page, size));
		return resp;
	}	

}