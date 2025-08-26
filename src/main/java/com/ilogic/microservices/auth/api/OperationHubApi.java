package com.ilogic.microservices.auth.api;

import java.util.List;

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
import com.ilogic.microservices.auth.model.HubType;
import com.ilogic.microservices.auth.model.wrapper.HubDetailWrapper;
import com.ilogic.microservices.auth.service.HubService;

@RestController
@PreAuthorize("hasRole('ADMIN') or hasRole('LOCKER_MANAGER') or hasRole('LOG_MANAGER') or hasRole('OPERATION_MANAGER') or hasRole('OPERATION_STAFF') or hasRole('CS_MANAGER') or hasRole('CS_STAFF') or hasRole('MARKETING')")
@RequestMapping("/operation/hub")
public class OperationHubApi {
	@Autowired
	HubService hubService;	

	/**
	 * Filter list of Hubs 
	 * @param hubType
	 * @return
	 */	
	@GetMapping("/list")
	public @ResponseBody ResponseWrapper filterHubs(
			@RequestParam(required = false) Boolean monitor,
			@RequestParam(required = false) String hubCode,
			@RequestParam(required = false) HubType hubType,
			@RequestParam(required = false) String address,
			@RequestParam(required = false) Boolean isActive,
			@RequestParam(defaultValue = "false") Boolean checkCam,
			@RequestParam(defaultValue = "0") int page, 
			@RequestParam(defaultValue = "50") int size) {
		ResponseWrapper resp = new ResponseWrapper(true);
		List<HubDetailWrapper> hubs = hubService.filterOperationHubs(monitor, hubCode, hubType, address, isActive, page, size);
		if(checkCam) {
			for(HubDetailWrapper hub : hubs ) {
				hub.setCam1OpenPort(hubService.checkOpenPort(hub.getHub().getIpAddress(),hub.getHub().getCamPort1()));
				hub.setCam2OpenPort(hubService.checkOpenPort(hub.getHub().getIpAddress(),hub.getHub().getCamPort2()));
			}
		}
		resp.setData(hubs);
		return resp;
	}
	
	@PostMapping("/zone/{code}")
	public @ResponseBody ResponseWrapper updateWorkingZone(
			@PathVariable String code,
			@RequestParam List<String> zoneList) {
		ResponseWrapper resp = new ResponseWrapper(true);
		resp.setData(hubService.updateWorkingZone(code, zoneList));
		return resp;
	}
	
	@GetMapping("/monitor-locker")
	public @ResponseBody ResponseWrapper filterHubsMonitor(
			@RequestParam(required = false) String name) {
		ResponseWrapper resp = new ResponseWrapper(true);
		resp.setData(hubService.filterOperationHubsMonitor(name));
		return resp;
	}
}
