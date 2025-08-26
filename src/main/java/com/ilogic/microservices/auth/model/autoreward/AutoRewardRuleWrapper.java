package com.ilogic.microservices.auth.model.autoreward;

import java.util.List;

public class AutoRewardRuleWrapper {

	private AutoRewardRule rule;

	private List<AutoRewardCondition> conditions;

	private List<AutoRewardResult> results;

	public AutoRewardRule getRule() {
		return rule;
	}

	public void setRule(AutoRewardRule rule) {
		this.rule = rule;
	}

	public List<AutoRewardCondition> getConditions() {
		return conditions;
	}

	public void setConditions(List<AutoRewardCondition> conditions) {
		this.conditions = conditions;
	}

	public List<AutoRewardResult> getResults() {
		return results;
	}

	public void setResults(List<AutoRewardResult> results) {
		this.results = results;
	}

}