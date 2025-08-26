package com.ilogic.microservices.auth.repo;

import java.util.List;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;
import org.springframework.data.repository.query.Param;
import org.springframework.data.domain.Sort;

import com.ilogic.microservices.auth.model.Ward;

public interface WardRepo extends Repository<Ward, Long> {
	Ward findOne(Long id);
	Ward save(Ward district);
	
	@Query("SELECT w FROM Ward w WHERE w.blocked = FALSE AND w.districtId = :districtId")
	List<Ward> findActiveWardByDistrict(@Param("districtId") Long districtId,
			Sort sort);
}
