package com.ilogic.microservices.auth.model.wrapper;

import java.util.Date;

import com.ilogic.microservices.model.order.OrderStatus;
import com.ilogic.microservices.model.order.OrderType;

public class OrderBookingWrapper {

	private Long id;
	
	private String orderCode;
	
	private OrderType orderType;
	
	private OrderStatus orderStatus;
	
	private String createdBy; // username
	private String updatedBy; // username
	
	private Date created;
	private Date updated;
	private Date delivered;
	
	// Partner info
	private String partner;
	private String partnerWaybill;
	
	public OrderBookingWrapper(Long id, String orderCode, OrderType orderType, OrderStatus orderStatus, String createdBy, String updatedBy,
			Date created, Date updated, Date delivered, String partner, String partnerWayBill) {
		this.setId(id);
		this.setOrderCode(orderCode);
		this.setOrderStatus(orderStatus);
		this.setCreatedBy(createdBy);
		this.setUpdatedBy(updatedBy);
		this.setCreated(created);
		this.setUpdated(updated);
		this.setDelivered(delivered);
		this.setPartner(partner);
		this.setPartnerWaybill(partnerWayBill);
	}
	
	public Long getId() {
		return id;
	}
	public void setId(Long id) {
		this.id = id;
	}
	public String getOrderCode() {
		return orderCode;
	}
	public void setOrderCode(String orderCode) {
		this.orderCode = orderCode;
	}
	public OrderType getOrderType() {
		return orderType;
	}
	public void setOrderType(OrderType orderType) {
		this.orderType = orderType;
	}
	public OrderStatus getOrderStatus() {
		return orderStatus;
	}
	public void setOrderStatus(OrderStatus orderStatus) {
		this.orderStatus = orderStatus;
	}
	public String getCreatedBy() {
		return createdBy;
	}
	public void setCreatedBy(String createdBy) {
		this.createdBy = createdBy;
	}
	public String getUpdatedBy() {
		return updatedBy;
	}
	public void setUpdatedBy(String updatedBy) {
		this.updatedBy = updatedBy;
	}
	public Date getCreated() {
		return created;
	}
	public void setCreated(Date created) {
		this.created = created;
	}
	public Date getUpdated() {
		return updated;
	}
	public void setUpdated(Date updated) {
		this.updated = updated;
	}
	public Date getDelivered() {
		return delivered;
	}
	public void setDelivered(Date delivered) {
		this.delivered = delivered;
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

