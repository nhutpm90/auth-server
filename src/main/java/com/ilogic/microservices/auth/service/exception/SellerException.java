package com.ilogic.microservices.auth.service.exception;

public class SellerException extends Exception {
	private static final long serialVersionUID = 1L;
	private String errorCode;
	
	public SellerException(String errorCode) {		
		super(errorCode);
		this.errorCode = errorCode;		
	}	
	public SellerException(String errorCode, String message) {		
		super(message);
		this.errorCode = errorCode;
		
	}
	public String getErrorCode() {
		return this.errorCode;
	}
	public void setErrorCode(String errorCode) {
		this.errorCode = errorCode;
	}
}
