package com.ilogic.microservices.auth.service.pricing;

import java.util.ArrayList;
import java.util.List;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import javax.persistence.criteria.CriteriaBuilder;
import javax.persistence.criteria.CriteriaQuery;
import javax.persistence.criteria.Predicate;
import javax.persistence.criteria.Root;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import com.ilogic.microservices.auth.model.BoxSize;
import com.ilogic.microservices.auth.model.ConditionType;
import com.ilogic.microservices.auth.model.Hub;
import com.ilogic.microservices.auth.model.LocationType;
import com.ilogic.microservices.auth.model.pricing.BoxPricingRule;
import com.ilogic.microservices.auth.model.pricing.BoxPricingType;
import com.ilogic.microservices.auth.repo.HubRepo;
import com.ilogic.microservices.auth.repo.pricing.BoxPricingRuleRepo;
import com.ilogic.microservices.auth.util.SecurityUtil;

@Service
public class BoxPricingRuleService {
	// The logger
	private static Logger logger = LoggerFactory
			.getLogger(BoxPricingRuleService.class);

	@Autowired
	private BoxPricingRuleRepo boxPricingRuleRepo;
	
	@Autowired
	private HubRepo hubRepo;
		
	@PersistenceContext
	private EntityManager em;	
	
	public List<BoxPricingRule> getPricingRules(
			String templateName, BoxPricingType pricingType, BoxSize boxSize){
		Sort cri = new Sort(Sort.Direction.ASC, "ruleChainNo");
		return boxPricingRuleRepo.findPricingRule(templateName, boxSize, pricingType, cri);
	}
	
	public List<BoxPricingRule> getPricingRules(
			String templateName,
			BoxPricingType pricingType, LocationType locationType, 
			BoxSize boxSize, ConditionType conditionType){
		if (locationType == null) {
			locationType = LocationType.SHOPPING_MALL;
		}
		Sort cri = new Sort(Sort.Direction.ASC, "ruleChainNo");
		return boxPricingRuleRepo.findPricingRule(
				templateName, locationType, boxSize, conditionType, pricingType, cri);
	}
	
	public List<BoxPricingRule> getPricingRules(
			String templateName,
			BoxPricingType pricingType, LocationType locationType, 
			BoxSize boxSize, ConditionType conditionType,
			Long hourLimit){
		if (locationType == null) {
			locationType = LocationType.SHOPPING_MALL;
		}
		Sort cri = new Sort(Sort.Direction.ASC, "ruleChainNo");
		return boxPricingRuleRepo.findPricingRule(
				templateName, locationType, boxSize, conditionType, pricingType, hourLimit, cri);
	}
	
	public BoxPricingRule matchPricingRule(String templateName,
			BoxPricingType pricingType, LocationType locationType, 
			BoxSize boxSize, Long usedHours){
		if (locationType == null) {
			locationType = LocationType.SHOPPING_MALL;
		}
		Sort cri = new Sort(Sort.Direction.ASC, "hourLimit", "ruleChainNo");
		List<BoxPricingRule> lst = boxPricingRuleRepo.matchPricingRule(
				templateName, locationType, boxSize, ConditionType.LESS_OR_EQUAL, pricingType, usedHours, cri);
		logger.info("#matchPricingRule {}: templateName {} - pricingType {} -locationType {} - boxSize {} - usedHours {}",
				lst.size(), templateName, pricingType, locationType, boxSize, usedHours);
		if (lst.size() > 0) {
			return lst.get(0);
		}
		return null;
	}
	
	public List<String> getBoxPricingTemplates(){
		return boxPricingRuleRepo.getTemplates();
	}
	
	public List<BoxPricingRule> filterPricingRules(
			BoxPricingType pricingType,
			BoxSize boxSize,
			Long hours, 
			LocationType locationType,
			String pricingTemplate,
			int page, int size){		
		logger.info("filterBoxPricingRules - pricingType {} - boxSize {} - hours {} - locationType {} - pricingTemplate {} - page {}, size {}", 
				pricingType, boxSize, hours, locationType, pricingTemplate, page, size);			
		final CriteriaBuilder cb = em.getCriteriaBuilder();
		final CriteriaQuery<BoxPricingRule> query = cb.createQuery(BoxPricingRule.class);		
		final Root<BoxPricingRule> root = query.from(BoxPricingRule.class);		
		List<Predicate> conditions = new ArrayList<Predicate>();
		if (!StringUtils.isEmpty(pricingTemplate)){
			conditions.add(cb.equal(root.get("templateName"), pricingTemplate));
		}
		if (pricingType != null) {
			conditions.add(cb.equal(root.get("pricingType"), pricingType));
		}
		if (boxSize != null) {
			conditions.add(cb.equal(root.get("boxSize"), boxSize));
		}
		if (hours != null) {
			conditions.add(cb.or(
					cb.and(
						cb.greaterThanOrEqualTo(root.get("hourLimit"), hours),
						cb.equal(root.get("conditionType"), ConditionType.LESS_OR_EQUAL)),
					cb.and(
						cb.lessThan(root.get("hourLimit"), hours),
						cb.equal(root.get("conditionType"), ConditionType.GREATER))));
		}		
		if (locationType != null){
			conditions.add(cb.equal(root.get("locationType"), locationType));
		}

		query.select(root).where(cb.and(conditions.toArray(new Predicate[0])))
			.orderBy(cb.asc(root.get("pricingType")), cb.asc(root.get("locationType")), cb.desc(root.get("boxSize")), cb.asc(root.get("ruleChainNo")));
		if ((page >= 0) && (size > 0)) {
			return em.createQuery(query)
				.setFirstResult((page) * size).setMaxResults(size)
				.getResultList();
		} else {
			return em.createQuery(query).getResultList();
		}
	}	
	
	public BoxPricingRule savePricingRule(Long id, BoxPricingType type, 
			BoxSize boxSize, ConditionType conditionType,
			Long hourLimit, Long basePrice, Double factor, Integer ruleChainNo) {
		BoxPricingRule rule = boxPricingRuleRepo.findOne(id);
		if (rule == null) {
			return null;
		}
		rule = this.setPricingRule(rule, type, boxSize, conditionType, 
				hourLimit, basePrice, factor, ruleChainNo);
		return boxPricingRuleRepo.save(rule);
	}
	
	private BoxPricingRule setPricingRule(BoxPricingRule rule, BoxPricingType type, BoxSize boxSize, ConditionType conditionType,
			Long hourLimit, Long basePrice, Double factor, Integer ruleChainNo) {
		rule.setType(type);
		rule.setBoxSize(boxSize);
		if (conditionType != null) {
			rule.setConditionType(conditionType);
		}
		if (hourLimit != null) {
			rule.setHourLimit(hourLimit);
		}
		rule.setBasePrice(basePrice);
		rule.setFactor(factor);
		if (ruleChainNo != null) {
			rule.setRuleChainNo(ruleChainNo);	
		}
		rule.setUpdatedBy(SecurityUtil.getCurrentUserName());
		return rule;
	}
	
	public BoxPricingRule newPricingRule(BoxPricingType type, BoxSize boxSize, ConditionType conditionType,
			Long hourLimit, Long basePrice, Double factor, Integer ruleChainNo) {
		BoxPricingRule rule = new BoxPricingRule();
		rule = this.setPricingRule(rule, type, boxSize, conditionType, 
				hourLimit, basePrice, factor, ruleChainNo);
		return boxPricingRuleRepo.save(rule);
	}
	
	public long calculateFee(String lockerCode, String pricingSchema, 
			BoxPricingType pricingType, BoxSize boxSize, long usedHours){
		long fee = 0;
		Hub hub = hubRepo.findHubByHubCode(lockerCode);
		LocationType locationType = LocationType.SHOPPING_MALL;
		if (hub != null){
			locationType = hub.getLocationType();
			BoxPricingRule pricing = this.matchPricingRule(pricingSchema, pricingType, locationType, boxSize, usedHours);
			if (pricing != null){
				fee = pricing.getBasePrice();
			}
		}
		logger.info("{} calculateFee: pricing schema {} - locker {} location type {} - used hours {} - fee {}", 
				pricingType, pricingSchema, lockerCode, locationType, usedHours, fee);
		return fee;
	}
}