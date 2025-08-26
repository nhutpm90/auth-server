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
import com.ilogic.microservices.auth.model.Account;
import com.ilogic.microservices.auth.model.payment.PaymentType;
import com.ilogic.microservices.model.order.OrderType;

@Entity
public class OfferAccount {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private long id;

	@ManyToOne
	@JoinColumn(name = "offer_id", nullable = false)
	@JsonIgnore
	private Offer offer;
	
	@ManyToOne
	@JoinColumn(name = "account_id", nullable = false)
	@JsonIgnore
	private Account account;
	
	private Long budgetCount;
	
	private Integer redemptionCount;
	private Integer redemptionCountInDay;
	private Integer redemptionCountInWeek;
	private Integer redemptionCountInMonth;

	@OneToMany(cascade = CascadeType.ALL, fetch = FetchType.LAZY, mappedBy = "offerAccount")
	private List<OfferAccountDetail> offerAccountDetails = new ArrayList<OfferAccountDetail>();
	
	public OfferAccountDetail addOfferAccountDetail(Long orderValue, OrderType orderType, 
			Long discountValue, Long remainingValue, Long roundedRemainingValue, PaymentType paymentType) {
		OfferAccountDetail offerAccountDetail = new OfferAccountDetail();
		offerAccountDetail.setOrderValue(orderValue);
		offerAccountDetail.setOrderType(orderType);
		offerAccountDetail.setDiscountValue(discountValue);
		offerAccountDetail.setRemainingOrderValue(remainingValue);
		offerAccountDetail.setRoundedRemainingOrderValue(roundedRemainingValue);
		offerAccountDetail.setPaymentType(paymentType);
		offerAccountDetail.setApplyTime(new Date());
		offerAccountDetail.setOfferAccount(this);
		offerAccountDetail.setStatus(OfferDetailStatus.APPLIED);
		
		budgetCount = budgetCount == null ? discountValue : budgetCount + discountValue;
		redemptionCount = redemptionCount == null ? 1 : redemptionCount + 1;
		redemptionCountInDay = redemptionCountInDay == null ? 1 : redemptionCountInDay + 1;
		redemptionCountInWeek = redemptionCountInWeek == null ? 1 : redemptionCountInWeek + 1;
		redemptionCountInMonth = redemptionCountInMonth == null ? 1 : redemptionCountInMonth + 1;
		
		Long budgetCount = this.offer.getBudgetCount();
		budgetCount = budgetCount == null ? discountValue : budgetCount + discountValue;
		this.offer.setBudgetCount(budgetCount);
		
		Long accRedemptionCount = this.offer.getRedemptionCount();
		accRedemptionCount = accRedemptionCount == null ? 1 : accRedemptionCount + 1;
		this.offer.setRedemptionCount(accRedemptionCount);
		
		this.offerAccountDetails.add(offerAccountDetail);
		return offerAccountDetail;
	}
	
	public long getId() {
		return id;
	}

	public Integer getRedemptionCountInMonth() {
		return redemptionCountInMonth;
	}

	public Integer getRedemptionCountInWeek() {
		return redemptionCountInWeek;
	}

	public void setId(long id) {
		this.id = id;
	}

	public void setRedemptionCountInMonth(Integer redemptionCountInMonth) {
		this.redemptionCountInMonth = redemptionCountInMonth;
	}

	public void setRedemptionCountInWeek(Integer redemptionCountInWeek) {
		this.redemptionCountInWeek = redemptionCountInWeek;
	}

	public Offer getOffer() {
		return offer;
	}

	public void setOffer(Offer offer) {
		this.offer = offer;
	}

	public Account getAccount() {
		return account;
	}

	public void setAccount(Account account) {
		this.account = account;
	}

	public Integer getRedemptionCount() {
		return redemptionCount;
	}

	public void setRedemptionCount(Integer redemptionCount) {
		this.redemptionCount = redemptionCount;
	}

	public Integer getRedemptionCountInDay() {
		return redemptionCountInDay;
	}

	public void setRedemptionCountInDay(Integer redemptionCountInDay) {
		this.redemptionCountInDay = redemptionCountInDay;
	}

	public List<OfferAccountDetail> getOfferAccountDetails() {
		return offerAccountDetails;
	}

	public void setOfferAccountDetails(List<OfferAccountDetail> offerAccountDetails) {
		this.offerAccountDetails = offerAccountDetails;
	}

	public Long getBudgetCount() {
		return budgetCount;
	}

	public void setBudgetCount(Long budgetCount) {
		this.budgetCount = budgetCount;
	}
}