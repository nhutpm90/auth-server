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

import com.ilogic.microservices.auth.model.pricing.SmsPricingRule;
import com.ilogic.microservices.auth.repo.pricing.SmsPricingRuleRepo;
import com.ilogic.microservices.auth.util.SecurityUtil;

@Service
public class SmsPricingRuleService {
	private static Logger logger = 
			LoggerFactory.getLogger(SmsPricingRuleService.class);
	
	@Autowired
	private SmsPricingRuleRepo smsPricingRepo;
		
	@PersistenceContext
	private EntityManager em;	
	
	public List<SmsPricingRule> getPricingRules(
			String templateName){
		Sort cri = new Sort(Sort.Direction.ASC, "ruleChainNo");
		return smsPricingRepo.findPricingRule(templateName, cri);
	}
	
	public SmsPricingRule matchPricingRule(String templateName){
		List<SmsPricingRule> lst = this.getPricingRules(templateName);
		if (lst.size() > 0) {
			return lst.get(0);
		}
		return null;
	}
	
	public long calculateFee(String pricingSchema, int countSms){
		long fee = 0;
		SmsPricingRule pricing = this.matchPricingRule(pricingSchema);
		if (pricing != null) {
			fee = pricing.getBasePrice() * countSms;
		}
		logger.info("SMS calculateFee: pricingSchema {} - countSms {} - SMS fee {}", 
				pricingSchema, countSms, fee);
		return fee;
	}
	
	public SmsPricingRule savePricingRule(Long id, String templateName, 
			Long basePrice, Double factor, Integer ruleChainNo) {
		SmsPricingRule rule = smsPricingRepo.findOne(id);
		if (rule == null) {
			return null;
		}
		rule = this.setPricingRule(rule, templateName, basePrice, factor, ruleChainNo);
		return smsPricingRepo.save(rule);
	}
	
	private SmsPricingRule setPricingRule(SmsPricingRule rule, 
			String templateName, Long basePrice, Double factor, Integer ruleChainNo) {
		rule.setTemplateName(templateName);
		rule.setBasePrice(basePrice);
		rule.setFactor(factor);
		if (ruleChainNo != null) {
			rule.setRuleChainNo(ruleChainNo);	
		}
		rule.setUpdatedBy(SecurityUtil.getCurrentUserName());
		return rule;
	}	
	
	public List<String> getSmsPricingTemplates(){
		return smsPricingRepo.getTemplates();
	}
	
	public List<SmsPricingRule> filterPricingRules(
			String pricingTemplate,
			int page, int size){		
		logger.info("filterPricingRules: pricingTemplate {} - page {}, size {}", 
				pricingTemplate, page, size);			
		final CriteriaBuilder cb = em.getCriteriaBuilder();
		final CriteriaQuery<SmsPricingRule> query = cb.createQuery(SmsPricingRule.class);		
		final Root<SmsPricingRule> root = query.from(SmsPricingRule.class);		
		List<Predicate> conditions = new ArrayList<Predicate>();
		if (!StringUtils.isEmpty(pricingTemplate)){
			conditions.add(cb.equal(root.get("templateName"), pricingTemplate));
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
}