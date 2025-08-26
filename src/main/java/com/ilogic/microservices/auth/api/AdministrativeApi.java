package com.ilogic.microservices.auth.api;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

import com.ilogic.microservices.ResponseWrapper;
import com.ilogic.microservices.auth.service.DistrictService;
import com.ilogic.microservices.auth.service.WardService;

@RestController
@PreAuthorize("isFullyAuthenticated()")
@RequestMapping("/administrative ")
public class AdministrativeApi {
	@Autowired
	DistrictService districtService;
	
	@Autowired
	WardService wardService;	
	
	@GetMapping("/district")
	public @ResponseBody ResponseWrapper getActiveDistrict(
			@RequestParam String province) {
		ResponseWrapper resp = new ResponseWrapper(true);
        resp.setData(districtService.getActiveDistrict(province));
		return resp;
	}
	
	@GetMapping("/ward")
	public @ResponseBody ResponseWrapper getActiveWard(
			@RequestParam Long districtId) {
		ResponseWrapper resp = new ResponseWrapper(true);
        resp.setData(wardService.getActiveWard(districtId));
		return resp;
	}
	
	
}
