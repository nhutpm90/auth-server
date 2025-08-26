package com.ilogic.microservices.auth.repo.pricing;

import java.util.List;

import org.springframework.cache.annotation.CachePut;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;
import org.springframework.data.repository.query.Param;

import com.ilogic.microservices.auth.model.order.ParcelDimension;
import com.ilogic.microservices.auth.model.pricing.EoPricingRule;
import com.ilogic.microservices.auth.model.pricing.MileType;
import com.ilogic.microservices.model.location.WardLevel;

/**
 * Apply cache for pricing rules
 */
public interface EoPricingRuleRepo extends Repository<EoPricingRule, Long> {
	EoPricingRule findOne(Long id);
    
    //@CachePut(cacheNames = "eoPricingRules")
	EoPricingRule save(EoPricingRule rule);  
    
    //@Cacheable("eoPricingRules")
    @Query("SELECT t FROM EoPricingRule t WHERE t.templateName = :templateName AND t.source = :source AND t.destination = :destination AND t.mileType = :mileType AND t.parcelSize = :parcelSize")
    List<EoPricingRule> findMatchingRule(
    		@Param("templateName") String templateName,
    		@Param("source") String source,
    		@Param("destination") String destination,
    		@Param("mileType") MileType mileType,
    		@Param("parcelSize") ParcelDimension parcelSize);
    
    @Query("SELECT t FROM EoPricingRule t WHERE t.templateName = :templateName AND t.source = :source AND t.destination = :destination AND t.mileType = :mileType AND t.parcelSize = :parcelSize AND t.wardLevel = :wardLevel")
    List<EoPricingRule> findMatchingWardLevel(
    		@Param("templateName") String templateName,
    		@Param("source") String source,
    		@Param("destination") String destination,
    		@Param("mileType") MileType mileType,
    		@Param("parcelSize") ParcelDimension parcelSize,
    		@Param("wardLevel") WardLevel wardLevel);
    
    //@Cacheable("soPricingRules")
    @Query("SELECT t FROM EoPricingRule t WHERE t.templateName = :templateName AND t.source = :source AND t.destination = :destination AND t.parcelSize = :parcelSize")
    List<EoPricingRule> findEoPricingRules(
    		@Param("templateName") String templateName,
    		@Param("source") String source,
    		@Param("destination") String destination,
    		@Param("parcelSize") ParcelDimension parcelSize);
}
