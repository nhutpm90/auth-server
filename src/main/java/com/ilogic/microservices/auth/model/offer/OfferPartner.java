package com.ilogic.microservices.auth.model.offer;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import javax.persistence.CascadeType;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.OneToMany;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.ilogic.microservices.auth.model.payment.PaymentType;
import com.ilogic.microservices.model.order.OrderType;

@Entity
public class OfferPartner {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private long id;

	@ManyToOne
	@JoinColumn(name = "offer_id", nullable = false)
	@JsonIgnore
	private Offer offer;
	
	private String serviceId;
	
	private Long budgetCount;
	
	private Integer redemptionCount;

	@OneToMany(cascade = CascadeType.ALL, fetch = FetchType.LAZY, mappedBy = "offerPartner")
	private List<OfferPartnerDetail> offerPartnerDetails = new ArrayList<OfferPartnerDetail>();

	public OfferPartnerDetail addOfferPartnerDetail(Long orderValue, OrderType orderType, 
			Long discountValue, Long remainingValue, Long roundedRemainingValue, PaymentType paymentType) {
		OfferPartnerDetail offerPartnerDetail = new OfferPartnerDetail();
		offerPartnerDetail.setOrderValue(orderValue);
		offerPartnerDetail.setOrderType(orderType);
		offerPartnerDetail.setPaymentType(paymentType);
		offerPartnerDetail.setDiscountValue(discountValue);
		offerPartnerDetail.setRemainingOrderValue(remainingValue);
		offerPartnerDetail.setRoundedRemainingOrderValue(roundedRemainingValue);
		offerPartnerDetail.setApplyTime(new Date());
		offerPartnerDetail.setOfferPartner(this);
		offerPartnerDetail.setStatus(OfferDetailStatus.APPLIED);
		
		budgetCount = budgetCount == null ? discountValue : budgetCount + discountValue;
		redemptionCount = redemptionCount == null ? 1 : redemptionCount + 1;
		
		Long budgetCount = this.offer.getBudgetCount();
		budgetCount = budgetCount == null ? discountValue : budgetCount + discountValue;
		this.offer.setBudgetCount(budgetCount);
		
		Long redemptionCount = this.offer.getRedemptionCount();
		redemptionCount = redemptionCount == null ? 1 : redemptionCount + 1;
		this.offer.setRedemptionCount(redemptionCount);
		
		this.offerPartnerDetails.add(offerPartnerDetail);
		return offerPartnerDetail;
	}
	
	public long getId() {
		return id;
	}

	public void setId(long id) {
		this.id = id;
	}

	public Offer getOffer() {
		return offer;
	}

	public void setOffer(Offer offer) {
		this.offer = offer;
	}

	public String getServiceId() {
		return serviceId;
	}

	public void setServiceId(String serviceId) {
		this.serviceId = serviceId;
	}

	public Long getBudgetCount() {
		return budgetCount;
	}

	public void setBudgetCount(Long budgetCount) {
		this.budgetCount = budgetCount;
	}

	public Integer getRedemptionCount() {
		return redemptionCount;
	}

	public void setRedemptionCount(Integer redemptionCount) {
		this.redemptionCount = redemptionCount;
	}

	public List<OfferPartnerDetail> getOfferPartnerDetails() {
		return offerPartnerDetails;
	}

	public void setOfferPartnerDetails(List<OfferPartnerDetail> offerPartnerDetails) {
		this.offerPartnerDetails = offerPartnerDetails;
	}
}