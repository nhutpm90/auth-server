package com.ilogic.microservices.auth.model.external;

import java.util.ArrayList;
import java.util.List;

import javax.persistence.Column;
import javax.persistence.ElementCollection;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;

@Entity
public class ExternalPartnerResourceProfile {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	private String profileName;

	private Boolean isActive;

	@ElementCollection(targetClass = String.class)
	private List<String> hubCodes = new ArrayList<String>();

	private String resourceVersion;
	private String resourceUrl;
	private String apkVersion;
	private String apkUrl;

	private String serviceId;
	
	@Column(columnDefinition = "TEXT")
	private String lockerConfig;
	
	private String partnerProfile;

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public String getProfileName() {
		return profileName;
	}

	public void setProfileName(String profileName) {
		this.profileName = profileName;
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

	public String getResourceVersion() {
		return resourceVersion;
	}

	public void setResourceVersion(String resourceVersion) {
		this.resourceVersion = resourceVersion;
	}

	public String getResourceUrl() {
		return resourceUrl;
	}

	public void setResourceUrl(String resourceUrl) {
		this.resourceUrl = resourceUrl;
	}

	public String getApkVersion() {
		return apkVersion;
	}

	public void setApkVersion(String apkVersion) {
		this.apkVersion = apkVersion;
	}

	public String getApkUrl() {
		return apkUrl;
	}

	public void setApkUrl(String apkUrl) {
		this.apkUrl = apkUrl;
	}

	public String getServiceId() {
		return serviceId;
	}

	public void setServiceId(String serviceId) {
		this.serviceId = serviceId;
	}
	
	public String getLockerConfig() {
		return lockerConfig;
	}

	public void setLockerConfig(String lockerConfig) {
		this.lockerConfig = lockerConfig;
	}
	public String getPartnerProfile() {
		return partnerProfile;
	}

	public void setPartnerProfile(String partnerProfile) {
		this.partnerProfile = partnerProfile;
	}
}