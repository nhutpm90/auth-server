package com.ilogic.microservices.auth.api;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

import com.ilogic.microservices.ResponseWrapper;
import com.ilogic.microservices.auth.model.VehicleType;
import com.ilogic.microservices.auth.service.route.RouteService;

@RestController
@PreAuthorize("hasRole('ADMIN') or hasRole('LOG_MANAGER') or hasRole('OPERATION_MANAGER') or hasRole('OPERATION_STAFF') or hasRole('CS_MANAGER') or hasRole('CS_STAFF')")
@RequestMapping("/operation/route")
public class OperationRouteApi {	
	
	@Autowired
	RouteService routeService;

	@GetMapping("/filter")
	public @ResponseBody ResponseWrapper filterRoutes(
		@RequestParam(required = false) String source,
		@RequestParam(required = false) String destination,
		@RequestParam(required = false) String provider,
		@RequestParam(required = false) Boolean active,
		@RequestParam int page,
		@RequestParam int size) {
		ResponseWrapper resp = new ResponseWrapper(true);		
		resp.setData(routeService.filterRoutes(source, destination, provider, active,
				page, size));
		return resp;
	}
	
	@PostMapping("/save")
	public @ResponseBody ResponseWrapper saveRoute(
		@RequestParam(required = false) Long id,
		@RequestParam String source, 
		@RequestParam String destination,
		@RequestParam String provider,
		@RequestParam(required = false) Long pricing, 
		@RequestParam(required = false) Long deliverToHomeFee,
		@RequestParam(required = false) String cutoffTime,
		@RequestParam(required = false) Long srcLocationId, 
		@RequestParam(required = false) Long desLocationId,
		@RequestParam(required = false) Long distance,
		@RequestParam(required = false) VehicleType vehicleType, 
		@RequestParam(required = false) List<Long> stopPoints, 
		@RequestParam Boolean active) {
		ResponseWrapper resp = new ResponseWrapper(true);		
		resp.setData(routeService.saveRoute(id, source, destination, stopPoints,
				pricing, deliverToHomeFee, cutoffTime, 
				srcLocationId, desLocationId, distance, provider, vehicleType, active));
		return resp;
	}
	
	@GetMapping("/stop/filter")
	public @ResponseBody ResponseWrapper filterRouteStop(
		@RequestParam(required = false) String stopName,
		@RequestParam int page,
		@RequestParam int size) {
		ResponseWrapper resp = new ResponseWrapper(true);		
		resp.setData(routeService.filterRouteStop(stopName, page, size));
		return resp;
	}
}