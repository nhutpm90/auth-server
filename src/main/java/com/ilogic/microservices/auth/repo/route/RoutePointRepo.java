package com.ilogic.microservices.auth.repo.route;

import org.springframework.data.repository.Repository;

import com.ilogic.microservices.auth.model.route.RoutePoint;

public interface RoutePointRepo extends Repository<RoutePoint, Long> {
	RoutePoint findOne(Long id);
	RoutePoint save(RoutePoint routePoint);
}
