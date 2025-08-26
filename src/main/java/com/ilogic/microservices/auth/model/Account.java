package com.ilogic.microservices.auth.model;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import javax.persistence.Column;
import javax.persistence.ColumnResult;
import javax.persistence.ConstructorResult;
import javax.persistence.ElementCollection;
import javax.persistence.Entity;
import javax.persistence.EnumType;
import javax.persistence.Enumerated;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.ManyToMany;
import javax.persistence.OneToMany;
import javax.persistence.PrePersist;
import javax.persistence.PreUpdate;
import javax.persistence.SqlResultSetMapping;
import javax.persistence.Transient;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.util.StringUtils;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.ilogic.microservices.auth.model.org.PartnerAccount;
import com.ilogic.microservices.auth.model.payment.BankAccount;
import com.ilogic.microservices.auth.model.payment.PaymentMethod;
import com.ilogic.microservices.auth.util.DateUtil;
import com.ilogic.microservices.auth.util.StringUtil;

@SqlResultSetMapping(
	    name="AccountResult",
	    classes={
	        @ConstructorResult(
	           targetClass=Account.class,
	              columns={
	        	      @ColumnResult(name="id", type=Long.class),
	        	      @ColumnResult(name="created", type=Date.class),
	        	   	  @ColumnResult(name="updated", type=Date.class),
	        	      @ColumnResult(name="username"),
	        	      @ColumnResult(name="fullName"),
	        	      @ColumnResult(name="phoneNumber"),
	        	      @ColumnResult(name="email"),
	        	      @ColumnResult(name="accountNonLocked", type=Boolean.class),
	        	      @ColumnResult(name="enabled", type=Boolean.class),
	    	          @ColumnResult(name="roleList"),
	    	          @ColumnResult(name="balance", type=Long.class),
	    	          @ColumnResult(name="iLogicWallet", type=Long.class),
	    	          @ColumnResult(name="holdAmount", type=Long.class),
	    	          @ColumnResult(name="accountStatus", type=String.class),
	    	          @ColumnResult(name="verifiedKyc", type=Boolean.class),
	    	          @ColumnResult(name="imgKyc", type=String.class),
	    	          @ColumnResult(name="kycNote", type=String.class),
	    	          @ColumnResult(name="kycFullName", type=String.class),
	    	          @ColumnResult(name="pin", type=String.class)
	              }         
	        )
	    }
	)
@Entity
public class Account implements UserDetails {

	private static final long serialVersionUID = -5600389996233889268L;

	/**
	 * MySQL doesn't support sequences.
	 */
	@Id
	@GeneratedValue(strategy = GenerationType.AUTO)
	private Long id;
	@Column(unique = true)
	private String username;
	@Column(unique = true)
	private String staffCode;
	@JsonIgnore
	private String password;
	private String imgProfile;
	private String fullName;
	private String email;
	private String phoneNumber;
	@Enumerated(EnumType.STRING)
	@ElementCollection(fetch = FetchType.EAGER)
	private List<Role> roles;
	@JsonIgnore
	private boolean accountNonExpired;
	private boolean accountNonLocked;
	@JsonIgnore
	private boolean credentialsNonExpired;
	
	private boolean enabled;
	private boolean agreement;
	
	@Enumerated(EnumType.STRING)	
	private AccountStatus accountStatus;
	@JsonIgnore
	private int retryOtp;
	// Support Retry OTP
	private Date retryTime;
	@JsonIgnore
	private String otp;
	
	private Date created;
	private Date updated;
	private String updatedBy;
	
	@ManyToMany
	private List<PaymentMethod> paymentMethods;
	
	private Long balance;
	private Long iLogicWallet;
	private Long holdAmount;
	
	// Review/Rating
	private Double ratingPoint = new Double(5);
	private Long ratingCount = new Long(0);
	
	// Support Forgot Password
	@JsonIgnore
	private String passwordResetToken;
	@JsonIgnore
	private Date passwordResetExpiration;
	
	private String remark;
	
	@ElementCollection(targetClass=String.class)
	private List<String> workingZone = new ArrayList<String>();	
	@ElementCollection(targetClass=String.class)
	private List<String> workingHub = new ArrayList<String>();	

	@OneToMany(fetch = FetchType.LAZY)
	private List<WorkingTime> workingTime = new ArrayList<WorkingTime>();
	
	@OneToMany(fetch = FetchType.LAZY)
	private List<BankAccount> bankingInfo = new ArrayList<BankAccount>();
	private Long defaultBankAccount;
	
	// KYC: Know Your Customer
	private boolean verifiedKyc = false;
	private String imgKyc;
	private String kycNote;
	private String kycFullName;
	// Personal Identification Number
	// Passport/ CMND/ CCCD 
	private String pin;
	
	private boolean completeFirstOrder;
	
	@Transient
	private List<String> overdueHubCodes = new ArrayList<String>();

	@Column(unique = true)
	private String referralCode;

	private Long referralAccountId;
	
	@ManyToMany(fetch = FetchType.LAZY)
	private List<PartnerAccount> partnerInfo = new ArrayList<PartnerAccount>();
	
	@Transient
	private String errorCode;
	
	@Transient
	private List<Role> partnerRoles = new ArrayList<Role>();;
	
	/**
	 * Result of native query.
	 * 
	 * @param id
	 * @param created
	 * @param updated
	 * @param username
	 * @param fullName
	 * @param phoneNumber
	 * @param email
	 * @param accountNonLocked
	 * @param enabled
	 */
	public Account(Long id,
			Date created,
			Date updated,
			String username,
			String fullName,
			String phoneNumber,
			String email,
			Boolean accountNonLocked,
			Boolean enabled,
			String roleList,
			Long balance,
			Long iLogicWallet,
			Long holdAmount,
			String accountStatus) {
		this.setId(id);
		this.setCreated(created);
		this.setUpdated(updated);
		this.setUsername(username);
		this.setFullName(fullName);
		this.setPhoneNumber(phoneNumber);
		this.setEmail(email);
		this.setAccountNonLocked(accountNonLocked);
		this.setEnabled(enabled);		
		this.setRoleList(roleList);		
		this.setBalance(balance);
		this.setiLogicWallet(iLogicWallet);
		this.setHoldAmount(holdAmount);		
		this.setAccountStatus(AccountStatus.valueOf(accountStatus));
	}
	
	/**
	 * Result of native query.
	 * 
	 * @param id
	 * @param created
	 * @param updated
	 * @param username
	 * @param fullName
	 * @param phoneNumber
	 * @param email
	 * @param accountNonLocked
	 * @param enabled
	 */
	public Account(Long id,
			Date created,
			Date updated,
			String username,
			String fullName,
			String phoneNumber,
			String email,
			Boolean accountNonLocked,
			Boolean enabled,
			String roleList,
			Long balance,
			Long iLogicWallet,
			Long holdAmount,
			String accountStatus,			
			Boolean verifiedKyc,
			String imgKyc,
			String kycNote,
			String kycFullName,
			String pin) {
		this(id, created, updated, 
				username, fullName, phoneNumber, email, 
				accountNonLocked, enabled, roleList, 
				balance, iLogicWallet, holdAmount, accountStatus);		
		this.setVerifiedKyc(verifiedKyc);
		this.setImgKyc(imgKyc);
		this.setKycNote(kycNote);
		this.setKycFullName(kycFullName);
		this.setPin(pin);
	}
	
	private void setRoleList(String roleList){
		String[] arrRoles = roleList.split(",");
		this.roles = new ArrayList<Role>();
		for (String item : arrRoles){
			Role rl = Role.valueOf(item);
			this.roles.add(rl);
		}
	}
	
	public Account(String username, Role role) {
		this();
		this.setUsername(username);
		boolean isPhoneNo = StringUtil.isPhoneNumber(username);
		if (isPhoneNo) {
			this.setPhoneNumber(username);	
		}
		if (role != Role.ROLE_USER) {
			// Default grant as User/Customer role
			this.grantAuthority(Role.ROLE_USER);
		} 
		this.grantAuthority(role);
	}
	
	public Account() {	
		this.setAccountNonExpired(true);
		this.setAccountNonLocked(true);
		this.setCredentialsNonExpired(true);
		// Default not enable account. Waiting for OTP verification
		this.setEnabled(false);
		this.setAgreement(false);
		
		this.setFullName("");
		this.setHoldAmount(new Long(0));
		this.setBalance(new Long(0));
		this.setiLogicWallet(new Long(0));
		this.setAccountStatus(AccountStatus.ONLINE);
		this.setRetryOtp(0);
	}

	@PrePersist
	protected void onCreate() {
		this.setCreated(new Date());		
	}

	@PreUpdate
	protected void onUpdate() {
		this.setUpdated(new Date());
	}

	@Override
	public boolean isAccountNonExpired() {
		return accountNonExpired;
	}

	@Override
	public boolean isAccountNonLocked() {
		return accountNonLocked;
	}

	@Override
	public boolean isCredentialsNonExpired() {
		return credentialsNonExpired;
	}

	@Override
	public boolean isEnabled() {
		return enabled;
	}

	public void grantAuthority(Role authority) {
		if (roles == null)
			roles = new ArrayList<>();
		roles.add(authority);
	}

	@Override
	public List<GrantedAuthority> getAuthorities() {
		List<GrantedAuthority> authorities = new ArrayList<>();
		if (roles != null) {
			roles.forEach(role -> authorities.add(new SimpleGrantedAuthority(role
					.toString())));
		}
		return authorities;
	}

	public List<Role> getRoles() {
		return roles;
	}

	public void setRoles(List<Role> roles) {
		this.roles = roles;
	}

	@JsonIgnore
	public String getPassword() {
		return password;
	}

	@JsonProperty
	public void setPassword(String password) {
		this.password = password;
	}

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public void setAccountNonExpired(boolean accountNonExpired) {
		this.accountNonExpired = accountNonExpired;
	}

	public void setAccountNonLocked(boolean accountNonLocked) {
		this.accountNonLocked = accountNonLocked;
	}

	public void setCredentialsNonExpired(boolean credentialsNonExpired) {
		this.credentialsNonExpired = credentialsNonExpired;
	}

	public void setEnabled(boolean enabled) {
		this.enabled = enabled;
	}

	public String getUsername() {
		return username;
	}

	public void setUsername(String username) {
		this.username = username;
	}

	public String getEmail() {
		return email;
	}

	public void setEmail(String email) {
		this.email = email;
	}

	@Override
	public String toString() {
		String toStr = String.format("Account[%s]", id);
		toStr += String.format("\n username[%s]", username);
		toStr += String.format("\n | fullName[%s]", fullName);
		toStr += String.format("\n | email[%s]", email);
		toStr += String.format("\n | phoneNumber[%s]", phoneNumber);
		return toStr;
	}

	public String getPhoneNumber() {
		return phoneNumber;
	}

	public void setPhoneNumber(String phoneNumber) {
		this.phoneNumber = phoneNumber;
	}

	public String getFullName() {
		return fullName;
	}

	public void setFullName(String fullName) {
		this.fullName = fullName;
	}

	public Date getCreated() {
		return created;
	}

	public void setCreated(Date created) {
		this.created = created;
	}

	public Date getUpdated() {
		return updated;
	}

	public void setUpdated(Date updated) {
		this.updated = updated;
	}

	public int getRetryOtp() {
		return retryOtp;
	}

	public void setRetryOtp(int retryOtp) {
		this.retryOtp = retryOtp;
	}
	
	public boolean validRetryOtp(int retryLimit, long retryPeriod) {		
		if (DateUtil.expired(this.getRetryTime(), retryPeriod)){
			// Reset retry count if over retry period
			retryOtp = 0;
		}
		boolean ret = (retryOtp < retryLimit);
		if (ret) {
			this.retryOtp++;
			this.setRetryTime(new Date());
		}
		return ret;
	}
	
	public void addPaymentMethod(PaymentMethod paymentMethod) {
		if (this.paymentMethods == null) {
			this.paymentMethods = new ArrayList<PaymentMethod>();
		}
		this.paymentMethods.add(paymentMethod);
	}
	
	public void setPaymentMethods(List<PaymentMethod> paymentMethods) {
		this.paymentMethods = paymentMethods;
	}
	
	public List<PaymentMethod> getPaymentMethods() {
		return this.paymentMethods;
	}

	public String getImgProfile() {
		return imgProfile;
	}

	public void setImgProfile(String imgProfile) {
		this.imgProfile = imgProfile;
	}

	public Long getBalance() {
		return balance;
	}

	public void setBalance(Long balance) {
		this.balance = balance;
	}
	
	public void deductAmount(Long amount){
		if (this.iLogicWallet >= amount) { // deduct from wallet
			this.deductPoints(amount);
		} else if (this.iLogicWallet > 0){ // deduct from wallet and balance
			Long tmp = amount - this.iLogicWallet;
			this.deductPoints(this.iLogicWallet);
			this.deductBalance(tmp);
		} else { // deduct from balance
			this.deductBalance(amount);
		}
	}
	
	public Long deductBalance(Long amount){
		this.balance -= amount;
		return this.balance;
	}
	
	public Long addBalance(Long amount){
		this.balance += amount;
		return this.balance;
	}

	public Double getRatingPoint() {
		return ratingPoint;
	}

	public void setRatingPoint(Double ratingPoint) {
		this.ratingPoint = ratingPoint;
	}

	public Long getHoldAmount() {
		return holdAmount;
	}

	public void setHoldAmount(Long holdAmount) {
		this.holdAmount = holdAmount;
	}
	
	public Long deductHoldAmount(Long amount){
		this.holdAmount -= amount;
		return this.holdAmount;
	}
	
	public Long addHoldAmount(Long amount){
		this.holdAmount += amount;
		return this.holdAmount;
	}

	public Long getiLogicWallet() {
		return iLogicWallet;
	}

	public void setiLogicWallet(Long iLogicWallet) {
		this.iLogicWallet = iLogicWallet;
	}
	
	public Long deductPoints(Long amount){
		this.iLogicWallet -= amount;
		return this.iLogicWallet;
	}
	
	public Long addPoints(Long amount){
		this.iLogicWallet += amount;
		return this.iLogicWallet;
	}

	public String getOtp() {
		return otp;
	}

	public void setOtp(String otp) {
		this.otp = otp;
	}

	public String getPasswordResetToken() {
		return passwordResetToken;
	}

	public void setPasswordResetToken(String passwordResetToken) {
		this.passwordResetToken = passwordResetToken;
	}

	public Date getPasswordResetExpiration() {
		return passwordResetExpiration;
	}

	public void setPasswordResetExpiration(Date passwordResetExpiration) {
		this.passwordResetExpiration = passwordResetExpiration;
	}

	public AccountStatus getAccountStatus() {
		return accountStatus;
	}

	public void setAccountStatus(AccountStatus accountStatus) {
		this.accountStatus = accountStatus;
	}
	
	public boolean hasRole(String roleName) {
		return this.roles.contains(roleName);
	}
	
	public boolean containRole(Role role) {
		return this.roles.contains(role);
	}
	
	public void addRole(Role role) {
		if (!this.containRole(role)) {
			this.grantAuthority(role);
		}
	}
	
	public void removeRole(Role role) {
		if (this.containRole(role)) {
			this.roles.remove(role);
		}
	}

	public boolean isAgreement() {
		return agreement;
	}

	public void setAgreement(boolean agreement) {
		this.agreement = agreement;
	}

	public Date getRetryTime() {
		return retryTime;
	}

	public void setRetryTime(Date retryTime) {
		this.retryTime = retryTime;
	}

	public String getRemark() {
		return remark;
	}

	public void setRemark(String remark) {
		this.remark = StringUtil.shortenText(remark);
	}

	public Long getRatingCount() {
		return ratingCount;
	}

	public void setRatingCount(Long ratingCount) {
		this.ratingCount = ratingCount;
	}
	
	public boolean isDriver(){
		return this.containRole(Role.ROLE_DRIVER)
				|| this.containRole(Role.ROLE_DRIVER_STAFF);
	}	

	public boolean isCSStaff(){
		return this.containRole(Role.ROLE_CS_STAFF)
				|| this.containRole(Role.ROLE_CS_MANAGER);
	}
	
	public boolean isOperationStaff(){
		return this.containRole(Role.ROLE_OPERATION_STAFF)
				|| this.containRole(Role.ROLE_OPERATION_MANAGER);
	}
	
	public boolean isiLogicDriver(){
		return this.containRole(Role.ROLE_DRIVER_STAFF);
	}

	public boolean isHubber(){
		return this.containRole(Role.ROLE_HUB_MANAGER) 
				|| this.containRole(Role.ROLE_HUB_STAFF);
	}

	public boolean isSortingStaff(){
		return this.containRole(Role.ROLE_SORTING_STAFF)
				|| this.containRole(Role.ROLE_SORTING_MANAGER);
	}
	
	public boolean isStationStaff(){
		return this.containRole(Role.ROLE_STATION_STAFF);
	}
	
	public List<WorkingTime> getWorkingTime() {
		return workingTime;
	}

	public void setWorkingTime(List<WorkingTime> workingTime) {
		this.workingTime = workingTime;
	}	

	public List<String> getWorkingZone() {
		return workingZone;
	}

	public void setWorkingZone(List<String> workingZone) {
		this.workingZone = workingZone;
	}

	public String getStaffCode() {
		return staffCode;
	}

	public void setStaffCode(String staffCode) {
		this.staffCode = staffCode;
	}

	public List<BankAccount> getBankingInfo() {
		return bankingInfo;
	}

	public void setBankingInfo(List<BankAccount> bankingInfo) {
		this.bankingInfo = bankingInfo;
	}
		
	public List<BankAccount> addBankingInfo(BankAccount bankAccount){
		this.bankingInfo.add(bankAccount);
		if (this.bankingInfo.size() == 1) {
			this.defaultBankAccount = bankAccount.getId();
		} 
		return bankingInfo;
	}
	
	public List<BankAccount> removeBankingInfo(BankAccount bankAccount){
		this.bankingInfo.remove(bankAccount);
		if (this.bankingInfo.size() == 0) {
			this.defaultBankAccount = null;
		} else if (this.bankingInfo.size() == 1) {
			this.defaultBankAccount = this.bankingInfo.get(0).getId();
		} else if (bankAccount.getId().equals(this.defaultBankAccount)) {
			this.defaultBankAccount = this.bankingInfo.get(0).getId();
		}
		return bankingInfo;
	}

	public Long getDefaultBankAccount() {
		return defaultBankAccount;
	}

	public void setDefaultBankAccount(Long defaultBankAccount) {
		this.defaultBankAccount = defaultBankAccount;
	}

	public String getImgKyc() {
		return imgKyc;
	}

	public void setImgKyc(String imgKyc) {
		this.imgKyc = imgKyc;
	}

	public boolean isVerifiedKyc() {
		return verifiedKyc;
	}

	public void setVerifiedKyc(boolean verifiedKyc) {
		this.verifiedKyc = verifiedKyc;
	}

	public String getPin() {
		return pin;
	}

	public void setPin(String pin) {
		this.pin = pin;
	}

	public String getKycNote() {
		return kycNote;
	}

	public void setKycNote(String kycNote) {
		this.kycNote = kycNote;
	}

	public String getKycFullName() {
		return kycFullName;
	}

	public void setKycFullName(String kycFullName) {
		this.kycFullName = kycFullName;
	}

	public String getUpdatedBy() {
		return updatedBy;
	}

	public void setUpdatedBy(String updatedBy) {
		this.updatedBy = updatedBy;
	}

	public List<String> getWorkingHub() {
		return workingHub;
	}

	public void setWorkingHub(List<String> workingHub) {
		this.workingHub = workingHub;
	}

	public String getReferralCode() {
		return referralCode;
	}

	public void setReferralCode(String referralCode) {
		this.referralCode = referralCode;
	}

	public Long getReferralAccountId() {
		return referralAccountId;
	}

	public void setReferralAccountId(Long referralAccountId) {
		this.referralAccountId = referralAccountId;
	}

	public boolean isCompleteFirstOrder() {
		return completeFirstOrder;
	}

	public void setCompleteFirstOrder(boolean completeFirstOrder) {
		this.completeFirstOrder = completeFirstOrder;
	}
	
	public List<String> getOverdueHubCodes() {
		return overdueHubCodes;
	}

	public void setOverdueHubCodes(List<String> overdueHubCodes) {
		this.overdueHubCodes = overdueHubCodes;
	}

	public String getErrorCode() {
		return errorCode;
	}

	public void setErrorCode(String errorCode) {
		this.errorCode = errorCode;
	}

	public List<PartnerAccount> getPartnerInfo() {
		return partnerInfo;
	}

	public void setPartnerInfo(List<PartnerAccount> partnerInfo) {
		this.partnerInfo = partnerInfo;
	}
	
	public void addPartnerInfo(PartnerAccount pa){
		this.partnerInfo.add(pa);		
	}
	
	public void removePartnerInfo(PartnerAccount pa){
		this.partnerInfo.remove(pa);	
	}
	
	public void clearPartnerInfo(){
		this.partnerInfo.clear();	
	}
	
	public boolean matchPartnerInfo(String serviceId){
		if (StringUtils.isEmpty(serviceId)) {
			return false;
		}
		for (PartnerAccount partner : partnerInfo) {
			if (serviceId.equals(partner.getServiceId())) {
				return true;
			}
		}
		return false;
	}
	
	public boolean isPartnerStaff(){
		return this.partnerInfo.size() > 0 ? true : false;
	}

	public List<Role> getPartnerRoles() {
		return partnerRoles;
	}

	public void setPartnerRoles(List<Role> partnerRoles) {
		this.partnerRoles = partnerRoles;
	}
}
