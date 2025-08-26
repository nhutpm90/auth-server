package com.ilogic.microservices.auth.repo.externalapikey;

import java.util.List;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;
import org.springframework.data.repository.query.Param;

import com.ilogic.microservices.auth.model.external.ExternalPartnerHub;

public interface ExternalPartnerHubRepo extends Repository<ExternalPartnerHub, Long> {
	
	ExternalPartnerHub findOne(Long id);
	ExternalPartnerHub save(ExternalPartnerHub externalPartnerHub);
	
	@Query("SELECT e FROM ExternalPartnerHub e WHERE e.hubCode = :hubCode")
	List<ExternalPartnerHub> findByHubCode(@Param("hubCode") String hubCode); 
}