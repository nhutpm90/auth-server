package com.ilogic.microservices.auth.model.wrapper;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.ilogic.microservices.auth.model.AccountStatus;
import com.ilogic.microservices.auth.model.payment.PaymentStatus;
import com.ilogic.microservices.model.order.OrderStatus;

public class StatisticWrapper {
		
	private Long count;
	private String status;
	
	@JsonIgnore
	private OrderStatus orderStatus;
	
	public StatisticWrapper(OrderStatus orderStatus, Long count) {
		this.status = String.valueOf(orderStatus);
		this.count = count;
		this.orderStatus = orderStatus; //save this field in order to sort collection
	}
	
	public StatisticWrapper(AccountStatus accountStatus, Long count) {
		this.status = String.valueOf(accountStatus);
		this.count = count;
	}
	
	public StatisticWrapper(PaymentStatus paymentStatus, Long count) {
		this.status = String.valueOf(paymentStatus);
		this.count = count;
	}
	
	public StatisticWrapper(String status, Long count) {
		super();
		this.status = status;
		this.count = count;
	}
	
	public Long getCount() {
		return count;
	}
	public void setCount(Long count) {
		this.count = count;
	}
	public StatisticWrapper() {
		super();
		
	}
	public String getStatus() {
		return status;
	}
	public void setStatus(String status) {
		this.status = status;
	}

	public OrderStatus getOrderStatus() {
		return orderStatus;
	}

	public void setOrderStatus(OrderStatus orderStatus) {
		this.orderStatus = orderStatus;
	}
	
	
}
