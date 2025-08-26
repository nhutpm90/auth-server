package com.ilogic.microservices.auth.model.pricing;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.EnumType;
import javax.persistence.Enumerated;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.ilogic.microservices.auth.model.ConditionType;
import com.ilogic.microservices.auth.model.OperatorType;

@Entity
public class SpecialPricingRule {
	/**
	 * MySQL doesn't support sequences.
	 */
	@Id
	@GeneratedValue(strategy = GenerationType.AUTO)
	@JsonIgnore
	private Long id;
	
	@Column(unique = true)
	private String ruleName;
	
	@Enumerated(EnumType.STRING)
	private OperatorType operator;	
	private Long ruleValue;
	
	@Enumerated(EnumType.STRING)
	private ConditionType conditionType;	
	private Long conditionValue;
	
	private Integer ruleNo;
	
	public SpecialPricingRule(){
	}
	
	public SpecialPricingRule(String ruleName, 
			OperatorType operator, Long ruleValue){
		this.setRuleName(ruleName);
		this.setOperator(operator);
		this.setRuleValue(ruleValue);
	}
	
	public Long getRuleValue() {
		return ruleValue;
	}
	public void setRuleValue(Long ruleValue) {
		this.ruleValue = ruleValue;
	}
	public OperatorType getOperator() {
		return operator;
	}
	public void setOperator(OperatorType operator) {
		this.operator = operator;
	}
	public String getRuleName() {
		return ruleName;
	}
	public void setRuleName(String ruleName) {
		this.ruleName = ruleName;
	}

	public Long getConditionValue() {
		return conditionValue;
	}

	public void setConditionValue(Long conditionValue) {
		this.conditionValue = conditionValue;
	}

	public ConditionType getConditionType() {
		return conditionType;
	}

	public void setConditionType(ConditionType conditionType) {
		this.conditionType = conditionType;
	}

	public Integer getRuleNo() {
		return ruleNo;
	}

	public void setRuleNo(Integer ruleNo) {
		this.ruleNo = ruleNo;
	}
}
