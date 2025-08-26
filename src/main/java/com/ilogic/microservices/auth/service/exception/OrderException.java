package com.ilogic.microservices.auth.service.exception;

public class OrderException extends Exception {
	private static final long serialVersionUID = -523772313804337783L;
	private String errorCode;
	
	public OrderException(String errorCode) {		
		super(errorCode);
		this.errorCode = errorCode;		
	}	
	public OrderException(String errorCode, String msg) {		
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
