package com.ilogic.microservices.auth.model.accountreward;

import java.util.ArrayList;
import java.util.List;

import javax.persistence.ElementCollection;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.ilogic.microservices.model.order.OrderType;

@Entity
public class AccountRewardDetailApply {

	@Id
	@GeneratedValue(strategy = GenerationType.AUTO)
	private Long id;

	@ManyToOne
	@JoinColumn(name = "account_reward_detail_id", nullable = false)
	@JsonIgnore
	private AccountRewardDetail accountRewardDetail;

	private OrderType orderType;

	private Long referralId;

	private Integer applyCount;

	@ElementCollection(targetClass = Long.class)
	private List<Long> orders = new ArrayList<Long>();

	@ElementCollection(targetClass = Long.class)
	private List<Long> accounts = new ArrayList<Long>();

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public AccountRewardDetail getAccountRewardDetail() {
		return accountRewardDetail;
	}

	public void setAccountRewardDetail(AccountRewardDetail accountRewardDetail) {
		this.accountRewardDetail = accountRewardDetail;
	}

	public OrderType getOrderType() {
		return orderType;
	}

	public void setOrderType(OrderType orderType) {
		this.orderType = orderType;
	}

	public Integer getApplyCount() {
		return applyCount;
	}

	public void setApplyCount(Integer applyCount) {
		this.applyCount = applyCount;
	}

	public List<Long> getOrders() {
		return orders;
	}

	public void setOrders(List<Long> orders) {
		this.orders = orders;
	}

	public Long getReferralId() {
		return referralId;
	}

	public void setReferralId(Long referralId) {
		this.referralId = referralId;
	}

	public List<Long> getAccounts() {
		return accounts;
	}

	public void setAccounts(List<Long> accounts) {
		this.accounts = accounts;
	}

}