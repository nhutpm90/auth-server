package com.ilogic.microservices.auth.model.wrapper;

import java.util.List;

import com.ilogic.microservices.auth.model.offer.Offer;

public class OfferDetailsWrapper {
	private Offer offer;
	private List<OfferDetailWrapper> offerDetails;

	public Offer getOffer() {
		return offer;
	}

	public void setOffer(Offer offer) {
		this.offer = offer;
	}

	public List<OfferDetailWrapper> getOfferDetails() {
		return offerDetails;
	}

	public void setOfferDetails(List<OfferDetailWrapper> offerDetails) {
		this.offerDetails = offerDetails;
	}

}
