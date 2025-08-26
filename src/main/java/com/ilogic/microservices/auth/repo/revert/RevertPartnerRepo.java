package com.ilogic.microservices.auth.repo.revert;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;
import org.springframework.data.repository.query.Param;

import com.ilogic.microservices.auth.model.revert.RevertPartner;

public interface RevertPartnerRepo extends Repository<RevertPartner, Long> {
	RevertPartner findOne(Long id);    
	RevertPartner save(RevertPartner revertPartner);
	
    @Query("SELECT r FROM RevertPartner r JOIN r.location l WHERE r.serviceId = :serviceId AND l.id = :locationId")
    RevertPartner findRevertLocation(
    		@Param("serviceId") String serviceId,
    		@Param("locationId") Long locationId);  
}
