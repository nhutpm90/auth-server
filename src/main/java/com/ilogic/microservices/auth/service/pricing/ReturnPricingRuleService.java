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

import com.ilogic.microservices.auth.model.order.ParcelDimension;
import com.ilogic.microservices.auth.model.pricing.ReturnPricingRule;
import com.ilogic.microservices.auth.repo.pricing.ReturnPricingRuleRepo;
import com.ilogic.microservices.auth.util.SecurityUtil;

@Service
public class ReturnPricingRuleService {
	private static Logger logger = 
			LoggerFactory.getLogger(ReturnPricingRuleService.class);
	
	@Autowired
	private ReturnPricingRuleRepo returnPricingRepo;
		
	@PersistenceContext
	private EntityManager em;	
	
	public List<ReturnPricingRule> getPricingRules(
			String templateName, ParcelDimension parcelSize){
		Sort cri = new Sort(Sort.Direction.ASC, "ruleChainNo");
		return returnPricingRepo.findPricingRule(templateName, parcelSize, cri);
	}
	
	public ReturnPricingRule matchPricingRule(String templateName, ParcelDimension parcelSize){
		List<ReturnPricingRule> lst = this.getPricingRules(templateName, parcelSize);
		if (lst.size() > 0) {
			return lst.get(0);
		}
		return null;
	}
	
	public long calculateFee(String pricingSchema, ParcelDimension parcelSize){
		long fee = 0;
		ReturnPricingRule pricing = this.matchPricingRule(pricingSchema, parcelSize);
		if (pricing != null) {
			fee = pricing.getBasePrice();
		}
		logger.info("RETURN calculateFee: pricingSchema {) - parcelSize {} - Return fee {}", 
				pricingSchema, parcelSize, fee);
		return fee;
	}
	
	public List<String> getReturnPricingTemplates(){
		return returnPricingRepo.getTemplates();
	}
	
	public List<ReturnPricingRule> filterPricingRules(
			String pricingTemplate,
			ParcelDimension parcelSize,
			int page, int size){		
		logger.info("filterPricingRules: pricingTemplate {} - parcelSize {} - page {}, size {}", 
				pricingTemplate, parcelSize, page, size);			
		final CriteriaBuilder cb = em.getCriteriaBuilder();
		final CriteriaQuery<ReturnPricingRule> query = cb.createQuery(ReturnPricingRule.class);		
		final Root<ReturnPricingRule> root = query.from(ReturnPricingRule.class);		
		List<Predicate> conditions = new ArrayList<Predicate>();
		if (!StringUtils.isEmpty(pricingTemplate)){
			conditions.add(cb.equal(root.get("templateName"), pricingTemplate));
		}
		if (parcelSize != null){
			conditions.add(cb.equal(root.get("parcelSize"), parcelSize));
		}
		
		query.select(root).where(cb.and(conditions.toArray(new Predicate[0])))
			.orderBy(cb.asc(root.get("ruleChainNo")));
		if ((page >= 0) && (size > 0)) {
			return em.createQuery(query)
				.setFirstResult((page) * size).setMaxResults(size)
				.getResultList();
		} else {
			return em.createQuery(query).getResultList();
		}
	}	
	
	public ReturnPricingRule savePricingRule(Long id, String templateName, 
			ParcelDimension parcelSize, Long basePrice, Double factor, Integer ruleChainNo) {
		ReturnPricingRule rule = returnPricingRepo.findOne(id);
		if (rule == null) {
			return null;
		}
		rule = this.setPricingRule(rule, templateName, parcelSize, basePrice, factor, ruleChainNo);
		return returnPricingRepo.save(rule);
	}
	
	private ReturnPricingRule setPricingRule(ReturnPricingRule rule, 
			String templateName, ParcelDimension parcelSize, Long basePrice, Double factor, Integer ruleChainNo) {
		rule.setTemplateName(templateName);
		rule.setParcelSize(parcelSize);
		rule.setBasePrice(basePrice);
		rule.setFactor(factor);
		if (ruleChainNo != null) {
			rule.setRuleChainNo(ruleChainNo);	
		}
		rule.setUpdatedBy(SecurityUtil.getCurrentUserName());
		return rule;
	}
}