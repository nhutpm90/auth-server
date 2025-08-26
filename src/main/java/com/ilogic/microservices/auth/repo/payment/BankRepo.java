package com.ilogic.microservices.auth.repo.payment;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;
import org.springframework.data.repository.query.Param;

import com.ilogic.microservices.auth.model.payment.Bank;

public interface BankRepo extends Repository<Bank, Long> {
	Bank findOne(Long id);
	Bank save(Bank bank);
	
	@Query("SELECT b FROM Bank b WHERE UPPER(b.name) = :bankName OR UPPER(b.code) = :bankName")
	Bank findByBankName(@Param("bankName") String bankName);
}
