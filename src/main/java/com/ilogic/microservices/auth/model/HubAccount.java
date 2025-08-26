package com.ilogic.microservices.auth.model;

import java.util.Date;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.OneToOne;

import com.fasterxml.jackson.annotation.JsonIgnore;

@Entity
public class HubAccount {
	
	@Id
	@Column(unique = true)
	@JsonIgnore
	private Long id; // Mapping to Account ID
	private String activateToken;
	private Date activateTokenExperation;	
	private String hubberCode;

	@OneToOne
	private Hub hub;	
	
	public Long getId() {
		return id;
	}


	public void setId(Long id) {
		this.id = id;
	}


	public String getActivateToken() {
		return activateToken;
	}


	public void setActivateToken(String activateToken) {
		this.activateToken = activateToken;
	}


	public Date getActivateTokenExperation() {
		return activateTokenExperation;
	}


	public void setActivateTokenExperation(Date activateTokenExperation) {
		this.activateTokenExperation = activateTokenExperation;
	}

	public HubAccount() {		
	}

	public HubAccount(Long id) {
		this.id = id;
	}

	public Hub getHub() {
		return hub;
	}

	public void setHub(Hub hub) {
		this.hub = hub;
	}


	public String getHubberCode() {
		return hubberCode;
	}


	public void setHubberCode(String hubberCode) {
		this.hubberCode = hubberCode;
	}	
}
