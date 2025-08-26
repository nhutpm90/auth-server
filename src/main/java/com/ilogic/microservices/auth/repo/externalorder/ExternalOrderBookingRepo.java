package com.ilogic.microservices.auth.repo.externalorder;

import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;
import org.springframework.data.repository.query.Param;

import com.ilogic.microservices.auth.model.external.ExternalOrderBooking;

public interface ExternalOrderBookingRepo extends Repository<ExternalOrderBooking, Long> {

	ExternalOrderBooking findOne(Long id);
	
	@Modifying(clearAutomatically = true)
	ExternalOrderBooking save(ExternalOrderBooking externalOrderBooking);
	
	@Query("SELECT e FROM ExternalOrderBooking e WHERE e.serviceId = :serviceId and e.trackingCode = :trackingCode")
	ExternalOrderBooking findByServiceIdOrderIdAndPhoneNumber(@Param("serviceId") String serviceId, @Param("trackingCode") String trackingCode);
	
	@Query("SELECT e FROM ExternalOrderBooking e WHERE e.serviceId = :serviceId and e.trackingCode = :trackingCode")
	ExternalOrderBooking findByServiceIdOrderId(@Param("serviceId") String serviceId, @Param("trackingCode") String trackingCode);	
	
	@Query("SELECT e FROM ExternalOrderBooking e WHERE e.trackingCode = :trackingCode")
	ExternalOrderBooking findByTrackingCode(@Param("trackingCode") String trackingCode);	
	
	@Query("SELECT e FROM ExternalOrderBooking e LEFT JOIN e.orderBooking o WHERE o.orderCode = :orderCode")
	ExternalOrderBooking findByOrderCode(@Param("orderCode") String orderCode);	
	
	@Query("SELECT e FROM ExternalOrderBooking e LEFT JOIN e.orderBooking o JOIN FETCH e.partials WHERE o.orderCode = :orderCode")
	ExternalOrderBooking findByOrderCodeWithPartials(@Param("orderCode") String orderCode);	
}
