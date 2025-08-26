package com.ilogic.microservices.auth.repo.pricing;

import java.util.List;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;
import org.springframework.data.repository.query.Param;

import com.ilogic.microservices.auth.model.order.ParcelDimension;
import com.ilogic.microservices.auth.model.pricing.MileType;
import com.ilogic.microservices.auth.model.pricing.SoPricingRule;

/**
 * Apply cache for pricing rules
 */
public interface SoPricingRuleRepo extends Repository<SoPricingRule, Long> {
	SoPricingRule findOne(Long id);
    
    SoPricingRule save(SoPricingRule rule);  
    
    @Query("SELECT t FROM SoPricingRule t WHERE t.templateName = :templateName AND t.source = :source AND t.destination = :destination AND t.mileType = :mileType AND t.parcelSize = :parcelSize")
    List<SoPricingRule> findMatchingRule(
    		@Param("templateName") String templateName,
    		@Param("source") String source,
    		@Param("destination") String destination,
    		@Param("mileType") MileType mileType,
    		@Param("parcelSize") ParcelDimension parcelSize);
    
    //@Cacheable("soPricingRules")
    @Query("SELECT t FROM SoPricingRule t WHERE t.templateName = :templateName AND t.source = :source AND t.destination = :destination AND t.parcelSize = :parcelSize")
    List<SoPricingRule> findSoPricingRules(
    		@Param("templateName") String templateName,
    		@Param("source") String source,
    		@Param("destination") String destination,
    		@Param("parcelSize") ParcelDimension parcelSize);
}
