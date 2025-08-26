package com.ilogic.microservices.auth.api;

import java.util.ArrayList;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

import com.google.gson.Gson;
import com.ilogic.microservices.ResponseWrapper;
import com.ilogic.microservices.auth.model.accountreward.AccountReward;
import com.ilogic.microservices.auth.model.accountreward.AccountRewardDetail;
import com.ilogic.microservices.auth.model.accountreward.AccountRewardDetailRecord;
import com.ilogic.microservices.auth.model.accountreward.AccountRewardDetailResult;
import com.ilogic.microservices.auth.model.accountreward.AccountRewardWrapper;
import com.ilogic.microservices.auth.model.accountreward.RuleType;
import com.ilogic.microservices.auth.repo.AccountRepo;
import com.ilogic.microservices.auth.repo.accountreward.AccountRewardDetailApplyRepo;
import com.ilogic.microservices.auth.repo.accountreward.AccountRewardDetailRecordRepo;
import com.ilogic.microservices.auth.repo.accountreward.AccountRewardDetailRepo;
import com.ilogic.microservices.auth.repo.accountreward.AccountRewardDetailResultRepo;
import com.ilogic.microservices.auth.repo.accountreward.AccountRewardRepo;
import com.ilogic.microservices.auth.service.AccountService;
import com.ilogic.microservices.auth.service.accountreward.AccountRewardService;

@RestController
public class AccountRewardApi {

	private static Logger logger = LoggerFactory.getLogger(AccountRewardApi.class);
	
	@Autowired
	private AccountRewardRepo accountRewardRepo;
	
	@Autowired
	private AccountRewardDetailRepo accountRewardDetailRepo;
	
	@Autowired
	private AccountRewardDetailRecordRepo accountRewardDetailRecordRepo;
	
	@Autowired
	private AccountRewardDetailApplyRepo accountRewardDetailApplyRepo;
	
	@Autowired
	private AccountRewardDetailResultRepo accountRewardDetailResultRepo;
	
	@Autowired
	private AccountRewardService accountRewardService;
	
	@Autowired
	private AccountService accountService;
	
	@Autowired
	private AccountRepo accountRepo;
	
	@Autowired
	private Gson gs;
	
	@GetMapping("/account-rewards/filter")
	public @ResponseBody ResponseWrapper filterAccountRewards(
			@RequestParam(defaultValue = "0") int page, 
			@RequestParam(defaultValue = "50") int size) {
		logger.info("filterAccountRewards:: page {} - size {}", page, size);
		ResponseWrapper resp = new ResponseWrapper(true);
		List<AccountReward> referralAccounts = this.accountRewardService.filterAccountRewards(page, size);
		resp.setData(referralAccounts);
		return resp;
	}
	
	@PostMapping("/account-rewards/apply-referral")
	public @ResponseBody boolean addReferralAccount(
			@RequestParam(required = false) Long accountId,
			@RequestParam(required = false) String referralCode) {
		logger.info("addReferralAccount:: accountId {} - referralCode {}", accountId, referralCode);
		this.accountRewardService.applyReferralAccountReward(this.accountRepo.findOne(accountId), 
				this.accountRepo.findByReferralCode(referralCode));
		return true;
	}
	
	@PostMapping("/account-rewards/complete-order")
	public @ResponseBody boolean completeOrder(
			@RequestParam(required = false) Long accountId,
			@RequestParam(required = false) Long orderId) {
		logger.info("completeOrder:: accountId {} - orderID {}", accountId, orderId);
		this.applyReward(accountId, RuleType.COMPLETE_N_ORDER, orderId);
		this.activateReward(orderId);
		this.triggerReward(accountId, RuleType.COMPLETE_N_ORDER);
		return true;
	}
	
	@PostMapping("/account-rewards/apply-reward")
	public @ResponseBody boolean applyReward(
			@RequestParam(required = false) Long accountId,
			@RequestParam(required = false) RuleType type,
			@RequestParam(required = false) Long orderId) {
		logger.info("applyReward:: accountId {} - type {} - orderId {}", accountId, type, orderId);
		return this.accountRewardService.applyAccountReward(this.accountRepo.findOne(accountId), type, orderId);
	}
	
	@PostMapping("/account-rewards/activate-reward")
	public @ResponseBody boolean activateReward(
			@RequestParam(required = false) Long orderId) {
		logger.info("activateReward:: orderId {}", orderId);
		return this.accountRewardService.activateAccountReward(orderId);
	}
	
	@PostMapping("/account-rewards/trigger-reward")
	public @ResponseBody boolean triggerReward(
			@RequestParam(required = false) Long accountId,
			@RequestParam(required = false) RuleType type) {
		logger.info("triggerReward:: accountId {} - type {}", accountId, type);
		this.accountRewardService.triggerAccountReward(accountId, type);
		return true;
	}
	
	// debug code begin
	@PostMapping("/account-rewards")
	public @ResponseBody Boolean addAccountReward(@RequestBody AccountRewardWrapper accountRewardWrapper) {
		logger.info("addAccountReward:: accountRewardWrapper {}", this.gs.toJson(accountRewardWrapper));
		try {
			AccountReward accountReward = accountRewardWrapper.getAccountReward();
			List<AccountRewardDetail> accountRewardDetails = new ArrayList<AccountRewardDetail>();
			accountReward.setAccountRewardDetails(accountRewardDetails);
			
			AccountRewardDetail detail = accountRewardWrapper.getDetail();
			accountRewardDetails.add(detail);
			detail.setAccountReward(accountReward);
			
			accountReward = this.accountRewardRepo.save(accountReward);
			detail = accountReward.getAccountRewardDetails().get(0);
			
			// add record
			AccountRewardDetailRecord record = accountRewardWrapper.getRecord();
			if(record != null) {
				detail.getAccountRewardDetailRecords().add(record);
				record.setAccountRewardDetail(detail);
			}
			
			// add result
			AccountRewardDetailResult result = accountRewardWrapper.getResult();
			if(result != null) {
				detail.getAccountRewardDetailResults().add(result);
				result.setAccountRewardDetail(detail);
			}
			
			this.accountRewardDetailRepo.save(detail);
		} catch(Exception ex) {
			logger.error("addAccountReward:: error {}", ex.getMessage());
			return false;
		}
		return true;
	}
	
	@PostMapping("/account-rewards/remove-all")
	public @ResponseBody void removeAllAccountReward() {
		logger.info("removeAllAccountReward");
		this.accountRewardDetailResultRepo.deleteAll();
		this.accountRewardDetailApplyRepo.deleteAll();
		this.accountRewardDetailRecordRepo.deleteAll();
		
		this.accountRewardDetailRepo.deleteAll();
		this.accountRewardRepo.deleteAll();
	}
	// debug code end
}