package com.ilogic.microservices.auth.repo.location;

import java.util.List;

import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;
import org.springframework.data.repository.query.Param;

import com.ilogic.microservices.auth.model.route.AreaCode;

public interface AreaCodeRepo extends Repository<AreaCode, Long> {
	AreaCode findOne(Long id);
	AreaCode save(AreaCode areaCode);
	
	@Query("SELECT t FROM AreaCode t")
    List<AreaCode> findAll(Sort sort); 		
	
	@Query("SELECT t FROM AreaCode t WHERE t.blocked = :blocked")
    List<AreaCode> findByBlocked(@Param("blocked") Boolean blocked, Sort sort); 
	
	@Query("SELECT t FROM AreaCode t WHERE t.areaCode = :code")
    AreaCode findByAreaCode(@Param("code") String code);
	
	@Query("SELECT t FROM AreaCode t WHERE t.provinceCode = :code")
    AreaCode findByProvinceCode(@Param("code") String code);
	
	@Query("SELECT t FROM AreaCode t WHERE t.areaName LIKE CONCAT('%',:text ,'%') OR t.unaccentAreaName LIKE CONCAT('%',:text,'%')")
    List<AreaCode> findByAreaName(@Param("text") String text); 
	
	@Query("SELECT t FROM AreaCode t WHERE REPLACE(t.unaccentAreaName, ' ', '') LIKE CONCAT('%',:text,'%')")
    List<AreaCode> similarAreaName(@Param("text") String text); 
	
	@Query("SELECT t FROM AreaCode t WHERE :address LIKE CONCAT('%',t.unaccentAreaName,'%')")
	List<AreaCode> lookupByAddress(@Param("address") String address);
	
	@Query("SELECT DISTINCT(t.mainZone) FROM AreaCode t")
	List<String> getDistinctZone();
	
	@Query("SELECT DISTINCT(t.region) FROM AreaCode t")
	List<String> getDistinctRegion();
	
	@Query("SELECT t FROM AreaCode t WHERE t.blocked = false AND (t.areaName LIKE CONCAT('%',:text,'%') OR t.unaccentAreaName LIKE CONCAT('%',:text,'%'))")
    List<AreaCode> findActiveAreaByName(@Param("text") String text); 
	
	@Query("SELECT t FROM AreaCode t WHERE t.interchange = true AND t.blocked = false AND t.mainZone = :mainZone")
	List<AreaCode> findActiveInterchangeAreaByMainZone(@Param("mainZone") String mainZone);
}
