package com.ilogic.microservices.auth.repo.report;

import org.springframework.data.jpa.repository.JpaRepository;

import com.ilogic.microservices.auth.model.report.CachedReport;

public interface CachedReportRepo extends JpaRepository<CachedReport, Long> {
	
	CachedReport findByOrderCode(String orderCode);
	
}
