package com.ilogic.microservices.auth.model.external;

import java.util.Date;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.EnumType;
import javax.persistence.Enumerated;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.PrePersist;
import javax.persistence.PreUpdate;

@Entity
public class ExternalOrderTracking {

	@Id
	@GeneratedValue(strategy = GenerationType.AUTO)
	private Long id;
	
	private String trackingCode;
	
	@Column(unique = true)
	private String trackingNumber;
	
	@Column(unique = true)
	private String orderCode;

	private String serviceId;
	
	private String title;
	
	private Date expectedDelivery;
	
	private String note;
	
	private String[] emails;
	
	private String[] smses;
	
	private Date created;
	
	private Date updated;
	
	private String trackingOriginCountry;
	
	private String trackingDestinationCountry;
	
	private String trackingKey;
	
	private String trackingPostalcode;
	
	private Date trackingShipDate;
	
	@Enumerated(EnumType.STRING)
	private ExternalTrackingState trackingState;

	public String[] getEmails() {
		return emails;
	}

	public void setEmails(String[] emails) {
		this.emails = emails;
	}

	public String[] getSmses() {
		return smses;
	}

	public void setSmses(String[] smses) {
		this.smses = smses;
	}

	public Date getExpectedDelivery() {
		return expectedDelivery;
	}

	public void setExpectedDelivery(Date expectedDelivery) {
		this.expectedDelivery = expectedDelivery;
	}

	public String getNote() {
		return note;
	}

	public void setNote(String note) {
		this.note = note;
	}

	public String getTitle() {
		return title;
	}

	public void setTitle(String title) {
		this.title = title;
	}

	public String getServiceId() {
		return serviceId;
	}

	public void setServiceId(String serviceId) {
		this.serviceId = serviceId;
	}

	public String getTrackingCode() {
		return trackingCode;
	}

	public void setTrackingCode(String trackingCode) {
		this.trackingCode = trackingCode;
	}
	
	@PrePersist
	protected void onCreate() { 
		Date now = new Date();
		this.setCreated(now);
		this.setUpdated(now);
	}

	@PreUpdate
	protected void onUpdate() {
		this.setUpdated(new Date());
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

	public String getTrackingOriginCountry() {
		return trackingOriginCountry;
	}

	public void setTrackingOriginCountry(String trackingOriginCountry) {
		this.trackingOriginCountry = trackingOriginCountry;
	}

	public String getTrackingDestinationCountry() {
		return trackingDestinationCountry;
	}

	public void setTrackingDestinationCountry(String trackingDestinationCountry) {
		this.trackingDestinationCountry = trackingDestinationCountry;
	}

	public String getTrackingKey() {
		return trackingKey;
	}

	public void setTrackingKey(String trackingKey) {
		this.trackingKey = trackingKey;
	}

	public String getTrackingPostalcode() {
		return trackingPostalcode;
	}

	public void setTrackingPostalcode(String trackingPostalcode) {
		this.trackingPostalcode = trackingPostalcode;
	}

	public Date getTrackingShipDate() {
		return trackingShipDate;
	}

	public void setTrackingShipDate(Date trackingShipDate) {
		this.trackingShipDate = trackingShipDate;
	}

	public ExternalTrackingState getTrackingState() {
		return trackingState;
	}

	public void setTrackingState(ExternalTrackingState trackingState) {
		this.trackingState = trackingState;
	}

	public void generateTrackingNumber() {
		StringBuilder builder = new StringBuilder();
		builder.append(this.trackingCode)
			   .append("-")
			   .append(new Date().getTime());
		this.trackingNumber = builder.toString();
	}

	public String getTrackingNumber() {
		return trackingNumber;
	}

	public String getOrderCode() {
		return orderCode;
	}

	public void setOrderCode(String orderCode) {
		this.orderCode = orderCode;
	}
	
}
