package com.ilogic.microservices.auth.model.external.wrapper;

import java.util.ArrayList;
import java.util.List;

import com.ilogic.microservices.auth.model.order.ParcelDimension;
import com.ilogic.microservices.model.order.OrderType;

public class ExternalDropOffBoxBookingWrapper {
	private String orderCode;
	private String trackingCode;
	private Long boxId;
	private String boxCode;
	private String waybill;

	// used for return_to_seller
	private String consigneePhone;
	private String consigneeEmail;

	private OrderType orderType;
	private ParcelDimension parcelSize;

	private List<ExternalDropOffParcelWrapper> parcels = new ArrayList<ExternalDropOffParcelWrapper>();

	private String orderMode;
	
	public String getWaybill() {
		return waybill;
	}

	public void setWaybill(String waybill) {
		this.waybill = waybill;
	}

	public String getOrderCode() {
		return orderCode;
	}

	public void setOrderCode(String orderCode) {
		this.orderCode = orderCode;
	}

	public String getTrackingCode() {
		return trackingCode;
	}

	public void setTrackingCode(String trackingCode) {
		this.trackingCode = trackingCode;
	}

	public String getBoxCode() {
		return boxCode;
	}

	public void setBoxCode(String boxCode) {
		this.boxCode = boxCode;
	}

	public Long getBoxId() {
		return boxId;
	}

	public void setBoxId(Long boxId) {
		this.boxId = boxId;
	}

	public List<ExternalDropOffParcelWrapper> getParcels() {
		return parcels;
	}

	public void setParcels(List<ExternalDropOffParcelWrapper> parcels) {
		this.parcels = parcels;
	}

	public OrderType getOrderType() {
		return orderType;
	}

	public void setOrderType(OrderType orderType) {
		this.orderType = orderType;
	}

	public String getConsigneePhone() {
		return consigneePhone;
	}

	public void setConsigneePhone(String consigneePhone) {
		this.consigneePhone = consigneePhone;
	}

	public String getConsigneeEmail() {
		return consigneeEmail;
	}

	public void setConsigneeEmail(String consigneeEmail) {
		this.consigneeEmail = consigneeEmail;
	}

	public ParcelDimension getParcelSize() {
		return parcelSize;
	}

	public void setParcelSize(ParcelDimension parcelSize) {
		this.parcelSize = parcelSize;
	}

	public String getOrderMode() {
		return orderMode;
	}

	public void setOrderMode(String orderMode) {
		this.orderMode = orderMode;
	}
}
