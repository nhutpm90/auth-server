package com.ilogic.microservices.auth.util;

import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponents;
import org.springframework.web.util.UriComponentsBuilder;

import com.google.gson.Gson;
import com.ilogic.microservices.Constant;
import com.ilogic.microservices.ResponseWrapper;
import com.ilogic.microservices.auth.model.Account;
import com.ilogic.microservices.auth.model.Box;
import com.ilogic.microservices.auth.model.Hub;
import com.ilogic.microservices.auth.model.HubType;
import com.ilogic.microservices.auth.model.bag.Bag;
import com.ilogic.microservices.auth.model.external.ExternalApiKey;
import com.ilogic.microservices.auth.model.external.wrapper.ExternalPaymentDetailWrapper;
import com.ilogic.microservices.auth.model.order.MileInfo;
import com.ilogic.microservices.auth.model.order.OrderBooking;
import com.ilogic.microservices.auth.model.payment.PaymentType;
import com.ilogic.microservices.auth.model.report.PaymentDetailReport;
import com.ilogic.microservices.auth.model.wrapper.BranchNameZaloSmsRequest;
import com.ilogic.microservices.auth.model.wrapper.GhtkResponseWrapper;
import com.ilogic.microservices.auth.model.wrapper.SpeedLinkResponseWrapper;
import com.ilogic.microservices.auth.model.wrapper.VietstarOrderResponseWrapper;
import com.ilogic.microservices.auth.repo.externalapikey.ExternalApiKeyRepo;
import com.ilogic.microservices.auth.repo.order.OrderBookingRepo;
import com.ilogic.microservices.locale.service.LocaleMessageService;
import com.ilogic.microservices.model.email.EmailType;
import com.ilogic.microservices.model.fcm.FcmPrefix;
import com.ilogic.microservices.model.ftp.FtpRequest;
import com.ilogic.microservices.model.order.OrderStatus;
import com.ilogic.microservices.model.order.OrderType;
import com.ilogic.microservices.model.order.wrapper.BaseOrderReportWrapper;
import com.ilogic.microservices.model.trans.wrapper.PaymentOrderWrapper;
import com.ilogic.microservices.model.trans.wrapper.TransactionWrapper;
import com.netflix.appinfo.InstanceInfo;
import com.netflix.discovery.EurekaClient;
import com.netflix.discovery.shared.Application;

/**
 * REST API utility
 *
 */

public class RestUtil {
	// The logger
	private static Logger logger = LoggerFactory.getLogger(RestUtil.class);

	protected final String APP_SSE = "sse";
	protected final String APP_NOTIFICATION = "notification";
	protected final String APP_TASK = "task";
	protected final String APP_PAYMENT = "payment-gateway";
	protected final String APP_TRACKING = "logistics-tracking";
	protected final String APP_CS_TICKET = "service-ticket";
	protected final String APP_FTP_CLIENT = "ftp-client";
	
	@Value("${language}")
	private String language;
	
	@Value("${hotline}")
	private String iLogicHotLine;

	@Autowired
	LocaleMessageService msgService;

	@Autowired
	protected RestTemplate restTemplate;

	@Autowired
	private EurekaClient eurekaClient;
	
	@Autowired
	OrderBookingRepo orderBookingRepo;
	
	@Autowired
	ExternalApiKeyRepo externalApiKeyRepo;
	
	@Autowired
	private Gson gson;
	
	@Value("${website.domain}")
	private String websiteDomain;	
	
	public Long generateManualTransaction(){
		String uri = getURI(APP_PAYMENT);
		if (uri != null) {
			try {
				HttpHeaders headers = new HttpHeaders();
				headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);

				MultiValueMap<String, String> map = new LinkedMultiValueMap<String, String>();
				HttpEntity<MultiValueMap<String, String>> request = 
						new HttpEntity<MultiValueMap<String, String>>(map, headers);

				String url = uri + "/manual-transaction";
				logger.info("APP_PAYMENT - Manual transaction - url {}", url);
				ResponseEntity<ResponseWrapper> response = restTemplate.postForEntity(url, request,
						ResponseWrapper.class);
				Object data = response.getBody().getData();
				logger.info("Result {} - Data {}", 
						response.getBody().isSuccess(), data);
				if (data != null) {
					TransactionWrapper wrp = this.gson.fromJson(this.gson.toJson(data), 
							TransactionWrapper.class);
					//logger.info("Transaction ID {}", wrp.getTransId());
					return wrp.getTransId();
				}
				return new Long(0);
			} catch (Exception ex) {
				logger.error("Failed to generate manual transaction", ex);
			}
		}
		return null;
	}
	
	public PaymentOrderWrapper getPaymentStatus(Long id) {
		PaymentOrderWrapper ret = null;
		String uri = getURI(APP_PAYMENT);
		if (uri != null) {
			try {
				HttpHeaders headers = new HttpHeaders();
				headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);

				MultiValueMap<String, String> map = new LinkedMultiValueMap<String, String>();
				HttpEntity<MultiValueMap<String, String>> request = 
						new HttpEntity<MultiValueMap<String, String>>(map, headers);

				String url = uri + "/payment/status/" + id;
				ResponseEntity<ResponseWrapper> response = restTemplate.postForEntity(url, request,
						ResponseWrapper.class);
				Object data = response.getBody().getData();
				logger.info("APP_PAYMENT - url {} - getPaymentStatus {} - Data {}", 
						url, response.getBody().isSuccess(), data);
				if (data != null) {
					ret = this.gson.fromJson(this.gson.toJson(data), PaymentOrderWrapper.class);
				}
			} catch (Exception ex) {
				logger.error("getPaymentStatus:: error {}", ex.getMessage());
			}
		}
		return ret;
	}
	
	public PaymentOrderWrapper getPaymentDetail(Long id) {
		PaymentOrderWrapper ret = null;
		String uri = getURI(APP_PAYMENT);
		if (uri != null) {
			try {
				HttpHeaders headers = new HttpHeaders();
				headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);

				String url = uri + "/payment-orders/" + id;
				logger.info("APP_PAYMENT - url {} - getPaymentDetail {} - url {}", url);
				
				ResponseEntity<ResponseWrapper> response = restTemplate.getForEntity(url, ResponseWrapper.class);
				Object data = response.getBody().getData();
				if (data != null) {
					String dataJson = this.gson.toJson(data);
					ret = this.gson.fromJson(dataJson, PaymentOrderWrapper.class);
					logger.info("APP_PAYMENT - url {} - getPaymentDetail {}", 
							url, response.getBody().isSuccess());
				}
			} catch (Exception ex) {
				logger.error("getPaymentDetail:: error {}", ex.getMessage());
			}
		}
		return ret;
	}
	
	public ExternalPaymentDetailWrapper getPaymentDetailNew(Long id) {
		ExternalPaymentDetailWrapper ret = null;
		String uri = getURI(APP_PAYMENT);
		if (uri != null) {
			try {
				HttpHeaders headers = new HttpHeaders();
				headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);

				String url = uri + "/payment-orders/" + id;
				logger.info("APP_PAYMENT - url {} - getPaymentDetailNew {} - url {}", url);
				
				ResponseEntity<ResponseWrapper> response = restTemplate.getForEntity(url, ResponseWrapper.class);
				Object data = response.getBody().getData();
				if (data != null) {
					String dataJson = this.gson.toJson(data);
					ret = this.gson.fromJson(dataJson, ExternalPaymentDetailWrapper.class);
					logger.info("APP_PAYMENT - url {} - getPaymentDetailNew {}", 
							url, response.getBody().isSuccess());
				}
			} catch (Exception ex) {
				logger.error("getPaymentDetailNew:: error {}", ex.getMessage());
			}
		}
		return ret;
	}
	
	public PaymentDetailReport getPaymentType(List<Long> transactionList) {
		PaymentDetailReport ret = new PaymentDetailReport();
		for(Long transId : transactionList) {
			try {
//				String temp = this.getPaymentType(transId);
				PaymentOrderWrapper temp = this.getPaymentType(transId);
				if(temp != null) {
					ret.setTransId(transId);
					ret.setPaymentType(temp.getPaymentProvider());
					ret.setCodAmount(Long.parseLong(temp.getAmount()));
					ret.setPaymentStatus(temp.getPaymentStatus());
					break;
				}
			} catch(Exception ex) {
				logger.error("getPaymentType:: error {}", ex.getMessage());
			}
		}
		return ret;
	}
	
	public PaymentOrderWrapper getPaymentType(Long id) {
		PaymentOrderWrapper ret = null;
		PaymentOrderWrapper paymentDetail = this.getPaymentDetail(id);
		if(paymentDetail != null && paymentDetail.getPaymentProvider() != null 
				&& !"LOCAL".equals(paymentDetail.getPaymentProvider())) {
//			ret = paymentDetail.getPaymentProvider();
			ret = paymentDetail;
		}
		return ret;
	}
			
	public Long refundTransaction(Long transId, String amount, String orderInfo) {
		Long refundTransId = null;
		String uri = getURI(APP_PAYMENT);
		if (uri != null) {
			try {
				HttpHeaders headers = new HttpHeaders();

				MultiValueMap<String, String> map = new LinkedMultiValueMap<String, String>();
				HttpEntity<MultiValueMap<String, String>> request = 
						new HttpEntity<MultiValueMap<String, String>>(map, headers);

				String url = uri + "/refund-transaction";
				UriComponents builder = UriComponentsBuilder.fromHttpUrl(url)
		                .queryParam("id", transId)
                        .queryParam("amount", amount)
                        .queryParam("orderInfo", orderInfo).build();
				
				logger.info("refundTransaction:: url {} - id {} - amount {} - orderInfo {}", 
						url, transId, amount, orderInfo);
				
				ResponseEntity<ResponseWrapper> responseEntity = restTemplate.exchange(
						builder.toUriString(), HttpMethod.POST, request, ResponseWrapper.class);
				
				ResponseWrapper response = responseEntity.getBody();
				logger.info("refundTransaction:: response {}", this.gson.toJson(response));
				
				if (response != null && response.isSuccess()) {
					TransactionWrapper wrp = gson.fromJson(
							this.gson.toJson(response.getData()), TransactionWrapper.class);
					refundTransId = wrp.getTransId();
				}
			} catch (Exception ex) {
				logger.error("refundTransaction:: error {}", ex.getMessage());
			}
		}
		return refundTransId;
	}
	
	public boolean sendResetPasswordLink(Account acct, String encodedResetToken,
			String websiteDomain) {
		// InstanceInfo inst = getInstanceInfo(APP_NOTIFICATION);
		String uri = getURI(APP_NOTIFICATION);
		if (uri != null) {
			try {
				HttpHeaders headers = new HttpHeaders();
				headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);

				MultiValueMap<String, String> map = new LinkedMultiValueMap<String, String>();
				map.add("emailType", EmailType.RESET_PWD_EMAIL.name());
				map.add("toList", acct.getEmail());
				map.add("username", acct.getUsername());
				map.add("name", acct.getFullName());
				map.add("resetToken", encodedResetToken);
				map.add("websiteDomain", websiteDomain);

				HttpEntity<MultiValueMap<String, String>> request = new HttpEntity<MultiValueMap<String, String>>(map,
						headers);

				String url = uri + "/system/mail/operation";
				logger.info("APP_NOTIFICATION - Send reset password email - account id {} - encodedResetToken {}",
						acct.getId(), encodedResetToken, map.getFirst("body"));
				ResponseEntity<ResponseWrapper> response = restTemplate.postForEntity(url, request,
						ResponseWrapper.class);

				logger.info("Response: {} ", response.getBody().getData());
				return response.getBody().isSuccess();
			} catch (Exception ex) {
				logger.error("Failed to send reset password email", ex);
			}
		}
		return false;
	}

	public boolean findDriverTask(OrderBooking ord, Double pickupLat, Double pickupLng, String fromAddress,
			String toAddress, Long driverEarning,
			OrderStatus dispatchedStatus, OrderStatus failDispatchedStatus,
			boolean collectFee, boolean collectCod) {
		// InstanceInfo inst = getInstanceInfo(APP_TASK);
		String uri = getURI(APP_TASK);
		if (uri != null) {
			try {
				HttpHeaders headers = new HttpHeaders();
				headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);

				MultiValueMap<String, String> map = new LinkedMultiValueMap<String, String>();
				map.add("customer", ord.getCreatedBy());
				map.add("orderId", ord.getId().toString());
				if (ord.getVehicleType() != null) {
					map.add("vehicleType", ord.getVehicleType().name());
				}
				map.add("orderCode", ord.getOrderCode());
				map.add("orderType", ord.getOrderType().name());
				map.add("orderStatus", ord.getOrderStatus().name());
				map.add("dispatchedStatus", dispatchedStatus.name());
				map.add("failDispatchedStatus", failDispatchedStatus.name());
				map.add("blackList", ord.getBlackList() != null ? ord.getBlackList() : "");
				map.add("pickupLat", pickupLat.toString());
				map.add("pickupLng", pickupLng.toString());
				if (collectFee) {
					map.add("totalFee", ord.getTotalFee().toString());
				}
				if (collectCod) {
					map.add("codAmount", ord.getCodAmount().toString());
				}
				map.add("driverEarning", driverEarning.toString());
				map.add("fromAddress", fromAddress);
				map.add("toAddress", toAddress);

				HttpEntity<MultiValueMap<String, String>> request = new HttpEntity<MultiValueMap<String, String>>(map,
						headers);

				String url = uri + "/system/dispatch/assignDrivers";
				logger.info(
						"APP_TASK - Find drivers - url {} - orderCode {} - orderStatus {} - driverEarning {} - fromAddress {} - toAddress {}",
						url, ord.getOrderCode(), ord.getOrderStatus(), driverEarning, fromAddress, toAddress);
				ResponseEntity<ResponseWrapper> resp = restTemplate.postForEntity(url, request, ResponseWrapper.class);

				return resp.getBody().isSuccess();
			} catch (Exception ex) {
				logger.error("Failed to find drivers - orderCode {} ", ord.getOrderCode(), ex);
			}
		}
		return false;
	}
	
	public ResponseWrapper findDriverLocation(String username) {
		ResponseWrapper ret = null;
		String uri = getURI(APP_TASK);
		if (uri != null) {
			try {
				HttpHeaders headers = new HttpHeaders();
				headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);

				MultiValueMap<String, String> map = new LinkedMultiValueMap<String, String>();

				HttpEntity<MultiValueMap<String, String>> request = new HttpEntity<MultiValueMap<String, String>>(map,
						headers);

				String url = uri + "/location/drivers/tracking/"+username;
				logger.info(
						"findDriverLocation:: username {} - url {}", username, url);
				ResponseEntity<ResponseWrapper> resp = restTemplate.postForEntity(url, request, ResponseWrapper.class);

				ret = resp.getBody();
			} catch (Exception ex) {
				logger.error("findDriverLocation:: ex {}", ex.getMessage());
			}
		}
		return ret;
	}
	
	public boolean sendFcmOtp(String username, String otp) {
		String uri = getURI(APP_NOTIFICATION);
		if (uri != null) {
			try {
				HttpHeaders headers = new HttpHeaders();
				headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);

				MultiValueMap<String, String> map = new LinkedMultiValueMap<String, String>();
                map.add("title", "iLogic OTP");
				map.add("to", username);								
				String message = msgService.getMessage("token",
						new Object[] { otp }, this.getPreferredLocale());
				map.add("body", message);

				HttpEntity<MultiValueMap<String, String>> request = new HttpEntity<MultiValueMap<String, String>>(
						map, headers);
				String url = uri + "/system/fcm/notify";
				logger.info("APP_NOTIFICATION - Notify OTP via FCM - url {} - title {} - body {} - to {} - msg {}", 
						url, map.getFirst("title"), map.getFirst("body"), map.getFirst("to"), message);
				ResponseEntity<ResponseWrapper> response = restTemplate.postForEntity(url, request,
						ResponseWrapper.class);

				logger.info("FCM response: {} ", response.getBody().getData());
				return response.getBody().isSuccess();
			} catch (Exception ex) {
				logger.error("Failed to send FCM OTP", ex);
			}
		}
		return false;
	}

	public String sendSmsOtp(String phoneNumber, String otp) {
		String message = msgService.getMessage("token",
				new Object[] { otp }, this.getPreferredLocale());
		return this.sendSms("", phoneNumber, message);
	}
	
	public boolean sendFcmKyc(String username, boolean verifiedKyc,
			String reason) {
		String uri = getURI(APP_NOTIFICATION);
		if (uri != null) {
			try {
				HttpHeaders headers = new HttpHeaders();
				headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);

				MultiValueMap<String, String> map = new LinkedMultiValueMap<String, String>();
                map.add("title", "iLogic KYC");
				map.add("to", username);				
				String msgKey = verifiedKyc ? "kyc.approved" : "kyc.rejected";
				if (!StringUtils.isEmpty(reason)) {
					reason = ". " + reason;
				} else {
					reason = "";
				}
				
				String message = msgService.getMessage(msgKey,
						new Object[] { username, reason }, this.getPreferredLocale());
				map.add("body", message);

				HttpEntity<MultiValueMap<String, String>> request = new HttpEntity<MultiValueMap<String, String>>(
						map, headers);
				String url = uri + "/system/fcm/notify";
				logger.info("APP_NOTIFICATION - Notify KYC via FCM - url {} - title {} - body {} - to {}", 
						url, map.getFirst("title"), map.getFirst("body"), map.getFirst("to"));
				ResponseEntity<ResponseWrapper> response = restTemplate.postForEntity(url, request,
						ResponseWrapper.class);

				logger.info("FCM response: {} ", response.getBody().getData());
				return response.getBody().isSuccess();
			} catch (Exception ex) {
				logger.error("Failed to send FCM KYC", ex);
			}
		}
		return false;
	}
	
	public boolean submitFcmKyc(String username) {
		String uri = getURI(APP_NOTIFICATION);
		if (uri != null) {
			try {
				HttpHeaders headers = new HttpHeaders();
				headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);

				MultiValueMap<String, String> map = new LinkedMultiValueMap<String, String>();
                map.add("title", "iLogic KYC");
				map.add("to", username);						
				String message = msgService.getMessage("kyc.submit",
						new Object[] {}, this.getPreferredLocale());
				map.add("body", message);

				HttpEntity<MultiValueMap<String, String>> request = new HttpEntity<MultiValueMap<String, String>>(
						map, headers);
				String url = uri + "/system/fcm/notify";
				logger.info("APP_NOTIFICATION - Send KYC submit via FCM - url {} - title {} - body {} - to {}", 
						url, map.getFirst("title"), map.getFirst("body"), map.getFirst("to"));
				ResponseEntity<ResponseWrapper> response = restTemplate.postForEntity(url, request,
						ResponseWrapper.class);

				logger.info("FCM response: {} ", response.getBody().getData());
				return response.getBody().isSuccess();
			} catch (Exception ex) {
				logger.error("Failed to send FCM KYC submit", ex);
			}
		}
		return false;
	}
	
	public String sendSmsKyc(String phoneNumber, boolean verifiedKyc,
			String reason) {
		String msgKey = verifiedKyc ? "kyc.approved" : "kyc.rejected";
		if (!StringUtils.isEmpty(reason)) {
			reason = ". " + reason;
		} else {
			reason = "";
		}		
		String message = msgService.getMessage(msgKey,
				new Object[] { phoneNumber, reason }, this.getPreferredLocale());
		return this.sendSms("", phoneNumber, message);
	}
	
	public boolean sendEmailKyc(String email, String name, String username, boolean verifiedKyc,
			String reason, String websiteDomain) {
		String uri = getURI(APP_NOTIFICATION);
		if (uri != null) {
			try {
				HttpHeaders headers = new HttpHeaders();
				headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);

				MultiValueMap<String, String> map = new LinkedMultiValueMap<String, String>();
				map.add("toList", email);
				map.add("username", username);	
				map.add("name", StringUtils.isEmpty(name) ? username : name);		
				map.add("verifiedKyc", Boolean.toString(verifiedKyc));		
				map.add("reason", StringUtils.isEmpty(reason) ? "" : reason);
				map.add("websiteDomain", websiteDomain);

				HttpEntity<MultiValueMap<String, String>> request = new HttpEntity<MultiValueMap<String, String>>(map,
						headers);

				String url = uri + "/system/mail/kyc";
				logger.info("APP_NOTIFICATION - Send KYC username {} - email {} - name {} - verifiedKyc {} - reason {}",
						username, email, name, verifiedKyc, reason);
				ResponseEntity<ResponseWrapper> response = restTemplate.postForEntity(url, request,
						ResponseWrapper.class);

				logger.info("Response: {} ", response.getBody().getData());
				return response.getBody().isSuccess();
			} catch (Exception ex) {
				logger.error("Failed to send KYC email", ex);
			}
		}
		return false;
	}
	
	public boolean sendEmailReviewKyc(String email, String name, String username, 
			String websiteDomain) {
		String uri = getURI(APP_NOTIFICATION);
		if (uri != null) {
			try {
				HttpHeaders headers = new HttpHeaders();
				headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);

				MultiValueMap<String, String> map = new LinkedMultiValueMap<String, String>();
				map.add("toList", email);
				map.add("username", username);	
				map.add("name", StringUtils.isEmpty(name) ? "" : name);		
				map.add("websiteDomain", websiteDomain);

				HttpEntity<MultiValueMap<String, String>> request = new HttpEntity<MultiValueMap<String, String>>(map,
						headers);

				String url = uri + "/system/mail/reviewKyc";
				logger.info("APP_NOTIFICATION - Send Review KYC email {} - username {} - name {}",
						 email, username, name);
				ResponseEntity<ResponseWrapper> response = restTemplate.postForEntity(url, request,
						ResponseWrapper.class);

				logger.info("Response: {} ", response.getBody().getData());
				return response.getBody().isSuccess();
			} catch (Exception ex) {
				logger.error("Failed to send Review KYC email", ex);
			}
		}
		return false;
	}

	public String sendBoxTokenSms(
			String serviceId,
			String smsTemplate,
			String latestDate,
			String phoneNumber, String otp, 
			String orderCode,
			String placeName,
			String address,
			String operatingHour,
			String mapUrl,
			HubType hubType,
			String appDownload) {		
		placeName = StringUtils.isEmpty(placeName)? "" : placeName;
		mapUrl = StringUtils.isEmpty(mapUrl)? "" : ", " + mapUrl;				
		String message = "";			
		if (HubType.HUB_AUTO.equals(hubType) 
				|| (HubType.HUB_MANUAL.equals(hubType) && serviceId != null && !serviceId.isEmpty())) {
			if (StringUtils.isEmpty(smsTemplate)) {
				message = msgService.getMessage("sms.box.token",
						new Object[] { otp, orderCode, placeName, mapUrl }, 
						this.getPreferredLocale());
			} else {
				String smsOrderCode = orderCode;
				try {
					ExternalApiKey externalApiKey = this.externalApiKeyRepo.findByServiceId(serviceId);
					if(externalApiKey != null) {
						Boolean shortenSmsWaybill = externalApiKey.getShortenSmsWaybill();
						Integer shortenSmsLastCharacter = externalApiKey.getShortenSmsLastCharacter();
						if(shortenSmsWaybill != null && shortenSmsWaybill 
								&& shortenSmsLastCharacter != null && shortenSmsLastCharacter > 0) {
							smsOrderCode = smsOrderCode.substring(smsOrderCode.length() - shortenSmsLastCharacter);
						}
						logger.info("sendBoxTokenSms:: serviceId {} - shortenSmsWaybill {} - shortenSmsLastCharacter {} - orderCode {} - smsOrderCode {}", 
								serviceId, shortenSmsWaybill, shortenSmsLastCharacter, orderCode, smsOrderCode);
					}
				} catch(Exception ex) {
					logger.error("sendBoxTokenSms:: error {}", ex.getMessage());
				}
				
				message = this.smsContent(smsTemplate, smsOrderCode, 
						placeName, address, operatingHour, latestDate, otp);
			}
		} else {
			message = msgService.getMessage("sms.sp.token",
					new Object[] { otp, placeName, orderCode }, this.getPreferredLocale());
		}
		logger.info("sendBoxTokenSms:: serviceId {} - phoneNumber {} - message {}", 
				serviceId, phoneNumber, message); 
		return this.sendSms(serviceId, phoneNumber, message);
	}
	
	public String smsContent(String message, 
			String orderCode, 
			String placeName, String address, String operatingHour,
			String latestDate, String otp) {
		message = message.replace("{order_code}", orderCode);
		message = message.replace("{place_name}", placeName);
		message = message.replace("{place_address}", address);
		message = message.replace("{operating_time}", operatingHour);
		message = message.replace("{expired_date}", latestDate);
		message = message.replace("{otp}", otp);
	    logger.info("DEBUG::BOX-TOKEN::{} - smsContent {}", orderCode, message);
	    return message;
	}
	
	public String sendSmsCollectReminder(
			String serviceId,
			String smsTemplate,
			Hub hub, 
			String hubPlaceName,
			String address,
			String operatingHour,
			String orderCode,
			String phoneNumber,
			String otp,
			String latestDate,
			String appDownload) {				
		String placeName = StringUtils.isEmpty(hubPlaceName)?  
				(StringUtils.isEmpty(hub.getPlaceName()) ? "" : hub.getPlaceName())
				: hubPlaceName;
		String mapUrl = hub.getShortenMapUrl();
		mapUrl = StringUtils.isEmpty(mapUrl)? "" : ", " + mapUrl;
		String message = "";
		if (StringUtils.isEmpty(smsTemplate)) {
			message = msgService.getMessage("reminder.sms.box.token",
						new Object[] { otp, orderCode, placeName, mapUrl, latestDate, appDownload }, this.getPreferredLocale());
		} else {
			message = this.smsContent(smsTemplate, orderCode, 
					placeName, address, operatingHour,
					latestDate, otp);
		}
		return this.sendSms(serviceId, phoneNumber, message);
	}
	
	public String sendOrderMessage(String hubCode, String hubAddress, String orderCode ,String phoneNumber) {
		String message = msgService.getMessage("sms.order.collecting.sorting.hub",
				new Object[] {hubCode, hubAddress, orderCode }, this.getPreferredLocale());
		return this.sendSms("", phoneNumber, message);
	}

	public boolean notifyFcm(Long orderId, String username, String driver, String orderCode, OrderStatus orderStatus,
			String hubCode, String hubName, String lostFoundAddress) {
		// InstanceInfo inst = getInstanceInfo(APP_NOTIFICATION);
		String uri = getURI(APP_NOTIFICATION);
		if (uri != null) {
			try {
				HttpHeaders headers = new HttpHeaders();
				headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);

				MultiValueMap<String, String> map = new LinkedMultiValueMap<String, String>();
				switch (orderStatus) {
				case BOX_BOOKING_DELIVERED:
					map.add("body", msgService.getMessage("bb.delivered",
							new Object[] { orderCode }, this.getPreferredLocale()));
					break;
				case BOX_BOOKING_NOT_USED:
					map.add("body", msgService.getMessage("bb.notUsed",
							new Object[] { orderCode }, this.getPreferredLocale()));
					break;
				case BOX_BOOKING_COLLECTED_BY_ILOGIC:
					map.add("body", msgService.getMessage("bb.collectedIlogic",
							new Object[] { orderCode, lostFoundAddress }, this.getPreferredLocale()));
					break;
				case BOX_BOOKING_RETURNED_TO_ILOGIC:
					map.add("body", msgService.getMessage("bb.returnedIlogic",
							new Object[] { orderCode, lostFoundAddress }, this.getPreferredLocale()));
					break;
				case BOX_BOOKING_DELIVERED_BY_ILOGIC:
					map.add("body", msgService.getMessage("bb.deliveredIlogic",
							new Object[] { Constant.PRODUCT_NAME, orderCode }, this.getPreferredLocale()));
					break;
				case FO_ACCEPTED:
				case SO_PICKUP_ACCEPTED:
				case SO_ACCEPTED:
				case EO_PICKUP_ACCEPTED:
				case EO_ACCEPTED:
					map.add("body", msgService.getMessage("order.accepted",
							new Object[] { driver, orderCode }, this.getPreferredLocale()));
					break;
				case FO_WITH_RIDER:
				case SO_WITH_PICKUP:
				case SO_WITH_DRIVER:
				case EO_WITH_PICKUP:
				case EO_WITH_DRIVER:
					map.add("body", msgService.getMessage("order.withRider",
							new Object[] { driver, orderCode }, this.getPreferredLocale()));
					break;
				case FO_CANCELLED:
				case SO_CANCELLED:
				case EO_CANCELLED:
					map.add("body", msgService.getMessage("order.cancelled",
							new Object[] { orderCode }, this.getPreferredLocale()));
					break;
				case FO_IN_DELIVERY:
				case SO_IN_DELIVERY:
				case EO_IN_DELIVERY:
					map.add("body", msgService.getMessage("order.delivering",
							new Object[] { orderCode }, this.getPreferredLocale()));
					break;
				case FO_DELIVERED:
				case SO_DELIVERED:
				case EO_DELIVERED:
					map.add("body", msgService.getMessage("order.delivered",
							new Object[] { orderCode }, this.getPreferredLocale()));
					break;
				case FO_REJECTED_BY_SHIPPER:
					map.add("body", msgService.getMessage("order.rejectedByShipper",
							new Object[] { orderCode }, this.getPreferredLocale()));
					break;
				case FO_REJECTED_BY_SYSTEM:
				case SO_REJECTED_BY_SYSTEM:
				case EO_REJECTED_BY_SYSTEM:
					map.add("body", msgService.getMessage("order.rejected",
							new Object[] { orderCode }, this.getPreferredLocale()));
					break;
				case FO_DELIVERY_FAIL:
				case SO_DELIVERY_FAIL:
				case EO_DELIVERY_FAIL:
					map.add("body", msgService.getMessage("order.deliveryFail",
							new Object[] { orderCode }, this.getPreferredLocale()));
					break;
				case FO_RETURNED_TO_SENDER:
				case SO_RETURNED_TO_SENDER:
				case EO_RETURNED_TO_SENDER:
					map.add("body", msgService.getMessage("order.returned",
							new Object[] { orderCode }, this.getPreferredLocale()));
					break;
				case FO_RETURNED_TO_ILOGIC:
				case SO_RETURNED_TO_ILOGIC:
				case EO_RETURNED_TO_ILOGIC:
					map.add("body", msgService.getMessage("order.returnedIlogic",
							new Object[] { orderCode, lostFoundAddress }, this.getPreferredLocale()));
					break;
				case FO_COLLECTED_BY_ILOGIC:
				case SO_COLLECTED_BY_ILOGIC:
				case EO_COLLECTED_BY_ILOGIC:
					map.add("body", msgService.getMessage("order.collectedIlogic",
							new Object[] { orderCode, lostFoundAddress }, this.getPreferredLocale()));
					break;
				case SO_RETURNED_TO_HUB:
				case EO_RETURNED_TO_HUB:
					map.add("body",
							msgService.getMessage("order.returnedHub",
									new Object[] { orderCode, hubCode, hubName },
									this.getPreferredLocale()));
					break;
				case FO_LOST_CONFIRMED:
				case SO_LOST_CONFIRMED:
				case EO_LOST_CONFIRMED:
					map.add("body", msgService.getMessage("order.lostconfirmed",
							new Object[] { orderCode }, this.getPreferredLocale()));
					break;
				case FO_AT_HUB:
				case SO_AT_HUB:
				case EO_AT_HUB:
					map.add("body", msgService.getMessage("order.atHub",
							new Object[] { orderCode, hubCode, hubName}, this.getPreferredLocale()));
					break;
				case FO_AT_HUB_FOR_COLLECTION:
				case SO_AT_HUB_WAITING_FOR_COLLECT:
				case EO_AT_HUB_WAITING_FOR_COLLECT:
					map.add("body", msgService.getMessage("order.atHubForCollection",
							new Object[] { orderCode, hubCode, hubName}, this.getPreferredLocale()));
					break;
				default:
					break;
				}

				if (map.getFirst("body") != null) {
					// FcmWrapper fcmWrp = new FcmWrapper(orderId, orderCode);
					// map.add("title", fcmWrp.toJson());
					map.add("title", orderCode);
					map.add("to", username);

					HttpEntity<MultiValueMap<String, String>> request = new HttpEntity<MultiValueMap<String, String>>(
							map, headers);

					String url = uri + "/system/fcm/notify";
					logger.info("APP_NOTIFICATION - Notify customer {} via FCM - url {} - title {} - body {}", 
							username, url, map.getFirst("title"), map.getFirst("body"));
					ResponseEntity<ResponseWrapper> response = restTemplate.postForEntity(url, request,
							ResponseWrapper.class);

					logger.info("FCM response: {} ", response.getBody().getData());
					return response.getBody().isSuccess();
				}
			} catch (Exception ex) {
				logger.error("Failed to notify customer:: ex {} - ", ex.getMessage());
			}
		}
		return false;
	}

	private FcmPrefix getFcmPrefix() {
		FcmPrefix fcmPrefix = null;
        String uri = getURI(APP_NOTIFICATION);
        if (uri != null) {
            try {
                HttpHeaders headers = new HttpHeaders();
                headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);

                MultiValueMap<String, String> map = new LinkedMultiValueMap<String, String>();
                HttpEntity<MultiValueMap<String, String>> request = 
                        new HttpEntity<MultiValueMap<String, String>>(map, headers);

                String url = uri + "/system/fcm/prefix/all";
                ResponseEntity<ResponseWrapper> response = restTemplate.exchange(
                        url, HttpMethod.GET, request, ResponseWrapper.class);
                
				Object data = response.getBody().getData();
				logger.info("getFcmPrefix:: Result {} - Data {}", response.getBody().isSuccess(), data);
				if (data != null) {
					fcmPrefix = this.gson.fromJson(this.gson.toJson(data), FcmPrefix.class);
				}
            } catch (Exception ex) {
                logger.error("getFcmPrefix:: error {}", ex.getMessage());
            }
        }
        return fcmPrefix;
    }
	
	public String getFcmDriverPrefix() {
		String driverPrefix = "";
		FcmPrefix fcmPrefix = this.getFcmPrefix();
		if(fcmPrefix != null && fcmPrefix.getDriver() != null) {
			driverPrefix = fcmPrefix.getDriver();
			logger.warn("FcmDriverPrefix:: " + driverPrefix);
		} else {
			logger.warn("getFcmDriverPrefix not found");
		}
		return driverPrefix;
	}
		
	public boolean sendNewOrderEmail(String mailGroup, 
			String orderCode, OrderType orderType, String pickupLocation, String deliveryLocation, 
			String websiteDomain) {
		String uri = getURI(APP_NOTIFICATION);
		if (uri != null) {
			try {
				HttpHeaders headers = new HttpHeaders();
				headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);

				MultiValueMap<String, String> map = new LinkedMultiValueMap<String, String>();
				map.add("toList", mailGroup);
				map.add("orderCode", orderCode);
				map.add("orderType", orderType.name());
				map.add("pickupLocation", pickupLocation);
				map.add("deliveryLocation", deliveryLocation);
                map.add("websiteDomain", websiteDomain);

				HttpEntity<MultiValueMap<String, String>> request = new HttpEntity<MultiValueMap<String, String>>(map,
						headers);

				String url = uri + "/system/mail/order/new";
				logger.info("APP_NOTIFICATION: Send new order - mailGroup {} - orderCode {}",
						mailGroup, orderCode);
				ResponseEntity<ResponseWrapper> response = restTemplate.postForEntity(url, request,
						ResponseWrapper.class);

				logger.info("Response {}: {} ", orderCode, response.getBody().getData());
				return response.getBody().isSuccess();
			} catch (Exception ex) {
				logger.error("Failed to send new order email", ex);
			}
		}
		return false;
	}
	
	public boolean sendDeliveredOrderEmail(String makerEmail, String maker, 
			String orderCode, OrderType orderType, String assignee, Date deliveryTime, String pickupLocation, String deliveryLocation, String receiver,
			PaymentType paymentType, Long totalFee, Long fee, Long addOnFee, Long vat, Long discount, 
			String websiteDomain) {
		String uri = getURI(APP_NOTIFICATION);
		if (uri != null) {
			try {
				HttpHeaders headers = new HttpHeaders();
				headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);

				MultiValueMap<String, String> map = new LinkedMultiValueMap<String, String>();
				map.add("toList", makerEmail);
				map.add("maker", maker);
				map.add("orderCode", orderCode);
				map.add("orderType", orderType.name());
				String deliveryDate = DateUtil.formatDate(language, deliveryTime);
				map.add("assignee", assignee);
				map.add("deliveryTime", deliveryDate);
				map.add("pickupLocation", pickupLocation);
				map.add("deliveryLocation", deliveryLocation);
				map.add("receiver", receiver);				
				map.add("paymentType", paymentType != null ? paymentType.name() : PaymentType.CASH.name());
				map.add("totalFee",totalFee == null ? "0" : StringUtil.formatNumber(language, totalFee));
				map.add("fee", fee == null ? "0" : StringUtil.formatNumber(language, fee));
				map.add("vat", vat == null ? "0" : StringUtil.formatNumber(language, vat));
				map.add("addOnFee", addOnFee == null ? "0" : StringUtil.formatNumber(language, addOnFee));
				map.add("discount", discount == null ? "0" : StringUtil.formatNumber(language, discount));				
				map.add("websiteDomain", websiteDomain);

				HttpEntity<MultiValueMap<String, String>> request = new HttpEntity<MultiValueMap<String, String>>(map,
						headers);

				String url = uri + "/system/mail/order/delivered";
				logger.info("APP_NOTIFICATION - Send delivered order email {} - maker {} - orderCode {} - deliveryDate {} - deliveryLocation {} - receiver {}",
						makerEmail, maker, orderCode,
						deliveryDate, deliveryLocation,
						receiver);
				ResponseEntity<ResponseWrapper> response = restTemplate.postForEntity(url, request,
						ResponseWrapper.class);

				logger.info("Response {}: {} ", orderCode, response.getBody().getData());
				return response.getBody().isSuccess();
			} catch (Exception ex) {
				logger.error("Failed to send delivered order email", ex);
			}
		}
		return false;
	}
	
	public boolean sendTrackingOrderEmail(String makerEmail, String maker, 
			String orderCode, OrderType orderType, String assignee, Date deliveryTime, String pickupLocation, String deliveryLocation, String receiver,
			PaymentType paymentType, Long totalFee, Long fee, Long addOnFee, Long vat, Long discount, 
			String websiteDomain, String iLogicPoint, String reason, EmailType emailType) {
		String uri = getURI(APP_NOTIFICATION);
		if (uri != null) {
			try {
				HttpHeaders headers = new HttpHeaders();
				headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);

				MultiValueMap<String, String> map = new LinkedMultiValueMap<String, String>();
				map.add("toList", makerEmail);
				map.add("maker", maker);
				map.add("orderCode", orderCode);
				map.add("orderType", orderType.name());
				map.add("assignee", assignee);
				String trackingDate = DateUtil.formatDate(language, new Date());
				map.add("trackingTime", trackingDate);
				
				map.add("pickupLocation", pickupLocation);
				map.add("deliveryLocation", deliveryLocation);
				map.add("receiver", receiver);				
				map.add("paymentType", paymentType != null ? paymentType.name() : PaymentType.CASH.name());
				map.add("totalFee",totalFee == null ? "0" : StringUtil.formatNumber(language, totalFee));
				map.add("fee", fee == null ? "0" : StringUtil.formatNumber(language, fee));
				map.add("vat", vat == null ? "0" : StringUtil.formatNumber(language, vat));
				map.add("addOnFee", addOnFee == null ? "0" : StringUtil.formatNumber(language, addOnFee));
				map.add("discount", discount == null ? "0" :StringUtil.formatNumber(language, discount));				
				map.add("websiteDomain", websiteDomain);
				map.add("iLogicPoint", iLogicPoint);
				map.add("reason", reason);
				map.add("emailType", emailType.name());

				HttpEntity<MultiValueMap<String, String>> request = new HttpEntity<MultiValueMap<String, String>>(map,
						headers);

				String url = uri + "/system/mail/order/tracking";
				logger.info("APP_NOTIFICATION - Send tracking order email {} - maker {} - orderCode {} - trackingDate {} - deliveryLocation {} - receiver {}",
						makerEmail, maker, orderCode,
						trackingDate, deliveryLocation,
						receiver);
				ResponseEntity<ResponseWrapper> response = restTemplate.postForEntity(url, request,
						ResponseWrapper.class);

				logger.info("Response: {} ", response.getBody().getData());
				return response.getBody().isSuccess();
			} catch (Exception ex) {
				logger.error("Failed to send tracking order email", ex);
			}
		}
		return false;
	}

	public boolean sendActivateEmail(Account acct, String activatedLink,
			String websiteDomain) {
		String uri = getURI(APP_NOTIFICATION);
		if (uri != null) {
			try {
				HttpHeaders headers = new HttpHeaders();
				headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);

				MultiValueMap<String, String> map = new LinkedMultiValueMap<String, String>();
				map.add("toList", acct.getEmail());
				map.add("username", acct.getUsername());
				map.add("name", acct.getFullName());
				map.add("activatedLink", activatedLink);
				map.add("websiteDomain", websiteDomain);

				HttpEntity<MultiValueMap<String, String>> request = new HttpEntity<MultiValueMap<String, String>>(map,
						headers);

				String url = uri + "/system/mail/hub/account/activate";
				logger.info("APP_NOTIFICATION - Send activate email - account id {} - activatedLink {}", acct.getId(),
						activatedLink, map.getFirst("body"));
				ResponseEntity<ResponseWrapper> response = restTemplate.postForEntity(url, request,
						ResponseWrapper.class);

				logger.info("Response: {} ", response.getBody().getData());
				return response.getBody().isSuccess();
			} catch (Exception ex) {
				logger.error("Failed to send active email", ex);
			}
		}
		return false;
	}
	
	public boolean sendEmailCollectReminder(Hub hub, 
			String hubPlaceName,
			String orderCode,
			String fullName,
			String email,
			String emailTemplate,
			String serviceName,
			String otp,
			String qr,
			String latestDate,
			String websiteDomain) {
		String uri = getURI(APP_NOTIFICATION);
		if (uri != null) {
			try {
				HttpHeaders headers = new HttpHeaders();
				headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);

				MultiValueMap<String, String> map = new LinkedMultiValueMap<String, String>();
				map.add("toList", email);
				map.add("otp", otp);
				map.add("qr", qr);
				map.add("orderCode", orderCode);
				map.add("fullName", fullName);
				String placeName = StringUtils.isEmpty(hubPlaceName)?  
						(StringUtils.isEmpty(hub.getPlaceName()) ? "" : hub.getPlaceName())
						: hubPlaceName;
				map.add("placeName", placeName);
				map.add("address", hub.getLocation().getAddress());
				map.add("operatingHour", DateUtil.operatingHour(hub.getStartWorkingHour(), hub.getEndWorkingHour()));
				map.add("mapUrl", StringUtils.isEmpty(hub.getShortenMapUrl()) ? "" : hub.getShortenMapUrl());
				map.add("websiteDomain", websiteDomain);
				map.add("reminder", "true");
				map.add("latestDate", latestDate);
				map.add("emailTemplate", emailTemplate);
				map.add("serviceName", serviceName);

				HttpEntity<MultiValueMap<String, String>> request = new HttpEntity<MultiValueMap<String, String>>(map,
						headers);
				String url = uri + "/system/mail/boxToken";
				logger.info("APP_NOTIFICATION - Send OTP email reminder {} - template {} - otp {} - orderCode {}", 
						email, emailTemplate, otp, orderCode);
				ResponseEntity<ResponseWrapper> response = restTemplate.postForEntity(url, request,
						ResponseWrapper.class);
				logger.info("Response: {} ", response.getBody().getData());
				return response.getBody().isSuccess();
			} catch (Exception ex) {
				logger.error("Failed to send OTP email reminder", ex);
			}
		}
		return false;
	}
	
	public boolean sendBoxTokenEmail(String email, String emailTemplate, String serviceName, 
			String otp, String qr, String orderCode, 
			String fullName, 
			String placeName, String address, String operatingHour,
			String mapUrl, String websiteDomain) {
		String uri = getURI(APP_NOTIFICATION);
		if (uri != null) {
			try {
				HttpHeaders headers = new HttpHeaders();
				headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);

				MultiValueMap<String, String> map = new LinkedMultiValueMap<String, String>();
				map.add("toList", email);
				map.add("otp", otp);
				map.add("qr", qr);
				map.add("orderCode", orderCode);
				map.add("fullName", fullName);
				map.add("placeName", placeName);
				map.add("address", address);
				map.add("operatingHour", operatingHour);
				map.add("mapUrl", mapUrl);
				map.add("websiteDomain", websiteDomain);
				map.add("emailTemplate", emailTemplate);
				map.add("serviceName", serviceName);

				HttpEntity<MultiValueMap<String, String>> request = new HttpEntity<MultiValueMap<String, String>>(map,
						headers);
				String url = uri + "/system/mail/boxToken";
				logger.info("APP_NOTIFICATION - Send box token email {} - otp {} - orderCode {}", 
						email, otp, orderCode);
				ResponseEntity<ResponseWrapper> response = restTemplate.postForEntity(url, request,
						ResponseWrapper.class);
				logger.info("Response: {} ", response.getBody().getData());
				return response.getBody().isSuccess();
			} catch (Exception ex) {
				logger.error("Failed to send box token email", ex);
			}
		}
		return false;
	}

	public boolean sendBoxTokenFcm(String username, String otp, String orderCode, 
			String placeName, String mapUrl) {
		String uri = getURI(APP_NOTIFICATION);
		if (uri != null) {
			try {
				HttpHeaders headers = new HttpHeaders();
				headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);

				mapUrl = StringUtils.isEmpty(mapUrl)? "" : ", " + mapUrl;
				MultiValueMap<String, String> map = new LinkedMultiValueMap<String, String>();
				map.add("body", msgService.getMessage("fcm.box.token",
								new Object[] { otp, orderCode, placeName, mapUrl},
								this.getPreferredLocale()));
				map.add("title", "iLogic");
				map.add("to", username);

				HttpEntity<MultiValueMap<String, String>> request = new HttpEntity<MultiValueMap<String, String>>(
						map, headers);
				String url = uri + "/system/fcm/notify";
				logger.info("APP_NOTIFICATION - Notify token via FCM - to {} - url {} - title {} - body {}", 
						map.getFirst("to"), url,
						map.getFirst("title"), map.getFirst("body"));
				ResponseEntity<ResponseWrapper> response = restTemplate.postForEntity(url, request,
						ResponseWrapper.class);

				logger.info("FCM response: {} ", response.getBody().getData());
				return response.getBody().isSuccess();		
			} catch (Exception ex) {
				logger.error("Failed to notify token via FCM", ex);
			}
		}
		return false;
	}

	public boolean notifyBoxTokenToHubberByFcm(String orderCode, String boxCode, String driverBoard, String hubCode) {
		String uri = getURI(APP_NOTIFICATION);
		if (uri != null) {
			try {

				HttpHeaders headers = new HttpHeaders();
				headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);

				MultiValueMap<String, String> map = new LinkedMultiValueMap<String, String>();
				map.add("body", msgService.getMessage("fcm.hub.box.token",
						new Object[] { boxCode, hubCode }, this.getPreferredLocale()));
				map.add("title", orderCode);
				map.add("to", "hub/" + hubCode);

				HttpEntity<MultiValueMap<String, String>> request = new HttpEntity<MultiValueMap<String, String>>(
						map, headers);
				String url = uri + "/system/fcm/notify";
				logger.info("APP_NOTIFICATION - Notify hubber via FCM - url {} - title {} - body {}", url,
						map.getFirst("title"), map.getFirst("body"));
				ResponseEntity<ResponseWrapper> response = restTemplate.postForEntity(url, request,
						ResponseWrapper.class);

				logger.info("FCM response: {} ", response.getBody().getData());
				return response.getBody().isSuccess();
				

			} catch (Exception ex) {
				logger.error("Failed to notify box token to hubber", ex);
			}
		}
		return false;
	}

	public boolean dispatchDriver(String driverUserName, String orderCode) {
		String uri = getURI(APP_NOTIFICATION);
		if (uri != null) {
			try {
				HttpHeaders headers = new HttpHeaders();
				headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);

				MultiValueMap<String, String> map = new LinkedMultiValueMap<String, String>();
				map.add("title", orderCode);
				map.add("body", msgService.getMessage("fcm.order.dispatched", 
						new Object[] {orderCode}, this.getPreferredLocale()));
				map.add("to", driverUserName);

				HttpEntity<MultiValueMap<String, String>> request = new HttpEntity<MultiValueMap<String, String>>(
						map, headers);

				String url = uri + "/system/fcm/notify";
				logger.info(
						"APP_NOTIFICATION - Dispatching order via FCM - url {} ", url);
				ResponseWrapper resp = restTemplate.postForObject(
						url, request, ResponseWrapper.class);

				logger.info("FCM response body {} ", resp.getData());
                return resp.isSuccess();
			} catch (Exception ex) {
				logger.error("Failed to dispatch order info to driver {} via FCM", driverUserName, ex);
			}
		}
		return false;
	}
	
	public SpeedLinkResponseWrapper createSpeedLinkOrder(OrderBooking order) {
		String uri = getURI(APP_TRACKING);
		if (uri != null) {
			try {
				HttpHeaders headers = new HttpHeaders();
				headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);
				
				String url = uri + "/3pl/speedlink/createOrder";
				MileInfo currentMile = order.getCurrentMileInfo();
				MultiValueMap<String, Object> map = new LinkedMultiValueMap<String, Object>();
				map.add("orderNo", order.getOrderCode());
				map.add("note", "");
				if ((currentMile != null) 
					&& (currentMile.getPickupInfo() != null) && (currentMile.getPickupLocation() != null) 
					&& (currentMile.getDropoffInfo() != null) && (currentMile.getDropoffLocation() != null)) {
					map.add("shipperName", this.getContactName(currentMile.getPickupInfo().getName()));
					map.add("shipperPhone", this.getContactPhone(currentMile.getPickupInfo().getPhoneNumber()));
					map.add("pickupAddress", currentMile.getPickupLocation().getAddress());
					map.add("pickupAddressProvince", currentMile.getPickupLocation().getLevel1());
					map.add("pickupAddressDistrict", this.getLevel2(currentMile.getPickupLocation().getLevel1(), currentMile.getPickupLocation().getLevel2()));
					
					map.add("receiverName", this.getContactName(currentMile.getDropoffInfo().getName()));
					map.add("receiverPhone",  this.getContactPhone(currentMile.getDropoffInfo().getPhoneNumber()));
					map.add("receiverAddress", currentMile.getDropoffLocation().getAddress());
					map.add("receiverAddressProvince", currentMile.getDropoffLocation().getLevel1());
					map.add("receiverAddressDistrict", this.getLevel2(currentMile.getDropoffLocation().getLevel1(), currentMile.getDropoffLocation().getLevel2()));

					//int weight = getWeightOrder(order);
					map.add("weight", "1");//Fixed 1kg
					map.add("paymentMethod", AuthConstant.SPEEDLINK_PAYMENT_NETOFF);//Default Net Off
					map.add("payer", AuthConstant.SPEEDLINK_PAYER_3RDPARTY);//Fixed default 3rd party
					Long pickMoney = this.pickMoney(order, currentMile);
					if (pickMoney > 0) {
						map.add("cod", pickMoney.toString());
						map.add("serviceCode", AuthConstant.SPEEDLINK_SERVICE_CODE_COD);
					} else {
						map.add("serviceCode", AuthConstant.SPEEDLINK_SERVICE_CODE_NO_COD);
					}
				}
				HttpEntity<MultiValueMap<String, Object>> request = new HttpEntity<MultiValueMap<String, Object>>(
						map, headers);
				
				logger.info(
						"APP_TRACKING Create SpeedLink order - url {} - order code {}", url, order.getOrderCode());
				ResponseEntity<SpeedLinkResponseWrapper> resp = restTemplate.postForEntity(
						url, request, SpeedLinkResponseWrapper.class);

				logger.info("APP_TRACKING Create SpeedLink order {} - {} ", resp.getBody().getError_code(), resp.getBody().getDescription());
	            return resp.getBody();
			} catch (Exception ex) {
				logger.error("Failed to create SpeedLink order {} ", ex.getMessage());
			}
		}
		return null;
	}
	
	public SpeedLinkResponseWrapper createSpeedLinkBagOrder(Bag bag) {
		String uri = getURI(APP_TRACKING);
		if (uri != null) {
			try {
				HttpHeaders headers = new HttpHeaders();
				headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);
				
				String url = uri + "/3pl/speedlink/createOrder";
				MileInfo curMileInfo = this.getMileInfo(bag, true);
				MileInfo nextMileInfo = this.getMileInfo(bag, false);				
				
				MultiValueMap<String, Object> map = new LinkedMultiValueMap<String, Object>();
				map.add("orderNo", bag.getBagCode());
				map.add("note", "");

				if ((curMileInfo != null) && (curMileInfo.getPickupInfo() != null) 
						&& (curMileInfo.getPickupLocation() != null)) {
					map.add("shipperName", this.getContactName(curMileInfo.getPickupInfo().getName()));
					map.add("shipperPhone", this.getContactPhone(curMileInfo.getPickupInfo().getPhoneNumber()));
					map.add("pickupAddress", curMileInfo.getPickupLocation().getAddress());
					map.add("pickupAddressProvince", curMileInfo.getPickupLocation().getLevel1());
					map.add("pickupAddressDistrict", this.getLevel2(curMileInfo.getPickupLocation().getLevel1(), curMileInfo.getPickupLocation().getLevel2()));
				}
				if ((nextMileInfo != null) && (nextMileInfo.getDropoffInfo() != null)
						&& (nextMileInfo.getDropoffLocation() != null)){					
					map.add("receiverName", this.getContactName(nextMileInfo.getDropoffInfo().getName()));
					map.add("receiverPhone", this.getContactPhone(nextMileInfo.getDropoffInfo().getPhoneNumber()));
					map.add("receiverAddress", nextMileInfo.getDropoffLocation().getAddress());
				    map.add("receiverAddressProvince", nextMileInfo.getDropoffLocation().getLevel1());
					map.add("receiverAddressDistrict", this.getLevel2(nextMileInfo.getDropoffLocation().getLevel1(), nextMileInfo.getDropoffLocation().getLevel2()));
				}
				//int weight = getWeightOrder(order);
				map.add("weight", "1");//Fixed 1kg
				map.add("paymentMethod", AuthConstant.SPEEDLINK_PAYMENT_NETOFF);//Default Net Off
				map.add("payer", AuthConstant.SPEEDLINK_PAYER_3RDPARTY);//Fixed default 3rd party
				map.add("serviceCode", AuthConstant.SPEEDLINK_SERVICE_CODE_NO_COD);
				HttpEntity<MultiValueMap<String, Object>> request = new HttpEntity<MultiValueMap<String, Object>>(
						map, headers);				
				logger.info(
						"APP_TRACKING Create SpeedLink order - url {} - bag code {}", url, bag.getBagCode());
				ResponseEntity<SpeedLinkResponseWrapper> resp = restTemplate.postForEntity(
						url, request, SpeedLinkResponseWrapper.class);

				logger.info("APP_TRACKING Create SpeedLink order {} - {} ", resp.getBody().getError_code(), resp.getBody().getDescription());
	            return resp.getBody();
			} catch (Exception ex) {
				logger.error("Failed to create SpeedLink order {}", ex.getMessage());
			}
		}
		return null;
	}

	public GhtkResponseWrapper createGhtkOrder(OrderBooking order) {
		String uri = getURI(APP_TRACKING);
		try {
			HttpHeaders headers = new HttpHeaders();
			headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);

			String url = uri + "/3pl/ghtk/createOrder";
			MileInfo currentMile = order.getCurrentMileInfo();
			MultiValueMap<String, Object> map = new LinkedMultiValueMap<String, Object>();
			map.add("id", order.getOrderCode());
			map.add("note", "");
			map.add("name", this.getContactName(currentMile.getPickupInfo().getName()));
			map.add("tel", this.getContactPhone(currentMile.getPickupInfo().getPhoneNumber()));
			map.add("address", currentMile.getPickupLocation().getAddress());
			map.add("province", currentMile.getPickupLocation().getLevel1());
			map.add("district", this.getLevel2(currentMile.getPickupLocation().getLevel1(), currentMile.getPickupLocation().getLevel2()));
			map.add("pickName", this.getContactName(currentMile.getDropoffInfo().getName()));
			map.add("pickTel", this.getContactPhone(currentMile.getDropoffInfo().getPhoneNumber()));
			map.add("pickAddress", currentMile.getDropoffLocation().getAddress());
			map.add("pickProvince", currentMile.getDropoffLocation().getLevel1());
			map.add("pickDistrict", this.getLevel2(currentMile.getDropoffLocation().getLevel1(), currentMile.getDropoffLocation().getLevel2()));
			Long pickMoney = this.pickMoney(order, currentMile);
			map.add("pickMoney", pickMoney.toString());
			
			HttpEntity<MultiValueMap<String, Object>> request = new HttpEntity<MultiValueMap<String, Object>>(
					map, headers);			
			logger.info(
					"APP_TRACKING Create GHTK order - url {} - order code {} - $ {}", url, order.getOrderCode(), pickMoney);
			ResponseEntity<GhtkResponseWrapper> resp = restTemplate.postForEntity(url, request, GhtkResponseWrapper.class);
			logger.info("APP_TRACKING Create GHTK order {} {}", resp.getBody().getError(), resp.getBody().getMessage());
            return resp.getBody();
		} catch (Exception ex) {
			logger.error("Failed to create GHTK order {}", ex.getMessage());
		}
		return null;
	}
	
	public GhtkResponseWrapper createGhtkBagOrder(Bag bag) {
		String uri = getURI(APP_TRACKING);
		try {
			HttpHeaders headers = new HttpHeaders();
			headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);

			String url = uri + "/3pl/ghtk/createOrder";
			MileInfo curMileInfo = getMileInfo(bag, true);
			MileInfo nextMileInfo = getMileInfo(bag, false);
			
			MultiValueMap<String, Object> map = new LinkedMultiValueMap<String, Object>();	
			map.add("id", bag.getBagCode());
			map.add("note", bag.getNote());
			if ((curMileInfo != null) && (curMileInfo.getPickupInfo() != null)
					&& (curMileInfo.getPickupLocation() != null)){
				map.add("name", this.getContactName(curMileInfo.getPickupInfo().getName()));
				map.add("tel", this.getContactPhone(curMileInfo.getPickupInfo().getPhoneNumber()));
				map.add("address", curMileInfo.getPickupLocation().getAddress());
				map.add("province", curMileInfo.getPickupLocation().getLevel1());
				map.add("district", this.getLevel2(curMileInfo.getPickupLocation().getLevel1(), curMileInfo.getPickupLocation().getLevel2()));		
			}
			if ((nextMileInfo != null) && (nextMileInfo.getDropoffInfo() != null) 
					&& (nextMileInfo.getDropoffLocation() != null)) {				
				map.add("pickName", this.getContactName(nextMileInfo.getDropoffInfo().getName()));
				map.add("pickTel", this.getContactPhone(nextMileInfo.getDropoffInfo().getPhoneNumber()));
				map.add("pickAddress", nextMileInfo.getDropoffLocation().getAddress());
				map.add("pickProvince", nextMileInfo.getDropoffLocation().getLevel1());
				map.add("pickDistrict", this.getLevel2(nextMileInfo.getDropoffLocation().getLevel1(), nextMileInfo.getDropoffLocation().getLevel2()));
			}
			map.add("pickMoney", "0");
			HttpEntity<MultiValueMap<String, Object>> request = new HttpEntity<MultiValueMap<String, Object>>(
					map, headers);
			
			logger.info(
					"APP_TRACKING Create GHTK order - url {} - bag code {}", url, bag.getBagCode());
			ResponseEntity<GhtkResponseWrapper> resp = restTemplate.postForEntity(url, request, GhtkResponseWrapper.class);
			logger.info("APP_TRACKING Create GHTK order response {} {}", resp.getBody().getError(), resp.getBody().getMessage());
            return resp.getBody();
		} catch (Exception ex) {
			logger.error("Failed to create GHTK order {}", ex.getMessage());
		}
		return null;
	}
	
	public VietstarOrderResponseWrapper createVietstarBagOrder(Bag bag) {
		String uri = getURI(APP_TRACKING);
		try {
			HttpHeaders headers = new HttpHeaders();
			headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);

			String url = uri + "/3pl/vietstar/createOrder";
			MileInfo curMileInfo = getMileInfo(bag, true);
			MileInfo nextMileInfo = getMileInfo(bag, false);
			
			MultiValueMap<String, Object> map = new LinkedMultiValueMap<String, Object>();	
			map.add("shopCode", bag.getBagCode());
			map.add("cusNote", bag.getNote());
			if ((curMileInfo != null) && (curMileInfo.getPickupInfo() != null)
					&& (curMileInfo.getPickupLocation() != null)){
				map.add("senderName", this.getContactName(curMileInfo.getPickupInfo().getName()));
				map.add("senderPhone", this.getContactPhone(curMileInfo.getPickupInfo().getPhoneNumber()));
				map.add("pickingAddress", curMileInfo.getPickupLocation().getAddress());
				map.add("fromProvinceName", curMileInfo.getPickupLocation().getLevel1());
				map.add("fromDistrictName", this.getLevel2(curMileInfo.getPickupLocation().getLevel1(), curMileInfo.getPickupLocation().getLevel2()));		
			}
			if ((nextMileInfo != null) && (nextMileInfo.getDropoffInfo() != null) 
					&& (nextMileInfo.getDropoffLocation() != null)) {				
				map.add("receiverName", this.getContactName(nextMileInfo.getDropoffInfo().getName()));
				map.add("receiverPhone", this.getContactPhone(nextMileInfo.getDropoffInfo().getPhoneNumber()));
				map.add("shippingAddress", nextMileInfo.getDropoffLocation().getAddress());
				map.add("toProvinceName", nextMileInfo.getDropoffLocation().getLevel1());
				map.add("toDistrictName", this.getLevel2(nextMileInfo.getDropoffLocation().getLevel1(), nextMileInfo.getDropoffLocation().getLevel2()));
			}
			map.add("serviceId", "5");
			map.add("paymentTypeId", "1");
			HttpEntity<MultiValueMap<String, Object>> request = new HttpEntity<MultiValueMap<String, Object>>(
					map, headers);
			
			logger.info(
					"APP_TRACKING Create Vietstar order - url {} - bag code {}", url, bag.getBagCode());
			ResponseEntity<VietstarOrderResponseWrapper> resp = restTemplate.postForEntity(url, request, VietstarOrderResponseWrapper.class);
			logger.info("APP_TRACKING Create Vietstar order response {}", new Gson().toJson(resp.getBody()));
            return resp.getBody();
		} catch (Exception ex) {
			logger.error("Failed to create Vietstar order {}", ex.getMessage());
		}
		return null;
	}
	
	public boolean sendMarketingNotification(String title, String body, String htmlUrl, String to, List<String> accounts, 
			String type, String key) {
		String uri = getURI(APP_NOTIFICATION);
		if (uri != null) {
			try {
				Map<String, String> data = new HashMap<String, String>();
				data.put("type", type);
				data.put("key", key);
				data.put("url", htmlUrl);
				
				HttpEntity<Map<String, String>> request = 
						new HttpEntity<>(data);
				
				String url = uri + "/system/fcm/marketing";
				
				UriComponentsBuilder queryParams = UriComponentsBuilder.fromHttpUrl(url)
                .queryParam("title", title)
                .queryParam("body", body)
                .queryParam("to", to);
				
				if(accounts != null && !accounts.isEmpty()) {
					queryParams = queryParams.queryParam("accounts", String.join(",", accounts));
				}
                
				UriComponents builder = queryParams.build();
				
				logger.info("APP_NOTIFICATION - send marketing via FCM - url {} - data {}", builder.toUriString(), this.gson.toJson(data));
				
				ResponseEntity<ResponseWrapper> responseEntity = restTemplate.exchange(
						builder.toUriString(), HttpMethod.POST, request, ResponseWrapper.class);
				
				ResponseWrapper resp = responseEntity.getBody();
				logger.info("APP_NOTIFICATION - response body {}", resp.getData());
                return resp.isSuccess();
			} catch (Exception ex) {
				logger.error("sendMarketingNotification:: something went wrong - error {}", ex.getMessage());
			}
		}
		return false;
	}
	
	public String sendSmsCollectedByiLogic(String serviceId, String phoneNumber, String orderCode, 
			String lostFoundAddress) {
		String message = msgService.getMessage("sms.return.iLogic",
				new Object[] { orderCode, lostFoundAddress }, this.getPreferredLocale());
		return this.sendSms(serviceId, phoneNumber, message);
	}
	
	public boolean sendEmailCollectedByiLogic(String email, String orderCode, String lostFoundAddress,
			String websiteDomain, boolean collectAtIlogic) {
		String uri = getURI(APP_NOTIFICATION);
		if (uri != null) {
			try {
				HttpHeaders headers = new HttpHeaders();
				headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);

     			MultiValueMap<String, String> map = new LinkedMultiValueMap<String, String>();
				map.add("toList", email);
				map.add("orderCode", orderCode);	
				map.add("lostFoundAddress", lostFoundAddress);	
				map.add("websiteDomain", websiteDomain);
				map.add("collectAtIlogic", Boolean.toString(collectAtIlogic));

				HttpEntity<MultiValueMap<String, String>> request = new HttpEntity<MultiValueMap<String, String>>(map,
						headers);
				String url = uri + "/system/mail/collectedByIlogic";
				logger.info("APP_NOTIFICATION - Send CollectedByiLogic email {} - orderCode {} - lostFoundAddress {} - collectAtIlogic {}",
						email, orderCode, lostFoundAddress, collectAtIlogic);
				ResponseEntity<ResponseWrapper> response = restTemplate.postForEntity(url, request,
						ResponseWrapper.class);

				logger.info("Response: {} ", response.getBody().getData());
				return response.getBody().isSuccess();
			} catch (Exception ex) {
				logger.error("Failed to send CollectedByiLogic email", ex);
			}
		}
		return false;
	}	
	
	private MileInfo getMileInfo(Bag bag, boolean isCurrent) {
		if(bag != null & !bag.getOrders().isEmpty()) {
			//Get Current Mile Info from first order of bag
			String orderCode = bag.getOrders().get(0);
			OrderBooking order = orderBookingRepo.findByOrderCode(orderCode);
			if(order != null) {
				if (isCurrent) {
					return order.getCurrentMileInfo();
				} else {
					return order.getNextMileInfo();
				}
				
			}
		}
		return null;
	}	
	
	private Long pickMoney(OrderBooking order, MileInfo currentMile){
		Long pickMoney = 0L;
		if (currentMile != null) {
			switch (currentMile.getMileType()) {
			case LAST_MILE:
				pickMoney = order.getCodAmount();
				if (!order.getPaidBySender()) { //Not yet paid total fee by Sender
					pickMoney += order.getTotalFee();
				}
				break;
			default: // First mile
				break;
			}
		} // FO		
		return pickMoney;
	}
	
	private String getContactName(String name){
		if (StringUtils.isEmpty(name)) {
			return AuthConstant.ILOGIC_SYSTEM;
		}
		return name;
	}
	private String getContactPhone(String phone){
		if (StringUtils.isEmpty(phone)) {
			return iLogicHotLine;
		}
		return phone;
	}
	private String getLevel2(String level1, String level2){
		if (StringUtils.isEmpty(level2)) {
			return level1;
		}
		return level2;
	}
	
	public boolean nearOvertime(Object orderId, String orderCode, Long estimatedHour, String username) {
		logger.info("nearOvertime:: orderId {} - orderCode {} - estimatedHour {} - username {}",
				orderId, orderCode, estimatedHour, username);
		
		String uri = getURI(APP_NOTIFICATION);
		if (uri != null) {
			try {
				Map<String, String> data = new HashMap<String, String>();
				data.put("type", "OVERTIME");
				data.put("key", String.valueOf(orderId));
				data.put("orderCode", orderCode);
				
				HttpEntity<Map<String, String>> request = 
						new HttpEntity<>(data);
				
				String url = uri + "/system/fcm/notify-data";
				
				UriComponentsBuilder queryParams = UriComponentsBuilder.fromHttpUrl(url)
                .queryParam("title", "iLogic")
                .queryParam("body", msgService.getMessage("fcm.overtime",
						new Object[] { orderCode, estimatedHour }, this.getPreferredLocale()))
                .queryParam("to", username);
				
				UriComponents builder = queryParams.build();
				
				logger.info("APP_NOTIFICATION - Notify overtime via FCM - url {} - data {}", 
						builder.toUriString(), this.gson.toJson(data));
				
				ResponseEntity<ResponseWrapper> responseEntity = restTemplate.exchange(
						builder.toUriString(), HttpMethod.POST, request, ResponseWrapper.class);
				
				ResponseWrapper resp = responseEntity.getBody();
				logger.info("APP_NOTIFICATION - Notify overtime via FCM - response body {}", resp.getData());
                return resp.isSuccess();
			} catch (Exception ex) {
				logger.error("nearOvertime:: something went wrong - error {}", ex.getMessage());
			}
		}
		return false;
	}
	
//	public boolean nearOvertime(Long orderId, String orderCode, Long estimatedHour, String username) {
//		String uri = getURI(APP_NOTIFICATION);
//		if (uri != null) {
//			try {
//				HttpHeaders headers = new HttpHeaders();
//				headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);
//
//				MultiValueMap<String, String> map = new LinkedMultiValueMap<String, String>();
//				map.add("body", msgService.getMessage("fcm.overtime",
//						new Object[] { orderCode, estimatedHour }, this.getPreferredLocale()));
//				map.add("title", "iLogic");
//				map.add("to", username);
//
//				HttpEntity<MultiValueMap<String, String>> request = new HttpEntity<MultiValueMap<String, String>>(
//						map, headers);
//				String url = uri + "/system/fcm/notify";
//				logger.info("APP_NOTIFICATION - Notify overtime via FCM - url {} - title {} - body {}", url,
//						map.getFirst("title"), map.getFirst("body"));
//				ResponseEntity<ResponseWrapper> response = restTemplate.postForEntity(url, request,
//						ResponseWrapper.class);
//
//				logger.info("FCM response: {} ", response.getBody().getData());
//				return response.getBody().isSuccess();
//
//			} catch (Exception ex) {
//				logger.error("Failed to notify FCM overtime", ex);
//			}
//		}
//		return false;
//	}
	
	public boolean sendLockerAlarm(String message, String mailGroup,
			String websiteDomain, String subject) {
		String uri = getURI(APP_NOTIFICATION);
		if (uri != null) {
			try {
				HttpHeaders headers = new HttpHeaders();
				headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);

				MultiValueMap<String, String> map = new LinkedMultiValueMap<String, String>();
				// map.add("emailType", EmailType.RESET_PWD_EMAIL.name());
				map.add("toList", mailGroup);
				map.add("message", message);
				map.add("websiteDomain", websiteDomain);
				map.add("subject", subject);

				HttpEntity<MultiValueMap<String, String>> request = new HttpEntity<MultiValueMap<String, String>>(map,
						headers);

				String url = uri + "/system/mail/alarm/locker";
				logger.info("APP_NOTIFICATION - Send locker alarm email - subject {} - content {} - mailGroup {}",
						subject, message, mailGroup);
				ResponseEntity<ResponseWrapper> response = restTemplate.postForEntity(url, request,
						ResponseWrapper.class);

				logger.info("Response: {} ", response.getBody().getData());
				return response.getBody().isSuccess();
			} catch (Exception ex) {
				logger.error("Failed to send locker alarm email", ex);
			}
		}
		return false;
	}
	
	public void notifySseEvent(String serviceId,
			String orderCode, OrderStatus orderStatus, String waybillNo,
			String secureCode, String otp,
			String hubCode, String hubName, String hubAddress) {
		String uri = getURI(APP_SSE);
		if (uri != null) {
			try {			
				String url = uri + "/notify";
				UriComponentsBuilder builder = UriComponentsBuilder.fromHttpUrl(url)
				        .queryParam("serviceId", serviceId)
				        .queryParam("orderCode", orderCode)
				        .queryParam("orderStatus", orderStatus.name());
				if (!StringUtils.isEmpty(waybillNo)) {
					builder = builder.queryParam("waybillNo", waybillNo);
				}
				if (!StringUtils.isEmpty(secureCode)) {
					builder = builder.queryParam("secureCode", secureCode);
				}
				if (!StringUtils.isEmpty(otp)) {
					builder = builder.queryParam("otp", otp);
				}
				if (!StringUtils.isEmpty(hubCode)) {
					builder = builder.queryParam("hubCode", hubCode);
				}
				if (!StringUtils.isEmpty(hubName)) {					
					builder = builder.queryParam("hubName", hubName);
				}
				if (!StringUtils.isEmpty(hubAddress)) {
					builder = builder.queryParam("hubAddress", hubAddress);
				}				
				logger.info("APP_SSE: Notify SSE event - URL {} -  Service ID {} - orderCode {} - orderStatus {} - secureCode {} - otp {}",
						 url, serviceId, orderCode, orderStatus, secureCode, otp);
			    ResponseEntity<String> response = restTemplate.getForEntity(
			    		builder.build().encode().toUri(), String.class);
				logger.info("Response: {} ", response);
			} catch (Exception ex) {
				logger.error("Failed to notify SSE event", ex);
			}
		}
	}
	
	public boolean sendBoxReservationEmail(String email, 
			String orderCode, String waybillNo, Hub hub, String websiteDomain) {
		String uri = getURI(APP_NOTIFICATION);
		if (uri != null) {
			try {
				HttpHeaders headers = new HttpHeaders();
				headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);

     			MultiValueMap<String, String> map = new LinkedMultiValueMap<String, String>();
				map.add("toList", email);
				map.add("orderCode", orderCode);	
				map.add("waybillNo", waybillNo != null ? waybillNo : "");	
				map.add("lockerCode", hub.getCode());	
				map.add("lockerName", hub.getName());	
				map.add("lockerAddress", hub.getLocation() != null ? hub.getLocation().getAddress() : "");
				map.add("websiteDomain", websiteDomain);
				
				HttpEntity<MultiValueMap<String, String>> request = new HttpEntity<MultiValueMap<String, String>>(map,
						headers);
				String url = uri + "/system/mail/reservedBox";
				logger.info("APP_NOTIFICATION - Send reservedBox email {} - orderCode {} - locker {} {}",
						email, orderCode, hub.getCode(), hub.getName());
				ResponseEntity<ResponseWrapper> response = restTemplate.postForEntity(url, request,
						ResponseWrapper.class);

				logger.info("Response: {} ", response.getBody().getData());
				return response.getBody().isSuccess();
			} catch (Exception ex) {
				logger.error("Failed to send reservedBox email {}", ex);
			}
		}
		return false;
	}
	public boolean sendPartnerOrderTrackingEmail(String email, String serviceName, 
			String orderCode, String orderStatus, String waybillNo, 
			String consigneeName, String consigneePhone,
			Hub hub, String attachmentName, String attachmentPath,
			String websiteDomain) {
		String uri = getURI(APP_NOTIFICATION);
		if (uri != null) {
			try {
				HttpHeaders headers = new HttpHeaders();
				headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);

     			MultiValueMap<String, String> map = new LinkedMultiValueMap<String, String>();
				map.add("toList", email);
				map.add("serviceName", serviceName);	
				map.add("orderCode", orderCode);
				map.add("orderStatus", orderStatus);
				map.add("waybillNo", waybillNo != null ? waybillNo : "");				
				map.add("consigneeName", consigneeName);	
				map.add("consigneePhone", consigneePhone);	
				map.add("websiteDomain", websiteDomain);
				map.add("attachmentName", attachmentName);
				map.add("attachmentPath", attachmentPath);
				if (hub != null) {
					logger.info("Hub {} - Lost & found address {}", hub.getCode(), hub.getLostFoundAddress());
					map.add("lostFoundAddress", hub.getLostFoundAddress());
					map.add("lockerCode", hub.getCode());	
					map.add("lockerName", hub.getName());	
					map.add("lockerAddress", hub.getLocation() != null ? hub.getLocation().getAddress() : "");
				}				
				
				HttpEntity<MultiValueMap<String, String>> request = new HttpEntity<MultiValueMap<String, String>>(map,
						headers);
				String url = uri + "/system/mail/partnerOrderTracking";
				logger.info("APP_NOTIFICATION - Send partnerOrderTracking {} email {} - orderCode {} - orderStatus {} - attachment name {} path {}",
						serviceName, email, orderCode, orderStatus, 
						attachmentName, attachmentPath);
				ResponseEntity<ResponseWrapper> response = restTemplate.postForEntity(url, request,
						ResponseWrapper.class);

				logger.info("Response: {} ", response.getBody().getData());
				return response.getBody().isSuccess();
			} catch (Exception ex) {
				logger.error("Failed to send partnerOrderTracking email {}", ex);
			}
		}
		return false;
	}
	
	public boolean sendOrderReportEmail(String serviceId, BaseOrderReportWrapper rpt) {
		String uri = getURI(APP_NOTIFICATION);
		if (uri != null) {
			try {
				HttpHeaders headers = new HttpHeaders();
				headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);

				String url = uri + "/system/mail/orderReport";
				logger.info("APP_NOTIFICATION - Send sendOrderReport email {} ", serviceId);
				ResponseWrapper response = 
						restTemplate.postForObject(url, rpt, ResponseWrapper.class);

				logger.info("Response: {} ", response.getData());
				return response.isSuccess();
			} catch (Exception ex) {
				logger.error("Failed to send sendOrderReport email {}", ex);
			}
		}
		return false;
	}
	
	public boolean noParcelTicket(String orderCode, Hub hub, Box box, String reporter,
			String reporterPhoneNo, String reporterPin, String reporterImage){
		logger.info("Submit noParcel CS ticket: orderCode {} ", orderCode);
		String summary = msgService.getMessage("lost_parcel",
				new Object[] {reporter, orderCode,  box.getCode(), hub.getCode(), hub.getLocation().getAddress()}, this.getPreferredLocale());
		String description = msgService.getMessage("lost_parcel_des",
				new Object[] { box.getCode(), box.getBoxSize(), hub.getName(), hub.getLocation().getAddress()}, this.getPreferredLocale());
		return this.submitTicket("LOCKER_ISSUE", "HIGH", summary, description, reporter,
				reporterPhoneNo, reporterPin, reporterImage);
	}
	
	public boolean submitTicket(
			String ticketType,
			String priority,
			String summary,
			String description,
			String reporter,
			String reporterPhoneNo,
			String reporterPin,
			String reporterImage) {
		String uri = getURI(APP_CS_TICKET);
		if (uri != null) {
			try {
				HttpHeaders headers = new HttpHeaders();
				headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);
				
				MultiValueMap<String, String> map = new LinkedMultiValueMap<String, String>();
				map.add("ticketType", ticketType);
				map.add("priority", priority);	
				map.add("summary", summary);
				map.add("description", description);
				map.add("reporter", reporter);
				map.add("reporterPhoneNo", reporterPhoneNo);
				map.add("reporterPin", reporterPin);
				map.add("reporterImage", reporterImage);
				
				HttpEntity<MultiValueMap<String, String>> request = new HttpEntity<MultiValueMap<String, String>>(map,
						headers);
				String url = uri + "/ticket";
				logger.info("APP_CS_TICKET: Submit CS ticket - url {} - ticket type {} - summary {} - description {} - reporter {}", 
						url, ticketType, summary, description, reporter);
				ResponseEntity<ResponseWrapper> response = restTemplate.postForEntity(url, request,
						ResponseWrapper.class);

				logger.info("Response: {} ", response.getBody().getData());
				return response.getBody().isSuccess();
			} catch (Exception ex) {
				logger.error("Failed to submit CS ticket {}", ex);
			}
		}
		return false;
	}
	
	public String sendSms(String serviceId, String phoneNumber, String message) {
		String uri = getURI(APP_NOTIFICATION);
		if (uri != null) {
			try {
				String url = uri + "/system/sms/msg";
				logger.info("APP_NOTIFICATION - Sending SMS - url {} - phoneNumber {} - message {}", 
						url, phoneNumber, message);
				MultiValueMap<String, String> map = new LinkedMultiValueMap<String, String>();
				map.add("phoneNumber", phoneNumber);
				map.add("msg", message);
				map.add("serviceId", serviceId);

				HttpEntity<MultiValueMap<String, String>> request = new HttpEntity<MultiValueMap<String, String>>(map,
						null);
				ResponseEntity<ResponseWrapper> response = restTemplate.postForEntity(url, request,
						ResponseWrapper.class);
				logger.info("SMS response: {} ", response.getBody().getData());
				if (!response.getBody().isSuccess()) {
					return AuthConstant.ERR_SMS_SEND;
				}
				return String.valueOf(response.getBody().getData());
			} catch (Exception ex) {
				logger.error("Failed to send SMS", ex);
			}
		}
		return AuthConstant.ERR_NOTIFICATION_APP;
	}
	
	public String[] readFtpData(String serviceId, 
			String host, String port, String username, String password, String source) {
		String uri = getURI(APP_FTP_CLIENT);
		if (uri != null) {
			try {
				HttpHeaders headers = new HttpHeaders();
				headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);
				
				FtpRequest ftpInfo = new FtpRequest();
				ftpInfo.setHost(host);
				ftpInfo.setPort(port);
				ftpInfo.setUsername(username);
				ftpInfo.setPassword(password);
				ftpInfo.setSource(source);

				String url = uri + "/download-file";
				logger.info("APP_FTP_CLIENT readFtpData: serviceId {} - host {} - port {} - source {}",
						serviceId, host, port, source);
				String[] response = 
						restTemplate.postForObject(url, ftpInfo, String[].class);

				logger.info("Response: #data records {} ", response != null ? response.length : "null");
				return response;
			} catch (Exception ex) {				
				logger.error("Failed to read FTP data", ex);
			}
		}
		return null;
	}
	
	public Locale getPreferredLocale() {
		return StringUtil.getPreferredLocale(language);
	}
	
	public String getURI(String appName) {
		InstanceInfo inst = this.getInstanceInfo(appName);
		String uri = null;
		if (inst != null) {
			uri = "http://" + inst.getIPAddr() + ":" + inst.getPort();
		}
		logger.info("URI of appName {} is {}", appName, uri);
		return uri;
	}

	public String getURIWithoutHttp(String appName) {
		InstanceInfo inst = this.getInstanceInfo(appName);
		String uri = null;
		if (inst != null) {
			uri = inst.getIPAddr() + ":" + inst.getPort();
		}
		logger.info("URI of appName {} is {}", appName, uri);
		return uri;
	}

	protected InstanceInfo getInstanceInfo(String appName) {
		Application application = eurekaClient.getApplication(appName);
		if ((application != null) && (application.getInstances().size() > 0)) {
			InstanceInfo instanceInfo = application.getInstances().get(0);
			return instanceInfo;
		}
		return null;
	}
	
	// PO dispatch begin
	public boolean dispatchDriverNew(String driverUserName, String orderCode, String content) {
		String uri = getURI(APP_NOTIFICATION);
		if (uri != null) {
			try {
				HttpHeaders headers = new HttpHeaders();
				headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);

				MultiValueMap<String, String> map = new LinkedMultiValueMap<String, String>();
				map.add("title", orderCode);
				map.add("body", content);
				map.add("to", driverUserName);

				HttpEntity<MultiValueMap<String, String>> request = new HttpEntity<MultiValueMap<String, String>>(
						map, headers);

				String url = uri + "/system/fcm/notify";
				logger.info(
						"APP_NOTIFICATION - Dispatching order via FCM - url {} ", url);
				ResponseWrapper resp = restTemplate.postForObject(
						url, request, ResponseWrapper.class);

				logger.info("FCM response body {} ", resp.getData());
                return resp.isSuccess();
			} catch (Exception ex) {
				logger.error("Failed to dispatch order info to driver {} via FCM", driverUserName, ex);
			}
		}
		return false;
	}
	// PO dispathc end
	
	public boolean sendStaticBoxTokenEmail(String email, String emailTemplate, 
			String otp, String qr, String hubInfo, String hubCode, String boxCode) {
		String uri = getURI(APP_NOTIFICATION);
		if (uri != null) {
			try {
				HttpHeaders headers = new HttpHeaders();
				headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);

				MultiValueMap<String, String> map = new LinkedMultiValueMap<String, String>();
				map.add("toList", email);
				map.add("otp", otp);
				map.add("qr", qr);
				map.add("emailTemplate", emailTemplate);
				map.add("websiteDomain", this.websiteDomain);
				map.add("hubInfo", hubInfo);
				map.add("hubCode", hubCode);
				map.add("boxCode", boxCode);
				
				HttpEntity<MultiValueMap<String, String>> request = new HttpEntity<MultiValueMap<String, String>>(map,
						headers);
				String url = uri + "/system/mail/static-token";
				logger.info("APP_NOTIFICATION - Send static box token email {} - emailTemplate {} - otp {} - orderCode {}", 
						email, emailTemplate, otp, qr);
				ResponseEntity<ResponseWrapper> response = restTemplate.postForEntity(url, request,
						ResponseWrapper.class);
				logger.info("Response: {} ", response.getBody().getData());
				return response.getBody().isSuccess();
			} catch (Exception ex) {
				logger.error("Failed to send box token email", ex);
			}
		}
		return false;
	}
	
	public String sendZaloMessage(
		String template, String phoneNumber, String otp, String orderCode, String placeName) {
		String uri = getURI(APP_NOTIFICATION);
		if (uri != null) {
			try {
				String url = uri + "/system/sms/zalo-msg";
				logger.info("APP_NOTIFICATION - sendZaloMessage - template {} - phoneNumber {} - otp {} - orderCode {} - placeName {}", 
						template, phoneNumber, otp, orderCode, placeName);
				MultiValueMap<String, String> map = new LinkedMultiValueMap<String, String>();
				map.add("template", template);
				map.add("phoneNumber", phoneNumber);
				map.add("otp", otp);
				map.add("orderCode", orderCode);
				map.add("placeName", placeName);
				
				HttpEntity<MultiValueMap<String, String>> request = new HttpEntity<MultiValueMap<String, String>>(map,
						null);
				ResponseEntity<ResponseWrapper> response = restTemplate.postForEntity(url, request,
						ResponseWrapper.class);
				logger.info("sendZaloMessage response: {} ", response.getBody().getData());
				if (!response.getBody().isSuccess()) {
					return AuthConstant.ERR_SMS_SEND;
				}
				return String.valueOf(response.getBody().getData());
			} catch (Exception ex) {
				logger.error("Failed to send Zalo Message", ex);
			}
		}
		return AuthConstant.ERR_NOTIFICATION_APP;
	}
	
	public String sendZaloRemindMessage(
			String template, String phoneNumber, String otp, String orderCode, String placeName, String latestDate) {
			String uri = getURI(APP_NOTIFICATION);
			if (uri != null) {
				try {
					String url = uri + "/system/sms/zalo-remind-msg";
					logger.info("APP_NOTIFICATION - sendZaloMessage - template {} - phoneNumber {} - otp {} - orderCode {} - placeName {}", 
							template, phoneNumber, otp, orderCode, placeName);
					MultiValueMap<String, String> map = new LinkedMultiValueMap<String, String>();
					map.add("template", template);
					map.add("phoneNumber", phoneNumber);
					map.add("otp", otp);
					map.add("orderCode", orderCode);
					map.add("placeName", placeName);
					map.add("latestDate", latestDate);
					
					HttpEntity<MultiValueMap<String, String>> request = new HttpEntity<MultiValueMap<String, String>>(map,
							null);
					ResponseEntity<ResponseWrapper> response = restTemplate.postForEntity(url, request,
							ResponseWrapper.class);
					logger.info("sendZaloMessage response: {} ", response.getBody().getData());
					if (!response.getBody().isSuccess()) {
						return AuthConstant.ERR_SMS_SEND;
					}
					return String.valueOf(response.getBody().getData());
				} catch (Exception ex) {
					logger.error("Failed to send Zalo Message", ex);
				}
			}
			return AuthConstant.ERR_NOTIFICATION_APP;
		}
}
