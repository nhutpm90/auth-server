package com.ilogic.microservices.auth.model.marketing;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import javax.persistence.CascadeType;
import javax.persistence.Column;
import javax.persistence.ElementCollection;
import javax.persistence.Entity;
import javax.persistence.EnumType;
import javax.persistence.Enumerated;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.OneToOne;
import javax.persistence.PrePersist;
import javax.persistence.PreUpdate;

import org.hibernate.annotations.ColumnDefault;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.ilogic.microservices.auth.model.offer.Offer;
import com.ilogic.microservices.auth.util.SecurityUtil;
import com.ilogic.microservices.model.marketing.MarketingNotificationType;

@Entity
@JsonInclude(JsonInclude.Include.NON_EMPTY)
public class MarketingNotification {

	@Id
	@GeneratedValue(strategy = GenerationType.AUTO)
	private Long id;

	@Column(nullable = false)
	@Enumerated(EnumType.STRING)
	private MarketingNotificationType type;

	@OneToOne(fetch = FetchType.EAGER, cascade = CascadeType.ALL)
	@JoinColumn(name = "offer_id")
	private Offer offer;

	private String url;

	private String title;

	private String body;

	@Column(unique = true)
	private String marketingCode;

	private String createdBy; // username

	private String updatedBy; // username

	private Date created;

	private Date updated;

	@ElementCollection(targetClass = String.class)
	private List<String> notificationAccounts = new ArrayList<String>();
	
	@ColumnDefault("false")
	private Boolean isActive;

	@PrePersist
	protected void onCreate() {
		Date now = new Date();

		String userName = SecurityUtil.getCurrentUserName();
		this.setCreatedBy(userName);
		this.setUpdatedBy(userName);
		this.setCreated(now);
		this.setUpdated(now);
	}

	@PreUpdate
	protected void onUpdate() {
		this.setUpdated(new Date());
		String userName = SecurityUtil.getCurrentUserName();
		this.setCreated(getCreated());
		this.setCreatedBy(getCreatedBy());
		this.setUpdatedBy(userName);
	}

	public Boolean getIsActive() {
		return isActive;
	}

	public void setIsActive(Boolean isActive) {
		this.isActive = isActive;
	}

	public String getCreatedBy() {
		return createdBy;
	}

	public void setCreatedBy(String createdBy) {
		this.createdBy = createdBy;
	}

	public String getUpdatedBy() {
		return updatedBy;
	}

	public void setUpdatedBy(String updatedBy) {
		this.updatedBy = updatedBy;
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

	public String getMarketingCode() {
		return marketingCode;
	}

	public void setMarketingCode(String marketingCode) {
		this.marketingCode = marketingCode;
	}

	public MarketingNotificationType getType() {
		return type;
	}

	public void setType(MarketingNotificationType type) {
		this.type = type;
	}

	public String getTitle() {
		return title;
	}

	public void setTitle(String title) {
		this.title = title;
	}

	public String getBody() {
		return body;
	}

	public void setBody(String body) {
		this.body = body;
	}

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public String getUrl() {
		return url;
	}

	public void setUrl(String url) {
		this.url = url;
	}

	public Offer getOffer() {
		return offer;
	}

	public void setOffer(Offer offer) {
		this.offer = offer;
	}

	public List<String> getNotificationAccounts() {
		return notificationAccounts;
	}

	public void setNotificationAccounts(List<String> notificationAccounts) {
		this.notificationAccounts = notificationAccounts;
	}
}
