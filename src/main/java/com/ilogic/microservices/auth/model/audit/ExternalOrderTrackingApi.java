package com.ilogic.microservices.auth.model.audit;

import java.util.Date;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.EnumType;
import javax.persistence.Enumerated;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.PrePersist;
import javax.persistence.Transient;

@Entity
public class ExternalOrderTrackingApi {
	@Id
	@GeneratedValue(strategy = GenerationType.AUTO)
	private Long id;

	private String orderCode;
	private String waybill;
	
	@Column(columnDefinition = "TEXT")
	private String request;

	@Column(columnDefinition = "TEXT")
	private String response;

	@Column(columnDefinition = "TEXT")
	private String error;

	@Column
	@Enumerated(EnumType.STRING)
	private ExternalOrderTrackingType trackingType;

	@Column
	@Enumerated(EnumType.STRING)
	private ExternalOrderTriggerType triggerType;

	@Column
	@Enumerated(EnumType.STRING)
	private ExternalOrderTriggerResult triggerResult;

	private String serviceId;
	private Long apiId;
	
	private Date created;
	private Date updated;

	@Column(columnDefinition = "TEXT")
	private String reTriggerResponse;
	
	@Column(columnDefinition = "TEXT")
	private String reTriggerError;
	
	@Transient
	private Integer retryCount;

	@Transient
	private String latestResponse;

	@Transient
	private Boolean success;
	
	@Transient
	private Date updatedCache;

	@PrePersist
	protected void onCreate() {
		Date now = new Date();
		this.setCreated(now);
	}
	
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

	public String getRequest() {
		return request;
	}

	public void setRequest(String request) {
		this.request = request;
	}

	public String getResponse() {
		return response;
	}

	public void setResponse(String response) {
		this.response = response;
	}

	public ExternalOrderTrackingType getTrackingType() {
		return trackingType;
	}

	public void setTrackingType(ExternalOrderTrackingType trackingType) {
		this.trackingType = trackingType;
	}

	public ExternalOrderTriggerType getTriggerType() {
		return triggerType;
	}

	public void setTriggerType(ExternalOrderTriggerType triggerType) {
		this.triggerType = triggerType;
	}

	public Date getUpdated() {
		return updated;
	}

	public void setUpdated(Date updated) {
		this.updated = updated;
	}

	public ExternalOrderTriggerResult getTriggerResult() {
		return triggerResult;
	}

	public void setTriggerResult(ExternalOrderTriggerResult triggerResult) {
		this.triggerResult = triggerResult;
	}

	public String getError() {
		return error;
	}

	public void setError(String error) {
		this.error = error;
	}

	public String getServiceId() {
		return serviceId;
	}

	public void setServiceId(String serviceId) {
		this.serviceId = serviceId;
	}

	public Date getCreated() {
		return created;
	}

	public void setCreated(Date created) {
		this.created = created;
	}

	public String getReTriggerResponse() {
		return reTriggerResponse;
	}

	public void setReTriggerResponse(String reTriggerResponse) {
		this.reTriggerResponse = reTriggerResponse;
	}

	public String getReTriggerError() {
		return reTriggerError;
	}

	public void setReTriggerError(String reTriggerError) {
		this.reTriggerError = reTriggerError;
	}

	public Long getApiId() {
		return apiId;
	}

	public void setApiId(Long apiId) {
		this.apiId = apiId;
	}

	public String getWaybill() {
		return waybill;
	}

	public void setWaybill(String waybill) {
		this.waybill = waybill;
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
	public Date getUpdatedCache() {
		return updatedCache;
	}

	public void setUpdatedCache(Date updatedCache) {
		this.updatedCache = updatedCache;
	}
}
