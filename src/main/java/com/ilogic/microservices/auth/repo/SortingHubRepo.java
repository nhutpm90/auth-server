package com.ilogic.microservices.auth.repo;

import java.util.List;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;
import org.springframework.data.repository.query.Param;

import com.ilogic.microservices.auth.model.SortingHub;

public interface SortingHubRepo extends Repository<SortingHub, Long> {
	SortingHub findOne(Long id);
	SortingHub save(SortingHub sorting);
	
	@Query("SELECT s FROM SortingHub s WHERE s.code = :code)")
	SortingHub findByCode(@Param("code")String code);
	
	@Query("SELECT COUNT(s) FROM SortingHub s WHERE s.code like :areaCode%")
	Long countByAreaCode(@Param("areaCode")String areaCode);
	
	@Query("SELECT s FROM SortingHub s WHERE s.active = true")
	List<SortingHub> getSortingHubList();
}
