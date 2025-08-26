package com.ilogic.microservices.auth.model.external;

import java.util.ArrayList;
import java.util.List;

import javax.persistence.Column;
import javax.persistence.ElementCollection;
import javax.persistence.Entity;
import javax.persistence.EnumType;
import javax.persistence.Enumerated;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;

@Entity
public class ExternalPartnerHubProfile {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private long id;

	@Column(unique = true)
	private String profileCode;

	private Boolean isActive;

	@ElementCollection(targetClass = String.class)
	private List<String> hubCodes = new ArrayList<String>();

	@Enumerated(EnumType.STRING)
	private ExternalHubProfileType profileType;
	
	private String serviceId;
	private Long rentBoxFee;
	private Long overdueFee;
	
	private Long instantOrderLimit;
	
	public long getId() {
		return id;
	}

	public void setId(long id) {
		this.id = id;
	}

	public String getProfileCode() {
		return profileCode;
	}

	public void setProfileCode(String profileCode) {
		this.profileCode = profileCode;
	}

	public Boolean getIsActive() {
		return isActive;
	}

	public void setIsActive(Boolean isActive) {
		this.isActive = isActive;
	}

	public List<String> getHubCodes() {
		return hubCodes;
	}

	public void setHubCodes(List<String> hubCodes) {
		this.hubCodes = hubCodes;
	}

	public ExternalHubProfileType getProfileType() {
		return profileType;
	}

	public void setProfileType(ExternalHubProfileType profileType) {
		this.profileType = profileType;
	}

	public String getServiceId() {
		return serviceId;
	}

	public void setServiceId(String serviceId) {
		this.serviceId = serviceId;
	}

	public Long getInstantOrderLimit() {
		return instantOrderLimit;
	}

	public void setInstantOrderLimit(Long instantOrderLimit) {
		this.instantOrderLimit = instantOrderLimit;
	}

	public Long getRentBoxFee() {
		return rentBoxFee;
	}

	public void setRentBoxFee(Long rentBoxFee) {
		this.rentBoxFee = rentBoxFee;
	}

	public Long getOverdueFee() {
		return overdueFee;
	}

	public void setOverdueFee(Long overdueFee) {
		this.overdueFee = overdueFee;
	}
}