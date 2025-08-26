package com.ilogic.microservices.auth.model.wrapper;

import com.ilogic.microservices.auth.model.Account;

public class HubRegisterAccountWrapper {
	
	private Account account;
	private HubDetailWrapper hub;
	
	public Account getAccount() {
		return account;
	}
	public void setAccount(Account account) {
		this.account = account;
	}
	public HubDetailWrapper getHub() {
		return hub;
	}
	public void setHub(HubDetailWrapper hub) {
		this.hub = hub;
	}
}
