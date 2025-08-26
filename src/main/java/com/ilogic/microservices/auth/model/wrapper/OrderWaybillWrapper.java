package com.ilogic.microservices.auth.model.wrapper;

import com.ilogic.microservices.model.order.OrderType;

public class OrderWaybillWrapper {

	private String orderCode;
	
	private String partner;
	
	private String partnerWaybill;

	private OrderType orderType;
	
	public OrderType getOrderType() {
		return orderType;
	}

	public void setOrderType(OrderType orderType) {
		this.orderType = orderType;
	}

	public String getOrderCode() {
		return orderCode;
	}

	public void setOrderCode(String orderCode) {
		this.orderCode = orderCode;
	}

	public String getPartner() {
		return partner;
	}

	public void setPartner(String partner) {
		this.partner = partner;
	}

	public String getPartnerWaybill() {
		return partnerWaybill;
	}

	public void setPartnerWaybill(String partnerWaybill) {
		this.partnerWaybill = partnerWaybill;
	}
	
	
}
