package com.ilogic.microservices.auth.repo.externalapikey;

import java.util.List;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

import com.ilogic.microservices.auth.model.external.ExternalApiKey;
import com.ilogic.microservices.auth.model.order.OrderBooking;

public interface ExternalApiKeyRepo extends Repository<ExternalApiKey, Long> {
	ExternalApiKey findOne(Long id);
	ExternalApiKey save(ExternalApiKey externalApiKey);
	
	@Transactional
	@Query("DELETE FROM ExternalApiKey e WHERE e.serviceId = :serviceId and e.apiKey = :apiKey")
	Long delete(@Param("serviceId") String serviceId, @Param("apiKey") String apiKey);
	
	@Query("SELECT e FROM ExternalApiKey e WHERE e.serviceId = :serviceId")
	ExternalApiKey findByServiceId(@Param("serviceId") String serviceId); 		

	@Query("SELECT e FROM ExternalApiKey e WHERE e.apiKey = :apiKey")
	ExternalApiKey findByApiKey(@Param("apiKey") String apiKey); 	
	
	@Query("SELECT e FROM ExternalApiKey e WHERE e.isActive = true AND e.lockerReport = :lockerReport")
	List<ExternalApiKey> findActiveByLockerReport(@Param("lockerReport") boolean lockerReport); 	
	
	@Query("SELECT e FROM ExternalApiKey e WHERE e.isActive = true")
	List<ExternalApiKey> findActive(); 	

	@Query("SELECT COUNT(e) FROM ExternalApiKey e WHERE e.serviceId = :serviceId")
	Long countByServiceId(@Param("serviceId") String serviceId);
	
	@Query("SELECT e FROM ExternalApiKey e WHERE e.serviceId = :serviceId")
	List<ExternalApiKey> getExternalApiKeyByServiceId(@Param("serviceId") String serviceId);
	
	@Query("SELECT e FROM ExternalApiKey e LEFT JOIN FETCH e.customConfigs WHERE e.serviceId = :serviceId")
	ExternalApiKey findByServiceIdNew(@Param("serviceId") String serviceId);
	
	@Query("SELECT o FROM ExternalApiKey o JOIN o.instantOrderHubCodes t WHERE t = :hubCode")
	List<ExternalApiKey> findInstantOrderServiceByHubCode(@Param("hubCode") String hubCode);
	
//	@Query("SELECT o FROM ExternalApiKey o JOIN o.partnerHubProfiles t WHERE t = :profile")
//    List<ExternalApiKey> findByPartnerHubProfile(@Param("profile") String profile);
	
}
