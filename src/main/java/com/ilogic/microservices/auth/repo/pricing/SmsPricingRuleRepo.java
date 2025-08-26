package com.ilogic.microservices.auth.repo.pricing;

import java.util.List;

import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;
import org.springframework.data.repository.query.Param;

import com.ilogic.microservices.auth.model.pricing.SmsPricingRule;

public interface SmsPricingRuleRepo extends Repository<SmsPricingRule, Long> {
	SmsPricingRule findOne(Long id);    
	SmsPricingRule save(SmsPricingRule rule);
	
    @Query("SELECT s FROM SmsPricingRule s WHERE s.templateName = :templateName")
    List<SmsPricingRule> findPricingRule(
    		@Param("templateName") String templateName,
            Sort sortCriteria);   
    
    @Query("SELECT DISTINCT(s.templateName) FROM SmsPricingRule s")
    List<String> getTemplates();
}
