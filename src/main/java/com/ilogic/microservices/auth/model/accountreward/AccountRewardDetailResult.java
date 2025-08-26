package com.ilogic.microservices.auth.model.accountreward;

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
public class AccountRewardDetailResult {

	@Id
	@GeneratedValue(strategy = GenerationType.AUTO)
	private Long id;

	@ManyToOne
	@JoinColumn(name = "account_reward_detail_id", nullable = false)
	@JsonIgnore
	private AccountRewardDetail accountRewardDetail;

	private Long autoRewardResultId;

	private Long targetAccountId;

	@Enumerated(EnumType.STRING)
	private ResultStatus status;

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public AccountRewardDetail getAccountRewardDetail() {
		return accountRewardDetail;
	}

	public void setAccountRewardDetail(AccountRewardDetail accountRewardDetail) {
		this.accountRewardDetail = accountRewardDetail;
	}

	public Long getAutoRewardResultId() {
		return autoRewardResultId;
	}

	public void setAutoRewardResultId(Long autoRewardResultId) {
		this.autoRewardResultId = autoRewardResultId;
	}

	public Long getTargetAccountId() {
		return targetAccountId;
	}

	public void setTargetAccountId(Long targetAccountId) {
		this.targetAccountId = targetAccountId;
	}

	public ResultStatus getStatus() {
		return status;
	}

	public void setStatus(ResultStatus status) {
		this.status = status;
	}

}