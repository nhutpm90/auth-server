package com.ilogic.microservices.auth.repo.offer;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.ilogic.microservices.auth.model.offer.OfferPartner;

@Repository
public interface OfferPartnerRepo extends JpaRepository<OfferPartner, Long> {

	List<OfferPartner> findByServiceIdAndOfferId(String serviceId, Long offerId);
}