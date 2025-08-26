package com.ilogic.microservices.auth.service.payment;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import javax.persistence.criteria.CriteriaBuilder;
import javax.persistence.criteria.CriteriaQuery;
import javax.persistence.criteria.Predicate;
import javax.persistence.criteria.Root;
import javax.transaction.Transactional;

import org.apache.commons.lang.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.ilogic.microservices.auth.model.Account;
import com.ilogic.microservices.auth.model.payment.Bank;
import com.ilogic.microservices.auth.model.payment.BankAccount;
import com.ilogic.microservices.auth.model.payment.BankType;
import com.ilogic.microservices.auth.model.wrapper.BankAccountWrapper;
import com.ilogic.microservices.auth.repo.payment.BankAccountRepo;
import com.ilogic.microservices.auth.repo.payment.BankRepo;
import com.ilogic.microservices.auth.service.AccountService;

@Service
public class BankService {
	private static Logger logger = LoggerFactory.getLogger(BankService.class);

	@Autowired
	private BankAccountRepo bankInfoRepo;
	
	@Autowired
	private BankRepo bankRepo;
	
	@Autowired
	private AccountService accountService;
	
	@PersistenceContext
	private EntityManager em;
	
	public List<BankType> getBankType(){
		return Arrays.asList(BankType.values());
	}
	
	public List<Bank> filterBankList(BankType bankType, String name, 
			int page, int size){
		final CriteriaBuilder cb = em.getCriteriaBuilder();
		final CriteriaQuery<Bank> query = cb.createQuery(Bank.class);
		
		final Root<Bank> root = query.from(Bank.class);		
		List<Predicate> conditions = new ArrayList<Predicate>();

		if (!StringUtils.isEmpty(name)) {
			String cName = "%" + name.trim()+"%";
			conditions.add(cb.or(cb.like(root.get("name"), cName),
					             cb.like(root.get("code"), cName)));
		}
		if (bankType != null) {
			conditions.add(cb.equal(root.get("bankType"), bankType));
		}
		
		query.select(root);
		query.where(cb.and(conditions.toArray(new Predicate[0]))).orderBy(cb.asc(root.get("code")));
		
		if (size > 0) {
			final List<Bank> bankList = em.createQuery(query).setFirstResult((page) * size)
					.setMaxResults(size).getResultList();
			return bankList;
		} else {
			final List<Bank> bankList = em.createQuery(query).getResultList();
			return bankList;
		}
	}
	
	public Bank addBank(String name, String code, String logo, BankType bankType){
		Bank bank = new Bank();
		bank.setName(name);
		bank.setCode(code);
		bank.setLogo(logo);
		bank.setBankType(bankType);
		
		return bankRepo.save(bank);
	}
	public Bank updateBank(Long id, String name, String code, String logo, BankType bankType){
		Bank bank = bankRepo.findOne(id);
		if (bank == null) {
			return null;
		}
		bank.setName(name);
		bank.setCode(code);
		bank.setLogo(logo);
		bank.setBankType(bankType);
		
		return bankRepo.save(bank);
	}
	
	@Transactional
	public List<BankAccountWrapper> getBankingInfo() {
		Account acct = accountService.findMe();	
		Long defId = acct.getDefaultBankAccount();
		List<BankAccount> retList = acct.getBankingInfo();			
		return retList.stream().map(b -> { 			  
				return new BankAccountWrapper(
						b.getId(),
						b.getBank(),
						b.getBranch(),
						b.getHolderName(),
						b.getAccountNumber(),
						this.getLogo(b.getBank()),
						defId);
			}).collect(Collectors.toList());
	}
	
	private String getLogo(String bankName){
		Bank bk = bankRepo.findByBankName(bankName);
		return bk == null? "" : bk.getLogo();
	}
	
	@Transactional
	public BankAccount defaultBankAccount(Long id) {
		BankAccount bi = bankInfoRepo.findOne(id);
		if (bi == null) {
			return null;
		}
		
		Account acct = accountService.findMe();
		//logger.info("Username {} - default BankAccount ID {}", 
		//		acct.getUsername(), id);
		if (!acct.getBankingInfo().contains(bi)) {
			return null;
		} 
		
		acct.setDefaultBankAccount(id);
		accountService.save(acct);		
		return bi;
	}
	
	public BankAccount addBankAccount(String bank, String branch, String holderName, String accountNumber){
		BankAccount bankingInfo = new BankAccount();
		bankingInfo.setBank(bank);
		bankingInfo.setBranch(branch);
		bankingInfo.setHolderName(holderName);
		bankingInfo.setAccountNumber(accountNumber);		
		bankingInfo = bankInfoRepo.save(bankingInfo);
		
		Account acct = accountService.findMe();
		acct.addBankingInfo(bankingInfo);
		accountService.save(acct);
		return bankingInfo;
	}
	
	public BankAccount removeBankAccount(Long id){
		BankAccount bi = bankInfoRepo.findOne(id);
		if (bi == null) {
			return null;
		}
		bi.setActive(false);
		bi = bankInfoRepo.save(bi);
		
		Account acct = accountService.findMe();
		acct.removeBankingInfo(bi);
		accountService.save(acct);		
		return bi;
	}
	
	public BankAccount updateBankAccount(Long id, String bank, String branch, String holderName, String accountNumber){
		BankAccount bi = bankInfoRepo.findOne(id);
		if (bi == null) {
			return null;
		}
		bi.setBank(bank);
		bi.setBranch(branch);
		bi.setHolderName(holderName);
		bi.setAccountNumber(accountNumber);		
		return bankInfoRepo.save(bi);
	}
}
