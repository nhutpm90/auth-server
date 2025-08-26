package com.ilogic.microservices.auth.model.selling;

public class DropOffTokenWrapper {

	private String token;
	private SellingBoxTokenStatus status;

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