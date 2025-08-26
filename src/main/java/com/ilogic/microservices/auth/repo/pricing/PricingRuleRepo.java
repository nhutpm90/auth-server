package com.ilogic.microservices.auth.repo.pricing;

import java.util.List;

import org.springframework.cache.annotation.CachePut;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;
import org.springframework.data.repository.query.Param;

import com.ilogic.microservices.auth.model.ConditionType;
import com.ilogic.microservices.auth.model.VehicleType;
import com.ilogic.microservices.auth.model.order.ParcelDimension;
import com.ilogic.microservices.auth.model.pricing.PricingRule;
import com.ilogic.microservices.model.order.OrderType;

/**
 * Apply cache for pricing rules
 */
public interface PricingRuleRepo extends Repository<PricingRule, Long> {
    PricingRule findOne(Long id);
    
    //@CachePut(cacheNames = "pricingRules")
    PricingRule save(PricingRule rule);

    //@Cacheable("pricingRules")
    @Query("SELECT t FROM PricingRule t WHERE t.templateName = :templateName AND t.orderType = :orderType")
    List<PricingRule> findByOrderType(
    		@Param("templateName") String templateName,
    		@Param("orderType") OrderType orderType, 
            Sort sortCriteria);  
    
    //@Cacheable("pricingRules")
    @Query("SELECT t FROM PricingRule t WHERE t.templateName = :templateName AND t.orderType = :orderType AND t.parcelSize = :size")
    List<PricingRule> findByOrderTypeAndSize(
    		@Param("templateName") String templateName,
    		@Param("orderType") OrderType orderType, 
    		@Param("size") ParcelDimension size, 
            Sort sortCriteria); 
    
    //@Cacheable("pricingRules")
    @Query("SELECT t FROM PricingRule t WHERE t.templateName = :templateName AND t.orderType = :orderType AND t.parcelSize = :size AND t.vehicles like %:vehicleType%")
    List<PricingRule> findByOrderTypeAndVehicleTypeAndSize(
    		@Param("templateName") String templateName,
    		@Param("orderType") OrderType orderType, 
    		@Param("vehicleType") VehicleType vehicleType,
    		@Param("size") ParcelDimension size, 
            Sort sortCriteria);  
    
    @Query("SELECT t FROM PricingRule t WHERE t.templateName = :templateName AND t.orderType = :orderType AND t.parcelSize = :size AND t.vehicles like %:vehicles% AND t.conditionType = :cond")
    List<PricingRule> findMatchingRule(
    		@Param("templateName") String templateName,
    		@Param("orderType") OrderType orderType,
    		@Param("size") ParcelDimension size,
    		@Param("vehicles") String vehicles,
    		@Param("cond") ConditionType cond); 
}
