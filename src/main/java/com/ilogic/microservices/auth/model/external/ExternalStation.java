package com.ilogic.microservices.auth.model.external;

import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;

@Entity
public class ExternalStation {
	@Id
	@GeneratedValue(strategy = GenerationType.AUTO)
	private Long id;
	
	private String serviceId;
	private String hubCode;
	private String partnerHubName;
	
	public String getHubCode() {
		return hubCode;
	}
	public void setHubCode(String hubCode) {
		this.hubCode = hubCode;
	}
	public String getPartnerHubName() {
		return partnerHubName;
	}
	public void setPartnerHubName(String partnerHubName) {
		this.partnerHubName = partnerHubName;
	}
	public String getServiceId() {
		return serviceId;
	}
	public void setServiceId(String serviceId) {
		this.serviceId = serviceId;
	}
}
