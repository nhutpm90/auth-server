package com.ilogic.microservices.auth.service.externalorder;

import java.text.ParseException;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;


import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;


import com.ilogic.microservices.auth.model.audit.OrderTracking;
import com.ilogic.microservices.auth.model.external.ExternalOrderBooking;
import com.ilogic.microservices.auth.model.external.ExternalOrderTracking;
import com.ilogic.microservices.auth.model.external.ExternalTrackingState;
import com.ilogic.microservices.auth.model.external.wrapper.ExternalTrackingOrderWrapper;
import com.ilogic.microservices.auth.model.external.wrapper.ExternalTrackingWrapper;
import com.ilogic.microservices.auth.model.wrapper.TrackingNotificationWrapper;
import com.ilogic.microservices.auth.repo.externalorder.ExternalOrderTrackingRepo;
import com.ilogic.microservices.auth.service.audit.OrderTrackingService;
import com.ilogic.microservices.auth.service.exception.ApiKeyException;
import com.ilogic.microservices.auth.service.exception.TrackingException;
import com.ilogic.microservices.auth.service.externalapikey.ExternalApiKeyService;
import com.ilogic.microservices.auth.util.AuthConstant;
import com.ilogic.microservices.auth.util.DateUtil;

@Service
public class ExternalOrderTrackingService {
	
	private static Logger logger = LoggerFactory.getLogger(ExternalOrderTrackingService.class);
	
	@Autowired
	private ExternalApiKeyService apiKeyService;
	
	@Autowired
	ExternalOrderTrackingRepo externalOrderTrackingRepo;
	
	@Autowired
	OrderTrackingService orderTrackingService;
	
	public ExternalOrderTracking findByOrderCode(String orderCode) {
		return externalOrderTrackingRepo.findByOrderCode(orderCode);
	}
	
	public ExternalOrderTracking findByTrackingNumber(String trackingNumber) {
		return externalOrderTrackingRepo.findByTrackingNumber(trackingNumber);
	}
	
	public List<ExternalOrderTracking> findByServiceId(String serviceId, PageRequest page) {
		return externalOrderTrackingRepo.findByServiceId(serviceId, page);
	}
	
	public List<ExternalOrderTracking> findByTrackingCode(String trackingCode, Sort sort) {
		return externalOrderTrackingRepo.findByTrackingCode(trackingCode, sort);
	}
	
	public ExternalOrderTracking track(ExternalOrderBooking externalOrderBooking, 
			ExternalTrackingState trackingState) {
		String orderCode = externalOrderBooking.getOrderBooking().getOrderCode();
		ExternalOrderTracking externalOrderTracking = externalOrderTrackingRepo.findByOrderCode(orderCode);
		if (externalOrderTracking == null) {
			externalOrderTracking = new ExternalOrderTracking();
			externalOrderTracking.setServiceId(externalOrderBooking.getServiceId());
			externalOrderTracking.setTrackingCode(externalOrderBooking.getTrackingCode());
			externalOrderTracking.setOrderCode(orderCode);
			externalOrderTracking.generateTrackingNumber();
		} 
		externalOrderTracking.setTrackingState(trackingState);
		externalOrderTracking = externalOrderTrackingRepo.save(externalOrderTracking);
		return externalOrderTracking;
	}
	
	public ExternalTrackingWrapper trackByTrackingNumber(String apiKey, String trackingNumber) 
			throws ApiKeyException, TrackingException {		
		ExternalOrderTracking externalOrderTracking = this.findByTrackingNumber(trackingNumber);
		if (externalOrderTracking == null) {
			throw new TrackingException(AuthConstant.ERR_TRACKING_NOT_FOUND);
		}
		if (!apiKeyService.sameServiceId(apiKey, externalOrderTracking.getServiceId())) {
			throw new ApiKeyException(AuthConstant.ERR_NOPERMISSION);
		}
		String orderCode = externalOrderTracking.getOrderCode();
		if (StringUtils.isEmpty(orderCode)) {
			throw new TrackingException(AuthConstant.ERR_ORDER_NOT_FOUND);
		}
		return this.wrapTracking(externalOrderTracking);
	}
	
	public ExternalTrackingWrapper trackByOrderCode(String apiKey, String orderCode) 
			throws ApiKeyException, TrackingException {		
		ExternalOrderTracking externalOrderTracking = this.findByOrderCode(orderCode);
		if (externalOrderTracking == null) {
			throw new TrackingException(AuthConstant.ERR_ORDER_NOT_FOUND);
		}
		if (!apiKeyService.sameServiceId(apiKey, externalOrderTracking.getServiceId())) {
			throw new ApiKeyException(AuthConstant.ERR_NOPERMISSION);
		}
		return this.wrapTracking(externalOrderTracking);
	}
	
	public ExternalTrackingWrapper trackByTrackingCode(String apiKey, String trackingCode) 
			throws ApiKeyException, TrackingException {
		Sort cri = new Sort(Sort.Direction.ASC, "orderCode");
		List<ExternalOrderTracking> retList = this.findByTrackingCode(trackingCode, cri);
		if ((retList == null) || (retList.size() == 0)){
			throw new TrackingException(AuthConstant.ERR_TRACKING_NOT_FOUND);
		}
		ExternalOrderTracking firstTracking = retList.get(0);
		String serviceId = firstTracking.getServiceId();
		if (!apiKeyService.sameServiceId(apiKey, serviceId)) {
			throw new ApiKeyException(AuthConstant.ERR_NOPERMISSION);
		}
		List<OrderTracking> trackings = new ArrayList<OrderTracking>();
		for (ExternalOrderTracking ext : retList) {
			List<OrderTracking> lst = orderTrackingService.findByOrderCode(ext.getOrderCode(), true);
			trackings.addAll(lst);
		}
		return new ExternalTrackingWrapper(serviceId, trackingCode, trackings);
	}
	
	private ExternalTrackingWrapper wrapTracking(ExternalOrderTracking externalOrderTracking) {
		List<OrderTracking> trackings = orderTrackingService.findByOrderCode(
				externalOrderTracking.getOrderCode(), true);
		return new ExternalTrackingWrapper(externalOrderTracking.getServiceId(), 
				externalOrderTracking.getTrackingCode(), trackings);
	}
	
	public void updateExternalTrackingOrder(ExternalTrackingOrderWrapper trackingOrderWrapper, ExternalOrderTracking externalOrderTracking) {
		if(!StringUtils.isEmpty(trackingOrderWrapper.getNote())) {
			externalOrderTracking.setNote(trackingOrderWrapper.getNote());
		}
		if(!StringUtils.isEmpty(trackingOrderWrapper.getTitle())) {
			externalOrderTracking.setTitle(trackingOrderWrapper.getTitle());
		}
		if(trackingOrderWrapper.getExpectedDelivery() != null) {
			try {
				Date expectedDeliveryDate = DateUtil.convertDateTime("VN", trackingOrderWrapper.getExpectedDelivery());
				externalOrderTracking.setExpectedDelivery(expectedDeliveryDate);
			} catch (ParseException e) {
				logger.info("Expected Delivery of " + trackingOrderWrapper + "can not parsed!");
			}
		}
		externalOrderTracking.setUpdated(new Date());
		externalOrderTrackingRepo.save(externalOrderTracking);
	}
	
	public void updateNotificationExternalTrackingOrder(TrackingNotificationWrapper trackingOrderWrapper, ExternalOrderTracking externalOrderTracking) {
		if(trackingOrderWrapper.getEmails() != null &&
				trackingOrderWrapper.getEmails().length > 0) {
			externalOrderTracking.setEmails(trackingOrderWrapper.getEmails());
		}
		if(trackingOrderWrapper.getSmses() != null &&
				trackingOrderWrapper.getSmses().length > 0) {
			externalOrderTracking.setSmses(trackingOrderWrapper.getSmses());
		}
		externalOrderTracking.setUpdated(new Date());
		externalOrderTrackingRepo.save(externalOrderTracking);
	}
	
	public TrackingNotificationWrapper wrapTrackingNotification(ExternalOrderTracking externalOrderTracking) {
		TrackingNotificationWrapper notificationWrapper = new TrackingNotificationWrapper();
		notificationWrapper.setTrackingNumber(externalOrderTracking.getTrackingNumber());
		notificationWrapper.setEmails(externalOrderTracking.getEmails());
		notificationWrapper.setSmses(externalOrderTracking.getSmses());
		return notificationWrapper;
	}
}
