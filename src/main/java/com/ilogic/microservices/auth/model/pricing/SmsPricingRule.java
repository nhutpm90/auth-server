package com.ilogic.microservices.auth.model.pricing;

import java.util.Date;

import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.PreUpdate;

/**
 * SMS pricing rule
 */
@Entity
public class SmsPricingRule {
	/**
	 * MySQL doesn't support sequences.
	 */
	@Id
	@GeneratedValue(strategy = GenerationType.AUTO)
	private Long id;
	
	// Base price applied for a SMS
	private Long basePrice;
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

}
