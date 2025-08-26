package com.ilogic.microservices.auth.model.external.standard.wrapper;

import com.ilogic.microservices.auth.model.Hub;
import com.ilogic.microservices.auth.model.external.wrapper.ExternalHubDetailWrapper;

public class ExternalPartnerModelWrapper extends ExternalHubDetailWrapper {

	private ExternalPartnerHubTriggerType triggerType;
	
	public ExternalPartnerModelWrapper(Hub hub) {
		super(hub);
	}

	public ExternalPartnerHubTriggerType getTriggerType() {
		return triggerType;
	}

	public void setTriggerType(ExternalPartnerHubTriggerType triggerType) {
		this.triggerType = triggerType;
	}
}
