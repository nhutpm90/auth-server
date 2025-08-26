package com.ilogic.microservices.auth.model.wrapper;

public class VietstarResponseWrapper {
	
	protected int isSuccess;
	protected String message;

	public int getIsSuccess() {
		return isSuccess;
	}

	public void setIsSuccess(int isSuccess) {
		this.isSuccess = isSuccess;
	}

	public String getMessage() {
		return message;
	}

	public void setMessage(String message) {
		this.message = message;
	}

}
