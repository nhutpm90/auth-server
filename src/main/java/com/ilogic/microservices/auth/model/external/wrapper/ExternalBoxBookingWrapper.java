package com.ilogic.microservices.auth.model.external.wrapper;

import java.util.List;

import com.ilogic.microservices.auth.model.BoxSize;
import com.ilogic.microservices.auth.model.Hub;
import com.ilogic.microservices.auth.model.external.ExternalApiKey;
import com.ilogic.microservices.auth.model.order.GoodsCategory;
import com.ilogic.microservices.auth.model.order.OrderBooking;
import com.ilogic.microservices.auth.model.order.ParcelDimension;
import com.ilogic.microservices.auth.model.wrapper.BoxTokenWrapper;
import com.ilogic.microservices.auth.model.wrapper.BoxWrapper;

public class ExternalBoxBookingWrapper {
	private String trackingCode;
	private ExternalOrderWrapper orderBooking;
	private ExternalContactWrapper pickupInfo;
	private ExternalContactWrapper dropoffInfo;
	private ExternalHubWrapper hub;
	private String serviceId;
	
	private List<ExternalOrderPartialWrapper> partials;
	
	private String extraParams;
	
	private BoxTokenWrapper boxToken;
	
	private BoxWrapper boxWrapper;
	
	public ExternalBoxBookingWrapper(ExternalApiKey keyInfo, 
			String trackingCode,
			OrderBooking ord, GoodsCategory category, ParcelDimension parcelSize,
			Hub hub, BoxSize boxSize) {
		this.setTrackingCode(trackingCode);
		this.setServiceId(keyInfo.getServiceId());
		this.setOrderBooking(new ExternalOrderWrapper(ord, parcelSize, boxSize, category));
		if(ord.getPickupInfo() != null) {
			this.setPickupInfo(new ExternalContactWrapper(ord.getPickupInfo()));
		}
		if(ord.getDropOffInfo() != null) {
			this.setDropoffInfo(new ExternalContactWrapper(ord.getDropOffInfo()));
		}
		this.setHub(new ExternalHubWrapper(hub));
	}

	public ExternalBoxBookingWrapper(ExternalApiKey keyInfo, 
			String trackingCode,
			OrderBooking ord, GoodsCategory category, ParcelDimension parcelSize,
			Hub hub, BoxSize boxSize,
			String secretKey) {
		this(keyInfo, trackingCode, ord, category, parcelSize, hub, boxSize);
		ExternalOrderWrapper ordWrp = this.getOrderBooking();
		if (ordWrp != null) {
			ordWrp.setSecretKey(secretKey);
		}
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

	public String getServiceId() {
		return serviceId;
	}

	public void setServiceId(String serviceId) {
		this.serviceId = serviceId;
	}

	public ExternalHubWrapper getHub() {
		return hub;
	}

	public void setHub(ExternalHubWrapper hub) {
		this.hub = hub;
	}

	public List<ExternalOrderPartialWrapper> getPartials() {
		return partials;
	}

	public void setPartials(List<ExternalOrderPartialWrapper> partials) {
		this.partials = partials;
	}

	public String getExtraParams() {
		return extraParams;
	}

	public void setExtraParams(String extraParams) {
		this.extraParams = extraParams;
	}

	public BoxTokenWrapper getBoxToken() {
		return boxToken;
	}

	public void setBoxToken(BoxTokenWrapper boxToken) {
		this.boxToken = boxToken;
	}

	public BoxWrapper getBoxWrapper() {
		return boxWrapper;
	}

	public void setBoxWrapper(BoxWrapper boxWrapper) {
		this.boxWrapper = boxWrapper;
	}
}
