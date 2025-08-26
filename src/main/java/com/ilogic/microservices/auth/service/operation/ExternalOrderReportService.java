package com.ilogic.microservices.auth.service.operation;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import com.ilogic.microservices.auth.model.app.AppInfo;
import com.ilogic.microservices.auth.model.external.ExternalApiKey;
import com.ilogic.microservices.auth.model.external.ExternalEventRule;
import com.ilogic.microservices.auth.model.operation.OrderReport;
import com.ilogic.microservices.auth.model.order.OrderBooking;
import com.ilogic.microservices.auth.model.wrapper.BaseBookingWrapper;
import com.ilogic.microservices.auth.repo.app.AppInfoRepo;
import com.ilogic.microservices.auth.repo.externalapikey.ExternalApiKeyRepo;
import com.ilogic.microservices.auth.repo.operation.OrderReportRepo;
import com.ilogic.microservices.auth.service.BoxTokenService;
import com.ilogic.microservices.auth.service.OrderBookingService;
import com.ilogic.microservices.auth.service.external.ExternalEventRuleService;
import com.ilogic.microservices.auth.util.AuthConstant;
import com.ilogic.microservices.auth.util.DateUtil;
import com.ilogic.microservices.auth.util.RestUtil;
import com.ilogic.microservices.model.email.EmailType;
import com.ilogic.microservices.model.order.OrderType;
import com.ilogic.microservices.model.order.wrapper.BaseOrderReportWrapper;
import com.ilogic.microservices.model.order.wrapper.BaseOrderWrapper;

@Service
public class ExternalOrderReportService {
	private static Logger logger = LoggerFactory.getLogger(ExternalOrderReportService.class);

	@Value("${website.domain}")
	private String websiteDomain;
	
	@Value("${language}")
	private String language;
	
	@Autowired
	ExternalEventRuleService eventRuleService;	
	
	@Autowired
	ExternalApiKeyRepo apiKeyRepo;
	
	@Autowired
	OrderBookingService orderService;
	
	@Autowired
	BoxTokenService tokenService;
	
	@Autowired
	OrderReportRepo reportRepo;
	
	@Autowired
	private AppInfoRepo appInfoRepo;
	
	@Autowired
	RestUtil restUtil;
	
	public void overdue() {
		logger.info("overdue::");
		// Active external service 
		List<ExternalApiKey> apiKeyList = apiKeyRepo.findActive();
		Map<String, ExternalApiKey> serviceInfo = new HashMap<String, ExternalApiKey>();
		for (ExternalApiKey apiKey : apiKeyList) {
			Boolean overdueChecking = apiKey.getOverdueChecking();
			if(overdueChecking == null || !overdueChecking) {
				serviceInfo.put(apiKey.getServiceId(), apiKey);
			}
		}
		
		List<String> serviceIds = new ArrayList<String>(serviceInfo.keySet());
		logger.info("overdue:: serviceIds {}", serviceIds);
		
		// Waiting for collect orders & sorted by service Id
		List<OrderBooking> ordList = orderService.waitingForCollect(serviceIds);
		logger.info("overdue:: ordList {}", ordList.size());
		
//		List<BaseBookingWrapper> wrpList = ordList.stream()
//				.map(o -> { 
//					OrderReport rpt = reportRepo.findByOrderCode(o.getOrderCode());					
//					return new BaseBookingWrapper(o.getDropOffHubCode(), o.getOrderCode(), o.getOrderStatus(), o.getPartnerWaybill(), 
//						rpt.getPutDropoffBoxTime(), rpt.getCollectDropoffBoxTime(), o.getCreatedBy(),
//						o.getDropOffInfo());
//				}).collect(Collectors.toList());
//		Collections.sort(wrpList);
		
		List<BaseBookingWrapper> wrpList = new ArrayList<>();
		for(OrderBooking o : ordList) {
			try {
				ExternalApiKey apiInfo = serviceInfo.get(o.getCreatedBy());
				
				Boolean overdueFastCheck = apiInfo.getOverdueFastCheck();
				if(overdueFastCheck != null && overdueFastCheck) {
					Date updated = o.getUpdated();
					Long maxBoxHours = apiInfo.getBoxUsageTimeInHours();
					
					Date overdueDate = DateUtil.addHours(new Date(updated.getTime()), maxBoxHours);
					long now = System.currentTimeMillis();
					logger.info("overdue:: fast-check - order {} - updated {} - maxBoxHours {} - overdueDate {} - overdueTime {} - currentDate {} - currentTime {} - overdue {}", 
							o.getOrderCode(), updated, maxBoxHours, overdueDate, overdueDate.getTime(), new Date(now), now, !(now < overdueDate.getTime()));
					if(now < overdueDate.getTime()) {
						logger.info("overdue:: fast-check - order {} - skip overdue..", o.getOrderCode());
						continue;
					}
				}
				
				OrderReport rpt = reportRepo.findByOrderCode(o.getOrderCode());					
				BaseBookingWrapper item = new BaseBookingWrapper(o.getDropOffHubCode(), o.getOrderCode(), o.getOrderStatus(), o.getPartnerWaybill(), 
						rpt.getPutDropoffBoxTime(), rpt.getCollectDropoffBoxTime(), o.getCreatedBy(),
						o.getDropOffInfo());
				wrpList.add(item);
			} catch(Exception ex) {
				logger.info("overdue:: ex {} - orderCode {}", ex.getMessage(), o.getOrderCode());
			}
		}

		logger.info("overdue:: ordList {} - wrpList {}", ordList.size(), wrpList.size());

		String currentServiceId = "";
		ExternalApiKey apiInfo = null;
		for (BaseBookingWrapper w : wrpList) {
			if (StringUtils.isEmpty(currentServiceId)
					|| (!currentServiceId.equals(w.getServiceId()))) {
				// Next service
				currentServiceId = w.getServiceId();
				apiInfo = serviceInfo.get(currentServiceId);	
			}	
			// Overdue parcel			
			Long maxBoxHours = apiInfo.getBoxUsageTimeInHours();
			int maxDays = DateUtil.getBoxUsageTimeInDays(maxBoxHours);
			logger.info("overdue:: Service {}: Order {} used hours {} used days {} - box usage time {} - box usage days {}",
					currentServiceId, w.getOrderCode(), 
					w.getUsedHours(), w.getUsedDays(),
					maxBoxHours, maxDays);
			if ((w.getUsedHours() != null) && (w.getUsedHours() >= maxBoxHours)){
				logger.info("overdue:: Service {}: Overdue order {}", currentServiceId, w.getOrderCode());
				orderService.overdueParcel(w.getOrderCode());
			} 
		}
	}
	
	/**
	 * Send report & reminders
	 */
	public void shipmentInDropoffLocker() {
		logger.info("shipmentInDropoffLocker::");
		// Active external service 
		List<ExternalApiKey> apiKeyList = apiKeyRepo.findActive();
		Map<String, ExternalApiKey> serviceInfo = new HashMap<String, ExternalApiKey>();
		for (ExternalApiKey apiKey : apiKeyList) {
			serviceInfo.put(apiKey.getServiceId(), apiKey);
		}
		
		List<String> serviceIdsTemp = new ArrayList<String>(serviceInfo.keySet());
		logger.info("shipmentInDropoffLocker:: serviceIdsTemp {}", serviceIdsTemp);
		
		List<String> serviceIds = new ArrayList<>();
		Date currentTime = new Date();
		for(String serviceId: serviceIdsTemp) {
			ExternalApiKey externalApiKey = serviceInfo.get(serviceId);
			Boolean overdueFastCheck = externalApiKey.getOverdueFastCheck();
			if(overdueFastCheck != null && overdueFastCheck) {
				List<ExternalEventRule> evtRules = eventRuleService.getActiveEventRules(serviceId);
				for(ExternalEventRule evtRule : evtRules) {
					String triggerHour = evtRule.getTriggerHour();
					boolean triggered = DateUtil.sameHour(currentTime, triggerHour);
					logger.info("shipmentInDropoffLocker:: triggered {} - serviceId {} - currentTime {} - triggerHour {}",
							triggered, serviceId, currentTime, triggerHour);
					if(triggered) {
						serviceIds.add(serviceId);
						break;
					}
				}
			} else {
				serviceIds.add(serviceId);
			}
		}
		
		logger.info("shipmentInDropoffLocker:: serviceIds {}", serviceIds);
		
		if(serviceIds.isEmpty()) {
			logger.info("shipmentInDropoffLocker:: serviceIds is empty");
			return;
		}
		
		// Waiting for collect orders & sorted by service Id
		List<OrderBooking> ordList = orderService.waitingForCollect(
				new ArrayList<String>(serviceIds));
		logger.info("shipmentInDropoffLocker:: ordList {}", ordList.size());
		
		if(ordList.isEmpty()) {
			return;
		}
		
//		List<BaseBookingWrapper> wrpList = ordList.stream()
//				.map(o -> { 
//					OrderReport rpt = reportRepo.findByOrderCode(o.getOrderCode());					
//					return new BaseBookingWrapper(o.getDropOffHubCode(), o.getOrderCode(), o.getOrderStatus(), o.getPartnerWaybill(), 
//						rpt.getPutDropoffBoxTime(), rpt.getCollectDropoffBoxTime(), o.getCreatedBy(),
//						o.getDropOffInfo());
//				}).collect(Collectors.toList());
//		Collections.sort(wrpList);
		
		List<BaseBookingWrapper> wrpList = new ArrayList<>();
		for(OrderBooking o : ordList) {
			try {
//				ExternalApiKey apiInfo = serviceInfo.get(o.getCreatedBy());
//				
//				Boolean overdueFastCheck = apiInfo.getOverdueFastCheck();
//				if(overdueFastCheck != null && overdueFastCheck) {
//					Date updated = o.getUpdated();
//					Long maxBoxHours = apiInfo.getBoxUsageTimeInHours();
//					
//					Date overdueDate = DateUtil.addHours(new Date(updated.getTime()), maxBoxHours);
//					long now = System.currentTimeMillis();
//					logger.info("shipmentInDropoffLocker:: fast-check - order {} - updated {} - maxBoxHours {} - overdueDate {} - overdueTime {} - currentDate {} - currentTime {} - overdue {}", 
//							o.getOrderCode(), updated, maxBoxHours, overdueDate, overdueDate.getTime(), new Date(now), now, !(now < overdueDate.getTime()));
//					if(now < overdueDate.getTime()) {
//						logger.info("shipmentInDropoffLocker:: fast-check - order {} - skip overdue..", o.getOrderCode());
//						continue;
//					}
//				}
				
				OrderReport rpt = reportRepo.findByOrderCode(o.getOrderCode());					
				BaseBookingWrapper item = new BaseBookingWrapper(o.getDropOffHubCode(), o.getOrderCode(), o.getOrderStatus(), o.getPartnerWaybill(), 
					rpt.getPutDropoffBoxTime(), rpt.getCollectDropoffBoxTime(), o.getCreatedBy(),
					o.getDropOffInfo());
				wrpList.add(item);
			} catch(Exception ex) {
				logger.info("shipmentInDropoffLocker:: ex {} - orderCode {}", ex.getMessage(), o.getOrderCode());
			}
		}
		
		logger.info("shipmentInDropoffLocker:: ordList {} - wrpList {}", ordList.size(), wrpList.size());
		
		// Send email
		List<BaseOrderWrapper> rptList = new ArrayList<BaseOrderWrapper>();
		String currentServiceId = "";
		ExternalApiKey apiInfo = null;
		
		List<String> spamEmails = null;
		try {
			AppInfo info = appInfoRepo.findByAppName("SYSTEM");
			spamEmails = info.getSpamEmail();
		} catch(Exception ex) {
			logger.error("shipmentInDropoffLocker:: error {}", ex.getMessage());
		}
		
		if(spamEmails == null) {
			spamEmails = new ArrayList<>();
		}
		
		for (BaseBookingWrapper w : wrpList) {
			if (StringUtils.isEmpty(currentServiceId)
					|| (!currentServiceId.equals(w.getServiceId()))) {
				// Next service
				currentServiceId = w.getServiceId();
				apiInfo = serviceInfo.get(currentServiceId);	
			}	
			// Overdue parcel			
			Long maxBoxHours = apiInfo.getBoxUsageTimeInHours();
			int maxDays = DateUtil.getBoxUsageTimeInDays(maxBoxHours);
			logger.info("shipmentInDropoffLocker:: Service {} - Order {} used hours {} used days {} - box usage time {} - box usage days {}",
					currentServiceId, w.getOrderCode(), 
					w.getUsedHours(), w.getUsedDays(),
					maxBoxHours, maxDays);
			if ((w.getUsedHours() != null)
					&& (w.getUsedHours() <= maxBoxHours) // Not yet overdue
					&& apiInfo.isReminder()){				
				ExternalEventRule evtRule = eventRuleService.getActiveEventRule(currentServiceId, w.getUsedDays());
				boolean triggered = (evtRule != null) ? DateUtil.sameHour(new Date(), evtRule.getTriggerHour()) : false;
				logger.info("shipmentInDropoffLocker:: Trigger {} reminder of service {} - now {} - triggerTime {}" , 
						triggered, currentServiceId, new Date(), (evtRule != null ? evtRule.getTriggerHour() : ""));
				if (triggered) {
					logger.info("shipmentInDropoffLocker:: Send Reminder {} ....", currentServiceId);
//					Date maxDate = w.getLatestDateTime(maxDays);
//					String latestDate = DateUtil.formatDateTime(language, maxDate);
					Date maxDate = w.getLatestDate(maxDays);
					String latestDate = DateUtil.formatDate(language, maxDate);
					
//					logger.info("shipmentInDropoffLocker:: {} - maxDays {} - putBoxDate {} - maxDate {} - latestDate {}", 
//							w.getOrderCode(), maxDays, w.getPutBoxDateWithTime(), maxDate, latestDate);
					
//					String latestDate = DateUtil.formatShortenDate(language, maxDate);
					String smsTemplate = evtRule.getSmsContent();
					String emailTemplate = evtRule.getEmailTemplate();
					String zaloTemplate = evtRule.getZaloTemplate();
					
					boolean isSms = !StringUtils.isEmpty(smsTemplate);
					boolean isEmail = !StringUtils.isEmpty(emailTemplate);
					boolean isZalo = !StringUtils.isEmpty(zaloTemplate);
					
					String serviceName = (apiInfo != null) ? apiInfo.getServiceName() : "";
					// exclude emails begin
					try {
						String toEmail = w.getContact().getEmail();
						if(toEmail != null && !toEmail.isEmpty()) {
							if(spamEmails.contains(toEmail)) {
								isEmail = false;
							}
						}
						logger.info("DEBUG::shipmentInDropoffLocker::skip spam email:: {} - result {}", toEmail, isEmail);
					} catch(Exception ex) {
						logger.error("DEBUG::shipmentInDropoffLocker::skip spam email:: err {}", ex.getMessage());
					}
					// exclude emails end
					logger.info("shipmentInDropoffLocker:: Service {}: Order {} - #Used box days {} - isSms {} - isEmail {}", 
							currentServiceId, w.getOrderCode(), w.getUsedDays(), isSms, isEmail);
					if (isSms || isEmail || isZalo) {
						tokenService.sendReminder(
								currentServiceId,
								w.getHubCode(), w.getOrderCode() , w.getWaybillNo(), 
								latestDate, 
								w.getContact().getName(), w.getContact().getPhoneNumber(), 
								w.getContact().getEmail(),
								isSms, smsTemplate, 
								isEmail, emailTemplate, isZalo, zaloTemplate, serviceName);
					}
				}
			}
			
			if (currentServiceId.equals(w.getServiceId())) {
				rptList.add(w);
			} else {
				// Send report of previous service
				this.sendReport(currentServiceId, apiInfo, rptList);
				// Next service
				rptList.clear();
				rptList.add(w);
			}
		}
		this.sendReport(currentServiceId, apiInfo, rptList);
	}
	
	private void sendReport(String serviceId, 
			ExternalApiKey apiInfo, List<BaseOrderWrapper> rptList){
		if (apiInfo.isLockerReport() 
				&& (rptList.size() > 0)
				&& (apiInfo.getReportHour() != null)
				&& DateUtil.sameHour(new Date(), apiInfo.getReportHour())) {
			logger.info("Send Partner Report {}....", serviceId);
			String mailGroup = apiInfo.getServiceInfo() != null ? 
					apiInfo.getServiceInfo().getEmail() : "";
			// Send email 
			this.sendReport(EmailType.WAITING_FOR_COLLECT_REPORT, serviceId, 
					mailGroup, rptList);
		}		
	}
	
	private void sendReport(EmailType emailType, String serviceId, String mailGroup, List<BaseOrderWrapper> rptList){		
		if (StringUtils.isEmpty(mailGroup)){
			return;
		}
		logger.info("sendReport: Service Id {} - mail group {} - #orders {}",
				serviceId, mailGroup, rptList.size());
		BaseOrderReportWrapper rpt = new BaseOrderReportWrapper(
				emailType, mailGroup,
				rptList,
				this.websiteDomain);
		restUtil.sendOrderReportEmail(serviceId, rpt);
	}
}
