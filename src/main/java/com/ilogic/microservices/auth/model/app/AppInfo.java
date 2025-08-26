package com.ilogic.microservices.auth.model.app;

import java.util.Date;
import java.util.List;

import javax.persistence.Column;
import javax.persistence.ElementCollection;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.PreUpdate;

@Entity
public class AppInfo {

	@Id
	@GeneratedValue(strategy = GenerationType.AUTO)
	private Long id;

	private String appName;
	private String version;
	private Long buildCode;
	private String url;
	private Boolean forceUpdate;

	private String resourceVersion;
	private String resourceUrl;

	private Date updated;
	private String updatedBy;

	private String resourcePath;
	private String appPath;
	
	// system status
	private Boolean ready;
	
	@Column(columnDefinition="TEXT")
	private String customConfigs;
	
	private String resAssets;
	private String resAssetsVersion;

	private Integer monitorHubMaxCount;
	private Boolean skipKyc;
	
	@ElementCollection(targetClass = String.class)
	private List<String> spamEmail;
	
	@ElementCollection(targetClass = String.class)
	private List<String> disableBoxBookingSms;

	private Boolean autoRetriggerApi;
	private Integer retryFailedApiMaxCount;
	
	@ElementCollection(targetClass = String.class)
	private List<String> cachedReportPartners; 
	
	private Boolean skipCheckCustomerInstantOrder;
	private String skipCheckCustomerHubCodes;
	
	@PreUpdate
	protected void onUpdate() {
		this.setUpdated(new Date());
	}

	public String getAppName() {
		return appName;
	}

	public void setAppName(String appName) {
		this.appName = appName;
	}

	public String getVersion() {
		return version;
	}

	public void setVersion(String version) {
		this.version = version;
	}

	public String getUrl() {
		return url;
	}

	public void setUrl(String url) {
		this.url = url;
	}

	public Boolean getForceUpdate() {
		return forceUpdate;
	}

	public void setForceUpdate(Boolean forceUpdate) {
		this.forceUpdate = forceUpdate;
	}

	public Date getUpdated() {
		return updated;
	}

	public void setUpdated(Date updated) {
		this.updated = updated;
	}

	public String getUpdatedBy() {
		return updatedBy;
	}

	public void setUpdatedBy(String updatedBy) {
		this.updatedBy = updatedBy;
	}

	public String getResourceUrl() {
		return resourceUrl;
	}

	public void setResourceUrl(String resourceUrl) {
		this.resourceUrl = resourceUrl;
	}

	public String getResourceVersion() {
		return resourceVersion;
	}

	public void setResourceVersion(String resourceVersion) {
		this.resourceVersion = resourceVersion;
	}

	public Long getBuildCode() {
		return buildCode;
	}

	public void setBuildCode(Long buildCode) {
		this.buildCode = buildCode;
	}

	public String getResourcePath() {
		return resourcePath;
	}

	public void setResourcePath(String resourcePath) {
		this.resourcePath = resourcePath;
	}

	public String getAppPath() {
		return appPath;
	}

	public void setAppPath(String appPath) {
		this.appPath = appPath;
	}

	public String getCustomConfigs() {
		return customConfigs;
	}

	public void setCustomConfigs(String customConfigs) {
		this.customConfigs = customConfigs;
	}

	public Boolean getReady() {
		return ready;
	}

	public void setReady(Boolean ready) {
		this.ready = ready;
	}

	public String getResAssets() {
		return resAssets;
	}

	public void setResAssets(String resAssets) {
		this.resAssets = resAssets;
	}

	public String getResAssetsVersion() {
		return resAssetsVersion;
	}

	public void setResAssetsVersion(String resAssetsVersion) {
		this.resAssetsVersion = resAssetsVersion;
	}

	public Integer getMonitorHubMaxCount() {
		return monitorHubMaxCount;
	}

	public void setMonitorHubMaxCount(Integer monitorHubMaxCount) {
		this.monitorHubMaxCount = monitorHubMaxCount;
	}
	public Boolean getSkipKyc() {
		return skipKyc;
	}

	public void setSkipKyc(Boolean skipKyc) {
		this.skipKyc = skipKyc;
	}
    public List<String> getSpamEmail() {
		return spamEmail;
	}

	public void setSpamEmail(List<String> spamEmail) {
		this.spamEmail = spamEmail;
	}

	public Integer getRetryFailedApiMaxCount() {
		return retryFailedApiMaxCount;
	}

	public void setRetryFailedApiMaxCount(Integer retryFailedApiMaxCount) {
		this.retryFailedApiMaxCount = retryFailedApiMaxCount;
	}

	public Boolean getAutoRetriggerApi() {
		return autoRetriggerApi;
	}

	public void setAutoRetriggerApi(Boolean autoRetriggerApi) {
		this.autoRetriggerApi = autoRetriggerApi;
	}

	public List<String> getDisableBoxBookingSms() {
		return disableBoxBookingSms;
	}

	public void setDisableBoxBookingSms(List<String> disableBoxBookingSms) {
		this.disableBoxBookingSms = disableBoxBookingSms;
	}

	public List<String> getCachedReportPartners() {
		return cachedReportPartners;
	}

	public void setCachedReportPartners(List<String> cachedReportPartners) {
		this.cachedReportPartners = cachedReportPartners;
	}

	public Boolean getSkipCheckCustomerInstantOrder() {
		return skipCheckCustomerInstantOrder;
	}

	public void setSkipCheckCustomerInstantOrder(Boolean skipCheckCustomerInstantOrder) {
		this.skipCheckCustomerInstantOrder = skipCheckCustomerInstantOrder;
	}

	public String getSkipCheckCustomerHubCodes() {
		return skipCheckCustomerHubCodes;
	}

	public void setSkipCheckCustomerHubCodes(String skipCheckCustomerHubCodes) {
		this.skipCheckCustomerHubCodes = skipCheckCustomerHubCodes;
	}
}