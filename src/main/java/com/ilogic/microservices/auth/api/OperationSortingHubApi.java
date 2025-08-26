package com.ilogic.microservices.auth.api;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

import com.ilogic.microservices.ResponseWrapper;
import com.ilogic.microservices.auth.service.SortingHubService;

@RestController
@PreAuthorize("hasRole('ADMIN') or hasRole('LOG_MANAGER') or hasRole('OPERATION_MANAGER') or hasRole('OPERATION_STAFF') or hasRole('CS_MANAGER') or hasRole('CS_STAFF')")
@RequestMapping("/operation/sorting")
public class OperationSortingHubApi {
	@Autowired
	SortingHubService sortingService;	

    @GetMapping("/list")
	public @ResponseBody ResponseWrapper filterSorting(
			@RequestParam(required = false) String code,
			@RequestParam(required = false) String name,
			@RequestParam(required = false) String address,
			@RequestParam(required = false) Boolean active,
			@RequestParam(defaultValue = "0") int page, 
			@RequestParam(defaultValue = "50") int size) {
		ResponseWrapper resp = new ResponseWrapper(true);
		resp.setData(
				sortingService.filterSorting(code, name, address, active, page, size));
		return resp;
	}
	
	@PostMapping("/{code}")
	public @ResponseBody ResponseWrapper updateSorting(
			@PathVariable String code,
			@RequestParam String name,
			@RequestParam String address,
			@RequestParam String areaCode,
			@RequestParam Boolean active) {
		ResponseWrapper resp = new ResponseWrapper(true);
		resp.setData(
				sortingService.saveSortingHub(code, name, address, areaCode, active));
		return resp;
	}
	
	@PostMapping
	public @ResponseBody ResponseWrapper newSorting(
			@RequestParam String name,
			@RequestParam String address,
			@RequestParam String areaCode,
			@RequestParam Boolean active) {
		ResponseWrapper resp = new ResponseWrapper(true);
		resp.setData(
				sortingService.saveSortingHub(null, name, address, areaCode, active));
		return resp;
	}
}
