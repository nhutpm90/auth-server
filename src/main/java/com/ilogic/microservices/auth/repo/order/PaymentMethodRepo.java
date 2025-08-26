package com.ilogic.microservices.auth.repo.order;

import java.util.List;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;
import org.springframework.data.repository.query.Param;

import com.ilogic.microservices.auth.model.payment.PaymentMethod;
import com.ilogic.microservices.auth.model.payment.PaymentType;

public interface PaymentMethodRepo extends Repository<PaymentMethod, Long> {
	PaymentMethod findOne(Long id);
	PaymentMethod save(PaymentMethod paymentMethod);
	
	@Query("SELECT p FROM PaymentMethod p WHERE p.type = :paymentType")
	List<PaymentMethod> findByPaymentType(@Param("paymentType") PaymentType paymentType);
}
