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

import com.google.maps.model.GeocodingResult;
import com.ilogic.microservices.ResponseWrapper;
import com.ilogic.microservices.auth.service.AreaCodeService;
import com.ilogic.microservices.auth.service.DistrictService;
import com.ilogic.microservices.auth.service.LocationService;
import com.ilogic.microservices.auth.service.WardService;
import com.ilogic.microservices.auth.service.map.GoogleMapService;
import com.ilogic.microservices.model.location.WardLevel;

@RestController
@PreAuthorize("hasRole('ADMIN') or hasRole('LOG_MANAGER') or hasRole('OPERATION_MANAGER') or hasRole('OPERATION_STAFF') or hasRole('CS_MANAGER') or hasRole('CS_STAFF')")
@RequestMapping("/operation/location")
public class OperationLocationApi {	
	
	@Autowired
	GoogleMapService googleMapService;
	
	@Autowired
	LocationService locationService;
	
	@Autowired
	AreaCodeService areaService;
	
	@Autowired
	DistrictService districtService;
	
	@Autowired
	WardService wardService;

	@GetMapping("/address/gmap")
	public @ResponseBody ResponseWrapper extractAddress(
		@RequestParam String address) {
		ResponseWrapper resp = new ResponseWrapper(true);		
		GeocodingResult parsedAddress = googleMapService.parseAddress(address);
		resp.setData(parsedAddress);
		return resp;
	}
	
	@PostMapping("/address")
	public @ResponseBody ResponseWrapper saveAddress(
		@RequestParam String address,
		@RequestParam Double lat,
		@RequestParam Double lng,
		@RequestParam String placeName,
		@RequestParam String street,
		@RequestParam String level1,
		@RequestParam String level2) {
		ResponseWrapper resp = new ResponseWrapper(true);		
		resp.setData(locationService.saveLocation(placeName, address, lat, lng,
				street, level1, level2));
		return resp;
	}
	
	@PostMapping("/province/{provinceCode}")
	public @ResponseBody ResponseWrapper saveProvince(
		@PathVariable String provinceCode,
		@RequestParam String province,
		@RequestParam String unaccentProvince) {
		ResponseWrapper resp = new ResponseWrapper(true);		
		resp.setData(areaService.saveProvince(provinceCode, province, unaccentProvince));
		return resp;
	}
	
	@PostMapping("/district/{districtId}")
	public @ResponseBody ResponseWrapper saveDistrict(
		@PathVariable Long districtId,
		@RequestParam String district,
		@RequestParam String unaccentDistrict,
		@RequestParam(required=false) WardLevel wardLevel,
		@RequestParam(required=false) String zoneCode,
		@RequestParam(required=false) String hubCode) {
		ResponseWrapper resp = new ResponseWrapper(true);		
		resp.setData(districtService.saveDistrict(districtId, district, unaccentDistrict, 
				wardLevel, zoneCode, hubCode));
		return resp;
	}
	
	@PostMapping("/ward/{wardId}")
	public @ResponseBody ResponseWrapper saveWard(
		@PathVariable Long wardId,
		@RequestParam String ward,
		@RequestParam String unaccentWard) {
		ResponseWrapper resp = new ResponseWrapper(true);		
		resp.setData(wardService.saveWard(wardId, ward, unaccentWard));
		return resp;
	}
	
	@GetMapping("/list")
	public @ResponseBody ResponseWrapper filterAddress(
		@RequestParam(required=false) String text,
		@RequestParam(required=false) String level2,
		@RequestParam(required=false) String level1,
		@RequestParam int page,
		@RequestParam int size) {
		ResponseWrapper resp = new ResponseWrapper(true);		
		resp.setData(locationService.filterLocations(text, 
				level2, level1, page, size));
		return resp;
	}

}