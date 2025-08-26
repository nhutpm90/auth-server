package com.ilogic.microservices.auth.repo;

import org.springframework.data.jpa.repository.JpaRepository;

import com.ilogic.microservices.auth.model.BoxAudit;

public interface BoxAuditRepo extends JpaRepository<BoxAudit, Long> {

}
