package com.ilogic.microservices.auth.repo.secure;

import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

import com.ilogic.microservices.auth.model.secure.SecretKey;

public interface SecretKeyRepo extends Repository<SecretKey, Long> {
	SecretKey findOne(Long id);
	SecretKey save(SecretKey secretKey);
	
	@Query("SELECT s FROM SecretKey s WHERE s.secretKey = :secretKey")
	SecretKey findBySecretKey(@Param("secretKey") String secretKey);
	
	@Query("SELECT s FROM SecretKey s WHERE s.orderCode = :orderCode")
	SecretKey findByOrderCode(@Param("orderCode") String orderCode);
	
	@Modifying
    @Transactional
    @Query("DELETE FROM SecretKey s WHERE s.secretKey = :secretKey")
    int removeSecretKey(@Param("secretKey") String secretKey);
	
	@Modifying
    @Transactional
    @Query("DELETE FROM SecretKey s WHERE s.orderCode = :orderCode")
	int removeSecretKeyByOrderCode(@Param("orderCode") String orderCode);
}
