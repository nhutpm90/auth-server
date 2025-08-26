package com.ilogic.microservices.auth.repo.externalorder;

import java.util.List;

import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;
import org.springframework.data.repository.query.Param;

import com.ilogic.microservices.auth.model.external.ExternalPaymentRule;

public interface ExternalPaymentRuleRepo extends Repository<ExternalPaymentRule, Long> {

	ExternalPaymentRule findOne(Long id);
	
	@Modifying(clearAutomatically = true)
	ExternalPaymentRule save(ExternalPaymentRule externalPaymentRule);
	
	@Query("SELECT e FROM ExternalPaymentRule e WHERE e.serviceId = :serviceId")
	List<ExternalPaymentRule> findPaymentRuleByServiceId(@Param("serviceId") String serviceId);
	
	@Query("SELECT e FROM ExternalPaymentRule e WHERE "
			+ "e.serviceId = :serviceId and e.paymentProvider = :paymentProvider and "
			+ "e.paymentMethod = :paymentMethod and e.ruleType = :ruleType")
	ExternalPaymentRule findPaymentRuleByServiceId(@Param("serviceId") String serviceId,
			@Param("paymentProvider") String paymentProvider, @Param("paymentMethod") String paymentMethod,
			@Param("ruleType") String ruleType);
}
