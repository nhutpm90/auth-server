package com.ilogic.microservices.auth.repo.statistic;

import java.util.Date;
import java.util.List;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;
import org.springframework.data.repository.query.Param;

import com.ilogic.microservices.auth.model.Driver;
import com.ilogic.microservices.auth.model.wrapper.StatisticWrapper;

public interface DriverStatisticRepo extends Repository<Driver, Long> {

	@Query(" SELECT new com.ilogic.microservices.auth.model.wrapper.StatisticWrapper(d.accountStatus,count(d))"
			+ " FROM Account d "
			+ " WHERE d.created BETWEEN :fromDate AND :toDate "
			+ " AND 'ROLE_DRIVER' MEMBER OF d.roles "
			+ " GROUP BY d.accountStatus ")
 	public List<StatisticWrapper> countDriverByStatus(@Param("fromDate")Date fromDate, @Param("toDate")Date toDate);
	
	@Query(" SELECT new com.ilogic.microservices.auth.model.wrapper.StatisticWrapper("
			+ "	CASE WHEN d.accountNonLocked = true THEN 'DRIVER_ACTIVE' ELSE 'DRIVER_DISABLE' END "
			+ " ,count(d))"
			+ " FROM Account d "
			+ " WHERE d.created BETWEEN :fromDate AND :toDate "
			+ " AND 'ROLE_DRIVER' MEMBER OF d.roles "
			+ " GROUP BY d.accountNonLocked ")
 	public List<StatisticWrapper> countDriverByLockStatus(@Param("fromDate")Date fromDate, @Param("toDate")Date toDate);
	
	
}
