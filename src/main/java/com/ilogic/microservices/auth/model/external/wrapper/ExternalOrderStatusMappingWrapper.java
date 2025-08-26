package com.ilogic.microservices.auth.model.external.wrapper;

import java.util.ArrayList;
import java.util.List;

import com.ilogic.microservices.auth.model.audit.ExternalOrderTriggerType;
import com.ilogic.microservices.auth.model.external.ExternalOrderStatusMapping;
import com.ilogic.microservices.model.order.OrderStatus;

public class ExternalOrderStatusMappingWrapper {

	private long id;

	private OrderStatus fromStatus;

	private String toStatus;

	private String description;

	private String remark;

	private String reasonCode;
	private String tplReasonCode;
	
	private Boolean isActive;

	private ExternalOrderTriggerType externalOrderTriggerType;
	
	private List<String> dataKeys;
	
	private String dataKeyType;
	
	public ExternalOrderStatusMappingWrapper() {
	}

	public ExternalOrderStatusMappingWrapper(ExternalOrderStatusMapping statusMapping) {
		this.id = statusMapping.getId();
		this.fromStatus = statusMapping.getFromStatus();
		this.toStatus = statusMapping.getToStatus();
		this.description = statusMapping.getDescription();
		this.remark = statusMapping.getRemark();
		this.reasonCode = statusMapping.getReasonCode();
		this.tplReasonCode = statusMapping.getTplReasonCode();
		this.isActive = statusMapping.getIsActive();
		this.externalOrderTriggerType = statusMapping.getTriggerType();
		this.dataKeyType = statusMapping.getDataKeyType();
		this.dataKeys = statusMapping.getDataKeys();
	}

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

	public String getToStatus() {
		return toStatus;
	}

	public void setToStatus(String toStatus) {
		this.toStatus = toStatus;
	}

	public String getDescription() {
		return description;
	}

	public void setDescription(String description) {
		this.description = description;
	}

	public String getRemark() {
		return remark;
	}

	public void setRemark(String remark) {
		this.remark = remark;
	}

	public Boolean getIsActive() {
		return isActive;
	}

	public void setIsActive(Boolean isActive) {
		this.isActive = isActive;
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

	public ExternalOrderTriggerType getExternalOrderTriggerType() {
		return externalOrderTriggerType;
	}

	public void setExternalOrderTriggerType(ExternalOrderTriggerType externalOrderTriggerType) {
		this.externalOrderTriggerType = externalOrderTriggerType;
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
