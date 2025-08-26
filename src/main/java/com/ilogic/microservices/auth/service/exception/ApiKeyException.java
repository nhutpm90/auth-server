package com.ilogic.microservices.auth.service.exception;

public class ApiKeyException extends Exception {
	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;
	private String errorCode;
	
	public ApiKeyException(String errorCode) {
		super(errorCode);
		this.errorCode = errorCode;
	}

	public ApiKeyException(String errorCode, String message) {
		super(message);
		this.errorCode = errorCode;
	}

	public String getErrorCode() {
		return errorCode;
	}

	public void setErrorCode(String errorCode) {
		this.errorCode = errorCode;
	}
}
