package com.ilogic.microservices.auth.service.schedule;

import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

import javax.transaction.Transactional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.context.config.annotation.RefreshScope;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import com.ilogic.microservices.auth.model.order.MileInfo;
import com.ilogic.microservices.auth.model.order.OrderBooking;
import com.ilogic.microservices.auth.model.pricing.MileType;
import com.ilogic.microservices.auth.repo.order.OrderBookingRepo;
import com.ilogic.microservices.auth.service.OrderBookingService;
import com.ilogic.microservices.auth.util.AuthConstant;
import com.ilogic.microservices.auth.util.DateUtil;
import com.ilogic.microservices.auth.util.RestUtil;
import com.ilogic.microservices.model.order.OrderStatus;
import com.ilogic.microservices.model.order.OrderType;

@RefreshScope
@Service
public class ExternalSOEOScheduledService {
	// The logger
	private static Logger logger = LoggerFactory
			.getLogger(ExternalSOEOScheduledService.class);
	
	@Autowired
	private OrderBookingRepo orderBookingRepo;
	
	@Autowired
	private OrderBookingService orderBookingService;
	
	@Autowired
	private RestUtil restUtil;
	
	@Value("${external.so.retry.limit}")
    private int retryLimit;	
	
	@Value("${external.max.dispatching.orders}")
    private int maxDispatchingOrders;
	
	@Value("${external.eo.retry.limit}")
    private int eoRetryLimit;	
	
	@Value("${external.soeo.dispatching.seconds}")
    private int dispatchingSeconds;	
	
	@Value("${external.soeo.scheduledDispatch.minutes:30}")
	private long scheduledDispatch;	
	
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

	//@Scheduled(fixedDelayString = "${so.dispatching.seconds}000")
	@Transactional
	public void dispatchOrders() {
		this.dispatchSOOrders();
		this.dispatchEOOrders();
    } 
	
	private void dispatchSOOrders() {
		orderBookingService.soPickupDispatchFailedOrder(dispatchingSeconds, OrderType.EXTERNAL_SO);
		orderBookingService.soDispatchFailedOrder(dispatchingSeconds, OrderType.EXTERNAL_SO);
		this.dispatchNewSOOrders();
		this.dispatchOtherSOOrders();	
	}
	
	private void dispatchNewSOOrders(){
		PageRequest pageRequest = new PageRequest(0, this.maxDispatchingOrders,
				Sort.Direction.ASC, "updated");        
        List<OrderBooking> ordList = orderBookingRepo.dispatchNewOrders(
        		OrderStatus.SO_SUBMITTED, OrderType.EXTERNAL_SO, this.retryLimit, pageRequest);
    	ordList = ordList.stream() 
                .filter(o -> !((o.getPreferredPickupTime() != null)
                    			&& DateUtil.getDifferenceMinutes(new Date(), o.getPreferredPickupTime()) > this.scheduledDispatch))
                .filter(on -> !on.getCurrentMileInfo().getBusDropoff())
                .collect(Collectors.toList()); 
		this.dispatchSO(ordList);
	}
	private void dispatchOtherSOOrders(){
		PageRequest pageRequest = new PageRequest(0, this.maxDispatchingOrders,
				Sort.Direction.ASC, "updated");        
        OrderStatus[] dList = { 
        		OrderStatus.SO_AT_HUB, 
        		OrderStatus.SO_PICKUP_DISPATCHED_FAIL, 
        		OrderStatus.SO_DISPATCHED_FAIL};
        List<OrderBooking> ordList = orderBookingRepo.dispatchOthers(
        		Arrays.asList(dList), OrderType.EXTERNAL_SO, this.retryLimit, pageRequest);
    	ordList = ordList.stream()                  
    			.filter(oh -> !(OrderStatus.SO_AT_HUB.equals(oh.getOrderStatus()) 
             			&& oh.getCurrentMileInfo().getBusDropoff()))
                .filter(oh -> !(OrderStatus.SO_AT_HUB.equals(oh.getOrderStatus()) // Delivery location at Hub
	    			&& MileType.LAST_MILE.equals(oh.getCurrentMileInfo().getMileType())
	    			&& !StringUtils.isEmpty(oh.getCurrentMileInfo().getDropoffHubCode())))
                .collect(Collectors.toList()); 
		this.dispatchSO(ordList);
	}
	
	private void dispatchSO(List<OrderBooking> ordList){
		logger.info("Dispatching orders ... #orders: {}", ordList.size());      
		for (OrderBooking ord: ordList){
    		//logger.info("Scheduled task - process order {} - retryTime {}", 
    		//		ord.getOrderCode(), ord.getRetryCount());
    		// Try to dispatch again
    		if ((OrderStatus.SO_AT_HUB.equals(ord.getOrderStatus()) 
    				&& (ord.getRetryCount() < retryLimit))) { 
    			// At Hub - retry more
    			findAtHubDriver(ord);
    		} else if (ord.getRetryCount() < retryLimit) {
    			findDriver(ord);
    		} else if (OrderStatus.SO_PICKUP_DISPATCHED_FAIL.equals(ord.getOrderStatus())){ 
    			// Reject due to over retryLimit times
    			logger.warn("Over retry time - Reject order {}", ord.getOrderCode());
    			orderBookingService.changeOrderStatus(ord.getId(), OrderStatus.SO_REJECTED_BY_SYSTEM, 
    					"", null, AuthConstant.ILOGIC_SYSTEM, "", 
    					false, false, null, null, null, false);
    		} 
    	}
	}
	
	private void dispatchEOOrders() {
		orderBookingService.eoPickupDispatchFailedOrder(this.dispatchingSeconds, OrderType.EXTERNAL_EO);
		orderBookingService.eoDispatchFailedOrder(this.dispatchingSeconds, OrderType.EXTERNAL_EO); 
		this.dispatchNewEOOrders();
		this.dispatchOtherEOOrders();
	}
	
	private void dispatchNewEOOrders(){
		 PageRequest pageRequest = new PageRequest(0, this.maxDispatchingOrders,
					Sort.Direction.ASC, "updated");
         List<OrderBooking> ordList = orderBookingRepo.dispatchNewOrders(
	        		OrderStatus.EO_SUBMITTED, OrderType.EXTERNAL_EO, this.eoRetryLimit, pageRequest);
         ordList = ordList.stream() 
        		 	.filter(o -> !((o.getPreferredPickupTime() != null)
             			&& DateUtil.getDifferenceMinutes(new Date(), o.getPreferredPickupTime()) > this.scheduledDispatch))
                    .filter(on -> !on.getCurrentMileInfo().getBusDropoff())
                    .collect(Collectors.toList()); 
         this.dispatchEO(ordList);
	}
	
	private void dispatchOtherEOOrders(){
		 PageRequest pageRequest = new PageRequest(0, this.maxDispatchingOrders,
					Sort.Direction.ASC, "updated");	        
         OrderStatus[] dList = { 
        		OrderStatus.EO_AT_HUB, 
        		OrderStatus.EO_PICKUP_DISPATCHED_FAIL, 
        		OrderStatus.EO_DISPATCHED_FAIL};	        
        List<OrderBooking> ordList = orderBookingRepo.dispatchOthers(
        		Arrays.asList(dList), OrderType.EXTERNAL_EO, this.eoRetryLimit, pageRequest);
        ordList = ordList.stream() 
            .filter(oh -> !(OrderStatus.EO_AT_HUB.equals(oh.getOrderStatus()) 
            			&& oh.getCurrentMileInfo().getBusDropoff()))
            .filter(oh -> !(OrderStatus.EO_AT_HUB.equals(oh.getOrderStatus()) // Delivery location at Hub
            			&& MileType.LAST_MILE.equals(oh.getCurrentMileInfo().getMileType())
            			&& !StringUtils.isEmpty(oh.getCurrentMileInfo().getDropoffHubCode())))
            .collect(Collectors.toList()); 
	    this.dispatchEO(ordList);
	}
	
	private void dispatchEO(List<OrderBooking> ordList){
		logger.info("Dispatching orders ... #orders: {}", ordList.size());      
		for (OrderBooking ord: ordList){
    		// Try to dispatch again
     		if ((OrderStatus.EO_AT_HUB.equals(ord.getOrderStatus()) 
    				&& (ord.getRetryCount() < eoRetryLimit))) { 
    			// At Hub - retry more
    			findAtHubDriver(ord);
    		} else if (ord.getRetryCount() < eoRetryLimit) {
     			findDriver(ord);
     		} else if (OrderStatus.EO_PICKUP_DISPATCHED_FAIL.equals(ord.getOrderStatus())){ 
    			// Reject due to over retryLimit times
    			logger.warn("Over retry time - Reject order {}", ord.getOrderCode());
    			orderBookingService.changeOrderStatus(ord.getId(), OrderStatus.EO_REJECTED_BY_SYSTEM, 
    					"", null, AuthConstant.ILOGIC_SYSTEM, "", 
    					false, false, null, null, null, false);
    		} 
    	}
	}
	
	private void findDriver(OrderBooking ord) {
		// Update retry count
		ord.increaseRetryCount();
		ord = orderBookingRepo.save(ord);       
		
		// Dispatching 	        		
		MileInfo info = ord.getCurrentMileInfo();
		if (info != null) {	
    		boolean collectCod = (ord.getCodAmount() > 0) && MileType.LAST_MILE.equals(info.getMileType());
			boolean collectFee =
					(!ord.getPaidBySender() && 
							(MileType.FIRST_MILE.equals(info.getMileType()) 
							|| MileType.LAST_MILE.equals(info.getMileType())));
			OrderStatus dispatched = OrderStatus.SO_DISPATCHED;
			OrderStatus failDispatched = OrderStatus.SO_DISPATCHED_FAIL;
			switch (ord.getOrderType()) {
			case EXTERNAL_SO:
				dispatched = OrderStatus.SO_DISPATCHED;
				failDispatched = OrderStatus.SO_DISPATCHED_FAIL;
				if (OrderStatus.SO_SUBMITTED.equals(ord.getOrderStatus())
						|| OrderStatus.SO_PICKUP_DISPATCHED_FAIL.equals(ord.getOrderStatus())) {
					dispatched = OrderStatus.SO_PICKUP_DISPATCHED;
	    			failDispatched = OrderStatus.SO_PICKUP_DISPATCHED_FAIL;
				}
				break;
			case EXTERNAL_EO:
				dispatched = OrderStatus.EO_DISPATCHED;
				failDispatched = OrderStatus.EO_DISPATCHED_FAIL;
				if (OrderStatus.EO_SUBMITTED.equals(ord.getOrderStatus())
						|| OrderStatus.EO_PICKUP_DISPATCHED_FAIL.equals(ord.getOrderStatus())) {
					dispatched = OrderStatus.EO_PICKUP_DISPATCHED;
	    			failDispatched = OrderStatus.EO_PICKUP_DISPATCHED_FAIL;
				}
				break;
			default:
				break;
			}
    		restUtil.findDriverTask(ord, 
    				info.getPickupLocation().getLat(),
    				info.getPickupLocation().getLng(),
    				info.getPickupLocation().getAddress(),
    				info.getDropoffLocation().getAddress(),
    				info.getShipperEarning(),
    				dispatched, failDispatched,
    				collectFee, collectCod);      
		}
	}
	
	private void findAtHubDriver(OrderBooking ord) {
		// Update retry count
		ord.increaseRetryCount();
		ord = orderBookingRepo.save(ord);       
		
		// Dispatching 	        		
		MileInfo info = ord.getCurrentMileInfo();
		if (info != null) {
    		boolean collectCod = (ord.getCodAmount() > 0) && MileType.LAST_MILE.equals(info.getMileType());
			boolean collectFee =
					(!ord.getPaidBySender() && 
							(MileType.FIRST_MILE.equals(info.getMileType()) 
							|| MileType.LAST_MILE.equals(info.getMileType())));
			if (OrderType.EXTERNAL_SO.equals(ord.getOrderType())) {
	    		restUtil.findDriverTask(ord, 
	    				info.getPickupLocation().getLat(),
	    				info.getPickupLocation().getLng(),
	    				info.getPickupLocation().getAddress(),
	    				info.getDropoffLocation().getAddress(),
	    				info.getShipperEarning(),
	    				OrderStatus.SO_DISPATCHED, OrderStatus.SO_DISPATCHED_FAIL,
	    				collectFee, collectCod); 
			} else {
				restUtil.findDriverTask(ord, 
	    				info.getPickupLocation().getLat(),
	    				info.getPickupLocation().getLng(),
	    				info.getPickupLocation().getAddress(),
	    				info.getDropoffLocation().getAddress(),
	    				info.getShipperEarning(),
	    				OrderStatus.EO_DISPATCHED, OrderStatus.EO_DISPATCHED_FAIL,
	    				collectFee, collectCod); 
			}
		}
	}
	
}