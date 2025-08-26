package com.ilogic.microservices.auth.model.autoreward;

import java.util.List;

public class AutoRewardWrapper {

	private AutoReward autoReward;
	private List<AutoRewardRuleWrapper> rulesWrapper;

	public AutoReward getAutoReward() {
		return autoReward;
	}

	public void setAutoReward(AutoReward autoReward) {
		this.autoReward = autoReward;
	}

	public List<AutoRewardRuleWrapper> getRulesWrapper() {
		return rulesWrapper;
	}

	public void setRulesWrapper(List<AutoRewardRuleWrapper> rulesWrapper) {
		this.rulesWrapper = rulesWrapper;
	}

}