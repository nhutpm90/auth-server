package com.ilogic.microservices.auth.repo.offer;

import java.util.List;

import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;

import com.ilogic.microservices.auth.model.offer.OfferCampaign;

public interface OfferCampaignRepo extends Repository<OfferCampaign, Long> {
    OfferCampaign findOne(Long id);
    OfferCampaign save(OfferCampaign offerCampaign);
    
    @Query("SELECT t FROM OfferCampaign t")
    List<OfferCampaign> findAll(Pageable pageRequest);
}
