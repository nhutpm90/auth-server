package com.ilogic.microservices.auth.model.wrapper;

public class VietstarOrderResponseWrapper extends VietstarResponseWrapper {

	private VietstarCreateOrderResponse data;

	public VietstarCreateOrderResponse getData() {
		return data;
	}

	public void setData(VietstarCreateOrderResponse data) {
		this.data = data;
	}

}
