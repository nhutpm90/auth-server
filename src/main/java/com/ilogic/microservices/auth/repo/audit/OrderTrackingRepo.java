package com.ilogic.microservices.auth.repo.audit;

import java.util.List;

import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;
import org.springframework.data.repository.query.Param;

import com.ilogic.microservices.auth.model.audit.OrderTracking;
import com.ilogic.microservices.model.order.OrderStatus;

public interface OrderTrackingRepo extends Repository<OrderTracking, Long> {
	OrderTracking findOne(Long id);
    OrderTracking save(OrderTracking orderTracking);

    @Query("SELECT t FROM OrderTracking t WHERE t.orderCode = :orderCode")
    List<OrderTracking> findByOrderCode(
    		@Param("orderCode") String orderCode, 
    		Sort sort);
    
    @Query("SELECT t FROM OrderTracking t")
    List<OrderTracking> findAllOrderTracking(Pageable page);
    
    @Query("SELECT t FROM OrderTracking t WHERE t.orderCode = :orderCode and t.orderStatus = :orderStatus")
    OrderTracking findOrderSender(@Param("orderCode") String orderCode,@Param("orderStatus") OrderStatus orderStatus);
}
