package com.ilogic.microservices.auth.repo;

import java.util.Date;
import java.util.List;

import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import com.ilogic.microservices.auth.model.BoxActionType;
import com.ilogic.microservices.auth.model.BoxToken;

@Repository
public interface BoxTokenRepo extends JpaRepository<BoxToken, Long> {
	@Query("SELECT g FROM BoxToken g JOIN g.hub h WHERE g.token = :token AND h.id = :hubId")
	BoxToken getBoxTokenGeneratorByToken(
			@Param("hubId") Long hubId,
			@Param("token") String token);
	
	@Query("SELECT g FROM BoxToken g JOIN g.hub h WHERE g.isActive = true AND g.boxTokenType = :boxActionType AND g.token = :token AND h.code = :hubCode")
	BoxToken getActiveBoxToken(
			@Param("hubCode") String hubCode,
			@Param("token") String token,
			@Param("boxActionType") BoxActionType boxActionType);
	
	@Query("SELECT g FROM BoxToken g JOIN g.hub h JOIN g.order o WHERE g.isActive = true AND g.boxTokenType = :boxActionType AND g.token = :token AND o.orderCode = :orderCode AND h.code = :hubCode")
	BoxToken getActiveOrderToken(
			@Param("hubCode") String hubCode,
			@Param("token") String token,
			@Param("orderCode") String orderCode,
			@Param("boxActionType") BoxActionType boxActionType);
	
	@Transactional
	@Modifying(clearAutomatically = true)
	@Query("UPDATE BoxToken g SET g.isActive = false, usedBy =:usedBy, usedDate =:usedDate "
			+ "WHERE g.token = :token AND g.isActive = true AND g.boxTokenType = :boxActionType AND g.box = (SELECT b FROM Box b WHERE b.id = :boxId)")
	int verifyBoxToken(@Param("usedBy") String usedBy, @Param("usedDate") Date usedDate,
			@Param("boxId") long boxId, @Param("boxActionType") BoxActionType boxActionType,
			@Param("token") String token);
	
	@Transactional
	@Modifying(clearAutomatically = true)
	@Query("UPDATE BoxToken g SET usedBy =:usedBy, usedDate =:usedDate "
			+ "WHERE g.token = :token AND g.isActive = true AND g.boxTokenType = :boxActionType AND g.box = (SELECT b FROM Box b WHERE b.id = :boxId)")
	int verifyBoxTokenWithoutChangeStatus(@Param("usedBy") String usedBy, @Param("usedDate") Date usedDate,
			@Param("boxId") long boxId, @Param("boxActionType") BoxActionType boxActionType,
			@Param("token") String token);
	
	@Transactional
	@Modifying(clearAutomatically = true)
	@Query("UPDATE BoxToken g SET g.isActive = false "
			+ "WHERE g.order = (SELECT o FROM OrderBooking o WHERE o.id = :orderId)")
	int deactivateBoxToken(@Param("orderId") long orderId);
	
	@Query("SELECT b FROM BoxToken b JOIN b.order o WHERE b.isActive = true AND b.boxTokenType = :boxActionType AND b.phoneNumber = :phoneNumber AND o.id = :orderId ")
	List<BoxToken> getActiveBoxTokenByOrderIdAndTypeAndPhoneNumber(
			@Param("orderId") long orderId,
			@Param("boxActionType") BoxActionType boxActionType,
			@Param("phoneNumber") String phoneNumber);
	
	@Query("SELECT b FROM BoxToken b JOIN b.order o WHERE b.isActive = true AND b.boxTokenType = :boxActionType AND o.id = :orderId ")
	List<BoxToken> getActiveBoxTokenByOrderIdAndType(
			@Param("orderId") long orderId,
			@Param("boxActionType") BoxActionType boxActionType);
	
	@Query("SELECT b FROM BoxToken b JOIN b.order o WHERE b.isActive = true AND o.id = :orderId")
	List<BoxToken> getActiveBoxTokenByOrderId(@Param("orderId") long orderId);
	
	@Query("SELECT b FROM BoxToken b JOIN b.order o WHERE b.isActive = true AND b.boxTokenType = :boxActionType AND o.orderCode = :orderCode")
	List<BoxToken> getActiveBoxTokenByOrderCode(
			@Param("boxActionType") BoxActionType boxActionType,
			@Param("orderCode") String orderCode);
	
	@Query("SELECT b FROM BoxToken b JOIN b.order o WHERE b.boxTokenType = :boxActionType AND o.orderCode = :orderCode")
	List<BoxToken> getBoxTokenByOrderCode(
			@Param("boxActionType") BoxActionType boxActionType,
			@Param("orderCode") String orderCode);
	
	@Query("SELECT b FROM BoxToken b JOIN b.hub h JOIN b.order o WHERE b.isActive = true AND b.boxTokenType = :boxActionType AND o.orderCode = :orderCode AND h.code = :hubCode")
	List<BoxToken> getActiveBoxTokenByHubCodeAndOrderCode(
			@Param("boxActionType") BoxActionType boxActionType,
			@Param("hubCode") String hubCode,
			@Param("orderCode") String orderCode);
	
	@Query("SELECT b FROM BoxToken b JOIN b.hub h JOIN b.order o WHERE b.boxTokenType = :boxActionType AND o.orderCode = :orderCode AND h.code = :hubCode")
	List<BoxToken> getBoxTokenByHubCodeAndOrderCode(
			@Param("boxActionType") BoxActionType boxActionType,
			@Param("hubCode") String hubCode,
			@Param("orderCode") String orderCode);
	
	@Query("SELECT b FROM BoxToken b JOIN b.box bx JOIN b.hub h JOIN b.order o WHERE b.isActive = true AND b.boxTokenType = :boxActionType AND bx.id = :boxId AND o.orderCode = :orderCode AND h.code = :hubCode")
	BoxToken getActiveBoxTokenByHubCodeAndOrderCodeAndBoxId(
			@Param("boxActionType") BoxActionType boxActionType,
			@Param("hubCode") String hubCode,
			@Param("orderCode") String orderCode,
			@Param("boxId") Long boxId);
	
	@Query("SELECT b FROM BoxToken b JOIN b.box bx JOIN b.order o WHERE b.isActive = true AND b.boxTokenType = :boxActionType AND b.phoneNumber = :phoneNumber AND bx.id = :boxId AND o.orderCode = :orderCode")
	BoxToken getActiveBoxTokenByPhoneNumberAndOrderCodeAndBoxId(
			@Param("phoneNumber") String phoneNumber,
			@Param("boxActionType") BoxActionType boxActionType,
			@Param("orderCode") String orderCode,
			@Param("boxId") Long boxId);
	
	@Query("SELECT b FROM BoxToken b JOIN b.order o WHERE o.orderCode = :orderCode")
	List<BoxToken> getLatestBoxToken(@Param("orderCode") String orderCode, Pageable pageRequest);

	@Query("SELECT b FROM BoxToken b JOIN b.order o WHERE b.boxTokenType = :boxActionType AND o.orderCode = :orderCode")
	List<BoxToken> getLatestBoxTokenByType(@Param("orderCode") String orderCode, @Param("boxActionType") BoxActionType boxActionType, Pageable pageRequest);

	@Query("SELECT b FROM BoxToken b JOIN b.hub h WHERE b.isActive = true AND b.boxTokenType = :boxActionType AND h.code = :hubCode")
	List<BoxToken> getActiveBoxTokenByHubCode(
			@Param("boxActionType") BoxActionType boxActionType,
			@Param("hubCode") String hubCode);	

	@Query("SELECT b FROM BoxToken b JOIN b.hub h WHERE b.boxTokenType = :boxActionType AND h.code = :hubCode")
	List<BoxToken> getBoxTokenByHubCode(
			@Param("boxActionType") BoxActionType boxActionType,
			@Param("hubCode") String hubCode);
	
	@Query("SELECT b FROM BoxToken b JOIN b.order o WHERE o.orderCode = :orderCode")
	List<BoxToken> getBoxTokenByOrderCode(
			@Param("orderCode") String orderCode);
	
	@Query("SELECT g FROM BoxToken g JOIN g.hub h WHERE g.boxTokenType = :boxActionType AND g.token = :token AND h.code = :hubCode")
	List<BoxToken> getLatestBoxToken(
			@Param("hubCode") String hubCode,
			@Param("token") String token,
			@Param("boxActionType") BoxActionType boxActionType);
}
