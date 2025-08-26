package com.ilogic.microservices.auth.model.accountreward;

public class AccountRewardWrapper {

	private AccountReward accountReward;
	private AccountRewardDetail detail;
	private AccountRewardDetailRecord record;
	private AccountRewardDetailResult result;

	public AccountReward getAccountReward() {
		return accountReward;
	}

	public void setAccountReward(AccountReward accountReward) {
		this.accountReward = accountReward;
	}

	public AccountRewardDetail getDetail() {
		return detail;
	}

	public void setDetail(AccountRewardDetail detail) {
		this.detail = detail;
	}

	public AccountRewardDetailRecord getRecord() {
		return record;
	}

	public void setRecord(AccountRewardDetailRecord record) {
		this.record = record;
	}

	public AccountRewardDetailResult getResult() {
		return result;
	}

	public void setResult(AccountRewardDetailResult result) {
		this.result = result;
	}

}