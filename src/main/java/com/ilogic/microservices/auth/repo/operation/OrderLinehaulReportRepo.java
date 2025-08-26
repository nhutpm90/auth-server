package com.ilogic.microservices.auth.repo.operation;

import org.springframework.data.jpa.repository.JpaRepository;

import com.ilogic.microservices.auth.model.operation.OrderLinehaulReport;

public interface OrderLinehaulReportRepo extends JpaRepository<OrderLinehaulReport, Long>  {

}