package com.ilogic.microservices.auth.repo.operation;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.ilogic.microservices.auth.model.operation.OrderReport;


public interface OrderReportRepo extends JpaRepository<OrderReport, Long>  {

	@Query("SELECT r FROM OrderReport r WHERE r.orderCode = :orderCode")
	OrderReport findByOrderCode(@Param("orderCode")String orderCode);
}