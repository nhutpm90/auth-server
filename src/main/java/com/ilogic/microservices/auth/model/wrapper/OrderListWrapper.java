package com.ilogic.microservices.auth.model.wrapper;

import java.util.List;

public class OrderListWrapper {
	
	private List<OrderInfoWrapper> orderList;
	private String hubCode;
	private Double lat;
	private Double lng;
	public List<OrderInfoWrapper> getOrderList() {
		return orderList;
	}
	public void setOrderList(List<OrderInfoWrapper> orderList) {
		this.orderList = orderList;
	}
	public String getHubCode() {
		return hubCode;
	}
	public void setHubCode(String hubCode) {
		this.hubCode = hubCode;
	}
	public Double getLat() {
		return lat;
	}
	public void setLat(Double lat) {
		this.lat = lat;
	}
	public Double getLng() {
		return lng;
	}
	public void setLng(Double lng) {
		this.lng = lng;
	}
	
}
