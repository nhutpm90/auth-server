package com.ilogic.microservices.auth.model.wrapper;

import com.ilogic.microservices.auth.model.Account;

public class RegisterAccountWrapper {
	public Account getAccount() {
		return account;
	}
	public void setAccount(Account account) {
		this.account = account;
	}
	public OtpWrapper getOtpWrapper() {
		return otp;
	}
	public void setOtpWrapper(OtpWrapper otp) {
		this.otp = otp;
	}
	private Account account;
	private OtpWrapper otp;
}
