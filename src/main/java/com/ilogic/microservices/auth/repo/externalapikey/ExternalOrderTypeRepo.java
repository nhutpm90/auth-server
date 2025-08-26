package com.ilogic.microservices.auth.repo.externalapikey;

import java.util.List;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;
import org.springframework.data.repository.query.Param;

import com.ilogic.microservices.auth.model.external.ExternalOrderType;
import com.ilogic.microservices.model.order.OrderType;

public interface ExternalOrderTypeRepo extends Repository<ExternalOrderType, Long> {
	ExternalOrderType findOne(Long id);
	ExternalOrderType save(ExternalOrderType orderType);
	
	@Query("SELECT e FROM ExternalOrderType e WHERE e.serviceId = :serviceId")
	List<ExternalOrderType> findByServiceId(
			@Param("serviceId") String serviceId); 	
	
	@Query("SELECT e FROM ExternalOrderType e WHERE e.serviceId = :serviceId AND e.orderType = :orderType")
	ExternalOrderType findByServiceIdAndOrderType(
			@Param("serviceId") String serviceId,
			@Param("orderType") OrderType orderType); 	
}
