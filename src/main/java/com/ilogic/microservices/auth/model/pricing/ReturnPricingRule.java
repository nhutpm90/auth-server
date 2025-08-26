package com.ilogic.microservices.auth.model.pricing;

import java.util.Date;

import javax.persistence.Entity;
import javax.persistence.EnumType;
import javax.persistence.Enumerated;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.PreUpdate;

import com.ilogic.microservices.auth.model.order.ParcelDimension;

@Entity
public class ReturnPricingRule {
	/**
	 * MySQL doesn't support sequences.
	 */
	@Id
	@GeneratedValue(strategy = GenerationType.AUTO)
	private Long id;
	
	// Base price applied for a SMS
	private Long basePrice;
	
	@Enumerated(EnumType.STRING)
	private ParcelDimension parcelSize;
	
	private Double factor;	
	private Integer ruleChainNo;
	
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

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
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

	public String getTemplateName() {
		return templateName;
	}

	public void setTemplateName(String templateName) {
		this.templateName = templateName;
	}

	public ParcelDimension getParcelSize() {
		return parcelSize;
	}

	public void setParcelSize(ParcelDimension parcelSize) {
		this.parcelSize = parcelSize;
	}

}
