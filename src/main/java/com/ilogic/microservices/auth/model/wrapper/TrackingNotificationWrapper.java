package com.ilogic.microservices.auth.model.wrapper;

public class TrackingNotificationWrapper {

	private String trackingNumber;
	
	private String[] emails;
	
	private String[] smses;

	public String getTrackingNumber() {
		return trackingNumber;
	}

	public void setTrackingNumber(String trackingNumber) {
		this.trackingNumber = trackingNumber;
	}

	public String[] getEmails() {
		return emails;
	}

	public void setEmails(String[] emails) {
		this.emails = emails;
	}

	public String[] getSmses() {
		return smses;
	}

	public void setSmses(String[] smses) {
		this.smses = smses;
	}
	
}
