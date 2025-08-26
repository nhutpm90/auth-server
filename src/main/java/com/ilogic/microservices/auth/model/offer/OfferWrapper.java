package com.ilogic.microservices.auth.model.offer;

import java.util.List;
import java.util.Map;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.ilogic.microservices.auth.model.wrapper.BoxPricingWrapper;
import com.ilogic.microservices.auth.model.wrapper.PricingWrapper;
import com.ilogic.microservices.model.order.OrderType;

public class OfferWrapper {

	private String errorCode;

	private Map<OrderType, List<PricingWrapper>> pricingList;

	private List<BoxPricingWrapper> boxBookingPricingList;

	@JsonIgnore
	private Map<OrderType, List<PricingAdapter>> pricingAdapterMap;
	
	public String getErrorCode() {
		return errorCode;
	}

	public Map<OrderType, List<PricingWrapper>> getPricingList() {
		return pricingList;
	}

	public void setErrorCode(String errorCode) {
		this.errorCode = errorCode;
	}

	public void setPricingList(Map<OrderType, List<PricingWrapper>> pricingList) {
		this.pricingList = pricingList;
	}

	public List<BoxPricingWrapper> getBoxBookingPricingList() {
		return boxBookingPricingList;
	}

	public void setBoxBookingPricingList(List<BoxPricingWrapper> boxBookingPricingList) {
		this.boxBookingPricingList = boxBookingPricingList;
	}

	public Map<OrderType, List<PricingAdapter>> getPricingAdapterMap() {
		return pricingAdapterMap;
	}

	public void setPricingAdapterMap(Map<OrderType, List<PricingAdapter>> pricingAdapterMap) {
		this.pricingAdapterMap = pricingAdapterMap;
	}
}