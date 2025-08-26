package com.ilogic.microservices.auth.model.external;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;

import com.fasterxml.jackson.annotation.JsonIgnore;

@Entity
public class ExternalPartnerCustomConfig {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(columnDefinition = "TEXT")
	private String jsonConfig;

	@ManyToOne
	@JoinColumn(name = "external_api_key_id", nullable = false)
	@JsonIgnore
	private ExternalApiKey externalApiKey;

	private String hubCode;
	
	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public String getJsonConfig() {
		return jsonConfig;
	}

	public void setJsonConfig(String jsonConfig) {
		this.jsonConfig = jsonConfig;
	}

	public ExternalApiKey getExternalApiKey() {
		return externalApiKey;
	}

	public void setExternalApiKey(ExternalApiKey externalApiKey) {
		this.externalApiKey = externalApiKey;
	}

	public String getHubCode() {
		return hubCode;
	}

	public void setHubCode(String hubCode) {
		this.hubCode = hubCode;
	}
}