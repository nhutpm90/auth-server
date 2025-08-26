package com.ilogic.microservices.auth.repo.accountreward;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.ilogic.microservices.auth.model.accountreward.AccountRewardDetailRecord;

@Repository
public interface AccountRewardDetailRecordRepo extends JpaRepository<AccountRewardDetailRecord, Long> {

	AccountRewardDetailRecord findByOrderId(Long orderId);
	
	AccountRewardDetailRecord findByAccountId(Long accouuntId);
}