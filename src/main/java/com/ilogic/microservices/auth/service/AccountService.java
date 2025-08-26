package com.ilogic.microservices.auth.service;

import java.math.BigInteger;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import javax.persistence.Query;
import javax.persistence.criteria.CriteriaBuilder;
import javax.persistence.criteria.CriteriaQuery;
import javax.persistence.criteria.Predicate;
import javax.persistence.criteria.Root;

import org.apache.commons.lang.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.context.config.annotation.RefreshScope;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.google.gson.Gson;
import com.ilogic.microservices.auth.model.Account;
import com.ilogic.microservices.auth.model.AccountStatus;
import com.ilogic.microservices.auth.model.Hub;
import com.ilogic.microservices.auth.model.Role;
import com.ilogic.microservices.auth.model.app.AppInfo;
import com.ilogic.microservices.auth.model.external.ExternalPartnerAccount;
import com.ilogic.microservices.auth.model.order.OrderBooking;
import com.ilogic.microservices.auth.model.org.PartnerAccount;
import com.ilogic.microservices.auth.model.payment.BankAccount;
import com.ilogic.microservices.auth.model.payment.PaymentMethod;
import com.ilogic.microservices.auth.model.payment.PaymentType;
import com.ilogic.microservices.auth.model.wrapper.HubWrapper;
import com.ilogic.microservices.auth.model.wrapper.OtpWrapper;
import com.ilogic.microservices.auth.model.wrapper.RegisterAccountWrapper;
import com.ilogic.microservices.auth.partner.service.ExternalAccountService;
import com.ilogic.microservices.auth.repo.AccountRepo;
import com.ilogic.microservices.auth.repo.app.AppInfoRepo;
import com.ilogic.microservices.auth.repo.externalapikey.ExternalPartnerAccountRepo;
import com.ilogic.microservices.auth.repo.order.PaymentMethodRepo;
import com.ilogic.microservices.auth.repo.payment.BankAccountRepo;
import com.ilogic.microservices.auth.service.accountreward.AccountRewardService;
import com.ilogic.microservices.auth.service.org.PartnerAccountService;
//import com.ilogic.microservices.auth.service.accountreward.AccountRewardService;
import com.ilogic.microservices.auth.service.payment.PaymentTransactionService;
import com.ilogic.microservices.auth.util.AuthConstant;
import com.ilogic.microservices.auth.util.DateUtil;
import com.ilogic.microservices.auth.util.RestUtil;
import com.ilogic.microservices.auth.util.SecurityUtil;
import com.ilogic.microservices.auth.util.StringUtil;

@RefreshScope
@Service
public class AccountService implements UserDetailsService {
	// The logger
	private static Logger logger = LoggerFactory
			.getLogger(AccountService.class);
	
	@Value("${otp.length}")
	protected int otpLength;		
	@Value("${otp.retry.limit}")
	protected int otpRetryLimit;	
	@Value("${otp.retry.period.ms}")
	protected long otpRetryPeriod;	
	@Value("${auth.lock.period.ms}")
	protected long authLockPeriod;
	@Value("${pwd.reset.expired.hours}")
    protected int pwdExpiredHours;	
	
	@Value("${otp.sms}")
	protected boolean otpSms;	
	@Value("${otp.fcm}")
	protected boolean otpFcm;	
	
	@Value("${kyc.sms}")
	protected boolean kycSms;	
	@Value("${kyc.fcm}")
	protected boolean kycFcm;	
	@Value("${kyc.email}")
	protected boolean kycEmail;	
	@Value("${website.domain}")
	private String websiteDomain;

	@Value("${kyc.mailGroup}")
	private String kycMailGroup;
	
	@PersistenceContext
	private EntityManager em;
	
	@Autowired
	PartnerAccountService partnerAccountService;

	@Autowired
	private AccountRepo accountRepo;
	
	@Autowired
	private PaymentMethodRepo paymentMethodRepo;
	
	@Autowired
	private PaymentTransactionService paymentTransactionService;

	@Autowired
	private PasswordEncoder passwordEncoder;	
	
	@Autowired
	private RestUtil restUtil;
	
	@Autowired
	private KeyService keyService;
	
	@Autowired
	private BankAccountRepo bankAccountRepo;

//	@Autowired
//	private AccountRewardService referralService;
	
	@Autowired
	private AccountRewardService accountRewardService;
	
	@Autowired
	private HubService hubService;
	
	@Autowired
	private BoxService boxService;
	
	@Autowired
	private ExternalPartnerAccountRepo externalPartnerAccountRepo;
	
	@Autowired
	private ExternalAccountService externalAccountService;
	
	@Autowired
	private Gson gs;
	
	@Autowired
	private AppInfoRepo appInfoRepo;
	
	@Override
	public UserDetails loadUserByUsername(String s)
			throws UsernameNotFoundException {
		Optional<Account> account = accountRepo.findByUsername(s);
		if (account.isPresent()) {
			return account.get();
		} else {
			throw new UsernameNotFoundException(String.format(
					"Username[%s] not found", s));
		}
	}	
	
	public Account retrieveAccountByUsername(String username) {
		Optional<Account> account = accountRepo.findByUsername(username);
		if (account.isPresent()) {
			return account.get();
		} else {
			return null;
		}
	}
	
	public Account findAccountByUsername(String username)
			throws UsernameNotFoundException {
		Optional<Account> account = accountRepo.findByUsername(username);
		if (account.isPresent()) {
			return account.get();
		} else {
			throw new UsernameNotFoundException(String.format(
					"Username[%s] not found", username));
		}
	}
	
	public boolean existentAccount(String username) {
		Optional<Account> account = accountRepo.findByUsername(username);
		return account.isPresent();
	}
	
	public Long getTotal(Role role) {
	    Long ret = new Long(0);
		// Count all
		if (role == null) {
			ret = accountRepo.countAll();
		} else { // Count base on roles			
			final String nativeQuery = 
					"SELECT COUNT(DISTINCT(t.account_id)) FROM account_roles t "
					+ "WHERE t.roles = ?1";
			//logger.info("getTotal - role {} - query {}", role, nativeQuery);
			try {
				ret = ((BigInteger)em.createNativeQuery(nativeQuery)
						        .setParameter(1, role.name())
						        .getSingleResult()).longValue();
				//logger.info("Get total of accounts {}", ret);
			} catch (Exception e) {
				logger.error("Failed to get total of accounts", e);
			}			
		}
		return ret;
	}
	
	public List<Account> getDriverByPhoneNumber(String phoneNumber, int page,
			int size){
		//logger.info("getDriverByPhoneNumber - phone number {}", phoneNumber);
		final String nativeQuery = 
				"SELECT t.id, t.created, t.updated, t.username, group_concat(r.roles) AS roleList, t.full_name AS fullName, t.phone_number AS phoneNumber, t.email, t.account_non_locked AS accountNonLocked, t.enabled, t.balance, t.i_logic_wallet AS iLogicWallet, t.hold_amount AS holdAmount, t.account_status AS accountStatus "
				+ "FROM account t, account_roles r "
				+ "WHERE t.id = r.account_id and r.roles in (:driver, :driverStaff, :shuttleStaff) and t.phone_number like :phoneNo "
				+ "GROUP BY t.id "
			    + "ORDER BY t.created DESC";
		//logger.info(nativeQuery);
		try {
			int firstIdx = page * size;
			Query query = em.createNativeQuery(nativeQuery, "AccountResult")
					.setParameter("driver" , Role.ROLE_DRIVER.name())
					.setParameter("driverStaff" , Role.ROLE_DRIVER_STAFF.name())
					.setParameter("shuttleStaff" , Role.ROLE_SHUTTLE_STAFF.name())
					.setParameter("phoneNo" , "%" + phoneNumber + "%")
					.setFirstResult(firstIdx)
					.setMaxResults(firstIdx + size);
			
			@SuppressWarnings("unchecked")
			List<Account> filterList =  (List<Account>)query.getResultList();
			return filterList;
		} catch (Exception e) {
			logger.error("Failed to get list of drivers by phone number", e);
			return null;
		}
	}

	public List<Account> getAccountList(int page,
			int size, String username, Role role, boolean checkKyc) {
		logger.info("getAccountList - page {} - size {} - username {} - role {} - check KYC {}",
				 page, size, username, role, checkKyc);
		if ((role == null) && (StringUtils.isEmpty(username))){
			PageRequest pageRequest = new PageRequest(page, size,
					Sort.Direction.DESC, "created");
			List<Account> acctList = null;
			if (checkKyc) {
				acctList = accountRepo.findByKycImage(pageRequest);
			} else {
				acctList = accountRepo.findAll(pageRequest);
			}
			return acctList;
		} else {
			String cUsername = "";
			if (!StringUtils.isEmpty(username)) {
				cUsername = " and t.username like '%" + username.trim() + "%'";
			}
			String cRole = "";
			if (role != null) {
				cRole = " and r.roles = '" + role.name() + "'";
			}
			String cKyc = "";
			if (checkKyc){
				cKyc = " and t.img_kyc IS NOT NULL";
			}
			
			final String nativeQuery = 
					"SELECT t.id, t.created, t.updated, t.username, group_concat(r.roles) AS roleList, t.full_name AS fullName, t.phone_number AS phoneNumber, t.email, t.account_non_locked AS accountNonLocked, t.enabled, t.balance, t.i_logic_wallet AS iLogicWallet, t.hold_amount AS holdAmount, t.account_status AS accountStatus, "
					+ " t.verified_kyc as verifiedKyc, t.img_kyc as imgKyc, t.kyc_note as kycNote, t.kyc_full_name as kycFullName, t.pin"
					+ " FROM account t, account_roles r"
					+ " WHERE t.id = r.account_id" + cUsername + cRole + cKyc
					+ " GROUP BY t.id"
				    + " ORDER BY t.created DESC";
			//logger.info(nativeQuery);
			try {
				int firstIdx = page * size;
				Query query = em.createNativeQuery(nativeQuery, "AccountResult")
						.setFirstResult(firstIdx)
						.setMaxResults(firstIdx + size);
				
				@SuppressWarnings("unchecked")
				List<Account> filterList =  (List<Account>)query.getResultList();
				logger.info("getAccountList - page {} - size {} - role {} - #results {}", 
					page, size, role,
				    (filterList != null ? filterList.size() : 0));
				List<Account> listAll = new ArrayList<Account>();
				for(Account account : filterList ) {
					String un = account.getUsername();
					ExternalPartnerAccount externalPartnerAccount = this.externalPartnerAccountRepo.findByUsername(un);
					if(externalPartnerAccount != null) {
						account.setPartnerRoles(externalPartnerAccount.getRoles());
					}
					listAll.add(account);
				}
				return listAll;
			} catch (Exception e) {
				logger.error("Failed to get list of accounts", e);
				return null;
			}
		}
	}
	
	public Account findAccountByStaffCode(String staffCode){
		return accountRepo.findByStaffCode(staffCode);
	}

	public boolean verifyOtp(String username, String otp) throws UsernameNotFoundException {
    	Account acct = findAccountByUsername(username);
        return passwordEncoder.matches(otp, acct.getOtp());
    }
	
	public boolean verifyPassword(String pwd) throws UsernameNotFoundException {
    	Account acct = this.findMe();
        return passwordEncoder.matches(pwd, acct.getPassword());
    }
	
	public Account setPassword(String username, String pwd, String otp) throws UsernameNotFoundException {
    	Account acct = findAccountByUsername(username);  
    	if (!StringUtils.isEmpty(otp)) {
	    	boolean matchedOtp = passwordEncoder.matches(otp, acct.getOtp());
	    	if (!matchedOtp) {
	    		return null;
	    	}
    	}    	
    	acct.setPassword(passwordEncoder.encode(pwd));
    	acct.setEnabled(true);   
    	acct.setUpdatedBy(SecurityUtil.getCurrentUserName());
    	accountRepo.save(acct);
        return acct;
    }
	
	public String forgotPassword(String username, String email) throws UsernameNotFoundException {
    	Account acct = findAccountByUsername(username);
    	if ((acct != null) && (email != null) && (email.equals(acct.getEmail()))) {
    		// Send reset link to email
    		String resetToken = StringUtil.generatePwdResetToken();
    		String encodedResetToken = passwordEncoder.encode(resetToken);
    		acct.setPasswordResetToken(resetToken);
    		acct.setPasswordResetExpiration(DateUtil.addHours(new Date(), this.pwdExpiredHours));
    		boolean ret = restUtil.sendResetPasswordLink(acct, encodedResetToken, this.websiteDomain);
    		return (ret ? null : AuthConstant.ERR_EMAIL_SEND);
    	} else {
    		return AuthConstant.ERR_EMAIL_NOTMATCH;
    	}
    }	
	
	public String updatePassword(String username, String currentPwd, String newPwd) 
			throws UsernameNotFoundException{
		Account acct = null;
		if (StringUtils.isEmpty(username)){
			acct = this.findMe();	
		} else {
			acct = this.findAccountByUsername(username);
		}
			
		boolean matchedPwd = passwordEncoder.matches(currentPwd, acct.getPassword());
		if (matchedPwd){
			acct.setPassword(passwordEncoder.encode(newPwd));
			accountRepo.save(acct);
			return null;
		} else {
			return AuthConstant.ERR_PWD_NOTMATCH;
		}
	}
	
	public String changePassword(String username, String encodedResetToken, String newPwd){
		Account acct = findAccountByUsername(username);
		if (acct != null) {
			boolean matchedToken = passwordEncoder.matches(acct.getPasswordResetToken(), encodedResetToken);
			boolean expiredToken = DateUtil.expired(new Date(), acct.getPasswordResetExpiration());
			if ((!expiredToken) && (matchedToken)){
				acct.setPassword(passwordEncoder.encode(newPwd));
				acct.setPasswordResetToken(null);
				acct.setPasswordResetExpiration(null);
				accountRepo.save(acct);
				return null;
			} 
			return AuthConstant.ERR_PWDTOKEN_INVALID;		
		} else {
			return AuthConstant.ERR_ACCOUNT_NOTFOUND;
		}
	}
	
	public String resetPassword(String username, String newPwd) throws UsernameNotFoundException {
		Account acct = this.findMe();
		if(acct != null) {
			logger.info("resetPassword:: currentAccount {} - account {} - newPwd {}", acct.getUsername(), username, newPwd);
			List<Role> partnerRoles = acct.getPartnerRoles();
			if(partnerRoles != null && partnerRoles.contains(Role.ROLE_BIZ_STAFF_RESET_PASSWORD)) {
				Account user = this.findAccountByUsername(username);
				if(user != null) {
					user.setPassword(passwordEncoder.encode(newPwd));
					accountRepo.save(user);
					return null;
				} else {
					return AuthConstant.ERR_ACCOUNT_NOTFOUND;
				}
			} else {
				return AuthConstant.ERR_NOPERMISSION;
			}
		}
		return AuthConstant.ERR_ACCOUNT_NOTFOUND;
	}
	
	public OtpWrapper resendOtp(String phoneNumber) throws UsernameNotFoundException {
		Account acct = findAccountByUsername(phoneNumber);
		boolean canRetry = acct.validRetryOtp(otpRetryLimit, otpRetryPeriod);
		if (canRetry) {
			return sendOtp(acct);
		} 
		return null;
	}
	
	protected OtpWrapper sendOtp(Account acct) {
		// Send OTP & save as password
		OtpWrapper otpWrapper = new OtpWrapper();
		String otp = keyService.generateOtp(otpLength);
		try {
			acct.setOtp(passwordEncoder.encode(otp));			
			if (otpSms) {
				String phoneNo = StringUtils.isEmpty(acct.getPhoneNumber()) ? acct.getUsername() : acct.getPhoneNumber();
				String smsResult = restUtil.sendSmsOtp(phoneNo, otp);
				otpWrapper.setSmsCode(smsResult);
			}
			if (otpFcm) {				
				restUtil.sendFcmOtp(acct.getUsername(), otp);
			}
			//logger.info("Sent OTP {} for username {}", otp, acct.getUsername());
			accountRepo.save(acct);
		} catch (Exception ex){
			logger.error("Occur error ", ex);
		}
		return otpWrapper;
	}
	
	public Account waitingForReview(Account account, Role role){
		if ((role == Role.ROLE_DRIVER)
				|| (role == Role.ROLE_DRIVER_STAFF)
				|| (role == Role.ROLE_SHUTTLE_STAFF)
				|| (role == Role.ROLE_LINEHAUL_STAFF
				|| (role == Role.ROLE_SELLER))){
			account.setAccountStatus(AccountStatus.WAITING_FOR_REVIEW);
		}
		return account;
	}
	
	private Account createAccount(String username, Role role) {
		Account account = null;
		try {
		    account = this.findAccountByUsername(username);
		} catch (UsernameNotFoundException ex) {
			account = null;
		}
		if (account != null) {
			if (account.isEnabled()) {				
				if (account.containRole(role)){
					// Already register with this role
					return null;
				} else {
					// Not yet have this role
					account.grantAuthority(role);
					account = this.waitingForReview(account, role);
					return account;
				}				
			} else { // Not yet enabled
				if (!account.containRole(role)){
					account.grantAuthority(role);
					account = this.waitingForReview(account, role);
				}
				return account;
			}
		} else {
			Account acct = new Account(username, role);	
			acct = this.waitingForReview(acct, role);
			acct = this.defaultPaymentMethods(acct);
			return acct;
		}
	}
	
	public Account b2b(Account account){
		if (AccountStatus.WAITING_FOR_REVIEW.equals(account.getAccountStatus())) {
			PaymentMethod b2bMethod = this.getPaymentMethod(PaymentType.B2B);
			account.addPaymentMethod(b2bMethod);
		}
		return account;
	}
	
	public Account defaultPaymentMethods(Account account){
		PaymentMethod cashMethod = this.getPaymentMethod(PaymentType.CASH);
		PaymentMethod momoMethod = this.getPaymentMethod(PaymentType.MOMO);
		// PaymentMethod walletMethod = this.getPaymentMethod(PaymentType.WALLET);
		PaymentMethod vnPayMethod = this.getPaymentMethod(PaymentType.VNPAY);			
		
		account.addPaymentMethod(cashMethod);
		account.addPaymentMethod(momoMethod);
		//acct.addPaymentMethod(walletMethod);	
		account.addPaymentMethod(vnPayMethod);
		return account;
	}
	
	private PaymentMethod getPaymentMethod(PaymentType paymentType){
		List<PaymentMethod> lst = paymentMethodRepo.findByPaymentType(paymentType);
		if ((lst != null) && (lst.size() > 0)){
			return lst.get(0);
		}
		PaymentMethod pm = new PaymentMethod(paymentType);
		return paymentMethodRepo.save(pm);
	}
	
	/**
	 * Register new account using OTP password
	 * @param phoneNumber
	 * @param role
	 * @return
	 */
	public RegisterAccountWrapper registerAccount(String phoneNumber, Role role) {
		RegisterAccountWrapper wrapper = new RegisterAccountWrapper();
		Account acct = createAccount(phoneNumber, role);
		if (acct != null) {			
			if (Role.isStaff(role)) {
				acct.setAccountStatus(AccountStatus.ONLINE);
				acct.setStaffCode(keyService.generateStaffCode());				
				accountRepo.save(acct);
			} else {
				// B2CPD-1496: begin
				String referralCode = acct.getUsername();
				acct.setReferralCode(referralCode);
				// B2CPD-1496: end
				wrapper.setOtpWrapper(this.sendOtp(acct));
			}
			wrapper.setAccount(acct);
			return wrapper;
		} else {
			return null;
		}
	}
	
	public Account updateAccount(String username, String fullName, String phoneNumber, String email, 
			String password, boolean isEnabled, List<String> workingZones, List<String> roles) {
		//logger.info("Update account {}", username);
		Account account = null;
		try {
		    account = this.findAccountByUsername(username);
		} catch (UsernameNotFoundException ex) {
			return null;
		}
		if(roles != null) {
			ExternalPartnerAccount externalPartnerAccount = this.externalPartnerAccountRepo.findByUsername(username);
			if(externalPartnerAccount != null) {
				List<Role> roleList = externalPartnerAccount.getRoles();
				roleList.clear();
				for(String role: roles) {
					roleList.add(Role.valueOf(role));
				}
				this.externalPartnerAccountRepo.save(externalPartnerAccount);
			}
		}
		account = this.updateInfo(account, fullName, phoneNumber, email, password, 
				isEnabled, workingZones);
		account.setUpdatedBy(SecurityUtil.getCurrentUserName());
		return accountRepo.save(account);	
	}
	
	private Account updateInfo(Account acct, String fullName, String phoneNumber, String email, 
			String password, boolean isEnabled, List<String> workingZones){
		//logger.info("Update info {} - full name {} - phone no {} - email {} - enabled {}",
		//		fullName, phoneNumber, email, isEnabled);
		if (!StringUtils.isEmpty(fullName)){
			acct.setFullName(fullName);
		}
		if (!StringUtils.isEmpty(phoneNumber)){
			acct.setPhoneNumber(phoneNumber);
		}
		if (!StringUtils.isEmpty(email)){
			acct.setEmail(email);
		}
		if (!StringUtils.isEmpty(password)) {
			acct.setPassword(passwordEncoder.encode(password));
		}
		acct.setEnabled(isEnabled);
		if (workingZones != null) {
			acct.setWorkingZone(workingZones);
		}

		return acct;
	}
	
	/**
	 * Register new account using user-defined password
	 * @param phoneNumber
	 * @param role
	 * @param password
	 * @param isEnabled
	 * @return
	 */
	public Account registerAccount(String username, String fullName, String phoneNumber, String email, 
			Role role, String password, boolean isEnabled, List<String> workingZones) {
		Account acct = this.createAccount(username, role);
		if (acct == null) {
			return null;
		}
		if (Role.isStaff(role)) {
			acct.setStaffCode(keyService.generateStaffCode());
		}
		acct = this.updateInfo(acct, fullName, phoneNumber, email, password, 
				isEnabled, workingZones);
		acct.setUpdatedBy(SecurityUtil.getCurrentUserName());
		return accountRepo.save(acct);			
	}
	
	public Account changeRole(String username, Role role, boolean add, String serviceId) 
			throws UsernameNotFoundException {
		logger.info("Change role of user {} - role {} - add (TRUE) /remove (FALSE) role {} - serviceId {}", 
				username, role, add, serviceId); 
		Account acct = findAccountByUsername(username);
		if (add){
			acct.addRole(role);
			if (!StringUtils.isEmpty(serviceId)){
				partnerAccountService.addAccount(serviceId, acct);
			}
		} else { // remove role
			if ((Role.ROLE_PARTNER.equals(role)) && (!StringUtils.isEmpty(serviceId))){
				partnerAccountService.removeAccount(serviceId, acct);
			} else {			
				acct.removeRole(role);
			}
		}		
		acct.setUpdatedBy(SecurityUtil.getCurrentUserName());
		return accountRepo.save(acct);
	}

	public Account lockAccount(String username, boolean locked, String remark)
			throws UsernameNotFoundException {
		Account acct = findAccountByUsername(username);
		acct.setAccountNonLocked(!locked);
		if (remark != null) {
			acct.setRemark(remark);
		}
		acct.setUpdatedBy(SecurityUtil.getCurrentUserName());
		return accountRepo.save(acct);
	}
	

	public Account enableAccount(String username, String password, boolean enabled)
			throws UsernameNotFoundException {
		Account acct = findAccountByUsername(username);
		if (!StringUtils.isEmpty(password)){
			acct.setPassword(passwordEncoder.encode(password));
		}
		acct.setEnabled(enabled);
		acct.setUpdatedBy(SecurityUtil.getCurrentUserName());
		return accountRepo.save(acct);
	}
	
	public String getEmail(String username){
		try {
			Account acct = this.findAccountByUsername(username);
			return acct.getEmail();
		} catch (UsernameNotFoundException uex){
			return null;
		}
	}

	public Account findMe() throws UsernameNotFoundException {
		String username = SecurityUtil.getCurrentUserName();
		Account acct = findAccountByUsername(username);
		if(acct != null) {
			List<Role> roles = acct.getRoles();
			// hot fixed for VNPost begin
			roles.remove(Role.ROLE_MULTI_ORDER);
			roles.remove(Role.ROLE_COLLECT_OVERDUE_ORDER);
			// hot fixed for VNPost end			
			List<Role> partnerRoles = this.externalAccountService.partnerRoles(username);
			if(partnerRoles != null) {
				roles.addAll(partnerRoles);
			}
			acct.setPartnerRoles(partnerRoles);
			ExternalPartnerAccount externalPartnerAccount = this.externalPartnerAccountRepo.findByUsername(username);
			if(externalPartnerAccount != null) {
				acct.setOverdueHubCodes(externalPartnerAccount.getOverdueHubCodes());
			}
			try {
				AppInfo info = appInfoRepo.findByAppName("SYSTEM");
				if(info != null) {
					Boolean skipKyc = info.getSkipKyc();
					if(skipKyc != null && skipKyc) {
						acct.setVerifiedKyc(true);
					}
				}
			} catch(Exception ex) {
				
			}
		}
		logger.info("findMe:: username {} - roles.size {}", username, acct.getRoles().size());
		return acct;
	}
	
	public List<PaymentMethod> getPaymentMethods() {
		Account acct = this.findMe();
		return acct.getPaymentMethods();
	}	
	
	public Account save(Account acct) {
		return accountRepo.save(acct);
	}
	
	public Account updateKyc(String pin, String fullName, String imgKyc) {
		Account acct = this.findMe();
		if (acct.isVerifiedKyc()) {
			return acct;
		}
		
		if (!StringUtils.isEmpty(pin)) {
			acct.setPin(pin);
		}
		if (!StringUtils.isEmpty(fullName)) {
			acct.setKycFullName(fullName);
		}
		acct.setImgKyc(imgKyc);
		// KYC submit FCM
		restUtil.submitFcmKyc(acct.getUsername());
		// B2CPD-1152 - Send notification email 
		restUtil.sendEmailReviewKyc(kycMailGroup, acct.getFullName(), acct.getUsername(), websiteDomain);
		return accountRepo.save(acct);
	}
	
	public Account updateKyc(String username, String pin, 
			String kycFullName, String imgKyc, 
			boolean verifiedKyc, String note){
		logger.info("Update KYC {} - verifiedKyc {} - note {}", 
				username, verifiedKyc, note);
		Account acct = null;
		try {
			acct = this.findAccountByUsername(username);
		} catch (UsernameNotFoundException ex) {
			return null;
		}
		if (!StringUtils.isEmpty(imgKyc)) {
			acct.setImgKyc(imgKyc);
		}
		if (!StringUtils.isEmpty(pin)) {
			acct.setPin(pin);
		}
		if (!StringUtils.isEmpty(kycFullName)) {
			acct.setKycFullName(kycFullName);
		}
		acct.setVerifiedKyc(verifiedKyc);
		acct.setKycNote(note);
		if (verifiedKyc) { // Only send SMS/FCM/Email if approved KYC
			if (kycSms && !StringUtils.isEmpty(acct.getPhoneNumber())) {
				restUtil.sendSmsKyc(acct.getPhoneNumber(), verifiedKyc, note);
			}
			if (kycFcm) {
				restUtil.sendFcmKyc(username, verifiedKyc, note);
			}
			if (kycFcm && !StringUtils.isEmpty(acct.getEmail())) {
				restUtil.sendEmailKyc(acct.getEmail(), acct.getFullName(), username, 
						verifiedKyc, note, this.websiteDomain);
			}
		}
		acct.setUpdatedBy(SecurityUtil.getCurrentUserName());
		return accountRepo.save(acct);
	}
	
	public Account updateInfo(
			String imgProfile,
			String fullName,
			String email,
			String phoneNumber, 
			String referralCode) {
		Account acct = this.findMe();
		if (imgProfile != null) {
			acct.setImgProfile(imgProfile);
		}
		acct.setFullName(fullName);
		acct.setEmail(email);
		acct.setPhoneNumber(phoneNumber);
		
		acct = accountRepo.save(acct);
		
		// B2CPD-1496: begin
		if(referralCode != null && !referralCode.trim().isEmpty()) {
			Account referralAccount = this.accountRepo.findByReferralCode(referralCode);
			if(referralAccount != null) {
				this.accountRewardService.applyReferralAccountReward(acct, referralAccount);
			} else {
				acct.setErrorCode(AuthConstant.ERR_REFERRAL_NOTFOUND);
			}
		}
		// B2CPD-1496: end
		return acct;
	}	
	
	public void online(){
		Account acct = this.findMe();	
		if (acct.getAccountStatus() == AccountStatus.OFFLINE) {
			acct.setAccountStatus(AccountStatus.ONLINE);
			accountRepo.save(acct);
		}
	}
	
	public void offline(){
		Account acct = this.findMe();	
		if (acct.getAccountStatus() == AccountStatus.ONLINE) {
			acct.setAccountStatus(AccountStatus.OFFLINE);
			accountRepo.save(acct);
		}
	}
	/**
	 * Filter customers based on some given conditions
	 * @param name
	 * @param phone
	 * @param startTradingDate - order created field
	 * @param endTradingDate - order created field
	 * @param page
	 * @param size
	 * @return
	 */
	public List<Account> filterCustomer(String name, String phone, 
			Date startTradingDate, Date endTradingDate, 
			int page, int size ) {		
		final CriteriaBuilder cb = em.getCriteriaBuilder();
		final CriteriaQuery<Account> query = cb.createQuery(Account.class);
		
		final Root<Account> root = query.from(Account.class);
		
		List<Predicate> conditions = new ArrayList<Predicate>();

		if (!StringUtils.isEmpty(name)) {
			String cName = "%" + name.trim() + "%";
			conditions.add(cb.or(cb.like(root.get("username"), cName),
								 cb.like(root.get("fullName"), cName)));
		}
		if (!StringUtils.isEmpty(phone)) {
			conditions.add(cb.like(root.get("phoneNumber"), "%"+ phone.trim() +"%"));
		}
		if (startTradingDate != null || endTradingDate != null) {
			final Root<OrderBooking> order = query.from(OrderBooking.class);
			// Adding join condition for account and order booking
			conditions.add(cb.equal(root.get("username"), order.get("createdBy")));
			if(startTradingDate!=null) {
				conditions.add(cb.greaterThanOrEqualTo(order.get("created"), DateUtil.beginOfDay(startTradingDate)));
			}
			if(endTradingDate!=null) {
				conditions.add(cb.lessThanOrEqualTo(order.get("created"), DateUtil.endOfDay(endTradingDate)));	
			}
		}
		query.select(root).distinct(true);
		query.where(cb.and(conditions.toArray(new Predicate[0]))).orderBy(cb.asc(root.get("fullName")));
		final List<Account> accList = em.createQuery(query).setFirstResult((page) * size).setMaxResults(size)
				.getResultList();
		return accList;
	}
	
	public List<Account> filterStaffAccount(Role role, String staffCode, String phoneNumber, 
			int page, int size ) {		
		final CriteriaBuilder cb = em.getCriteriaBuilder();
		final CriteriaQuery<Account> query = cb.createQuery(Account.class);
		final Root<Account> root = query.from(Account.class);		
		List<Predicate> conditions = new ArrayList<Predicate>();
		if (role != null) {
			conditions.add(cb.isMember(role, root.get("roles")));
		}
		if (!StringUtils.isEmpty(staffCode)) {
			conditions.add(cb.like(root.get("staffCode"), 
					"%" + staffCode.trim() + "%"));
		}
		if (!StringUtils.isEmpty(phoneNumber)) {
			String cPhone = "%" + phoneNumber.trim() + "%";
			conditions.add(cb.or(
					cb.like(root.get("username"), cPhone) ,
					cb.like(root.get("phoneNumber"), cPhone)));
		}
		
		query.select(root).distinct(true);
		query.where(cb.and(conditions.toArray(new Predicate[0]))).orderBy(cb.desc(root.get("updated")));
		final List<Account> accList = em.createQuery(query).setFirstResult((page) * size).setMaxResults(size)
				.getResultList();
		return accList;
	}
	public Account updateWorkingZone(String username, List<String> zoneList) 
			throws UsernameNotFoundException{
		Account acct = this.findAccountByUsername(username);
		acct.setWorkingZone(zoneList);
		acct.setUpdatedBy(SecurityUtil.getCurrentUserName());
		return accountRepo.save(acct);
	}	
	public Account updateWorkingHub(String username, List<String> hubList) 
			throws UsernameNotFoundException{
		Account acct = this.findAccountByUsername(username);
		acct.setWorkingHub(hubList);
		acct.setUpdatedBy(SecurityUtil.getCurrentUserName());
		return accountRepo.save(acct);
	}
	
	public List<String> filterStaffByWorkingZone(Role role, String zone){
		logger.info("filterStaff - role {} - zone {}", role, zone);
		List<Account> acctList = accountRepo.findbyWorkingZone(role, zone);
		return acctList.stream().map(Account::getUsername).collect(Collectors.toList());
	}
	
	public List<String> filterStaffByWorkingHub(Role role, String hubCode){
		logger.info("filterStaff - role {} - zone {}", role, hubCode);
		List<Account> acctList = accountRepo.findbyWorkingHub(role, hubCode);
		return acctList.stream().map(Account::getUsername).collect(Collectors.toList());
	}	
	
	public List<BankAccount> addBankInfo(Long accountId, BankAccount bankInfo) {
		Account acct = accountRepo.findOne(accountId);
		acct.addBankingInfo(bankInfo);
		acct = accountRepo.save(acct);
		return acct.getBankingInfo();
	}
	public List<BankAccount> removeBankInfo(Long accountId, BankAccount bankInfo) {	
		Account acct = accountRepo.findOne(accountId);
		acct.removeBankingInfo(bankInfo);
		acct = accountRepo.save(acct);
		return acct.getBankingInfo();
	}	
	public BankAccount saveBankInfo(BankAccount bankInfo) {
		logger.info("SaveBankInfo ID {} - Bank: {} - Branch: {} - Holder name: {} - Account no: {}", 
				bankInfo.getId(), bankInfo.getBank(), bankInfo.getBranch(),
				bankInfo.getHolderName(), bankInfo.getAccountNumber());
		return bankAccountRepo.save(bankInfo);
	}
	
	public boolean isPartnerStaff() {
		Account acct = this.findMe();
		return acct.isPartnerStaff();
	}
	
	public List<HubWrapper> getPartnerHubs() {
		List<HubWrapper> hubWrappers = new ArrayList<>();
		Account acct = this.findMe();
		Set<String> hubCodes = new HashSet<>();
		if(acct.isPartnerStaff()) {
			List<PartnerAccount> partners = acct.getPartnerInfo();
			for(PartnerAccount partnerInfo : partners) {
//				List<String> temp = partnerInfo.getHubCodes();
				String serviceId = partnerInfo.getServiceId();
				List<String> temp = this.boxService.getPartnerHubCodes(serviceId);
				if(temp != null && !temp.isEmpty()) {
					hubCodes.addAll(temp);
				}
			}
		}
		
		for(String hubCode : hubCodes) {
			Hub hub = this.hubService.findByHubCode(hubCode);
			if(hub != null) {
				HubWrapper hubWrapper = new HubWrapper(hub);
				hubWrappers.add(hubWrapper);
			}
		}
		return hubWrappers;
	}
}