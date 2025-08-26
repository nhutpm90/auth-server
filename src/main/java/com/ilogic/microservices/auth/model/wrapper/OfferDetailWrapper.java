package com.ilogic.microservices.auth.model.wrapper;

import java.util.Date;

import com.ilogic.microservices.model.order.OrderType;

public class OfferDetailWrapper {

	private long id;
	private OrderType orderType;
	private Long orderValue;
	private Long discountValue;
	private Long remainingOrderValue;
	private Long roundedRemainingOrderValue;
	private Date applyTime;
	
	private String fullName;
	private String phoneNumber;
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
	public String getFullName() {
		return fullName;
	}
	public void setFullName(String fullName) {
		this.fullName = fullName;
	}
	public String getPhoneNumber() {
		return phoneNumber;
	}
	public void setPhoneNumber(String phoneNumber) {
		this.phoneNumber = phoneNumber;
	}
}
