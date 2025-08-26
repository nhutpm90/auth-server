package com.ilogic.microservices.auth.model.external;

import java.util.List;

import javax.persistence.Column;
import javax.persistence.ElementCollection;
import javax.persistence.Entity;
import javax.persistence.EnumType;
import javax.persistence.Enumerated;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.ilogic.microservices.auth.model.Role;

@Entity
public class ExternalPartnerAccount {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private long id;

	@Column(unique = true)
	private String username;

	@ManyToOne
	@JoinColumn(name = "external_api_key_id", nullable = false)
	@JsonIgnore
	private ExternalApiKey externalApiKey;

	@Enumerated(EnumType.STRING)
	@ElementCollection(fetch = FetchType.EAGER)
	private List<Role> roles;

	private String collectOverdueType;
	
    @ElementCollection(targetClass = String.class)
	private List<String> overdueHubCodes;
    
	public long getId() {
		return id;
	}

	public void setId(long id) {
		this.id = id;
	}

	public String getUsername() {
		return username;
	}

	public void setUsername(String username) {
		this.username = username;
	}

	public ExternalApiKey getExternalApiKey() {
		return externalApiKey;
	}

	public void setExternalApiKey(ExternalApiKey externalApiKey) {
		this.externalApiKey = externalApiKey;
	}

	public List<Role> getRoles() {
		return roles;
	}

	public void setRoles(List<Role> roles) {
		this.roles = roles;
	}

	public List<String> getOverdueHubCodes() {
		return overdueHubCodes;
	}

	public void setOverdueHubCodes(List<String> overdueHubCodes) {
		this.overdueHubCodes = overdueHubCodes;
	}

	public String getCollectOverdueType() {
		return collectOverdueType;
	}

	public void setCollectOverdueType(String collectOverdueType) {
		this.collectOverdueType = collectOverdueType;
	}
}