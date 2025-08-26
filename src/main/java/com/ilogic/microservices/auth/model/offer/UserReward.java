package com.ilogic.microservices.auth.model.offer;

import java.util.Date;
import java.util.List;

import com.ilogic.microservices.auth.model.OperatorType;
import com.ilogic.microservices.model.order.OrderType;

public class UserReward {

	private Long id;
	private String title;
	private String body;
	private String url;

	private String offerCode;
	private OperatorType offerType;
	private Long offerValue;
	private Long maxOfferValue;
	private Long minOrderTotalFee;

	private List<OrderType> orderTypes;
	private Date validFrom;
	private Date validTo;

	private Integer totalApplyCount;
	private Integer remainingApplyCount;

	public UserReward() {
	}

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public String getTitle() {
		return title;
	}

	public void setTitle(String title) {
		this.title = title;
	}

	public String getOfferCode() {
		return offerCode;
	}

	public void setOfferCode(String offerCode) {
		this.offerCode = offerCode;
	}

	public List<OrderType> getOrderTypes() {
		return orderTypes;
	}

	public void setOrderTypes(List<OrderType> orderTypes) {
		this.orderTypes = orderTypes;
	}

	public Date getValidFrom() {
		return validFrom;
	}

	public void setValidFrom(Date validFrom) {
		this.validFrom = validFrom;
	}

	public Date getValidTo() {
		return validTo;
	}

	public void setValidTo(Date validTo) {
		this.validTo = validTo;
	}

	public Integer getRemainingApplyCount() {
		return remainingApplyCount;
	}

	public void setRemainingApplyCount(Integer remainingApplyCount) {
		this.remainingApplyCount = remainingApplyCount;
	}

	public Integer getTotalApplyCount() {
		return totalApplyCount;
	}

	public void setTotalApplyCount(Integer totalApplyCount) {
		this.totalApplyCount = totalApplyCount;
	}

	public String getBody() {
		return body;
	}

	public void setBody(String body) {
		this.body = body;
	}

	public OperatorType getOfferType() {
		return offerType;
	}

	public void setOfferType(OperatorType offerType) {
		this.offerType = offerType;
	}

	public Long getOfferValue() {
		return offerValue;
	}

	public void setOfferValue(Long offerValue) {
		this.offerValue = offerValue;
	}

	public Long getMaxOfferValue() {
		return maxOfferValue;
	}

	public void setMaxOfferValue(Long maxOfferValue) {
		this.maxOfferValue = maxOfferValue;
	}

	public Long getMinOrderTotalFee() {
		return minOrderTotalFee;
	}

	public void setMinOrderTotalFee(Long minOrderTotalFee) {
		this.minOrderTotalFee = minOrderTotalFee;
	}

	public String getUrl() {
		return url;
	}

	public void setUrl(String url) {
		this.url = url;
	}

}