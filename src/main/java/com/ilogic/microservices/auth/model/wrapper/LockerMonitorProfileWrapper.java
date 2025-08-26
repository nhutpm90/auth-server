package com.ilogic.microservices.auth.model.wrapper;

import java.util.List;

import com.ilogic.microservices.auth.model.order.LockerMonitorProfile;

public class LockerMonitorProfileWrapper {

	private LockerMonitorProfile lockerMonitorProfile;
	private String emails;
	private String offlineEmailContent;
	private List<String> offlineHubCodes;
	
	public LockerMonitorProfileWrapper(LockerMonitorProfile lockerMonitorProfile, String emails,
			String offlineEmailContent, List<String> offlineHubCodes) {
		super();
		this.lockerMonitorProfile = lockerMonitorProfile;
		this.emails = emails;
		this.offlineEmailContent = offlineEmailContent;
	}

	public LockerMonitorProfile getLockerMonitorProfile() {
		return lockerMonitorProfile;
	}

	public void setLockerMonitorProfile(LockerMonitorProfile lockerMonitorProfile) {
		this.lockerMonitorProfile = lockerMonitorProfile;
	}

	public String getEmails() {
		return emails;
	}

	public void setEmails(String emails) {
		this.emails = emails;
	}

	public String getOfflineEmailContent() {
		return offlineEmailContent;
	}

	public void setOfflineEmailContent(String offlineEmailContent) {
		this.offlineEmailContent = offlineEmailContent;
	}

	public List<String> getOfflineHubCodes() {
		return offlineHubCodes;
	}

	public void setOfflineHubCodes(List<String> offlineHubCodes) {
		this.offlineHubCodes = offlineHubCodes;
	}
}
