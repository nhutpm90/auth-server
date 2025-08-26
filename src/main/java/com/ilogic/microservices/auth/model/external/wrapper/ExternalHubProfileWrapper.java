package com.ilogic.microservices.auth.model.external.wrapper;

import java.util.List;

import com.ilogic.microservices.auth.model.wrapper.HubDetailWrapper;

public class ExternalHubProfileWrapper {

	private List<String> ownHubProfiles;
	private List<String> ownHubs;

	private List<String> partnerHubProfiles;
	private List<String> partnerHubs;

	private List<String> allHubs;

	private List<HubDetailWrapper> ownHubDetails;
	private List<HubDetailWrapper> partnerHubDetails;
	
	public ExternalHubProfileWrapper(List<String> ownHubProfiles, List<String> ownHubs, List<String> partnerHubProfiles,
			List<String> partnerHubs, List<String> allHubs) {
		super();
		this.ownHubProfiles = ownHubProfiles;
		this.ownHubs = ownHubs;
		this.partnerHubProfiles = partnerHubProfiles;
		this.partnerHubs = partnerHubs;
		this.allHubs = allHubs;
	}

	public List<String> getOwnHubs() {
		return ownHubs;
	}

	public void setOwnHubs(List<String> ownHubs) {
		this.ownHubs = ownHubs;
	}

	public List<String> getPartnerHubs() {
		return partnerHubs;
	}

	public void setPartnerHubs(List<String> partnerHubs) {
		this.partnerHubs = partnerHubs;
	}

	public List<String> getAllHubs() {
		return allHubs;
	}

	public void setAllHubs(List<String> allHubs) {
		this.allHubs = allHubs;
	}

	public List<String> getOwnHubProfiles() {
		return ownHubProfiles;
	}

	public void setOwnHubProfiles(List<String> ownHubProfiles) {
		this.ownHubProfiles = ownHubProfiles;
	}

	public List<String> getPartnerHubProfiles() {
		return partnerHubProfiles;
	}

	public void setPartnerHubProfiles(List<String> partnerHubProfiles) {
		this.partnerHubProfiles = partnerHubProfiles;
	}

	public List<HubDetailWrapper> getOwnHubDetails() {
		return ownHubDetails;
	}

	public void setOwnHubDetails(List<HubDetailWrapper> ownHubDetails) {
		this.ownHubDetails = ownHubDetails;
	}

	public List<HubDetailWrapper> getPartnerHubDetails() {
		return partnerHubDetails;
	}

	public void setPartnerHubDetails(List<HubDetailWrapper> partnerHubDetails) {
		this.partnerHubDetails = partnerHubDetails;
	}
}
