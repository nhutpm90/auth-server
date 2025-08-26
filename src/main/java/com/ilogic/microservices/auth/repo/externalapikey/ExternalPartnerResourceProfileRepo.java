package com.ilogic.microservices.auth.repo.externalapikey;

import java.util.List;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;

import com.ilogic.microservices.auth.model.external.ExternalPartnerResourceProfile;

public interface ExternalPartnerResourceProfileRepo extends Repository<ExternalPartnerResourceProfile, Long> {

	@Query("SELECT t FROM ExternalPartnerResourceProfile t")
	List<ExternalPartnerResourceProfile> findAll();

	ExternalPartnerResourceProfile findOne(Long id);

	ExternalPartnerResourceProfile save(ExternalPartnerResourceProfile externalPartnerResourceProfile);

//	@Query("SELECT e FROM ExternalPartnerResourceProfile e WHERE e.profileCode = :profileCode")
//	ExternalPartnerResourceProfile findByProfileCode(@Param("profileCode") String profileCode);
}