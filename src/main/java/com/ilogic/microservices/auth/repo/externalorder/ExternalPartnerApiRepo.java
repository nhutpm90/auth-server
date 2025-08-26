package com.ilogic.microservices.auth.repo.externalorder;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.ilogic.microservices.auth.model.external.ExternalPartnerApi;
import com.ilogic.microservices.auth.model.external.ExternalPartnerApiType;

@Repository
public interface ExternalPartnerApiRepo extends JpaRepository<ExternalPartnerApi, Long> {
	
	List<ExternalPartnerApi> findByExternalApiKeyId(Long id);
	
	List<ExternalPartnerApi> findByExternalApiKeyIdAndType(Long id, ExternalPartnerApiType type);
}