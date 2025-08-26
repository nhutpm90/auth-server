package com.ilogic.microservices.auth.service.audit;

import com.ilogic.microservices.auth.model.audit.OrderTracking;
import com.ilogic.microservices.auth.model.order.GoodsCategory;
import com.ilogic.microservices.auth.model.order.OrderBooking;

public interface TrackingExecution {	
	OrderTracking save(OrderTracking tracking, OrderBooking ord, GoodsCategory category, 
			Double lat, Double lng);
}