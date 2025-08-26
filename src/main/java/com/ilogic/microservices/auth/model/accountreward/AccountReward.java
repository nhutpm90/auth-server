package com.ilogic.microservices.auth.model.accountreward;

import java.util.ArrayList;
import java.util.List;

import javax.persistence.CascadeType;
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
import com.ilogic.microservices.auth.model.Account;
import com.ilogic.microservices.auth.model.autoreward.AutoReward;
import com.ilogic.microservices.auth.model.autoreward.RewardStatus;

@Entity
public class AccountReward {

	@Id
	@GeneratedValue(strategy = GenerationType.AUTO)
	private Long id;

	@ManyToOne
	@JoinColumn(name = "account_id", nullable = false)
	@JsonIgnore
	private Account account;

	@ManyToOne
	@JoinColumn(name = "auto_reward_id", nullable = false)
	@JsonIgnore
	private AutoReward autoReward;

	@Enumerated(EnumType.STRING)
	private RewardStatus status;

	@OneToMany(cascade = CascadeType.ALL, fetch = FetchType.LAZY, mappedBy = "accountReward")
	private List<AccountRewardDetail> accountRewardDetails = new ArrayList<AccountRewardDetail>();

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public Account getAccount() {
		return account;
	}

	public void setAccount(Account account) {
		this.account = account;
	}

	public AutoReward getAutoReward() {
		return autoReward;
	}

	public void setAutoReward(AutoReward autoReward) {
		this.autoReward = autoReward;
	}

	public List<AccountRewardDetail> getAccountRewardDetails() {
		return accountRewardDetails;
	}

	public void setAccountRewardDetails(List<AccountRewardDetail> accountRewardDetails) {
		this.accountRewardDetails = accountRewardDetails;
	}

	public RewardStatus getStatus() {
		return status;
	}

	public void setStatus(RewardStatus status) {
		this.status = status;
	}

}