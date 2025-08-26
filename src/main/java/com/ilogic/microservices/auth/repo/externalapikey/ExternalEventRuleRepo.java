package com.ilogic.microservices.auth.repo.externalapikey;

import java.util.List;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;
import org.springframework.data.repository.query.Param;

import com.ilogic.microservices.auth.model.external.ExternalEventRule;

public interface ExternalEventRuleRepo extends Repository<ExternalEventRule, Long> {
	ExternalEventRule findOne(Long id);
	ExternalEventRule save(ExternalEventRule eventRule);
	
	@Query("SELECT e FROM ExternalEventRule e WHERE e.serviceId = :serviceId")
	List<ExternalEventRule> findByServiceId(
			@Param("serviceId") String serviceId); 	
	
	@Query("SELECT e FROM ExternalEventRule e WHERE e.serviceId = :serviceId AND e.isActive = true")
	List<ExternalEventRule> findActiveByServiceId(
			@Param("serviceId") String serviceId); 	
	
	@Query("SELECT e FROM ExternalEventRule e WHERE e.serviceId = :serviceId AND e.day = :day")
	ExternalEventRule findByServiceIdAndDay(
			@Param("serviceId") String serviceId,
			@Param("day") int day); 

	@Query("SELECT e FROM ExternalEventRule e WHERE e.serviceId = :serviceId AND e.isActive = true AND e.day = :day")
	ExternalEventRule findActiveByServiceIdAndDay(
			@Param("serviceId") String serviceId,
			@Param("day") int day); 	
}
