package com.ilogic.microservices.auth.repo.offer;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.ilogic.microservices.auth.model.offer.OfferAccountDetail;

@Repository
public interface OfferAccountDetailRepo extends JpaRepository<OfferAccountDetail, Long> {

}