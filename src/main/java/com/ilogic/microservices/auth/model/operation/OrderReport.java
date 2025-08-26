package com.ilogic.microservices.auth.model.operation;

import java.util.Date;
import java.util.HashMap;
import java.util.Map;

import javax.persistence.CascadeType;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.ManyToMany;

@Entity
public class OrderReport {

	@Id
	@GeneratedValue(strategy = GenerationType.AUTO)
	private Long id;

	private String orderCode;
	
	// Collect parcel from Sender
	private Date collectTime;
	// Linehaul transportation
	@ManyToMany(cascade = CascadeType.ALL)
	private Map<Long, OrderLinehaulReport> linehaulTime;
	
	// Box usage report (ms)
	private Date reservedPickupBoxTime;
	private Date putPickupBoxTime;
	private Date collectPickupBoxTime;

	private Date reservedDropoffBoxTime;
	private Date putDropoffBoxTime;
	private Date collectDropoffBoxTime;
	
	private Date returnTime;
	private Date lostTime;
	private Date lostConfirmedTime;	
	private String lostReason;
	private String personIncharge;
	
	public Date getCollectTime() {
		return collectTime;
	}

	public void setCollectTime(Date collectTime) {
		this.collectTime = collectTime;
	}

	public Map<Long, OrderLinehaulReport> getLinehaulTime() {
		return linehaulTime;
	}

	public void setLinehaulTime(Map<Long, OrderLinehaulReport> linehaulTime) {
		this.linehaulTime = linehaulTime;
	}
	
	public OrderLinehaulReport addLinehaulTime(Long mileId, Date time, boolean sendTo) {
		if (this.linehaulTime == null) {
			this.linehaulTime = new HashMap<Long, OrderLinehaulReport>();
		}
		OrderLinehaulReport linehaulMile = this.linehaulTime.get(mileId);
		if (linehaulMile == null) {
			linehaulMile = new OrderLinehaulReport();
		}
		if (sendTo) {
			linehaulMile.setSendToLinehaulTime(time);
		} else {
			linehaulMile.setCollectFromLinehaulTime(time);
		}
		this.linehaulTime.put(mileId, linehaulMile);
		return linehaulMile;
	}

	public Date getReservedPickupBoxTime() {
		return reservedPickupBoxTime;
	}

	public void setReservedPickupBoxTime(Date reservedPickupBoxTime) {
		this.reservedPickupBoxTime = reservedPickupBoxTime;
	}

	public Date getPutPickupBoxTime() {
		return putPickupBoxTime;
	}

	public void setPutPickupBoxTime(Date putPickupBoxTime) {
		this.putPickupBoxTime = putPickupBoxTime;
	}

	public Date getCollectPickupBoxTime() {
		return collectPickupBoxTime;
	}

	public void setCollectPickupBoxTime(Date collectPickupBoxTime) {
		this.collectPickupBoxTime = collectPickupBoxTime;
	}

	public Date getReservedDropoffBoxTime() {
		return reservedDropoffBoxTime;
	}

	public void setReservedDropoffBoxTime(Date reservedDropoffBoxTime) {
		this.reservedDropoffBoxTime = reservedDropoffBoxTime;
	}

	public Date getPutDropoffBoxTime() {
		return putDropoffBoxTime;
	}

	public void setPutDropoffBoxTime(Date putDropoffBoxTime) {
		this.putDropoffBoxTime = putDropoffBoxTime;
	}

	public Date getCollectDropoffBoxTime() {
		return collectDropoffBoxTime;
	}

	public void setCollectDropoffBoxTime(Date collectDropoffBoxTime) {
		this.collectDropoffBoxTime = collectDropoffBoxTime;
	}

	public String getOrderCode() {
		return orderCode;
	}

	public void setOrderCode(String orderCode) {
		this.orderCode = orderCode;
	}

	public Date getReturnTime() {
		return returnTime;
	}

	public void setReturnTime(Date returnTime) {
		this.returnTime = returnTime;
	}

	public Date getLostTime() {
		return lostTime;
	}

	public void setLostTime(Date lostTime) {
		this.lostTime = lostTime;
	}

	public Date getLostConfirmedTime() {
		return lostConfirmedTime;
	}

	public void setLostConfirmedTime(Date lostConfirmedTime) {
		this.lostConfirmedTime = lostConfirmedTime;
	}

	public String getLostReason() {
		return lostReason;
	}

	public void setLostReason(String lostReason) {
		this.lostReason = lostReason;
	}

	public String getPersonIncharge() {
		return personIncharge;
	}

	public void setPersonIncharge(String personIncharge) {
		this.personIncharge = personIncharge;
	}
}
