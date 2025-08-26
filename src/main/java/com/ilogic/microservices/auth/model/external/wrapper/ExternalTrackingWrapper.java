package com.ilogic.microservices.auth.model.external.wrapper;

import java.util.List;
import java.util.stream.Collectors;

import javax.validation.constraints.NotNull;

import com.ilogic.microservices.auth.model.audit.OrderTracking;
import com.ilogic.microservices.auth.model.wrapper.OrderTrackingWrapper;


public class ExternalTrackingWrapper {
	private String serviceId;
	private String trackingCode;
	private List<OrderTrackingWrapper> orderTrackings;
	
	public ExternalTrackingWrapper(@NotNull String serviceId,
			@NotNull String trackingCode,
			@NotNull List<OrderTracking> trackings) {
		this.setServiceId(serviceId);
		this.setTrackingCode(trackingCode);
		
		List<OrderTrackingWrapper> wrpTrackings = 
				trackings.stream().map(t -> new OrderTrackingWrapper(t)).collect(Collectors.toList());
		this.setOrderTrackings(wrpTrackings);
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

	public List<OrderTrackingWrapper> getOrderTrackings() {
		return orderTrackings;
	}

	public void setOrderTrackings(List<OrderTrackingWrapper> orderTrackings) {
		this.orderTrackings = orderTrackings;
	}

}
