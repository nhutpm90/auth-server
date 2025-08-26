package com.ilogic.microservices.auth.repo.selling;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.ilogic.microservices.auth.model.selling.SellingOrderDetail;

@Repository
public interface SellingOrderDetailRepo extends JpaRepository<SellingOrderDetail, Long> {

}