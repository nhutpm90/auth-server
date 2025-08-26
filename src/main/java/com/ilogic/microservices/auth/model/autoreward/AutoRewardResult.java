package com.ilogic.microservices.auth.model.autoreward;

import java.util.ArrayList;
import java.util.List;

import javax.persistence.CascadeType;
import javax.persistence.Entity;
import javax.persistence.EnumType;
import javax.persistence.Enumerated;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.OneToMany;

import com.fasterxml.jackson.annotation.JsonIgnore;

@Entity
public class AutoRewardResult {

	@Id
	@GeneratedValue(strategy = GenerationType.AUTO)
	private Long id;

	@ManyToOne
	@JoinColumn(name = "auto_reward_rule_id", nullable = false)
	@JsonIgnore
	private AutoRewardRule autoRewardRule;

	private Integer totalApplyCountFrom;
	private Integer totalApplyCountTo;

	@Enumerated(EnumType.STRING)
	private ApplyTo applyTo;

	@Enumerated(EnumType.STRING)
	private RewardAction action;

	private Boolean notifyFcm;
	private Boolean notifyEmail;

	@OneToMany(cascade = CascadeType.ALL, fetch = FetchType.LAZY, mappedBy = "autoRewardResult")
	private List<AutoRewardNotification> autoRewardNotifications = new ArrayList<AutoRewardNotification>();

	@OneToMany(cascade = CascadeType.ALL, fetch = FetchType.LAZY, mappedBy = "autoRewardResult")
	private List<AutoRewardMarketing> autoRewardMarketings = new ArrayList<AutoRewardMarketing>();

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public AutoRewardRule getAutoRewardRule() {
		return autoRewardRule;
	}

	public void setAutoRewardRule(AutoRewardRule autoRewardRule) {
		this.autoRewardRule = autoRewardRule;
	}

	public Integer getTotalApplyCountFrom() {
		return totalApplyCountFrom;
	}

	public void setTotalApplyCountFrom(Integer totalApplyCountFrom) {
		this.totalApplyCountFrom = totalApplyCountFrom;
	}

	public Integer getTotalApplyCountTo() {
		return totalApplyCountTo;
	}

	public void setTotalApplyCountTo(Integer totalApplyCountTo) {
		this.totalApplyCountTo = totalApplyCountTo;
	}

	public ApplyTo getApplyTo() {
		return applyTo;
	}

	public void setApplyTo(ApplyTo applyTo) {
		this.applyTo = applyTo;
	}

	public RewardAction getAction() {
		return action;
	}

	public void setAction(RewardAction action) {
		this.action = action;
	}

	public Boolean getNotifyFcm() {
		return notifyFcm;
	}

	public void setNotifyFcm(Boolean notifyFcm) {
		this.notifyFcm = notifyFcm;
	}

	public Boolean getNotifyEmail() {
		return notifyEmail;
	}

	public void setNotifyEmail(Boolean notifyEmail) {
		this.notifyEmail = notifyEmail;
	}

	public List<AutoRewardNotification> getAutoRewardNotifications() {
		return autoRewardNotifications;
	}

	public void setAutoRewardNotifications(List<AutoRewardNotification> autoRewardNotifications) {
		this.autoRewardNotifications = autoRewardNotifications;
	}

	public List<AutoRewardMarketing> getAutoRewardMarketings() {
		return autoRewardMarketings;
	}

	public void setAutoRewardMarketings(List<AutoRewardMarketing> autoRewardMarketings) {
		this.autoRewardMarketings = autoRewardMarketings;
	}
}