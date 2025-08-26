package com.ilogic.microservices.auth.repo.app;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;
import org.springframework.data.repository.query.Param;

import com.ilogic.microservices.auth.model.app.AppInfo;

public interface AppInfoRepo extends Repository<AppInfo, Long> {
	AppInfo findOne(Long id);
	AppInfo save(AppInfo appInfo);
	
	@Query("SELECT a FROM AppInfo a WHERE a.appName = :appName")
	AppInfo findByAppName(@Param("appName") String appName);
}
