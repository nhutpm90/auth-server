package com.ilogic.microservices.auth.api;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

import com.ilogic.microservices.ResponseWrapper;
import com.ilogic.microservices.auth.service.audit.OrderTrackingService;

@RestController
@RequestMapping("/orders/tracking")
public class OrderTrackingApi {
	@Autowired
	OrderTrackingService orderTrackingService;
	
	@GetMapping("/{orderCode}")
	public @ResponseBody ResponseWrapper orderTracking(@PathVariable String orderCode){
		ResponseWrapper resp = new ResponseWrapper(true);	
		resp.setData(orderTrackingService.findByOrderCode(orderCode, false));
		return resp;
	}
}
