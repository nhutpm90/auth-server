package com.ilogic.microservices.auth.model.wrapper;

import java.util.List;

import com.ilogic.microservices.auth.model.Account;
import com.ilogic.microservices.auth.model.AccountStatus;
import com.ilogic.microservices.auth.model.Role;

public class BaseAccountWrapper {
	private Long id;
	private String username;
	private String imgProfile;
	private String fullName;
	private String email;
	private String phoneNumber;
	
	private List<Role> roles;
	
	private List<Role> partnerRoles;
	private List<String> overdueHubCodes;
	
	private AccountStatus accountStatus;
	
	public BaseAccountWrapper(Account acct) {
		this.setId(acct.getId());
		this.setUsername(acct.getUsername());
		this.setImgProfile(acct.getImgProfile());
		this.setFullName(acct.getFullName());
		this.setEmail(acct.getEmail());
		this.setPhoneNumber(acct.getPhoneNumber());		
		this.setRoles(acct.getRoles());
		this.setAccountStatus(acct.getAccountStatus());
	}

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public String getUsername() {
		return username;
	}

	public void setUsername(String username) {
		this.username = username;
	}

	public String getImgProfile() {
		return imgProfile;
	}

	public void setImgProfile(String imgProfile) {
		this.imgProfile = imgProfile;
	}

	public String getFullName() {
		return fullName;
	}

	public void setFullName(String fullName) {
		this.fullName = fullName;
	}

	public String getEmail() {
		return email;
	}

	public void setEmail(String email) {
		this.email = email;
	}

	public String getPhoneNumber() {
		return phoneNumber;
	}

	public void setPhoneNumber(String phoneNumber) {
		this.phoneNumber = phoneNumber;
	}

	public List<Role> getRoles() {
		return roles;
	}

	public void setRoles(List<Role> roles) {
		this.roles = roles;
	}

	public List<Role> getPartnerRoles() {
		return partnerRoles;
	}

	public void setPartnerRoles(List<Role> partnerRoles) {
		this.partnerRoles = partnerRoles;
	}

	public AccountStatus getAccountStatus() {
		return accountStatus;
	}

	public void setAccountStatus(AccountStatus accountStatus) {
		this.accountStatus = accountStatus;
	}

	public List<String> getOverdueHubCodes() {
		return overdueHubCodes;
	}

	public void setOverdueHubCodes(List<String> overdueHubCodes) {
		this.overdueHubCodes = overdueHubCodes;
	}
}
