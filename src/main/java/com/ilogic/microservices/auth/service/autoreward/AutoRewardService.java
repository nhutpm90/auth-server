package com.ilogic.microservices.auth.service.autoreward;

import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import javax.persistence.criteria.CriteriaBuilder;
import javax.persistence.criteria.CriteriaQuery;
import javax.persistence.criteria.Predicate;
import javax.persistence.criteria.Root;

import org.apache.commons.lang.RandomStringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.google.gson.Gson;
import com.ilogic.microservices.auth.model.Account;
import com.ilogic.microservices.auth.model.OfferType;
import com.ilogic.microservices.auth.model.accountreward.AccountRewardDetail;
import com.ilogic.microservices.auth.model.accountreward.AccountRewardDetailApply;
import com.ilogic.microservices.auth.model.accountreward.AccountRewardDetailRecord;
import com.ilogic.microservices.auth.model.accountreward.AccountRewardTriggerWrapper;
import com.ilogic.microservices.auth.model.accountreward.RecordStatus;
import com.ilogic.microservices.auth.model.accountreward.RuleType;
import com.ilogic.microservices.auth.model.autoreward.ApplyTo;
import com.ilogic.microservices.auth.model.autoreward.AutoReward;
import com.ilogic.microservices.auth.model.autoreward.AutoRewardCondition;
import com.ilogic.microservices.auth.model.autoreward.AutoRewardMarketing;
import com.ilogic.microservices.auth.model.autoreward.AutoRewardNotification;
import com.ilogic.microservices.auth.model.autoreward.AutoRewardResult;
import com.ilogic.microservices.auth.model.autoreward.AutoRewardRule;
import com.ilogic.microservices.auth.model.autoreward.ConditionType;
import com.ilogic.microservices.auth.model.autoreward.RewardAction;
import com.ilogic.microservices.auth.model.autoreward.RewardMarketingAction;
import com.ilogic.microservices.auth.model.autoreward.RewardStatus;
import com.ilogic.microservices.auth.model.marketing.MarketingNotification;
import com.ilogic.microservices.auth.model.offer.Offer;
import com.ilogic.microservices.auth.model.offer.OfferApplyRangeType;
import com.ilogic.microservices.auth.model.order.OrderBooking;
import com.ilogic.microservices.auth.model.payment.PaymentType;
import com.ilogic.microservices.auth.repo.AccountRepo;
import com.ilogic.microservices.auth.repo.accountreward.AccountRewardDetailApplyRepo;
import com.ilogic.microservices.auth.repo.accountreward.AccountRewardDetailRecordRepo;
import com.ilogic.microservices.auth.repo.autoreward.AutoRewardConditionRepo;
import com.ilogic.microservices.auth.repo.autoreward.AutoRewardMarketingRepo;
import com.ilogic.microservices.auth.repo.autoreward.AutoRewardNotificationRepo;
import com.ilogic.microservices.auth.repo.autoreward.AutoRewardRepo;
import com.ilogic.microservices.auth.repo.autoreward.AutoRewardResultRepo;
import com.ilogic.microservices.auth.repo.autoreward.AutoRewardRuleRepo;
import com.ilogic.microservices.auth.repo.marketing.MarketingNotificationRepo;
import com.ilogic.microservices.auth.repo.order.OrderBookingRepo;
import com.ilogic.microservices.auth.service.KeyService;
import com.ilogic.microservices.auth.service.offer.MarketingService;
import com.ilogic.microservices.auth.service.offer.OfferService;
import com.ilogic.microservices.auth.util.DateUtil;
import com.ilogic.microservices.model.order.OrderType;

@Service
public class AutoRewardService {
	
	private static Logger logger = LoggerFactory.getLogger(AutoRewardService.class);
	
	@PersistenceContext
	private EntityManager em;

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
	private OrderBookingRepo orderBookingRepo;
	
	@Autowired
	private AccountRewardDetailRecordRepo accountRewardDetailRecordRepo;
	
	@Autowired
	private AccountRewardDetailApplyRepo accountRewardDetailApplyRepo;
	
	@Autowired
	private OfferService offerService;
	
	@Autowired
	private MarketingNotificationRepo marketingNotificationRepo;
	
	@Autowired
	private MarketingService marketingService;
	
	@Autowired
	private KeyService keyService;
	
	@Autowired
	private AccountRepo accountRepo;
	
	@Autowired
	private Gson gs;
	
	public List<AutoReward> getActiveAutoReward() {
		// TODO: add condition valid_from and valid_to
		return this.autoRewardRepo.findByStatus(RewardStatus.ACTIVE);
	}
	
	private Integer getTotalApplyCount(Long detailId) {
		List<AccountRewardDetailApply> applies = this.accountRewardDetailApplyRepo.findByAccountRewardDetailId(detailId);
		Integer totalApplyCount = 0;
		for(AccountRewardDetailApply apply : applies) {
			totalApplyCount += apply.getApplyCount();
		}
		return totalApplyCount;
	}
	
	public boolean isConditionApplicable(AutoRewardCondition condition, AccountRewardTriggerWrapper wrapper) {
		boolean isApplicable = true;
		try {
			OrderBooking order = wrapper.getOrder();
			
			OrderType orderType = order.getOrderType();
			List<OrderType> orderTypes = condition.getOrderTypes();
			logger.info("autoReward:: isConditionApplicable:: checking order type {} - valid order types {}", 
					orderType, orderTypes);
			if(orderTypes != null && !orderTypes.isEmpty()) {
				if(!orderTypes.contains(orderType)) {
					logger.info("autoReward:: isConditionApplicable:: order type {} is not applicable - valid order types {}", 
							orderType, orderTypes);
					return false;
				}
			}
			
			PaymentType paymentType = order.getPaymentType();
			List<PaymentType> paymentTypes = condition.getPaymentTypes();
			logger.info("autoReward:: isConditionApplicable:: checking payment type {} - valid payment types {}", 
					paymentType, paymentTypes);
			if(paymentTypes != null && !paymentTypes.isEmpty()) {
				if(!paymentTypes.contains(paymentType)) {
					logger.info("autoReward:: isConditionApplicable:: 2. payment type {} is not applicable - valid payment types {}", 
							paymentType, paymentTypes);
					return false;
				}
			}
			
			Long totalFee = order.getTotalFee();
			Long minOrderTotalFee = condition.getMinOrderTotalFee();
			logger.info("autoReward:: isConditionApplicable:: checking total fee {} - min order total fee {}", 
					totalFee, minOrderTotalFee);
			if(minOrderTotalFee != null) {				
				if(totalFee < minOrderTotalFee) {
					logger.info("autoReward:: isConditionApplicable:: 3. total fee {} is not applicable - min order total fee {}", 
							totalFee, minOrderTotalFee);
					return false;
				}
			}
			
			AccountRewardDetail detail = wrapper.getDetail();
			List<AccountRewardDetailApply> applies = this.accountRewardDetailApplyRepo.findByAccountRewardDetailId(detail.getId());
			
			Integer totalApplyCount = 0;
			Map<OrderType, Integer> orderTypesCount = new HashMap<>();
			for(AccountRewardDetailApply apply : applies) {
				orderTypesCount.put(apply.getOrderType(), apply.getApplyCount());
				totalApplyCount += apply.getApplyCount();
			}
			wrapper.setOrderTypesCount(orderTypesCount);

			Integer maxApplyCount = condition.getMaxApplyCount();
			logger.info("autoReward:: isConditionApplicable:: checking max apply count {} - orderTypesCount {}", 
					maxApplyCount, this.gs.toJson(orderTypesCount));
			
			if(maxApplyCount != null) {
				if(orderTypes != null && !orderTypes.isEmpty()) {
					totalApplyCount = 0;
					for(OrderType ordType : orderTypes) {
						Integer count = 0;
						if(orderTypesCount.containsKey(ordType)) {
							count = orderTypesCount.get(ordType);
						}
						totalApplyCount += count;
					}
				}
				
				if(totalApplyCount >= maxApplyCount) {
					logger.info("autoReward:: isConditionApplicable:: totalApplyCount {} is not applicable - max apply count {}", 
							totalApplyCount, maxApplyCount);
					return false;
				}
			}
		} catch(Exception ex) {
			logger.error("autoReward:: isConditionApplicable:: error {}", ex.getMessage());
			isApplicable = false;
		}
		return isApplicable;
	}
	
	
	public void triggerAutoReward(Account account, AccountRewardTriggerWrapper wrapper) {
		try {
			AccountRewardDetail detail = wrapper.getDetail();
			AccountRewardDetailRecord record = wrapper.getRecord();
			Long autoRewardRuleId = record.getAutoRewardRuleId();
			AutoRewardRule autoRewardRule = this.autoRewardRuleRepo.findOne(autoRewardRuleId);
			RuleType rule = autoRewardRule.getType();
			
			Long orderId = record.getOrderId();
			logger.info("B2CPD-1496:: triggerAutoReward:: autoRewardRuleId {} - rule {} - accountId {} - username {} - orderId {} - referralId {}", 
					autoRewardRuleId, autoRewardRule.getType(), account.getId(), account.getUsername(), orderId);
			
			Boolean isAllConditionValid = null; 
			if(rule == RuleType.REGISTER_ACCOUNT) {
				Long referralId = record.getReferralId();
				AccountRewardDetailApply apply = this.accountRewardDetailApplyRepo.findByAccountRewardDetailIdAndReferralId(
						detail.getId(), referralId);
				
				if(apply == null) {
					apply = new AccountRewardDetailApply();
					apply.setAccountRewardDetail(detail);
					apply.setReferralId(referralId);
					apply.getAccounts().add(account.getId());
					apply.setApplyCount(1);
					// save apply
					apply = this.accountRewardDetailApplyRepo.save(apply);
	                logger.info("B2CPD-1496:: triggerAutoReward:: save detail_apply id {} - referralId {}", 
	                        apply.getId(), referralId);
					
					record.setStatus(RecordStatus.APPLIED);
					logger.info("B2CPD-1496:: triggerAutoReward:: save detail_record id {}, status {}", 
							record.getId(), record.getStatus());
					// save record
					this.accountRewardDetailRecordRepo.save(record);
					
					// trigger result
					this.triggerAutoRewardResult(account, autoRewardRule, null);
				} else {
					logger.warn("B2CPD-1496:: triggerAutoReward:: account {} - username {} - referralId {} has been applied", 
							account.getId(), account.getUsername(), referralId);
				}
			} else {
				Boolean orCondition = null;
				Boolean andCondition = null;
				
				OrderBooking order = orderBookingRepo.findOne(orderId);
				wrapper.setOrder(order);
				
				List<AutoRewardCondition> conditions = autoRewardRule.getAutoRewardConditions();
				if(conditions != null && !conditions.isEmpty() && orderId != null) {
					for(AutoRewardCondition condition : conditions) {
						boolean isConditionValid = this.isConditionApplicable(condition, wrapper);
						logger.info("B2CPD-1496:: triggerAutoReward:: isConditionValid {}", isConditionValid);
						
						ConditionType conditionType = condition.getType();
						if(conditionType == ConditionType.OR) {
							if(orCondition == null) {
								orCondition = isConditionValid;
							} else {
								orCondition = isConditionValid || orCondition;
							}
						} else if(conditionType == ConditionType.AND) {
							if(andCondition == null) {
								andCondition = isConditionValid;
							} else {
								andCondition = andCondition && isConditionValid;
							}
						}
						logger.info("B2CPD-1496:: triggerAutoReward:: orCondition {}, andCondition {}", 
								orCondition, andCondition);
					}
				}
				
				logger.info("B2CPD-1496:: triggerAutoReward:: result:: orCondition {}, andCondition {}", 
						orCondition, andCondition);
				
				if(orCondition == null && andCondition == null) {
					isAllConditionValid = true;
				} else {
					if(orCondition != null) {
						isAllConditionValid = orCondition;
					}
					if(andCondition != null) {
						if(isAllConditionValid != null) {
							isAllConditionValid = orCondition && andCondition;
						} else {
							isAllConditionValid = andCondition;
						}
					}
				}
				
				logger.info("B2CPD-1496:: triggerAutoReward:: isAllConditionValid {}", isAllConditionValid);
				if(isAllConditionValid != null && isAllConditionValid) {
					OrderType orderType = order.getOrderType();
					AccountRewardDetailApply apply = this.accountRewardDetailApplyRepo.findByAccountRewardDetailIdAndOrderType(
							detail.getId(), orderType);
					logger.info("B2CPD-1496:: triggerAutoReward:: find apply detailId {} - orderType {}", 
							detail.getId(), orderType);
					
					Integer applyCount = 1;
					if(apply == null) {
						apply = new AccountRewardDetailApply();
						apply.setAccountRewardDetail(detail);
						apply.setOrderType(orderType);
						logger.info("B2CPD-1496:: triggerAutoReward:: add new detail_apply");
					} else {
						Map<OrderType, Integer> orderTypesCount = wrapper.getOrderTypesCount();
						if(orderTypesCount.containsKey(orderType)) {
							applyCount = orderTypesCount.get(orderType) + 1;
						}
						logger.info("B2CPD-1496:: triggerAutoReward:: update detail_apply orderTypesCount {}", 
								this.gs.toJson(orderTypesCount));
					}
					apply.getOrders().add(orderId);
					apply.setApplyCount(applyCount);
					
					logger.info("B2CPD-1496:: triggerAutoReward:: save detail_apply id {} - orderType {} - applyCount {}", 
							apply.getId(), orderType, applyCount);
					// save apply
					apply = this.accountRewardDetailApplyRepo.save(apply);

					record.setStatus(RecordStatus.APPLIED);
					logger.info("B2CPD-1496:: triggerAutoReward:: save detail_record id {}, status {}", 
							record.getId(), record.getStatus());
					// save record
					this.accountRewardDetailRecordRepo.save(record);
					
					Integer totalApplyCount = this.getTotalApplyCount(detail.getId());
					// trigger result
					this.triggerAutoRewardResult(account, autoRewardRule, totalApplyCount);
				} else {
					record.setStatus(RecordStatus.NOT_APPLICABLE);
					logger.info("B2CPD-1496:: triggerAutoReward:: save account_reward_detail_record id {}, status {}", 
							record.getId(), record.getStatus());
					// save record
					this.accountRewardDetailRecordRepo.save(record);
				}
			}
		} catch(Exception ex) {
			logger.info("B2CPD-1496:: triggerAutoReward:: error {}", ex.getMessage());
		}
	}
	
	private MarketingNotification cloneMarketing(MarketingNotification marketingNotificationTemplate) {
		MarketingNotification marketingNotification = new MarketingNotification();
		
		Offer offerTemplate = marketingNotificationTemplate.getOffer();
		if(offerTemplate != null) {
			// clone marketing and offer
			Offer offer = new Offer();
			offer.setType(OfferType.REWARD);
//			offer.setOfferCode(keyService.generateRandomKey(10));
			offer.setOfferCode(RandomStringUtils.randomAlphanumeric(12));
			
			offer.setOfferType(offerTemplate.getOfferType());
			
			for(OrderType orderType : offerTemplate.getOrderTypes()) {
				offer.getOrderTypes().add(orderType);
			}
			
			offer.setBudgetLimit(offerTemplate.getBudgetLimit());
			offer.setOfferValue(offerTemplate.getOfferValue());
			offer.setMaxOfferValue(offerTemplate.getMaxOfferValue());
			offer.setMinOrderTotalFee(offerTemplate.getMinOrderTotalFee());
			offer.setRedemptionLimit(offerTemplate.getRedemptionLimit());
			
			offer.setValidFrom(offerTemplate.getValidFrom());
			offer.setValidTo(offerTemplate.getValidTo());
			
			offer.setApplyRangeType(OfferApplyRangeType.ALL_DAY);
//			offer.setApplyRanges(offerTemplate.getApplyRanges());
			
			offer.setAccountApplyType(offerTemplate.getAccountApplyType());
//			offer.getValidAccounts().add(username);
			
			offer.setBoxApplyType(offerTemplate.getBoxApplyType());
			for(String hubCode : offerTemplate.getValidHubCodes()) {
				offer.getValidHubCodes().add(hubCode);
			}
			
			offer.setAccRedemptionLimit(offerTemplate.getAccRedemptionLimit());
			offer.setAccRedemptionLimitInDay(offerTemplate.getAccRedemptionLimitInDay());
			offer.setAccRedemptionLimitInWeek(offerTemplate.getAccRedemptionLimitInWeek());
			offer.setAccRedemptionLimitInMonth(offerTemplate.getAccRedemptionLimitInMonth());
			
			offer.setIsActive(true);
			offer.setShownInRewards(offerTemplate.getShownInRewards());
			
			offer.setTitle(offerTemplate.getTitle());
			offer.setBody(offerTemplate.getBody());
			
			marketingNotification.setOffer(offer);
		}
		
		marketingNotification.setType(marketingNotificationTemplate.getType());
		marketingNotification.setUrl(marketingNotificationTemplate.getUrl());
		marketingNotification.setTitle(marketingNotificationTemplate.getTitle());
		marketingNotification.setBody(marketingNotificationTemplate.getBody());
		marketingNotification.setIsActive(true);
		return marketingNotification;
	}
	
	private void triggerAutoRewardResult(Account account, AutoRewardRule autoRewardRule, Integer applyCount) {
		logger.info("B2CPD-1496:: triggerAutoRewardResult:: accountId {} - username {} - rule {} - applyCount {}", 
				account.getId(), account.getUsername(), autoRewardRule, applyCount);
		List<AutoRewardResult> results = autoRewardRule.getAutoRewardResults();
		for(AutoRewardResult result : results) {
			try {
				Long targetAccountId = null;
				ApplyTo applyTo = result.getApplyTo();
				switch (applyTo) {
				case ACCOUNT:
					targetAccountId = account.getId();
					break;
				case REFERRAL_ACCOUNT:
					Long referralAccountId = account.getReferralAccountId();
					if(referralAccountId != null) {
						targetAccountId = referralAccountId;
					}
					break;
				default:
					logger.warn("B2CPD-1496:: triggerAutoRewardResult:: applyTo {} is not supported", applyTo);
					break;
				}
				
				if(targetAccountId != null) {
					Account targetAccount = this.accountRepo.findOne(targetAccountId);
					String username = targetAccount.getUsername();
					
					RewardAction action = result.getAction();
					Boolean notifyFcm = result.getNotifyFcm();
					
					if(action == RewardAction.SEND_PROMO_CODE) {
						if(applyCount != null) {
							Integer totalApplyCountFrom = result.getTotalApplyCountFrom();
							Integer totalApplyCountTo = result.getTotalApplyCountTo();
							
							logger.info("B2CPD-1496:: triggerAutoRewardResult:: checking reward result id {} - totalApplyCountFrom {} - totalApplyCountTo {}", 
									result.getId(), totalApplyCountFrom, totalApplyCountTo);
							
							if(totalApplyCountFrom != null && applyCount < totalApplyCountFrom) {
								logger.info("B2CPD-1496:: triggerAutoRewardResult:: skip reward result applyCount {} - totalApplyCountFrom {}", 
										applyCount, totalApplyCountFrom);
								continue;
							}
							if(totalApplyCountTo != null && applyCount > totalApplyCountTo) {
								logger.info("B2CPD-1496:: triggerAutoRewardResult:: skip reward result applyCount {} - totalApplyCountTo {}", 
										applyCount, totalApplyCountTo);
								continue;
							}
						}
						
						List<AutoRewardMarketing> marketings = result.getAutoRewardMarketings();
						for(AutoRewardMarketing rewardMarketing : marketings) {
							try {
								boolean sendFcm = false;
								Long marketingId = rewardMarketing.getMarketingId();
								RewardMarketingAction rewardAction = rewardMarketing.getAction();
								
								Integer triggerCount = rewardMarketing.getTriggerCount();
								if(triggerCount == null) {
									triggerCount = 0;
								}
								Integer triggerLimit = rewardMarketing.getTriggerLimit();
								logger.info("B2CPD-1496:: triggerAutoRewardResult:: trigger_count {} - trigger_limit {}", 
										triggerCount, triggerLimit);
								if(triggerLimit != null) {
									if(triggerCount >= triggerLimit) {
										continue;
									}
								}
								
								logger.info("B2CPD-1496:: triggerAutoRewardResult:: action {} - marketingId {} - username {}", 
										rewardAction, marketingId, username);
								
								if(rewardAction == RewardMarketingAction.SEND) {
									this.offerService.addValidAccounts(marketingId, username);
									if(notifyFcm != null && notifyFcm) {
										sendFcm = true;
									}
									
									rewardMarketing.setTriggerCount(triggerCount + 1);
									this.autoRewardMarketingRepo.save(rewardMarketing);
								} else if(rewardAction == RewardMarketingAction.CLONE_AND_SEND) {
									MarketingNotification marketingNotificationTemplate = this.marketingService.findByMarketingId(marketingId);
									
									MarketingNotification marketingNotification = this.cloneMarketing(marketingNotificationTemplate);
									
									Offer offer = marketingNotification.getOffer();
									if(offer != null) {
										offer.getValidAccounts().add(username);
									}
									
									Integer validInDays = rewardMarketing.getValidInDays();
									logger.info("B2CPD-1496:: triggerAutoRewardResult:: validInDays {}", validInDays);
									if(validInDays != null) {
										Date now = new Date();
										Date validFrom = DateUtil.beginOfDay(now);
										Date validTo = DateUtil.endOfDayWithoutMilliSecond(DateUtil.addDays(validFrom, validInDays));
										logger.info("B2CPD-1496:: triggerAutoRewardResult:: validFrom {} - validTo {}", validFrom, validTo);
										offer.setValidFrom(validFrom);
										offer.setValidTo(validTo);
									}
									
									logger.info("B2CPD-1496:: triggerAutoRewardResult:: add marketing {}", this.gs.toJson(marketingNotification));
									marketingNotification = this.marketingNotificationRepo.save(marketingNotification);
									
									if(notifyFcm != null && notifyFcm) {
										marketingId = marketingNotification.getId();
										sendFcm = true;
									}
									
									rewardMarketing.setTriggerCount(triggerCount + 1);
									this.autoRewardMarketingRepo.save(rewardMarketing);
								}
								
								if(sendFcm) {
									// send FCM
									logger.info("B2CPD-1496:: triggerAutoRewardResult:: SEND_PROMO_CODE to {} - marketingId {}", 
											username, marketingId);
									this.marketingService.sendMarketingNotification(marketingId, username);
								}
							} catch(Exception ex) {
								logger.error("B2CPD-1496:: triggerAutoRewardResult:: SEND_PROMO_CODE error {}", ex.getMessage());
							}
						}
					} else if(action == RewardAction.SEND_NOTIFICATION) {
						if(applyCount != null) {
							List<AutoRewardNotification> notifications = result.getAutoRewardNotifications();
							for(AutoRewardNotification notification : notifications) {
								try {
									Integer count = notification.getCount();
									if(applyCount.intValue() == count.intValue()) {
										if(notifyFcm != null && notifyFcm) {
											// send FCM
											Long marketingId = notification.getMarketingId();
											logger.info("B2CPD-1496:: triggerAutoRewardResult:: SEND_NOTIFICATION to {} - marketingId {}", 
													username, marketingId);
											this.marketingService.sendMarketingNotification(marketingId, username);
										}
									}
								} catch(Exception ex) {
									logger.error("B2CPD-1496:: triggerAutoRewardResult:: SEND_NOTIFICATION error {}", ex.getMessage());
								}
							}
						}
					} else {
						logger.warn("B2CPD-1496:: triggerAutoRewardResult:: action {} is not supported", action);
					}
				}
			} catch(Exception ex) {
				logger.error("B2CPD-1496:: triggerAutoRewardResult:: error {}", ex.getMessage());
			}
		}
	}
	
	public List<AutoRewardRule> filterAutoRewardRules(RewardStatus status, RuleType type) {
		logger.info("filterAutoRewardRules - status {} - type {}", status, type);
		
		CriteriaBuilder cb = em.getCriteriaBuilder();
		CriteriaQuery<AutoRewardRule> query = cb.createQuery(AutoRewardRule.class);
		Root<AutoRewardRule> root = query.from(AutoRewardRule.class);
		
		List<Predicate> conditions = new ArrayList<Predicate>();
		if (status != null) {
			conditions.add(cb.equal(root.get("status"), status));
		}
		if (type != null) {
			conditions.add(cb.equal(root.get("type"), type));
		}
		query.where(cb.and(conditions.toArray(new Predicate[0]))).orderBy(cb.asc(root.get("id")));
		List<AutoRewardRule> result = em.createQuery(query).getResultList();
		return result;
	}
	
	public List<AutoReward> filterAutoRewards(RewardStatus status, 
			Date fromDate, Date toDate, int page, int size) {
		logger.info("filterAutoRewards - status {} - fromDate {} - toDate {} - page {} - size {}", 
				status, fromDate, toDate, page, size);
		
		CriteriaBuilder cb = em.getCriteriaBuilder();
		CriteriaQuery<AutoReward> query = cb.createQuery(AutoReward.class);
		Root<AutoReward> root = query.from(AutoReward.class);
		
		List<Predicate> conditions = new ArrayList<Predicate>();
		if (status != null) {
			conditions.add(cb.equal(root.get("status"), status));
		}
		if (fromDate != null) {
			conditions.add(cb.greaterThanOrEqualTo(root.<Date>get("created"), DateUtil.beginOfDay(fromDate)));
		}
		if(toDate != null) {
			conditions.add(cb.lessThanOrEqualTo(root.<Date>get("created"), DateUtil.endOfDay(toDate)));
		}
		
		query.where(cb.and(conditions.toArray(new Predicate[0]))).orderBy(cb.asc(root.get("id")));
		List<AutoReward> result = em.createQuery(query).setFirstResult((page) * size).setMaxResults(size)
				.getResultList();
		return result;
	}
}