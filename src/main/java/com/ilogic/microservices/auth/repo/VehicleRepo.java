package com.ilogic.microservices.auth.repo;

import org.springframework.data.repository.Repository;

import com.ilogic.microservices.auth.model.Vehicle;

public interface VehicleRepo extends Repository<Vehicle, Long> {
    Vehicle findOne(Long id);
    Vehicle save(Vehicle vehicle);
}
