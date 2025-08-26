package com.ilogic.microservices.auth.repo;

import java.util.Date;
import java.util.Optional;

import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

import com.ilogic.microservices.auth.model.Account;
import com.ilogic.microservices.auth.model.Hub;
import com.ilogic.microservices.auth.model.HubAccount;

public interface HubAccountRepo extends Repository<HubAccount, Long> {	
	HubAccount findOne(Long id);
	HubAccount save(HubAccount hubAccount);

	@Transactional
	@Modifying(clearAutomatically = true)
	@Query("UPDATE Account a SET a.enabled = true "
			+ "WHERE a.id IN (SELECT h.id FROM HubAccount h WHERE h.activateToken = :activateToken AND h.activateTokenExperation >= :curTime)")
	int activateAccount(@Param("activateToken") String activateToken, @Param("curTime") Date curTime);
	
	@Query("SELECT a FROM Account a WHERE a.enabled = true AND a.username = :username")
	Optional<Account> findActiveAccountByUsername(@Param("username") String username);
	
	@Query("SELECT h FROM HubAccount ha JOIN ha.hub h WHERE ha.id = :userid")
	Hub getHubByUserId(@Param("userid") long userid);
		
}
