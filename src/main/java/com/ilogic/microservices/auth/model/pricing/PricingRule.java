package com.ilogic.microservices.auth.model.pricing;

import javax.persistence.Entity;
import javax.persistence.EnumType;
import javax.persistence.Enumerated;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;

import com.ilogic.microservices.auth.model.ConditionType;
import com.ilogic.microservices.auth.model.order.ParcelDimension;
import com.ilogic.microservices.model.order.OrderType;

/**
 * FO pricing rule
 */
@Entity
public class PricingRule {
	/**
	 * MySQL doesn't support sequences.
	 */
	@Id
	@GeneratedValue(strategy = GenerationType.AUTO)
	private Long id;
	
	@Enumerated(EnumType.STRING)
	private OrderType orderType;	
	@Enumerated(EnumType.STRING)
	private ParcelDimension parcelSize;
	private String vehicles;
	
	@Enumerated(EnumType.STRING)
	private ConditionType conditionType;	
	private Long distanceLimit;	
	
	private Long baseDistance;
	private Long pricePerKm;
	private Long basePrice;
	private Double factor;	
	
	private Integer ruleChainNo;	
	
	private String templateName;

	public Integer getRuleChainNo() {
		return ruleChainNo;
	}

	public void setRuleChainNo(Integer ruleChainNo) {
		this.ruleChainNo = ruleChainNo;
	}

	public OrderType getOrderType() {
		return orderType;
	}

	public void setOrderType(OrderType orderType) {
		this.orderType = orderType;
	}

	public Long getDistanceLimit() {
		return distanceLimit;
	}

	public void setDistanceLimit(Long distanceLimit) {
		this.distanceLimit = distanceLimit;
	}

	public Double getFactor() {
		return factor;
	}

	public void setFactor(Double factor) {
		this.factor = factor;
	}

	public Long getPricePerKm() {
		return pricePerKm;
	}

	public void setPricePerKm(Long pricePerKm) {
		this.pricePerKm = pricePerKm;
	}

	public Long getBasePrice() {
		return basePrice;
	}

	public void setBasePrice(Long basePrice) {
		this.basePrice = basePrice;
	}

	public ConditionType getCondition() {
		return conditionType;
	}

	public void setCondition(ConditionType condition) {
		this.conditionType = condition;
	}

	public ParcelDimension getSize() {
		return parcelSize;
	}

	public void setSize(ParcelDimension size) {
		this.parcelSize = size;
	}

	public Long getBaseDistance() {
		return baseDistance;
	}

	public void setBaseDistance(Long baseDistance) {
		this.baseDistance = baseDistance;
	}

	public String getVehicles() {
		return vehicles;
	}

	public void setVehicles(String vehicles) {
		this.vehicles = vehicles;
	}

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public String getTemplateName() {
		return templateName;
	}

	public void setTemplateName(String templateName) {
		this.templateName = templateName;
	}
}
