package com.ilogic.microservices.auth.service.accountreward;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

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
import org.springframework.stereotype.Service;

import com.google.gson.Gson;
import com.ilogic.microservices.auth.model.Account;
import com.ilogic.microservices.auth.model.accountreward.AccountReward;
import com.ilogic.microservices.auth.model.accountreward.AccountRewardDetail;
import com.ilogic.microservices.auth.model.accountreward.AccountRewardDetailRecord;
import com.ilogic.microservices.auth.model.accountreward.AccountRewardTriggerWrapper;
import com.ilogic.microservices.auth.model.accountreward.RecordStatus;
import com.ilogic.microservices.auth.model.accountreward.RuleType;
import com.ilogic.microservices.auth.model.autoreward.AutoReward;
import com.ilogic.microservices.auth.model.autoreward.AutoRewardRule;
import com.ilogic.microservices.auth.model.autoreward.RewardStatus;
import com.ilogic.microservices.auth.model.order.OrderBooking;
import com.ilogic.microservices.auth.repo.AccountRepo;
import com.ilogic.microservices.auth.repo.accountreward.AccountRewardDetailRecordRepo;
import com.ilogic.microservices.auth.repo.accountreward.AccountRewardDetailRepo;
import com.ilogic.microservices.auth.repo.accountreward.AccountRewardRepo;
import com.ilogic.microservices.auth.repo.autoreward.AutoRewardRuleRepo;
import com.ilogic.microservices.auth.service.AccountService;
import com.ilogic.microservices.auth.service.autoreward.AutoRewardService;

@Service
public class AccountRewardService {
	
	private static Logger logger = LoggerFactory.getLogger(AccountRewardService.class);
	
	@PersistenceContext
	private EntityManager em;
	
	@Autowired
	private AccountRewardRepo accountRewardRepo;
	
	@Autowired
	private AccountRewardDetailRepo accountRewardDetailRepo;
	
	@Autowired
	private AccountRewardDetailRecordRepo accountRewardDetailRecordRepo;
	
	@Autowired
	private AutoRewardService autoRewardService;
	
	@Autowired
	private AccountService accountService;
	
	@Autowired
	private AccountRepo accountRepo;
	
	@Autowired
	private AutoRewardRuleRepo autoRewardRuleRepo;
	
	@Autowired
	private Gson gs;
	
	/**
	 * this function will be called when a new account is created
	 * @param accountId
	 * @param referralCode
	 * @return
	 */
	public void applyReferralAccountReward(Account account, Account referralAccount) {
		try {
			logger.info("B2CPD-1496:: applyReferralAccountReward:: account username {} - referral username {}", 
					account.getUsername(), referralAccount.getUsername());
			if(this.addReferralAccountReward(account, referralAccount)
					&& this.applyAccountReward(account, RuleType.REGISTER_ACCOUNT)) {
				this.triggerAccountReward(account, RuleType.REGISTER_ACCOUNT);
			}
		} catch(Exception ex) {
			logger.error("B2CPD-1496:: applyReferralAccountReward:: error {}", ex.getMessage());
		}
	}
	
	private boolean addAccountReward(Account account) {
		boolean result = false;
		try {
			Long accountId = account.getId();
			String username = account.getUsername();
			
			List<AutoReward> activeAutoRewards = this.autoRewardService.getActiveAutoReward();
			
			logger.info("B2CPD-1496:: addAccountReward:: accountId {} - username {} - activeAutoRewards {}", 
					accountId, username, activeAutoRewards.size());
			
			List<AccountReward> accountRewards = this.accountRewardRepo.findByAccountId(accountId);
			
			for(AutoReward autoReward : activeAutoRewards) {
				Long autoRewardId = autoReward.getId();
				boolean isExisted = false;
				for(AccountReward accountReward: accountRewards) {
					if(accountReward.getAutoReward().getId().longValue() == autoRewardId.longValue()) {
						isExisted = true;
						break;
					}
				}
				if(!isExisted) {
					logger.info("B2CPD-1496:: addAccountReward:: add account reward - accountId {} - username {} - autoRewardId {}", 
							accountId, account.getUsername(), autoRewardId);
					AccountReward accountReward = new AccountReward();
					accountReward.setAccount(account);
					accountReward.setAutoReward(autoReward);
					accountReward.setStatus(RewardStatus.ACTIVE);
					this.accountRewardRepo.save(accountReward);
				}
			}
			result = true;
		} catch(Exception ex) {
			result = false;
			logger.error("B2CPD-1496:: addAccountReward:: error {}", ex.getMessage());
		}
		logger.info("B2CPD-1496:: addAccountReward:: result {}", result);
		return result;
	}
	
	private boolean addReferralAccountReward(Account account, Account referral) {
		logger.info("B2CPD-1496:: addReferralAccountReward:: accountId {} - username {} - referralCode {}", 
				account.getId(), account.getUsername(), referral.getReferralCode());
		boolean result = false;
		try {
			account.setReferralAccountId(referral.getId());
			this.accountRepo.save(account);
			result = true;
		} catch(Exception ex) {
			result = false;
			logger.error("B2CPD-1496:: addReferralAccountReward:: error {}", ex.getMessage());
		}
		logger.error("B2CPD-1496:: addReferralAccountReward:: result {}", result);
		return result;
	}
	
	public boolean applyAccountReward(Account account, RuleType rule) {
		return this.applyAccountReward(account, rule, null);
	}
	
	/**
	 * this function will be called when customer created an order
	 * @param accountId
	 * @param rule
	 * @param orderId
	 * @return
	 */
	public boolean applyAccountReward(Account account, RuleType rule, Long orderId) {
		boolean result = false;
		try {
			Long accountId = account.getId();
			String username = account.getUsername();
			logger.info("B2CPD-1496:: applyAccountReward:: accountId {} - username {} - type {} - orderId {}", 
					accountId, username, rule, orderId);
			
			this.addAccountReward(account);
			
			List<AccountReward> accountRewards = this.accountRewardRepo.findByAccountIdAndStatus(accountId, RewardStatus.ACTIVE);
			logger.info("B2CPD-1496:: applyAccountReward:: ACTIVE account rewards size {}", accountRewards.size());
			
			for(AccountReward accountReward : accountRewards) {
				AutoReward autoReward = accountReward.getAutoReward();
				AutoRewardRule autoRewardRule = this.autoRewardRuleRepo.findByAutoRewardIdAndType(autoReward.getId(), rule);
				
				if(autoReward.getStatus() == RewardStatus.ACTIVE 
						&& autoRewardRule.getStatus() == RewardStatus.ACTIVE) {
					
					List<String> validAccounts = autoRewardRule.getValidAccounts();
					if(validAccounts != null && !validAccounts.isEmpty() && !validAccounts.contains(username)) {
						logger.info("B2CPD-1496:: rule {} is not applied for account {} - validAccounts {}", rule, username, validAccounts);
						continue;
					}
					
					Long accountRewardId = accountReward.getId();
					AccountRewardDetail accountRewardDetail = this.accountRewardDetailRepo.findByAccountRewardIdAndType(
							accountRewardId, rule);
					if(accountRewardDetail == null) {
						logger.info("B2CPD-1496:: applyAccountReward:: add account reward detail - accountId {} - username {} - type {}", 
								accountId, account.getUsername(), rule);
						
						accountRewardDetail = new AccountRewardDetail();
						accountRewardDetail.setAccountReward(accountReward);
						accountRewardDetail.setType(rule);
						
						accountReward.getAccountRewardDetails().add(accountRewardDetail);
					} else {
						logger.info("B2CPD-1496:: applyAccountReward:: reward detail is existed - rewardId {} - rule {}",
								accountRewardId, rule);
					}
					
					if(rule == RuleType.REGISTER_ACCOUNT) {
						Long referralId = account.getReferralAccountId();
						if(referralId != null) {
							AccountRewardDetailRecord record = this.accountRewardDetailRecordRepo.findByAccountId(accountId);
							if(record == null) {
								record = new AccountRewardDetailRecord();
								record.setAccountRewardDetail(accountRewardDetail);
								record.setAutoRewardRuleId(autoRewardRule.getId());
								
								record.setAccountId(accountId);
								record.setReferralId(referralId);
								record.setStatus(RecordStatus.ACTIVE);
								
								accountRewardDetail.getAccountRewardDetailRecords().add(record);
								
								logger.info("B2CPD-1496:: applyAccountReward:: add reward detail record - rule {} - accountId {} - referralId {} - status {}", 
										rule, record.getAccountId(), record.getReferralId(), record.getStatus());
								this.accountRewardRepo.save(accountReward);
							} else {
								logger.warn("B2CPD-1496:: accountId {} has been applied", accountId);
							}
						} else {
							logger.warn("B2CPD-1496:: applyAccountReward:: referralId cannot be null", referralId);
						}
					} else if(rule == RuleType.COMPLETE_FIRST_ORDER || rule == RuleType.COMPLETE_N_ORDER) {
						AccountRewardDetailRecord record = this.accountRewardDetailRecordRepo.findByOrderId(orderId);
						
						if(record == null) {
							record = new AccountRewardDetailRecord();
							record.setAccountRewardDetail(accountRewardDetail);
							record.setAutoRewardRuleId(autoRewardRule.getId());
							
							record.setOrderId(orderId);
							record.setStatus(RecordStatus.NOT_ACTIVE);
							
							accountRewardDetail.getAccountRewardDetailRecords().add(record);
							
							logger.info("B2CPD-1496:: applyAccountReward:: add reward detail record - rule {} - orderId {} - status {}", 
									rule, record.getOrderId(), record.getStatus());
							this.accountRewardRepo.save(accountReward);
						} else {
							logger.warn("B2CPD-1496:: orderId {} has been applied", orderId);
						}
					} else {
						logger.warn("B2CPD-1496:: applyAccountReward:: rule {} is not supported", rule);
					}
				}
			}
			result = true;
		} catch(Exception ex) {
			result = false;
			logger.error("B2CPD-1496:: applyAccountReward:: 5. error {}", ex.getMessage());
		}
		logger.error("B2CPD-1496:: applyAccountReward:: 6. result {}", result);
		return result;
	}
	
	/**
	 * this function will be called when order is completed
	 * @param accountId
	 * @param type
	 * @param orderId
	 * @return
	 */
	public boolean activateAccountReward(Long orderId) {
		logger.info("B2CPD-1496:: activateAccountReward:: orderId {}", orderId);
		boolean result = false;
		try {
			AccountRewardDetailRecord record = this.accountRewardDetailRecordRepo.findByOrderId(orderId);
			if(record == null) {
				logger.warn("B2CPD-1496:: activateAccountReward:: reward detail record not found - orderId {}", orderId);
			}
			
			record.setStatus(RecordStatus.ACTIVE);
			record = this.accountRewardDetailRecordRepo.save(record);
			if(record != null) {
				result = true;
			} else {
				logger.warn("B2CPD-1496:: activateAccountReward:: something went wrong");
			}
		} catch(Exception ex) {
			result = false;
			logger.error("B2CPD-1496:: activateAccountReward:: error {}", ex.getMessage());
		}
		logger.error("B2CPD-1496:: activateAccountReward:: result {}", result);
		return result;
	}
	
	private List<AccountRewardDetail> getActiveAccountRewardDetails(Long accountId, RuleType type) {
		logger.info("getActiveAccountRewardDetails - accountId {} - type {}", accountId, type);
		Account account = this.accountRepo.findOne(accountId);
		if(account == null) {
			logger.warn("getActiveAccountRewardDetails - account not found - accountId {}", accountId);
			return null;
		}
		
		CriteriaBuilder cb = em.getCriteriaBuilder();
		CriteriaQuery<AccountRewardDetail> query = cb.createQuery(AccountRewardDetail.class);
		
		Root<AccountRewardDetail> root = query.from(AccountRewardDetail.class);
		
		final Join<AccountRewardDetail, AccountReward> accountReward = root.join("accountReward");
		
		List<Predicate> conditions = new ArrayList<Predicate>();
		conditions.add(cb.equal(accountReward.get("account"), account));
		conditions.add(cb.equal(accountReward.get("status"), RewardStatus.ACTIVE));
		
		conditions.add(cb.equal(root.get("type"), type));
		
		query.where(cb.and(conditions.toArray(new Predicate[0]))).orderBy(cb.desc(root.get("id")));
		List<AccountRewardDetail> result = em.createQuery(query).getResultList();
		return result;
	}
	
	public void triggerAccountReward(Long accountId, RuleType type) {
		logger.info("B2CPD-1496:: triggerAccountReward:: accountId {} - type {}", accountId, type);
		try {
			Account account = this.accountRepo.findOne(accountId);
			if(account == null) {
				logger.warn("B2CPD-1496:: triggerAccountReward:: account not found - accountId {}", accountId);
				return ;
			}
			this.triggerAccountReward(account, type);
		} catch(Exception ex) {
			logger.error("B2CPD-1496:: triggerAccountReward:: error {}", ex.getMessage());
		}
	}
	
	public void triggerAccountReward(Account account, RuleType type) {
		try {
			Long accountId = account.getId();
			List<AccountRewardDetail> rewardDetails = this.getActiveAccountRewardDetails(accountId, type);
			logger.info("B2CPD-1496:: triggerAccountReward:: accountId {} - username {} - type {} - rewardDetails size {}", 
					accountId, account.getUsername(), type, rewardDetails.size());
			
			for(AccountRewardDetail detail : rewardDetails) {
				AutoReward autoReward = detail.getAccountReward().getAutoReward();
				
				List<AccountRewardDetailRecord> records = detail.getAccountRewardDetailRecords();
				for(AccountRewardDetailRecord record : records) {
					Long recordId = record.getId();
					Long orderId = record.getOrderId();
					RecordStatus status = record.getStatus();
					try {
						// only trigger record with status is ACTIVE
						if(status == RecordStatus.ACTIVE) {
							AccountRewardTriggerWrapper wrapper = new AccountRewardTriggerWrapper();
							wrapper.setDetail(detail);
							wrapper.setRecord(record);
							wrapper.setAutoReward(autoReward);
							
							logger.info("B2CPD-1496:: triggerAccountReward:: trigger record - id {} - orderId {} - accountId {} - referralId {} - status {}", 
									record.getId(), record.getOrderId(), record.getAccountId(), record.getReferralId(), record.getStatus());
							
							this.autoRewardService.triggerAutoReward(account, wrapper);
						} else {
							logger.info("B2CPD-1496:: triggerAccountReward:: skip record - id {} - orderId {} - accountId {} - referralId {} - status {}", 
									record.getId(), record.getOrderId(), record.getAccountId(), record.getReferralId(), record.getStatus());
						}
					} catch(Exception ex) {
						logger.error("B2CPD-1496:: triggerAccountReward:: recordId {} - orderId {} - status {} - error {}", 
								recordId, orderId, status, ex.getMessage());
					}
				}
			}
		} catch(Exception ex) {
			logger.error("B2CPD-1496:: triggerAccountReward:: error {}", ex.getMessage());
		}
	}
	
	public List<AccountReward> filterAccountRewards(int page, int size) {
		logger.info("filterAccountRewards - page {} - size {}", page, size);
		
		CriteriaBuilder cb = em.getCriteriaBuilder();
		CriteriaQuery<AccountReward> query = cb.createQuery(AccountReward.class);
		Root<AccountReward> root = query.from(AccountReward.class);
		
		List<Predicate> conditions = new ArrayList<Predicate>();
		query.where(cb.and(conditions.toArray(new Predicate[0]))).orderBy(cb.asc(root.get("id")));
		List<AccountReward> result = em.createQuery(query).setFirstResult((page) * size).setMaxResults(size)
				.getResultList();
		return result;
	}
	
	public void onCreateOrder(Long orderId) {
		try {
			Account account = this.accountService.findMe();
			boolean completeFirstOrder = account.isCompleteFirstOrder();
			RuleType rule = null;
			if(!completeFirstOrder) {
				rule = RuleType.COMPLETE_FIRST_ORDER;
			} else {
				rule = RuleType.COMPLETE_N_ORDER;
			}
			
			logger.info("B2CPD-1496:: onCreateOrder:: accountId {} - username {} - rule {} - orderId {}", 
					account.getId(), account.getUsername(), rule, orderId);
			this.applyAccountReward(account, rule, orderId);
		} catch(Exception ex) {
			logger.error("B2CPD-1496:: onCreateOrder:: applyAccountReward:: error {}", ex.getMessage());
		}
	}
	
	public void onCompleteOrder(OrderBooking ord) {
		try {
			// trigger auto reward when order is delivered
			String username = ord.getCreatedBy();
			logger.info("B2CPD-1496:: onCompleteOrder:: trigger reward - username {}", username);
			Optional<Account> maker = accountRepo.findByUsername(ord.getCreatedBy());
			if(maker.isPresent()) {
				Account account = maker.get();
				this.activateAccountReward(ord.getId());
				boolean completeFirstOrder = account.isCompleteFirstOrder();
				if(!completeFirstOrder) {
					RuleType rule = RuleType.COMPLETE_FIRST_ORDER;
					logger.warn("B2CPD-1496:: onCompleteOrder:: trigger reward:: accountId {} - username {} - rule {}", 
							account.getId(), account.getUsername(), rule);
					this.triggerAccountReward(account, rule);
					
					// update complete first order flag
					account.setCompleteFirstOrder(true);
					this.accountRepo.save(account);
				} else {
					RuleType rule = RuleType.COMPLETE_N_ORDER;
					logger.warn("B2CPD-1496:: onCompleteOrder:: trigger reward:: accountId {} - username {} - rule {}", 
							account.getId(), account.getUsername(), rule);
					this.triggerAccountReward(account, rule);
				}
			} else {
				logger.warn("B2CPD-1496:: onCompleteOrder:: trigger reward:: not found account - username {} ", username);
			}
		} catch(Exception ex) {
			logger.error("B2CPD-1496:: onCompleteOrder:: trigger reward - error {} ", ex.getMessage());
		}
	}
}