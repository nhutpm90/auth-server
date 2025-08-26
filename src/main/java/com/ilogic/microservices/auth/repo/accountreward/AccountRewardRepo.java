package com.ilogic.microservices.auth.repo.accountreward;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.ilogic.microservices.auth.model.accountreward.AccountReward;
import com.ilogic.microservices.auth.model.autoreward.RewardStatus;

@Repository
public interface AccountRewardRepo extends JpaRepository<AccountReward, Long> {
	
	List<AccountReward> findByAccountId(Long accountId);
	
	List<AccountReward> findByAccountIdAndStatus(Long accountId, RewardStatus status);
}