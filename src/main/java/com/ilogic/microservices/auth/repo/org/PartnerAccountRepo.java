package com.ilogic.microservices.auth.repo.org;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;
import org.springframework.data.repository.query.Param;

import com.ilogic.microservices.auth.model.org.PartnerAccount;

public interface PartnerAccountRepo extends Repository<PartnerAccount, Long> {
	PartnerAccount findOne(Long id);    
	PartnerAccount save(PartnerAccount account);
	
    @Query("SELECT pa FROM PartnerAccount pa WHERE pa.serviceId = :serviceId")
    PartnerAccount findByServiceId(
    		@Param("serviceId") String serviceId);  
    
    @Query("SELECT pa FROM PartnerAccount pa WHERE pa.partnerName = :partnerName")
    PartnerAccount findByPartnerName(
    		@Param("partnerName") String partnerName);  

}
