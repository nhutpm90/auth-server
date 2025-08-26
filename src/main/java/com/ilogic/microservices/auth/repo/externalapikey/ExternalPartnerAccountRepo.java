package com.ilogic.microservices.auth.repo.externalapikey;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;
import org.springframework.data.repository.query.Param;

import com.ilogic.microservices.auth.model.external.ExternalPartnerAccount;

public interface ExternalPartnerAccountRepo extends Repository<ExternalPartnerAccount, Long> {
	
	ExternalPartnerAccount findOne(Long id);
	
	ExternalPartnerAccount save(ExternalPartnerAccount externalPartnerAccount);
	
	@Query("SELECT t FROM ExternalPartnerAccount t WHERE UPPER(t.username) = UPPER(:username)")
	ExternalPartnerAccount findByUsername(@Param("username") String username);
}
