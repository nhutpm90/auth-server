package com.ilogic.microservices.auth.repo;

import org.springframework.data.jpa.repository.JpaRepository;

import com.ilogic.microservices.auth.model.BoxConfig;

public interface BoxConfigRepo extends JpaRepository<BoxConfig, Long> {

}
