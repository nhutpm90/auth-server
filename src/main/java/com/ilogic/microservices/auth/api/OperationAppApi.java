package com.ilogic.microservices.auth.api;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

import com.google.gson.Gson;
import com.ilogic.microservices.ResponseWrapper;
import com.ilogic.microservices.auth.model.app.AppInfo;
import com.ilogic.microservices.auth.service.app.AppInfoService;

@RestController
@PreAuthorize("hasRole('LOG_MANAGER') or hasRole('ADMIN')")
@RequestMapping("/operation/app")
public class OperationAppApi {
	
	private static Logger logger = LoggerFactory.getLogger(OperationAppApi.class);
	
	@Autowired
	private AppInfoService appInfoService;
	
	@Autowired
	private Gson gs;
	
	@GetMapping("/info")
	public @ResponseBody ResponseWrapper filterAppInfo(
			@RequestParam(required = false) String keyword,
			@RequestParam(required = false) Boolean forceUpdate) {
		ResponseWrapper resp = new ResponseWrapper(true);
		List<AppInfo> appList = appInfoService.filterAppInfo(keyword, forceUpdate);
		resp.setData(appList);
		return resp;
	}
	
	@PostMapping("/info")
	public @ResponseBody ResponseWrapper saveAppInfo(
			@RequestParam String appName,
			@RequestParam String version, 
			@RequestParam String url, 
			@RequestParam Boolean forceUpdate) {
		ResponseWrapper resp = new ResponseWrapper(true);
		AppInfo appInfo = appInfoService.saveAppInfo(appName, version, 
				url, forceUpdate);
		resp.setData(appInfo);
		return resp;
	}
	
	@PostMapping("/info/update-resource")
	public @ResponseBody ResponseWrapper updateResource(@RequestBody Map<String, String> params) {
		logger.info("updateResource:: params:: {}", this.gs.toJson(params));
		String appName = params.get("appName");
		String resourceVersion = params.get("resourceVersion");
		String resourceUrl = params.get("resourceUrl");
		String resAssetsVersion = params.get("resAssetsVersion");
		String resAssetsUrl = params.get("resAssetsUrl");
		String apkVersion = params.get("apkVersion");
		String apkUrl = params.get("apkUrl");
		String customConfigs = params.get("customConfigs");
		String ready = params.get("ready");
		String monitorHubMaxCount = params.get("monitorHubMaxCount");
		String skipKyc = params.get("skipKyc");
		String spamEmail = params.get("spamEmail");
		String autoRetriggerApi = params.get("autoRetriggerApi");
		String retryFailedApiMaxCount = params.get("retryFailedApiMaxCount");
		String disableBoxBookingSms = params.get("disableBoxBookingSms");
		String cachedReportPartners = params.get("cachedReportPartners");
		ResponseWrapper resp = new ResponseWrapper(true);
		AppInfo appInfo = appInfoService.updateResource(appName, resourceVersion, resourceUrl, resAssetsVersion, resAssetsUrl, apkVersion, apkUrl, customConfigs, ready, monitorHubMaxCount, skipKyc, spamEmail, disableBoxBookingSms, autoRetriggerApi, retryFailedApiMaxCount, cachedReportPartners);
		resp.setData(appInfo);
		return resp;
	}
}