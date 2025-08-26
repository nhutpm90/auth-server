package com.ilogic.microservices.auth.model.wrapper;

import com.ilogic.microservices.auth.model.order.MileInfo;
import com.ilogic.microservices.auth.model.order.OrderBooking;

public class OrderBagWrapper {
	private String orderCode;	
	private String shipmentCode;
	private String bagPrefix;
	
	public OrderBagWrapper(OrderBooking ord) {
		this.setOrderCode(ord.getOrderCode());
		this.setShipmentCode(ord.getShipmentCode());
		MileInfo mi = ord.getCurrentMileInfo();
		if (mi != null) {
			this.setBagPrefix(mi.getBagCode());
		}
	}
		
	public String getOrderCode() {
		return orderCode;
	}
	public void setOrderCode(String orderCode) {
		this.orderCode = orderCode;
	}

	public String getBagPrefix() {
		return bagPrefix;
	}
	public void setBagPrefix(String bagPrefix) {
		this.bagPrefix = bagPrefix;
	}

	public String getShipmentCode() {
		return shipmentCode;
	}

	public void setShipmentCode(String shipmentCode) {
		this.shipmentCode = shipmentCode;
	}
}
