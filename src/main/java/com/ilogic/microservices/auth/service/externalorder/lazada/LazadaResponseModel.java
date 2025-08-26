package com.ilogic.microservices.auth.service.externalorder.lazada;

public class LazadaResponseModel {

	private String message;
	private LazadaResponseError errors;
	private Integer status_code;

	public LazadaResponseModel(Integer statusCode, String message) {
		this.status_code = statusCode;
		this.message = message;
	}

	public String getMessage() {
		return message;
	}

	public void setMessage(String message) {
		this.message = message;
	}

	public LazadaResponseError getErrors() {
		return errors;
	}

	public void setErrors(LazadaResponseError errors) {
		this.errors = errors;
	}

	public Integer getStatus_code() {
		return status_code;
	}

	public void setStatus_code(Integer status_code) {
		this.status_code = status_code;
	}
}
