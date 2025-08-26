package com.ilogic.microservices.auth.model;

import javax.persistence.Entity;
import javax.persistence.EnumType;
import javax.persistence.Enumerated;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;

import com.ilogic.microservices.model.location.WardLevel;

@Entity
public class District {
	@Id
	@GeneratedValue(strategy = GenerationType.AUTO)
	private Long id;
	private String district;
	private String province; // Area name
	
	private String unaccentDistrict;
	
	private String hubCode;
	
	private String zoneCode;
	
	@Enumerated(EnumType.STRING)
	private WardLevel wardLevel;
	private Boolean blocked = false;
	
	public String getDistrict() {
		return district;
	}
	public void setDistrict(String district) {
		this.district = district;
	}
	public String getProvince() {
		return province;
	}
	public void setProvince(String province) {
		this.province = province;
	}
	public String getHubCode() {
		return hubCode;
	}
	public void setHubCode(String hubCode) {
		this.hubCode = hubCode;
	}
	public Boolean getBlocked() {
		return blocked;
	}
	public void setBlocked(Boolean blocked) {
		this.blocked = blocked;
	}
	public WardLevel getWardLevel() {
		return wardLevel;
	}
	public void setWardLevel(WardLevel wardLevel) {
		this.wardLevel = wardLevel;
	}
	public String getZoneCode() {
		return zoneCode;
	}
	public void setZoneCode(String zoneCode) {
		this.zoneCode = zoneCode;
	}
	public String getUnaccentDistrict() {
		return unaccentDistrict;
	}
	public void setUnaccentDistrict(String unaccentDistrict) {
		this.unaccentDistrict = unaccentDistrict;
	}
	public Long getId() {
		return id;
	}
	public void setId(Long id) {
		this.id = id;
	}
}
