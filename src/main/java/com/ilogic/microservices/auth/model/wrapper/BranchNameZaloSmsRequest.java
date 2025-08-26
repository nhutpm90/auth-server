package com.ilogic.microservices.auth.model.wrapper;

import java.util.List;

public class BranchNameZaloSmsRequest {

	private String from;
	private Integer type;
	private Integer serviceType;
	private List<BranchNameZaloSmsMessageRequest> messages;

	public String getFrom() {
		return from;
	}

	public void setFrom(String from) {
		this.from = from;
	}

	public Integer getType() {
		return type;
	}

	public void setType(Integer type) {
		this.type = type;
	}

	public Integer getServiceType() {
		return serviceType;
	}

	public void setServiceType(Integer serviceType) {
		this.serviceType = serviceType;
	}

	public List<BranchNameZaloSmsMessageRequest> getMessages() {
		return messages;
	}

	public void setMessages(List<BranchNameZaloSmsMessageRequest> messages) {
		this.messages = messages;
	}

}
