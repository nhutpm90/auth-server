package com.ilogic.microservices.auth.repo.accountreward;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.ilogic.microservices.auth.model.accountreward.AccountRewardDetail;
import com.ilogic.microservices.auth.model.accountreward.RuleType;

@Repository
public interface AccountRewardDetailRepo extends JpaRepository<AccountRewardDetail, Long> {

	AccountRewardDetail findByAccountRewardIdAndType(Long id, RuleType type);
}