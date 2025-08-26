package com.ilogic.microservices.auth.model.offer;

import java.util.Date;

import com.ilogic.microservices.auth.model.payment.PaymentType;
import com.ilogic.microservices.model.order.OrderType;

public class OfferAccountDetailWrapper {

	private long id;
	private OrderType orderType;
	private PaymentType paymentType;
	private Long orderValue;
	private Long discountValue;
	private Long remainingOrderValue;
	private Long roundedRemainingOrderValue;
	private Date applyTime;

	private String accountName;
	private String orderCode;

	private String phoneNumber;
	private String dropOffHubCode;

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

	public PaymentType getPaymentType() {
		return paymentType;
	}

	public void setPaymentType(PaymentType paymentType) {
		this.paymentType = paymentType;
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

	public OfferDetailStatus getStatus() {
		return status;
	}

	public void setStatus(OfferDetailStatus status) {
		this.status = status;
	}

	public String getAccountName() {
		return accountName;
	}

	public void setAccountName(String accountName) {
		this.accountName = accountName;
	}

	public String getOrderCode() {
		return orderCode;
	}

	public void setOrderCode(String orderCode) {
		this.orderCode = orderCode;
	}

	public String getPhoneNumber() {
		return phoneNumber;
	}

	public void setPhoneNumber(String phoneNumber) {
		this.phoneNumber = phoneNumber;
	}

	public String getDropOffHubCode() {
		return dropOffHubCode;
	}

	public void setDropOffHubCode(String dropOffHubCode) {
		this.dropOffHubCode = dropOffHubCode;
	}
}