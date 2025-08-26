package com.ilogic.microservices.auth.repo.externalorder;

import java.util.List;

import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

import com.ilogic.microservices.auth.model.audit.ExternalOrderSchedulingCache;
import com.ilogic.microservices.auth.model.audit.ExternalOrderTrackingApi;
import com.ilogic.microservices.auth.model.audit.ExternalOrderTrackingApiCache;
import com.ilogic.microservices.auth.model.audit.ExternalOrderTrackingType;
import com.ilogic.microservices.auth.model.audit.ExternalOrderTriggerType;
import com.ilogic.microservices.auth.model.order.OrderBooking;

public interface ExternalOrderSchedulingCacheRepo extends Repository<ExternalOrderSchedulingCache, Long> {

	ExternalOrderSchedulingCache findOne(Long id);
	
	ExternalOrderSchedulingCache save(ExternalOrderSchedulingCache externalOrderSchedulingCache);
	
	@Query("SELECT t FROM ExternalOrderSchedulingCache t WHERE t.orderCode = :orderCode")
	ExternalOrderSchedulingCache findByOrderCode(@Param("orderCode") String orderCode);
//	
//	@Query("SELECT t FROM ExternalOrderTrackingApiCache t")
//	List<ExternalOrderTrackingApiCache> findAllTrackingApi();
//	
//	@Query("SELECT t FROM ExternalOrderTrackingApiCache t WHERE t.success = false")
//	List<ExternalOrderTrackingApiCache> findFailedTrackingApi();
////	
////	@Query("SELECT t FROM ExternalOrderTrackingApi t WHERE UPPER(t.orderCode) = UPPER(:orderCode) AND t.trackingType = :trackingType AND t.triggerType = :triggerType")
////	List<ExternalOrderTrackingApi> findTrackingApi(
////			@Param("orderCode") String orderCode,
////			@Param("trackingType") ExternalOrderTrackingType trackingType,
////			@Param("triggerType") ExternalOrderTriggerType triggerType);
////	
////	@Query("SELECT t FROM ExternalOrderTrackingApi t WHERE UPPER(t.orderCode) = UPPER(:orderCode) AND t.trackingType = :trackingType")
////	List<ExternalOrderTrackingApi> findSubmitApi(
////			@Param("orderCode") String orderCode,
////			@Param("trackingType") ExternalOrderTrackingType trackingType);
//
//	@Modifying
//	@Transactional
//	@Query("delete from ExternalOrderTrackingApiCache t where t.trackingId = :trackingId")
//	void deleteByTrackingId(@Param("trackingId") Long trackingId);
}
