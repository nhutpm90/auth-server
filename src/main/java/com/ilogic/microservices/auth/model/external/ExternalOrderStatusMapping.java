package com.ilogic.microservices.auth.model.external;

import java.util.ArrayList;
import java.util.List;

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
import javax.persistence.ManyToOne;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.ilogic.microservices.auth.model.audit.ExternalOrderTriggerType;
import com.ilogic.microservices.model.order.OrderStatus;

@Entity
public class ExternalOrderStatusMapping {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private long id;

	@Enumerated(EnumType.STRING)
	private OrderStatus fromStatus;

	private String toStatus;

	private String description;

	private String remark;

	private String reasonCode;
	private String tplReasonCode;
	
	private Boolean isActive;

	@ManyToOne
	@JoinColumn(name = "external_api_key_id", nullable = false)
	@JsonIgnore
	private ExternalApiKey externalApiKey;

	private String apiVersion;
	
	@Column
	@Enumerated(EnumType.STRING)
	private ExternalOrderTriggerType triggerType;
	
	private String dataKeyType;
	
	@ElementCollection(targetClass = String.class, fetch = FetchType.EAGER)
	private List<String> dataKeys = new ArrayList<String>();
	
	public long getId() {
		return id;
	}

	public void setId(long id) {
		this.id = id;
	}

	public OrderStatus getFromStatus() {
		return fromStatus;
	}

	public void setFromStatus(OrderStatus fromStatus) {
		this.fromStatus = fromStatus;
	}

	public ExternalApiKey getExternalApiKey() {
		return externalApiKey;
	}

	public void setExternalApiKey(ExternalApiKey externalApiKey) {
		this.externalApiKey = externalApiKey;
	}

	public String getDescription() {
		return description;
	}

	public void setDescription(String description) {
		this.description = description;
	}

	public Boolean getIsActive() {
		return isActive;
	}

	public void setIsActive(Boolean isActive) {
		this.isActive = isActive;
	}

	public String getToStatus() {
		return toStatus;
	}

	public void setToStatus(String toStatus) {
		this.toStatus = toStatus;
	}

	public String getRemark() {
		return remark;
	}

	public void setRemark(String remark) {
		this.remark = remark;
	}

	public String getApiVersion() {
		return apiVersion;
	}

	public void setApiVersion(String apiVersion) {
		this.apiVersion = apiVersion;
	}

	public String getReasonCode() {
		return reasonCode;
	}

	public void setReasonCode(String reasonCode) {
		this.reasonCode = reasonCode;
	}

	public String getTplReasonCode() {
		return tplReasonCode;
	}

	public void setTplReasonCode(String tplReasonCode) {
		this.tplReasonCode = tplReasonCode;
	}

	public ExternalOrderTriggerType getTriggerType() {
		return triggerType;
	}

	public void setTriggerType(ExternalOrderTriggerType triggerType) {
		this.triggerType = triggerType;
	}

	public List<String> getDataKeys() {
		return dataKeys;
	}

	public void setDataKeys(List<String> dataKeys) {
		this.dataKeys = dataKeys;
	}

	public String getDataKeyType() {
		return dataKeyType;
	}

	public void setDataKeyType(String dataKeyType) {
		this.dataKeyType = dataKeyType;
	}
}