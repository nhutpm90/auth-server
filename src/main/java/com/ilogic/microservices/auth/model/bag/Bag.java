package com.ilogic.microservices.auth.model.bag;

import java.util.Date;
import java.util.List;

import javax.persistence.Column;
import javax.persistence.ElementCollection;
import javax.persistence.Entity;
import javax.persistence.EnumType;
import javax.persistence.Enumerated;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.PrePersist;
import javax.persistence.PreUpdate;

@Entity
public class Bag {
	@Id
	@GeneratedValue(strategy = GenerationType.AUTO)
	private Long id;
	
	@Column(unique = true)
	private String bagCode;
	
	@Enumerated(EnumType.STRING)
	private BagStatus bagStatus = BagStatus.NEW;
	
	private String source;
	private String destination;
	
	@ElementCollection(targetClass=String.class)
	private List<String> orders;
	
	private Long totalFee = new Long(0);	
	
	private String note;
	private Date created;
	private Date updated;
	private String updatedBy;
	
	private String serviceId;
	private String partnerWayBill;
	
	private Double weight;
	private Double realWeight;
	
	@PrePersist
	protected void onCreate() {
		this.setCreated(new Date());	
		this.setUpdated(new Date());
	}

	@PreUpdate
	protected void onUpdate() {
		this.setUpdated(new Date());
	}

	public String getPartnerWayBill() {
		return partnerWayBill;
	}

	public void setPartnerWayBill(String partnerWayBill) {
		this.partnerWayBill = partnerWayBill;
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

	public String getUpdatedBy() {
		return updatedBy;
	}

	public void setUpdatedBy(String updatedBy) {
		this.updatedBy = updatedBy;
	}

	public String getBagCode() {
		return bagCode;
	}

	public void setBagCode(String bagCode) {
		this.bagCode = bagCode;
	}

	public String getNote() {
		return note;
	}

	public void setNote(String note) {
		this.note = note;
	}

	public String getSource() {
		return source;
	}

	public void setSource(String source) {
		this.source = source;
	}

	public String getDestination() {
		return destination;
	}

	public void setDestination(String destination) {
		this.destination = destination;
	}

	public List<String> getOrders() {
		return orders;
	}

	public void setOrders(List<String> orders) {
		this.orders = orders;
	}

	public Date getCreated() {
		return created;
	}

	public void setCreated(Date created) {
		this.created = created;
	}

	public BagStatus getBagStatus() {
		return bagStatus;
	}

	public void setBagStatus(BagStatus bagStatus) {
		this.bagStatus = bagStatus;
	}

	public Long getTotalFee() {
		return totalFee;
	}

	public void setTotalFee(Long totalFee) {
		this.totalFee = totalFee;
	}

	public Double getWeight() {
		return weight;
	}

	public void setWeight(Double weight) {
		this.weight = weight;
	}

	public Double getRealWeight() {
		return realWeight;
	}

	public void setRealWeight(Double realWeight) {
		this.realWeight = realWeight;
	}

	
}
