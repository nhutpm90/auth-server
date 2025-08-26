package com.ilogic.microservices.auth.model.autoreward;

import javax.persistence.Entity;
import javax.persistence.EnumType;
import javax.persistence.Enumerated;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;

import com.fasterxml.jackson.annotation.JsonIgnore;

@Entity
public class AutoRewardMarketing {

	@Id
	@GeneratedValue(strategy = GenerationType.AUTO)
	private Long id;

	@ManyToOne
	@JoinColumn(name = "auto_reward_result_id", nullable = false)
	@JsonIgnore
	private AutoRewardResult autoRewardResult;

	private Long marketingId;

	private Integer triggerLimit;
	private Integer triggerCount = new Integer(0);

	private Integer validInDays;

	@Enumerated(EnumType.STRING)
	private RewardMarketingAction action;

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public AutoRewardResult getAutoRewardResult() {
		return autoRewardResult;
	}

	public void setAutoRewardResult(AutoRewardResult autoRewardResult) {
		this.autoRewardResult = autoRewardResult;
	}

	public Long getMarketingId() {
		return marketingId;
	}

	public void setMarketingId(Long marketingId) {
		this.marketingId = marketingId;
	}

	public Integer getTriggerLimit() {
		return triggerLimit;
	}

	public void setTriggerLimit(Integer triggerLimit) {
		this.triggerLimit = triggerLimit;
	}

	public Integer getTriggerCount() {
		return triggerCount;
	}

	public void setTriggerCount(Integer triggerCount) {
		this.triggerCount = triggerCount;
	}

	public RewardMarketingAction getAction() {
		return action;
	}

	public void setAction(RewardMarketingAction action) {
		this.action = action;
	}

	public Integer getValidInDays() {
		return validInDays;
	}

	public void setValidInDays(Integer validInDays) {
		this.validInDays = validInDays;
	}

}