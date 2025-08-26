package com.ilogic.microservices.auth.repo.externalapikey;

import java.util.List;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;
import org.springframework.data.repository.query.Param;

import com.ilogic.microservices.auth.model.external.ExternalApiKey;
import com.ilogic.microservices.auth.model.external.ExternalHubProfileType;
import com.ilogic.microservices.auth.model.external.ExternalPartnerHubProfile;

public interface ExternalPartnerHubProfileRepo extends Repository<ExternalPartnerHubProfile, Long> {

	@Query("SELECT t FROM ExternalPartnerHubProfile t")
	List<ExternalPartnerHubProfile> findAll();

	ExternalPartnerHubProfile findOne(Long id);

	ExternalPartnerHubProfile save(ExternalPartnerHubProfile externalPartnerHubProfile);

	@Query("SELECT e FROM ExternalPartnerHubProfile e WHERE e.profileCode = :profileCode")
	ExternalPartnerHubProfile findByProfileCode(@Param("profileCode") String profileCode);
	
	@Query("SELECT e FROM ExternalPartnerHubProfile e JOIN e.hubCodes t WHERE e.serviceId = :serviceId AND e.profileType = :profileType AND t = :hubCode")
	List<ExternalPartnerHubProfile> findByHubCode(@Param("serviceId") String serviceId,
			@Param("profileType") ExternalHubProfileType profileType,
			@Param("hubCode") String hubCode);
	
//	@Query("SELECT o FROM ExternalApiKey o JOIN o.instantOrderHubCodes t WHERE t = :hubCode")
//	List<ExternalApiKey> findInstantOrderServiceByHubCode(@Param("hubCode") String hubCode);
}