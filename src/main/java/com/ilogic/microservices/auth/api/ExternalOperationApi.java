package com.ilogic.microservices.auth.api;

import java.lang.reflect.UndeclaredThrowableException;
import java.util.ArrayList;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

import com.google.gson.Gson;
import com.ilogic.microservices.ResponseWrapper;
import com.ilogic.microservices.auth.model.audit.ExternalOrderTrackingApi;
import com.ilogic.microservices.auth.model.audit.ExternalOrderTrackingApiCache;
import com.ilogic.microservices.auth.model.audit.ExternalOrderTriggerResult;
import com.ilogic.microservices.auth.model.audit.ExternalOrderTriggerType;
import com.ilogic.microservices.auth.model.external.ExternalApiKey;
import com.ilogic.microservices.auth.model.external.ExternalEventRule;
import com.ilogic.microservices.auth.model.external.ExternalOrderStatusMapping;
import com.ilogic.microservices.auth.model.external.ExternalPartnerApi;
import com.ilogic.microservices.auth.model.external.ExternalPartnerCustomConfig;
import com.ilogic.microservices.auth.repo.externalorder.ExternalOrderTrackingApiCacheRepo;
import com.ilogic.microservices.auth.repo.externalorder.ExternalOrderTrackingApiRepo;
import com.ilogic.microservices.auth.service.exception.ApiKeyException;
import com.ilogic.microservices.auth.service.external.ExternalEventRuleService;
import com.ilogic.microservices.auth.service.externalapikey.ExternalApiKeyService;
import com.ilogic.microservices.auth.service.externalorder.ExternalOrderStatusMappingService;
import com.ilogic.microservices.auth.service.externalorder.ExternalOrderTrackingApiService;
import com.ilogic.microservices.auth.service.externalorder.ExternalPartnerApiService;
import com.ilogic.microservices.auth.util.AuthConstant;


@RestController
@PreAuthorize("hasRole('ADMIN') or hasRole('ACCOUNTING') or hasRole('LOG_MANAGER') or hasRole('OPERATION_MANAGER')")
@RequestMapping(value = "/operation/api-key")
public class ExternalOperationApi {

	private static Logger logger = LoggerFactory.getLogger(ExternalOperationApi.class);
	
	@Autowired
	private ExternalApiKeyService externalApiKeyService;

	@Autowired
	private ExternalOrderStatusMappingService externalOrderStatusMappingService;

	@Autowired
	private ExternalPartnerApiService externalPartnerApiService;
	
	@Autowired
	private ExternalEventRuleService externalEventRuleService;
	
	@Autowired
	private ExternalOrderTrackingApiService externalOrderTrackingApiService;
	
	@Autowired
	ExternalOrderTrackingApiRepo externalOrderTrackingApiRepo;
	
	@Autowired
	ExternalOrderTrackingApiCacheRepo externalOrderTrackingApiCacheRepo;
	
	@Autowired
	private Gson gs;
	
	/**
	 * Generate API key for partner (serviceId)
	 * @return
	 */	
	@PostMapping("/generate")
	public @ResponseBody ResponseWrapper generateApiKey(
			@RequestParam String serviceId, 
			@RequestParam String name, 
			@RequestParam Integer expiredDays,
			@RequestParam String partnerName, 
			@RequestParam(required = false) String partnerPhone,
			@RequestParam(required = false) Long boxUsageTimeInHours,
			@RequestParam(required = false) Boolean sms,
			@RequestParam(required = false) Boolean email,
			@RequestParam(required = false) Boolean overtimeCharge,
			@RequestParam(required = false) Boolean lockerReport,
			@RequestParam(required = false) String reportHour,
			@RequestParam(required = false) Boolean reminder,
			@RequestParam(required = false) Boolean collectAtIlogic,
			@RequestParam(required = false) String mailGroup,
			@RequestParam(defaultValue = AuthConstant.RESERVE_LATER) String reservationMode,
			@RequestParam(defaultValue = AuthConstant.SINGLE_BOX) String boxMode,
			@RequestParam(defaultValue = AuthConstant.INTEGRATION_API) String integrationMode,
			@RequestParam(defaultValue = AuthConstant.INTEGRATION_API_VERSION_V1) String apiVersion,
			@RequestParam(required = false) String ftpServer,
			@RequestParam(required = false) String ftpPort,
			@RequestParam(required = false) String ftpUsername,
			@RequestParam(required = false) String ftpPassword,
			@RequestParam(required = false) String ftpSource,
			@RequestParam(required = false) String ftpDataFormat,
			@RequestParam(required = false) String pricingSchema,
			@RequestParam(required = false) Boolean manageStaff) {
		ResponseWrapper resp = new ResponseWrapper(true);
		try {
			ExternalApiKey externalApiKey = externalApiKeyService.generateApiKey(
					serviceId, name, expiredDays, partnerName, partnerPhone,
					boxUsageTimeInHours, sms, email, 
					overtimeCharge, lockerReport, reportHour,
					reminder, collectAtIlogic,
					mailGroup, 
					reservationMode, boxMode, integrationMode, apiVersion,
					ftpServer, ftpPort, ftpUsername, ftpPassword, 
					ftpSource, ftpDataFormat,
					pricingSchema,
					manageStaff);
			resp.setData(externalApiKey);
		} catch (ApiKeyException apiEx) {
			resp.setError(apiEx.getErrorCode());
		} catch (UndeclaredThrowableException e) {
			resp.setError(e.getUndeclaredThrowable().getMessage());
		}
		return resp;
	}
	
	/**
	 * Activate API key for partner (serviceId)
	 */
	@PostMapping("/activate")
	public @ResponseBody ResponseWrapper activateApiKey(
			@RequestParam String apiKey,
			@RequestParam boolean activate) {
		ResponseWrapper resp = new ResponseWrapper(true);
		ExternalApiKey externalApiKey = externalApiKeyService.activateApiKey(apiKey, activate);
		if(externalApiKey != null) {
			resp.setData(externalApiKey);
		} else {
			resp.setError(AuthConstant.ERR_APIKEY_NOT_FOUND);
		}
		return resp;
	}
	
	/**
	 * Extend expired date for API key
	 * @return
	 */
	@PostMapping("/extend")
	public @ResponseBody ResponseWrapper extendExpiredApiKey(
		@RequestParam String apiKey, 
		@RequestParam long days) {
		ResponseWrapper resp = new ResponseWrapper(true);
		ExternalApiKey externalApiKey = externalApiKeyService.extendApiKey(apiKey, days);
		if(externalApiKey != null) {
			resp.setData(externalApiKey);
		} else {
			resp.setError(AuthConstant.ERR_APIKEY_NOT_FOUND);
		}
		return resp;
	}
	
	@PostMapping("/info")
	public @ResponseBody ResponseWrapper updateServiceInfo(
		@RequestParam String apiKey,
		@RequestParam String partnerName, 
		@RequestParam(required = false) String partnerPhone,
		@RequestParam(required = false) Long boxUsageTimeInHours,
		@RequestParam(required = false) Boolean sms,
		@RequestParam(required = false) Boolean email,
		@RequestParam(required = false) Boolean overtimeCharge,
		@RequestParam(required = false) Boolean lockerReport,
		@RequestParam(required = false) String reportHour,
		@RequestParam(required = false) Boolean reminder,
		@RequestParam(required = false) Boolean collectAtIlogic,
		@RequestParam(required = false) String mailGroup,
		@RequestParam(defaultValue = AuthConstant.RESERVE_IMMEDIATELY) String reservationMode,
		@RequestParam(defaultValue = AuthConstant.SINGLE_BOX) String boxMode,
		@RequestParam(defaultValue = AuthConstant.INTEGRATION_API) String integrationMode,
		@RequestParam(defaultValue = AuthConstant.INTEGRATION_API_VERSION_V1) String apiVersion,
		@RequestParam(required = false) String ftpServer,
		@RequestParam(required = false) String ftpPort,
		@RequestParam(required = false) String ftpUsername,
		@RequestParam(required = false) String ftpPassword,
		@RequestParam(required = false) String ftpSource,
		@RequestParam(required = false) String ftpDataFormat,
		@RequestParam(required = false) String pricingSchema,
		@RequestParam(required = false) Boolean manageStaff,
		@RequestParam(required = false) Boolean pickupSignature,
		@RequestParam(required = false) Boolean createOrder,
		@RequestParam(required = false) Boolean uploadOrder,
		@RequestParam(required = false) List<String> hubCodes,
		@RequestParam(required = false) List<String> createOrderAccounts,
		@RequestParam(required = false) List<String> autoHubCodes,
		@RequestParam(required = false) Boolean useCustomConfig,
		@RequestParam(required = false) Boolean autoGenerateWaybill,
		@RequestParam(required = false) Boolean saasService,
		@RequestParam(required = false) Boolean dropOffService,
		@RequestParam(required = false) Boolean returnService,
		@RequestParam(required = false) String waybillPrefix,
		@RequestParam(defaultValue = AuthConstant.SINGLE_ORDER) String orderMode,
		@RequestParam(required = false) Boolean autoCleanBox,
		@RequestParam(required = false) Integer waitingTime,
		@RequestParam(required = false) Boolean showOtp,
		@RequestParam(required = false) Boolean reportRole,
		@RequestParam(required = false) Boolean boxRole,
		@RequestParam(required = false) Boolean boxBookingRole,
		@RequestParam(required = false) Boolean staffRole,
		@RequestParam(required = false) Boolean staffRolePermission,
		@RequestParam(required = false) Boolean monitorBoxRole,
		@RequestParam(required = false) Boolean sameSenderAndReceiver,
		@RequestParam(required = false) Boolean overdueChecking,
		@RequestParam(required = false) Boolean collectOverduePartial,
		@RequestParam(required = false) List<String> roles,
		@RequestParam(required = false) List<String> goodsCategories,
		@RequestParam(required = false) Boolean fromReservedDate,
		@RequestParam(required = false) Boolean fromDropOffDate,
		@RequestParam(required = false) Boolean fixedOverdueTime,
		@RequestParam(required = false) Long overdueWaitingTime,
		@RequestParam(required = false) Boolean usingCharge,
		@RequestParam(required = false) Boolean showCustomerInfo,
		@RequestParam(required = false) String signatureFolder,
		@RequestParam(required = false) Boolean connectPartnerHub,
		@RequestParam(required = false) List<String> ownHubProfiles,
		@RequestParam(required = false) List<String> partnerHubProfiles,
		@RequestParam(required = false) String extraParams, Boolean overdueFastCheck,
		@RequestParam(required = false) List<String> instantOrderHubCodes,
		@RequestParam(required = false) Integer instantOrderLimit) {
		ResponseWrapper resp = new ResponseWrapper(true);
		try {
			ExternalApiKey externalApiKey = externalApiKeyService.checkExternalApiKey(apiKey);
			externalApiKeyService.updateServiceInfo(externalApiKey, partnerName, partnerPhone,
					boxUsageTimeInHours, sms, email, 
					overtimeCharge, lockerReport, reportHour,
					reminder, collectAtIlogic,
					mailGroup,
					reservationMode, boxMode, integrationMode, apiVersion,
					ftpServer, ftpPort, ftpUsername, ftpPassword, ftpSource, ftpDataFormat,
					pricingSchema,
					manageStaff, pickupSignature, createOrder, uploadOrder, hubCodes, createOrderAccounts, autoHubCodes,
					useCustomConfig, autoGenerateWaybill,
					saasService, dropOffService, returnService, waybillPrefix, orderMode,
					autoCleanBox, waitingTime, showOtp, reportRole, boxRole, boxBookingRole, staffRole, staffRolePermission, monitorBoxRole,
					sameSenderAndReceiver, overdueChecking, collectOverduePartial, roles, goodsCategories,
					fromReservedDate, fromDropOffDate, fixedOverdueTime, overdueWaitingTime,
					usingCharge, showCustomerInfo, signatureFolder, connectPartnerHub, ownHubProfiles, partnerHubProfiles, extraParams, overdueFastCheck,
					instantOrderHubCodes, instantOrderLimit);
			resp.setData(externalApiKey);
		} catch (ApiKeyException apiEx) {
			resp.setError(apiEx.getErrorCode());
		} catch (UndeclaredThrowableException e) {
			resp.setError(e.getUndeclaredThrowable().getMessage());
		}
		return resp;
	}
	
	@GetMapping("/filter")
	public @ResponseBody ResponseWrapper filterApiKey(
		@RequestParam(required = false) String keyword,
		@RequestParam(defaultValue = "0") int page,
		@RequestParam(defaultValue = "50") int size) {
		ResponseWrapper resp = new ResponseWrapper(true);
		resp.setData(externalApiKeyService.filterApiKey(keyword, page, size));
		return resp;
	}
	
	// B2CPD-1681: begin
	@GetMapping("/status-mapping/filter")
	public @ResponseBody ResponseWrapper filterMappingStatus(@RequestParam String serviceId) {
		ResponseWrapper resp = new ResponseWrapper(true);
		resp.setData(externalOrderStatusMappingService.filterExternalOrderStatusMapping(serviceId));
		return resp;
	}
	
	@PostMapping("/{serviceId}/status-mapping")
	public @ResponseBody ResponseWrapper addStatusMapping(@PathVariable String serviceId,
			@RequestBody List<ExternalOrderStatusMapping> statuses) {
		ResponseWrapper resp = new ResponseWrapper(true);
		boolean result = externalOrderStatusMappingService.createExternalOrderStatusMapping(serviceId, statuses);
		resp.setData(result);
		return resp;
	}

	@DeleteMapping("/{serviceId}/status-mapping")
	public @ResponseBody ResponseWrapper removeAllStatusMapping(@PathVariable String serviceId) {
		ResponseWrapper resp = new ResponseWrapper(true);
		boolean result = externalOrderStatusMappingService.removeAllOrderStatusMapping(serviceId);
		resp.setData(result);
		return resp;
	}
	
	@DeleteMapping("/{serviceId}/status-mapping/{id}")
	public @ResponseBody ResponseWrapper removeStatusMapping(@PathVariable String serviceId, @PathVariable Long id) {
		ResponseWrapper resp = new ResponseWrapper(true);
		boolean result = externalOrderStatusMappingService.removeOrderStatusMapping(serviceId, id);
		resp.setData(result);
		return resp;
	}
	
	@GetMapping("/external-partner-api/filter")
	public @ResponseBody ResponseWrapper filterPartnerApi(@RequestParam String serviceId) {
		ResponseWrapper resp = new ResponseWrapper(true);
		resp.setData(externalPartnerApiService.filterExternalPartnerApi(serviceId));
		return resp;
	}
	
	@PostMapping("/{serviceId}/external-partner-api")
	public @ResponseBody ResponseWrapper addExternalPartnerApi(@PathVariable String serviceId,
			@RequestBody List<ExternalPartnerApi> apis) {
		ResponseWrapper resp = new ResponseWrapper(true);
		boolean result = externalPartnerApiService.createExteralPartnerApi(serviceId, apis);
		resp.setData(result);
		return resp;
	}
	
	@DeleteMapping("/{serviceId}/external-partner-api")
	public @ResponseBody ResponseWrapper removeAllExternalPartnerApi(@PathVariable String serviceId) {
		ResponseWrapper resp = new ResponseWrapper(true);
		boolean result = externalPartnerApiService.removeAllExternalPartnerApi(serviceId);
		resp.setData(result);
		return resp;
	}
	
	@DeleteMapping("/{serviceId}/external-partner-api/{id}")
	public @ResponseBody ResponseWrapper removeExternalPartnerApi(@PathVariable String serviceId, @PathVariable Long id) {
		ResponseWrapper resp = new ResponseWrapper(true);
		boolean result = externalPartnerApiService.removeExternalPartnerApi(serviceId, id);
		resp.setData(result);
		return resp;
	}
	
	@PostMapping("/event-rule")
	public @ResponseBody ResponseWrapper saveEventRule(
			@RequestBody ExternalEventRule eventRule) {
		ResponseWrapper resp = new ResponseWrapper(true);
		resp.setData(externalEventRuleService.save(eventRule));
		return resp;
	}
	
	@GetMapping("/{serviceId}/event-rule")
	public @ResponseBody ResponseWrapper getEventRules(
			@PathVariable String serviceId) {
		ResponseWrapper resp = new ResponseWrapper(true);
		resp.setData(externalEventRuleService.getEventRules(serviceId));
		return resp;
	}
	
	@GetMapping("/{serviceId}/custom-configs")
	public @ResponseBody ResponseWrapper getCustomConfigs(
			@PathVariable String serviceId) {
		logger.info("getCustomConfigs:: serviceId {}", serviceId);
		ResponseWrapper resp = new ResponseWrapper(true);
		resp.setData(externalApiKeyService.getParterCustomConfigs(serviceId));
		return resp;
	}
	
	@PostMapping("/{serviceId}/custom-configs")
	public @ResponseBody ResponseWrapper addOrUpdateCustomConfig(
			@PathVariable String serviceId,
			@RequestBody ExternalPartnerCustomConfig customConfig) {
		ResponseWrapper resp = new ResponseWrapper(true);
		logger.info("addOrUpdateCustomConfig:: serviceId {} - customConfig {}", serviceId, this.gs.toJson(customConfig));
		resp.setData(externalApiKeyService.addOrUpdateParterCustomConfig(serviceId, customConfig));
		return resp;
	}
	
	@GetMapping("/tracking-api/filter")
	public @ResponseBody ResponseWrapper filterTrackingApi(
			@RequestParam(required = false) String serviceId,
			@RequestParam(required = false) String orderCode,
			@RequestParam(required = false) ExternalOrderTriggerType triggerType,
			@RequestParam(required = false) ExternalOrderTriggerResult triggerResult,
			@RequestParam(required = false, defaultValue = "created") String orderBy,
			@RequestParam(required = false, defaultValue = "0") String cached,
			@RequestParam(defaultValue = "0") int page, 
			@RequestParam(defaultValue = "50") int size) {
		logger.info("filterTrackingApi:: serviceId {}", serviceId);
		ResponseWrapper resp = new ResponseWrapper(true);
		if("1".equals(cached)) {
			List<ExternalOrderTrackingApi> ret = new ArrayList<>();
			List<ExternalOrderTrackingApiCache> cachedTrackingApis = this.externalOrderTrackingApiCacheRepo.findAllTrackingApi();
			for(ExternalOrderTrackingApiCache cachedApi : cachedTrackingApis) {
				Long trackingId = cachedApi.getTrackingId();
				ExternalOrderTrackingApi trackingApi = this.externalOrderTrackingApiRepo.findOne(trackingId);
				if(trackingApi != null) {
					trackingApi.setRetryCount(cachedApi.getRetryCount());
					trackingApi.setLatestResponse(cachedApi.getLatestResponse());
					trackingApi.setSuccess(cachedApi.getSuccess());
					trackingApi.setUpdatedCache(cachedApi.getUpdated());
					ret.add(trackingApi);
				}
			}
			resp.setData(ret);
		} else {
			resp.setData(this.externalOrderTrackingApiService.filterTrackingApi(serviceId, orderCode, triggerType, triggerResult, orderBy, page, size));
		}
		return resp;
	}
	@PostMapping("/tracking-api/remove/{trackingId}")
	public @ResponseBody ResponseWrapper removeTrackingApiCache(@PathVariable Long trackingId) {
		ResponseWrapper resp = new ResponseWrapper(true);
		try {
		    this.externalOrderTrackingApiCacheRepo.deleteByTrackingId(trackingId);  
		    resp.setData(true);
		} catch(Exception ex) {
			resp.setData(false);
		}
		return resp;
	}
}
