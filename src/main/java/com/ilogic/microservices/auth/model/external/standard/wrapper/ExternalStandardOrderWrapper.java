package com.ilogic.microservices.auth.model.external.standard.wrapper;

import java.util.List;

import com.ilogic.microservices.auth.model.external.wrapper.ExternalOrderPartialWrapper;

public class ExternalStandardOrderWrapper {

	private String waybillNo;
	private List<String> waybills;
	private Long createdDate;
	private Long dropOffDate;
	private Long pickupDate;
	private String orderStatus;
	private Long hours;

	private String epod;
	
	// used for PO order
	private String note;
	private List<ExternalOrderPartialWrapper> partials;
	private List<String> epods;
	private Long updatedDate;
	
	public String getWaybillNo() {
		return waybillNo;
	}

	public void setWaybillNo(String waybillNo) {
		this.waybillNo = waybillNo;
	}

	public String getOrderStatus() {
		return orderStatus;
	}

	public void setOrderStatus(String orderStatus) {
		this.orderStatus = orderStatus;
	}

	public Long getHours() {
		return hours;
	}

	public void setHours(Long hours) {
		this.hours = hours;
	}

	public Long getCreatedDate() {
		return createdDate;
	}

	public void setCreatedDate(Long createdDate) {
		this.createdDate = createdDate;
	}

	public Long getDropOffDate() {
		return dropOffDate;
	}

	public void setDropOffDate(Long dropOffDate) {
		this.dropOffDate = dropOffDate;
	}

	public Long getPickupDate() {
		return pickupDate;
	}

	public void setPickupDate(Long pickupDate) {
		this.pickupDate = pickupDate;
	}

	public String getEpod() {
		return epod;
	}

	public void setEpod(String epod) {
		this.epod = epod;
	}

	public List<String> getWaybills() {
		return waybills;
	}

	public void setWaybills(List<String> waybills) {
		this.waybills = waybills;
	}

	public List<ExternalOrderPartialWrapper> getPartials() {
		return partials;
	}

	public void setPartials(List<ExternalOrderPartialWrapper> partials) {
		this.partials = partials;
	}

	public List<String> getEpods() {
		return epods;
	}

	public void setEpods(List<String> epods) {
		this.epods = epods;
	}

	public String getNote() {
		return note;
	}

	public void setNote(String note) {
		this.note = note;
	}

	public Long getUpdatedDate() {
		return updatedDate;
	}

	public void setUpdatedDate(Long updatedDate) {
		this.updatedDate = updatedDate;
	}
}
