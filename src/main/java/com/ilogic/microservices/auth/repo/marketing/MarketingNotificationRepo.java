package com.ilogic.microservices.auth.repo.marketing;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.ilogic.microservices.auth.model.marketing.MarketingNotification;
import com.ilogic.microservices.auth.model.offer.Offer;

@Repository
public interface MarketingNotificationRepo extends JpaRepository<MarketingNotification, Long> {
	MarketingNotification findByOffer(Offer offer);
}