package com.ilogic.microservices.auth.repo;

import java.util.List;

import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.ilogic.microservices.auth.model.Box;
import com.ilogic.microservices.auth.model.BoxSize;
import com.ilogic.microservices.auth.model.Hub;
import com.ilogic.microservices.auth.model.HubType;

public interface HubRepo extends JpaRepository<Hub, Long> {
	
	@Query("SELECT count(b.id) FROM Hub  h JOIN h.boxes b WHERE h.id = :hubId AND b.boxSize = :boxSize")
	int countOccupiedCapacityByBoxSize(@Param("hubId")long hubId, @Param("boxSize")BoxSize boxSize);
	
	@Query("SELECT h FROM Hub h WHERE h.code =:code")
	Hub findHubByHubCode(@Param("code")String hubCode);
	
	@Query("SELECT h FROM Hub h WHERE h.isActive = true AND h.hubType = :hubType")
	List<Hub> findActiveHub(@Param("hubType")HubType hubType,
			Sort sort);
	
	@Query("SELECT h FROM Hub h WHERE h.hubType = :hubType")
	List<Hub> findHub(@Param("hubType")HubType hubType,
			Sort sort);
	
	@Query("SELECT h.code FROM Hub h WHERE h.isActive = true AND h.hubType = :hubType")
	List<String> getActiveHubCodeByHubType(@Param("hubType")HubType hubType);
	
	@Query("SELECT h FROM Hub h JOIN h.location l WHERE h.isActive = true AND h.hubType IN (:hubTypes) "
			+ " AND EXISTS ( SELECT hu.id FROM Hub hu JOIN hu.boxes b WHERE (size(b.subBoxes) < b.boxCapacity) and h.id = hu.id)"
			+ " AND (((acos(sin((:lat*pi()/180)) * sin((l.lat*pi()/180)) + cos((:lat*pi()/180)) * cos((l.lat*pi()/180)) * cos(((:lng - l.lng)*pi()/180))))*180/pi())*60*1.1515*1.609344) <= :maxDistance")
	List<Hub> findAvailableAndNearbyHubWithinDistance(
			@Param("hubTypes")List<HubType> hubTypes,
			@Param("lat")Double lat,
			@Param("lng")Double lng,
			@Param("maxDistance")Double maxDistance);
	
	@Query("SELECT h FROM Hub h JOIN h.location l WHERE h.isActive = true AND h.hubType IN (:hubTypes) "
			+ " AND (((acos(sin((:lat*pi()/180)) * sin((l.lat*pi()/180)) + cos((:lat*pi()/180)) * cos((l.lat*pi()/180)) * cos(((:lng - l.lng)*pi()/180))))*180/pi())*60*1.1515*1.609344) <= :maxDistance")
	List<Hub> findActiveAndNearbyHubWithinDistance(
			@Param("hubTypes")List<HubType> hubTypes,
			@Param("lat")Double lat,
			@Param("lng")Double lng,
			@Param("maxDistance")Double maxDistance);
	
	@Query("SELECT h FROM Hub h WHERE h.hubType =:hubType "
			+ " AND EXISTS ( SELECT hu.id FROM Hub hu JOIN hu.boxes b WHERE (size(b.subBoxes) < b.boxCapacity) and h.id = hu.id)")
	List<Hub> findAvailableHubByHubType(@Param("hubType")HubType hubType);
	
	@Query("SELECT h FROM Hub h WHERE "
			+ " EXISTS ( SELECT hu.id FROM Hub hu JOIN hu.boxes b WHERE (size(b.subBoxes) < b.boxCapacity) and h.id = hu.id)")
	List<Hub> findAllAvailableHub();
	
	@Query("SELECT b FROM Hub h JOIN h.boxes b WHERE h.id = :hubId AND b.boxGoodsStatus IN ('SOMETHING', 'RESERVED')")
	List<Box> getAssociatedBoxesByHubId(@Param("hubId")Long hubId);
	
	@Query("SELECT b FROM Hub h JOIN h.boxes b WHERE h.code = :hubCode AND b.boxGoodsStatus IN ('NOTHING', 'RESERVED')")
	List<Box> getUnusedBoxes(@Param("hubCode") String hubCode);
	
	@Query("SELECT h FROM Hub h JOIN h.boxes b WHERE b.id = :boxId )")
	Hub getHubByBoxId(@Param("boxId")Long boxId);	
	
	@Query("SELECT h FROM Hub h WHERE h.hubType = :hubType")
	List<Hub> findHub(@Param("hubType") HubType hubType);
}
