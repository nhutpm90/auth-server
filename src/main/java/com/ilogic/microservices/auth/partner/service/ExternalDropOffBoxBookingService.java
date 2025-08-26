package com.ilogic.microservices.auth.partner.service;

import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import javax.persistence.criteria.CriteriaBuilder;
import javax.persistence.criteria.CriteriaQuery;
import javax.persistence.criteria.Join;
import javax.persistence.criteria.Predicate;
import javax.persistence.criteria.Root;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import com.google.gson.Gson;
import com.ilogic.microservices.auth.model.BoxActionType;
import com.ilogic.microservices.auth.model.BoxSize;
import com.ilogic.microservices.auth.model.BoxToken;
import com.ilogic.microservices.auth.model.Contact;
import com.ilogic.microservices.auth.model.Hub;
import com.ilogic.microservices.auth.model.HubType;
import com.ilogic.microservices.auth.model.common.SortingOption;
import com.ilogic.microservices.auth.model.external.ExternalApiKey;
import com.ilogic.microservices.auth.model.external.ExternalOrderBooking;
import com.ilogic.microservices.auth.model.external.ExternalOrderPartial;
import com.ilogic.microservices.auth.model.external.ExternalTrackingState;
import com.ilogic.microservices.auth.model.external.wrapper.ExternalBoxBookingWrapper;
import com.ilogic.microservices.auth.model.order.GoodsCategory;
import com.ilogic.microservices.auth.model.order.OrderBooking;
import com.ilogic.microservices.auth.model.order.ParcelDimension;
import com.ilogic.microservices.auth.model.payment.PaymentMethod;
import com.ilogic.microservices.auth.model.payment.PaymentType;
import com.ilogic.microservices.auth.model.route.Location;
import com.ilogic.microservices.auth.model.wrapper.BookingDetailWrapper;
import com.ilogic.microservices.auth.model.wrapper.BoxTokenWrapper;
import com.ilogic.microservices.auth.model.wrapper.OrderWrapper;
import com.ilogic.microservices.auth.repo.BoxTokenRepo;
import com.ilogic.microservices.auth.repo.externalapikey.ExternalApiKeyRepo;
import com.ilogic.microservices.auth.repo.externalorder.ExternalOrderPartialRepo;
import com.ilogic.microservices.auth.repo.order.OrderBookingRepo;
import com.ilogic.microservices.auth.repo.order.PaymentMethodRepo;
import com.ilogic.microservices.auth.repo.secure.SecretKeyRepo;
import com.ilogic.microservices.auth.service.BoxService;
import com.ilogic.microservices.auth.service.BoxTokenService;
import com.ilogic.microservices.auth.service.ContactService;
import com.ilogic.microservices.auth.service.HubService;
import com.ilogic.microservices.auth.service.KeyService;
import com.ilogic.microservices.auth.service.LocationService;
import com.ilogic.microservices.auth.service.OrderBookingService;
import com.ilogic.microservices.auth.service.SecretKeyService;
import com.ilogic.microservices.auth.service.booking.BookingService;
import com.ilogic.microservices.auth.service.exception.BoxException;
import com.ilogic.microservices.auth.service.exception.OrderException;
import com.ilogic.microservices.auth.service.externalapikey.ExternalApiKeyService;
import com.ilogic.microservices.auth.service.externalorder.ExternalOrderBookingService;
import com.ilogic.microservices.auth.service.externalorder.ExternalOrderTrackingService;
import com.ilogic.microservices.auth.util.AuthConstant;
import com.ilogic.microservices.auth.util.DateUtil;
import com.ilogic.microservices.auth.util.SecurityUtil;
import com.ilogic.microservices.model.order.OrderStatus;
import com.ilogic.microservices.model.order.OrderType;

@Service
public class ExternalDropOffBoxBookingService {
	// The logger
	private static Logger logger = LoggerFactory.getLogger(ExternalDropOffBoxBookingService.class);
	
	@PersistenceContext
	private EntityManager em;
	
	@Autowired
	private ExternalApiKeyService externalApiKeyService;
	
	@Autowired
	private ExternalOrderPartialRepo externalOrderPartialRepo;
	
	@Autowired
	private BookingService bookingService;
	
	@Autowired
	private OrderBookingService orderBookingService;
	
	@Autowired
	private BoxTokenRepo boxTokenRepo;
	
	@Autowired
	private Gson gs;
	
	public ExternalOrderPartial createExternalOrderBookingPartial(String apiKey, String waybill, OrderType orderType,
			String consigneePhone, String consigneeEmail, String hubCode) throws OrderException {
		return this.createExternalOrderBookingPartial(apiKey, waybill, orderType, consigneePhone, consigneeEmail,
				hubCode, 0L);
	}
	
	public ExternalOrderPartial createExternalOrderBookingPartial(String apiKey, String waybill, OrderType orderType,
			String consigneePhone, String consigneeEmail, String hubCode, Long codAmount) throws OrderException {
		ExternalOrderPartial externalOrderPartial = null;
		ExternalApiKey externalApiKey = this.externalApiKeyService.findByApiKey(apiKey);
		if(externalApiKey == null) {
			logger.error("DEBUG::submitOrderBookingPartial::{}::submit:: not found api {}", waybill, apiKey);
			throw new OrderException(AuthConstant.ERR_APIKEY_NOT_FOUND);
		}
		
		// debug code begin
//		if(orderType == OrderType.RETURN_BOX_BOOKING) {
//			List<String> autoHubCodes = externalApiKey.getAutoHubCodes();
//			if(autoHubCodes != null && autoHubCodes.contains(hubCode)) {
//				orderType = OrderType.MULTI_ORDER_BOX_BOOKING;
//			}
//		}
		// debug code end
		
		if(StringUtils.isEmpty(consigneePhone.trim())) {
			logger.error("DEBUG::submitOrderBookingPartial::{}::submit:: phone is empty {}", waybill, consigneePhone);
			throw new OrderException(AuthConstant.ERR_ORDER_INVALID_RECIPIENT);
		}
		
		String serviceId = externalApiKey.getServiceId();
		externalOrderPartial = this.externalOrderPartialRepo.findByWaybillAndOrderType(waybill, orderType);
		if(externalOrderPartial == null) {
			externalOrderPartial = new ExternalOrderPartial();
		} else if(externalOrderPartial != null && externalOrderPartial.getOrderStatus() != OrderStatus.BOX_BOOKING_CANCELLED) {
			logger.error("DEBUG::submitOrderBookingPartial::{}::submit:: duplicated waybill - serviceId {} - orderType {}", 
					waybill, serviceId, orderType);
			throw new OrderException(AuthConstant.ERR_WAYBILL_DUPLICATED);
		}
		
		externalOrderPartial.setWaybill(waybill);
		externalOrderPartial.setOrderType(orderType);
		externalOrderPartial.setOrderStatus(OrderStatus.BOX_BOOKING_SUBMITTED);
		externalOrderPartial.setServiceId(serviceId);
		externalOrderPartial.setConsigneePhone(consigneePhone);
		externalOrderPartial.setConsigneeEmail(consigneeEmail);
		externalOrderPartial.setHubCode(hubCode);
		externalOrderPartial.setCodAmount(codAmount);
		externalOrderPartial = this.externalOrderPartialRepo.save(externalOrderPartial);
		logger.info("DEBUG::submitOrderBookingPartial::{}::submit:: serviceId {} - orderType {} - consigneePhone {} - consigneeEmail {}", 
				waybill, serviceId, orderType, consigneePhone, consigneeEmail);
		return externalOrderPartial;
	}
	
	public ExternalOrderPartial cancelOrder(String apiKey, String waybill, OrderType orderType) throws OrderException {
		Boolean result = false;
		ExternalApiKey externalApiKey = this.externalApiKeyService.findByApiKey(apiKey);
		if(externalApiKey == null) {
			logger.error("DEBUG::cancelOrder::{}::cancel:: not found api {}", waybill, apiKey);
			throw new OrderException(AuthConstant.ERR_APIKEY_NOT_FOUND);
		}
		
		String serviceId = externalApiKey.getServiceId();
		ExternalOrderPartial externalOrderPartial = this.externalOrderPartialRepo.findByWaybillAndOrderType(waybill, orderType);
		if(externalOrderPartial == null) {
			logger.error("DEBUG::cancelOrder::{}::cancel:: order not found - serviceId {} - orderType {}", 
					waybill, serviceId, orderType);
			throw new OrderException(AuthConstant.ERR_ORDER_NOT_FOUND);
		} else if(externalOrderPartial.getOrderStatus() != OrderStatus.BOX_BOOKING_SUBMITTED) {
			logger.error("DEBUG::cancelOrder::{}::cancel:: invalid order status - serviceId {} - orderStatus {}", 
					waybill, serviceId, externalOrderPartial.getOrderStatus());
			throw new OrderException(AuthConstant.ERR_ORDER_INVALID_STATUS);
		}
		
		externalOrderPartial.setOrderStatus(OrderStatus.BOX_BOOKING_CANCELLED);
		externalOrderPartial.setUpdated(new Date());
		
		externalOrderPartial = this.externalOrderPartialRepo.save(externalOrderPartial);
		logger.info("DEBUG::cancelOrder::{}::cancel:: serviceId {} - orderType {} - result {}", 
				waybill, serviceId, orderType, result);
		return externalOrderPartial;
	}
	
	public ExternalOrderPartial updateOrderInfo(String apiKey, String waybill, OrderType orderType,
			String consigneePhone, String consigneeEmail, String hubCode, Long codAmount) throws OrderException {
		ExternalOrderPartial externalOrderPartial = null;
		ExternalApiKey externalApiKey = this.externalApiKeyService.findByApiKey(apiKey);
		if(externalApiKey == null) {
			logger.error("DEBUG::updateOrderInfo::{}:: not found api {}", waybill, apiKey);
			throw new OrderException(AuthConstant.ERR_APIKEY_NOT_FOUND);
		}
		
		String serviceId = externalApiKey.getServiceId();
		externalOrderPartial = this.externalOrderPartialRepo.findByWaybillAndOrderType(waybill, orderType);
		if(externalOrderPartial == null) {
			logger.error("DEBUG::updateOrderInfo::{}:: order not found - serviceId {} - orderType {}", 
					waybill, serviceId, orderType);
			throw new OrderException(AuthConstant.ERR_ORDER_NOT_FOUND);
		}
		
		if(!StringUtils.isEmpty(consigneePhone)) {
			externalOrderPartial.setConsigneePhone(consigneePhone);
		}
		if(!StringUtils.isEmpty(consigneeEmail)) {
			externalOrderPartial.setConsigneeEmail(consigneeEmail);
		}
		if(!StringUtils.isEmpty(hubCode)) {
			externalOrderPartial.setHubCode(hubCode);
		}
		if(!StringUtils.isEmpty(codAmount)) {
			externalOrderPartial.setCodAmount(codAmount);
		}
		
		if(externalOrderPartial.getOrderStatus() == OrderStatus.BOX_BOOKING_AT_HUB_FOR_COLLECTION
				|| externalOrderPartial.getOrderStatus() == OrderStatus.BOX_BOOKING_DELIVERY_FAIL) {
			// update token phone number
			OrderBooking booking = externalOrderPartial.getExternalOrderBooking().getOrderBooking();

			booking = this.bookingService.setContact(booking, 
					externalOrderPartial.getConsigneePhone(), externalOrderPartial.getConsigneePhone(), 
					externalOrderPartial.getConsigneeEmail(), "", false);
			
			List<BoxToken> pickupTokens = this.boxTokenRepo.getBoxTokenByOrderCode(BoxActionType.PICKUP, booking.getOrderCode());
			if(pickupTokens != null && !pickupTokens.isEmpty()) {
				BoxToken pickupToken = pickupTokens.get(0);
				pickupToken.setPhoneNumber(externalOrderPartial.getConsigneePhone());
				this.boxTokenRepo.save(pickupToken);
			}
		}
		externalOrderPartial = this.externalOrderPartialRepo.save(externalOrderPartial);
		logger.info("DEBUG::updateOrderInfo::{}:: serviceId {} - orderType {} - consigneePhone {} - consigneeEmail {}", 
				waybill, serviceId, orderType, consigneePhone, consigneeEmail);
		return externalOrderPartial;
	}
}
