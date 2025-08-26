package com.ilogic.microservices.auth.repo.externalorder;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.ilogic.microservices.auth.model.external.ExternalOrderStatusMapping;

@Repository
public interface ExternalOrderStatusMappingRepo extends JpaRepository<ExternalOrderStatusMapping, Long> {
	List<ExternalOrderStatusMapping> findByExternalApiKeyId(Long id);
}