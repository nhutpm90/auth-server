package com.ilogic.microservices.auth.api;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

import com.google.gson.Gson;
import com.ilogic.microservices.ResponseWrapper;
import com.ilogic.microservices.auth.model.autoreward.AutoReward;
import com.ilogic.microservices.auth.model.autoreward.AutoRewardCondition;
import com.ilogic.microservices.auth.model.autoreward.AutoRewardMarketing;
import com.ilogic.microservices.auth.model.autoreward.AutoRewardNotification;
import com.ilogic.microservices.auth.model.autoreward.AutoRewardResult;
import com.ilogic.microservices.auth.model.autoreward.AutoRewardRule;
import com.ilogic.microservices.auth.model.autoreward.AutoRewardRuleWrapper;
import com.ilogic.microservices.auth.model.autoreward.AutoRewardWrapper;
import com.ilogic.microservices.auth.model.autoreward.RewardStatus;
import com.ilogic.microservices.auth.repo.autoreward.AutoRewardConditionRepo;
import com.ilogic.microservices.auth.repo.autoreward.AutoRewardMarketingRepo;
import com.ilogic.microservices.auth.repo.autoreward.AutoRewardNotificationRepo;
import com.ilogic.microservices.auth.repo.autoreward.AutoRewardRepo;
import com.ilogic.microservices.auth.repo.autoreward.AutoRewardResultRepo;
import com.ilogic.microservices.auth.repo.autoreward.AutoRewardRuleRepo;
import com.ilogic.microservices.auth.service.autoreward.AutoRewardService;

@RestController
public class AutoRewardApi {

	private static Logger logger = LoggerFactory.getLogger(AutoRewardApi.class);

	@Autowired
	private AutoRewardRepo autoRewardRepo;

	@Autowired
	private AutoRewardRuleRepo autoRewardRuleRepo;

	@Autowired
	private AutoRewardConditionRepo autoRewardConditionRepo;

	@Autowired
	private AutoRewardResultRepo autoRewardResultRepo;

	@Autowired
	private AutoRewardMarketingRepo autoRewardMarketingRepo;
	
	@Autowired
	private AutoRewardNotificationRepo autoRewardNotificationRepo;

	@Autowired
	private AutoRewardService autoRewardService;

	@Autowired
	private Gson gs;

	@GetMapping("/auto-rewards/filter")
	public @ResponseBody ResponseWrapper filterAutoRewards(@RequestParam(required = false) RewardStatus status,
			@RequestParam(required = false) @DateTimeFormat(pattern = "dd-MM-yyyy") Date from,
			@RequestParam(required = false) @DateTimeFormat(pattern = "dd-MM-yyyy") Date to,
			@RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "50") int size) {
		logger.info("filterAutoRewards:: status {} - from {} - to {} - page {} - size {}", status, from, to, page,
				size);
		ResponseWrapper resp = new ResponseWrapper(true);
		List<AutoReward> autoRewards = this.autoRewardService.filterAutoRewards(status, from, to, page, size);
		resp.setData(autoRewards);
		return resp;
	}

	// debug code begin
	@PostMapping("/auto-rewards")
	public @ResponseBody Boolean addAutoReward(@RequestBody AutoRewardWrapper autoRewardWrapper) {
		logger.info("addAutoReward:: autoReward {}", this.gs.toJson(autoRewardWrapper));
		try {
			AutoReward autoReward = autoRewardWrapper.getAutoReward();
			List<AutoRewardRule> autoRewardRules = new ArrayList<AutoRewardRule>();
			autoReward.setAutoRewardRules(autoRewardRules);

			List<AutoRewardRuleWrapper> rulesWrapper = autoRewardWrapper.getRulesWrapper();
			for (AutoRewardRuleWrapper ruleWrapper : rulesWrapper) {
				AutoRewardRule rule = ruleWrapper.getRule();
				autoRewardRules.add(rule);
				rule.setAutoReward(autoReward);
			}
			autoReward = this.autoRewardRepo.save(autoReward);
			autoRewardRules = autoReward.getAutoRewardRules();

			for (int i = 0; i < rulesWrapper.size(); i++) {
				AutoRewardRuleWrapper ruleWrapper = rulesWrapper.get(i);
				AutoRewardRule rule = autoReward.getAutoRewardRules().get(i);

				// add conditions
				List<AutoRewardCondition> conditions = ruleWrapper.getConditions();
				if (conditions != null && !conditions.isEmpty()) {
					for (AutoRewardCondition condition : conditions) {
						rule.getAutoRewardConditions().add(condition);
						condition.setAutoRewardRule(rule);
					}
				}

				// add results
				List<AutoRewardResult> results = ruleWrapper.getResults();
				if (results != null && !results.isEmpty()) {
					for (AutoRewardResult result : results) {
						rule.getAutoRewardResults().add(result);
						result.setAutoRewardRule(rule);

						// add notifications
						List<AutoRewardNotification> notifications = result.getAutoRewardNotifications();
						for (AutoRewardNotification notification : notifications) {
							notification.setAutoRewardResult(result);
						}
						
						// add marketings
						List<AutoRewardMarketing> marketings = result.getAutoRewardMarketings();
						for (AutoRewardMarketing marketing : marketings) {
							marketing.setAutoRewardResult(result);
						}
					}
				}

				this.autoRewardRuleRepo.save(rule);
			}
		} catch (Exception ex) {
			logger.error("addAutoReward:: error {}", ex.getMessage());
			return false;
		}
		return true;
	}

	@PostMapping("/auto-rewards/remove-all")
	public @ResponseBody void removeAllAutoReward() {
		logger.info("removeAllAutoReward");
		this.autoRewardMarketingRepo.deleteAll();
		this.autoRewardNotificationRepo.deleteAll();
		this.autoRewardConditionRepo.deleteAll();
		this.autoRewardResultRepo.deleteAll();

		this.autoRewardRuleRepo.deleteAll();
		this.autoRewardRepo.deleteAll();
	}
	// debug code end
}