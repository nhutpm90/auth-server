package com.ilogic.microservices.auth.service.audit;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import com.ilogic.microservices.auth.model.audit.OrderTracking;
import com.ilogic.microservices.auth.model.order.GoodsCategory;
import com.ilogic.microservices.auth.model.order.OrderBooking;
import com.ilogic.microservices.auth.repo.audit.OrderTrackingRepo;
import com.ilogic.microservices.auth.service.DriverService;
import com.ilogic.microservices.auth.service.HubService;
import com.ilogic.microservices.auth.service.OrderBookingService;

@Service
public class OrderTrackingService {
	// The logger
	private static Logger logger = LoggerFactory.getLogger(OrderBookingService.class);
	
	@Autowired
	OrderTrackingRepo ordTrackingRepo;
	
	@Autowired
	DriverService driverService;
	
	@Autowired
	HubService hubService;
	
	@Autowired
	BookingTrackingExecution bookingTracking;
	
	@Autowired
	OrderTrackingExecution orderTracking;	
	
	public OrderTracking track(OrderBooking ord,
			GoodsCategory category, 
			Double lat, Double lng) {
		OrderTracking tracking = this.createTracking(ord, category, lat, lng);
		logger.info("tracking-order::{} - {}", ord.getOrderCode(), ord.getOrderType());
		try {
			TrackingExecution exe = null;
			switch (ord.getOrderType()) {
			case BOX_BOOKING: 
			case EXTERNAL_LEL: 
			case DROP_OFF_BOX_BOOKING:
			case RETURN_BOX_BOOKING:
			case MULTI_ORDER_BOX_BOOKING:
			case INSTANT_ORDER_BOX_BOOKING:
				exe = bookingTracking;
				break;
			default: 
				exe = orderTracking;
				break;
			}
			tracking = exe.save(tracking, ord, category, lat, lng);
			return ordTrackingRepo.save(tracking);
		} catch (Exception ex) {
			logger.error("Failed to tracking order/booking {}", ord.getOrderCode(), ex);
			return null;
		}
	}
	
	public List<OrderTracking> findByOrderCode(String orderCode, boolean ascSort){
		Sort.Direction sortDirection = Sort.Direction.DESC;
		if (ascSort) {
			sortDirection = Sort.Direction.ASC;
		} 
		Sort cri = new Sort(sortDirection, "created");
		return ordTrackingRepo.findByOrderCode(orderCode, cri);
	}
	
	public List<OrderTracking> findAll(PageRequest page) {
		return ordTrackingRepo.findAllOrderTracking(page);
	}

	private OrderTracking createTracking(OrderBooking ord, GoodsCategory category, 
			Double lat, Double lng) {
		OrderTracking tracking = new OrderTracking();
		tracking.setOrderCode(ord.getOrderCode());
		tracking.setOrderStatus(ord.getOrderStatus());
		if (category != null) {
			tracking.setKindProduct(category);
		}		
		if (lat != null) {
			tracking.setLat(lat);
		}
		if (lng != null) {
			tracking.setLng(lng);
		}
		return tracking;
	}	
}
