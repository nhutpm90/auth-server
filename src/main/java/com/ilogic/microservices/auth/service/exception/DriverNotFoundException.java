package com.ilogic.microservices.auth.service.exception;

public class DriverNotFoundException extends Exception {

	private static final long serialVersionUID = 4932268318644525620L;
	
	private String errorCode;
	
	public DriverNotFoundException(String errorCode) {		
		this.errorCode = errorCode;
		
	}
	public String getErrorCode() {
		return errorCode;
	}
	public void setErrorCode(String errorCode) {
		this.errorCode = errorCode;
	}
	
}
