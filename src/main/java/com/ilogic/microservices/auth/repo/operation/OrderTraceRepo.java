package com.ilogic.microservices.auth.repo.operation;


import java.util.Date;
import java.util.List;

import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.ilogic.microservices.auth.model.operation.OrderTrace;
import com.ilogic.microservices.auth.model.order.OrderBooking;
import com.ilogic.microservices.model.order.OrderStatus;
import com.ilogic.microservices.model.order.OrderType;


public interface OrderTraceRepo extends JpaRepository<OrderTrace, Long>  {

	List<OrderTrace> findAll(Specification<OrderTrace> spec, Pageable page);
	
	@Query("SELECT trace FROM OrderTrace trace WHERE trace.traceCode =:traceCode ")
	OrderTrace findOrderTraceByTraceCode(@Param("traceCode")String traceCode);
	
	@Query("SELECT o FROM OrderBooking o "
			+ "WHERE o.orderType = :orderType AND o.orderStatus= :orderStatus AND o.updated <= :limitTime and NOT EXISTS( SELECT t FROM OrderTrace t JOIN t.order tor WHERE tor.id = o.id ) " )
	List<OrderBooking> findPendingOrderInDelivery(
			@Param("orderType")OrderType orderType,
			@Param("orderStatus")OrderStatus orderStatus,
			@Param("limitTime") Date limitTime, 
			Pageable pageRequest);
}