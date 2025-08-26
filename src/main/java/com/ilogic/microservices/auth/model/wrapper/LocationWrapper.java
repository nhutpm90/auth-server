package com.ilogic.microservices.auth.model.wrapper;

import javax.validation.constraints.NotNull;

import com.ilogic.microservices.auth.model.route.Location;

public class LocationWrapper {
	private String address;
	private Double lat;
	private Double lng;
	
	public LocationWrapper(@NotNull Location loc) {
		this(loc.getAddress(), loc.getLat(), loc.getLng());
	}
		
	public LocationWrapper(String address, Double lat, Double lng) {
		this.setAddress(address);
		this.setLat(lat);
		this.setLng(lng);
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

	public String getAddress() {
		return address;
	}

	public void setAddress(String address) {
		this.address = address;
	}
}
