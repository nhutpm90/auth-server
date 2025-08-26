package com.ilogic.microservices.auth.model.org;

import java.util.ArrayList;
import java.util.List;

import javax.persistence.ElementCollection;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;

/**
 * Partner of iLogic in Logistics or/and Hub service
 */
@Entity
public class PartnerAccount {
	@Id
	@GeneratedValue(strategy = GenerationType.AUTO)
	private Long id;

	private String serviceId; // Mapping to Service ID of API key
	private String partnerName;

	@ElementCollection(targetClass = String.class)
	private List<String> hubCodes = new ArrayList<String>();

	public String getServiceId() {
		return serviceId;
	}

	public void setServiceId(String serviceId) {
		this.serviceId = serviceId;
	}

	public String getPartnerName() {
		return partnerName;
	}

	public void setPartnerName(String partnerName) {
		this.partnerName = partnerName;
	}

	public List<String> getHubCodes() {
		return hubCodes;
	}

	public void setHubCodes(List<String> hubCodes) {
		this.hubCodes = hubCodes;
	}
}
