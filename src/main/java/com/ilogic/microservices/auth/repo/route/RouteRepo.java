package com.ilogic.microservices.auth.repo.route;

import java.util.List;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;


import com.ilogic.microservices.auth.model.route.Route;

public interface RouteRepo extends Repository<Route, Long> {
	Route findOne(Long id);
	Route save(Route route);
	
	@Query("SELECT DISTINCT(r.source) FROM Route r WHERE r.active = true")
	List<String> findOperatingSource();
	
	@Query("SELECT DISTINCT(r.destination) FROM Route r WHERE r.active = true")
	List<String> findOperatingDestination();
	
}
