package com.ilogic.microservices.auth.api;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

import com.ilogic.microservices.ResponseWrapper;
import com.ilogic.microservices.auth.model.VehicleType;
import com.ilogic.microservices.auth.service.shuttle.ShuttleService;

@RestController
@RequestMapping("/shuttle")
public class ShuttleApi {
	
	@Autowired
	ShuttleService shuttleService;
	
	@PreAuthorize("isFullyAuthenticated()")
	@GetMapping("/list")
	public @ResponseBody ResponseWrapper filterShuttleList(
			@RequestParam(required = false) String code,
			@RequestParam(required = false) VehicleType type,
			@RequestParam(required = false) String managedBy) {
		ResponseWrapper resp = new ResponseWrapper(true);
		resp.setData(shuttleService.filterShuttleList(code, type, managedBy));
		return resp;
	}

}
