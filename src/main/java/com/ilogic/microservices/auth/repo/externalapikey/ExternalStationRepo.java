package com.ilogic.microservices.auth.repo.externalapikey;

import java.util.List;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;
import org.springframework.data.repository.query.Param;

import com.ilogic.microservices.auth.model.external.ExternalStation;

public interface ExternalStationRepo extends Repository<ExternalStation, Long> {
	ExternalStation findOne(Long id);
	ExternalStation save(ExternalStation station);
	
	@Query("SELECT e FROM ExternalStation e WHERE e.serviceId = :serviceId")
	List<ExternalStation> findByServiceId(
			@Param("serviceId") String serviceId); 	

	@Query("SELECT e FROM ExternalStation e WHERE e.serviceId = :serviceId AND e.hubCode = :hubCode")
	ExternalStation findByServiceIdAndHubCode(
			@Param("serviceId") String serviceId,
			@Param("hubCode") String hubCode); 	
}
