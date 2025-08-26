package com.ilogic.microservices.auth.repo.seller;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;
import org.springframework.data.repository.query.Param;

import com.ilogic.microservices.auth.model.seller.Seller;

public interface SellerRepo extends Repository<Seller, Long> {
	Seller findOne(Long id);
	Seller save(Seller seller);
       
    @Query("SELECT s FROM Seller s WHERE LOWER(s.code) = LOWER(:code)")
    Seller findByCode(@Param("code") String code);
    
    @Query(value = "SELECT max(substring(code, :firstPos, length(code) - :firstPos + 1)) from seller where code like %:codePattern%", nativeQuery = true)
    Long nextSellerNumber(@Param("firstPos") int firstPos,
    		@Param("codePattern") String codePattern);
}
