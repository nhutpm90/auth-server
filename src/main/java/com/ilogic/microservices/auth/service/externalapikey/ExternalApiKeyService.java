package com.ilogic.microservices.auth.service.externalapikey;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.UUID;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import javax.persistence.criteria.CriteriaBuilder;
import javax.persistence.criteria.CriteriaQuery;
import javax.persistence.criteria.Predicate;
import javax.persistence.criteria.Root;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.RequestParam;

import com.ilogic.microservices.auth.model.Contact;
import com.ilogic.microservices.auth.model.external.ExternalApiKey;
import com.ilogic.microservices.auth.model.external.ExternalPartnerCustomConfig;
import com.ilogic.microservices.auth.repo.externalapikey.ExternalApiKeyRepo;
import com.ilogic.microservices.auth.repo.externalapikey.ExternalPartnerCustomConfigRepo;
import com.ilogic.microservices.auth.service.ContactService;
import com.ilogic.microservices.auth.service.exception.ApiKeyException;
import com.ilogic.microservices.auth.util.AuthConstant;
import com.ilogic.microservices.auth.util.DateUtil;

@Service
public class ExternalApiKeyService {
	// The logger
	private static Logger logger = LoggerFactory.getLogger(ExternalApiKeyService.class);
	
	@PersistenceContext
	private EntityManager em;	
	
	@Autowired
	ExternalApiKeyRepo externalApiKeyRepo;
	
	@Autowired
	ExternalPartnerCustomConfigRepo externalPartnerCustomConfigRepo;

	@Autowired 
	ContactService contactService;
	
	public ExternalApiKey apiKeyInfo(String serviceId, String partnerName) {
		ExternalApiKey apiKeyInfo = this.findByServiceId(serviceId);
		if ((apiKeyInfo.getServiceInfo() != null) 
				&& (partnerName.equals(apiKeyInfo.getServiceInfo().getName()))) {
			return apiKeyInfo;
		}
		return null;
	}

	public Long deleteApiKey(String serviceId, String apiKey) {
		return externalApiKeyRepo.delete(serviceId, apiKey);
	}

	public List<ExternalApiKey> getExternalApiKeyByServiceId(String serviceId) {
		return externalApiKeyRepo.getExternalApiKeyByServiceId(serviceId);
	}

	public ExternalApiKey findByServiceId(String serviceId) {
		return externalApiKeyRepo.findByServiceId(serviceId);
	}
	
	public ExternalApiKey findByApiKey(String apiKey) {
		return externalApiKeyRepo.findByApiKey(apiKey);
	}

	public Long countByServiceId(String serviceId) {
		return externalApiKeyRepo.countByServiceId(serviceId);
	}

	public ExternalApiKey generateApiKey(String serviceId, String serviceName, Integer days,
			String partnerName, String partnerPhone,
			Long boxUsageTimeInHours, 
			Boolean sms, Boolean email, 
			Boolean overtimeCharge, Boolean lockerReport, String reportHour,
			Boolean reminder, Boolean collectAtIlogic,
			String mailGroup,
			String reservationMode, String boxMode, String integrationMode, String apiVersion,
			String ftpServer, String ftpPort, String ftpUsername, String ftpPassword,
			String ftpSource, String ftpDataFormat,
			String pricingSchema,
			Boolean manageStaff) 
			throws ApiKeyException {
		ExternalApiKey externalApiKey = externalApiKeyRepo.findByServiceId(serviceId);
		if (externalApiKey != null) {
			throw new ApiKeyException(AuthConstant.ERR_SERVICEID_IS_EXISTED);
		}	
		externalApiKey = new ExternalApiKey();
		UUID apiKey = UUID.randomUUID();
		externalApiKey.setServiceId(serviceId);
		externalApiKey.setServiceName(serviceName);
		externalApiKey.setApiKey(apiKey.toString());
		externalApiKey.setActive(true);
		externalApiKey.setExpiredDate(DateUtil.addDays(days));
		
		return this.updateServiceInfo(externalApiKey, partnerName, partnerPhone,
				 boxUsageTimeInHours, sms, email, 
				 overtimeCharge, lockerReport, reportHour,
				 reminder, collectAtIlogic,
				 mailGroup,
				 reservationMode, boxMode, integrationMode, apiVersion,
				 ftpServer, ftpPort, ftpUsername, ftpPassword, 
				 ftpSource, ftpDataFormat,
				 pricingSchema,
				 manageStaff, true, false, false, null, null, null, null, null, null,
				 null, null, null, null, null, null, null, null, null, null, null, null,
				 null, null, null, null, null, null, null, null, null, null, null, null, null,
				 null, null, null, null, null, null, null);
	}
	
	public ExternalApiKey activateApiKey(String apiKey, boolean activate) {
		ExternalApiKey externalApiKey = externalApiKeyRepo.findByApiKey(apiKey);
		if(externalApiKey != null) {
			externalApiKey.setActive(activate);
			externalApiKeyRepo.save(externalApiKey); 
		}
		return externalApiKey;
	}
	
	public ExternalApiKey extendApiKey(String apiKey, long days) {
		ExternalApiKey externalApiKey = externalApiKeyRepo.findByApiKey(apiKey);
		if(externalApiKey != null) {
			externalApiKey.setExpiredDate(
					DateUtil.addDays(externalApiKey.getExpiredDate(), days));
			return externalApiKeyRepo.save(externalApiKey); 
		}
		return externalApiKey;
	}
	
	public ExternalApiKey updateServiceInfo(ExternalApiKey apiKey, 
			String partnerName, String partnerPhone,
			Long boxUsageTimeInHours, 
			Boolean sms, Boolean email, 
			Boolean overtimeCharge, Boolean lockerReport, String reportHour,
			Boolean reminder, Boolean collectAtIlogic,
			String mailGroup,
			String reservationMode, String boxMode, String integrationMode, String apiVersion,
			String ftpServer, String ftpPort, String ftpUsername, String ftpPassword,
			String ftpSource, String ftpDataFormat,
			String pricingSchema,
			Boolean manageStaff, Boolean pickupSignature, 
			Boolean createOrder, Boolean uploadOrder,
			List<String> hubCodes, List<String> createOrderAccounts,
			List<String> autoHubCodes,
			Boolean useCustomConfig, Boolean autoGenerateWaybill,
			Boolean saasService, Boolean dropOffService, Boolean returnService,
			String waybillPrefix, String orderMode,
			Boolean autoCleanBox, Integer waitingTime, Boolean showOtp,
			Boolean reportRole, Boolean boxRole, Boolean boxBookingRole, Boolean staffRole, Boolean staffRolePermission,
			Boolean monitorBoxRole, Boolean sameSenderAndReceiver, Boolean overdueChecking, Boolean collectOverduePartial,
			List<String> roles, List<String> goodsCategories,
			Boolean fromReservedDate, Boolean fromDropOffDate, Boolean fixedOverdueTime, Long overdueWaitingTime,
			Boolean usingCharge, Boolean showCustomerInfo, String signatureFolder,
			Boolean connectPartnerHub, List<String> ownHubProfiles, List<String> partnerHubProfiles,
			String extraParams, Boolean overdueFastCheck, List<String> instantOrderHubCodes, Integer instantOrderLimit) {
		Contact ctc = contactService.saveContact(partnerName, partnerPhone);
		ctc.setEmail(mailGroup);
		apiKey.setServiceInfo(ctc);
		if (boxUsageTimeInHours != null) {
			apiKey.setBoxUsageTimeInHours(boxUsageTimeInHours);
		}
		if (sms != null) {
			apiKey.setSms(sms);
		}
		if (email != null) {
			apiKey.setEmail(email);
		}
		if (overtimeCharge != null) {
			apiKey.setOvertimeCharge(overtimeCharge);
		}
		if (lockerReport != null) {
			apiKey.setLockerReport(lockerReport);
		}
		apiKey.setReportHour(reportHour);
		if (reminder != null) {
			apiKey.setReminder(reminder);
		}
		if (collectAtIlogic != null) {
			apiKey.setCollectAtIlogic(collectAtIlogic);
		}
		apiKey.setPricingSchema(pricingSchema);		
		apiKey.setReservationMode(reservationMode);
		apiKey.setBoxMode(boxMode);
		apiKey.setIntegrationMode(integrationMode);
		apiKey.setApiVersion(apiVersion);
		if (!StringUtils.isEmpty(ftpServer)) {
			apiKey.setFtpServer(ftpServer);
		}
		if (!StringUtils.isEmpty(ftpPort)) {
			apiKey.setFtpPort(ftpPort);
		}
		if (!StringUtils.isEmpty(ftpUsername)) {
			apiKey.setFtpUsername(ftpUsername);
		}
		if (!StringUtils.isEmpty(ftpPassword)) {			
			apiKey.setFtpPassword(ftpPassword);
		}
		apiKey.setFtpSource(ftpSource);
		apiKey.setFtpDataFormat(ftpDataFormat);
		
		if (manageStaff != null) {
			apiKey.setManageStaff(manageStaff);
		}
		if(pickupSignature != null) {
			apiKey.setPickupSignature(pickupSignature);
		}
		if(createOrder != null) {
			apiKey.setCreateOrder(createOrder);
		}
		if(uploadOrder != null) {
			apiKey.setUploadOrder(uploadOrder);
		}
		if(hubCodes != null) {
			apiKey.setHubCodes(hubCodes);
		}
		if(createOrderAccounts != null) {
			apiKey.setCreateOrderAccounts(createOrderAccounts);
		}
		if(autoHubCodes != null) {
			apiKey.setAutoHubCodes(autoHubCodes);
		}
		if(useCustomConfig != null) {
			apiKey.setUseCustomConfig(useCustomConfig);
		}
		if(autoGenerateWaybill != null) {
			apiKey.setAutoGenerateWaybill(autoGenerateWaybill);
		}
		if(saasService != null) {
			apiKey.setSaasService(saasService);
		}
		if(dropOffService != null) {
			apiKey.setDropOffService(dropOffService);
		}
		if(returnService != null) {
			apiKey.setReturnService(returnService);
		}
		if(waybillPrefix != null) {
			apiKey.setWaybillPrefix(waybillPrefix);
		}
		apiKey.setOrderMode(orderMode);
		apiKey.setAutoCleanBox(autoCleanBox);
		apiKey.setWaitingTime(waitingTime);
		apiKey.setShowOtp(showOtp);
		
		apiKey.setReportRole(reportRole);
		apiKey.setBoxRole(boxRole);
		apiKey.setBoxBookingRole(boxBookingRole);
		apiKey.setStaffRole(staffRole);
		apiKey.setStaffRolePermission(staffRolePermission);
		
		apiKey.setMonitorBoxRole(monitorBoxRole);
		apiKey.setSameSenderAndReceiver(sameSenderAndReceiver);
		apiKey.setOverdueChecking(overdueChecking);
		apiKey.setCollectOverduePartial(collectOverduePartial);
		
		if(roles != null) {
			apiKey.setRoles(roles);
		}
		
		if(goodsCategories != null) {
			apiKey.setGoodsCategories(goodsCategories);
		}
		
		apiKey.setFromReservedDate(fromReservedDate);
		apiKey.setFromDropOffDate(fromDropOffDate);
		apiKey.setFixedOverdueTime(fixedOverdueTime);
		apiKey.setOverdueWaitingTime(overdueWaitingTime);
		
		if(usingCharge != null) {
			apiKey.setUsingCharge(usingCharge);
		}
		
		if(showCustomerInfo != null) {
			apiKey.setShowCustomerInfo(showCustomerInfo);
		}
		
		apiKey.setSignatureFolder(signatureFolder);
		
		if(connectPartnerHub != null) {
			apiKey.setConnectPartnerHub(connectPartnerHub);
		}
		if(ownHubProfiles != null) {
			apiKey.setOwnHubProfiles(ownHubProfiles);
		}
		if(partnerHubProfiles != null) {
			apiKey.setPartnerHubProfiles(partnerHubProfiles);
		}
		if(extraParams != null) {
			apiKey.setExtraParams(extraParams);
		}
		if(overdueFastCheck !=null) {
			apiKey.setOverdueFastCheck(overdueFastCheck);
		}
		if(instantOrderHubCodes != null) {
			apiKey.setInstantOrderHubCodes(instantOrderHubCodes);
		}
//		if(instantOrderLimit != null) {
//			apiKey.setInstantOrderLimit(instantOrderLimit);
//		}
		return externalApiKeyRepo.save(apiKey); 
	}
	
	public boolean isExpiredApiKey(ExternalApiKey apiKey) {
		Date currentDate = new Date();
		return currentDate.after(apiKey.getExpiredDate());
	}
	
	public boolean checkActiveAndExpiredApiKey(ExternalApiKey apiKey) {
		return apiKey.isActive() && !isExpiredApiKey(apiKey);
	}
	
	public ExternalApiKey checkExternalApiKey(ExternalApiKey apiKey) throws ApiKeyException {
		//1. Check existed of ApiKey
		if(apiKey != null) {
			//2. Check active and expired api key
			if(!checkActiveAndExpiredApiKey(apiKey)) {
				throw new ApiKeyException(AuthConstant.ERR_APIKEY_IS_EXPIRED);
			}
		} else {
			throw new ApiKeyException(AuthConstant.ERR_APIKEY_NOT_FOUND);
		}
		return apiKey;
	}
	
	public ExternalApiKey checkExternalApiKey(String apiKey) throws ApiKeyException {
		ExternalApiKey exApiKey = externalApiKeyRepo.findByApiKey(apiKey);
		return this.checkExternalApiKey(exApiKey);
	}
	
	public boolean sameServiceId(ExternalApiKey keyInfo, String serviceId) {
		return (keyInfo != null) && (keyInfo.getServiceId() != null) && keyInfo.getServiceId().equals(serviceId);
	}
	
	public boolean sameServiceId(String apiKey, String serviceId) {
		ExternalApiKey keyInfo = externalApiKeyRepo.findByApiKey(apiKey);
		return (keyInfo != null) && (keyInfo.getServiceId() != null) && keyInfo.getServiceId().equals(serviceId);
	}
	
	public List<ExternalApiKey> filterApiKey(String keyword, int page, int size) {
		logger.info("filterApiKey: keyword {} - page {} - size {}", keyword, page, size);
		
		final CriteriaBuilder cb = em.getCriteriaBuilder();
		final CriteriaQuery<ExternalApiKey> query = cb.createQuery(ExternalApiKey.class);
		final Root<ExternalApiKey> root = query.from(ExternalApiKey.class);		

		List<Predicate> conditions = new ArrayList<Predicate>();
		if (!StringUtils.isEmpty(keyword)) {
			String cKeyword = "%" + keyword.trim() + "%";
			conditions.add(
				cb.or(
					cb.like(root.get("apiKey"), cKeyword),
					cb.like(root.get("serviceId"), cKeyword),
					cb.like(root.get("serviceName"), cKeyword)));
		}
		
		query.where(cb.and(conditions.toArray(new Predicate[0]))).orderBy(cb.desc(root.get("serviceId")));
		if (page >= 0 && size > 0) {
			return em.createQuery(query)
					.setFirstResult((page) * size).setMaxResults(size)
					.getResultList();
		} else {
			return em.createQuery(query).getResultList();
		}
	}
	
	public Long getBoxUsageTimeMinutes(String serviceId){
		ExternalApiKey apiKey = this.findByServiceId(serviceId);
		if (apiKey == null) {
			return null;
		}
		return apiKey.getBoxUsageTimeInHours() * 60;
	}	
	
	public static String getBearerApiKey(String token) {
		String ret = "";
		String[] split = token.split(" ");
		if(split != null && split.length == 2) {
			ret = split[1];
		}
		return ret;
	}
	
	public List<ExternalPartnerCustomConfig> getParterCustomConfigs(String serviceId) {
		ExternalApiKey externalApiKey = this.externalApiKeyRepo.findByServiceId(serviceId);
		return externalApiKey.getCustomConfigs();
	}
	
	public Boolean addOrUpdateParterCustomConfig(String serviceId, ExternalPartnerCustomConfig customConfig) {
		ExternalApiKey externalApiKey = this.externalApiKeyRepo.findByServiceId(serviceId);
		List<ExternalPartnerCustomConfig> customConfigs = externalApiKey.getCustomConfigs();
		Long id = customConfig.getId();
		if(id != null) {
			for(ExternalPartnerCustomConfig config: customConfigs) {
				if(config.getId().longValue() == id.longValue()) {
					config.setJsonConfig(customConfig.getJsonConfig());
				}
			}
		} else {
			customConfig.setExternalApiKey(externalApiKey);
			customConfigs.add(customConfig);
		}
		this.externalApiKeyRepo.save(externalApiKey);
		return true;
	}
}
