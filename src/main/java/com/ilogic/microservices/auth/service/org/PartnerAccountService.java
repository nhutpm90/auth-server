package com.ilogic.microservices.auth.service.org;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import javax.persistence.criteria.CriteriaBuilder;
import javax.persistence.criteria.CriteriaQuery;
import javax.persistence.criteria.Join;
import javax.persistence.criteria.Predicate;
import javax.persistence.criteria.Root;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.RequestParam;

import com.google.gson.Gson;
import com.ilogic.microservices.auth.model.Account;
import com.ilogic.microservices.auth.model.AccountStatus;
import com.ilogic.microservices.auth.model.Role;
import com.ilogic.microservices.auth.model.external.ExternalApiKey;
import com.ilogic.microservices.auth.model.external.ExternalPartnerAccount;
import com.ilogic.microservices.auth.model.org.PartnerAccount;
import com.ilogic.microservices.auth.model.wrapper.BaseAccountWrapper;
import com.ilogic.microservices.auth.repo.AccountRepo;
import com.ilogic.microservices.auth.repo.externalapikey.ExternalApiKeyRepo;
import com.ilogic.microservices.auth.repo.externalapikey.ExternalPartnerAccountRepo;
import com.ilogic.microservices.auth.repo.org.PartnerAccountRepo;
import com.ilogic.microservices.auth.service.AccountService;
import com.ilogic.microservices.auth.service.exception.AccountCreateException;
import com.ilogic.microservices.auth.util.AuthConstant;
import com.ilogic.microservices.auth.util.StringUtil;

@Service
public class PartnerAccountService {
	private static Logger logger = LoggerFactory.getLogger(PartnerAccountService.class);
	
	@PersistenceContext
	private EntityManager em;
	
	@Autowired
	private PartnerAccountRepo partnerAccountRepo;
	
	@Autowired
	private ExternalPartnerAccountRepo externalPartnerAccountRepo;
	
	@Autowired
	private AccountService accountService;
	
	@Autowired
	private AccountRepo accountRepo;
	
	@Autowired
	private PasswordEncoder passwordEncoder;	
	
	@Autowired
	private ExternalApiKeyRepo externalApiKeyRepo;
	
	@Autowired
	private Gson gs;
	
	public List<BaseAccountWrapper> filterAccounts(String serviceId, 
			String keyword, String username, AccountStatus accountStatus, int page, int size){
		logger.info("filterAccounts: serviceId {} - keyword {} - username {} - accountStatus {} - page {] - size {}",
				serviceId, page, size);	
		final CriteriaBuilder cb = em.getCriteriaBuilder();
		final CriteriaQuery<Account> query = cb.createQuery(Account.class);
		final Root<Account> root = query.from(Account.class);
		final Join<Account, PartnerAccount> partnerInfo = root.join("partnerInfo");
		
		List<Predicate> conditions = new ArrayList<Predicate>();		
		conditions.add(cb.equal(partnerInfo.get("serviceId"), serviceId));
		
		if (!StringUtils.isEmpty(username)) {
			conditions.add(cb.equal(root.get("username"), username));
		}
		
		if (!StringUtils.isEmpty(accountStatus)) {
			conditions.add(cb.equal(root.get("accountStatus"), accountStatus));
		}
		
		if (!StringUtils.isEmpty(keyword)){
			keyword = keyword.trim();
			String unaccentText = "%" + StringUtil.unAccent(keyword) + "%";
			String dText = "%" + StringUtil.dAccent(keyword) + "%";
			conditions.add(cb.or(
					cb.like(root.get("username"), unaccentText),
					cb.like(root.get("fullName"), unaccentText),
					cb.like(root.get("phoneNumber"), unaccentText),
					cb.like(root.get("email"), unaccentText),
					cb.like(root.get("username"), dText),
					cb.like(root.get("fullName"), dText),
					cb.like(root.get("phoneNumber"), dText),
					cb.like(root.get("email"), dText)));
		}
		
		query.select(root).distinct(true);
		query.where(cb.and(conditions.toArray(new Predicate[0]))).orderBy(cb.desc(root.get("updated")));
		final List<Account> accList = em.createQuery(query).setFirstResult((page) * size).setMaxResults(size)
				.getResultList();
		
		List<BaseAccountWrapper> ret = accList.stream().map(acct -> new BaseAccountWrapper(acct))
				.collect(Collectors.toList());
		
		for(BaseAccountWrapper accountWrapper : ret) {
			String un = accountWrapper.getUsername();
			ExternalPartnerAccount externalPartnerAccount = this.externalPartnerAccountRepo.findByUsername(un);
			if(externalPartnerAccount != null) {
				accountWrapper.setPartnerRoles(externalPartnerAccount.getRoles());
				accountWrapper.setOverdueHubCodes(externalPartnerAccount.getOverdueHubCodes());
			}
		}
		
		return ret;
	}
	
	public BaseAccountWrapper newPartnerAccount(String serviceId, String partnerName, 
			String fullName, String phoneNumber, String email, String password) 
			throws AccountCreateException {
		Account acct = accountService.registerAccount(phoneNumber, fullName, phoneNumber, email, 
				Role.ROLE_USER, password, true, null);
		BaseAccountWrapper wrp = null;
		if (acct != null) { // New account
			acct = this.addPartnerInfo(acct, serviceId, partnerName);
			if(!acct.containRole(Role.ROLE_PARTNER)) {			
				acct.addRole(Role.ROLE_PARTNER);
				acct.setUpdated(new Date());
				accountRepo.save(acct);
			}
			wrp = new BaseAccountWrapper(acct);
		} else { // Existent account
			wrp = this.addPartnerAccount(serviceId, partnerName, phoneNumber, fullName, email, password);
		}
		accountService.forgotPassword(phoneNumber, email);
		return wrp;
	}
	
	public void addAccount(String serviceId, Account acct){
		this.addPartnerInfo(acct, serviceId, "");
	}
	
	public void removeAccount(String serviceId, Account acct){
		this.removePartnerInfo(acct, serviceId, "");
	}
	
	public BaseAccountWrapper addPartnerAccount(String serviceId, 
			String partnerName, String phoneNumber, String fullName, String email, String password) 
			throws AccountCreateException{
		Account acct = null;
		try {
			acct = accountService.findAccountByUsername(phoneNumber);
			if(!acct.containRole(Role.ROLE_PARTNER)) {			
				acct.addRole(Role.ROLE_PARTNER);
				accountRepo.save(acct);
			}
			if(fullName!=null) {
				acct.setFullName(fullName);
			}
			if(email!=null) {
				acct.setEmail(email);
			}
			if(password!=null) {
				acct.setPassword(passwordEncoder.encode(password));
			}
		} catch (UsernameNotFoundException uex) {
			throw new AccountCreateException(AuthConstant.ERR_USERNAME_NOTFOUND);
		}
		acct = this.addPartnerInfo(acct, serviceId, partnerName);
		return new BaseAccountWrapper(acct);
	}
	
	public BaseAccountWrapper removePartnerAccount(String serviceId, String partnerName, String phoneNumber) 
			throws AccountCreateException{
		Account acct = null;
		try {
			acct = accountService.findAccountByUsername(phoneNumber);
		} catch (UsernameNotFoundException uex) {
			throw new AccountCreateException(AuthConstant.ERR_USERNAME_NOTFOUND);
		}
		acct = this.removePartnerInfo(acct, serviceId, partnerName);
		return new BaseAccountWrapper(acct);
	}
	
	private Account addPartnerInfo(Account acct, String serviceId, String partnerName){
		long count = 0;
		List<PartnerAccount> partnerInfo = acct.getPartnerInfo();
		if (!StringUtils.isEmpty(serviceId)) {
			count = partnerInfo.stream()
						.filter(pi -> serviceId.equals(pi.getServiceId())).count();
			if (count == 0) {			
				PartnerAccount pa = this.getByServiceId(serviceId);
				acct.addPartnerInfo(pa);
			}
		} else if (!StringUtils.isEmpty(partnerName)) {
			count = partnerInfo.stream()
					.filter(pi -> partnerName.equals(pi.getPartnerName())).count();
			if (count == 0) {			
				PartnerAccount pa = this.getByPartnerName(partnerName);
				acct.addPartnerInfo(pa);
			}
	    }		
		
		return accountRepo.save(acct); 
	}
	
	private PartnerAccount getByServiceId(String serviceId) {
		PartnerAccount pa =  partnerAccountRepo.findByServiceId(serviceId);
		if (pa != null) {
			return pa;
		}
		pa = new PartnerAccount();
		pa.setServiceId(serviceId);
		
		ExternalApiKey externalApiKey = this.externalApiKeyRepo.findByServiceId(serviceId);
		if(externalApiKey != null) {
			pa.setPartnerName(externalApiKey.getServiceInfo().getName());
		}
		return partnerAccountRepo.save(pa);		
	}
	
	private PartnerAccount getByPartnerName(String partnerName) {
		PartnerAccount pa =  partnerAccountRepo.findByPartnerName(partnerName);
		if (pa != null) {
			return pa;
		}
		pa = new PartnerAccount();
		pa.setPartnerName(partnerName);
		return partnerAccountRepo.save(pa);		
	}
	
	
	private Account removePartnerInfo(Account acct, String serviceId, String partnerName){
		Optional<PartnerAccount> pa = null;
		List<PartnerAccount> partnerInfo = acct.getPartnerInfo();
		if (!StringUtils.isEmpty(serviceId)) {
			pa = partnerInfo.stream()
						.filter(pi -> serviceId.equals(pi.getServiceId())).findFirst();
		} else if (!StringUtils.isEmpty(partnerName)) {
			pa = partnerInfo.stream()
					.filter(pi -> partnerName.equals(pi.getPartnerName())).findFirst();
	    }
		if (pa.isPresent()){
			acct.removePartnerInfo(pa.get());
		}
		if (acct.getPartnerInfo().size() == 0){ // No associated partner info
			acct.removeRole(Role.ROLE_PARTNER);
		}
		return accountRepo.save(acct); 
	}
	
	public ExternalPartnerAccount addOrUpdatePartnerAccountRoles(String serviceId, String username, List<String> roles,
			String collectOverdueType, List<String> overdueHubCodes) {
		ExternalApiKey externalApiKey = this.externalApiKeyRepo.findByServiceId(serviceId);
		ExternalPartnerAccount externalPartnerAccount = this.externalPartnerAccountRepo.findByUsername(username);
		if(externalPartnerAccount == null) {
			externalPartnerAccount = new ExternalPartnerAccount();
			externalPartnerAccount.setUsername(username);
			externalPartnerAccount.setRoles(new ArrayList<>());
			externalPartnerAccount.setCollectOverdueType(AuthConstant.PARTNER_COLLECT_OVERDUE_TYPE_ALL_HUB);
			externalPartnerAccount.setOverdueHubCodes(new ArrayList<>());
			externalPartnerAccount.setExternalApiKey(externalApiKey);
		}
		
		if(roles != null) {
			List<Role> roleList = externalPartnerAccount.getRoles();
			roleList.clear();
			for(String role: roles) {
				roleList.add(Role.valueOf(role));
			}
		}
		if(collectOverdueType != null) {
			externalPartnerAccount.setCollectOverdueType(collectOverdueType);
		}
		List<String> overHubCodesList = externalPartnerAccount.getOverdueHubCodes();
		if(overdueHubCodes != null) {
			overHubCodesList.clear();
			for(String hubCode: overdueHubCodes) {
				overHubCodesList.add(hubCode);
			}
		}
		logger.info("addOrUpdatePartnerAccountRoles:: username {} - roles {} - collectOverdueType {} - overdueHubCodes {}", 
				username, this.gs.toJson(roles), collectOverdueType, this.gs.toJson(overdueHubCodes));
		return this.externalPartnerAccountRepo.save(externalPartnerAccount);
	}
	
}
