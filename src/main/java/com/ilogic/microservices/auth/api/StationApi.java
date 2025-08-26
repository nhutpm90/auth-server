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
import com.ilogic.microservices.auth.model.HubOperation;
import com.ilogic.microservices.auth.model.wrapper.OrderWrapper;
import com.ilogic.microservices.auth.service.OrderBookingService;

@RestController
@RequestMapping("/station")
public class StationApi {
	@Autowired
	private OrderBookingService orderBookingService;	
	
	@PreAuthorize("hasRole('LINEHAUL_STAFF') or hasRole('STATION_STAFF')")
	@GetMapping("/linehaul/orders/{hubCode}")
	public @ResponseBody ResponseWrapper getStationLinehaulOrderList(
		@PathVariable String hubCode,
		@RequestParam HubOperation operation,
		@RequestParam(defaultValue = "0") int page, 
		@RequestParam(defaultValue = "50") int size) {
		ResponseWrapper resp = new ResponseWrapper(true);
		List<OrderWrapper> orderList = 
				orderBookingService.getStationLinehaulOrderList(hubCode, operation, page, size);
		resp.setData(orderList);
		return resp;
	}
}
