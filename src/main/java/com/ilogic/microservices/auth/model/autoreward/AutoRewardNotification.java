package com.ilogic.microservices.auth.model.autoreward;

import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;

import com.fasterxml.jackson.annotation.JsonIgnore;

@Entity
public class AutoRewardNotification {

	@Id
	@GeneratedValue(strategy = GenerationType.AUTO)
	private Long id;

	@ManyToOne
	@JoinColumn(name = "auto_reward_result_id", nullable = false)
	@JsonIgnore
	private AutoRewardResult autoRewardResult;

	private Integer count;

	private Long marketingId;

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

	public Integer getCount() {
		return count;
	}

	public void setCount(Integer count) {
		this.count = count;
	}

	public Long getMarketingId() {
		return marketingId;
	}

	public void setMarketingId(Long marketingId) {
		this.marketingId = marketingId;
	}

}