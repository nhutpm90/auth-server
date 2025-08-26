package com.ilogic.microservices.auth.model.offer;

import com.ilogic.microservices.auth.model.payment.PaymentType;

public class PricingAdapter {

	private Object data;

	private Long preTotalFee;
	private Long totalFee;
	private Long discount;
	private String offerCode;

	private Long roundedTotalFee;

	private PaymentType paymentType;

	public Object getData() {
		return data;
	}

	public Long getPreTotalFee() {
		return preTotalFee;
	}

	public Long getTotalFee() {
		return totalFee;
	}

	public Long getDiscount() {
		return discount;
	}

	public String getOfferCode() {
		return offerCode;
	}

	public void setData(Object data) {
		this.data = data;
	}

	public void setPreTotalFee(Long preTotalFee) {
		this.preTotalFee = preTotalFee;
	}

	public void setTotalFee(Long totalFee) {
		this.totalFee = totalFee;
	}

	public void setDiscount(Long discount) {
		this.discount = discount;
	}

	public void setOfferCode(String offerCode) {
		this.offerCode = offerCode;
	}

	public Long getRoundedTotalFee() {
		return roundedTotalFee;
	}

	public void setRoundedTotalFee(Long roundedTotalFee) {
		this.roundedTotalFee = roundedTotalFee;
	}

	public PaymentType getPaymentType() {
		return paymentType;
	}

	public void setPaymentType(PaymentType paymentType) {
		this.paymentType = paymentType;
	}

}