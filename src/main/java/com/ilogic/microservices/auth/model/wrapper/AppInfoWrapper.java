package com.ilogic.microservices.auth.model.wrapper;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.ilogic.microservices.auth.model.app.AppInfo;

public class AppInfoWrapper {
	private String appName;
	private String version;
	private Long buildCode;
	private String url;
	private Boolean forceUpdate;

	private String resourceVersion;
	private String resourceUrl;

	private boolean senderAddress;

	private Map<String, String> apkUpdate = new HashMap<String, String>();
	private Map<String, String> resPublic = new HashMap<String, String>();
	private Map<String, String> resPrivate = new HashMap<String, String>();

	private Boolean ready;

	private Map<String, String> resAssets = new HashMap<String, String>();

	private String customConfigs;
	
	private Integer monitorHubMaxCount;
	
	private Boolean skipKyc;

	private String lockerConfig;
	
	private List<String> spamEmail;
	
	private List<String> disableBoxBookingSms;

	private Boolean autoRetriggerApi;

	private Integer retryFailedApiMaxCount;
	
	private List<String> cachedReportPartners;
	
	public AppInfoWrapper(AppInfo info) {
		this.setAppName(info.getAppName());
		this.setVersion(info.getVersion());
		this.setBuildCode(info.getBuildCode());
		this.setUrl(info.getUrl());
		this.setForceUpdate(info.getForceUpdate());
		this.setResourceVersion(info.getResourceVersion());
		this.setResourceUrl(info.getResourceUrl());
		this.setReady(info.getReady());
		this.setMonitorHubMaxCount(info.getMonitorHubMaxCount());
		this.setSkipKyc(info.getSkipKyc());
		this.setSpamEmail(info.getSpamEmail());
		this.setDisableBoxBookingSms(info.getDisableBoxBookingSms());
		this.setAutoRetriggerApi(info.getAutoRetriggerApi());
		this.setRetryFailedApiMaxCount(info.getRetryFailedApiMaxCount());
		this.setCachedReportPartners(info.getCachedReportPartners());
	}

	public AppInfoWrapper(String appName, Boolean ready) {
		this.setAppName(appName);
		this.setReady(ready);
	}

	public AppInfoWrapper(AppInfo info, boolean senderAddress) {
		this(info);
		this.setSenderAddress(senderAddress);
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

	public Long getBuildCode() {
		return buildCode;
	}

	public void setBuildCode(Long buildCode) {
		this.buildCode = buildCode;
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

	public String getResourceVersion() {
		return resourceVersion;
	}

	public void setResourceVersion(String resourceVersion) {
		this.resourceVersion = resourceVersion;
	}

	public String getResourceUrl() {
		return resourceUrl;
	}

	public void setResourceUrl(String resourceUrl) {
		this.resourceUrl = resourceUrl;
	}

	public boolean isSenderAddress() {
		return senderAddress;
	}

	public void setSenderAddress(boolean senderAddress) {
		this.senderAddress = senderAddress;
	}

	public Map<String, String> getApkUpdate() {
		return apkUpdate;
	}

	public void setApkUpdate(Map<String, String> apkUpdate) {
		this.apkUpdate = apkUpdate;
	}

	public Map<String, String> getResPublic() {
		return resPublic;
	}

	public void setResPublic(Map<String, String> resPublic) {
		this.resPublic = resPublic;
	}

	public Map<String, String> getResPrivate() {
		return resPrivate;
	}

	public void setResPrivate(Map<String, String> resPrivate) {
		this.resPrivate = resPrivate;
	}

	public Boolean getReady() {
		return ready;
	}

	public void setReady(Boolean ready) {
		this.ready = ready;
	}

	public Map<String, String> getResAssets() {
		return resAssets;
	}

	public void setResAssets(Map<String, String> resAssets) {
		this.resAssets = resAssets;
	}

	public String getCustomConfigs() {
		return customConfigs;
	}

	public void setCustomConfigs(String customConfigs) {
		this.customConfigs = customConfigs;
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


	public String getLockerConfig() {
		return lockerConfig;
	}

	public void setLockerConfig(String lockerConfig) {
		this.lockerConfig = lockerConfig;
	}
	public List<String> getSpamEmail() {
		return spamEmail;
	}

	public void setSpamEmail(List<String> spamEmail) {
		this.spamEmail = spamEmail;
	}
	public Boolean getAutoRetriggerApi() {
		return autoRetriggerApi;
	}

	public void setAutoRetriggerApi(Boolean autoRetriggerApi) {
		this.autoRetriggerApi = autoRetriggerApi;
	}

	public Integer getRetryFailedApiMaxCount() {
		return retryFailedApiMaxCount;
	}

	public void setRetryFailedApiMaxCount(Integer retryFailedApiMaxCount) {
		this.retryFailedApiMaxCount = retryFailedApiMaxCount;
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
}
