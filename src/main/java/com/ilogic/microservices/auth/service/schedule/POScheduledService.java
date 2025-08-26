package com.ilogic.microservices.auth.service.schedule;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.context.config.annotation.RefreshScope;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import com.ilogic.microservices.auth.model.Role;
import com.ilogic.microservices.auth.model.order.OrderBooking;
import com.ilogic.microservices.auth.repo.order.OrderBookingRepo;
import com.ilogic.microservices.auth.service.OrderBookingService;
import com.ilogic.microservices.auth.service.external.ExternalDeliveryService;
import com.ilogic.microservices.auth.util.AuthConstant;
import com.ilogic.microservices.auth.util.RestUtil;
import com.ilogic.microservices.model.order.OrderStatus;
import com.ilogic.microservices.model.order.OrderType;

@RefreshScope
@Service
public class POScheduledService {
	// The logger
	private static Logger logger = LoggerFactory
			.getLogger(POScheduledService.class);
	
	@Autowired
	private OrderBookingRepo orderBookingRepo;
	
	@Autowired
	private OrderBookingService orderBookingService;
	
	@Autowired
	private RestUtil restUtil;
	
	@Value("${po.retry.limit}")
    private int retryLimit;	
		
	@Value("${po.dispatching.seconds}")
    private int dispatchingSeconds;		

	@Value("${max.dispatching.orders}")
    private int maxDispatchingOrders;
	
	@Autowired
	private ExternalDeliveryService externalDeliveryService;
	
	public int getDispatchingSeconds() {
		return dispatchingSeconds;
	}

	public void setDispatchingSeconds(int dispatchingSeconds) {
		this.dispatchingSeconds = dispatchingSeconds;
	}

	public void dispatchOrders() {
//		orderBookingService.foDispatchFailedOrder(dispatchingSeconds, OrderType.FO);
		this.dispatchNewOrder();
//		this.dispatchOthers();        
    } 
	
	private void dispatchNewOrder() {
	  	PageRequest pageRequest = new PageRequest(0, this.maxDispatchingOrders,
				Sort.Direction.ASC, "updated");
        List<OrderBooking> ordList = orderBookingRepo.dispatchNewOrders(
        		OrderStatus.PO_SUBMITTED, OrderType.PO, this.retryLimit, pageRequest);
        logger.info("POScheduledService:: dispatchNewOrder:: ordList:: size:: {}", ordList.size());
    	this.dispatch(ordList);
	}
	
//	private void dispatchOthers() {
//	    PageRequest pageRequest = new PageRequest(0, this.maxDispatchingOrders,
//				Sort.Direction.ASC, "updated");
//        OrderStatus[] dList = { 
//        		OrderStatus.FO_AT_HUB, 
//        		OrderStatus.FO_DISPATCHED_FAIL};
//        List<OrderBooking> ordList = orderBookingRepo.dispatchOthers(
//        		Arrays.asList(dList), OrderType.FO, this.retryLimit, pageRequest);
//        this.dispatch(ordList);     
//	}
	
	private void dispatch(List<OrderBooking> ordList) {
		String driver = "0856618882";
		for (OrderBooking ord: ordList){
    		// Update retry count
    		ord.increaseRetryCount();
    		ord = orderBookingRepo.save(ord);    
    		// Try to dispatch again
    		if (ord.getRetryCount() < this.retryLimit) {
    			logger.info("POScheduledService:: dispatch:: dispatched - order {}", ord.getOrderCode());
    			this.externalDeliveryService.assignDriver(ord.getId(), ord.getOrderCode(), OrderStatus.PO_DISPATCHED, 
    					driver, Role.ROLE_DRIVER_STAFF, AuthConstant.ILOGIC_SYSTEM, "", ord.getOrderStatus());
    		} else if (OrderStatus.PO_DISPATCHED_FAIL.equals(ord.getOrderStatus())
    				&& StringUtils.isEmpty(ord.getPickupHubCode())) {
    			logger.info("POScheduledService:: dispatch:: dispatch failed:: rejected by system - order {}", ord.getOrderCode());
    			ord.setOrderStatus(OrderStatus.PO_REJECTED_BY_SYSTEM);
    			ord.setUpdatedBy(AuthConstant.ILOGIC_SYSTEM);
    			orderBookingRepo.save(ord);
    		} 
    	}
	}
	
//	private void findDriver(OrderBooking ord){   
//		// Deliver to Receiver
//		boolean collectCod = (ord.getCodAmount() > 0) && (StringUtils.isEmpty(ord.getDropOffHubCode()));
//		boolean collectFee = !ord.getPaidBySender(); 
//		// Dispatching 	
//		restUtil.findDriverTask(ord, 
//				ord.getPickupLocation().getLat(),
//				ord.getPickupLocation().getLng(),
//				ord.getPickupLocation().getAddress(),
//				ord.getDropOffLocation().getAddress(),
//				ord.getDriverEarning(),
//				OrderStatus.FO_DISPATCHED,
//				OrderStatus.FO_DISPATCHED_FAIL,
//				collectFee, collectCod);  
//	}
}