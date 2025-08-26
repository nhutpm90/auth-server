package com.ilogic.microservices.auth.repo.report;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;
import org.springframework.data.repository.query.Param;

import com.ilogic.microservices.auth.model.report.Invoice;

public interface InvoiceRepo extends Repository<Invoice, Long> {
	Invoice findOne(Long id);
	Invoice save(Invoice invoice);
    
    @Query("SELECT i FROM Invoice i WHERE i.orderCode = :orderCode")
    Invoice findByOrderCode(@Param("orderCode") String orderCode);  
}
