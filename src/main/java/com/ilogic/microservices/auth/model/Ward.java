package com.ilogic.microservices.auth.model;

import javax.persistence.Entity;
import javax.persistence.EnumType;
import javax.persistence.Enumerated;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;

import com.ilogic.microservices.model.location.WardLevel;

@Entity
public class Ward {
	@Id
	@GeneratedValue(strategy = GenerationType.AUTO)
	private Long id;
	private Long districtId; // Link to district
	private String ward;
	private String unaccentWard;
	
	private Boolean blocked = false;
	
	public Long getId() {
		return id;
	}
	public void setId(Long id) {
		this.id = id;
	}
	public Long getDistrictId() {
		return districtId;
	}
	public void setDistrictId(Long districtId) {
		this.districtId = districtId;
	}
	public String getWard() {
		return ward;
	}
	public void setWard(String ward) {
		this.ward = ward;
	}
	public String getUnaccentWard() {
		return unaccentWard;
	}
	public void setUnaccentWard(String unaccentWard) {
		this.unaccentWard = unaccentWard;
	}
	public Boolean getBlocked() {
		return blocked;
	}
	public void setBlocked(Boolean blocked) {
		this.blocked = blocked;
	}
}
