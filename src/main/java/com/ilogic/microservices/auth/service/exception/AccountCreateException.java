package com.ilogic.microservices.auth.service.exception;

public class AccountCreateException extends Exception {

	private static final long serialVersionUID = 1L;
	private String errorCode;
	
	public String getErrorCode() {
		return errorCode;
	}
	public void setErrorCode(String errorCode) {
		this.errorCode = errorCode;
	}
	
	public AccountCreateException(String errorCode) {
		super(errorCode);
		this.errorCode = errorCode;
	}
	public AccountCreateException(String errorCode, String message) {		
		super(message);
		this.errorCode = errorCode;
	}
}
