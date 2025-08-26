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

import com.ilogic.microservices.Constant;
import com.ilogic.microservices.auth.model.HubType;
import com.ilogic.microservices.auth.model.Role;
import com.ilogic.microservices.auth.model.order.MileInfo;
import com.ilogic.microservices.auth.model.order.OrderBooking;
import com.ilogic.microservices.auth.model.pricing.MileType;
import com.ilogic.microservices.auth.repo.HubRepo;
import com.ilogic.microservices.auth.repo.order.OrderBookingRepo;
import com.ilogic.microservices.auth.service.OrderBookingService;
import com.ilogic.microservices.auth.service.dispatching.DispatchingService;
import com.ilogic.microservices.auth.util.AuthConstant;
import com.ilogic.microservices.auth.util.DateUtil;
import com.ilogic.microservices.auth.util.RestUtil;
import com.ilogic.microservices.auth.util.StringUtil;
import com.ilogic.microservices.locale.service.LocaleMessageService;
import com.ilogic.microservices.model.order.OrderStatus;
import com.ilogic.microservices.model.order.OrderType;

@RefreshScope
@Service
public class SOEOScheduledService {
	// The logger
	private static Logger logger = LoggerFactory
			.getLogger(SOEOScheduledService.class);
	
	@Autowired
	private OrderBookingRepo orderBookingRepo;
	
	@Autowired
	private OrderBookingService orderBookingService;
	
	@Autowired
	private DispatchingService dispatchingService;
	
	@Autowired
	private HubRepo hubRepo;
	
	@Autowired
	private RestUtil restUtil;

	@Autowired
	private LocaleMessageService msgService;
	
	@Value("${language}")
	private String language;
	
	@Value("${so.retry.limit}")
    private int soRetryLimit;	
	
	@Value("${eo.retry.limit}")
    private int eoRetryLimit;	
	
	@Value("${soeo.dispatching.seconds}")
    private int dispatchingSeconds;	
	
	@Value("${soeo.scheduledDispatch.minutes:30}")
	private long scheduledDispatch;	
	
	@Value("${max.dispatching.orders}")
    private int maxDispatchingOrders;

	@Value("${pickupAtBox.notUsed.minutes}")
    private int pickupAtBoxMinutes;

	public int getDispatchingSeconds() {
		return dispatchingSeconds;
	}

	public void setDispatchingSeconds(int dispatchingSeconds) {
		this.dispatchingSeconds = dispatchingSeconds;
	}

	@Transactional
	public void dispatchOrders() {
		this.dispatchSOOrders();
		this.dispatchEOOrders();
		this.cancelOrders();
    } 
	
	private void cancelOrders(){
		List<String> lockerList = hubRepo.getActiveHubCodeByHubType(HubType.HUB_AUTO);
        OrderStatus[] statusList = { 
        		OrderStatus.FO_SUBMITTED,
        		OrderStatus.SO_SUBMITTED,
        		OrderStatus.EO_SUBMITTED};
		List<OrderBooking> ordList = orderBookingRepo.findPickupAtHubOrders(Arrays.asList(statusList));
		for (OrderBooking ord: ordList){
			// Pickup at box order
			if (lockerList.contains(ord.getPickupHubCode())) {		
				long emptyBoxMinutes = DateUtil.getDifferenceMinutes(ord.getCreated(), new Date());
	    		logger.info("Pickup at box - order {} - created {} - #minutes empty box{}", 
	    				ord.getOrderCode(), ord.getCreated(), emptyBoxMinutes);
	    		if (emptyBoxMinutes >= this.pickupAtBoxMinutes) {
	    			// Auto cancel 
	    			logger.info("Cancel order {} ", ord.getOrderCode());
	    			String note = msgService.getMessage("cancel.pickupAtBox.note",
							new Object[] { Constant.PRODUCT_NAME, this.pickupAtBoxMinutes }, 
							StringUtil.getPreferredLocale(language));
	    			orderBookingService.cancelOrder(ord, note, true);	    			    			
	    		}
			}
		}
	}
	
	private void dispatchSOOrders(){	 
		orderBookingService.soPickupDispatchFailedOrder(dispatchingSeconds, OrderType.SO);
		orderBookingService.soDispatchFailedOrder(dispatchingSeconds, OrderType.SO);
		this.dispatchNewSOOrders();
		this.dispatchOtherSOOrders();        
	}
	
	private void dispatchNewSOOrders(){
		PageRequest pageRequest = new PageRequest(0, this.maxDispatchingOrders,
				Sort.Direction.ASC, "updated");               
        List<OrderBooking> ordList = orderBookingRepo.dispatchNewOrders(
        		OrderStatus.SO_SUBMITTED, OrderType.SO, this.soRetryLimit, pageRequest);        
    	// For testing
    	String txt = ordList.stream().map(OrderBooking::getOrderCode).collect(Collectors.joining(","));
        logger.info("Filter SUBMITTED orders {} - maxDispatchingOrders {} - retryLimit {}", 
        		txt, this.maxDispatchingOrders, this.soRetryLimit);	 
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
        		Arrays.asList(dList), OrderType.SO, this.soRetryLimit, pageRequest);
    	// For testing
    	String txt = ordList.stream().map(OrderBooking::getOrderCode).collect(Collectors.joining(","));
    	logger.info("Filter AT_HUB & DISPATCHED_FAIL orders {} - maxDispatchingOrders {} - retryLimit {}", 
	    		txt, this.maxDispatchingOrders, this.soRetryLimit);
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
		logger.info("Dispatching SO orders ... #orders: {}", ordList.size());  
		for (OrderBooking ord: ordList){
    		// Update retry count
			ord.increaseRetryCount();
			ord = orderBookingRepo.save(ord); 
    		if (ord.getRetryCount() < soRetryLimit) {        			
    			// Dispatching 	        		
    			MileInfo info = ord.getCurrentMileInfo();
        		if ((info != null) && !StringUtils.isEmpty(info.getPickupHubCode())) {// At Hub
        			findAtHubDriver(ord, info);
    			} else {        		
        			findDriver(ord, info);
    			}
    		} else if (OrderStatus.SO_PICKUP_DISPATCHED_FAIL.equals(ord.getOrderStatus())
    				&& StringUtils.isEmpty(ord.getPickupHubCode())){ 
    			// Reject due to over retryLimit times
    			// Not reject order picked up at Hub 
    			logger.warn("Over retry time - Reject order {}", ord.getOrderCode());
    			orderBookingService.changeOrderStatus(ord.getId(), OrderStatus.SO_REJECTED_BY_SYSTEM, 
    					"", null, AuthConstant.ILOGIC_SYSTEM, "", 
    					false, false, null, null, null, false);
    		} 
    	}
	}
	
	private void dispatchEOOrders(){ 
		orderBookingService.eoPickupDispatchFailedOrder(dispatchingSeconds, OrderType.EO);
		orderBookingService.eoDispatchFailedOrder(dispatchingSeconds, OrderType.EO);
		this.dispatchNewEOOrders();
		this.dispatchOtherEOOrders();
	}
	
	private void dispatchNewEOOrders(){
        PageRequest pageRequest = new PageRequest(0, this.maxDispatchingOrders,
				Sort.Direction.ASC, "updated");
        List<OrderBooking> ordList = orderBookingRepo.dispatchNewOrders(
        		OrderStatus.EO_SUBMITTED, OrderType.EO, this.eoRetryLimit, pageRequest);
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
        		Arrays.asList(dList), OrderType.EO, this.eoRetryLimit, pageRequest);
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
		logger.info("Dispatching EO orders ... #orders: {}", ordList.size());      
		for (OrderBooking ord: ordList){ 
			// Update retry count
			ord.increaseRetryCount();
			ord = orderBookingRepo.save(ord);     
    		if (ord.getRetryCount() < eoRetryLimit) { 
    			// Dispatching 	        		
    			MileInfo info = ord.getCurrentMileInfo();
        		if ((info != null) && !StringUtils.isEmpty(info.getPickupHubCode())) {// At Hub
        			findAtHubDriver(ord, info);
    			} else {        		
        			findDriver(ord, info);
    			}        			
    		} else if (OrderStatus.EO_PICKUP_DISPATCHED_FAIL.equals(ord.getOrderStatus())
    				&& StringUtils.isEmpty(ord.getPickupHubCode())) { 
    			// Reject due to over retryLimit times
    			// Not reject order picked up at Hub 
    			logger.warn("Over retry time - Reject order {}", ord.getOrderCode());
    			orderBookingService.changeOrderStatus(ord.getId(), OrderStatus.EO_REJECTED_BY_SYSTEM, 
    					"", null, AuthConstant.ILOGIC_SYSTEM, "", 
    					false, false, null, null, null, false);
    		} 
    	}
	}
	
	private void findDriver(OrderBooking ord, MileInfo info) {	
		boolean collectCod = (ord.getCodAmount() > 0) && MileType.LAST_MILE.equals(info.getMileType());
		boolean collectFee =
				(!ord.getPaidBySender() && 
						(MileType.FIRST_MILE.equals(info.getMileType()) 
						|| MileType.LAST_MILE.equals(info.getMileType())));
		OrderStatus dispatched = OrderStatus.SO_DISPATCHED;
		OrderStatus failDispatched = OrderStatus.SO_DISPATCHED_FAIL;
		switch (ord.getOrderType()) {
		case SO:
			dispatched = OrderStatus.SO_DISPATCHED;
			failDispatched = OrderStatus.SO_DISPATCHED_FAIL;
			if (OrderStatus.SO_SUBMITTED.equals(ord.getOrderStatus())
					|| OrderStatus.SO_PICKUP_DISPATCHED_FAIL.equals(ord.getOrderStatus())) {
				dispatched = OrderStatus.SO_PICKUP_DISPATCHED;
    			failDispatched = OrderStatus.SO_PICKUP_DISPATCHED_FAIL;
			}
			break;
		case EO:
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
	
	private void findAtHubDriver(OrderBooking ord, MileInfo info) {
		boolean collectCod = (ord.getCodAmount() > 0) && MileType.LAST_MILE.equals(info.getMileType());
		boolean collectFee =
				(!ord.getPaidBySender() && 
						(MileType.FIRST_MILE.equals(info.getMileType()) 
						|| MileType.LAST_MILE.equals(info.getMileType())));
		if (OrderType.SO.equals(ord.getOrderType())) {
			if (MileType.FIRST_MILE.equals(info.getMileType())) { // First mile
				if (ord.getPickupAtBox()) { // Pickup at iLogic box
					boolean ret = dispatchingService.dispatchWorkingHub(
							Role.ROLE_DRIVER_STAFF, ord.getPickupHubCode(), 
							ord.getId(), ord.getOrderCode(),OrderStatus.SO_PICKUP_DISPATCHED);
					logger.info("dispatchWorkingHub - orderCode {} - retryCount {} - ret {}", 
							 ord.getOrderCode(), ord.getRetryCount(), ret);
				} else { // Pickup at iLogic service point
					restUtil.findDriverTask(ord, 
		    				info.getPickupLocation().getLat(),
		    				info.getPickupLocation().getLng(),
		    				info.getPickupLocation().getAddress(),
		    				info.getDropoffLocation().getAddress(),
		    				info.getShipperEarning(),
		    				OrderStatus.SO_PICKUP_DISPATCHED, OrderStatus.SO_PICKUP_DISPATCHED_FAIL,
		    				collectFee, collectCod); 
				}
			} else { // Last mile
	    		restUtil.findDriverTask(ord, 
	    				info.getPickupLocation().getLat(),
	    				info.getPickupLocation().getLng(),
	    				info.getPickupLocation().getAddress(),
	    				info.getDropoffLocation().getAddress(),
	    				info.getShipperEarning(),
	    				OrderStatus.SO_DISPATCHED, OrderStatus.SO_DISPATCHED_FAIL,
	    				collectFee, collectCod); 
			}
		} else { // EO
			if (MileType.FIRST_MILE.equals(info.getMileType())) { // First mile
				if (ord.getPickupAtBox()) { // Pickup at iLogic box
					boolean ret = dispatchingService.dispatchWorkingHub(
							Role.ROLE_DRIVER_STAFF, ord.getPickupHubCode(), 
							ord.getId(), ord.getOrderCode(),OrderStatus.EO_PICKUP_DISPATCHED);
					logger.info("dispatchWorkingHub - orderCode {} - retryCount {} - ret {}", 
							 ord.getOrderCode(), ord.getRetryCount(), ret);
				} else { // Pickup at iLogic service point
					restUtil.findDriverTask(ord, 
		    				info.getPickupLocation().getLat(),
		    				info.getPickupLocation().getLng(),
		    				info.getPickupLocation().getAddress(),
		    				info.getDropoffLocation().getAddress(),
		    				info.getShipperEarning(),
		    				OrderStatus.EO_PICKUP_DISPATCHED, OrderStatus.EO_PICKUP_DISPATCHED_FAIL,
		    				collectFee, collectCod); 
				}
			} else { // Last mile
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