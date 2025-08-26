package com.ilogic.microservices.auth.repo;

import java.util.List;

import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;
import org.springframework.data.repository.query.Param;

import com.ilogic.microservices.auth.model.Driver;

public interface DriverRepo extends Repository<Driver, Long> {
    Driver findOne(Long id);
    Driver save(Driver driver);
    
    @Query("SELECT t FROM Driver t WHERE LOWER(t.driverCode) LIKE CONCAT('%', LOWER(:driverCode), '%')")
    List<Driver> filterByDriverCode(@Param("driverCode") String driverCode,
    		Pageable pageRequest);
    
    @Query("SELECT t FROM Driver t WHERE LOWER(t.driverCode) = LOWER(:driverCode)")
    Driver findByDriverCode(@Param("driverCode") String driverCode);
}
