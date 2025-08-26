package com.ilogic.microservices.auth.model.autoreward;

import java.util.ArrayList;
import java.util.List;

import javax.persistence.CascadeType;
import javax.persistence.ElementCollection;
import javax.persistence.Entity;
import javax.persistence.EnumType;
import javax.persistence.Enumerated;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.OneToMany;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.ilogic.microservices.auth.model.accountreward.RuleType;

@Entity
public class AutoRewardRule {

	@Id
	@GeneratedValue(strategy = GenerationType.AUTO)
	private Long id;

	@ManyToOne
	@JoinColumn(name = "auto_reward_id", nullable = false)
	@JsonIgnore
	private AutoReward autoReward;

	@Enumerated(EnumType.STRING)
	private RuleType type;

	@OneToMany(cascade = CascadeType.ALL, fetch = FetchType.LAZY, mappedBy = "autoRewardRule")
	private List<AutoRewardCondition> autoRewardConditions = new ArrayList<AutoRewardCondition>();

	@OneToMany(cascade = CascadeType.ALL, fetch = FetchType.LAZY, mappedBy = "autoRewardRule")
	private List<AutoRewardResult> autoRewardResults = new ArrayList<AutoRewardResult>();

	@ElementCollection(targetClass = String.class)
	private List<String> validAccounts = new ArrayList<String>();

	@Enumerated(EnumType.STRING)
	private RewardStatus status;

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public AutoReward getAutoReward() {
		return autoReward;
	}

	public void setAutoReward(AutoReward autoReward) {
		this.autoReward = autoReward;
	}

	public RuleType getType() {
		return type;
	}

	public void setType(RuleType type) {
		this.type = type;
	}

	public List<AutoRewardCondition> getAutoRewardConditions() {
		return autoRewardConditions;
	}

	public void setAutoRewardConditions(List<AutoRewardCondition> autoRewardConditions) {
		this.autoRewardConditions = autoRewardConditions;
	}

	public List<String> getValidAccounts() {
		return validAccounts;
	}

	public void setValidAccounts(List<String> validAccounts) {
		this.validAccounts = validAccounts;
	}

	public RewardStatus getStatus() {
		return status;
	}

	public void setStatus(RewardStatus status) {
		this.status = status;
	}

	public List<AutoRewardResult> getAutoRewardResults() {
		return autoRewardResults;
	}

	public void setAutoRewardResults(List<AutoRewardResult> autoRewardResults) {
		this.autoRewardResults = autoRewardResults;
	}

}