package com.ilogic.microservices.auth.service.externalorder.dhl;

import java.util.List;
import java.util.Map;

import com.ilogic.microservices.model.order.OrderStatus;

public class DHLRequestEntity {

	private String trackingNumber;
	private OrderStatus status;

	private Map<String, String> partnerConfigs;

	// piece ids
	private List<String> pieceIds;

	public String getTrackingNumber() {
		return trackingNumber;
	}

	public void setTrackingNumber(String trackingNumber) {
		this.trackingNumber = trackingNumber;
	}

	public OrderStatus getStatus() {
		return status;
	}

	public void setStatus(OrderStatus status) {
		this.status = status;
	}

	public List<String> getPieceIds() {
		return pieceIds;
	}

	public void setPieceIds(List<String> pieceIds) {
		this.pieceIds = pieceIds;
	}

	public Map<String, String> getPartnerConfigs() {
		return partnerConfigs;
	}

	public void setPartnerConfigs(Map<String, String> partnerConfigs) {
		this.partnerConfigs = partnerConfigs;
	}

}
