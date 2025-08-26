package com.ilogic.microservices.auth.repo.selling;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.ilogic.microservices.auth.model.BoxGoodsStatus;
import com.ilogic.microservices.auth.model.selling.BoxSelling;

@Repository
public interface BoxSellingRepo extends JpaRepository<BoxSelling, Long> {

	BoxSelling findByBoxId(Long boxId);
	
	BoxSelling findByDropOffToken(String dropOffToken);
	
	List<BoxSelling> findByProductIdAndBoxGoodsStatus(Long Long, BoxGoodsStatus boxGoodsStatus);
	
//	@Query("SELECT g FROM BoxSelling g WHERE g.isActive = true AND g.boxGoodsStatus = :boxGoodsStatus")
	@Query("SELECT g FROM BoxSelling g JOIN g.hubSelling h WHERE g.isActive = true AND g.boxGoodsStatus = :boxGoodsStatus "
			+ " AND h.isActive = true")
	List<BoxSelling> getActiveBoxSelling(@Param("boxGoodsStatus") BoxGoodsStatus boxGoodsStatus);

	@Query("SELECT g FROM BoxSelling g JOIN g.hubSelling h WHERE g.isActive = true AND g.boxGoodsStatus = :boxGoodsStatus "
			+ " AND h.isActive = true AND h.hubCode = :hubCode")
	List<BoxSelling> getActiveBoxSelling(@Param("hubCode") String hubCode,
			@Param("boxGoodsStatus") BoxGoodsStatus boxGoodsStatus);

}