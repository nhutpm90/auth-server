package com.ilogic.microservices.auth.service.schedule;

import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.context.config.annotation.RefreshScope;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import com.ilogic.microservices.auth.model.order.OrderBooking;
import com.ilogic.microservices.auth.repo.order.OrderBookingRepo;
import com.ilogic.microservices.auth.service.OrderBookingService;
import com.ilogic.microservices.auth.util.AuthConstant;
import com.ilogic.microservices.auth.util.DateUtil;
import com.ilogic.microservices.auth.util.RestUtil;
import com.ilogic.microservices.model.order.OrderStatus;
import com.ilogic.microservices.model.order.OrderType;

@RefreshScope
@Service
public class ExternalFOScheduledService {
	// The logger
	private static Logger logger = LoggerFactory
			.getLogger(ExternalFOScheduledService.class);
	
	@Autowired
	private OrderBookingRepo orderBookingRepo;
	
	@Autowired
	private OrderBookingService orderBookingService;
	
	@Autowired
	private RestUtil restUtil;
	
	@Value("${external.fo.retry.limit}")
    private int retryLimit;	
	
	@Value("${external.fo.dispatching.seconds}")
    private int dispatchingSeconds;		
	
	@Value("${external.fo.scheduledDispatch.minutes:30}")
	private long scheduledDispatch;	

	@Value("${external.max.dispatching.orders}")
    private int maxDispatchingOrders;
	
	public int getRetryLimit() {
		return retryLimit;
	}

	public void setRetryLimit(int retryLimit) {
		this.retryLimit = retryLimit;
	}

	public int getDispatchingSeconds() {
		return dispatchingSeconds;
	}

	public void setDispatchingSeconds(int dispatchingSeconds) {
		this.dispatchingSeconds = dispatchingSeconds;
	}

	public int getMaxDispatchingOrders() {
		return maxDispatchingOrders;
	}

	public void setMaxDispatchingOrders(int maxDispatchingOrders) {
		this.maxDispatchingOrders = maxDispatchingOrders;
	}

	public void dispatchOrders() {		
		orderBookingService.foDispatchFailedOrder(dispatchingSeconds, OrderType.EXTERNAL_FO);	
		this.dispatchNewOrder();
		this.dispatchOthers();        
    }  
	
	private void dispatchNewOrder(){
		PageRequest pageRequest = new PageRequest(0, this.maxDispatchingOrders,
					Sort.Direction.ASC, "updated");
        List<OrderBooking> ordList = orderBookingRepo.dispatchNewOrders(
        		OrderStatus.FO_SUBMITTED, OrderType.EXTERNAL_FO, this.retryLimit, pageRequest);
        // For testing
        String txt = ordList.stream().map(o -> o.getOrderCode()).collect(Collectors.joining(","));
        logger.info("Filter SUBMITTED orders {} - maxDispatchingOrders {} - retryLimit {}", 
        		txt, this.maxDispatchingOrders, this.retryLimit);	        
		ordList = ordList.stream() 
			 .filter(o -> !((o.getPreferredPickupTime() != null)
     			&& DateUtil.getDifferenceMinutes(new Date(), o.getPreferredPickupTime()) > this.scheduledDispatch))
             .collect(Collectors.toList());   
    	this.dispatch(ordList);
	}
	
	private void dispatchOthers(){
		PageRequest pageRequest = new PageRequest(0, this.maxDispatchingOrders,
				Sort.Direction.ASC, "updated");
	    OrderStatus[] dList = { 
	    		OrderStatus.FO_AT_HUB, 
	    		OrderStatus.FO_DISPATCHED_FAIL};
	    List<OrderBooking> ordList = orderBookingRepo.dispatchOthers(
	    		Arrays.asList(dList), OrderType.EXTERNAL_FO, this.retryLimit, pageRequest);
	    // For testing
	    String txt = ordList.stream().map(o -> o.getOrderCode()).collect(Collectors.joining(","));
	    logger.info("Filter AT_HUB & DISPATCHED_FAIL orders {} - maxDispatchingOrders {} - retryLimit {}", 
	    		txt, this.maxDispatchingOrders, this.retryLimit);
	    this.dispatch(ordList);
	}
	
	private void dispatch(List<OrderBooking> ordList){
		logger.info("Dispatching orders ... #orders: {}", ordList.size());      
    	for (OrderBooking ord: ordList){
    		// Update retry count
    		ord.increaseRetryCount();
    		ord = orderBookingRepo.save(ord);    
    		// Try to dispatch again
    		if (ord.getRetryCount() < this.retryLimit) {
    			findDriver(ord);
    		} else if (OrderStatus.FO_DISPATCHED_FAIL.equals(ord.getOrderStatus())
    				&& StringUtils.isEmpty(ord.getPickupHubCode())){
    			// Reject due to over retryLimit times
    			// Not reject order picked up at Hub 
    			orderBookingService.changeOrderStatus(ord.getId(), OrderStatus.FO_REJECTED_BY_SYSTEM, 
    					"", null, AuthConstant.ILOGIC_SYSTEM, "", 
    					false, false, null, null, null, false);
    		} 
    	}
	}
	
	private void findDriver(OrderBooking ord){   
		// Deliver to Receiver
		boolean collectCod = (ord.getCodAmount() > 0) && (StringUtils.isEmpty(ord.getDropOffHubCode()));
		boolean collectFee = !ord.getPaidBySender(); 
		// Dispatching 	
		restUtil.findDriverTask(ord, 
				ord.getPickupLocation().getLat(),
				ord.getPickupLocation().getLng(),
				ord.getPickupLocation().getAddress(),
				ord.getDropOffLocation().getAddress(),
				ord.getDriverEarning(),
				OrderStatus.FO_DISPATCHED,
				OrderStatus.FO_DISPATCHED_FAIL,
				collectFee, collectCod);  
	}
}