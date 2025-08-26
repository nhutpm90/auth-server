package com.ilogic.microservices.auth.model.external.standard.wrapper;

import java.util.List;

public class ExternalApiKeyVnPostExtraParamsWrapper {

	private List<String> hubCodes;
	private String key;
	private String value;

	public List<String> getHubCodes() {
		return hubCodes;
	}

	public void setHubCodes(List<String> hubCodes) {
		this.hubCodes = hubCodes;
	}

	public String getValue() {
		return value;
	}

	public void setValue(String value) {
		this.value = value;
	}

	public String getKey() {
		return key;
	}

	public void setKey(String key) {
		this.key = key;
	}
}
