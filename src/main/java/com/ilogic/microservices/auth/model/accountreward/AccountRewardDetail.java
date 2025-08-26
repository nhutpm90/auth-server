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

@Entity
public class AccountRewardDetail {

	@Id
	@GeneratedValue(strategy = GenerationType.AUTO)
	private Long id;

	@ManyToOne
	@JoinColumn(name = "account_reward_id", nullable = false)
	@JsonIgnore
	private AccountReward accountReward;

	@Enumerated(EnumType.STRING)
	private RuleType type;

	@OneToMany(cascade = CascadeType.ALL, fetch = FetchType.LAZY, mappedBy = "accountRewardDetail")
	private List<AccountRewardDetailRecord> accountRewardDetailRecords = new ArrayList<AccountRewardDetailRecord>();

	@OneToMany(cascade = CascadeType.ALL, fetch = FetchType.LAZY, mappedBy = "accountRewardDetail")
	private List<AccountRewardDetailApply> accountRewardDetailApplies = new ArrayList<AccountRewardDetailApply>();

	@OneToMany(cascade = CascadeType.ALL, fetch = FetchType.LAZY, mappedBy = "accountRewardDetail")
	private List<AccountRewardDetailResult> accountRewardDetailResults = new ArrayList<AccountRewardDetailResult>();

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public AccountReward getAccountReward() {
		return accountReward;
	}

	public void setAccountReward(AccountReward accountReward) {
		this.accountReward = accountReward;
	}

	public RuleType getType() {
		return type;
	}

	public void setType(RuleType type) {
		this.type = type;
	}

	public List<AccountRewardDetailRecord> getAccountRewardDetailRecords() {
		return accountRewardDetailRecords;
	}

	public void setAccountRewardDetailRecords(List<AccountRewardDetailRecord> accountRewardDetailRecords) {
		this.accountRewardDetailRecords = accountRewardDetailRecords;
	}

	public List<AccountRewardDetailApply> getAccountRewardDetailApplies() {
		return accountRewardDetailApplies;
	}

	public void setAccountRewardDetailApplies(List<AccountRewardDetailApply> accountRewardDetailApplies) {
		this.accountRewardDetailApplies = accountRewardDetailApplies;
	}

	public List<AccountRewardDetailResult> getAccountRewardDetailResults() {
		return accountRewardDetailResults;
	}

	public void setAccountRewardDetailResults(List<AccountRewardDetailResult> accountRewardDetailResults) {
		this.accountRewardDetailResults = accountRewardDetailResults;
	}

}