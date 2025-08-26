package com.ilogic.microservices.auth.service.exception;

public class TrackingException extends Exception {
	private static final long serialVersionUID = 1L;
	private String errorCode;
	
	public TrackingException(String errorCode) {		
		super(errorCode);
		this.errorCode = errorCode;		
	}	
	public TrackingException(String errorCode, String msg) {		
		super(msg);
		this.errorCode = errorCode;		
	}
	public String getErrorCode() {
		return this.errorCode;
	}
	public void setErrorCode(String errorCode) {
		this.errorCode = errorCode;
	}	
}
