package com.ilogic.microservices.auth.repo.order;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;
import org.springframework.data.repository.query.Param;

import com.ilogic.microservices.auth.model.bag.Bag;

public interface BagRepo extends Repository<Bag, Long> {
	Bag findOne(Long id);
	Bag save(Bag bag);
	
	@Query("SELECT b FROM Bag b WHERE b.bagCode = :bagCode")
	Bag findByCode(@Param("bagCode") String bagCode);
}
