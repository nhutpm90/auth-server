package com.ilogic.microservices.auth.service.exception;

public class OperationTraceException extends Exception {
	
	private static final long serialVersionUID = -3682382950186819541L;
	
	private String errorCode;
	
	public OperationTraceException(String errorCode) {
		
		this.errorCode = errorCode;
		
	}
	public String getErrorCode() {
		return errorCode;
	}
	public void setErrorCode(String errorCode) {
		this.errorCode = errorCode;
	}
	
	
	
}
