package com.ilogic.microservices.auth.model.offer;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.ilogic.microservices.auth.model.Account;
import com.ilogic.microservices.auth.model.payment.PaymentType;

public class OfferEntity {

	private Long offerId;
	private Long offerTransId;

	private String errorCode;
	private Long discount;
	private Long remainingValue;

	private Long roundedRemainingValue;

	private PaymentType paymentType;

	@JsonIgnore
	private Account account;

	public Long getDiscount() {
		return discount;
	}

	public void setDiscount(Long discount) {
		this.discount = discount;
	}

	public Long getRemainingValue() {
		return remainingValue;
	}

	public void setRemainingValue(Long remainingValue) {
		this.remainingValue = remainingValue;
	}

	public String getErrorCode() {
		return errorCode;
	}

	public void setErrorCode(String errorCode) {
		this.errorCode = errorCode;
	}

	public Account getAccount() {
		return account;
	}

	public void setAccount(Account account) {
		this.account = account;
	}

	public Long getOfferId() {
		return offerId;
	}

	public void setOfferId(Long offerId) {
		this.offerId = offerId;
	}

	public Long getOfferTransId() {
		return offerTransId;
	}

	public void setOfferTransId(Long offerTransId) {
		this.offerTransId = offerTransId;
	}

	public Long getRoundedRemainingValue() {
		return roundedRemainingValue;
	}

	public void setRoundedRemainingValue(Long roundedRemainingValue) {
		this.roundedRemainingValue = roundedRemainingValue;
	}

	public PaymentType getPaymentType() {
		return paymentType;
	}

	public void setPaymentType(PaymentType paymentType) {
		this.paymentType = paymentType;
	}

}