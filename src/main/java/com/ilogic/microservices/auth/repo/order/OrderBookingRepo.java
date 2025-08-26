package com.ilogic.microservices.auth.repo.order;

import java.util.Date;
import java.util.List;

import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

import com.ilogic.microservices.auth.model.order.OrderBooking;
import com.ilogic.microservices.auth.model.payment.PaymentType;
import com.ilogic.microservices.auth.model.wrapper.StatisticWrapper;
import com.ilogic.microservices.model.order.OrderStatus;
import com.ilogic.microservices.model.order.OrderType;

public interface OrderBookingRepo extends Repository<OrderBooking, Long> {
	OrderBooking findOne(Long id);

	@Modifying(clearAutomatically = true)
	OrderBooking save(OrderBooking orderBooking);

	@Query("SELECT t FROM OrderBooking t WHERE UPPER(t.orderCode) = UPPER(:orderCode)")
	OrderBooking findByOrderCode(@Param("orderCode") String orderCode);
	
	@Query("SELECT t FROM OrderBooking t WHERE UPPER(t.partnerWaybill) = UPPER(:waybillNo)")
	List<OrderBooking> findByWaybillNumber(@Param("waybillNo") String waybillNo);

	@Query("SELECT t FROM OrderBooking t")
	List<OrderBooking> findAll(Pageable pageRequest);

	@Query("SELECT t FROM OrderBooking t WHERE t.orderStatus = :orderStatus")
	List<OrderBooking> findByOrderStatus(@Param("orderStatus") OrderStatus orderStatus, Pageable pageRequest);

	@Query("SELECT t FROM OrderBooking t WHERE t.orderStatus in :statusList AND t.orderType = :orderType AND t.retryCount <= :retryCount")
	List<OrderBooking> dispatchOthers(
			@Param("statusList") List<OrderStatus> statusList, 
			@Param("orderType") OrderType orderType, 
			@Param("retryCount") Integer retryCount,
			Pageable pageRequest);
	
	@Query("SELECT t FROM OrderBooking t WHERE t.orderStatus = :orderStatus AND t.orderType = :orderType"
			+ " AND t.retryCount <= :retryCount AND t.pickupHubCode is NULL")
	List<OrderBooking> dispatchNewOrders(
			@Param("orderStatus") OrderStatus orderStatus, 
			@Param("orderType") OrderType orderType, 
			@Param("retryCount") Integer retryCount,
			Pageable pageRequest);
	
	@Query("SELECT t FROM OrderBooking t WHERE t.orderStatus in :statusList AND t.pickupHubCode IS NOT NULL")
	List<OrderBooking> findPickupAtHubOrders(
			@Param("statusList") List<OrderStatus> statusList);

	@Query("SELECT t FROM OrderBooking t WHERE t.shipper like %:shipper%")
	List<OrderBooking> findByShipper(@Param("shipper") String shipper, Pageable pageRequest);

	@Query("SELECT t FROM OrderBooking t WHERE t.orderStatus in :statusList AND t.shipper like %:shipper%")
	List<OrderBooking> findByOrderStatusesAndShipper(@Param("statusList") List<OrderStatus> statusList,
			@Param("shipper") String shipper, Pageable pageRequest);

	@Transactional
	@Modifying(clearAutomatically = true)
	@Query("UPDATE OrderBooking t SET t.orderStatus = :orderStatus, t.updatedBy = :updatedBy, t.note= :note WHERE t.id = :id AND t.orderStatus in :statusList")
	int updateOrderStatus(@Param("id") Long id, @Param("statusList") List<OrderStatus> statusList,
			@Param("orderStatus") OrderStatus orderStatus, @Param("updatedBy") String updatedBy,
			@Param("note") String note);

	@Transactional
	@Modifying(clearAutomatically = true)
	@Query("UPDATE OrderBooking t SET t.orderStatus = :orderStatus, t.shipper = :shipper, t.updatedBy = :updatedBy, t.note= :note WHERE t.id = :id AND t.orderStatus in :statusList")
	int updateOrderStatusAndShipper(@Param("id") Long id, @Param("statusList") List<OrderStatus> statusList,
			@Param("orderStatus") OrderStatus orderStatus, @Param("shipper") String shipper,
			@Param("updatedBy") String updatedBy, @Param("note") String note);

	List<OrderBooking> findByDropOffInfoPhoneNumber(String phoneNumber, Pageable pageRequest);

	@Transactional
	@Modifying(clearAutomatically = true)
	@Query("UPDATE OrderBooking t SET t.orderStatus = :orderStatus, t.shipper = :shipper, t.updatedBy = :updatedBy, t.note= :note WHERE t.orderStatus = :dispatchFailed AND t.retryCount >= :retryLimit")
	int cancelDispatchFailedOrder(@Param("retryLimit") int retryLimit,
			@Param("dispatchFailed") OrderStatus dispatchFailed, @Param("orderStatus") OrderStatus orderStatus,
			@Param("shipper") String shipper, @Param("updatedBy") String updatedBy, @Param("note") String note);

	@Query("SELECT count(t) from OrderBooking t WHERE t.shipper=:shipper AND t.orderType = :orderType AND t.orderStatus in ('FO_ACCEPTED', 'FO_WITH_RIDER', 'FO_IN_DELIVERY', 'FO_DELIVERY_FAIL')")
	long countFOOrdersByShipper(@Param("shipper") String shipper, @Param("orderType") OrderType orderType);
	
	@Query("SELECT count(t) from OrderBooking t WHERE t.shipper=:shipper AND t.orderType = :orderType AND t.orderStatus  = 'FO_SUBMITTED' ")
	long countSubmittedFOOrdersByShipper(@Param("shipper") String shipper, @Param("orderType") OrderType orderType);

	@Query("SELECT count(t) from OrderBooking t WHERE t.shipper=:shipper AND t.orderType in :orderTypeList AND t.orderStatus in ('FO_ACCEPTED', 'FO_WITH_RIDER', 'FO_IN_DELIVERY', 'FO_DELIVERY_FAIL')")
	long countFOOrdersByShipper(@Param("shipper") String shipper, @Param("orderTypeList") List<OrderType> orderTypeList);
	
	@Query("SELECT o FROM OrderBooking o "
			+ "WHERE o.orderStatus= 'FO_IN_DELIVERY' AND o.orderType = :orderType AND o.updated <= :limitTime ")
	List<OrderBooking> findPendingOrderInDelivery(
			@Param("orderType") OrderType orderType,
			@Param("limitTime") Date limitTime, Pageable pageRequest);

	@Query("SELECT t FROM OrderBooking t WHERE t.dropOffHubCode = :hubCode AND t.shipper = :shipper AND t.orderStatus in :statusList")
	List<OrderBooking> getInBoundHubOrder(@Param("hubCode") String hubCode, @Param("shipper") String shipper,
			@Param("statusList") List<OrderStatus> statusList);

	@Query("SELECT t FROM OrderBooking t WHERE t.pickupHubCode = :hubCode AND t.shipper = :shipper AND t.orderStatus in :statusList")
	List<OrderBooking> getOutBoundHubOrder(@Param("hubCode") String hubCode, @Param("shipper") String shipper,
			@Param("statusList") List<OrderStatus> statusList);

	@Query("SELECT o FROM OrderBooking o LEFT JOIN o.mileInfo mi WHERE mi.assignee = :shipper AND mi.mileStatus = 'INPROCESS' "
			+ "AND mi.dropoffHubCode = :hubCode AND o.orderStatus in :statusList ")
	List<OrderBooking> getInBoundSOEOOrder(@Param("hubCode") String hubCode, @Param("shipper")String shipper, @Param("statusList")List<OrderStatus> statusList);

	@Query("SELECT o FROM OrderBooking o LEFT JOIN o.mileInfo mi WHERE mi.assignee = :shipper AND mi.mileStatus = 'INPROCESS' "
			+ "AND mi.pickupHubCode = :hubCode AND o.orderStatus in :statusList ")
	List<OrderBooking> getOutBoundSOEOOrder(@Param("hubCode") String hubCode, @Param("shipper")String shipper, @Param("statusList")List<OrderStatus> statusList);
	
	@Query("SELECT t FROM OrderBooking t WHERE t.partnerWaybill = :partnerWaybill")
	List<OrderBooking> getAllWithWayBill(@Param("partnerWaybill") String partnerWaybill);
	
	@Query("SELECT t FROM OrderBooking t WHERE t.partnerWaybill is not null and TRIM(t.partnerWaybill) != '' and t.orderStatus not in ('SO_DELIVERED', 'EO_DELIVERED')")
	List<OrderBooking> getPartnerWayBill();
	
	@Query("SELECT distinct(t.shipper) FROM OrderBooking t WHERE t.orderStatus in :statusList ")
	List<String> filterAssignment(@Param("statusList") List<OrderStatus> statusList);
	
	@Query("SELECT t FROM OrderBooking t WHERE t.offerTransId = :offerTransId")
	OrderBooking findByOfferTransId(@Param("offerTransId") Long offerTransId);
	
	@Query("SELECT o FROM OrderBooking o JOIN o.transactionList t WHERE t = :transId")
    List<OrderBooking> findByPaymentTransId(@Param("transId") Long transId);
	
	@Query("SELECT o FROM OrderBooking o WHERE o.orderStatus in :statusList AND o.createdBy in :createdByList")
	List<OrderBooking> findByOrderStatusAndCreatedBy(
			@Param("statusList") List<OrderStatus> statusList, 
			@Param("createdByList") List<String> createdByList);
	
	@Query("SELECT o FROM OrderBooking o WHERE o.partnerWaybill = :waybillNo AND o.createdBy = :serviceId")
	OrderBooking findByWaybillAndCreatedBy(
			@Param("waybillNo") String waybillNo, 
			@Param("serviceId") String serviceId);
	
	@Query(value = "SELECT o.created, o.updated, o.order_code, o.order_type, o.order_status, o.payment_type, o.shipper, o.route, o.offer_code, o.discount, o.vat, o.shipping_fee, o.total_fee, t.transaction_list, p.trans_id, p.req_payload "
		 + "FROM ilogic_auth.order_booking o, ilogic_auth.order_booking_transaction_list t, ilogic_payment.payment_order p "
         + "WHERE MONTH(o.created) = :month AND YEAR(o.created) = :year AND o.payment_type = :paymentType AND t.order_booking_id = o.id AND p.id = t.transaction_list", nativeQuery = true)
	List<Object[]> paymentReport(@Param("paymentType") String paymentType, 
			                     @Param("month")String month, 
			                     @Param("year")String year);
	
	@Query(value = "SELECT o.created, o.updated, o.order_code, o.order_type, o.order_status, o.payment_type, o.shipper, o.route, o.offer_code, o.discount, o.vat, o.shipping_fee, o.total_fee "
			 + "FROM ilogic_auth.order_booking o "
	         + "WHERE MONTH(o.created) = :month AND YEAR(o.created) = :year AND o.payment_type = 'CASH'", nativeQuery = true)
		List<Object[]> cashReport(@Param("month")String month, 
			                      @Param("year")String year);
	
	@Query("SELECT o FROM OrderBooking o WHERE o.dropOffHubCode = :dropOffHubCode AND o.createdBy = :serviceId AND o.orderType = :orderType AND o.orderStatus in :statusList")
	List<OrderBooking> filterDropOffOrdersForPickup(
			@Param("dropOffHubCode") String dropOffHubCode, 
			@Param("serviceId") String serviceId,
			@Param("orderType") OrderType orderType,
			@Param("statusList") List<OrderStatus> statusList);
	
	@Query("SELECT o FROM OrderBooking o WHERE o.orderType in :typeList AND o.orderStatus in :statusList AND o.createdBy in :createdByList")
	List<OrderBooking> findByOrderTypeAndOrderStatusAndCreatedBy(
			@Param("typeList") List<OrderType> typeList,
			@Param("statusList") List<OrderStatus> statusList, 
			@Param("createdByList") List<String> createdByList);
	
	@Query("SELECT o FROM OrderBooking o WHERE o.orderType in :typeList AND o.orderStatus in :statusList AND o.createdBy in :createdByList AND o.dropOffHubCode = :dropOffHubCode")
	List<OrderBooking> findByOrderTypeAndOrderStatusAndCreatedByAndDropOffHubCode(
			@Param("typeList") List<OrderType> typeList,
			@Param("statusList") List<OrderStatus> statusList, 
			@Param("createdByList") List<String> createdByList,
			@Param("dropOffHubCode") String dropOffHubCode);
	
	@Query("SELECT o FROM OrderBooking o WHERE o.partnerWaybill like %:partnerWaybill AND o.orderType in :typeList AND o.orderStatus in :statusList AND o.createdBy in :createdByList")
	List<OrderBooking> findLikeWaybill(@Param("partnerWaybill") String partnerWaybill, 
			@Param("typeList") List<OrderType> typeList,
			@Param("statusList") List<OrderStatus> statusList,
			@Param("createdByList") List<String> createdByList);
	
	@Query("SELECT count(t) from OrderBooking t WHERE t.createdBy = :serviceId AND t.orderType = :orderType AND (DATE(t.created) BETWEEN :fromDate AND :toDate)")
	long countOrders(@Param("serviceId")String serviceId,
			@Param("orderType") OrderType orderType,
 			@Param("fromDate")Date fromDate, 
 			@Param("toDate")Date toDate);
	
	@Query("SELECT count(t) from OrderBooking t WHERE t.createdBy = :serviceId AND t.orderType = :orderType AND (DATE(t.created) BETWEEN :fromDate AND :toDate)  AND t.dropOffHubCode = :dropOffHubCode")
	long countOrders(@Param("serviceId")String serviceId,
			@Param("orderType") OrderType orderType,
 			@Param("fromDate")Date fromDate, 
 			@Param("toDate")Date toDate,
 			@Param("dropOffHubCode") String dropOffHubCode);
	
//	@Query(" SELECT new com.ilogic.microservices.auth.model.wrapper.StatisticWrapper(o.orderStatus, count(o)) FROM OrderBooking o WHERE o.createdBy = :serviceId AND o.dropOffHubCode = :dropoffHubCode AND (DATE(o.created) BETWEEN :fromDate AND :toDate) GROUP BY o.orderStatus ")
// 	public List<StatisticWrapper> countOrderByDropoffHub(
// 			@Param("serviceId")String serviceId,
// 			@Param("fromDate")Date fromDate, 
// 			@Param("toDate")Date toDate,
// 			@Param("dropoffHubCode")String dropoffHubCode);
	
	
//	@Query(" SELECT new com.ilogic.microservices.auth.model.wrapper.StatisticWrapper(d.accountStatus,count(d))"
//			+ " FROM Account d "
//			+ " WHERE d.created BETWEEN :fromDate AND :toDate "
//			+ " AND 'ROLE_DRIVER' MEMBER OF d.roles "
//			+ " GROUP BY d.accountStatus ")
	
	List<OrderBooking> findByReceiverPhoneAndCreatedBy(String receiverPhone, String createdBy);
}
