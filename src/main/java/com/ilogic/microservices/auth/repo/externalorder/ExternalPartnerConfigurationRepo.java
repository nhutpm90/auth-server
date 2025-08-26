package com.ilogic.microservices.auth.repo.externalorder;

import java.util.List;

import org.springframework.data.repository.Repository;

import com.ilogic.microservices.auth.model.external.ExternalPartnerConfiguration;

public interface ExternalPartnerConfigurationRepo extends Repository<ExternalPartnerConfiguration, Long> {

	List<ExternalPartnerConfiguration> findByHubCode(String hubCode);
	
}
