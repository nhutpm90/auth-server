package com.ilogic.microservices.auth.model.selling;

import java.util.Date;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.EnumType;
import javax.persistence.Enumerated;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.OneToOne;

@Entity
public class SellingBoxToken {

	@Id
	@GeneratedValue(strategy = GenerationType.AUTO)
	private Long id;

	@OneToOne
	private SellingOrder sellingOrder;

	private String token;
	private String phoneNumber;

	private boolean isActive;

	private Date created;
	private Date updated;
	private Date used;
	private String usedBy;

	private String dropOffToken;
	private Date dropOffTokenCreated;
	private Date dropOffTokenUsed;
	private String dropOffTokenUsedBy;
	
	@Column(nullable = false)
	@Enumerated(EnumType.STRING)
	private SellingBoxTokenStatus tokenStatus;

	private String smsCodeResult;

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public String getToken() {
		return token;
	}

	public void setToken(String token) {
		this.token = token;
	}

	public String getPhoneNumber() {
		return phoneNumber;
	}

	public void setPhoneNumber(String phoneNumber) {
		this.phoneNumber = phoneNumber;
	}

	public boolean isActive() {
		return isActive;
	}

	public void setActive(boolean isActive) {
		this.isActive = isActive;
	}

	public String getUsedBy() {
		return usedBy;
	}

	public void setUsedBy(String usedBy) {
		this.usedBy = usedBy;
	}

	public String getSmsCodeResult() {
		return smsCodeResult;
	}

	public void setSmsCodeResult(String smsCodeResult) {
		this.smsCodeResult = smsCodeResult;
	}

	public SellingOrder getSellingOrder() {
		return sellingOrder;
	}

	public void setSellingOrder(SellingOrder sellingOrder) {
		this.sellingOrder = sellingOrder;
	}

	public Date getCreated() {
		return created;
	}

	public void setCreated(Date created) {
		this.created = created;
	}

	public Date getUpdated() {
		return updated;
	}

	public void setUpdated(Date updated) {
		this.updated = updated;
	}

	public Date getUsed() {
		return used;
	}

	public void setUsed(Date used) {
		this.used = used;
	}

	public SellingBoxTokenStatus getTokenStatus() {
		return tokenStatus;
	}

	public void setTokenStatus(SellingBoxTokenStatus tokenStatus) {
		this.tokenStatus = tokenStatus;
	}

	public String getDropOffToken() {
		return dropOffToken;
	}

	public void setDropOffToken(String dropOffToken) {
		this.dropOffToken = dropOffToken;
	}

	public Date getDropOffTokenCreated() {
		return dropOffTokenCreated;
	}

	public void setDropOffTokenCreated(Date dropOffTokenCreated) {
		this.dropOffTokenCreated = dropOffTokenCreated;
	}

	public Date getDropOffTokenUsed() {
		return dropOffTokenUsed;
	}

	public void setDropOffTokenUsed(Date dropOffTokenUsed) {
		this.dropOffTokenUsed = dropOffTokenUsed;
	}

	public String getDropOffTokenUsedBy() {
		return dropOffTokenUsedBy;
	}

	public void setDropOffTokenUsedBy(String dropOffTokenUsedBy) {
		this.dropOffTokenUsedBy = dropOffTokenUsedBy;
	}
}