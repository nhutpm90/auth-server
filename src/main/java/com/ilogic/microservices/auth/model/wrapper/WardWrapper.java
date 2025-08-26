package com.ilogic.microservices.auth.model.wrapper;

import com.ilogic.microservices.auth.model.District;
import com.ilogic.microservices.auth.model.Ward;
import com.ilogic.microservices.model.location.WardLevel;

public class WardWrapper {
	private Long id;
	private String province;
	private Long districtId;
	private String district;
	private WardLevel wardLevel;
	private String ward;
	private String unaccentWard;
	
	public WardWrapper(District district, Ward ward) {
		this.setId(ward.getId());
		this.setWard(ward.getWard());
		this.setUnaccentWard(ward.getUnaccentWard());
		if (district != null) {
			this.setProvince(district.getProvince());
			this.setDistrict(district.getDistrict());
			this.setWardLevel(district.getWardLevel());
			this.setDistrictId(district.getId());
		}
	}
	
	public Long getId() {
		return id;
	}
	public void setId(Long id) {
		this.id = id;
	}
	public String getDistrict() {
		return district;
	}
	public void setDistrict(String district) {
		this.district = district;
	}
	public WardLevel getWardLevel() {
		return wardLevel;
	}
	public void setWardLevel(WardLevel wardLevel) {
		this.wardLevel = wardLevel;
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

	public String getProvince() {
		return province;
	}

	public void setProvince(String province) {
		this.province = province;
	}

	public Long getDistrictId() {
		return districtId;
	}

	public void setDistrictId(Long districtId) {
		this.districtId = districtId;
	}
}
