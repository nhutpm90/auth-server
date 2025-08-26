package com.ilogic.microservices.auth.model.wrapper;

import java.io.Serializable;

import javax.persistence.EnumType;
import javax.persistence.Enumerated;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.ilogic.microservices.auth.model.offer.Offer;
import com.ilogic.microservices.model.marketing.MarketingNotificationType;

public class MarketingWrapper implements Serializable {

	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;

	private Long id;
	
	@Enumerated(EnumType.STRING)
	private MarketingNotificationType type;
	
	@JsonIgnoreProperties({ "handler","hibernateLazyInitializer" })
	private Offer offer;
	
	private String url;
	
	private String title;
	
	private String body;
	
	private Boolean isActive;
	
	
	public MarketingWrapper(Long id, String type, Offer offer, String url, String title, String body, Boolean isActive) {
		this.setId(id);
		this.setType(MarketingNotificationType.valueOf(type));
		this.setOffer(offer);
		this.setUrl(url);
		this.setTitle(title);
		this.setBody(body);
		this.setIsActive(isActive);
	}

	public Offer getOffer() {
		return offer;
	}

	public void setOffer(Offer offer) {
		this.offer = offer;
	}

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public MarketingNotificationType getType() {
		return type;
	}

	public void setType(MarketingNotificationType type) {
		this.type = type;
	}

	public String getUrl() {
		return url;
	}

	public void setUrl(String url) {
		this.url = url;
	}

	public String getBody() {
		return body;
	}

	public void setBody(String body) {
		this.body = body;
	}

	public Boolean getIsActive() {
		return isActive;
	}

	public void setIsActive(Boolean isActive) {
		this.isActive = isActive;
	}

	public String getTitle() {
		return title;
	}

	public void setTitle(String title) {
		this.title = title;
	}
	
}
