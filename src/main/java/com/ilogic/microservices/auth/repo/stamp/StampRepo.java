package com.ilogic.microservices.auth.repo.stamp;

import java.util.List;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;
import org.springframework.data.repository.query.Param;

import com.ilogic.microservices.auth.model.stamp.Stamp;

public interface StampRepo extends Repository<Stamp, Long> {
	Stamp findOne(Long id);
	Stamp save(Stamp stamp);
	
	@Query("SELECT s FROM Stamp s WHERE s.stampId = :stampId")
	Stamp findByStampId(@Param("stampId") String stampId); 	
	
	@Query("SELECT s FROM Stamp s WHERE s.orderCode = :orderCode")
	List<Stamp> getStampByOrderCode(@Param("orderCode") String orderCode);
}
