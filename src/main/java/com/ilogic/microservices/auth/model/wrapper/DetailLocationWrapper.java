package com.ilogic.microservices.auth.model.wrapper;

public class DetailLocationWrapper extends LocationWrapper {
	private String placeName;
	private String street;
	private String level2;
	private String level1;	
	private Double distance;
		
	public DetailLocationWrapper(Object[] record) {	
		this((Double)record[0], (Double)record[1], 
			 (String)record[2], (String)record[3], (String)record[4], (String)record[5],
			 (Double)record[6]);
	}
	
	public DetailLocationWrapper(
			Double lat, Double lng, 
			String street, String level1, String level2, String address,
			Double distance) {
		super(address, lat, lng);
		this.setStreet(street);
		this.setLevel1(level1);
		this.setLevel2(level2);
		this.setDistance(distance);
	}

	public String getStreet() {
		return street;
	}

	public void setStreet(String street) {
		this.street = street;
	}

	public String getLevel1() {
		return level1;
	}

	public void setLevel1(String level1) {
		this.level1 = level1;
	}

	public String getLevel2() {
		return level2;
	}

	public void setLevel2(String level2) {
		this.level2 = level2;
	}

	public String getPlaceName() {
		return placeName;
	}

	public void setPlaceName(String placeName) {
		this.placeName = placeName;
	}

	public Double getDistance() {
		return distance;
	}

	public void setDistance(Double distance) {
		this.distance = distance;
	}
	
}
