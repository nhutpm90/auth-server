package com.ilogic.microservices.auth.repo.externalorder;

import java.util.List;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;
import org.springframework.data.repository.query.Param;

import com.ilogic.microservices.auth.model.audit.ExternalOrderTrackingApi;
import com.ilogic.microservices.auth.model.audit.ExternalOrderTrackingType;
import com.ilogic.microservices.auth.model.audit.ExternalOrderTriggerType;
import com.ilogic.microservices.auth.model.order.OrderBooking;

public interface ExternalOrderTrackingApiRepo extends Repository<ExternalOrderTrackingApi, Long> {

	ExternalOrderTrackingApi findOne(Long id);
	
	ExternalOrderTrackingApi save(ExternalOrderTrackingApi externalOrderTrackingApi);
	
	@Query("SELECT t FROM ExternalOrderTrackingApi t WHERE UPPER(t.orderCode) = UPPER(:orderCode) AND t.trackingType = :trackingType")
	List<ExternalOrderTrackingApi> findTrackingApi(
			@Param("orderCode") String orderCode,
			@Param("trackingType") ExternalOrderTrackingType trackingType);
	
	@Query("SELECT t FROM ExternalOrderTrackingApi t WHERE UPPER(t.orderCode) = UPPER(:orderCode) AND t.trackingType = :trackingType AND t.triggerType = :triggerType")
	List<ExternalOrderTrackingApi> findTrackingApi(
			@Param("orderCode") String orderCode,
			@Param("trackingType") ExternalOrderTrackingType trackingType,
			@Param("triggerType") ExternalOrderTriggerType triggerType);
	
	@Query("SELECT t FROM ExternalOrderTrackingApi t WHERE UPPER(t.orderCode) = UPPER(:orderCode) AND t.trackingType = :trackingType")
	List<ExternalOrderTrackingApi> findSubmitApi(
			@Param("orderCode") String orderCode,
			@Param("trackingType") ExternalOrderTrackingType trackingType);
}
