package com.ilogic.microservices.auth.repo.selling;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.ilogic.microservices.auth.model.selling.HubSelling;

@Repository
public interface HubSellingRepo extends JpaRepository<HubSelling, Long> {

	@Query("SELECT g FROM HubSelling g WHERE g.isActive = true")
	List<HubSelling> getActiveHubs();
	
	HubSelling findByHubCode(String hubCode);
	
}