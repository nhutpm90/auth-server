package com.ilogic.microservices.auth.repo;

import org.springframework.data.repository.Repository;

import com.ilogic.microservices.auth.model.WorkingTime;

public interface WorkingTimeRepo extends Repository<WorkingTime, Long> {
	WorkingTime findOne(Long id);
	WorkingTime save(WorkingTime workingTime);
}
