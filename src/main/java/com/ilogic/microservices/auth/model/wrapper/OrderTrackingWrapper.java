package com.ilogic.microservices.auth.model.wrapper;

import java.util.Date;

import javax.validation.constraints.NotNull;

import com.ilogic.microservices.auth.model.audit.OrderTracking;
import com.ilogic.microservices.model.order.OrderStatus;

public class OrderTrackingWrapper {
	private String orderCode;
	private OrderStatus orderStatus;
	private Date created;
	private LocationWrapper location;
	private LocationWrapper nextDestination;
	
	public OrderTrackingWrapper(@NotNull OrderTracking tracking) {
		this.setOrderCode(tracking.getOrderCode());
		this.setOrderStatus(tracking.getOrderStatus());
		this.setCreated(tracking.getCreated());
		if (tracking.getLocation() != null) {
			this.setLocation(new LocationWrapper(tracking.getLocation()));
		}
		if (tracking.getNextDestination() != null) {
			this.setNextDestination(new LocationWrapper(tracking.getNextDestination()));
		}
	}
	
	public String getOrderCode() {
		return orderCode;
	}
	public void setOrderCode(String orderCode) {
		this.orderCode = orderCode;
	}
	public OrderStatus getOrderStatus() {
		return orderStatus;
	}
	public void setOrderStatus(OrderStatus orderStatus) {
		this.orderStatus = orderStatus;
	}
	public Date getCreated() {
		return created;
	}
	public void setCreated(Date created) {
		this.created = created;
	}
	public LocationWrapper getLocation() {
		return location;
	}
	public void setLocation(LocationWrapper location) {
		this.location = location;
	}
	public LocationWrapper getNextDestination() {
		return nextDestination;
	}
	public void setNextDestination(LocationWrapper nextDestination) {
		this.nextDestination = nextDestination;
	}
}
