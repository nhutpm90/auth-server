package com.ilogic.microservices.auth.repo.order;

import java.util.List;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;
import org.springframework.data.repository.query.Param;

import com.ilogic.microservices.auth.model.payment.PaymentCode;

public interface PaymentCodeRepo extends Repository<PaymentCode, Long> {
	PaymentCode findOne(Long id);
	PaymentCode save(PaymentCode paymentCode);
	
    @Query("SELECT t FROM PaymentCode t WHERE t.paymentCode = :paymentCode AND t.accountType = :accountType")
    List<PaymentCode> findByPaymentCodeAndAccountType(
    		@Param("paymentCode") String paymentCode, 
    		@Param("accountType") String accountType); 	
}