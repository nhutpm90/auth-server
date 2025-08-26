package com.ilogic.microservices.auth.repo.statistic;

import java.util.Date;
import java.util.List;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;
import org.springframework.data.repository.query.Param;

import com.ilogic.microservices.auth.model.Account;
import com.ilogic.microservices.auth.model.wrapper.StatisticWrapper;


public interface CustomerStatisticRepo extends Repository<Account, Long>  {
		
	@Query(" SELECT new com.ilogic.microservices.auth.model.wrapper.StatisticWrapper('CUSTOMER', count(a)) "
			+ "FROM Account a JOIN a.roles r WHERE size(a.roles)= 1 AND a.created BETWEEN :fromDate AND :toDate )" )
 	public List<StatisticWrapper> countCustomer(@Param("fromDate")Date fromDate, @Param("toDate")Date toDate);
}
