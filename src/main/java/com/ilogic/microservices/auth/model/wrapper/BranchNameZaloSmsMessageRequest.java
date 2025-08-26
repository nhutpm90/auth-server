package com.ilogic.microservices.auth.model.wrapper;

import java.util.Map;

public class BranchNameZaloSmsMessageRequest {

	private String to;
	private String requestID;
	private String scheduled;
	private String templateId;
	private Map<String, Object> templateData;

	public void addData(String key, Object value) {
		this.templateData.put(key, value);
	}
	
	public String getTo() {
		return to;
	}

	public void setTo(String to) {
		this.to = to;
	}

	public String getRequestID() {
		return requestID;
	}

	public void setRequestID(String requestID) {
		this.requestID = requestID;
	}

	public String getScheduled() {
		return scheduled;
	}

	public void setScheduled(String scheduled) {
		this.scheduled = scheduled;
	}

	public String getTemplateId() {
		return templateId;
	}

	public void setTemplateId(String templateId) {
		this.templateId = templateId;
	}

	public Map<String, Object> getTemplateData() {
		return templateData;
	}

	public void setTemplateData(Map<String, Object> templateData) {
		this.templateData = templateData;
	}

}
