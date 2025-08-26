package com.ilogic.microservices.auth.model.accountreward;

import javax.persistence.Column;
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
public class AccountRewardDetailRecord {

	@Id
	@GeneratedValue(strategy = GenerationType.AUTO)
	private Long id;

	@ManyToOne
	@JoinColumn(name = "account_reward_detail_id", nullable = false)
	@JsonIgnore
	private AccountRewardDetail accountRewardDetail;

	private Long autoRewardRuleId;

	@Column(unique = true)
	private Long orderId;

	private Long accountId;

	private Long referralId;

	@Enumerated(EnumType.STRING)
	private RecordStatus status;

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

	public RecordStatus getStatus() {
		return status;
	}

	public Long getOrderId() {
		return orderId;
	}

	public void setOrderId(Long orderId) {
		this.orderId = orderId;
	}

	public void setStatus(RecordStatus status) {
		this.status = status;
	}

	public Long getAutoRewardRuleId() {
		return autoRewardRuleId;
	}

	public void setAutoRewardRuleId(Long autoRewardRuleId) {
		this.autoRewardRuleId = autoRewardRuleId;
	}

	public Long getAccountId() {
		return accountId;
	}

	public void setAccountId(Long accountId) {
		this.accountId = accountId;
	}

	public Long getReferralId() {
		return referralId;
	}

	public void setReferralId(Long referralId) {
		this.referralId = referralId;
	}

}