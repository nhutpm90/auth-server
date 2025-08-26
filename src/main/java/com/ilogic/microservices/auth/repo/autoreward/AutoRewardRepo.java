package com.ilogic.microservices.auth.repo.autoreward;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.ilogic.microservices.auth.model.autoreward.AutoReward;
import com.ilogic.microservices.auth.model.autoreward.RewardStatus;

@Repository
public interface AutoRewardRepo extends JpaRepository<AutoReward, Long> {
	
	List<AutoReward> findByStatus(RewardStatus status);
}