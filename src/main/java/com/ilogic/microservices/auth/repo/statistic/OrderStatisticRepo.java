package com.ilogic.microservices.auth.repo.statistic;

import java.util.Date;
import java.util.List;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;
import org.springframework.data.repository.query.Param;

import com.ilogic.microservices.auth.model.order.OrderBooking;
import com.ilogic.microservices.auth.model.wrapper.StatisticWrapper;
import com.ilogic.microservices.model.order.OrderStatus;
import com.ilogic.microservices.model.order.OrderType;

public interface OrderStatisticRepo extends Repository<OrderBooking, Long> {	
	@Query(" SELECT new com.ilogic.microservices.auth.model.wrapper.StatisticWrapper(o.orderStatus, count(o)) FROM OrderBooking o WHERE o.createdBy = :serviceId AND o.dropOffHubCode = :dropoffHubCode AND (DATE(o.created) BETWEEN :fromDate AND :toDate) GROUP BY o.orderStatus ")
 	public List<StatisticWrapper> countOrderByDropoffHub(
 			@Param("serviceId")String serviceId,
 			@Param("fromDate")Date fromDate, 
 			@Param("toDate")Date toDate,
 			@Param("dropoffHubCode")String dropoffHubCode);
	
	@Query(" SELECT new com.ilogic.microservices.auth.model.wrapper.StatisticWrapper(o.orderStatus, count(o)) FROM OrderBooking o WHERE o.orderType = :orderType AND (o.created BETWEEN :fromDate AND :toDate) GROUP BY o.orderStatus ")
 	public List<StatisticWrapper> countOrderByOrderStatus(
 			@Param("fromDate")Date fromDate, 
 			@Param("toDate")Date toDate,
 			@Param("orderType")OrderType orderType);
	
	@Query(" SELECT new com.ilogic.microservices.auth.model.wrapper.StatisticWrapper('PENDING_IN_DELIVERY', count(o)) FROM OrderBooking o "
			+ "					WHERE o.orderType = :orderType AND o.orderStatus in :statusList AND o.updated <= :limitTime  AND o.created BETWEEN :fromDate AND :toDate ")
	public List<StatisticWrapper> countPendingOrderInDelivery(
			@Param("limitTime")Date limitTime,
			@Param("fromDate")Date fromDate, @Param("toDate")Date toDate, 
			@Param("statusList")List<OrderStatus> statusList,
			@Param("orderType")OrderType orderType);
	
	/**
	 * count order to be delivered  within a given hour from created time
	 * @param limitTime
	 * @return
	 */
	@Query(value = " SELECT 'DELIVERED_WITHIN_HOURS', count(o.id) "
			+ "	FROM order_booking o "
			+ "WHERE o.order_type = :orderType AND o.order_status in :statusList "
			+ "AND TIMESTAMPDIFF(HOUR, o.created, o.delivered )<= :limitTime AND o.created BETWEEN :fromDate AND :toDate  ", nativeQuery = true )
	public List<Object[]> countDeliveryOrderWithinHour(@Param("limitTime") int hour, 
			@Param("fromDate")Date fromDate, @Param("toDate")Date toDate,
			@Param("statusList")List<OrderStatus> statusList,
			@Param("orderType")OrderType orderType);
}

