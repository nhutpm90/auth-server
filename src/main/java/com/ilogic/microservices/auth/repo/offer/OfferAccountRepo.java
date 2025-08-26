package com.ilogic.microservices.auth.repo.offer;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.ilogic.microservices.auth.model.offer.OfferAccount;

@Repository
public interface OfferAccountRepo extends JpaRepository<OfferAccount, Long> {

	List<OfferAccount> findByAccountIdAndOfferId(Long accountId, Long offerId);
}