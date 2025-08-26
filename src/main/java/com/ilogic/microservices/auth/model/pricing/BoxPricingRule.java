package com.ilogic.microservices.auth.model.pricing;

import java.util.Date;

import javax.persistence.Entity;
import javax.persistence.EnumType;
import javax.persistence.Enumerated;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.PreUpdate;

import com.ilogic.microservices.auth.model.BoxSize;
import com.ilogic.microservices.auth.model.ConditionType;
import com.ilogic.microservices.auth.model.LocationType;

/**
 * Box Booking pricing rule
 */
@Entity
public class BoxPricingRule {
	/**
	 * MySQL doesn't support sequences.
	 */
	@Id
	@GeneratedValue(strategy = GenerationType.AUTO)
	private Long id;
	
	@Enumerated(EnumType.STRING)
	private BoxSize boxSize;	
	
	@Enumerated(EnumType.STRING)
	private ConditionType conditionType;	
	private Long hourLimit;	
	
	private Long basePrice;
	private Double factor;	
	private Integer ruleChainNo;

	@Enumerated(EnumType.STRING)
	private LocationType locationType;	
	
	@Enumerated(EnumType.STRING)
	private BoxPricingType pricingType;
	
	private Date updated;
	private String updatedBy;	
	
	private String templateName;

	@PreUpdate
	protected void onUpdate() {
		this.setUpdated(new Date());
	}
	
	public Integer getRuleChainNo() {
		return ruleChainNo;
	}

	public void setRuleChainNo(Integer ruleChainNo) {
		this.ruleChainNo = ruleChainNo;
	}

	public Double getFactor() {
		return factor;
	}

	public void setFactor(Double factor) {
		this.factor = factor;
	}

	public Long getBasePrice() {
		return basePrice;
	}

	public void setBasePrice(Long basePrice) {
		this.basePrice = basePrice;
	}

	public ConditionType getConditionType() {
		return conditionType;
	}

	public void setConditionType(ConditionType conditionType) {
		this.conditionType = conditionType;
	}

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public Long getHourLimit() {
		return hourLimit;
	}

	public void setHourLimit(Long hourLimit) {
		this.hourLimit = hourLimit;
	}

	public BoxSize getBoxSize() {
		return boxSize;
	}

	public void setBoxSize(BoxSize boxSize) {
		this.boxSize = boxSize;
	}

	public BoxPricingType getPricingType() {
		return pricingType;
	}

	public void setType(BoxPricingType pricingType) {
		this.pricingType = pricingType;
	}

	public String getUpdatedBy() {
		return updatedBy;
	}

	public void setUpdatedBy(String updatedBy) {
		this.updatedBy = updatedBy;
	}

	public Date getUpdated() {
		return updated;
	}

	public void setUpdated(Date updated) {
		this.updated = updated;
	}

	public LocationType getLocationType() {
		return locationType;
	}

	public void setLocationType(LocationType locationType) {
		this.locationType = locationType;
	}

	public String getTemplateName() {
		return templateName;
	}

	public void setTemplateName(String templateName) {
		this.templateName = templateName;
	}

}
