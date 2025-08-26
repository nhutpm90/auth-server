package com.ilogic.microservices.auth.repo.autoreward;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.ilogic.microservices.auth.model.autoreward.AutoRewardNotification;

@Repository
public interface AutoRewardNotificationRepo extends JpaRepository<AutoRewardNotification, Long> {

}