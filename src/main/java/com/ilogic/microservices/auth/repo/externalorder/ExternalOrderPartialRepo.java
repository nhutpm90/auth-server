package com.ilogic.microservices.auth.repo.externalorder;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.ilogic.microservices.auth.model.external.ExternalOrderPartial;
import com.ilogic.microservices.model.order.OrderType;

public interface ExternalOrderPartialRepo extends JpaRepository<ExternalOrderPartial, Long> {

//	@Modifying(clearAutomatically = true)
//	ExternalOrderPartial save(ExternalOrderPartial externalOrderPartial);
//	
//	@Modifying(clearAutomatically = true)
//	List<ExternalOrderPartial> save(List<ExternalOrderPartial> externalOrderPartial);
	
	List<ExternalOrderPartial> findByWaybill(String waybill);
	
	ExternalOrderPartial findByWaybillAndOrderType(String waybill, OrderType orderType);
}
