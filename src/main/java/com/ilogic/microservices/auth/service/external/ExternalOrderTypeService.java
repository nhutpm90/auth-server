package com.ilogic.microservices.auth.service.external;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.ilogic.microservices.auth.model.external.ExternalOrderType;
import com.ilogic.microservices.auth.repo.externalapikey.ExternalOrderTypeRepo;
import com.ilogic.microservices.model.order.OrderType;

/**
 * Configure order type used by a partner/service ID 
 */
@Service
public class ExternalOrderTypeService {
	// The logger
	private static Logger logger = LoggerFactory.getLogger(ExternalOrderTypeService.class);
	
	@Autowired
	ExternalOrderTypeRepo orderTypeRepo;
	
	public ExternalOrderType save(String serviceId, OrderType orderType) {
		logger.info("Save associated order type: serviceId {} - orderType {}",
				serviceId, orderType);
		ExternalOrderType ot = this.getOrderType(serviceId, orderType);
		if (ot == null) {
			ot = new ExternalOrderType();
			ot.setServiceId(serviceId);
			ot.setOrderType(orderType);
			return orderTypeRepo.save(ot);
		}
		return ot;
	}
	
	private ExternalOrderType getOrderType(String serviceId, OrderType orderType){
		return orderTypeRepo.findByServiceIdAndOrderType(serviceId, orderType);
	}
}
