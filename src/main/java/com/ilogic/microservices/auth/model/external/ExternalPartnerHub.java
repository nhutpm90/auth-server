package com.ilogic.microservices.auth.model.external;

import java.util.ArrayList;
import java.util.List;

import javax.persistence.ElementCollection;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;

import com.fasterxml.jackson.annotation.JsonIgnore;

@Entity
public class ExternalPartnerHub {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private long id;

	private String hubCode;

	private String name;

	private Boolean isActive;

	private String ilogicHubCode;
	
	@ManyToOne
	@JoinColumn(name = "external_api_key_id", nullable = false)
	@JsonIgnore
	private ExternalApiKey externalApiKey;

	@ElementCollection(targetClass = String.class)
	private List<String> drivers = new ArrayList<String>();
	
	public long getId() {
		return id;
	}

	public void setId(long id) {
		this.id = id;
	}

	public String getHubCode() {
		return hubCode;
	}

	public void setHubCode(String hubCode) {
		this.hubCode = hubCode;
	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public Boolean getIsActive() {
		return isActive;
	}

	public void setIsActive(Boolean isActive) {
		this.isActive = isActive;
	}

	public ExternalApiKey getExternalApiKey() {
		return externalApiKey;
	}

	public void setExternalApiKey(ExternalApiKey externalApiKey) {
		this.externalApiKey = externalApiKey;
	}

	public List<String> getDrivers() {
		return drivers;
	}

	public void setDrivers(List<String> drivers) {
		this.drivers = drivers;
	}

	public String getIlogicHubCode() {
		return ilogicHubCode;
	}

	public void setIlogicHubCode(String ilogicHubCode) {
		this.ilogicHubCode = ilogicHubCode;
	}
}