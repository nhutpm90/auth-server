package com.ilogic.microservices.auth.repo.pricing;

import java.util.List;

import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;
import org.springframework.data.repository.query.Param;

import com.ilogic.microservices.auth.model.order.ParcelDimension;
import com.ilogic.microservices.auth.model.pricing.ReturnPricingRule;

public interface ReturnPricingRuleRepo extends Repository<ReturnPricingRule, Long> {
	ReturnPricingRule findOne(Long id);    
	ReturnPricingRule save(ReturnPricingRule rule);
	
    @Query("SELECT r FROM ReturnPricingRule r WHERE r.templateName = :templateName AND r.parcelSize = :parcelSize")
    List<ReturnPricingRule> findPricingRule(
    		@Param("templateName") String templateName,
    		@Param("parcelSize") ParcelDimension parcelSize,
            Sort sortCriteria);   
    
    @Query("SELECT DISTINCT(r.templateName) FROM ReturnPricingRule r")
    List<String> getTemplates();
}
