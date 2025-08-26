package com.ilogic.microservices.auth.repo.offer;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.ilogic.microservices.auth.model.offer.OfferApplyRange;

@Repository
public interface OfferApplyRangeRepo extends JpaRepository<OfferApplyRange, Long> {
	
	List<OfferApplyRange> findByOfferId(Long offerId);
}
