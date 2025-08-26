package com.ilogic.microservices.auth.repo.pricing;

import java.util.List;

import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;
import org.springframework.data.repository.query.Param;

import com.ilogic.microservices.auth.model.BoxSize;
import com.ilogic.microservices.auth.model.ConditionType;
import com.ilogic.microservices.auth.model.LocationType;
import com.ilogic.microservices.auth.model.pricing.BoxPricingRule;
import com.ilogic.microservices.auth.model.pricing.BoxPricingType;

public interface BoxPricingRuleRepo extends Repository<BoxPricingRule, Long> {
	BoxPricingRule findOne(Long id);    
    //@CachePut(cacheNames = "boxPricingRules")
	BoxPricingRule save(BoxPricingRule rule);
	
    //@Cacheable("boxPricingRules")
    @Query("SELECT r FROM BoxPricingRule r WHERE r.templateName = :templateName AND r.pricingType = :pricingType AND r.boxSize = :boxSize")
    List<BoxPricingRule> findPricingRule(
    		@Param("templateName") String templateName,
    		@Param("boxSize") BoxSize boxSize, 
    		@Param("pricingType") BoxPricingType pricingType, 
            Sort sortCriteria);  
	
    //@Cacheable("boxPricingRules")
    @Query("SELECT r FROM BoxPricingRule r WHERE r.templateName = :templateName AND r.pricingType = :pricingType AND r.locationType = :locationType AND r.boxSize = :boxSize")
    List<BoxPricingRule> findPricingRule(
    		@Param("templateName") String templateName,
    		@Param("locationType") LocationType locationType, 
    		@Param("boxSize") BoxSize boxSize, 
    		@Param("pricingType") BoxPricingType pricingType, 
            Sort sortCriteria);  
    
    //@Cacheable("boxPricingRules")
    @Query("SELECT r FROM BoxPricingRule r WHERE r.templateName = :templateName AND r.pricingType = :pricingType AND r.locationType = :locationType AND r.boxSize = :boxSize AND r.conditionType = :conditionType")
    List<BoxPricingRule> findPricingRule(
    		@Param("templateName") String templateName,
    		@Param("locationType") LocationType locationType, 
    		@Param("boxSize") BoxSize boxSize, 
    		@Param("conditionType") ConditionType conditionType, 
    		@Param("pricingType") BoxPricingType pricingType, 
            Sort sortCriteria);  
    
    //@Cacheable("boxPricingRules")
    @Query("SELECT r FROM BoxPricingRule r WHERE r.templateName = :templateName AND r.pricingType = :pricingType AND r.locationType = :locationType AND r.boxSize = :boxSize AND r.conditionType = :conditionType AND r.hourLimit = :hourLimit")
    List<BoxPricingRule> findPricingRule(
    		@Param("templateName") String templateName,
    		@Param("locationType") LocationType locationType, 
    		@Param("boxSize") BoxSize boxSize, 
    		@Param("conditionType") ConditionType conditionType, 
    		@Param("pricingType") BoxPricingType pricingType, 
    		@Param("hourLimit") Long hourLimit, 
            Sort sortCriteria);  
    
    @Query("SELECT r FROM BoxPricingRule r WHERE r.templateName = :templateName AND r.pricingType = :pricingType AND r.locationType = :locationType AND r.boxSize = :boxSize AND r.conditionType = :conditionType AND r.hourLimit >= :usedHours")
    List<BoxPricingRule> matchPricingRule(
    		@Param("templateName") String templateName,
    		@Param("locationType") LocationType locationType, 
    		@Param("boxSize") BoxSize boxSize, 
    		@Param("conditionType") ConditionType conditionType, 
    		@Param("pricingType") BoxPricingType pricingType, 
    		@Param("usedHours") Long usedHours, 
            Sort sortCriteria);  
    
    @Query("SELECT DISTINCT(r.templateName) FROM BoxPricingRule r")
    List<String> getTemplates();
    
    @Query("SELECT r FROM BoxPricingRule r WHERE r.templateName = :templateName AND r.pricingType = :pricingType")
    List<BoxPricingRule> findPricingRule(
    		@Param("templateName") String templateName,
    		@Param("pricingType") BoxPricingType pricingType, 
            Sort sortCriteria);  
}
