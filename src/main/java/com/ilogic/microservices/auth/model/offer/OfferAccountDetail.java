package com.ilogic.microservices.auth.model.offer;

import java.util.Date;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.EnumType;
import javax.persistence.Enumerated;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.ilogic.microservices.auth.model.payment.PaymentType;
import com.ilogic.microservices.model.order.OrderType;

@Entity
public class OfferAccountDetail {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private long id;

	private OrderType orderType;

	@Column(nullable = true)
	private PaymentType paymentType;

	private Long orderValue;

	private Long discountValue;

	private Long remainingOrderValue;

	private Long roundedRemainingOrderValue;

	private Date applyTime;

	@ManyToOne
	@JoinColumn(name = "offer_account_id", nullable = false)
	@JsonIgnore
	private OfferAccount offerAccount;

	@Enumerated(EnumType.STRING)
	private OfferDetailStatus status;

	public long getId() {
		return id;
	}

	public Long getOrderValue() {
		return orderValue;
	}

	public Long getDiscountValue() {
		return discountValue;
	}

	public OfferAccount getOfferAccount() {
		return offerAccount;
	}

	public void setId(long id) {
		this.id = id;
	}

	public void setOrderValue(Long orderValue) {
		this.orderValue = orderValue;
	}

	public void setDiscountValue(Long discountValue) {
		this.discountValue = discountValue;
	}

	public void setOfferAccount(OfferAccount offerAccount) {
		this.offerAccount = offerAccount;
	}

	public Long getRemainingOrderValue() {
		return remainingOrderValue;
	}

	public void setRemainingOrderValue(Long remainingOrderValue) {
		this.remainingOrderValue = remainingOrderValue;
	}

	public OrderType getOrderType() {
		return orderType;
	}

	public Date getApplyTime() {
		return applyTime;
	}

	public void setOrderType(OrderType orderType) {
		this.orderType = orderType;
	}

	public void setApplyTime(Date applyTime) {
		this.applyTime = applyTime;
	}

	public Long getRoundedRemainingOrderValue() {
		return roundedRemainingOrderValue;
	}

	public void setRoundedRemainingOrderValue(Long roundedRemainingOrderValue) {
		this.roundedRemainingOrderValue = roundedRemainingOrderValue;
	}

	public PaymentType getPaymentType() {
		return paymentType;
	}

	public void setPaymentType(PaymentType paymentType) {
		this.paymentType = paymentType;
	}

	public OfferDetailStatus getStatus() {
		return status;
	}

	public void setStatus(OfferDetailStatus status) {
		this.status = status;
	}
}