package com.ilogic.microservices.auth.model.external.lel.wrapper;

public class TplToTpsUpdateStatusRequestWrapper {

	private String tplSlug;
	private String trackingNumber;
	private String status;
	private String tplStatus;
	private Long processedDate;
	
	private String reasonCode;
	private String tplReasonCode;

	private TplToTpsGeocoding geocoding;

	private TplToTpsProperties properties;

	private String hubCode;
	
	public String getTplSlug() {
		return tplSlug;
	}

	public void setTplSlug(String tplSlug) {
		this.tplSlug = tplSlug;
	}

	public String getTrackingNumber() {
		return trackingNumber;
	}

	public void setTrackingNumber(String trackingNumber) {
		this.trackingNumber = trackingNumber;
	}

	public String getStatus() {
		return status;
	}

	public void setStatus(String status) {
		this.status = status;
	}

	public Long getProcessedDate() {
		return processedDate;
	}

	public void setProcessedDate(Long processedDate) {
		this.processedDate = processedDate;
	}

	public String getTplReasonCode() {
		return tplReasonCode;
	}

	public void setTplReasonCode(String tplReasonCode) {
		this.tplReasonCode = tplReasonCode;
	}

	public TplToTpsGeocoding getGeocoding() {
		return geocoding;
	}

	public void setGeocoding(TplToTpsGeocoding geocoding) {
		this.geocoding = geocoding;
	}

	public TplToTpsProperties getProperties() {
		return properties;
	}

	public void setProperties(TplToTpsProperties properties) {
		this.properties = properties;
	}

	public String getTplStatus() {
		return tplStatus;
	}

	public void setTplStatus(String tplStatus) {
		this.tplStatus = tplStatus;
	}

	public String getReasonCode() {
		return reasonCode;
	}

	public void setReasonCode(String reasonCode) {
		this.reasonCode = reasonCode;
	}

	public String getHubCode() {
		return hubCode;
	}

	public void setHubCode(String hubCode) {
		this.hubCode = hubCode;
	}
}
