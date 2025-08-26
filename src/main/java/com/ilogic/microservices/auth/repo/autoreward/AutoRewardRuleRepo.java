package com.ilogic.microservices.auth.repo.autoreward;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.ilogic.microservices.auth.model.accountreward.RuleType;
import com.ilogic.microservices.auth.model.autoreward.AutoRewardRule;

@Repository
public interface AutoRewardRuleRepo extends JpaRepository<AutoRewardRule, Long> {

	AutoRewardRule findByAutoRewardIdAndType(Long id, RuleType type);
}