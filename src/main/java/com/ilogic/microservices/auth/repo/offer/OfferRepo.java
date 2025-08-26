package com.ilogic.microservices.auth.repo.offer;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.ilogic.microservices.auth.model.offer.Offer;

@Repository
public interface OfferRepo extends JpaRepository<Offer, Long> {
    Offer findByOfferCode(String offerCode);
}