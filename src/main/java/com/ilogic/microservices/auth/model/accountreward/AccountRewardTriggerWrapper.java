package com.ilogic.microservices.auth.model.accountreward;

import java.util.Map;

import com.ilogic.microservices.auth.model.autoreward.AutoReward;
import com.ilogic.microservices.auth.model.order.OrderBooking;
import com.ilogic.microservices.model.order.OrderType;

public class AccountRewardTriggerWrapper {

	private AutoReward autoReward;
	private AccountRewardDetail detail;
	private AccountRewardDetailRecord record;
	private OrderBooking order;

	private Map<OrderType, Integer> orderTypesCount;

	public AccountRewardDetail getDetail() {
		return detail;
	}

	public void setDetail(AccountRewardDetail detail) {
		this.detail = detail;
	}

	public AccountRewardDetailRecord getRecord() {
		return record;
	}

	public void setRecord(AccountRewardDetailRecord record) {
		this.record = record;
	}

	public OrderBooking getOrder() {
		return order;
	}

	public void setOrder(OrderBooking order) {
		this.order = order;
	}

	public Map<OrderType, Integer> getOrderTypesCount() {
		return orderTypesCount;
	}

	public void setOrderTypesCount(Map<OrderType, Integer> orderTypesCount) {
		this.orderTypesCount = orderTypesCount;
	}

	public AutoReward getAutoReward() {
		return autoReward;
	}

	public void setAutoReward(AutoReward autoReward) {
		this.autoReward = autoReward;
	}

}