package com.ilogic.microservices.auth.model.external.wrapper;

import com.ilogic.microservices.model.order.OrderStatus;

public class ExternalDropOffParcelWrapper {

	private String waybill;
	private OrderStatus status;

	public String getWaybill() {
		return waybill;
	}

	public void setWaybill(String waybill) {
		this.waybill = waybill;
	}

	public OrderStatus getStatus() {
		return status;
	}

	public void setStatus(OrderStatus status) {
		this.status = status;
	}

}
