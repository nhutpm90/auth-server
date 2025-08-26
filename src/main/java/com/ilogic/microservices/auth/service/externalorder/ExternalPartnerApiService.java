package com.ilogic.microservices.auth.service.externalorder;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TimeZone;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Future;

import javax.persistence.EnumType;
import javax.persistence.Enumerated;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.transaction.Transactional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.actuate.autoconfigure.ShellProperties.Auth;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.ilogic.microservices.auth.api.PartnerTicket;
import com.ilogic.microservices.auth.api.PartnerTicketStatus;
import com.ilogic.microservices.auth.api.PartnerTicketType;
import com.ilogic.microservices.auth.model.BoxActionType;
import com.ilogic.microservices.auth.model.BoxToken;
import com.ilogic.microservices.auth.model.Hub;
import com.ilogic.microservices.auth.model.app.AppInfo;
import com.ilogic.microservices.auth.model.audit.ExternalOrderTrackingApi;
import com.ilogic.microservices.auth.model.audit.ExternalOrderTrackingApiCache;
import com.ilogic.microservices.auth.model.audit.ExternalOrderTrackingType;
import com.ilogic.microservices.auth.model.audit.ExternalOrderTriggerResult;
import com.ilogic.microservices.auth.model.audit.ExternalOrderTriggerType;
import com.ilogic.microservices.auth.model.external.ExternalApiKey;
import com.ilogic.microservices.auth.model.external.ExternalOrderBooking;
import com.ilogic.microservices.auth.model.external.ExternalOrderPartial;
import com.ilogic.microservices.auth.model.external.ExternalOrderStatusMapping;
import com.ilogic.microservices.auth.model.external.ExternalPartnerApi;
import com.ilogic.microservices.auth.model.external.ExternalPartnerApiProtocolType;
import com.ilogic.microservices.auth.model.external.ExternalPartnerApiType;
import com.ilogic.microservices.auth.model.external.ExternalPartnerConfiguration;
import com.ilogic.microservices.auth.model.external.aeon.AeonResponseWrapper;
import com.ilogic.microservices.auth.model.external.aeon.AeonResultWrapper;
import com.ilogic.microservices.auth.model.external.fado.FadoResponseWrapper;
import com.ilogic.microservices.auth.model.external.lel.wrapper.TplToTpsGeocoding;
import com.ilogic.microservices.auth.model.external.lel.wrapper.TplToTpsProperties;
import com.ilogic.microservices.auth.model.external.lel.wrapper.TplToTpsResponseWrapper;
import com.ilogic.microservices.auth.model.external.lel.wrapper.TplToTpsUpdateStatusRequestWrapper;
import com.ilogic.microservices.auth.model.external.lel.wrapper.TriggerParterApiResponse;
import com.ilogic.microservices.auth.model.external.standard.wrapper.ExternalApiKeyExtraParamsWrapper;
import com.ilogic.microservices.auth.model.external.standard.wrapper.ExternalApiKeyVnPostExtraParamsWrapper;
import com.ilogic.microservices.auth.model.external.standard.wrapper.ExternalPartnerHubTriggerType;
import com.ilogic.microservices.auth.model.external.standard.wrapper.ExternalPartnerModelWrapper;
import com.ilogic.microservices.auth.model.external.standard.wrapper.ExternalStandardBoxWrapper;
import com.ilogic.microservices.auth.model.external.standard.wrapper.ExternalStandardConsigneeWrapper;
import com.ilogic.microservices.auth.model.external.standard.wrapper.ExternalStandardDropOffWrapper;
import com.ilogic.microservices.auth.model.external.standard.wrapper.ExternalStandardHubWrapper;
import com.ilogic.microservices.auth.model.external.standard.wrapper.ExternalStandardOrderWrapper;
import com.ilogic.microservices.auth.model.external.standard.wrapper.ExternalStandardPickupWrapper;
import com.ilogic.microservices.auth.model.external.standard.wrapper.ExternalStandardWrapper;
import com.ilogic.microservices.auth.model.external.wrapper.ExternalHubDetailWrapper;
import com.ilogic.microservices.auth.model.external.wrapper.ExternalOrderPartialWrapper;
import com.ilogic.microservices.auth.model.external.wrapper.ExternalOrderStatusMappingWrapper;
import com.ilogic.microservices.auth.model.order.OrderBooking;
import com.ilogic.microservices.auth.model.order.Parcel;
import com.ilogic.microservices.auth.model.route.Location;
import com.ilogic.microservices.auth.model.secure.SecretKey;
import com.ilogic.microservices.auth.repo.BoxTokenRepo;
import com.ilogic.microservices.auth.repo.HubRepo;
import com.ilogic.microservices.auth.repo.app.AppInfoRepo;
import com.ilogic.microservices.auth.repo.externalapikey.ExternalApiKeyRepo;
import com.ilogic.microservices.auth.repo.externalapikey.ExternalPartnerTicketRepo;
import com.ilogic.microservices.auth.repo.externalorder.ExternalOrderStatusMappingRepo;
import com.ilogic.microservices.auth.repo.externalorder.ExternalOrderTrackingApiCacheRepo;
import com.ilogic.microservices.auth.repo.externalorder.ExternalOrderTrackingApiRepo;
import com.ilogic.microservices.auth.repo.externalorder.ExternalPartnerApiRepo;
import com.ilogic.microservices.auth.repo.externalorder.ExternalPartnerConfigurationRepo;
import com.ilogic.microservices.auth.repo.order.OrderBookingRepo;
import com.ilogic.microservices.auth.service.HubService;
import com.ilogic.microservices.auth.service.SecretKeyService;
import com.ilogic.microservices.auth.service.external.ExternalHubService;
import com.ilogic.microservices.auth.service.externalapikey.ExternalApiKeyService;
import com.ilogic.microservices.auth.service.externalorder.dhl.DHLRequestEntity;
import com.ilogic.microservices.auth.service.externalorder.dhl.DHLSoapService;
import com.ilogic.microservices.auth.service.externalorder.lazada.LazadaRequestEntity;
import com.ilogic.microservices.auth.util.AuthConstant;
import com.ilogic.microservices.auth.util.StringUtil;
import com.ilogic.microservices.model.order.OrderStatus;
import com.ilogic.microservices.model.order.OrderType;

@Service
public class ExternalPartnerApiService {

	private static Logger logger = LoggerFactory.getLogger(ExternalPartnerApiService.class);

	@Autowired
	ThreadPoolTaskExecutor executor;
	
	@Autowired
	private ExternalOrderBookingService externalOrderBookingService;

	@Autowired
	private ExternalApiKeyService externalApiKeyService;

	@Autowired
	private OrderBookingRepo orderBookingRepo;
	
	@Autowired
	private ExternalPartnerApiRepo externalPartnerApiRepo;

	@Autowired
	private ExternalOrderStatusMappingRepo externalOrderStatusMappingRepo;

	@Autowired
	private ExternalOrderStatusMappingService externalOrderStatusMappingService;

	@Autowired
	private ExternalApiKeyRepo externalApiKeyRepo;
	
	@Autowired
	private ExternalPartnerConfigurationRepo externalPartnerConfigurationRepo;
	
	@Autowired
	private HubService hubService;
	
	@Autowired
	private ExternalOrderTrackingApiService externalOrderTrackingApiService;
	
	@Autowired
	private ExternalOrderTrackingApiRepo externalOrderTrackingApiRepo;
	
	@Autowired
	private Gson gs;
	
	@Value("${protocol}")
	private String protocol;

	@Value("${service.domain}")
	private String domain;
	
	@Autowired
	private BoxTokenRepo boxTokenRepo;
	
	@Autowired
	private SecretKeyService secretKeyService;
	
	@Autowired
	private ExternalHubService externalHubService;
	
	@Autowired
	private ExternalPartnerTicketRepo externalPartnerTicketRepo;
	
	@Autowired
	ExternalOrderTrackingApiCacheRepo externalOrderTrackingApiCacheRepo;
	
	@Autowired
	private HubRepo hubRepo;
	
	@Autowired
	private ExternalPartnerApiService externalPartnerApiService;
	
	public List<ExternalPartnerApi> filterExternalPartnerApi(String serviceId) {
		logger.info("filterExternalPartnerApi - serviceId {}", serviceId);
		List<ExternalPartnerApi> ret = new ArrayList<ExternalPartnerApi>();
		ExternalApiKey externalApiKey = externalApiKeyService.findByServiceId(serviceId);
		if (externalApiKey != null) {
			ret = externalApiKey.getPartnerApi();
		}
		return ret;
	}
	
	public boolean createExteralPartnerApi(String serviceId, List<ExternalPartnerApi> apis) {
		boolean result = false;
		try {
			logger.info("createExteralPartnerApi:: serviceId {} - apis {}", 
					serviceId, this.gs.toJson(apis));
			ExternalApiKey externalApiKey = externalApiKeyService.findByServiceId(serviceId);
			if(externalApiKey == null) {
				result = false;
				logger.warn("createExteralPartnerApi:: not found serviceId {}", serviceId);
			} else {
				for(ExternalPartnerApi api : apis) {
					api.setExternalApiKey(externalApiKey);
					externalApiKey.getPartnerApi().add(api);
				}
				this.externalApiKeyRepo.save(externalApiKey);
				result = true;
			}
		} catch(Exception ex) {
			logger.error("createExternalOrderStatusMapping:: ex {}", ex.getMessage());
		}
		return result;
	}
	
	public boolean removeAllExternalPartnerApi(String serviceId) {
		boolean result = false;
		try {
			logger.info("removeAllExternalPartnerApi - serviceId {}", serviceId);
			ExternalApiKey externalApiKey = externalApiKeyService.findByServiceId(serviceId);
			if(externalApiKey != null) {
				List<ExternalPartnerApi> apis = externalApiKey.getPartnerApi();
				apis.clear();
				
				this.externalApiKeyRepo.save(externalApiKey);
				result = true;
			}
		} catch(Exception ex) {
			logger.error("removeAllExternalPartnerApi:: ex {}", ex.getMessage());
		}
		return result;
	}
	
	public boolean removeExternalPartnerApi(String serviceId, Long id) {
		boolean result = false;
		try {
			logger.info("removeExternalPartnerApi - serviceId {} - id {}", serviceId, id);
			ExternalApiKey externalApiKey = externalApiKeyService.findByServiceId(serviceId);
			if(externalApiKey != null) {
				List<ExternalPartnerApi> apis = externalApiKey.getPartnerApi();
				int deletedItemIdx = -1;
				for(int i=0; i<apis.size(); i++) {
					ExternalPartnerApi api = apis.get(i);
					logger.info("removeExternalPartnerApi - checking serviceId {} - id {}", 
							serviceId, api.getId());
					if(api.getId() == id.longValue()) { 
						deletedItemIdx = i;
						logger.info("removeExternalPartnerApi - found id {} - deletedItemIdx {}", api.getId(), deletedItemIdx);
						break;
					}
				}
				if(deletedItemIdx != -1) {
					logger.info("removeExternalPartnerApi - before remove item - status size {}", apis.size());
					apis.remove(deletedItemIdx);
					logger.info("removeExternalPartnerApi - after remove item - status size {}", apis.size());
					this.externalApiKeyRepo.save(externalApiKey);
					result = true;
				}
			}
		} catch(Exception ex) {
			logger.error("removeExternalPartnerApi:: ex {}", ex.getMessage());
		}
		return result;
	}
	
	public String triggerPartnerApi(String serviceId, 
			String orderCode, String trackingNumber,
			OrderStatus orderStatus, List<Parcel> parcels, String signature, boolean sync) {
		String result = null;
		if (sync) {
			result = this.triggerPartnerApi(serviceId, orderCode, trackingNumber, orderStatus, parcels, signature);
		} else {
			Future<String> ret = this.triggerPartnerApiAsync(serviceId, orderCode, trackingNumber, orderStatus, parcels, signature);
			try {
				result = ret.get();
			} catch(Exception ex) {
				result = StringUtil.subString(ex.getMessage(), 0, 200);
				logger.error("B2CPD-1681:: triggerPartnerApi:: triggerPartnerApiAsync:: error {}", ex.getMessage());
			}
		}
		return result;
	}
	
	public String triggerPartnerApi(String serviceId, 
			String orderCode, String trackingNumber,
			OrderStatus orderStatus,  List<Parcel> parcels, String signature) {
		try {
			ExternalApiKey externalApiKey = this.externalApiKeyService.findByServiceId(serviceId);
			String apiVersion = externalApiKey.getApiVersion();
			
			logger.info("B2CPD-1681:: triggerUpdateStatusApi:: apiVersion {} - orderCode {} - status {} signature {}", 
					apiVersion, orderCode, orderStatus, signature);
			
			List<ExternalPartnerApi> partnerApis = this.externalPartnerApiRepo
					.findByExternalApiKeyId(externalApiKey.getId());
			
			for(ExternalPartnerApi partnerApi : partnerApis) {
				ExternalPartnerApiType apiType = partnerApi.getType();
				Boolean isActive = partnerApi.getIsActive();
				
				logger.info("B2CPD-1681:: triggerUpdateStatusApi:: orderCode {} - apiType {} - apiVersion {} - isActive {}", 
						orderCode, apiType, partnerApi.getApiVersion(), isActive);
				if(isActive != null && isActive) {
					if(ExternalPartnerApiType.UPDATE_ORDER_STATUS.equals(apiType)) {
						String result = this.triggerUpdateStatusApi(externalApiKey, partnerApi, 
								orderCode, trackingNumber, orderStatus, parcels, signature);
						if(AuthConstant.PARTNER_STATUS_NOT_TRIGGER.equals(result)) {
							continue;
						}
						return result;
					}
				}
			}
		} catch(Exception ex) {
			logger.error("B2CPD-1681:: triggerUpdateStatusApi:: error {}", ex.getMessage());
			return StringUtil.subString(ex.getMessage(), 0, 200);
		}
		return AuthConstant.PARTNER_STATUS_NOT_TRIGGER;
	}
	
	public Future<String> triggerPartnerApiAsync(String serviceId, 
			String orderCode, String trackingNumber,
			OrderStatus orderStatus,  List<Parcel> parcels, String signature) {
		CompletableFuture<String> completableFuture = new CompletableFuture<>();
		executor.execute(() -> {
			completableFuture.complete(
					this.triggerPartnerApi(serviceId, orderCode, trackingNumber, orderStatus, parcels, signature));
		});
		return completableFuture;
	}
	
	public Map<String, String> extraDataMapping(String orderCode) {
		Map<String, String> dataMapping = new HashMap<String, String>();
		try {
			ExternalOrderBooking externalOrderBooking = this.externalOrderBookingService.findByOrderCode(orderCode);
			OrderBooking orderBooking = externalOrderBooking.getOrderBooking();
			String dropOffHubCode = orderBooking.getDropOffHubCode();
			List<ExternalPartnerConfiguration> partnerConfigs = this.externalPartnerConfigurationRepo.findByHubCode(dropOffHubCode);
			for(ExternalPartnerConfiguration config : partnerConfigs) {
				dataMapping.put(config.getPartnerKey(), config.getValue());
			}
		} catch(Exception ex) {
			logger.error("B2CPD-1681:: extraDataMapping:: orderCode {} - error {}", 
					orderCode, ex.getMessage());
		}
		return dataMapping;
	}
	
	@Transactional
	public String triggerUpdateStatusApi(
			ExternalApiKey externalApiKey, ExternalPartnerApi partnerApi, 
			String orderCode, String trackingNumber, OrderStatus orderStatus, List<Parcel> parcels,
			String signature) {
		Long externalApiKeyId = externalApiKey.getId();
//		String apiVersion = externalApiKey.getApiVersion();
		String apiVersion = partnerApi.getApiVersion();
		
		OrderType apiOrderType = partnerApi.getOrderType();
		
		OrderBooking orderBookingTemp = this.orderBookingRepo.findByOrderCode(orderCode);
		OrderType orderType = orderBookingTemp.getOrderType();
		if(apiOrderType != null && !apiOrderType.equals(orderType)) {
			logger.info("B2CPD-1681:: triggerUpdateStatusApi:: not trigger:: orderCode {} - orderType {} - apiOrderType {}", 
					orderCode, orderType, apiOrderType);
			return AuthConstant.PARTNER_STATUS_NOT_TRIGGER;
		}
		
		List<ExternalOrderStatusMapping> mappingStatuses = this.externalOrderStatusMappingRepo
				.findByExternalApiKeyId(externalApiKeyId);
	
		if(apiVersion != null) {
			List<ExternalOrderStatusMapping> temp = new ArrayList<>();
			for(ExternalOrderStatusMapping mappingStatus : mappingStatuses) {
				if(apiVersion.equalsIgnoreCase(mappingStatus.getApiVersion())) {
					temp.add(mappingStatus);
				}
			}
			mappingStatuses = temp;
			logger.info("B2CPD-1681:: triggerUpdateStatusApi:: use new apiStatus:: apiVersion {}", apiVersion);
		}
		
		
		ExternalOrderStatusMappingWrapper mappedStatus = this.externalOrderStatusMappingService
				.mapExternalOrderStatus(orderCode, orderStatus, mappingStatuses);
		logger.info("B2CPD-1681:: triggerUpdateStatusApi:: orderCode {} - status {}", orderCode, this.gs.toJson(mappedStatus));
		
		if(mappedStatus != null) {
//			ExternalPartnerApiType apiType = ExternalPartnerApiType.UPDATE_ORDER_STATUS;
//			List<ExternalPartnerApi> apis = this.externalPartnerApiRepo.findByExternalApiKeyIdAndType(externalApiKeyId, apiType);
//			logger.info("B2CPD-1681:: triggerUpdateStatusApi:: apis size {}", apis.size());
//			if(apis != null && !apis.isEmpty()) {
//				ExternalPartnerApi api = apis.get(0);
				ExternalPartnerApi api = partnerApi;
				ExternalPartnerApiProtocolType protocolType = api.getProtocolType();
				if(protocolType == null || protocolType == ExternalPartnerApiProtocolType.REST) {
					String status = mappedStatus.getToStatus();
					
					Long datetime = Calendar.getInstance(TimeZone.getTimeZone("GMT")).getTimeInMillis();
					// convert to unix timestamp (seconds)
					datetime /= 1000L;
					
					LazadaRequestEntity requestEntity = new LazadaRequestEntity();
					requestEntity.setTracking_number(trackingNumber);
					requestEntity.setStatus(status);
					requestEntity.setDatetime(datetime);
					String reasonCode = mappedStatus.getRemark();
					if (!StringUtils.isEmpty(reasonCode)) {
						requestEntity.setReason_code(reasonCode);
					}
					if (!StringUtils.isEmpty(signature)) {
						signature = protocol + domain + "/auth-server/asset/images?assetKey=" + signature;
						requestEntity.setReceiver_signature(signature);
//					logger.info("Signature file {}", signature);
					}				
					
					String result = null;
					OrderBooking orderBooking = this.orderBookingRepo.findByOrderCode(orderCode);
					
					String requestStr = null;
					String responseStr = null;
					String errorStr = null;
					if(AuthConstant.INTEGRATION_API_VERSION_V1.equals(apiVersion)) {
						requestStr = new GsonBuilder().disableHtmlEscaping().create().toJson(requestEntity);
						// track request
						externalOrderTrackingApiService.trackPartnerApi(orderBooking, 
								mappedStatus.getExternalOrderTriggerType(), ExternalOrderTriggerResult.BEFORE_TRIGGER, requestStr, null, null, api.getId());
						
						// trigger
						result = this.triggerLazadaUpdateStatusApi(requestEntity, api);
						
						// track response
						ExternalOrderTriggerResult triggerResult = 
								AuthConstant.PARTNER_STATUS_TRIGGER_SUCCESS.equals(result)
								? ExternalOrderTriggerResult.SUCCESS : ExternalOrderTriggerResult.FAIL;
						
						externalOrderTrackingApiService.trackPartnerApi(orderBooking, 
								mappedStatus.getExternalOrderTriggerType(), triggerResult, requestStr, null, null, api.getId());
						
					} else if(AuthConstant.INTEGRATION_API_VERSION_V2.equals(apiVersion)) {
						TplToTpsUpdateStatusRequestWrapper requestEntityV2 = new TplToTpsUpdateStatusRequestWrapper();
						requestEntityV2.setTplSlug(partnerApi.getTplSlug());
						requestEntityV2.setTrackingNumber(requestEntity.getTracking_number());
						requestEntityV2.setStatus(requestEntity.getStatus());
						requestEntityV2.setTplStatus(mappedStatus.getFromStatus().toString());
						requestEntityV2.setProcessedDate(requestEntity.getDatetime()*1000L);
						requestEntityV2.setReasonCode(mappedStatus.getReasonCode());
						requestEntityV2.setTplReasonCode(mappedStatus.getTplReasonCode());
//						requestEntityV2.setHubCode(orderBookingTemp.getDropOffHubCode());
						
						// default value
						Double lat = 10.7776331d;
						Double lng = 106.7116815d;
						
						String dropOffHubCode = orderBooking.getDropOffHubCode();
						Hub hub = this.hubService.findByHubCode(dropOffHubCode);
						if(hub != null) {
							Location location = hub.getLocation();
							if(location != null) {
								lat = location.getLat();
								lng = location.getLng();
							}
						}
						
						TplToTpsGeocoding geocoding = new TplToTpsGeocoding();
						// hard-coded
						geocoding.setLatitude(lat);
						geocoding.setLongitude(lng);
						requestEntityV2.setGeocoding(geocoding);
						
						TplToTpsProperties properties = new TplToTpsProperties();
						properties.setReceiverSignature(requestEntity.getReceiver_signature());
						requestEntityV2.setProperties(properties);
						
						requestStr = new GsonBuilder().disableHtmlEscaping().create().toJson(requestEntityV2);
						
						logger.info("DEBUG::trigger-partner-api::{}::tracking-api:: before trigger:: apiId {} - request {}", 
								orderBooking.getPartnerWaybill(), api.getId(), requestStr);
						// track request
						externalOrderTrackingApiService.trackPartnerApi(orderBooking, 
								mappedStatus.getExternalOrderTriggerType(), ExternalOrderTriggerResult.BEFORE_TRIGGER, requestStr, null, null, api.getId());
						
						// track response
						ExternalOrderTriggerResult triggerResult = ExternalOrderTriggerResult.FAIL;
						
						// trigger
						TriggerParterApiResponse response = this.triggerLazadaUpdateStatusApiV2(requestEntityV2, api);
						if(response != null && response.getSuccess() != null && response.getSuccess()) {
							result = AuthConstant.PARTNER_STATUS_TRIGGER_SUCCESS;
							triggerResult = ExternalOrderTriggerResult.SUCCESS;
						}
						
						responseStr = response.getResponse();
						errorStr = response.getError();
						
						externalOrderTrackingApiService.trackPartnerApi(orderBooking, 
								mappedStatus.getExternalOrderTriggerType(), triggerResult, requestStr, responseStr, errorStr, api.getId());
						
						logger.info("DEBUG::trigger-partner-api::{}::tracking-api:: trigger result:: apiId {} - response {}", 
								orderBooking.getPartnerWaybill(), api.getId(), this.gs.toJson(response));
					} else if(AuthConstant.INTEGRATION_API_AMHP_V1.equals(apiVersion)) {
						// standard request
						ExternalStandardConsigneeWrapper consigneeWrapper = new ExternalStandardConsigneeWrapper();
						ExternalStandardOrderWrapper orderWrapper = new ExternalStandardOrderWrapper();
						ExternalStandardHubWrapper hubWrapper = new ExternalStandardHubWrapper();
						ExternalStandardBoxWrapper boxWrapper = new ExternalStandardBoxWrapper();
						
						ExternalStandardDropOffWrapper dropOffWrapper = new ExternalStandardDropOffWrapper();
						ExternalStandardPickupWrapper pickupWrapper = new ExternalStandardPickupWrapper();
						
						ExternalStandardWrapper requestWrapper = new ExternalStandardWrapper(
								orderWrapper, hubWrapper, boxWrapper, dropOffWrapper, pickupWrapper, consigneeWrapper);
						
						String boxCode = null;
						BoxToken dropOffToken = null;
						BoxToken pickupToken = null;
						
						List<BoxToken> boxTokens = this.boxTokenRepo.getBoxTokenByOrderCode(orderCode);
						if(boxTokens != null) {
							for(BoxToken boxToken : boxTokens) {
								BoxActionType tokenType = boxToken.getBoxTokenType();
								if(tokenType == BoxActionType.DROPOFF) {
									dropOffToken = boxToken;
									boxCode = boxToken.getBox().getCode();
								} else if(tokenType == BoxActionType.PICKUP) {
									pickupToken = boxToken;
									boxCode = boxToken.getBox().getCode();
								}
							}
						}

						// box wrapper
						boxWrapper.setCode(boxCode);
						
						// drop off - pickup wrapper
						SecretKey secretKey = this.secretKeyService.findByOrderCode(orderCode);
						if(secretKey != null) {
							dropOffWrapper.setSecureCode(secretKey.getSecretKey());
							pickupWrapper.setOfflineSecureCode(secretKey.getPublicKey());
						}
						
						if(dropOffToken != null) {
							Date usedDate = dropOffToken.getUsedDate();
							if(usedDate != null) {
								orderWrapper.setDropOffDate(usedDate.getTime());
							}
						}
						
						if(pickupToken != null) {
							consigneeWrapper.setPhoneNumber(pickupToken.getPhoneNumber());
							pickupWrapper.setOtp(pickupToken.getToken());
							Date usedDate = pickupToken.getUsedDate();
							if(usedDate != null) {
								orderWrapper.setPickupDate(usedDate.getTime());
							}
						}
						
						orderWrapper.setWaybillNo(orderBooking.getPartnerWaybill());
						orderWrapper.setCreatedDate(orderBooking.getCreated().getTime());
						
						orderWrapper.setHours(orderBooking.getEstimatedHour());
						orderWrapper.setOrderStatus(orderStatus.toString());
						
						String dropOffHubCode = orderBooking.getDropOffHubCode();
						Hub hub = this.hubService.findByHubCode(dropOffHubCode);
						if(hub != null) {
							hubWrapper.setCode(hub.getCode());
							hubWrapper.setName(hub.getName());
						}
						
						try {
							ExternalOrderBooking externalOrderBooking = this.externalOrderBookingService.findByOrderCode(orderCode);
							if(externalOrderBooking != null) {
								requestWrapper.setExtraParams(externalOrderBooking.getExtraParams());
							}
						} catch(Exception ex) {
							logger.error("DEBUG::trigger-partner-api::{}::tracking-api:: error extra params {}", 
									orderBooking.getPartnerWaybill());
						}
						
						
						requestStr = new GsonBuilder().disableHtmlEscaping().create().toJson(requestWrapper);
						logger.info("DEBUG::trigger-partner-api::{}::tracking-api:: before trigger:: apiId {} - request {}", 
								orderBooking.getPartnerWaybill(), api.getId(), requestStr);
						
						// track request
						externalOrderTrackingApiService.trackPartnerApi(orderBooking, 
								mappedStatus.getExternalOrderTriggerType(), ExternalOrderTriggerResult.BEFORE_TRIGGER, requestStr, null, null, api.getId());

						// track response
						ExternalOrderTriggerResult triggerResult = ExternalOrderTriggerResult.FAIL;
						
						// trigger
						TriggerParterApiResponse response = this.triggerAeonUpdateStatusApi(requestWrapper, api);
						if(response != null && response.getSuccess() != null && response.getSuccess()) {
							result = AuthConstant.PARTNER_STATUS_TRIGGER_SUCCESS;
							triggerResult = ExternalOrderTriggerResult.SUCCESS;
						}
						
						responseStr = response.getResponse();
						errorStr = response.getError();
						
						externalOrderTrackingApiService.trackPartnerApi(orderBooking, 
								mappedStatus.getExternalOrderTriggerType(), triggerResult, requestStr, responseStr, errorStr, api.getId());
						
						logger.info("DEBUG::trigger-partner-api::{}::tracking-api:: trigger result:: apiId {} - response {}", 
								orderBooking.getPartnerWaybill(), api.getId(), this.gs.toJson(response));
						
					} else if(AuthConstant.INTEGRATION_API_STANDARD_V1.equals(apiVersion)) {
						ExternalStandardWrapper requestWrapper = this.getStandardRequest(orderCode, orderBooking, orderStatus, signature);
						try {
							ExternalOrderBooking externalOrderBooking = this.externalOrderBookingService.findByOrderCode(orderCode);
							if(externalOrderBooking != null) {
								requestWrapper.setExtraParams(externalOrderBooking.getExtraParams());
							}
						} catch(Exception ex) {
							logger.error("DEBUG::trigger-partner-api::{}::tracking-api:: error extra params {}", 
									orderBooking.getPartnerWaybill());
						}
						
						List<String> dataKeys = mappedStatus.getDataKeys();
						logger.error("DEBUG::trigger-partner-api::{}::tracking-api:: dataKeys {}", 
								orderBooking.getPartnerWaybill(), this.gs.toJson(dataKeys));
						filterDataKeys(requestWrapper, mappedStatus);
						
						requestStr = new GsonBuilder().disableHtmlEscaping().create().toJson(requestWrapper);
						logger.info("DEBUG::trigger-partner-api::{}::tracking-api:: before trigger:: apiId {} - request {}", 
								orderBooking.getPartnerWaybill(), api.getId(), requestStr);
						
						// track request
						externalOrderTrackingApiService.trackPartnerApi(orderBooking, 
								mappedStatus.getExternalOrderTriggerType(), ExternalOrderTriggerResult.BEFORE_TRIGGER, requestStr, null, null, api.getId());

						// track response
						ExternalOrderTriggerResult triggerResult = ExternalOrderTriggerResult.FAIL;
						
						// trigger
						TriggerParterApiResponse response = this.triggerPartnerUpdateStatusApi(requestWrapper, api);
						if(response != null && response.getSuccess() != null && response.getSuccess()) {
							result = AuthConstant.PARTNER_STATUS_TRIGGER_SUCCESS;
							triggerResult = ExternalOrderTriggerResult.SUCCESS;
						}
						
						responseStr = response.getResponse();
						errorStr = response.getError();
						
						externalOrderTrackingApiService.trackPartnerApi(orderBooking, 
								mappedStatus.getExternalOrderTriggerType(), triggerResult, requestStr, responseStr, errorStr, api.getId());
						
						logger.info("DEBUG::trigger-partner-api::{}::tracking-api:: trigger result:: apiId {} - response {}", 
								orderBooking.getPartnerWaybill(), api.getId(), this.gs.toJson(response));
					} else if(AuthConstant.INTEGRATION_API_STANDARD_DO_V1.equals(apiVersion)
							|| AuthConstant.INTEGRATION_API_STANDARD_RE_V1.equals(apiVersion)
							|| AuthConstant.INTEGRATION_API_STANDARD_MO_V1.equals(apiVersion)) {
						ExternalStandardWrapper requestWrapper = this.getStandardRequest(orderCode, orderBooking, orderStatus, signature);
						
						try {
							ExternalOrderBooking externalOrderBooking = this.externalOrderBookingService.findByOrderCodeWithPartials(orderCode);
							List<ExternalOrderPartial> partials = externalOrderBooking.getPartials();
							
							if(partials != null && !partials.isEmpty()) {
								logger.info("DEBUG::trigger-partner-api::{}::waybills - size {}", orderCode, partials.size());
								List<String> waybills = new ArrayList<>();
								for(ExternalOrderPartial partial : partials) {
									waybills.add(partial.getWaybill());
								}
								requestWrapper.getOrder().setWaybills(waybills);
							} else {
								logger.info("DEBUG::trigger-partner-api::{}::waybills - not found", orderCode);
							}
//							else {
//								logger.error("DEBUG::trigger-partner-api::{}::empty waybills", orderCode);
//								return AuthConstant.PARTNER_STATUS_TRIGGER_ERROR;
//							}
						} catch(Exception ex) {
							logger.error("DEBUG::trigger-partner-api::{}::empty waybills - ex {}", orderCode, ex.getMessage());
						}
						
//						String mabc = this.getVnpostExtraParams(externalApiKey.getExtraParams(), 
//								requestWrapper.getHub().getCode(), AuthConstant.PARTNER_VNPOST_EXTRA_PARAM_MABC);
//						requestWrapper.setMabc(mabc);
						
						List<String> dataKeys = mappedStatus.getDataKeys();
						logger.error("DEBUG::trigger-partner-api::{}::tracking-api:: dataKeys {}", 
								orderCode, this.gs.toJson(dataKeys));
						filterDataKeys(requestWrapper, mappedStatus);
						
						requestStr = new GsonBuilder().disableHtmlEscaping().create().toJson(requestWrapper);
						logger.info("DEBUG::trigger-partner-api::{}::tracking-api:: before trigger:: apiId {} - request {}", 
								orderCode, api.getId(), requestStr);
						
						// track request
						externalOrderTrackingApiService.trackPartnerApi(orderBooking, 
								mappedStatus.getExternalOrderTriggerType(), ExternalOrderTriggerResult.BEFORE_TRIGGER, requestStr, null, null, api.getId());

						// track response
						ExternalOrderTriggerResult triggerResult = ExternalOrderTriggerResult.FAIL;
						
						// trigger
						TriggerParterApiResponse response = this.triggerPartnerUpdateStatusApi(requestWrapper, api);
						if(response != null && response.getSuccess() != null && response.getSuccess()) {
							result = AuthConstant.PARTNER_STATUS_TRIGGER_SUCCESS;
							triggerResult = ExternalOrderTriggerResult.SUCCESS;
						}
						
						responseStr = response.getResponse();
						errorStr = response.getError();
						
						ExternalOrderTrackingApi trackPartnerApiResult = externalOrderTrackingApiService.trackPartnerApi(orderBooking, 
								mappedStatus.getExternalOrderTriggerType(), triggerResult, requestStr, responseStr, errorStr, api.getId());
						
						if(triggerResult == ExternalOrderTriggerResult.FAIL) {
							Long trackingId = trackPartnerApiResult.getId();
							ExternalOrderTrackingApiCache triggerApi = new ExternalOrderTrackingApiCache();
							triggerApi.setTrackingId(trackingId);
							triggerApi.setRetryCount(0);
							triggerApi.setSuccess(false);
							externalOrderTrackingApiCacheRepo.save(triggerApi);
						}
						logger.info("DEBUG::trigger-partner-api::{}::tracking-api:: trigger result:: apiId {} - response {}", 
								orderCode, api.getId(), this.gs.toJson(response));
					} else if(AuthConstant.INTEGRATION_API_STANDARD_PO_V1.equals(apiVersion)) {
						List<String> signatures = new ArrayList<>();
						List<ExternalOrderPartial> partials = null;
						
						try {
							ExternalOrderBooking externalOrderBooking = this.externalOrderBookingService.findByOrderCodeWithPartials(orderCode);
							partials = externalOrderBooking.getPartials();
							if(partials != null && !partials.isEmpty()) {
								logger.info("DEBUG::trigger-partner-api::{}::waybills - size {}", orderCode, partials.size());
							} else {
								logger.info("DEBUG::trigger-partner-api::{}::waybills - not found", orderCode);
							}
						} catch(Exception ex) {
							logger.error("DEBUG::trigger-partner-api::{}::empty waybills - ex {}", orderCode, ex.getMessage());
						}
						
						ExternalStandardWrapper requestWrapper = this.getStandardPORequest(orderCode, 
								orderBooking, orderStatus, partials, signatures);
						
						List<String> dataKeys = mappedStatus.getDataKeys();
						logger.error("DEBUG::trigger-partner-api::{}::tracking-api:: dataKeys {}", 
								orderCode, this.gs.toJson(dataKeys));
						filterDataKeys(requestWrapper, mappedStatus);
						
						requestStr = new GsonBuilder().disableHtmlEscaping().create().toJson(requestWrapper);
						logger.info("DEBUG::trigger-partner-api::{}::tracking-api:: before trigger:: apiId {} - request {}", 
								orderCode, api.getId(), requestStr);
						
						// track request
						externalOrderTrackingApiService.trackPartnerApi(orderBooking, 
								mappedStatus.getExternalOrderTriggerType(), ExternalOrderTriggerResult.BEFORE_TRIGGER, requestStr, null, null, api.getId());

						// track response
						ExternalOrderTriggerResult triggerResult = ExternalOrderTriggerResult.FAIL;
						
						// trigger
						TriggerParterApiResponse response = this.triggerAeonUpdateStatusApi(requestWrapper, api);
						if(response != null && response.getSuccess() != null && response.getSuccess()) {
							result = AuthConstant.PARTNER_STATUS_TRIGGER_SUCCESS;
							triggerResult = ExternalOrderTriggerResult.SUCCESS;
						}
						
						responseStr = response.getResponse();
						errorStr = response.getError();
						
						externalOrderTrackingApiService.trackPartnerApi(orderBooking, 
								mappedStatus.getExternalOrderTriggerType(), triggerResult, requestStr, responseStr, errorStr, api.getId());
						
						try {
							this.trackServiceTicket(orderBooking);
						} catch(Exception ex) {
							logger.warn(ex.getMessage());
						}
						logger.info("DEBUG::trigger-partner-api::{}::tracking-api:: trigger result:: apiId {} - response {}", 
								orderCode, api.getId(), this.gs.toJson(response));
					}
//					logger.info("DEBUG::TRIGGER::result::{}:: req {} - res {} - error {} - ret {}", 
//							orderBooking.getPartnerWaybill(), requestStr, responseStr, errorStr, result);
					
					return result;
				} else if(protocolType == ExternalPartnerApiProtocolType.SOAP) {
					DHLRequestEntity requestEntity = new DHLRequestEntity();
					requestEntity.setTrackingNumber(trackingNumber);
					requestEntity.setStatus(orderStatus);
					
					List<String> pIds = new ArrayList<String>();
					if(parcels != null && !parcels.isEmpty()) {
						for(Parcel parcel : parcels) {
							if(parcel.getParcelId() != null && !parcel.getParcelId().isEmpty()) {
								pIds.add(parcel.getParcelId());
							}
						}
					}
					
					Map<String, String> extraDataMapping = this.extraDataMapping(orderCode);
					requestEntity.setPieceIds(pIds);
					requestEntity.setPartnerConfigs(extraDataMapping);
					this.triggerDhlUpdateStatusApi(requestEntity, api);
					return AuthConstant.PARTNER_STATUS_TRIGGER_SUCCESS;
				} else {
					// not supported
				}
			} else {
				logger.info("B2CPD-1681:: triggerUpdateStatusApi:: not found mapping api:: externalApiKeyId {}", externalApiKeyId);
			}
//		}
		return AuthConstant.PARTNER_STATUS_NOT_TRIGGER;
	}
	
	private void trackServiceTicket(OrderBooking orderBooking) {
		PartnerTicket partnerTicket = new PartnerTicket();
		partnerTicket.setSummary("Partially delivered " + orderBooking.getPartnerWaybill());
		partnerTicket.setDescription("");
		partnerTicket.setResolved("");
		partnerTicket.setTicketStatus(PartnerTicketStatus.NEW);
		partnerTicket.setTicketType(PartnerTicketType.ORDER_ISSUE);
		this.externalPartnerTicketRepo.save(partnerTicket);
	}
	
	private ExternalStandardWrapper getStandardRequest(String orderCode, OrderBooking orderBooking, OrderStatus orderStatus, String signature) {
		// standard request
		ExternalStandardConsigneeWrapper consigneeWrapper = new ExternalStandardConsigneeWrapper();
		ExternalStandardOrderWrapper orderWrapper = new ExternalStandardOrderWrapper();
		ExternalStandardHubWrapper hubWrapper = new ExternalStandardHubWrapper();
		ExternalStandardBoxWrapper boxWrapper = new ExternalStandardBoxWrapper();
		
		ExternalStandardDropOffWrapper dropOffWrapper = new ExternalStandardDropOffWrapper();
		ExternalStandardPickupWrapper pickupWrapper = new ExternalStandardPickupWrapper();
		
		ExternalStandardWrapper requestWrapper = new ExternalStandardWrapper(
				orderWrapper, hubWrapper, boxWrapper, dropOffWrapper, pickupWrapper, consigneeWrapper);
		
		String boxCode = null;
		BoxToken dropOffToken = null;
		BoxToken pickupToken = null;
		
		List<BoxToken> boxTokens = this.boxTokenRepo.getBoxTokenByOrderCode(orderCode);
		if(boxTokens != null) {
			for(BoxToken boxToken : boxTokens) {
				BoxActionType tokenType = boxToken.getBoxTokenType();
				if(tokenType == BoxActionType.DROPOFF) {
					dropOffToken = boxToken;
					boxCode = boxToken.getBox().getCode();
				} else if(tokenType == BoxActionType.PICKUP) {
					pickupToken = boxToken;
					boxCode = boxToken.getBox().getCode();
				}
			}
		}

		// box wrapper
		boxWrapper.setCode(boxCode);
		
		// drop off - pickup wrapper
		SecretKey secretKey = this.secretKeyService.findByOrderCode(orderCode);
		if(secretKey != null) {
			dropOffWrapper.setSecureCode(secretKey.getSecretKey());
			pickupWrapper.setOfflineSecureCode(secretKey.getPublicKey());
		}
		
		if(dropOffToken != null) {
			Date usedDate = dropOffToken.getUsedDate();
			if(usedDate != null) {
				orderWrapper.setDropOffDate(usedDate.getTime());
			}
		}
		
		if(pickupToken != null) {
			consigneeWrapper.setPhoneNumber(pickupToken.getPhoneNumber());
			pickupWrapper.setOtp(pickupToken.getToken());
			Date usedDate = pickupToken.getUsedDate();
			if(usedDate != null) {
				orderWrapper.setPickupDate(usedDate.getTime());
			}
		}
		
		orderWrapper.setWaybillNo(orderBooking.getPartnerWaybill());
		orderWrapper.setCreatedDate(orderBooking.getCreated().getTime());
		
		orderWrapper.setHours(orderBooking.getEstimatedHour());
		orderWrapper.setOrderStatus(orderStatus.toString());

		if (!StringUtils.isEmpty(signature)) {
//			signature = protocol + domain + "/auth-server/asset/images?assetKey=" + signature;
			orderWrapper.setEpod(signature);
		}
		
		String dropOffHubCode = orderBooking.getDropOffHubCode();
		Hub hub = this.hubService.findByHubCode(dropOffHubCode);
		if(hub != null) {
			hubWrapper.setCode(hub.getCode());
//			hubWrapper.setName(hub.getName());
			hubWrapper.setName(hub.getPlaceName());
			Location location = hub.getLocation();
			if(location != null) {
				hubWrapper.setAddress(location.getAddress());
			}
		}
		return requestWrapper;
	}
	
	
	private ExternalStandardWrapper getStandardPORequest(String orderCode, 
			OrderBooking orderBooking, OrderStatus orderStatus, 
			List<ExternalOrderPartial> partials, List<String> signatures) {
		// standard request
		ExternalStandardOrderWrapper orderWrapper = new ExternalStandardOrderWrapper();
		
		ExternalStandardWrapper requestWrapper = new ExternalStandardWrapper(orderWrapper);
		
		orderWrapper.setWaybillNo(orderBooking.getPartnerWaybill());
		orderWrapper.setCreatedDate(orderBooking.getCreated().getTime());
		orderWrapper.setOrderStatus(orderStatus.toString());
		orderWrapper.setNote(orderBooking.getNote());
		
		if(partials != null && !partials.isEmpty()) {
			List<ExternalOrderPartialWrapper> partialsWrapper = new ArrayList<ExternalOrderPartialWrapper>();
			for(ExternalOrderPartial partial : partials) {
				logger.info("getStandardPORequest:: partial:: id {} - name {} - quantity {}", 
						partial.getId(), partial.getName(), partial.getQuantity());
				ExternalOrderPartialWrapper temp = new ExternalOrderPartialWrapper();
				temp.setName(partial.getName());
				temp.setQuantity(partial.getQuantity());
				
				partialsWrapper.add(temp);
			}
			orderWrapper.setPartials(partialsWrapper);
		} else {
			logger.warn("getStandardPORequest:: orderCode {} - parcels is empty", orderCode);
		}
		
//		if (!StringUtils.isEmpty(signature)) {
////			signature = protocol + domain + "/auth-server/asset/images?assetKey=" + signature;
//			orderWrapper.setEpod(signature);
//		}
		return requestWrapper;
	}
	
	private void filterDataKeys(ExternalStandardWrapper requestWrapper, 
			ExternalOrderStatusMappingWrapper mappedStatus) {
		String dataKeyType = mappedStatus.getDataKeyType();
		List<String> dataKeys = mappedStatus.getDataKeys();
		if(dataKeyType != null && !AuthConstant.PARTNER_API_DATAKEY_TYPE_ALL.equals(dataKeyType)) {
			if(!dataKeys.contains(AuthConstant.PARTNER_API_DATAKEY_ORDER)) {
				requestWrapper.setOrder(null);
			}
			if(!dataKeys.contains(AuthConstant.PARTNER_API_DATAKEY_HUB)) {
				requestWrapper.setHub(null);
			}
			if(!dataKeys.contains(AuthConstant.PARTNER_API_DATAKEY_BOX)) {
				requestWrapper.setBox(null);
			}
			if(!dataKeys.contains(AuthConstant.PARTNER_API_DATAKEY_DROPOFF)) {
				requestWrapper.setDropOff(null);
			}
			if(!dataKeys.contains(AuthConstant.PARTNER_API_DATAKEY_PICKUP)) {
				requestWrapper.setPickup(null);
			}
			if(!dataKeys.contains(AuthConstant.PARTNER_API_DATAKEY_CONSIGNEE_INFO)) {
				requestWrapper.setConsigneeInfo(null);
			}
		}
	}
	
	private String triggerLazadaUpdateStatusApi(LazadaRequestEntity requestEntity, ExternalPartnerApi api) {
		// this flag will be configured in database later
		boolean submitViaRequestBody = true;
		logger.info("B2CPD-1681:: triggerLazadaUpdateStatusApi:: apiEndpoint {} - type {} - jwtToken {} - isActive {}", 
				api.getApiEndpoint(), api.getType(), api.getJwtToken(), api.getIsActive());
		
		Integer statusCode = null;
		String responseStr = null;
		try {
//			String url = "http://tps-api.tps.staging.internal.lel.asia/api/carriers/ilog-vn/packages/statuses";
			HttpHeaders headers = new HttpHeaders();
			headers.add("Content-Type", "application/json");
			headers.add("Authorization", "Bearer " + api.getJwtToken());
			
			UriComponentsBuilder uriComponentsBuilder = UriComponentsBuilder.fromHttpUrl(api.getApiEndpoint());
			String requestBody = null;
			if(submitViaRequestBody) {
				requestBody = new GsonBuilder().disableHtmlEscaping().create().toJson(requestEntity);
			} else {
				// old implementation
				// this will be tested later
				uriComponentsBuilder.queryParam("tracking_number", requestEntity.getTracking_number())
						.queryParam("status", requestEntity.getStatus())
						.queryParam("datetime", requestEntity.getDatetime())
						.queryParam("receiver_signature", requestEntity.getReceiver_signature())
						.queryParam("reason_code", requestEntity.getReason_code());
			}
			HttpEntity<String> request = new HttpEntity<String>(requestBody, headers);

			String url = uriComponentsBuilder.build().toUriString();
			logger.info("DEBUG::BEFORE-TRIGGER::{} url {} - requestBody {}", 
					requestEntity.getTracking_number(), url, requestBody);
			
			RestTemplate restTemplate = new RestTemplate();
			ResponseEntity<String> responseEntity = restTemplate.exchange(
					url, HttpMethod.POST, request, String.class);
			
			statusCode = responseEntity.getStatusCodeValue();
			responseStr = responseEntity.getBody();
			
			logger.info("DEBUG::AFTER-TRIGGER::{} - response {}", 
					requestEntity.getTracking_number(), responseStr);
		} catch (HttpClientErrorException ex) {
			statusCode = ex.getStatusCode().value();
			logger.warn("B2CPD-1681:: triggerLazadaApi:: client error statusCode {} - reason {} - error {}", 
					statusCode, ex.getStatusText(), ex.getMessage());
//			responseStr = AuthConstant.PARTNER_STATUS_CLIENT_ERROR_EXCEPTION + " - " + ex.getResponseBodyAsString().substring(0, 200);
			responseStr = StringUtil.subString(ex.getResponseBodyAsString(), 0, 200);
		} catch(ResourceAccessException ex) {
			logger.error("B2CPD-1681:: triggerLazadaApi:: resource exception {}", ex.getMessage());
//			responseStr = AuthConstant.PARTNER_STATUS_RESOURCE_EXCEPTION + " - " + ex.getMessage().substring(0, 200);
			responseStr = StringUtil.subString(ex.getMessage(), 0, 200);
		} catch (Exception ex) {
			logger.error("B2CPD-1681:: triggerLazadaApi:: something went wrong - error {}", ex.getMessage());
//			responseStr = AuthConstant.PARTNER_STATUS_UNKNOWN_EXCEPTION + " - " + ex.getMessage().substring(0, 200);
			responseStr = StringUtil.subString(ex.getMessage(), 0, 200);
		}
		
		int SUCCESS_STATUS = 202;
		if (statusCode != null && statusCode == SUCCESS_STATUS) {
			logger.info("B2CPD-1681:: triggerLazadaApi:: update successfully - trackingNumber {} - status {}", 
					requestEntity.getTracking_number(), requestEntity.getStatus());
//          LazadaResponseModel response = gs.fromJson(responseStr, LazadaResponseModel.class);
			return AuthConstant.PARTNER_STATUS_TRIGGER_SUCCESS;
		} else {
			logger.info("B2CPD-1681:: triggerLazadaApi:: update failed - statusCode {} - responseStr {}", 
					statusCode, responseStr);
			return responseStr;
		}
	}
	
	private TriggerParterApiResponse triggerLazadaUpdateStatusApiV2(TplToTpsUpdateStatusRequestWrapper requestEntity, ExternalPartnerApi api) {
		TriggerParterApiResponse responseWrapper = new TriggerParterApiResponse();
		
		// this flag will be configured in database later
		boolean submitViaRequestBody = true;
		logger.info("triggerLazadaUpdateStatusApiV2:: apiEndpoint {} - type {} - jwtToken {} - isActive {}", 
				api.getApiEndpoint(), api.getType(), api.getJwtToken(), api.getIsActive());
		
		Boolean success = false;
		Integer statusCode = null;
		String responseStr = null;
		try {
//			String url = "http://tps-api.tps.staging.internal.lel.asia/api/carriers/ilog-vn/packages/statuses";
			HttpHeaders headers = new HttpHeaders();
			headers.add("Content-Type", "application/json");
			headers.add("Authorization", "Bearer " + api.getJwtToken());
			
			UriComponentsBuilder uriComponentsBuilder = UriComponentsBuilder.fromHttpUrl(api.getApiEndpoint());
			String requestBody = null;
			if(submitViaRequestBody) {
				requestBody = new GsonBuilder().disableHtmlEscaping().create().toJson(requestEntity);
			} else {
				// old implementation
				// this will be tested later
//				uriComponentsBuilder.queryParam("tracking_number", requestEntity.getTracking_number())
//						.queryParam("status", requestEntity.getStatus())
//						.queryParam("datetime", requestEntity.getDatetime())
//						.queryParam("receiver_signature", requestEntity.getReceiver_signature())
//						.queryParam("reason_code", requestEntity.getReason_code());
			}
			
			responseWrapper.setRequest(requestBody);
			HttpEntity<String> request = new HttpEntity<String>(requestBody, headers);

			String url = uriComponentsBuilder.build().toUriString();
			logger.info("DEBUG::BEFORE-TRIGGER::{} url {} - requestBody {}", 
					requestEntity.getTrackingNumber(), url, requestBody);
			
			RestTemplate restTemplate = new RestTemplate();
			
			// config timeout begin
			Integer timeout = api.getTimeout();
			if(timeout != null && timeout > 0) {
				logger.info("DEBUG::BEFORE-TRIGGER::{} - timeout {}", requestEntity.getTrackingNumber(), timeout);
				restTemplate.setRequestFactory(new SimpleClientHttpRequestFactory());
			    SimpleClientHttpRequestFactory rf = (SimpleClientHttpRequestFactory) restTemplate
			            .getRequestFactory();
			    timeout = timeout * 1000;
			    rf.setReadTimeout(timeout);
			    rf.setConnectTimeout(timeout);
			}
		    // config timeout end
		    
			ResponseEntity<String> responseEntity = restTemplate.exchange(
					url, HttpMethod.POST, request, String.class);
			
			responseStr = responseEntity.getBody();
			responseWrapper.setResponse(responseStr);
			
			TplToTpsResponseWrapper response = this.gs.fromJson(responseStr, TplToTpsResponseWrapper.class);
			success = response.getSuccess();
			
			logger.info("DEBUG::AFTER-TRIGGER::{} - response {}", 
					requestEntity.getTrackingNumber(), responseStr);
		} catch (HttpClientErrorException ex) {
			statusCode = ex.getStatusCode().value();
//			logger.warn("triggerLazadaUpdateStatusApiV2:: client error statusCode {} - reason {} - error {}", 
//					statusCode, ex.getStatusText(), ex.getMessage());
//			responseStr = AuthConstant.PARTNER_STATUS_CLIENT_ERROR_EXCEPTION + " - " + ex.getResponseBodyAsString().substring(0, 200);
			responseStr = StringUtil.subString(ex.getResponseBodyAsString(), 0, 300);
			logger.info("DEBUG::AFTER-TRIGGER::{} - statusCode {} - reason {} - error {} - responseStr {}", 
					requestEntity.getTrackingNumber(), statusCode, ex.getStatusText(), ex.getMessage(), ex.getResponseBodyAsString());
			responseWrapper.setError(responseStr);
		} catch(ResourceAccessException ex) {
//			logger.error("triggerLazadaUpdateStatusApiV2:: resource exception {}", ex.getMessage());
//			responseStr = AuthConstant.PARTNER_STATUS_RESOURCE_EXCEPTION + " - " + ex.getMessage().substring(0, 200);
			responseStr = StringUtil.subString(ex.getMessage(), 0, 300);
			logger.info("DEBUG::AFTER-TRIGGER::{} - error {}", requestEntity.getTrackingNumber(), ex.getMessage());
			responseWrapper.setError(responseStr);
		} catch (Exception ex) {
//			logger.error("triggerLazadaUpdateStatusApiV2:: something went wrong - error {}", ex.getMessage());
//			responseStr = AuthConstant.PARTNER_STATUS_UNKNOWN_EXCEPTION + " - " + ex.getMessage().substring(0, 200);
			responseStr = StringUtil.subString(ex.getMessage(), 0, 300);
			logger.info("DEBUG::AFTER-TRIGGER::{} - error {}", requestEntity.getTrackingNumber(), ex.getMessage());
			responseWrapper.setError(responseStr);
		}
		
		
		if (success != null && success) {
//			logger.info("triggerLazadaUpdateStatusApiV2:: update successfully - trackingNumber {} - status {}", 
//					requestEntity.getTrackingNumber(), requestEntity.getStatus());
//          LazadaResponseModel response = gs.fromJson(responseStr, LazadaResponseModel.class);
//			return AuthConstant.PARTNER_STATUS_TRIGGER_SUCCESS;
			responseWrapper.setSuccess(true);
		} else {
//			logger.info("triggerLazadaUpdateStatusApiV2:: update failed - statusCode {} - responseStr {}", 
//					statusCode, responseStr);
//			return responseStr;
			responseWrapper.setSuccess(false);
		}
		
		return responseWrapper;
	}
	
	
	private TriggerParterApiResponse triggerAeonUpdateStatusApi(ExternalStandardWrapper requestEntity, ExternalPartnerApi api) {
		TriggerParterApiResponse responseWrapper = new TriggerParterApiResponse();
		
		logger.info("triggerAeonUpdateStatusApi:: apiEndpoint {} - type {} - jwtToken {} - isActive {}", 
				api.getApiEndpoint(), api.getType(), api.getJwtToken(), api.getIsActive());
		
		Boolean success = false;
		Integer statusCode = null;
		String responseStr = null;
		String trackingNumber = requestEntity.getOrder().getWaybillNo();
		try {
			HttpHeaders headers = new HttpHeaders();
//			headers.add("Content-Type", "application/json");
			headers.setContentType(MediaType.APPLICATION_JSON_UTF8);
			headers.add(api.getTokenKey(), api.getJwtToken());
			
			UriComponentsBuilder uriComponentsBuilder = UriComponentsBuilder.fromHttpUrl(api.getApiEndpoint());
			String requestBody = new GsonBuilder().disableHtmlEscaping().create().toJson(requestEntity);
			
			responseWrapper.setRequest(requestBody);
			HttpEntity<String> request = new HttpEntity<String>(requestBody, headers);

			String url = uriComponentsBuilder.build().toUriString();
			logger.info("DEBUG::BEFORE-TRIGGER::{} url {} - requestBody {}", 
					trackingNumber, url, requestBody);
			
			RestTemplate restTemplate = new RestTemplate();
			
			// config timeout begin
			Integer timeout = api.getTimeout();
			if(timeout != null && timeout > 0) {
				logger.info("DEBUG::BEFORE-TRIGGER::{} - timeout {}", trackingNumber, timeout);
				restTemplate.setRequestFactory(new SimpleClientHttpRequestFactory());
			    SimpleClientHttpRequestFactory rf = (SimpleClientHttpRequestFactory) restTemplate
			            .getRequestFactory();
			    timeout = timeout * 1000;
			    rf.setReadTimeout(timeout);
			    rf.setConnectTimeout(timeout);
			}
		    // config timeout end
		    
			ResponseEntity<String> responseEntity = restTemplate.exchange(
					url, HttpMethod.POST, request, String.class);
			
			responseStr = responseEntity.getBody();
			responseWrapper.setResponse(responseStr);
			
			AeonResponseWrapper response = this.gs.fromJson(responseStr, AeonResponseWrapper.class);
			AeonResultWrapper result = response.getResult();
			
			success = "OK".equals(result.getStatus());
			logger.info("DEBUG::AFTER-TRIGGER::{} - response {}", 
					trackingNumber, responseStr);
		} catch (HttpClientErrorException ex) {
			statusCode = ex.getStatusCode().value();
			responseStr = StringUtil.subString(ex.getResponseBodyAsString(), 0, 300);
			logger.info("DEBUG::AFTER-TRIGGER::{} - statusCode {} - reason {} - error {} - responseStr {}", 
					trackingNumber, statusCode, ex.getStatusText(), ex.getMessage(), ex.getResponseBodyAsString());
			responseWrapper.setError(responseStr);
		} catch(ResourceAccessException ex) {
			logger.info("DEBUG::AFTER-TRIGGER::{} - error {}", trackingNumber, ex.getMessage());
			responseWrapper.setError(responseStr);
		} catch (Exception ex) {
			responseStr = StringUtil.subString(ex.getMessage(), 0, 300);
			logger.info("DEBUG::AFTER-TRIGGER::{} - error {}", trackingNumber, ex.getMessage());
			responseWrapper.setError(responseStr);
		}
		
		if (success != null && success) {
			responseWrapper.setSuccess(true);
		} else {
			responseWrapper.setSuccess(false);
		}
		
		return responseWrapper;
	}
	
	private void triggerDhlUpdateStatusApi(DHLRequestEntity requestEntity, ExternalPartnerApi api) {
		String templateFolder = api.getTemplateFolder();
		String logsFolder = api.getLogsFolder();
		DHLSoapService dhlSoapService = new DHLSoapService(templateFolder, logsFolder);
		dhlSoapService.triggerDhlApi(requestEntity, api);
	}
	
//	public static void main(String[] args) {
//		String apiEndpoint = "https://pns.vnpost.vn/smartlocker/Partner/SML/UpdateStatus";
//		String token = "EEC766D418FB03E745A3C5B28ACEDC3ECCC0CCD90F6E63D9F95AD0305BD38B38";
//		String requestEntity = "{\"order\":{\"waybills\":[\"CG906812979VN\"],\"createdDate\":1644552929000,\"dropOffDate\":1644552941000,\"orderStatus\":\"BOX_BOOKING_AT_HUB_FOR_COLLECTION\",\"hours\":24},\"hub\":{\"code\":\"VPHBD-02\",\"name\":\"Post Smart-VNPOST Ä�áº¡i lá»™ BÃ¬nh DÆ°Æ¡ng\",\"address\":\"Ä�áº¡i lá»™ BÃ¬nh DÆ°Æ¡ng, phÆ°á»�ng BÃ¬nh HoÃ , TP Thuáº­n An, BÃ¬nh DÆ°Æ¡ng\"},\"box\":{\"code\":\"12\"},\"dropOff\":{},\"pickup\":{\"otp\":\"651453\"},\"consigneeInfo\":{\"phoneNumber\":\"0708492540\"}}";
//		String tokenKey = "API_KEY";
//		
//		manualTriggerApi(apiEndpoint, token, requestEntity, tokenKey);
//	}
	
	public TriggerParterApiResponse manualTriggerApi(String apiEndpoint, String token, Integer timeout, String requestEntity, String tokenKey) {
		TriggerParterApiResponse responseWrapper = new TriggerParterApiResponse();
		
//		String requestBody = new GsonBuilder().disableHtmlEscaping().create().toJson(requestEntity);
		String requestBody = requestEntity;
		responseWrapper.setRequest(requestBody);
		logger.info("manualTriggerApi:: apiEndpoint {} - requestBody {} - timeout {}", apiEndpoint, requestBody, timeout);
		
		Boolean success = false;
		String responseStr = null;
		try {
			HttpHeaders headers = new HttpHeaders();
			if(tokenKey == null) {
				headers.add("Content-Type", "application/json");
				headers.add("Authorization", "Bearer " + token);
			} else {
				headers.setContentType(MediaType.APPLICATION_JSON_UTF8);
				headers.add(tokenKey, token);
			}
			
			UriComponentsBuilder uriComponentsBuilder = UriComponentsBuilder.fromHttpUrl(apiEndpoint);
			
			HttpEntity<String> request = new HttpEntity<String>(requestBody, headers);

			String url = uriComponentsBuilder.build().toUriString();
			
			RestTemplate restTemplate = new RestTemplate();
			
			restTemplate.setRequestFactory(new SimpleClientHttpRequestFactory());
		    SimpleClientHttpRequestFactory rf = (SimpleClientHttpRequestFactory) restTemplate
		            .getRequestFactory();
		    if(timeout == null) {
		    	timeout = 45;
		    }
		    timeout = timeout * 1000;
		    rf.setReadTimeout(timeout);
		    rf.setConnectTimeout(timeout);
		    
			ResponseEntity<String> responseEntity = restTemplate.exchange(
					url, HttpMethod.POST, request, String.class);
			
			responseStr = responseEntity.getBody();
			responseWrapper.setResponse(responseStr);
			
//			TplToTpsResponseWrapper response = this.gs.fromJson(responseStr, TplToTpsResponseWrapper.class);
//			success = response.getSuccess();
			logger.info("manualTriggerApi::AFTER-TRIGGER:: apiEndpoint {} - requestBody {} - responseStr {}", 
					apiEndpoint, requestBody, responseStr);
			System.out.println(responseStr);
		} catch (Exception ex) {
			logger.info("manualTriggerApi::AFTER-TRIGGER:: apiEndpoint {} - requestBody {} - responseStr {} - error {}", 
					apiEndpoint, requestBody, responseStr, ex.getMessage());
			responseWrapper.setError(ex.getMessage());
		}
		return responseWrapper;
	}
	
	public TriggerParterApiResponse notifyHubStatusApi(String serviceId, String hubCode, ExternalPartnerHubTriggerType type) {
		ExternalPartnerModelWrapper modelWrapper = null;
		
		Hub hub = hubRepo.findHubByHubCode(hubCode);
		if(hub != null) {
			modelWrapper = new ExternalPartnerModelWrapper(hub);
			modelWrapper.setTriggerType(type);
			modelWrapper.setActive(hub.getIsActive());
			return this.notifyPartnerApi(serviceId, modelWrapper);
		} else {
			logger.info("notifyHubStatusApi:: not found hub detail:: serviceId {} - hubCode {} - triggerType {}", 
					serviceId, hubCode, type);
		}
		return null;
	}
	
	public TriggerParterApiResponse notifyPartnerApi(String serviceId, ExternalPartnerModelWrapper modelWrapper) {
		TriggerParterApiResponse ret = null;
		try {
			ExternalApiKey externalApiKey = this.externalApiKeyService.findByServiceId(serviceId);
			logger.info("notifyPartnerApi:: serviceId {} - modelWrapper {}", serviceId, this.gs.toJson(modelWrapper));
			
			List<ExternalPartnerApi> partnerApis = this.externalPartnerApiRepo
					.findByExternalApiKeyId(externalApiKey.getId());
			
			for(ExternalPartnerApi partnerApi : partnerApis) {
				ExternalPartnerApiType apiType = partnerApi.getType();
				Boolean isActive = partnerApi.getIsActive();
				logger.info("notifyPartnerApi:: serviceId {} - apiType {} - isActive {}", 
						serviceId, apiType, isActive);
				if(isActive != null && isActive) {
					if(ExternalPartnerApiType.NOTIFY_HUB_STATUS.equals(apiType)) {
						String mabc = this.getVnpostExtraParams(externalApiKey.getExtraParams(), modelWrapper.getCode(), AuthConstant.PARTNER_VNPOST_EXTRA_PARAM_MABC);
						modelWrapper.setMatinh(mabc);
						logger.info("notifyPartnerApi:: serviceId {} - apiType {} - isActive {} - triggered", 
								serviceId, apiType, isActive);
						ret = this.notifyHubStatusApi(externalApiKey, partnerApi, modelWrapper);
					}
				}
			}
		} catch(Exception ex) {
			logger.error("notifyPartnerApi:: error {}", ex.getMessage());
		}
		return ret;
	}
	
	private TriggerParterApiResponse triggerPartnerUpdateStatusApi(ExternalStandardWrapper requestEntity, ExternalPartnerApi api) {
		TriggerParterApiResponse responseWrapper = new TriggerParterApiResponse();
		
		logger.info("triggerPartnerUpdateStatusApi:: apiEndpoint {} - type {} - jwtToken {} - isActive {}", 
				api.getApiEndpoint(), api.getType(), api.getJwtToken(), api.getIsActive());
		
		Boolean success = false;
		Integer statusCode = null;
		String responseStr = null;
		String requestBody = null;
		String trackingNumber = requestEntity.getOrder().getWaybillNo();
		try {
			HttpHeaders headers = new HttpHeaders();
//			headers.add("Content-Type", "application/json");
			headers.setContentType(MediaType.APPLICATION_JSON_UTF8);
			headers.add(api.getTokenKey(), api.getJwtToken());
			
			UriComponentsBuilder uriComponentsBuilder = UriComponentsBuilder.fromHttpUrl(api.getApiEndpoint());
			requestBody = new GsonBuilder().disableHtmlEscaping().create().toJson(requestEntity);
			
			responseWrapper.setRequest(requestBody);
			HttpEntity<String> request = new HttpEntity<String>(requestBody, headers);

			String url = uriComponentsBuilder.build().toUriString();
			logger.info("DEBUG::BEFORE-TRIGGER::{} url {} - requestBody {}", 
					trackingNumber, url, requestBody);
			
			RestTemplate restTemplate = new RestTemplate();
			
			// config timeout begin
			Integer timeout = api.getTimeout();
			if(timeout != null && timeout > 0) {
				logger.info("DEBUG::BEFORE-TRIGGER::{} - timeout {} - requestBody {}", trackingNumber, timeout, requestBody);
				restTemplate.setRequestFactory(new SimpleClientHttpRequestFactory());
			    SimpleClientHttpRequestFactory rf = (SimpleClientHttpRequestFactory) restTemplate
			            .getRequestFactory();
			    timeout = timeout * 1000;
			    rf.setReadTimeout(timeout);
			    rf.setConnectTimeout(timeout);
			}
		    // config timeout end
		    
			ResponseEntity<String> responseEntity = restTemplate.exchange(
					url, HttpMethod.POST, request, String.class);
			
			responseStr = responseEntity.getBody();
			responseWrapper.setResponse(responseStr);
			
			logger.info("DEBUG::AFTER-TRIGGER::{} - response {} - requestBody {}", 
					trackingNumber, responseStr, requestBody);
			
			String responseType = api.getResponseType();
			if("FADO".equals(responseType) || "VNPOST".equals(responseType)) {
				FadoResponseWrapper response = this.gs.fromJson(responseStr, FadoResponseWrapper.class);
				success = response.getSuccess() != null && response.getSuccess();
			}
		} catch (HttpClientErrorException ex) {
			statusCode = ex.getStatusCode().value();
			responseStr = StringUtil.subString(ex.getResponseBodyAsString(), 0, 300);
			logger.info("DEBUG::AFTER-TRIGGER::{} - statusCode {} - reason {} - error {} - responseStr {} - requestBody {}", 
					trackingNumber, statusCode, ex.getStatusText(), ex.getMessage(), ex.getResponseBodyAsString(), requestBody);
			responseWrapper.setError(responseStr);
		} catch(ResourceAccessException ex) {
			logger.info("DEBUG::AFTER-TRIGGER::{} - error {} - requestBody {} - requestBody {}", trackingNumber, ex.getMessage(), requestBody);
			responseWrapper.setError(responseStr);
		} catch (Exception ex) {
			responseStr = StringUtil.subString(ex.getMessage(), 0, 300);
			logger.info("DEBUG::AFTER-TRIGGER::{} - error {} - requestBody {}", trackingNumber, ex.getMessage(), requestBody);
			responseWrapper.setError(responseStr);
		}
		
		if (success != null && success) {
			responseWrapper.setSuccess(true);
		} else {
			responseWrapper.setSuccess(false);
		}
		
		return responseWrapper;
	}
	
//	public static void main(String[] args) {
//		ExternalApiKeyExtraParamsWrapper wrapper = new ExternalApiKeyExtraParamsWrapper();
//		List<ExternalApiKeyVnPostExtraParamsWrapper> vnpostExtraParams = new ArrayList<>();
//		ExternalApiKeyVnPostExtraParamsWrapper vnpostExtraParam = new ExternalApiKeyVnPostExtraParamsWrapper();
//		List<String> hubCodes = new ArrayList<>();
//		hubCodes.add("HQ2-01");
//		vnpostExtraParam.setHubCodes(hubCodes);
//		vnpostExtraParam.setKey(AuthConstant.PARTNER_VNPOST_EXTRA_PARAM_MABC);
//		vnpostExtraParam.setValue("70");
//		vnpostExtraParams.add(vnpostExtraParam);
//		
//		wrapper.setVnpostExtraParams(vnpostExtraParams);
//		
//		String json = new Gson().toJson(wrapper);
//		System.out.println(json);
//	}
	
	public String getVnpostExtraParams(String extraParams, String hubCode, String key) {
		String ret = null;
		try {
			ExternalApiKeyExtraParamsWrapper wrapper = gs.fromJson(extraParams, ExternalApiKeyExtraParamsWrapper.class);
			List<ExternalApiKeyVnPostExtraParamsWrapper> vnpostExtraParams = wrapper.getVnpostExtraParams();
			for(ExternalApiKeyVnPostExtraParamsWrapper extraParam : vnpostExtraParams) {
				List<String> hubCodes = extraParam.getHubCodes();
				if(hubCodes != null && hubCodes.contains(hubCode) && key.equals(extraParam.getKey())) {
					ret = extraParam.getValue();
				}
			}
		} catch(Exception ex) {
			logger.error("DEBUG::getVnpostExtraParams::{} - {} - error {}", hubCode, key, ex.getMessage());
		}
		logger.info("DEBUG::getVnpostExtraParams::{} - {} - ret {}", hubCode, key, ret);
		return ret;
	}
	
	private TriggerParterApiResponse notifyHubStatusApi(ExternalApiKey externalApiKey, 
			ExternalPartnerApi api, ExternalPartnerModelWrapper requestEntity) {
		TriggerParterApiResponse responseWrapper = new TriggerParterApiResponse();
		Boolean success = false;
		Integer statusCode = null;
		String responseStr = null;
		try {
			logger.info("notifyHubStatusApi:: apiEndpoint {} - type {} - jwtToken {} - isActive {}", 
					api.getApiEndpoint(), api.getType(), api.getJwtToken(), api.getIsActive());
			String requestBody = new GsonBuilder().disableHtmlEscaping().create().toJson(requestEntity);
			
			HttpHeaders headers = new HttpHeaders();
//			headers.add("Content-Type", "application/json");
			headers.setContentType(MediaType.APPLICATION_JSON_UTF8);
			headers.add(api.getTokenKey(), api.getJwtToken());
			
			UriComponentsBuilder uriComponentsBuilder = UriComponentsBuilder.fromHttpUrl(api.getApiEndpoint());
			
			
			responseWrapper.setRequest(requestBody);
			HttpEntity<String> request = new HttpEntity<String>(requestBody, headers);

			String url = uriComponentsBuilder.build().toUriString();
			RestTemplate restTemplate = new RestTemplate();
			
			// config timeout begin
			Integer timeout = api.getTimeout();
			if(timeout != null && timeout > 0) {
				restTemplate.setRequestFactory(new SimpleClientHttpRequestFactory());
			    SimpleClientHttpRequestFactory rf = (SimpleClientHttpRequestFactory) restTemplate
			            .getRequestFactory();
			    timeout = timeout * 1000;
			    rf.setReadTimeout(timeout);
			    rf.setConnectTimeout(timeout);
			}
		    // config timeout end
		    
			logger.info("DEBUG::BEFORE-TRIGGER::{} url {} - requestBody {}", 
					requestEntity.getCode(), url, requestBody);
			ResponseEntity<String> responseEntity = restTemplate.exchange(
					url, HttpMethod.POST, request, String.class);
			
			responseStr = responseEntity.getBody();
			responseWrapper.setResponse(responseStr);
			
			logger.info("DEBUG::AFTER-TRIGGER::{} - response {}", 
					requestEntity.getCode(), responseStr);
			
			success = true;
		} catch (HttpClientErrorException ex) {
			statusCode = ex.getStatusCode().value();
			responseStr = StringUtil.subString(ex.getResponseBodyAsString(), 0, 300);
			logger.info("DEBUG::AFTER-TRIGGER::{} - statusCode {} - reason {} - error {} - responseStr {}", 
					requestEntity.getCode(), statusCode, ex.getStatusText(), ex.getMessage(), ex.getResponseBodyAsString());
			responseWrapper.setError(responseStr);
		} catch(ResourceAccessException ex) {
			logger.info("DEBUG::AFTER-TRIGGER::{} - error {}", requestEntity.getCode(), ex.getMessage());
			responseWrapper.setError(responseStr);
		} catch (Exception ex) {
			responseStr = StringUtil.subString(ex.getMessage(), 0, 300);
			logger.info("DEBUG::AFTER-TRIGGER::{} - error {}", requestEntity.getCode(), ex.getMessage());
			responseWrapper.setError(responseStr);
		}
		
		if (success != null && success) {
			responseWrapper.setSuccess(true);
		} else {
			responseWrapper.setSuccess(false);
		}
		
		return responseWrapper;
	}
	
	public Map<String, Object> retriggerFailedApis(String trigger, Integer retryFailedApiMaxCount) {
		Map<String, Object> ret = new HashMap<String, Object>();
		
		List<TriggerParterApiResponse> responses = new ArrayList<>();
		List<ExternalOrderTrackingApiCache> apis = externalOrderTrackingApiCacheRepo.findFailedTrackingApi();
		ret.put("apis", apis);
		ret.put("result", responses);
		
		if("1".equals(trigger)) {
			for(ExternalOrderTrackingApiCache failed : apis) {
//				Long trackingId = failed.getTrackingId();
//				ExternalOrderTrackingApi externalOrderTrackingApi = externalOrderTrackingApiRepo.findOne(trackingId);
//				
//				Long apiId = externalOrderTrackingApi.getApiId();
//				ExternalPartnerApi api = this.externalPartnerApiRepo.findOne(apiId);
//				
//				String requestStr = externalOrderTrackingApi.getRequest();
//				
//				Integer retryCount = failed.getRetryCount();
//				if(retryCount > retryFailedApiMaxCount) {
//					logger.info("retriggerFailedApis:: skip:: trackingId {} - retryCount {}", 
//							trackingId, retryCount);
//					continue;
//				}
//				// trigger
//				TriggerParterApiResponse result = this.externalPartnerApiService.manualTriggerApi(
//						api.getApiEndpoint(), api.getJwtToken(), api.getTimeout(), requestStr, api.getTokenKey());
//				String responseStr = result.getResponse();
//				
//				boolean success = false;
//				try {
//					String responseType = api.getResponseType();
//					if("VNPOST".equals(responseType)) {
//						FadoResponseWrapper response = this.gs.fromJson(responseStr, FadoResponseWrapper.class);
//						success = response.getSuccess() != null && response.getSuccess();
//					}
//				} catch(Exception ex) {
//					logger.error("autoTriggerApi:: trackingId {} - error {}", 
//							trackingId, ex.getMessage());
//				}
//				
//				externalOrderTrackingApi.setReTriggerError(result.getError());
//				externalOrderTrackingApi.setReTriggerResponse(responseStr);
//				this.externalOrderTrackingApiRepo.save(externalOrderTrackingApi);
//				
//				failed.setRetryCount(failed.getRetryCount()+1);
//				failed.setSuccess(success);
//				failed.setLatestResponse(responseStr);
//				failed.setUpdated(new Date());
//				this.externalOrderTrackingApiCacheRepo.save(failed);
				
				TriggerParterApiResponse result = this.retriggerFailedApi(failed, retryFailedApiMaxCount);
				responses.add(result);
			}
		}
		return ret;
	}
	
	
	public TriggerParterApiResponse retriggerFailedApi(ExternalOrderTrackingApiCache failed, Integer retryFailedApiMaxCount) {
		Long trackingId = failed.getTrackingId();
		ExternalOrderTrackingApi externalOrderTrackingApi = externalOrderTrackingApiRepo.findOne(trackingId);
		
		Long apiId = externalOrderTrackingApi.getApiId();
		ExternalPartnerApi api = this.externalPartnerApiRepo.findOne(apiId);
		
		String requestStr = externalOrderTrackingApi.getRequest();
		
		Integer retryCount = failed.getRetryCount();
		if(retryCount > retryFailedApiMaxCount) {
			logger.info("retriggerFailedApis:: skip:: trackingId {} - retryCount {}", 
					trackingId, retryCount);
			return null;
		}
		// trigger
		TriggerParterApiResponse result = this.externalPartnerApiService.manualTriggerApi(
				api.getApiEndpoint(), api.getJwtToken(), api.getTimeout(), requestStr, api.getTokenKey());
		String responseStr = result.getResponse();
		
		boolean success = false;
		try {
			String responseType = api.getResponseType();
			if("VNPOST".equals(responseType)) {
				FadoResponseWrapper response = this.gs.fromJson(responseStr, FadoResponseWrapper.class);
				success = response.getSuccess() != null && response.getSuccess();
			}
		} catch(Exception ex) {
			logger.error("autoTriggerApi:: trackingId {} - error {}", 
					trackingId, ex.getMessage());
		}
		
		externalOrderTrackingApi.setReTriggerError(result.getError());
		externalOrderTrackingApi.setReTriggerResponse(responseStr);
		this.externalOrderTrackingApiRepo.save(externalOrderTrackingApi);
		
		failed.setRetryCount(failed.getRetryCount()+1);
		failed.setSuccess(success);
		failed.setLatestResponse(responseStr);
		failed.setUpdated(new Date());
		this.externalOrderTrackingApiCacheRepo.save(failed);
		return result;
	}
	
//	public static void main(String[] args) {
//		try {
//			
//			String endpoint = "https://pns.vnpost.vn/smartlocker/Partner/SML/UpdateHub";
//			String requestBody = "{\"triggerType\":\"UPDATE_HUB\",\"boxCapacity\":{\"MEDIUM_SIZED\":0,\"LARGE_SIZED\":0,\"SMALL_SIZED\":0},\"boxDescription\":{\"MEDIUM_SIZED\":\"50x40x22 cm\",\"LARGE_SIZED\":\"50x40x38 cm\",\"SMALL_SIZED\":\"50x40x12 cm\"},\"positionType\":\"INDOOR\",\"type\":\"HUB_AUTO\",\"lat\":21.0260756,\"lng\":105.8514563,\"active\":false,\"matinh\":\"10\",\"code\":\"HHK-01\",\"name\":\"iLogic SmartBox - VNPost Ä�inh Lá»…\",\"address\":\"06 Ä�inh Lá»…, PhÆ°á»�ng HÃ ng Trá»‘ng, Quáº­n HoÃ n Kiáº¿m, HÃ  Ná»™i\",\"level1\":\"HÃ  Ná»™i\",\"level2\":\"Quáº­n HoÃ n Kiáº¿m\",\"startWorkingHour\":\"00:00\",\"endWorkingHour\":\"23:59\",\"live\":true}";
//			
//			
//			HttpHeaders headers = new HttpHeaders();
////			headers.add("Content-Type", "application/json");
//			headers.setContentType(MediaType.APPLICATION_JSON_UTF8);
//			headers.add("API_KEY", "EEC766D418FB03E745A3C5B28ACEDC3ECCC0CCD90F6E63D9F95AD0305BD38B38");
//			
//			UriComponentsBuilder uriComponentsBuilder = UriComponentsBuilder.fromHttpUrl(endpoint);
//			
//			HttpEntity<String> request = new HttpEntity<String>(requestBody, headers);
//
//			String url = uriComponentsBuilder.build().toUriString();
//			RestTemplate restTemplate = new RestTemplate();
//			
//			Integer timeout = 30;
//			restTemplate.setRequestFactory(new SimpleClientHttpRequestFactory());
//		    SimpleClientHttpRequestFactory rf = (SimpleClientHttpRequestFactory) restTemplate
//		            .getRequestFactory();
//		    timeout = timeout * 1000;
//		    rf.setReadTimeout(timeout);
//		    rf.setConnectTimeout(timeout);
//		    
//			ResponseEntity<String> responseEntity = restTemplate.exchange(
//					url, HttpMethod.POST, request, String.class);
//			
//			String responseStr = responseEntity.getBody();
//			
//			System.out.println(responseStr);
//		} catch (Exception ex) {
//			System.out.println(ex.getMessage());
//		}
//	}
	
	public static void main(String[] args) {
        // Create a RestTemplate instance
        RestTemplate restTemplate = new RestTemplate();

        // Set up headers if needed (e.g., for authorization)
        HttpHeaders headers = new HttpHeaders();
        // headers.set("Authorization", "Bearer YOUR_TOKEN");

        // Create an HttpEntity with the headers
        HttpEntity<String> entity = new HttpEntity<>(headers);

        // The URL to call
        String url = "https://vivaparking.site:444/am/health";

        // Send the GET request and get the response
        ResponseEntity<String> response = restTemplate.exchange(url, org.springframework.http.HttpMethod.GET, entity, String.class);

        // Print the response body
        System.out.println("Response: " + response.getBody());
    }
	
}