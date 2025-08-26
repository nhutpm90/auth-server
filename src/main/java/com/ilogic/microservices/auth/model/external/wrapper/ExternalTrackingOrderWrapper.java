package com.ilogic.microservices.auth.model.external.wrapper;

import java.util.Date;
import java.util.List;

import com.ilogic.microservices.auth.model.external.ExternalTrackingState;
import com.ilogic.microservices.auth.model.wrapper.CheckPointWrapper;
import com.ilogic.microservices.model.order.OrderStatus;

public class ExternalTrackingOrderWrapper {	
	private String trackingCode;
	
	private String trackingNumber;
	
	private String orderCode;
	
	private String slug;
		
	private String customerName;
	
	private String[] emails;
	
	private String[] smses;
	
	private String expectedDelivery;
	
	private String note;
	
	private Date shipmentPickupDate;
	
	private Date shipmentDeliveryDate;
	
	private String shipmentType;
	
	private String shipmentWeight;
	
	private String shipmentSize;
	
	private OrderStatus status;
	
	private String title;
	
	private List<CheckPointWrapper> checkPoints;
	
	private String trackingAccountNumber;
	
	private String trackingOriginCountry;
	
	private String trackingDestinationCountry;
	
	private String trackingPostalCode;
	
	private String trackingShipDate;
	
	private ExternalTrackingState trackingState;

	public String getTrackingOrderCode() {
		return orderCode;
	}

	public void setTrackingOrderCode(String trackingOrderCode) {
		this.orderCode = trackingOrderCode;
	}

	public String getTrackingNumber() {
		return trackingNumber;
	}

	public void setTrackingNumber(String trackingNumber) {
		this.trackingNumber = trackingNumber;
	}

	public String getSlug() {
		return slug;
	}

	public void setSlug(String slug) {
		this.slug = slug;
	}

	public String getCustomerName() {
		return customerName;
	}

	public void setCustomerName(String customerName) {
		this.customerName = customerName;
	}

	public String getExpectedDelivery() {
		return expectedDelivery;
	}

	public void setExpectedDelivery(String expectedDelivery) {
		this.expectedDelivery = expectedDelivery;
	}

	public String getNote() {
		return note;
	}

	public void setNote(String note) {
		this.note = note;
	}

	public Date getShipmentPickupDate() {
		return shipmentPickupDate;
	}

	public void setShipmentPickupDate(Date shipmentPickupDate) {
		this.shipmentPickupDate = shipmentPickupDate;
	}

	public Date getShipmentDeliveryDate() {
		return shipmentDeliveryDate;
	}

	public void setShipmentDeliveryDate(Date shipmentDeliveryDate) {
		this.shipmentDeliveryDate = shipmentDeliveryDate;
	}

	public String getShipmentType() {
		return shipmentType;
	}

	public void setShipmentType(String shipmentType) {
		this.shipmentType = shipmentType;
	}

	public String getShipmentWeight() {
		return shipmentWeight;
	}

	public void setShipmentWeight(String shipmentWeight) {
		this.shipmentWeight = shipmentWeight;
	}

	public String getShipmentSize() {
		return shipmentSize;
	}

	public void setShipmentSize(String shipmentSize) {
		this.shipmentSize = shipmentSize;
	}

	public OrderStatus getStatus() {
		return status;
	}

	public void setStatus(OrderStatus status) {
		this.status = status;
	}

	public String getTitle() {
		return title;
	}

	public void setTitle(String title) {
		this.title = title;
	}

	public List<CheckPointWrapper> getCheckPoints() {
		return checkPoints;
	}

	public void setCheckPoints(List<CheckPointWrapper> checkPoints) {
		this.checkPoints = checkPoints;
	}

	public String getTrackingAccountNumber() {
		return trackingAccountNumber;
	}

	public void setTrackingAccountNumber(String trackingAccountNumber) {
		this.trackingAccountNumber = trackingAccountNumber;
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

	public String getTrackingPostalCode() {
		return trackingPostalCode;
	}

	public void setTrackingPostalCode(String trackingPostalCode) {
		this.trackingPostalCode = trackingPostalCode;
	}

	public String getTrackingShipDate() {
		return trackingShipDate;
	}

	public void setTrackingShipDate(String trackingShipDate) {
		this.trackingShipDate = trackingShipDate;
	}

	public ExternalTrackingState getTrackingState() {
		return trackingState;
	}

	public void setTrackingState(ExternalTrackingState trackingState) {
		this.trackingState = trackingState;
	}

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

	public String getTrackingCode() {
		return trackingCode;
	}

	public void setTrackingCode(String trackingCode) {
		this.trackingCode = trackingCode;
	}
	
	
}
