package com.ilogic.microservices.auth.repo.seller;

import java.util.List;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;
import org.springframework.data.repository.query.Param;

import com.ilogic.microservices.auth.model.seller.Customer;

public interface CustomerRepo extends Repository<Customer, Long> {
	Customer findOne(Long id);
	Customer save(Customer customer);
	
	@Query("SELECT c FROM Customer c JOIN c.location l JOIN c.contact ct WHERE c.sellerId = :sellerId AND LOWER(ct.phoneNumber) = LOWER(:phoneNumber) AND LOWER(ct.name) = LOWER(:name) AND LOWER(l.address) = LOWER(:address)")
	List<Customer> findCustomer(
			@Param("sellerId") Long sellerId,
			@Param("phoneNumber") String phoneNumber,
			@Param("name") String name,
			@Param("address") String address);
}
