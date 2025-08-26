package com.ilogic.microservices.auth.repo;

import java.util.List;

import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;
import org.springframework.data.repository.query.Param;

import com.ilogic.microservices.auth.model.District;

public interface DistrictRepo extends Repository<District, Long> {
	District findOne(Long id);
	District save(District district);
	
	@Query("SELECT d FROM District d WHERE d.province LIKE CONCAT('%',:province,'%')"
			+ " AND (d.district LIKE CONCAT('%', :district, '%') OR d.unaccentDistrict LIKE CONCAT('%', :district, '%'))")
	List<District> findByProvinceAndDistrict(			
    		@Param("province") String province,
    		@Param("district") String district);
	
	@Query("SELECT d FROM District d WHERE d.blocked = FALSE"
			+ " AND d.province LIKE CONCAT('%',:province,'%')"
			+ " AND (d.district LIKE CONCAT('%', :district, '%') OR d.unaccentDistrict LIKE CONCAT('%', :district, '%'))")
	List<District> findActiveDistrictByProvinceAndDistrict(			
    		@Param("province") String province,
    		@Param("district") String district);
	
	@Query("SELECT d FROM District d WHERE d.blocked = FALSE"
			+ " AND d.province LIKE CONCAT('%',:province,'%')")
	List<District> findActiveDistrictByProvince(
			@Param("province") String province,
			Sort sort);
}
