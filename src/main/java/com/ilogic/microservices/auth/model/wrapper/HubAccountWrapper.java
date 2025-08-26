package com.ilogic.microservices.auth.model.wrapper;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.List;

import org.springframework.util.StringUtils;

import com.ilogic.microservices.auth.model.Account;
import com.ilogic.microservices.auth.model.HubAccount;
import com.ilogic.microservices.auth.model.Role;

public class HubAccountWrapper {
	
	private Date created;
	private String userName;
	private String hubberCode;
	private String fullName;
	private String phoneNumber;
	private String email;
	private String imgProfile;
	private boolean active;
	private boolean accountNonLocked;
	private List<Role> roles = new ArrayList<>();
	private boolean firstLogin = false;
	private HubDetailWrapper hub;
	private final List<Role> hubRolesListConst = Arrays.asList(Role.ROLE_HUB_MANAGER, Role.ROLE_HUB_STAFF, Role.ROLE_SORTING_STAFF, Role.ROLE_SORTING_MANAGER); 
	
	public HubAccountWrapper(Account acct, HubAccount hubAcct){
		this.created = acct.getCreated();
		this.userName = acct.getUsername();
		this.hubberCode = acct.getStaffCode();
		this.fullName = acct.getFullName();
		this.phoneNumber = acct.getPhoneNumber();
		this.email = acct.getEmail();
		this.imgProfile = acct.getImgProfile();
		this.setActive(acct.isEnabled());
		this.setAccountNonLocked(acct.isAccountNonLocked());
		
		if (hubAcct.getHub() != null) {
			this.hub = new HubDetailWrapper(hubAcct.getHub());	
		}
		//filter role in account and get only role related to hub
		List<Role> tmpRoles = acct.getRoles();
		tmpRoles.stream().forEach(r -> {
			if(hubRolesListConst.contains(r))
				this.getRoles().add(r);
		});
		if(StringUtils.isEmpty(acct.getPassword())) {
			setFirstLogin(true);
		}
	}
	
	public String getUserName() {
		return userName;
	}
	public void setUserName(String userName) {
		this.userName = userName;
	}
	public String getFullName() {
		return fullName;
	}
	public void setFullName(String fullName) {
		this.fullName = fullName;
	}
	public String getPhoneNumber() {
		return phoneNumber;
	}
	public void setPhoneNumber(String phoneNumber) {
		this.phoneNumber = phoneNumber;
	}
	public String getImgProfile() {
		return imgProfile;
	}
	public void setImgProfile(String imgProfile) {
		this.imgProfile = imgProfile;
	}
	public String getEmail() {
		return email;
	}
	public void setEmail(String email) {
		this.email = email;
	}
	public Date getCreated() {
		return created;
	}
	public void setCreated(Date created) {
		this.created = created;
	}
	
	public boolean isActive() {
		return active;
	}

	public void setActive(boolean active) {
		this.active = active;
	}

	public HubDetailWrapper getHub() {
		return hub;
	}

	public void setHub(HubDetailWrapper hub) {
		this.hub = hub;
	}

	
	public String getHubberCode() {
		return hubberCode;
	}

	public void setHubberCode(String hubberCode) {
		this.hubberCode = hubberCode;
	}

	public boolean isFirstLogin() {
		return firstLogin;
	}

	public void setFirstLogin(boolean firstLogin) {
		this.firstLogin = firstLogin;
	}

	public boolean isAccountNonLocked() {
		return accountNonLocked;
	}

	public void setAccountNonLocked(boolean accountNonLocked) {
		this.accountNonLocked = accountNonLocked;
	}

	public List<Role> getRoles() {
		return roles;
	}

	public void setRoles(List<Role> roles) {
		this.roles = roles;
	}
}
