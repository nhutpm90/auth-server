package com.ilogic.microservices.auth.repo.externalorder;

import java.util.List;

import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;
import org.springframework.data.repository.query.Param;

import com.ilogic.microservices.auth.model.external.ExternalOrderTracking;

public interface ExternalOrderTrackingRepo extends Repository<ExternalOrderTracking, Long> {

	ExternalOrderTracking findOne(Long id);
	ExternalOrderTracking save(ExternalOrderTracking externalOrderTracking);
	
	@Query("SELECT e FROM ExternalOrderTracking e WHERE e.trackingCode = :trackingCode")
	List<ExternalOrderTracking> findByTrackingCode(@Param("trackingCode") String trackingCode, Sort sort);
	
	@Query("SELECT e FROM ExternalOrderTracking e WHERE e.serviceId = :serviceId")
	List<ExternalOrderTracking> findByServiceId(@Param("serviceId") String serviceId, Pageable page);
	
	@Query("SELECT e FROM ExternalOrderTracking e WHERE e.trackingNumber = :trackingNumber")
	ExternalOrderTracking findByTrackingNumber(@Param("trackingNumber") String trackingNumber);

	@Query("SELECT e FROM ExternalOrderTracking e WHERE e.orderCode = :orderCode")
	ExternalOrderTracking findByOrderCode(@Param("orderCode") String orderCode);

}
