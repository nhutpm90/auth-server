package com.ilogic.microservices.auth.service;

import javax.persistence.EntityNotFoundException;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.ilogic.microservices.auth.model.wrapper.HubDetailWrapper;
import com.ilogic.microservices.auth.model.wrapper.OrderDetailWrapper;
import com.ilogic.microservices.auth.model.wrapper.SearchInfoWrapper;
import com.ilogic.microservices.auth.util.AuthConstant;

@Service
public class CommonService {
	
	@Autowired
	private HubService hubService;
	
	@Autowired
	private OrderBookingService orderService;

	public SearchInfoWrapper searchInfo(String code) {
		if (code == null) {
			// No code information
			return null;
		}		
		code = code.trim();
		if (code.isEmpty()) {
			// No code information
			return null;
		}
		
		SearchInfoWrapper wrp = null;
		if (code.startsWith("ILG")) {
			OrderDetailWrapper ord = orderService.orderDetailByOrderCode(code);
			if (ord != null) {				
				wrp = new SearchInfoWrapper(AuthConstant.ORDER, ord);
			}			
		} else {
			try {
				HubDetailWrapper hub = hubService.getDetailByHubCode(code);
				wrp = new SearchInfoWrapper(AuthConstant.HUB, hub);			
			} catch (EntityNotFoundException ex) {
				// No entity
			}
		}
		return wrp;		
	}
}
