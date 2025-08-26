package com.ilogic.microservices.auth.model.autoreward;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import javax.persistence.CascadeType;
import javax.persistence.Entity;
import javax.persistence.EnumType;
import javax.persistence.Enumerated;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.OneToMany;
import javax.persistence.PrePersist;

@Entity
public class AutoReward {

	@Id
	@GeneratedValue(strategy = GenerationType.AUTO)
	private Long id;

	private Date validFrom;

	private Date validTo;

	private String description;

	@Enumerated(EnumType.STRING)
	private RewardStatus status;

	@OneToMany(cascade = CascadeType.ALL, fetch = FetchType.LAZY, mappedBy = "autoReward")
	private List<AutoRewardRule> autoRewardRules = new ArrayList<AutoRewardRule>();

	private Date created;

	@PrePersist
	protected void onCreate() {
		this.setCreated(new Date());
	}

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public Date getValidFrom() {
		return validFrom;
	}

	public void setValidFrom(Date validFrom) {
		this.validFrom = validFrom;
	}

	public Date getValidTo() {
		return validTo;
	}

	public void setValidTo(Date validTo) {
		this.validTo = validTo;
	}

	public RewardStatus getStatus() {
		return status;
	}

	public void setStatus(RewardStatus status) {
		this.status = status;
	}

	public List<AutoRewardRule> getAutoRewardRules() {
		return autoRewardRules;
	}

	public void setAutoRewardRules(List<AutoRewardRule> autoRewardRules) {
		this.autoRewardRules = autoRewardRules;
	}

	public Date getCreated() {
		return created;
	}

	public void setCreated(Date created) {
		this.created = created;
	}

	public String getDescription() {
		return description;
	}

	public void setDescription(String description) {
		this.description = description;
	}

}