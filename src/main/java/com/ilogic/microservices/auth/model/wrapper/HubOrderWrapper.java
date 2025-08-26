package com.ilogic.microservices.auth.model.wrapper;

import java.util.List;

public class HubOrderWrapper {
	
	private String hubCode;
	private String driverCode;
	private List<OrderDetailWrapper> orderList;
	
	public HubOrderWrapper(
			String hubCode, String driverCode, List<OrderDetailWrapper> orderList) {
		this.hubCode = hubCode;
		this.driverCode = driverCode;
		this.orderList = orderList;
	}
	
	public String getHubCode() {
		return hubCode;
	}
	public void setHubCode(String hubCode) {
		this.hubCode = hubCode;
	}
	public String getDriverCode() {
		return driverCode;
	}
	public void setDriverCode(String driverCode) {
		this.driverCode = driverCode;
	}

	public List<OrderDetailWrapper> getOrderList() {
		return orderList;
	}
	public void setOrderList(List<OrderDetailWrapper> orderList) {
		this.orderList = orderList;
	}
}
