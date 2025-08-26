package com.ilogic.microservices.auth.repo.order;

import java.util.Date;
import java.util.List;

import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;
import org.springframework.data.repository.query.Param;

import com.ilogic.microservices.auth.model.payment.PaymentStatus;
import com.ilogic.microservices.auth.model.payment.PaymentTransaction;
import com.ilogic.microservices.auth.model.payment.PaymentType;
import com.ilogic.microservices.auth.model.wrapper.StatisticWrapper;

public interface PaymentTransactionRepo extends Repository<PaymentTransaction, Long> {
	PaymentTransaction findOne(Long id);
	PaymentTransaction save(PaymentTransaction transaction);
	
	@Query("SELECT t FROM PaymentTransaction t")
    List<PaymentTransaction> findAll(Pageable pageRequest); 	
		
	@Query("SELECT t FROM PaymentTransaction t WHERE t.linkedId = :orderId AND t.linkedType = :orderType")
	List<PaymentTransaction> findByOrderId(@Param("orderId") Long orderId,
			@Param("orderType") String orderType,
			Sort sort); 
	
	@Query("SELECT t FROM PaymentTransaction t WHERE t.linkedId is NULL")
	List<PaymentTransaction> findWithoutLinkId(Sort sort); 

    @Query("SELECT t FROM PaymentTransaction t WHERE t.paymentType in :typeList AND t.status in :statusList")
    List<PaymentTransaction> findByPaymentTypeAndStatus(
    		@Param("typeList") List<PaymentType> typeList, 
    		@Param("statusList") List<PaymentStatus> statusList, 
            Pageable pageRequest); 	
    @Query("SELECT t FROM PaymentTransaction t WHERE t.linkedType = :linkedType AND t.paymentType in :typeList AND t.status in :statusList")
    List<PaymentTransaction> findByLinkedTypeAndPaymentTypeAndStatus(
    		@Param("linkedType") String linkedType, 
    		@Param("typeList") List<PaymentType> typeList, 
    		@Param("statusList") List<PaymentStatus> statusList, 
            Pageable pageRequest); 
    @Query("SELECT t FROM PaymentTransaction t WHERE t.linkedId = :linkedId AND t.linkedType = :linkedType AND t.paymentType in :typeList AND t.status in :statusList")
    List<PaymentTransaction> findByLinkedIdAndLinkedTypeAndPaymentTypeAndStatus(
    		@Param("linkedId") Long linkedId, 
    		@Param("linkedType") String linkedType,
    		@Param("typeList") List<PaymentType> typeList, 
    		@Param("statusList") List<PaymentStatus> statusList, 
            Pageable pageRequest); 
    
    @Query("SELECT t FROM PaymentTransaction t WHERE (t.payer = :username OR t.payee = :username) AND t.paymentType in :typeList AND t.status in :statusList")
    List<PaymentTransaction> findByUsernameAndPaymentTypeAndStatus(
    		@Param("username") String username,
    		@Param("typeList") List<PaymentType> typeList, 
    		@Param("statusList") List<PaymentStatus> statusList, 
    		Pageable pageRequest); 
    @Query("SELECT t FROM PaymentTransaction t WHERE (t.payer = :username OR t.payee = :username) AND t.linkedType = :linkedType AND t.paymentType in :typeList AND t.status in :statusList")
    List<PaymentTransaction> findByUsernameAndLinkedTypeAndPaymentTypeAndStatus(
    		@Param("username") String username,
    		@Param("linkedType") String linkedType,
    		@Param("typeList") List<PaymentType> typeList, 
    		@Param("statusList") List<PaymentStatus> statusList, 
    		Pageable pageRequest);
    @Query("SELECT t FROM PaymentTransaction t WHERE (t.payer = :username OR t.payee = :username) AND t.linkedId = :linkedId AND t.linkedType = :linkedType AND t.paymentType in :typeList AND t.status in :statusList")
    List<PaymentTransaction> findByUsernameAndLinkedIdAndLinkedTypeAndPaymentTypeAndStatus(
    		@Param("username") String username,
    		@Param("linkedId") Long linkedId, 
    		@Param("linkedType") String linkedType,    		
    		@Param("typeList") List<PaymentType> typeList, 
    		@Param("statusList") List<PaymentStatus> statusList, 
    		Pageable pageRequest); 
    
	@Query(" SELECT new com.ilogic.microservices.auth.model.wrapper.StatisticWrapper(t.status, count(t)) FROM PaymentTransaction t"
			+ " WHERE t.tradeDate BETWEEN :fromDate AND :toDate"
			+ " AND t.status in ('PENDING', 'VERIFIED', 'COMPLETED')"
			+ " GROUP BY t.status")
 	List<StatisticWrapper> countByStatus(
 			@Param("fromDate") Date fromDate, 
 			@Param("toDate") Date toDate);
	
    @Query("SELECT t FROM PaymentTransaction t WHERE (t.tradeDate BETWEEN :fromDate AND :toDate) AND t.status = :transStatus ")
    List<PaymentTransaction> findByStatusAndTradeDate(
    		@Param("transStatus") PaymentStatus transStatus, 
    		@Param("fromDate") Date fromDate, 
    		@Param("toDate") Date toDate,
            Pageable pageRequest); 	
}
