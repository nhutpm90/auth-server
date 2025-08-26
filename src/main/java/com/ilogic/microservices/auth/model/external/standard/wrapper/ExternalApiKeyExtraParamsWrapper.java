package com.ilogic.microservices.auth.model.external.standard.wrapper;

import java.util.List;

public class ExternalApiKeyExtraParamsWrapper {

	private List<ExternalApiKeyVnPostExtraParamsWrapper> vnpostExtraParams;

	public List<ExternalApiKeyVnPostExtraParamsWrapper> getVnpostExtraParams() {
		return vnpostExtraParams;
	}

	public void setVnpostExtraParams(List<ExternalApiKeyVnPostExtraParamsWrapper> vnpostExtraParams) {
		this.vnpostExtraParams = vnpostExtraParams;
	}
}
