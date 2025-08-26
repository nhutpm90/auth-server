package com.ilogic.microservices.auth.model.route;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;

@Entity
public class AreaCode {	
	// https://en.wikipedia.org/wiki/Provinces_of_Vietnam
	@Id
	@GeneratedValue(strategy = GenerationType.AUTO)
	private Long id;
	
	@Column(unique = true)	
	private String provinceCode; 
	private String regionCode;
	@Column(unique = true)	
	private String areaCode; // Used for Sorting naming
	
	private String areaName;
	private String unaccentAreaName;
	
	// False if iLogic covers this area
	private Boolean blocked;
	
	private String licensePlate;
	private String region;
	private String mainZone;
	private String country;
	
	private Double centerLat;
	private Double centerLng;
	
	private Boolean interchange = false;
	
	public String getAreaCode() {
		return areaCode;
	}

	public void setAreaCode(String areaCode) {
		this.areaCode = areaCode;
	}

	public String getAreaName() {
		return areaName;
	}

	public void setAreaName(String areaName) {
		this.areaName = areaName;
	}

	public Boolean getBlocked() {
		return blocked;
	}

	public void setBlocked(Boolean blocked) {
		this.blocked = blocked;
	}

	public String getLicensePlate() {
		return licensePlate;
	}

	public void setLicensePlate(String licensePlate) {
		this.licensePlate = licensePlate;
	}

	public String getRegion() {
		return region;
	}

	public void setRegion(String region) {
		this.region = region;
	}

	public String getMainZone() {
		return mainZone;
	}

	public void setMainZone(String mainZone) {
		this.mainZone = mainZone;
	}

	public String getProvinceCode() {
		return provinceCode;
	}

	public void setProvinceCode(String provinceCode) {
		this.provinceCode = provinceCode;
	}

	public String getCountry() {
		return country;
	}

	public void setCountry(String country) {
		this.country = country;
	}

	public Boolean interchange() {
		return interchange;
	}

	public void setInterchange(Boolean interchange) {
		this.interchange = interchange;
	}

	public String getUnaccentAreaName() {
		return unaccentAreaName;
	}

	public void setUnaccentAreaName(String unaccentAreaName) {
		this.unaccentAreaName = unaccentAreaName;
	}

	public Double getCenterLat() {
		return centerLat;
	}
	
	public void setCenterLat(Double centerLat) {
		this.centerLat = centerLat;
	}
	
	public Double getCenterLng() {
		return centerLng;
	}

	public void setCenterLng(Double centerLng) {
		this.centerLng = centerLng;
	}

	public String getRegionCode() {
		return regionCode;
	}

	public void setRegionCode(String regionCode) {
		this.regionCode = regionCode;
	}
}
