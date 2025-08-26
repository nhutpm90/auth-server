package com.ilogic.microservices.auth.repo;

import java.util.List;

import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.ilogic.microservices.auth.model.Box;
import com.ilogic.microservices.auth.model.BoxGoodsStatus;
import com.ilogic.microservices.auth.model.BoxSize;

public interface BoxRepo extends JpaRepository<Box, Long> {
	@Query("SELECT COUNT(b) FROM Hub h JOIN h.boxes b WHERE h.code = :hubCode AND b.boxSize = :boxSize")
	Long countBoxesByHubCodeAndBoxSize(@Param("hubCode") String hubCode,
			@Param("boxSize") BoxSize boxSize);
	
	@Query("SELECT b FROM Hub h JOIN h.boxes b WHERE h.code = :hubCode")
	List<Box> findBoxByHubCode(@Param("hubCode") String hubCode);
	
	@Query("SELECT b FROM Hub h JOIN h.boxes b WHERE h.code = :hubCode AND b.code = :boxCode")
	List<Box> findBoxByHubCodeAndBoxCode(@Param("hubCode") String hubCode,
			@Param("boxCode") String boxCode);

	@Query("SELECT b FROM Hub h JOIN h.boxes b WHERE b.boxGoodsStatus = :boxGoodsStatus AND h.code = :hubCode")
	List<Box> findBoxByGoodsStatus(@Param("hubCode") String hubCode,
			@Param("boxGoodsStatus") BoxGoodsStatus boxGoodsStatus);

	@Query("SELECT b FROM Hub h JOIN h.boxes b WHERE b.active = TRUE AND b.boxGoodsStatus = 'NOTHING' AND h.code = :hubCode ORDER BY b.boxSize DESC")
	List<Box> findAutoBoxesAvailable(@Param("hubCode") String hubCode);
	
	@Query("SELECT b FROM Hub h JOIN h.boxes b WHERE h.code = :hubCode AND b.active = TRUE AND b.boxGoodsStatus = 'NOTHING' AND b.boxSize = :boxSize")
	List<Box> findAutoBoxesAvailableBySizeOld(@Param("hubCode") String hubCode,
			@Param("boxSize") BoxSize boxSize,
			Pageable pageRequest);
	
	@Query("SELECT b FROM Hub h JOIN h.boxes b WHERE h.code = :hubCode AND b.active = TRUE AND b.boxGoodsStatus = 'NOTHING' AND b.boxSize = :boxSize AND b.assignedBox != TRUE")
	List<Box> findAutoBoxesAvailableBySize(@Param("hubCode") String hubCode,
			@Param("boxSize") BoxSize boxSize,
			Pageable pageRequest);
	
	@Query("SELECT b FROM Hub h JOIN h.boxes b WHERE h.code = :hubCode "
			+ 					" AND size(b.subBoxes) < b.boxCapacity ")
	List<Box> findManualBoxesAvailable(@Param("hubCode") String hubCode);
	
	@Query("SELECT b FROM Hub h JOIN h.boxes b JOIN b.subBoxes sb"
			+ " WHERE h.code = :hubCode "
			+ " AND ( sb.orderCode = :orderCode "
			+ "		  OR EXISTS (SELECT s.orderCode FROM Stamp s WHERE s.stampId =:orderCode AND sb.orderCode = s.orderCode ))")
	List<Box> searchOrders(@Param("hubCode") String hubCode, @Param("orderCode") String orderCode); 
	
	@Query("SELECT b FROM Hub h JOIN h.boxes b JOIN b.subBoxes sb"
			+ " WHERE h.code = :hubCode AND sb.orderCode = :orderCode ")
	List<Box> findBoxByOrderCode(@Param("hubCode") String hubCode, @Param("orderCode") String orderCode );

	@Query("SELECT sb.orderCode, sb.parcelDimension, sb.boxGoodsStatus, (SELECT o.orderStatus FROM OrderBooking o WHERE o.orderCode = sb.orderCode)  FROM Box b JOIN b.subBoxes sb where b.id = :boxId")
	List<Object[]> getOrderInfoInBox(@Param("boxId") Long boxId);	
	
	@Query("SELECT DISTINCT(sb.orderCode) FROM Hub h JOIN h.boxes b JOIN b.subBoxes sb"
			+ " WHERE h.code = :hubCode AND sb.boxGoodsStatus = 'SOMETHING' ")
	List<String> findOrdersInBox(@Param("hubCode") String hubCode);
	
	@Query("SELECT b FROM Hub h JOIN h.boxes b JOIN b.subBoxes sb"
			+ " WHERE h.code = :hubCode AND b.boxGoodsStatus = :boxGoodsStatus AND sb.orderCode is NULL ")
	List<Box> findBoxWithoutAssociatedOrdersByHubCode(
			@Param("hubCode") String hubCode,
			@Param("boxGoodsStatus") BoxGoodsStatus boxGoodsStatus);

	@Query("SELECT b FROM Hub h JOIN h.boxes b WHERE h.code = :hubCode AND b.token = :token")
	List<Box> findBoxByHubCodeAndToken(@Param("hubCode") String hubCode,
			@Param("token") String token);
	
	@Query("SELECT b FROM Hub h JOIN h.boxes b WHERE h.code = :hubCode AND b.syncToken = :syncToken")
	List<Box> findBoxByHubCodeAndBoxSyncToken(@Param("hubCode") String hubCode,
			@Param("syncToken") Boolean syncToken);
	
	@Query("SELECT b FROM Box b WHERE b.userId = :userId")
	List<Box> findBoxUserId(@Param("userId") Long userId);
}
