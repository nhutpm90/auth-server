package com.ilogic.microservices.auth.service.externalorder;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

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

import com.google.gson.Gson;
import com.ilogic.microservices.auth.model.audit.ActionTracking;
import com.ilogic.microservices.auth.model.audit.ExternalOrderTrackingApi;
import com.ilogic.microservices.auth.model.audit.ExternalOrderTrackingType;
import com.ilogic.microservices.auth.model.audit.ExternalOrderTriggerResult;
import com.ilogic.microservices.auth.model.audit.ExternalOrderTriggerType;
import com.ilogic.microservices.auth.model.order.OrderBooking;
import com.ilogic.microservices.auth.repo.externalorder.ExternalOrderTrackingApiRepo;
import com.ilogic.microservices.auth.util.StringUtil;
import com.ilogic.microservices.model.audit.ActionType;

@Service
public class ExternalOrderTrackingApiService {

	private static Logger logger = LoggerFactory.getLogger(ExternalOrderTrackingApiService.class);

	@PersistenceContext
	EntityManager em;
	
	@Autowired
	private ExternalOrderTrackingApiRepo externalOrderTrackingApiRepo;
	
	@Autowired
	private Gson gs;
	
	public ExternalOrderTrackingApi trackPartnerApi(OrderBooking ord, ExternalOrderTriggerType triggerType, ExternalOrderTriggerResult result) {
		return this.trackPartnerApi(ord, triggerType, result, null, null, null, null);
	}
	
	public ExternalOrderTrackingApi trackPartnerApi(OrderBooking ord, 
			ExternalOrderTriggerType triggerType, ExternalOrderTriggerResult result, String request, String response, String error, Long apiId) {
//		logger.info("DEBUG::trackPartnerApi::{}-{}::track:: orderCode {} - triggerType {} - result {}", 
//				ord.getCreatedBy(), ord.getPartnerWaybill(), ord.getOrderCode(), triggerType, result);
		try {
			String orderCode = ord.getOrderCode();
			ExternalOrderTrackingApi externalOrderTrackingApi = this.partnerApiStatus(ord, triggerType);
			if(externalOrderTrackingApi == null) {
				externalOrderTrackingApi = new ExternalOrderTrackingApi();
				externalOrderTrackingApi.setOrderCode(orderCode);
				externalOrderTrackingApi.setTrackingType(ExternalOrderTrackingType.TRIGGER_PARTER_API);
				externalOrderTrackingApi.setTriggerType(triggerType);
				externalOrderTrackingApi.setServiceId(ord.getCreatedBy());
				externalOrderTrackingApi.setWaybill(ord.getPartnerWaybill());
			}
			if(request != null) {
				externalOrderTrackingApi.setRequest(request);
			}
			if(response != null) {
				externalOrderTrackingApi.setResponse(response);
			}
			if(error != null) {
				externalOrderTrackingApi.setError(error);
			}
			if(result != null) {
				externalOrderTrackingApi.setTriggerResult(result);
			}
			if(apiId != null) {
				externalOrderTrackingApi.setApiId(apiId);
			}
			externalOrderTrackingApi.setUpdated(new Date());
			return this.externalOrderTrackingApiRepo.save(externalOrderTrackingApi);
		} catch(Exception ex) {
			logger.error("trackPartnerApi:: ex {}", ex.getMessage());
		}
		return null;
	}
	
	public ExternalOrderTrackingApi partnerApiStatus(OrderBooking ord, ExternalOrderTriggerType triggerType) {
		return this.partnerApiStatus(ord.getOrderCode(), triggerType);
	}
	
	public ExternalOrderTrackingApi partnerApiStatus(String orderCode, ExternalOrderTriggerType triggerType) {
		ExternalOrderTrackingApi ret = null;
		try {
			List<ExternalOrderTrackingApi> trackings = 
					this.externalOrderTrackingApiRepo.findTrackingApi(orderCode, 
					ExternalOrderTrackingType.TRIGGER_PARTER_API, triggerType);
			
			logger.info("partnerApiStatus:: data {}", this.gs.toJson(trackings));
			if(trackings != null && !trackings.isEmpty()) {
				ret = trackings.get(0);
			}
		} catch(Exception ex) {
			logger.error("trackPartnerApiStatus:: ex {}", ex.getMessage());
		}
//		logger.info("DEBUG::trackPartnerApi::{}-{}::status:: orderCode {} - triggerType {} - ret {}", 
//				ord.getCreatedBy(), ord.getPartnerWaybill(), ord.getOrderCode(), triggerType, this.gs.toJson(ret));
		return ret;
	}
	
	public List<ExternalOrderTrackingApi> filterTrackingApi(String serviceId, String orderCode, 
			ExternalOrderTriggerType triggerType, ExternalOrderTriggerResult triggerResult, 
			String orderBy, int page, int size) {
		logger.info("filterTrackingApi: serviceId {} - page {} - size {}", serviceId, page, size);
		final CriteriaBuilder cb = em.getCriteriaBuilder();
		final CriteriaQuery<ExternalOrderTrackingApi> query = cb.createQuery(ExternalOrderTrackingApi.class);
		final Root<ExternalOrderTrackingApi> root = query.from(ExternalOrderTrackingApi.class);
		List<Predicate> conditions = new ArrayList<Predicate>();
		
		if (!StringUtils.isEmpty(serviceId)) {
			conditions.add(cb.equal(root.get("serviceId"), serviceId));
		}
		
		if (!StringUtils.isEmpty(orderCode)) {
			conditions.add(cb.or(
								cb.equal(root.get("orderCode"), orderCode),
								cb.equal(root.get("waybill"), orderCode))
							);
		}
		
		if (!StringUtils.isEmpty(triggerType)) {
			conditions.add(cb.equal(root.get("triggerType"), triggerType));
		}
		
		if (!StringUtils.isEmpty(triggerResult)) {
			conditions.add(cb.equal(root.get("triggerResult"), triggerResult));
		}

		query.where(cb.and(conditions.toArray(new Predicate[0]))).orderBy(
				cb.desc(root.get(orderBy)));
		if (page >= 0 && size > 0) {
			return em.createQuery(query)
					.setFirstResult((page) * size).setMaxResults(size)
					.getResultList();
		} else {
			return em.createQuery(query).getResultList();
		}
	}
	
	public void trackSubmitOrder(String serviceId, String partnerWaybill, 
			String request, String response, String error, ExternalOrderTriggerResult triggerResult) {
		try {
			ExternalOrderTrackingApi externalOrderTrackingApi = new ExternalOrderTrackingApi();
			externalOrderTrackingApi.setTrackingType(ExternalOrderTrackingType.SUBMIT_ORDER);
			externalOrderTrackingApi.setServiceId(serviceId);
			externalOrderTrackingApi.setWaybill(partnerWaybill);
			externalOrderTrackingApi.setRequest(request);
			externalOrderTrackingApi.setResponse(response);
			externalOrderTrackingApi.setError(error);
			externalOrderTrackingApi.setTriggerResult(triggerResult);
			this.externalOrderTrackingApiRepo.save(externalOrderTrackingApi);
		} catch(Exception ex) {
			logger.error("trackSubmitOrder:: ex {}", ex.getMessage());
		}
	}
}