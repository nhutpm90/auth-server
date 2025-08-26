package com.ilogic.microservices.auth.repo.seller;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;
import org.springframework.data.repository.query.Param;

import com.ilogic.microservices.auth.model.seller.Seller;
import com.ilogic.microservices.auth.model.seller.Warehouse;

public interface WarehouseRepo extends Repository<Warehouse, Long> {
	Warehouse findOne(Long id);
	Warehouse save(Warehouse warehouse);
       
    @Query("SELECT w FROM Warehouse w WHERE LOWER(w.code) = LOWER(:code)")
    Seller findByCode(@Param("code") String code);
    
    @Query(value = "SELECT max(substring(code, :firstPos, length(code) - :firstPos + 1)) from warehouse where code like %:codePattern%", nativeQuery = true)
    Long nextSellerNumber(@Param("firstPos") int firstPos,
    		@Param("codePattern") String codePattern);
}
