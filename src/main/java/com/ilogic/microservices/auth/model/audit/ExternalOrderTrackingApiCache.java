package com.ilogic.microservices.auth.model.audit;

import java.util.Date;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;

@Entity
public class ExternalOrderTrackingApiCache {
	@Id
	@GeneratedValue(strategy = GenerationType.AUTO)
	private Long id;

	private Long trackingId;

	private Integer retryCount;

	@Column(columnDefinition = "TEXT")
	private String latestResponse;

	private Boolean success;
	
	private Date updated;

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public Long getTrackingId() {
		return trackingId;
	}

	public void setTrackingId(Long trackingId) {
		this.trackingId = trackingId;
	}

	public Integer getRetryCount() {
		return retryCount;
	}

	public void setRetryCount(Integer retryCount) {
		this.retryCount = retryCount;
	}

	public String getLatestResponse() {
		return latestResponse;
	}

	public void setLatestResponse(String latestResponse) {
		this.latestResponse = latestResponse;
	}

	public Boolean getSuccess() {
		return success;
	}

	public void setSuccess(Boolean success) {
		this.success = success;
	}

	public Date getUpdated() {
		return updated;
	}

	public void setUpdated(Date updated) {
		this.updated = updated;
	}

}
