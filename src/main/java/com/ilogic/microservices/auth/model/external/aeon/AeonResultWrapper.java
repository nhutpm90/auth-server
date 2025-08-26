package com.ilogic.microservices.auth.model.external.aeon;

public class AeonResultWrapper {

	private String Status;
	private String Message;

	public String getStatus() {
		return Status;
	}

	public void setStatus(String status) {
		Status = status;
	}

	public String getMessage() {
		return Message;
	}

	public void setMessage(String message) {
		Message = message;
	}

}
