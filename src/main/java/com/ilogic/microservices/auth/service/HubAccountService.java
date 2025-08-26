package com.ilogic.microservices.auth.service;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import javax.persistence.criteria.CriteriaBuilder;
import javax.persistence.criteria.CriteriaQuery;
import javax.persistence.criteria.Join;
import javax.persistence.criteria.JoinType;
import javax.persistence.criteria.Predicate;
import javax.persistence.criteria.Root;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.context.config.annotation.RefreshScope;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import com.ilogic.microservices.auth.model.Account;
import com.ilogic.microservices.auth.model.Hub;
import com.ilogic.microservices.auth.model.HubAccount;
import com.ilogic.microservices.auth.model.HubType;
import com.ilogic.microservices.auth.model.Role;
import com.ilogic.microservices.auth.model.wrapper.HubAccountWrapper;
import com.ilogic.microservices.auth.model.wrapper.HubRegisterAccountWrapper;
import com.ilogic.microservices.auth.model.wrapper.HubDetailWrapper;
import com.ilogic.microservices.auth.model.wrapper.OtpWrapper;
import com.ilogic.microservices.auth.repo.AccountRepo;
import com.ilogic.microservices.auth.repo.HubAccountRepo;
import com.ilogic.microservices.auth.repo.HubRepo;
import com.ilogic.microservices.auth.service.exception.HubException;
import com.ilogic.microservices.auth.util.AuthConstant;
import com.ilogic.microservices.auth.util.DateUtil;
import com.ilogic.microservices.auth.util.RestUtil;
import com.ilogic.microservices.auth.util.SecurityUtil;
import com.ilogic.microservices.auth.util.StringUtil;
//Refer: https://github.com/spring-cloud/spring-cloud-config/issues/949

@RefreshScope//this will create new proxy, and wrap all custom exception to only an exception, so in class api can not catch custom excpetion
@Service
public class HubAccountService {
	private static Logger logger = LoggerFactory.getLogger(HubAccountService.class);

	@Autowired
	private RestUtil restUtil;	
	
	@Autowired
	private KeyService keyService;

	@Autowired
	private PasswordEncoder passwordEncoder;

	@Value("${activeEmail.link}")
	private String activateEmailLink;

	@Value("${pwd.reset.expired.hours}")
	protected int activeTokenExpiredHours;
	
	@Value("${website.domain}")
	private String websiteDomain;

	@Autowired
	HubAccountRepo hubAccountRepo;

	@Autowired
	HubRepo hubRepo;

	@Autowired
	AccountService accountService;

	@Autowired
	AccountRepo accountRepo;

	@PersistenceContext
	private EntityManager em;
	
	public HubAccountWrapper updateHubAccount(String username, String password, boolean enabled,
			String phoneNumber, String email,  String fullName, Role role, Long hubId){
		//logger.info("updateHubAccount - enabled {}", enabled);
		Account acct = accountService.findAccountByUsername(username);
		if (!StringUtils.isEmpty(password)) {
			acct.setPassword(passwordEncoder.encode(password));
		}
		acct.setEnabled(enabled);
		acct.setPhoneNumber(phoneNumber);
		acct.setEmail(email);
		acct.setFullName(fullName);		
		// Update role
	    List<Role> roles = acct.getRoles();
	    roles.removeAll(Arrays.asList(Role.ROLE_HUB_MANAGER, Role.ROLE_HUB_STAFF));
	    roles.add(role);
		acct.setRoles(roles);
		// Save account
		acct.setUpdatedBy(SecurityUtil.getCurrentUserName());
		Account updatedAcct = accountService.save(acct);
		//logger.info("updateHubAccount - isEnabled {} - pwd {}", 
		//		updatedAcct.isEnabled(), updatedAcct.getPassword());
		
		HubAccount hubAcct = hubAccountRepo.findOne(updatedAcct.getId());
		Hub hub = hubRepo.getOne(hubId);
		hubAcct.setHub(hub);
		hubAcct = hubAccountRepo.save(hubAcct);
		
		return new HubAccountWrapper(updatedAcct, hubAcct);
	}

	@Transactional
	public HubRegisterAccountWrapper registerAccount(final String username, final String phoneNumber,
			final String email, final String fullName, final Role role, final long hubId)
			throws HubException {

		final List<Role> roles = Arrays.asList(Role.ROLE_HUB_STAFF, Role.ROLE_HUB_MANAGER);
		Hub hub = hubRepo.getOne(hubId);
		if (!roles.contains(role)) {
			throw new HubException(AuthConstant.ERR_HUB_ACCOUNT_ROLE_NOT_FOUND,
					"Cannot create hub account with role " + role);
		}
		if (hub == null) {
			throw new HubException(AuthConstant.ERR_HUB_NOTFOUND, "Not found hub ID" + hubId);
		}
		if(hub.getHubType()== HubType.HUB_AUTO) {
			throw new HubException(AuthConstant.ERR_HUB_ACCOUNT_UNDEFINE, "Can not register account at auto hub");
		}

		HubRegisterAccountWrapper wrapper = new HubRegisterAccountWrapper();
		Account account = null;

		try {
			account = accountService.findAccountByUsername(username);
		} catch (UsernameNotFoundException e) {
			// .do nothing
		}
		if (account != null) {
			//logger.info("Update role {} for an existing account {}", role, username);
			if (account.getRoles().contains(role)) {
				throw new HubException(AuthConstant.ERR_HUB_ACCOUNT_ROLE_EXISTED, "This account has already this role");
			}
			account.getRoles().add(role);
			account.setEnabled(false);
		} else {
			//logger.info("Create new account {} with role {} and send active email to {}", username,
			//		role, email);
			account = new Account(phoneNumber, role);
			account.setUsername(username);
			account.setEmail(email);
			account.setFullName(fullName);
			// Generate account ID
			account = accountService.save(account);
		}
		if (StringUtils.isEmpty(account.getStaffCode())) {
			account.setStaffCode(keyService.generateStaffCode());
		}		
		account.setUpdatedBy(SecurityUtil.getCurrentUserName());
		account = accountService.save(account);
			
		HubAccount hubAccount = new HubAccount(account.getId());
		hubAccount.setHubberCode(account.getStaffCode());
		hubAccount.setHub(hub);
		String generateActivateToken = StringUtil.generatePwdResetToken();
		String encodeActivateToken = passwordEncoder.encode(generateActivateToken);
		hubAccount.setActivateToken(encodeActivateToken);
		Date expired = DateUtil.addHours(new Date(), this.activeTokenExpiredHours);
		hubAccount.setActivateTokenExperation(expired);
		hubAccount = hubAccountRepo.save(hubAccount);
		logger.info("Set account {} - staff code {} - activate token {} - expired time {}", 
			hubAccount.getId(), hubAccount.getHubberCode(), 
			encodeActivateToken, expired);
		// call notification to send email
		String activateLink = activateEmailLink + "?a=" + encodeActivateToken;
		restUtil.sendActivateEmail(account, activateLink, this.websiteDomain);				

		wrapper.setAccount(account);
		wrapper.setHub(new HubDetailWrapper(hub));
		return wrapper;
	}

	public boolean activateAccount(String activateToken) {
		int result = hubAccountRepo.activateAccount(activateToken, new Date());
		if (result == 1)
			return true;
		return false;
	}

	public OtpWrapper resendOtp(String phoneNumber) throws UsernameNotFoundException {
		return accountService.resendOtp(phoneNumber);
	}

	public boolean verifyOtp(String username, String otp) throws UsernameNotFoundException {
		return accountService.verifyOtp(username, otp);
	}

	public List<HubAccountWrapper> filterHubbers(String code, String hubName, String hubCode, int page, int size) {
		//logger.info("filterHubbers - code {} - hubName {} - hubCode {} - page {} - size {}", code, hubName, hubCode,
		//		page, size);
		final CriteriaBuilder cb = em.getCriteriaBuilder();
		final CriteriaQuery<HubAccount> query = cb.createQuery(HubAccount.class);
		final Root<HubAccount> root = query.from(HubAccount.class);
		List<Predicate> conditions = new ArrayList<Predicate>();
		if (!StringUtils.isEmpty(code)) {
			String cCode = "%" + code.trim() + "%";
			conditions.add(cb.like(root.get("hubberCode"), cCode));
		}
		if ((!StringUtils.isEmpty(hubName)) || (!StringUtils.isEmpty(hubCode))) {
			final Join<HubAccount, Hub> hubInfo = root.join("hub", JoinType.LEFT);
			if (!StringUtils.isEmpty(hubName)) {
				String cHubName = "%" + hubName.trim() + "%";
				conditions.add(cb.like(hubInfo.get("name"), cHubName));
			}
			if (!StringUtils.isEmpty(hubCode)) {
				String cHubCode = "%" + hubCode.trim() + "%";
				conditions.add(cb.like(hubInfo.get("code"), cHubCode));
			}
		}

		query.where(cb.and(conditions.toArray(new Predicate[0]))).orderBy(cb.desc(root.get("hubberCode")));
		final List<HubAccount> lst = em.createQuery(query).setFirstResult((page) * size).setMaxResults(size)
				.getResultList();

		return this.wrapList(lst);
	}

	private List<HubAccountWrapper> wrapList(List<HubAccount> hubAccountList) {
		List<HubAccountWrapper> retList = new ArrayList<HubAccountWrapper>();
		for (HubAccount hubAcct : hubAccountList) {
			Account acct = accountRepo.findOne(hubAcct.getId());
			HubAccountWrapper wrp = new HubAccountWrapper(acct, hubAcct);
			retList.add(wrp);
		}
		return retList;
	}

	public HubAccountWrapper getHubAccountByUsername(String username) throws UsernameNotFoundException {
		Account account = accountService.findAccountByUsername(username);
		if (account == null)
			throw new UsernameNotFoundException(username);
		HubAccount hubAccount = hubAccountRepo.findOne(account.getId());
		if (hubAccount == null) {
			throw new UsernameNotFoundException(username);
		}
		return new HubAccountWrapper(account, hubAccount);
	}
	
	public Map<String, Object> findHubAccount(Account acct){
		HubAccount hubAccount = hubAccountRepo.findOne(acct.getId());
		return wrapHubAccountInfo(acct, hubAccount);	
	}
	
	private Map<String, Object> wrapHubAccountInfo(
			Account account, 
			HubAccount hubAccount){
		Map<String, Object> ret = new HashMap<String, Object>();
		ret.put(AuthConstant.ACCOUNT, account);
		if (hubAccount != null) {
			ret.put(AuthConstant.HUBBER, hubAccount);
		}
		
		return ret;
	}
}
