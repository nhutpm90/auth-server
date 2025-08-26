package com.ilogic.microservices.auth.model.wrapper;

public class BankAccountWrapper {
	private Long id;
	private String bank;
	private String branch;
	private String holderName;
	private String accountNumber;
	private String logo;
	private boolean defaultBankAccount = false;
	
	public BankAccountWrapper(
			Long id,
			String bank,
			String branch,
			String holderName,
			String accountNumber,
			String logo,
			Long defId){
		this.setId(id);
		this.setBank(bank);
		this.setBranch(branch);
		this.setHolderName(holderName);
		this.setAccountNumber(accountNumber);
		this.setLogo(logo);
		
		if ((defId != null) && (id.equals(defId))) {
			setDefaultBankAccount(true);
		}
	}
	
	public String getBank() {
		return bank;
	}
	public void setBank(String bank) {
		this.bank = bank;
	}
	public String getBranch() {
		return branch;
	}
	public void setBranch(String branch) {
		this.branch = branch;
	}
	public String getAccountNumber() {
		return accountNumber;
	}
	public void setAccountNumber(String accountNumber) {
		this.accountNumber = accountNumber;
	}
	public String getHolderName() {
		return holderName;
	}
	public void setHolderName(String holderName) {
		this.holderName = holderName;
	}
	public String getLogo() {
		return logo;
	}
	public void setLogo(String logo) {
		this.logo = logo;
	}

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public boolean isDefaultBankAccount() {
		return defaultBankAccount;
	}

	public void setDefaultBankAccount(boolean defaultBankAccount) {
		this.defaultBankAccount = defaultBankAccount;
	}
	
}
