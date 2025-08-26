package com.ilogic.microservices.auth.model.wrapper;

import com.ilogic.microservices.model.order.OrderStatus;

public class OrderInfoWrapper {
	private String orderCode;	
	private OrderStatus orderStatus;
	private String errorCode;
	
	public OrderInfoWrapper() {		
	}
	public OrderInfoWrapper(String orderCode, String errorCode) {
		this.setOrderCode(orderCode);
		this.setErrorCode(errorCode);
	}
	
	public OrderInfoWrapper(String orderCode, OrderStatus orderStatus, String errorCode) {
		this(orderCode, errorCode);
		this.setOrderStatus(orderStatus);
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
	public String getErrorCode() {
		return errorCode;
	}
	public void setErrorCode(String errorCode) {
		this.errorCode = errorCode;
	}

}
