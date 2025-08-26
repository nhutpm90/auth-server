package com.ilogic.microservices.auth.model.selling;

public class PickupTokenWrapper {

	private String phoneNumber;
	private String token;
	private SellingBoxTokenStatus status;

	public String getPhoneNumber() {
		return phoneNumber;
	}

	public void setPhoneNumber(String phoneNumber) {
		this.phoneNumber = phoneNumber;
	}

	public String getToken() {
		return token;
	}

	public void setToken(String token) {
		this.token = token;
	}

	public SellingBoxTokenStatus getStatus() {
		return status;
	}

	public void setStatus(SellingBoxTokenStatus status) {
		this.status = status;
	}

}