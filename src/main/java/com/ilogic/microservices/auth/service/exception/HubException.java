package com.ilogic.microservices.auth.service.exception;

public class HubException extends Exception {
	private static final long serialVersionUID = 1L;
	private String errorCode;
	
	public HubException(String errorCode) {		
		super(errorCode);
		this.errorCode = errorCode;
	}
	
	public HubException(String errorCode, String msg) {		
		super(msg);
		this.errorCode = errorCode;
	}

	public String getErrorCode() {
		return errorCode;
	}
	public void setErrorCode(String errorCode) {
		this.errorCode = errorCode;
	}
	
}
