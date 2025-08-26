package com.ilogic.microservices.auth.repo.externalapikey;

import org.springframework.data.repository.Repository;
import com.ilogic.microservices.auth.model.external.ExternalPartnerCustomConfig;

public interface ExternalPartnerCustomConfigRepo extends Repository<ExternalPartnerCustomConfig, Long> {
	ExternalPartnerCustomConfig findOne(Long id);
	
	ExternalPartnerCustomConfig save(ExternalPartnerCustomConfig externalPartnerCustomConfig);
}
