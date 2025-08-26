package com.ilogic.microservices.auth.model.wrapper;

import java.util.List;

import com.ilogic.microservices.auth.model.Account;
import com.ilogic.microservices.auth.model.AccountStatus;
import com.ilogic.microservices.auth.model.payment.BankAccount;
import com.ilogic.microservices.auth.model.payment.PaymentMethod;

public class AccountWrapper extends BaseAccountWrapper {
	private AccountStatus accountStatus;
	
	private Long balance;
	private Long iLogicWallet;
	private Long holdAmount;
	
	private List<PaymentMethod> paymentMethods;
	private List<BankAccount> bankingInfo;
	
	public AccountWrapper(Account acct) {
		super(acct);
		
		this.setAccountStatus(acct.getAccountStatus());
		this.setBalance(acct.getBalance());
		this.setiLogicWallet(acct.getiLogicWallet());
		this.setHoldAmount(acct.getHoldAmount());
		
		this.setPaymentMethods(acct.getPaymentMethods());
		this.setBankingInfo(acct.getBankingInfo());
	}

	public AccountStatus getAccountStatus() {
		return accountStatus;
	}

	public void setAccountStatus(AccountStatus accountStatus) {
		this.accountStatus = accountStatus;
	}

	public Long getBalance() {
		return balance;
	}

	public void setBalance(Long balance) {
		this.balance = balance;
	}

	public Long getiLogicWallet() {
		return iLogicWallet;
	}

	public void setiLogicWallet(Long iLogicWallet) {
		this.iLogicWallet = iLogicWallet;
	}

	public Long getHoldAmount() {
		return holdAmount;
	}

	public void setHoldAmount(Long holdAmount) {
		this.holdAmount = holdAmount;
	}

	public List<BankAccount> getBankingInfo() {
		return bankingInfo;
	}

	public void setBankingInfo(List<BankAccount> bankingInfo) {
		this.bankingInfo = bankingInfo;
	}

	public List<PaymentMethod> getPaymentMethods() {
		return paymentMethods;
	}

	public void setPaymentMethods(List<PaymentMethod> paymentMethods) {
		this.paymentMethods = paymentMethods;
	}
	
}
