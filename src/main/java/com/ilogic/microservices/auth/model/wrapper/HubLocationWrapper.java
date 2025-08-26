package com.ilogic.microservices.auth.model.wrapper;

import java.math.BigInteger;
import java.sql.Time;
import java.text.SimpleDateFormat;

public class HubLocationWrapper {
	private String name;
	private String code;
	private String hubType;
	private String address;
	private Long locationId;
	private Double lat;
	private Double lng;
	private Double distance;
	private String startWorkingHour;
	private String endWorkingHour;
	
	public HubLocationWrapper(){
	}	

	public HubLocationWrapper(Object[] record){
		this((String)record[0], (String)record[1], ((BigInteger)record[2]).longValue(), 
				(Double)record[3], (Double)record[4], (Double)record[5]);
		if (record.length > 6) {
			this.setHubType((String)record[6]);
		}
		if (record.length > 7) {
			this.setAddress((String)record[7]);
		}
		if (record.length > 9) {
			SimpleDateFormat sdf = new SimpleDateFormat("HH:mm");
			if (record[8] != null) {
				this.setStartWorkingHour(sdf.format((Time)record[8]));
			}
			if (record[9] != null) {
				this.setEndWorkingHour(sdf.format((Time)record[9]));
			}
		}
	}
	public HubLocationWrapper(String name, String code,  
			Long locationId, Double lat, Double lng, Double distance) {
		this(name, code, lat, lng, distance);
		this.setLocationId(locationId);
	}
	public HubLocationWrapper(String name, String code, 
			Double lat, Double lng, Double distance) {
		this.setName(name);
		this.setCode(code);
		this.setLat(lat);
		this.setLng(lng);
		this.setDistance(distance);
	}
	
	public String getName() {
		return name;
	}
	public void setName(String name) {
		this.name = name;
	}
	public String getCode() {
		return code;
	}
	public void setCode(String code) {
		this.code = code;
	}
	public Double getDistance() {
		return distance;
	}
	public void setDistance(Double distance) {
		this.distance = distance;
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
	public Long getLocationId() {
		return locationId;
	}
	public void setLocationId(Long locId) {
		this.locationId = locId;
	}

	public String getHubType() {
		return hubType;
	}

	public void setHubType(String hubType) {
		this.hubType = hubType;
	}

	public String getAddress() {
		return address;
	}

	public void setAddress(String address) {
		this.address = address;
	}

	public String getStartWorkingHour() {
		return startWorkingHour;
	}

	public void setStartWorkingHour(String startWorkingHour) {
		this.startWorkingHour = startWorkingHour;
	}

	public String getEndWorkingHour() {
		return endWorkingHour;
	}

	public void setEndWorkingHour(String endWorkingHour) {
		this.endWorkingHour = endWorkingHour;
	}
}
