package com.ilogic.microservices.auth.model.autoreward;

import java.util.ArrayList;
import java.util.List;

import javax.persistence.ElementCollection;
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
public class AutoRewardCondition {

	@Id
	@GeneratedValue(strategy = GenerationType.AUTO)
	private Long id;

	@ManyToOne
	@JoinColumn(name = "auto_reward_rule_id", nullable = false)
	@JsonIgnore
	private AutoRewardRule autoRewardRule;

	@ElementCollection(targetClass = OrderType.class)
	private List<OrderType> orderTypes = new ArrayList<OrderType>();

	@ElementCollection(targetClass = PaymentType.class)
	private List<PaymentType> paymentTypes = new ArrayList<PaymentType>();

	private Long minOrderTotalFee;

	private Integer maxApplyCount;

	@Enumerated(EnumType.STRING)
	private ConditionType type;

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public List<OrderType> getOrderTypes() {
		return orderTypes;
	}

	public void setOrderTypes(List<OrderType> orderTypes) {
		this.orderTypes = orderTypes;
	}

	public List<PaymentType> getPaymentTypes() {
		return paymentTypes;
	}

	public void setPaymentTypes(List<PaymentType> paymentTypes) {
		this.paymentTypes = paymentTypes;
	}

	public Long getMinOrderTotalFee() {
		return minOrderTotalFee;
	}

	public void setMinOrderTotalFee(Long minOrderTotalFee) {
		this.minOrderTotalFee = minOrderTotalFee;
	}

	public Integer getMaxApplyCount() {
		return maxApplyCount;
	}

	public void setMaxApplyCount(Integer maxApplyCount) {
		this.maxApplyCount = maxApplyCount;
	}

	public AutoRewardRule getAutoRewardRule() {
		return autoRewardRule;
	}

	public void setAutoRewardRule(AutoRewardRule autoRewardRule) {
		this.autoRewardRule = autoRewardRule;
	}

	public ConditionType getType() {
		return type;
	}

	public void setType(ConditionType type) {
		this.type = type;
	}

}