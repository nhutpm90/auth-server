package com.ilogic.microservices.auth.model.audit;

import java.util.Date;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;

import com.ilogic.microservices.model.order.OrderType;

@Entity
public class ExternalOrderSchedulingCache {

	@Id
	@GeneratedValue(strategy = GenerationType.AUTO)
	private Long id;

	@Column(unique = true)
	private String orderCode;

	private String orderType;

	private String partnerWaybill;

	private Date dropOffDate;
	private Long overdueWaitingTime;
	private Date overdueDate;

	private String serviceId;

	private Date updated;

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

	public String getOrderType() {
		return orderType;
	}

	public void setOrderType(String orderType) {
		this.orderType = orderType;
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

	public Date getUpdated() {
		return updated;
	}

	public void setUpdated(Date updated) {
		this.updated = updated;
	}
}
