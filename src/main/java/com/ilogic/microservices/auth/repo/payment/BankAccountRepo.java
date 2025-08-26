package com.ilogic.microservices.auth.repo.payment;

import org.springframework.data.repository.Repository;

import com.ilogic.microservices.auth.model.payment.BankAccount;

public interface BankAccountRepo extends Repository<BankAccount, Long> {
	BankAccount findOne(Long id);
	BankAccount save(BankAccount bankInfo);
}
