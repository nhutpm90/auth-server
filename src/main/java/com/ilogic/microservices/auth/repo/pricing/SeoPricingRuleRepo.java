package com.ilogic.microservices.auth.repo.pricing;

import java.util.List;

import org.springframework.cache.annotation.CachePut;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;
import org.springframework.data.repository.query.Param;

import com.ilogic.microservices.auth.model.order.ParcelDimension;
import com.ilogic.microservices.auth.model.pricing.SeoPricingRule;
import com.ilogic.microservices.auth.model.pricing.MileType;
import com.ilogic.microservices.model.location.WardLevel;

/**
 * Apply cache for pricing rules
 */
public interface SeoPricingRuleRepo extends Repository<SeoPricingRule, Long> {
	SeoPricingRule findOne(Long id);
    
    //@CachePut(cacheNames = "SeoPricingRules")
	SeoPricingRule save(SeoPricingRule rule);  
    
    //@Cacheable("SeoPricingRules")
    @Query("SELECT t FROM SeoPricingRule t WHERE t.templateName = :templateName AND t.source = :source AND t.destination = :destination AND t.mileType = :mileType AND t.parcelSize = :parcelSize")
    List<SeoPricingRule> findMatchingRule(
    		@Param("templateName") String templateName,
    		@Param("source") String source,
    		@Param("destination") String destination,
    		@Param("mileType") MileType mileType,
    		@Param("parcelSize") ParcelDimension parcelSize);
    
    @Query("SELECT t FROM SeoPricingRule t WHERE t.templateName = :templateName AND t.mileType = :mileType AND t.parcelSize = :parcelSize AND t.wardLevel = :wardLevel")
    List<SeoPricingRule> findMatchingWardLevel(
    		@Param("templateName") String templateName,
    		@Param("mileType") MileType mileType,
    		@Param("parcelSize") ParcelDimension parcelSize,
    		@Param("wardLevel") WardLevel wardLevel);
    
    //@Cacheable("soPricingRules")
    @Query("SELECT t FROM SeoPricingRule t WHERE t.templateName = :templateName AND t.parcelSize = :parcelSize")
    List<SeoPricingRule> findSeoPricingRules(
    		@Param("templateName") String templateName,
    		@Param("parcelSize") ParcelDimension parcelSize);
}
