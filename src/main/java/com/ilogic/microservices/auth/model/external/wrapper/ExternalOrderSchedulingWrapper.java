package com.ilogic.microservices.auth.model.external.wrapper;

import java.util.Date;

import com.ilogic.microservices.model.order.OrderType;

public class ExternalOrderSchedulingWrapper {

	private String orderCode;
	private String orderType;
	private String partnerWaybill;

	private Date currentDate;
	
	private Date dropOffDate;
	private Long overdueWaitingTime; // in minutes
	private Date overdueDate;

	private String serviceId;

	public String getOrderCode() {
		return orderCode;
	}

	public void setOrderCode(String orderCode) {
		this.orderCode = orderCode;
	}

	public String getPartnerWaybill() {
		return partnerWaybill;
	}

	public void setPartnerWaybill(String partnerWaybill) {
		this.partnerWaybill = partnerWaybill;
	}

	public Date getDropOffDate() {
		return dropOffDate;
	}

	public void setDropOffDate(Date dropOffDate) {
		this.dropOffDate = dropOffDate;
	}

	public Long getOverdueWaitingTime() {
		return overdueWaitingTime;
	}

	public void setOverdueWaitingTime(Long overdueWaitingTime) {
		this.overdueWaitingTime = overdueWaitingTime;
	}

	public Date getOverdueDate() {
		return overdueDate;
	}

	public void setOverdueDate(Date overdueDate) {
		this.overdueDate = overdueDate;
	}

	public String getServiceId() {
		return serviceId;
	}

	public void setServiceId(String serviceId) {
		this.serviceId = serviceId;
	}

	public String getOrderType() {
		return orderType;
	}

	public void setOrderType(String orderType) {
		this.orderType = orderType;
	}

	public Date getCurrentDate() {
		return currentDate;
	}

	public void setCurrentDate(Date currentDate) {
		this.currentDate = currentDate;
	}
}
