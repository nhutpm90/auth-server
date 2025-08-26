package com.ilogic.microservices.auth.model.offer;

import java.util.Date;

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
public class OfferPartnerDetail {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private long id;

	private OrderType orderType;

	private PaymentType paymentType;
	
	private Long orderValue;

	private Long discountValue;

	private Long remainingOrderValue;

	private Long roundedRemainingOrderValue;

	private Date applyTime;

	@ManyToOne
	@JoinColumn(name = "offer_partner_id", nullable = false)
	@JsonIgnore
	private OfferPartner offerPartner;

	@Enumerated(EnumType.STRING)
	private OfferDetailStatus status;

	public long getId() {
		return id;
	}

	public void setId(long id) {
		this.id = id;
	}

	public OrderType getOrderType() {
		return orderType;
	}

	public void setOrderType(OrderType orderType) {
		this.orderType = orderType;
	}

	public Long getOrderValue() {
		return orderValue;
	}

	public void setOrderValue(Long orderValue) {
		this.orderValue = orderValue;
	}

	public Long getDiscountValue() {
		return discountValue;
	}

	public void setDiscountValue(Long discountValue) {
		this.discountValue = discountValue;
	}

	public Long getRemainingOrderValue() {
		return remainingOrderValue;
	}

	public void setRemainingOrderValue(Long remainingOrderValue) {
		this.remainingOrderValue = remainingOrderValue;
	}

	public Long getRoundedRemainingOrderValue() {
		return roundedRemainingOrderValue;
	}

	public void setRoundedRemainingOrderValue(Long roundedRemainingOrderValue) {
		this.roundedRemainingOrderValue = roundedRemainingOrderValue;
	}

	public Date getApplyTime() {
		return applyTime;
	}

	public void setApplyTime(Date applyTime) {
		this.applyTime = applyTime;
	}

	public OfferPartner getOfferPartner() {
		return offerPartner;
	}

	public void setOfferPartner(OfferPartner offerPartner) {
		this.offerPartner = offerPartner;
	}

	public OfferDetailStatus getStatus() {
		return status;
	}

	public void setStatus(OfferDetailStatus status) {
		this.status = status;
	}

	public PaymentType getPaymentType() {
		return paymentType;
	}

	public void setPaymentType(PaymentType paymentType) {
		this.paymentType = paymentType;
	}
}