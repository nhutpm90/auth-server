package com.ilogic.microservices.auth.service.offer;

import java.math.BigInteger;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import javax.persistence.Query;
import javax.persistence.criteria.CriteriaBuilder;
import javax.persistence.criteria.CriteriaQuery;
import javax.persistence.criteria.Predicate;
import javax.persistence.criteria.Root;
import javax.persistence.criteria.Subquery;

import org.apache.commons.lang.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.google.gson.Gson;
import com.ilogic.microservices.auth.model.marketing.MarketingNotification;
import com.ilogic.microservices.auth.model.offer.BoxApplyType;
import com.ilogic.microservices.auth.model.offer.Offer;
import com.ilogic.microservices.auth.model.offer.OfferAccountApplyType;
import com.ilogic.microservices.auth.model.wrapper.MarketingWrapper;
import com.ilogic.microservices.auth.repo.marketing.MarketingNotificationRepo;
import com.ilogic.microservices.auth.repo.offer.OfferRepo;
import com.ilogic.microservices.auth.util.AuthConstant;
import com.ilogic.microservices.auth.util.DateUtil;
import com.ilogic.microservices.auth.util.RestUtil;
import com.ilogic.microservices.auth.util.SecurityUtil;
import com.ilogic.microservices.auth.util.StringUtil;
import com.ilogic.microservices.model.marketing.MarketingNotificationType;

@Service
public class MarketingService {

	private static Logger logger = LoggerFactory.getLogger(MarketingService.class);
	
	@Autowired
	private MarketingNotificationRepo marketingNotificationRepo;
	
	@Autowired
	private RestUtil restUtil;
	
	@PersistenceContext
	private EntityManager em;
	
	@Autowired
	private OfferRepo offerRepo;
	
	@Autowired
	private Gson gs;
	
	public MarketingNotification findByOffer(Offer offer) {
		return marketingNotificationRepo.findByOffer(offer);
	}
	
	public MarketingNotification findByMarketingId(Long marketingId) {
		return marketingNotificationRepo.findOne(marketingId);
	}
	
	private void copyMarketingNotification(MarketingNotification marketingDb, MarketingNotification marketing) {
		marketingDb.setType(marketing.getType());
		marketingDb.setUrl(marketing.getUrl());
		marketingDb.setTitle(marketing.getTitle());
		marketingDb.setBody(marketing.getBody());
		marketingDb.setNotificationAccounts(marketing.getNotificationAccounts());
//		marketingDb.setIsActive(marketing.getIsActive());
	}
	
	private void copyOffer(Offer offerDb, Offer offer) {
		offerDb.setOfferCode(offer.getOfferCode());
		
		offerDb.setType(offer.getType());
		offerDb.setOfferType(offer.getOfferType());
		
		offerDb.setOrderTypes(offer.getOrderTypes());
		
		offerDb.setBudgetLimit(offer.getBudgetLimit());
		
		offerDb.setOfferValue(offer.getOfferValue());
		offerDb.setMaxOfferValue(offer.getMaxOfferValue());
		offerDb.setMinOrderTotalFee(offer.getMinOrderTotalFee());
		
		offerDb.setRedemptionLimit(offer.getRedemptionLimit());
		
		offerDb.setValidFrom(DateUtil.beginOfDay(offer.getValidFrom()));
		offerDb.setValidTo(DateUtil.endOfDayWithoutMilliSecond(offer.getValidTo()));
		
//		offerDb.setApplyRangeType(applyRangeType);

		offerDb.setAccountApplyType(offer.getAccountApplyType());
		if(offerDb.getAccountApplyType() == OfferAccountApplyType.GROUP_OF_ACCOUNTS) {
			offerDb.setValidAccounts(offer.getValidAccounts());
		} else {
			offerDb.setValidAccounts(null);
		}
		
		offerDb.setBoxApplyType(offer.getBoxApplyType());
		if(offerDb.getBoxApplyType() == BoxApplyType.GROUP_OF_BOXES) {
			offerDb.setValidHubCodes(offer.getValidHubCodes());
		} else {
			offerDb.setValidHubCodes(null);
		}
		
		offerDb.setPartnerApplyType(offer.getPartnerApplyType());
		offerDb.setValidPartners(offer.getValidPartners());
		
		offerDb.setAccRedemptionLimit(offer.getAccRedemptionLimit());
		
		offerDb.setShownInRewards(offer.getShownInRewards());
		
		offerDb.setTitle(offer.getTitle());
		offerDb.setBody(offer.getBody());
	}
	
	private MarketingNotification saveMarketingNotification(
			MarketingNotification marketingDb, MarketingNotification marketing) {
		MarketingNotification ret = null;
		try {
			this.copyMarketingNotification(marketingDb, marketing);
			
			Offer offerDb = null;
			if(marketingDb.getId() != null) {
				offerDb = marketingDb.getOffer();
			} else {
				offerDb = new Offer();
			}
			
			if(marketingDb.getType() == MarketingNotificationType.PROMOTION) {
				if(offerDb == null) {
					offerDb = new Offer();
				}
				this.copyOffer(offerDb, marketing.getOffer());
			} else {
				offerDb = null;
			}
			marketingDb.setOffer(offerDb);
			ret = this.marketingNotificationRepo.save(marketingDb);
		} catch(Exception ex) {
			logger.error("saveMarketingNotification error {}", ex.getMessage());
		}
		return ret;
	}
	
	public MarketingNotification addOrUpdateMarketing(MarketingNotification marketing) {
		MarketingNotification ret = null;
		try {
			logger.info("addOrUpdateMarketing marketing {}", this.gs.toJson(marketing));
			Long marketingId = marketing.getId();
			MarketingNotification marketingDb = null;
			if(marketingId == null) {
				marketingDb = new MarketingNotification();
			} else {
				marketingDb = this.findByMarketingId(marketingId);
				if(marketingDb == null) {
					logger.warn("addOrUpdateMarketing not found marketing - marketingId {}", marketingId);
					return null;
				}
			}
			ret = this.saveMarketingNotification(marketingDb, marketing);
		} catch(Exception ex) {
			logger.error("addOrUpdateMarketing:: {}", ex.getMessage());
		}
		return ret;
	}
	
	public List<MarketingNotification> createMarketings(List<MarketingNotification> marketingNotifications) {
		try {
			//Reset created, created by for marketing
			for(MarketingNotification marketing : marketingNotifications) {
				if(marketing.getId() != null) {
					MarketingNotification updateMarketing = marketingNotificationRepo.findOne(marketing.getId());
					if(updateMarketing != null) {
						marketing.setCreated(updateMarketing.getCreated());
						marketing.setCreatedBy(updateMarketing.getCreatedBy());
//						marketing.setTitle(updateMarketing.getTitle());
						marketing.setMarketingCode(updateMarketing.getMarketingCode());
						marketing.setIsActive(updateMarketing.getIsActive());
					}
				}
				if(marketing.getOffer() != null) {
					Date validFrom = marketing.getOffer().getValidFrom();
					Date validTo = marketing.getOffer().getValidTo();
					marketing.getOffer().setValidFrom(DateUtil.beginOfDay(validFrom));
					marketing.getOffer().setValidTo(DateUtil.endOfDayWithoutMilliSecond(validTo));
					if(marketing.getOffer().getId() != null) {
						Offer updateOffer = offerRepo.getOne(marketing.getOffer().getId());
						if(updateOffer != null) {
							marketing.getOffer().setRedemptionLimit(updateOffer.getRedemptionLimit());
							marketing.getOffer().setAccRedemptionLimitInDay(updateOffer.getAccRedemptionLimitInDay());
							marketing.getOffer().setAccRedemptionLimitInWeek(updateOffer.getAccRedemptionLimitInWeek());
							marketing.getOffer().setAccRedemptionLimitInMonth(updateOffer.getAccRedemptionLimitInMonth());
							marketing.getOffer().setBudgetCount(updateOffer.getBudgetCount());
							marketing.getOffer().setRedemptionCount(updateOffer.getRedemptionCount());
						}
					}
				}
			}
			return marketingNotificationRepo.save(marketingNotifications);
		} catch(Exception ex) {
			logger.error("[Marketing service] : error when saving marketings {}", ex);
		}
		return null;
	}
	
	public MarketingNotification setActiveMarketing(Long marketingId, Boolean isActive) {
		try {
			MarketingNotification marketing = marketingNotificationRepo.findOne(marketingId);
			if(marketing != null) {
				if(marketing.getOffer() != null) {
					Offer offer = marketing.getOffer();
					offer.setIsActive(isActive);
				}
				
				String marketingCode = generateMarketingCode(marketing);
				marketing.setMarketingCode(marketingCode);
				marketing.setIsActive(isActive);
				
				marketing = marketingNotificationRepo.save(marketing);
			}
			return marketing;
		} catch(Exception ex) {
			logger.error("[Marketing service] : error when activating marketing {} - error {}", marketingId, ex);
			return null;
		}
	}
	
	public boolean sendMarketingNotification(Long marketingId, String ...accounts) {
		return this.sendMarketingNotification(marketingId, false, Arrays.asList(accounts));
	}
	
	public boolean sendMarketingNotification(Long marketingId, Boolean isSendAll, List<String> accounts) {
		logger.warn("sendMarketingNotification : marketingId {} - isSendAll {} - accounts {}", 
				marketingId, isSendAll, this.gs.toJson(accounts));
		boolean result = false;
		try {
			MarketingNotification marketing = marketingNotificationRepo.findOne(marketingId);
			if(marketing == null || marketing.getIsActive() == null || !marketing.getIsActive()) {
				logger.warn("sendMarketingNotification : marketing not found or is not active - marketingId {} - isActive {}", 
						marketingId, marketing.getIsActive());
				return false;
			}
			
			String to = null;
			if(isSendAll != null && isSendAll) {
				to = AuthConstant.MARKETING_FCM_TOPIC;
				accounts = null;
			}
			
			String title = marketing.getTitle();
			String body = marketing.getBody();
			String htmlUrl = marketing.getUrl();
			String type = marketing.getType().toString();
			String key = marketing.getId().toString();
			
			result = restUtil.sendMarketingNotification(title, body, htmlUrl, to, accounts, type, key);
		} catch(Exception ex) {
			logger.error("sendMarketingNotification : error {}", ex.getMessage());
			result = false;
		}
		return result;
	}
	
//	public MarketingNotification sendNotificationMarketing(Long marketingId, String to) {
//		try {
//			MarketingNotification marketing = marketingNotificationRepo.findOne(marketingId);
//			if(marketing != null) {
//				if((marketing.getOffer() == null && marketing.getIsActive()) ||
//						(marketing.getOffer() != null && marketing.getOffer().getIsActive())) {
//					marketing.setIsActive(true);
//					MarketingNotification updatedMarketing = marketingNotificationRepo.save(marketing);
//					if(updatedMarketing != null) {
//						if(to == null) {
//							to = AuthConstant.MARKETING_FCM_TOPIC;
//						}
//						restUtil.sendMarketingNotification(marketing.getTitle(), marketing.getBody(), marketing.getUrl(),
//								to, marketing.getType().toString(), marketing.getId().toString());
//					}
//				}
//			}
//			return marketing;
//		} catch(Exception ex) {
//			logger.error("[Marketing service] : error when send notification marketing {} - error {}", marketingId, ex);
//			return null;
//		}
//	}
	
	private String generateMarketingCode(MarketingNotification marketing) {
		String result = "";
		switch (marketing.getType()) {
			case MARKETING:
				Long fourDigit = new Long(10000);
				Long aa = marketing.getId() / fourDigit;
				Long nnnn = marketing.getId() - (aa * 10000);
				result = String.format("MAR_%02X%04d", aa ,nnnn);
				break;
			case PROMOTION:
				result = String.format("PRO_%s", marketing.getOffer().getOfferCode());
				break;
			default:
				break;
		}
		return result;
	}
	
	public List<MarketingNotification> filterMarketing(
			String text,
			Date from, Date to,
			int page, int size, MarketingNotificationType type){
		final CriteriaBuilder cb = em.getCriteriaBuilder();
		final CriteriaQuery<MarketingNotification> query = cb.createQuery(MarketingNotification.class);
		
		final Root<MarketingNotification> root = query.from(MarketingNotification.class);
		
		List<Predicate> conditions = new ArrayList<Predicate>();
		if (!StringUtils.isEmpty(text)) {
			text = text.trim();
			String unaccentText = "%" + StringUtil.unAccent(text) + "%";
			String dText = "%" + StringUtil.dAccent(text) + "%";	
			conditions.add(cb.or(cb.like(root.get("title"), unaccentText),
								 cb.like(root.get("body"), unaccentText),
								 cb.like(root.get("title"), dText),
								 cb.like(root.get("body"), dText)));
		}
		
		if(type != null && !StringUtils.isEmpty(type.name())) {
			conditions.add(cb.equal(root.get("type"), type));
		}

		// Get offer campaign that is valid in duration
		Predicate fromPre = null;
		Predicate toPre = null;
		if (from != null) {
			fromPre = cb.greaterThanOrEqualTo(root.get("created"), DateUtil.beginOfDay(from));
		} 
		if (to != null) {
			toPre = cb.lessThanOrEqualTo(root.get("created"), DateUtil.endOfDay(to));
		}
		if ((fromPre != null) && (toPre != null)) {
			conditions.add(cb.and(fromPre, toPre));
		} else if (fromPre != null) {
			conditions.add(fromPre);
		} else if (toPre != null){ 
			conditions.add(toPre);
		}

		query.select(root).distinct(true);
		query.where(cb.and(conditions.toArray(new Predicate[0]))).orderBy(cb.desc(root.get("updated")));
		final List<MarketingNotification> marList = em.createQuery(query).setFirstResult((page) * size).setMaxResults(size)
				.getResultList();
		return marList;
	}
	
	public List<MarketingNotification> filterMarketingUser(Long marketingId){
		final CriteriaBuilder cb = em.getCriteriaBuilder();
		final CriteriaQuery<MarketingNotification> query = cb.createQuery(MarketingNotification.class);
		
		final Root<MarketingNotification> root = query.from(MarketingNotification.class);
		//Native SQL: select * from marketing_notification
						//where (type = 'MARKETING' or (type = 'PROMOTION' and exists (select A.id from offer A inner join offer_account B on A.id = B.offer_id  
						//where B.username = [userName]  and curdate() >= A.valid_from and curdate() <= A.valid_to )));
		List<Predicate> conditions = new ArrayList<Predicate>();
		String userName = SecurityUtil.getCurrentUserName();
		
		// Get marketing campaign that is valid in duration
		Predicate fromPre = null;
		Predicate toPre = null;
		
		Subquery<Offer> subALL = query.subquery(Offer.class);
		Root<Offer> subRootALL = subALL.from(Offer.class);
		
		fromPre = cb.lessThanOrEqualTo(subRootALL.get("validFrom"), DateUtil.beginOfDay(new Date()));
		toPre = cb.greaterThanOrEqualTo(subRootALL.get("validTo"), DateUtil.endOfDay(new Date()));
		
		subALL.select(subRootALL.get("id")).distinct(true);
		subALL.where(cb.and(fromPre, toPre), cb.equal(subRootALL.get("accountApplyType"), OfferAccountApplyType.ALL));
		
		Subquery<Offer> subGROUP = query.subquery(Offer.class);
		Root<Offer> subRootGROUP = subGROUP.from(Offer.class);
		
		fromPre = cb.lessThanOrEqualTo(subRootGROUP.get("validFrom"), DateUtil.beginOfDay(new Date()));
		toPre = cb.greaterThanOrEqualTo(subRootGROUP.get("validTo"), DateUtil.endOfDay(new Date()));
		
		subGROUP.select(subRootGROUP.get("id")).distinct(true);
		subGROUP.where(cb.and(fromPre, toPre), cb.equal(subRootGROUP.get("accountApplyType"), OfferAccountApplyType.GROUP_OF_ACCOUNTS),
						cb.equal(subRootGROUP.get("validAccounts"), userName));
				
		if(!StringUtils.isEmpty(userName)) {
			conditions.add(cb.or(cb.equal(root.get("type"), MarketingNotificationType.MARKETING),
								 cb.and( cb.equal(root.get("type"), MarketingNotificationType.PROMOTION),
										 cb.or(cb.in(subGROUP), cb.in(subALL)))));
		}
		
		query.select(root).distinct(true);
		query.where(cb.and(conditions.toArray(new Predicate[0]))).orderBy(cb.desc(root.get("id")));
		final List<MarketingNotification> marList = em.createQuery(query)
				.getResultList();
		return marList;
	}
	
	public List<MarketingWrapper> filterMarketingUserNative(Long marketingId){
		String username = SecurityUtil.getCurrentUserName();

		final String nativeQuery = 
				"select distinct marketingn0_.id as id1_37_, " 
				+ " marketingn0_.body as body2_37_, marketingn0_.created as created3_37_, " 
				+ " marketingn0_.created_by as created_4_37_, marketingn0_.is_active as is_activ5_37_, " 
				+ " marketingn0_.marketing_code as marketin6_37_, marketingn0_.offer_id, " 
				+ " marketingn0_.title as title7_37_, marketingn0_.type as type8_37_, marketingn0_.updated as updated9_37_, " 
				+ " marketingn0_.updated_by as updated10_37_, marketingn0_.url as url11_37_ from marketing_notification marketingn0_" 
				+ " where marketingn0_.id > :marketingId AND marketingn0_.is_active = true AND (marketingn0_.type='MARKETING' OR (marketingn0_.type='PROMOTION' AND " 
				+ " (marketingn0_.offer_id in (select distinct(A.id) from offer A " 
				+ "			where A.account_apply_type = 'ALL' and A.valid_from<= :toDay and A.valid_to >= :toDay " 
				+ "			union " 
				+ "			select distinct(A.id) from  offer A inner join offer_valid_accounts B on A.id = B.offer_id " 
				+ "			where A.valid_from <= :toDay and A.valid_to >= :toDay and B.valid_accounts = :validAccount)))) "
				+ " order by marketingn0_.id desc"; 
				
		//logger.info(nativeQuery);
		try {
			Query query = em.createNativeQuery(nativeQuery)
					.setParameter("marketingId" , marketingId)
					.setParameter("toDay" , DateUtil.beginOfDay(new Date()))
					.setParameter("validAccount" , username);
			
			@SuppressWarnings("unchecked")
			List<Object[]> results = query.getResultList();
			logger.info("MarketingList - #results {}", (results != null ? results.size() : 0));
			List<MarketingWrapper> marketings = results.stream().map(record -> 
					{
						Offer offer = null;
						if(record[6] != null) {
							Long offerId = ((BigInteger)record[6]).longValue();
							offer = offerRepo.getOne(offerId);
						}
						return new MarketingWrapper(((BigInteger)record[0]).longValue(), (String)record[8], offer, (String)record[11],
								(String)record[7], (String)record[1], (Boolean)record[4]);
					}).collect(Collectors.toList());
			return marketings;
		} catch (Exception e) {
			logger.error("Failed to get list of marketing notificatino by marketingId {} - user {} - exception {}", marketingId, username, e);
			return null;
		}
	}
}
