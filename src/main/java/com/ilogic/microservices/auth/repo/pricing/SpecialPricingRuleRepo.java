package com.ilogic.microservices.auth.repo.pricing;

import java.util.List;

import org.springframework.cache.annotation.CachePut;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;
import org.springframework.data.repository.query.Param;

import com.ilogic.microservices.auth.model.pricing.SpecialPricingRule;

/**
 * Apply cache for special pricing rules.
 *
 */
public interface SpecialPricingRuleRepo extends Repository<SpecialPricingRule, Long> {
	SpecialPricingRule findOne(Long id);
	
    //@CachePut(cacheNames = "specialPricingRules")
	SpecialPricingRule save(SpecialPricingRule rule);
	
	//@Cacheable("specialPricingRules")
	@Query("SELECT t FROM SpecialPricingRule t")
	List<SpecialPricingRule> findAll(Sort sort);

	//@Cacheable("specialPricingRules")
    @Query("SELECT t FROM SpecialPricingRule t WHERE t.ruleName like %:ruleName%")
    List<SpecialPricingRule> findByRuleName(@Param("ruleName") String ruleName, Sort sort);     
}
