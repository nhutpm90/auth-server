package com.ilogic.microservices.auth.model.external.wrapper;

import com.ilogic.microservices.auth.model.BoxSize;
import com.ilogic.microservices.auth.model.Hub;
import com.ilogic.microservices.auth.model.external.ExternalApiKey;
import com.ilogic.microservices.auth.model.order.OrderBooking;
import com.ilogic.microservices.auth.model.order.ParcelDimension;
import com.ilogic.microservices.auth.model.route.Location;


public class ExternalDeliveryWrapper {
	private String trackingCode;
	private ExternalOrderWrapper orderBooking;
	private ExternalContactWrapper pickupInfo;
	private ExternalHubWrapper pickupHub;
	private ExternalContactWrapper dropoffInfo;
	private ExternalHubWrapper dropoffHub;
	private String serviceId;
	
	private Location dropoffLocation;
	
	public ExternalDeliveryWrapper(ExternalApiKey keyInfo, 
			String trackingCode,
			OrderBooking ord, ParcelDimension parcelSize, BoxSize boxSize,
			Hub pickupHub, Hub dropoffHub) {
		this.setTrackingCode(trackingCode);
		this.setServiceId(keyInfo.getServiceId());
		this.setOrderBooking(new ExternalOrderWrapper(ord, parcelSize,boxSize));
		if(ord.getPickupInfo() != null) {
			this.setPickupInfo(new ExternalContactWrapper(ord.getPickupInfo()));
		}
		this.setPickupHub(new ExternalHubWrapper(pickupHub));
		if(ord.getDropOffInfo() != null) {
			this.setDropoffInfo(new ExternalContactWrapper(ord.getDropOffInfo()));
		}
		this.setDropoffHub(new ExternalHubWrapper(dropoffHub));
		this.setDropoffLocation(ord.getDropOffLocation());
	}

	public String getTrackingCode() {
		return trackingCode;
	}

	public void setTrackingCode(String trackingCode) {
		this.trackingCode = trackingCode;
	}

	public ExternalOrderWrapper getOrderBooking() {
		return orderBooking;
	}

	public void setOrderBooking(ExternalOrderWrapper orderBooking) {
		this.orderBooking = orderBooking;
	}

	public ExternalContactWrapper getPickupInfo() {
		return pickupInfo;
	}

	public void setPickupInfo(ExternalContactWrapper pickupInfo) {
		this.pickupInfo = pickupInfo;
	}

	public ExternalContactWrapper getDropoffInfo() {
		return dropoffInfo;
	}

	public void setDropoffInfo(ExternalContactWrapper dropoffInfo) {
		this.dropoffInfo = dropoffInfo;
	}

	public ExternalHubWrapper getPickupHub() {
		return pickupHub;
	}

	public void setPickupHub(ExternalHubWrapper pickupHub) {
		this.pickupHub = pickupHub;
	}

	public ExternalHubWrapper getDropoffHub() {
		return dropoffHub;
	}

	public void setDropoffHub(ExternalHubWrapper dropoffHub) {
		this.dropoffHub = dropoffHub;
	}

	public String getServiceId() {
		return serviceId;
	}

	public void setServiceId(String serviceId) {
		this.serviceId = serviceId;
	}

	public Location getDropoffLocation() {
		return dropoffLocation;
	}

	public void setDropoffLocation(Location dropoffLocation) {
		this.dropoffLocation = dropoffLocation;
	}
}
