package com.ilogic.microservices.auth.api;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

import com.ilogic.microservices.ResponseWrapper;
import com.ilogic.microservices.auth.model.SortingOperation;
import com.ilogic.microservices.auth.model.wrapper.HubLocationWrapper;
import com.ilogic.microservices.auth.service.HubService;

@RestController
@RequestMapping("/sorting")
public class SortingApi {

	@Autowired
	HubService hubService;

	/**
	 * 
	 * @param lat
	 * @param lng
	 * @param maxDistance
	 *            Unit is km
	 * @return
	 */
	@PreAuthorize("isFullyAuthenticated()")
	@GetMapping("/nearby")
	public @ResponseBody ResponseWrapper nearbySorting(
			@RequestParam String province,
			@RequestParam Double lat, @RequestParam Double lng,
			@RequestParam(defaultValue = "5") Integer maxResult) {
		ResponseWrapper resp = new ResponseWrapper(true);
		List<HubLocationWrapper> nearbySorting = hubService.nearbySorting(province, lat, lng, maxResult);
		resp.setData(nearbySorting);
		return resp;
	}	
	
	@GetMapping("/{sortingHubCode}/orders")
	@PreAuthorize("isFullyAuthenticated()")
	public @ResponseBody ResponseWrapper getOrdersInSortingHub(
			@PathVariable(name = "sortingHubCode") String sortingHubCode,
			@RequestParam(required=false) SortingOperation type,
			@RequestParam(required=false, defaultValue = "") String orderCode,
			@RequestParam(required=false, defaultValue = "0") Integer page, 
			@RequestParam(required=false, defaultValue = "50") Integer size) {
		ResponseWrapper resp = new ResponseWrapper(true);
		resp.setData(hubService.getOrderListBySortingCode(sortingHubCode, type, orderCode, page, size));
		return resp;
	}
}
