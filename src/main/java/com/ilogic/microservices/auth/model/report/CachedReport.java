package com.ilogic.microservices.auth.model.report;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;

@Entity
public class CachedReport {

	@Id
	@GeneratedValue(strategy = GenerationType.AUTO)
	private Long id;

	@Column(unique = true)
	private String orderCode;

	@Column(columnDefinition = "TEXT")
	private String cachedJson;

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public String getOrderCode() {
		return orderCode;
	}

	public void setOrderCode(String orderCode) {
		this.orderCode = orderCode;
	}

	public String getCachedJson() {
		return cachedJson;
	}

	public void setCachedJson(String cachedJson) {
		this.cachedJson = cachedJson;
	}

}
