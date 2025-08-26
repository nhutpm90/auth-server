package com.ilogic.microservices.auth.repo.selling;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.ilogic.microservices.auth.model.selling.SellingOrder;
import com.ilogic.microservices.auth.model.selling.SellingOrderStatus;

@Repository
public interface SellingOrderRepo extends JpaRepository<SellingOrder, Long> {

//	List<SellingOrder> findByAccountId(Long accountId);
	
	List<SellingOrder> findByBoxSellingIdAndOrderStatus(Long boxSellingId, SellingOrderStatus orderStatus);

}