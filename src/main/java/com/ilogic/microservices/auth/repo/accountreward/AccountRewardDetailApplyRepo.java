package com.ilogic.microservices.auth.repo.accountreward;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.ilogic.microservices.auth.model.accountreward.AccountRewardDetailApply;
import com.ilogic.microservices.model.order.OrderType;

@Repository
public interface AccountRewardDetailApplyRepo extends JpaRepository<AccountRewardDetailApply, Long> {

	List<AccountRewardDetailApply> findByAccountRewardDetailId(Long id);
	
	AccountRewardDetailApply findByAccountRewardDetailIdAndOrderType(Long id, OrderType orderType);
	
	AccountRewardDetailApply findByAccountRewardDetailIdAndReferralId(Long id, Long referralId);
}