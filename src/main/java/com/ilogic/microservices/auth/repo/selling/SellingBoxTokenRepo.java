package com.ilogic.microservices.auth.repo.selling;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.ilogic.microservices.auth.model.selling.SellingBoxToken;

@Repository
public interface SellingBoxTokenRepo extends JpaRepository<SellingBoxToken, Long> {

	@Query("SELECT g FROM SellingBoxToken g WHERE g.token = :token AND g.isActive = true")
	SellingBoxToken getToken(@Param("token") String token);

	SellingBoxToken findBySellingOrderId(Long id);
}