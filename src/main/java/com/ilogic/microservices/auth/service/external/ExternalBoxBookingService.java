package com.ilogic.microservices.auth.service.external;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Calendar;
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

import org.mortbay.log.Log;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import com.google.gson.Gson;
import com.ilogic.microservices.auth.model.Box;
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
import com.ilogic.microservices.auth.model.operation.OrderReport;
import com.ilogic.microservices.auth.model.order.GoodsCategory;
import com.ilogic.microservices.auth.model.order.OrderBooking;
import com.ilogic.microservices.auth.model.order.ParcelDimension;
import com.ilogic.microservices.auth.model.payment.PaymentMethod;
import com.ilogic.microservices.auth.model.payment.PaymentType;
import com.ilogic.microservices.auth.model.route.Location;
import com.ilogic.microservices.auth.model.wrapper.BookingDetailWrapper;
import com.ilogic.microservices.auth.model.wrapper.BoxTokenWrapper;
import com.ilogic.microservices.auth.model.wrapper.OrderWrapper;
import com.ilogic.microservices.auth.partner.service.ExternalBoxTokenUtilsService;
import com.ilogic.microservices.auth.repo.externalapikey.ExternalApiKeyRepo;
import com.ilogic.microservices.auth.repo.externalorder.ExternalOrderPartialRepo;
import com.ilogic.microservices.auth.repo.order.OrderBookingRepo;
import com.ilogic.microservices.auth.repo.order.PaymentMethodRepo;
import com.ilogic.microservices.auth.repo.secure.SecretKeyRepo;
import com.ilogic.microservices.auth.service.BoxService;
import com.ilogic.microservices.auth.service.BoxTokenService;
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
import com.ilogic.microservices.auth.service.operation.OrderReportService;
import com.ilogic.microservices.auth.util.AuthConstant;
import com.ilogic.microservices.auth.util.DateUtil;
import com.ilogic.microservices.model.order.OrderStatus;
import com.ilogic.microservices.model.order.OrderType;

import java.time.LocalDate;
import java.time.ZoneId;

@Service
public class ExternalBoxBookingService {
	// The logger
	private static Logger logger = LoggerFactory.getLogger(ExternalBoxBookingService.class);
	
	@PersistenceContext
	private EntityManager em;
	
	@Value("${secretKey.length}")
	private int secretKeyLength;	
	
	@Autowired
	private ExternalHubService externalHubService;
	
	@Autowired
	private ExternalApiKeyService apiKeyService;

	@Autowired
	private KeyService keyService;
	
	@Autowired
	private BookingService bookingService;	
	
	@Autowired
	private OrderBookingService orderBookingService;

	@Autowired
	private ExternalOrderBookingService externalOrderBookingService;	
	
	@Autowired
	private ExternalOrderTrackingService externalOrderTrackingService;
		
	@Autowired
	private HubService hubService;
	
	@Autowired
	private BoxService boxService;
	
	@Autowired
	private BoxTokenService boxTokenService;
	
	@Autowired
	private PaymentMethodRepo paymentMethodRepo;
	
	@Autowired
	private LocationService locationService;	
	
	@Autowired
	private SecretKeyService secretKeyService;
	
	@Autowired
	private OrderBookingRepo orderBookingRepo;
	
	@Autowired
	private ExternalOrderPartialRepo externalOrderPartialRepo;
	
	@Autowired
	private ExternalApiKeyService externalApiKeyService;
	
	@Autowired
	private ExternalApiKeyRepo apiKeyRepo;
	
	@Autowired
	private OrderBookingService orderService;
	
	@Autowired
	private SecretKeyRepo secretKeyRepo;
	
	@Autowired
	private ExternalBoxTokenUtilsService externalBoxTokenUtilsService;
	
	@Autowired
	private Gson gs;
	
	@Autowired
	private OrderReportService orderReportService;
	
	public ExternalBoxBookingWrapper cancelBooking(
			String apiKey, String waybillNo, String reason) 
			throws OrderException {
		ExternalApiKey keyInfo = apiKeyService.findByApiKey(apiKey);
		logger.info("Service Id {} cancelBooking: waybillNo {}",
				keyInfo.getServiceId(), waybillNo);
		OrderBooking booking = orderBookingService.findWaybillNo(keyInfo.getServiceId(), waybillNo);
		booking = bookingService.cancelBooking(booking, reason);
		externalOrderBookingService.notifySseEvent(booking, false);
		return new ExternalBoxBookingWrapper(
				keyInfo, "", booking, booking.getCategory(), booking.getParcelSize(), null, null);	
	}
	
	public boolean isSameDate(Date createdDate, Date currentDate) {    
	    if (createdDate == null || currentDate == null) return false;

	    LocalDate createdLocalDate = createdDate.toInstant()
	                                            .atZone(ZoneId.systemDefault())
	                                            .toLocalDate();

	    LocalDate currentLocalDate = currentDate.toInstant()
	                                            .atZone(ZoneId.systemDefault())
	                                            .toLocalDate();

	    return createdLocalDate.equals(currentLocalDate);
	}
	
//	public static void main(String[] args) {
//		Date currentDate = new Date();
//		
//        //  Add 1 hour
//        Calendar calendar = Calendar.getInstance();
//        calendar.setTime(currentDate);
//        calendar.add(Calendar.HOUR_OF_DAY, -1);
//        calendar.add(Calendar.MINUTE, -10);
//        calendar.add(Calendar.SECOND, -5);
//        Date lastCreatedDate = calendar.getTime();
//        
//        // Example 1: same date
////        lastCreatedDate = new Date();
//
//        // Example 2: different date (1 day before)
//        LocalDate yesterday = LocalDate.now().minusDays(1);
//        lastCreatedDate = Date.from(yesterday.atStartOfDay(ZoneId.systemDefault()).toInstant());
//
//		
//		boolean isSame = isSameDate(currentDate, lastCreatedDate);
//		System.out.println("currentDate:: " + currentDate);
//		System.out.println("lastCreatedDate:: " + lastCreatedDate);
//		System.out.println("isSame:: " + isSame);
//	}

	public boolean canCreateOrderToday(String receiverPhone, String createdBy, String limit) {
	    logger.info("canCreateOrderToday:: receiverPhone {} - createdBy {} - limit {}", receiverPhone, createdBy, limit);
	    
	    try {
	    	if(limit == null) {
	    		return true;
	    	}
	    	
	    	Integer orderLimitPerDay = Integer.parseInt(limit);
	    	if(orderLimitPerDay < 1) {
	    		return true;
	    	}
	    	
	        List<OrderBooking> orders = orderBookingRepo.findByReceiverPhoneAndCreatedBy(receiverPhone, createdBy);
	        Date now = new Date();
	        int countForToday = 0;

	        for (OrderBooking order : orders) {
	        	boolean isSameDate = isSameDate(order.getCreated(), now);
	        	logger.info("isSameDate:: order {} - receiverPhone {} - createdBy {} createdDate {} - now {}", 
	        			order.getOrderCode(), order.getReceiverPhone(), order.getCreatedBy(), order.getCreated(), now);
	            if (isSameDate) {
	                countForToday++;
	                if (countForToday >= orderLimitPerDay) {
	                    return false;
	                }
	            }
	        }
	        
	        logger.info("canCreateOrderToday:: orders {} - countForToday {}", orders.size(), countForToday);
	    } catch (Exception ex) {
	        logger.error("canCreateOrderToday:: receiverPhone {} - createdBy {} - ex {}", receiverPhone, createdBy, ex.getMessage());
	    }

	    return true;
	}
	
	public ExternalBoxBookingWrapper submitBoxBooking(String apiKey,
		String trackingCode, String waybillNo,
		ParcelDimension parcelSize, GoodsCategory parcelCategory,
		Long length, Long width, Long height, Double weight,
		String senderAddress,
		String consigneeName, String consigneePhone, String consigneeEmail,
		String partnerName, String partnerPhone, String partnerCode,
		String hubCode, String partnerStationName,
		Long hours, String remark,
		Date preferredDropoffDate,
		Date minPromisedDate, Date maxPromisedDate,
		PaymentType paymentType, Long transactionId,
		String offerCode, Long discount,
		Long fee, Long vat, Long preTotalFee, Long totalFee, Long codAmount, String extraParams,
		String partnerNote) throws OrderException, BoxException {
		
		ExternalApiKey keyInfo = apiKeyService.findByApiKey(apiKey);
		boolean reserveBox = (keyInfo.getReservationMode() != null)
				&& AuthConstant.RESERVE_LATER.equals(keyInfo.getReservationMode()) ?
				false : true;
		logger.info("Service Id {} submitBoxBooking: waybillNo {} - parcelSize {} - parcelCategory {} - length {} - width {} - height {} - weight {} - senderAddress {} - consigneeName {} - consigneePhone {} - consigneeEmail {} - partnerName {} - partnerPhone {} - partnerHubCode {} - hubCode {} - hours {} - remark {} - minPromisedDate {} - maxPromisedDate {} - reserveBox {}",
				keyInfo.getServiceId(), waybillNo, 
				parcelSize, parcelCategory,
				length, width, height, weight,
				senderAddress,
				consigneeName, consigneePhone, consigneeEmail,
				partnerName, partnerPhone, partnerCode,
				hubCode, hours, remark,
				minPromisedDate, maxPromisedDate,
				reserveBox);
		logger.info("Service Id {} submitBoxBooking: paymentType {} - transactionId {} - offerCode {} - discount {} - fee {} - vat {} - preTotalFee {} - totalFee {} - codAmount {} - extraParams {}",
				keyInfo.getServiceId(), paymentType, transactionId, offerCode, discount,
				fee, vat, preTotalFee, totalFee, codAmount, extraParams);
		
		String serviceId = keyInfo.getServiceId();
		
		// checking limit per day
		if("AEON".equalsIgnoreCase(serviceId)) {
			String orderLimitPerDay = keyInfo.getOrderLimitPerDay();
			logger.info("checking booking limit:: serviceId {} - consigneePhone {} - orderLimitPerDay {}", serviceId, consigneePhone, orderLimitPerDay);
			
			if(!this.canCreateOrderToday(consigneePhone, serviceId, orderLimitPerDay)) {
				logger.warn("submitBoxBooking:: order created is limited {}");
				throw new OrderException(AuthConstant.ERR_ORDER_CREATION_LIMIT_REACHED);
			}
		}
		
		Boolean autoGenerateWaybill = keyInfo.getAutoGenerateWaybill();
//		if(autoGenerateWaybill != null && autoGenerateWaybill) {
//			waybillNo = keyService.generateExternalTrackingCode(keyInfo.getServiceId());
//		} else if(waybillNo == null || waybillNo.isEmpty()) {
//			logger.warn("submitBoxBooking:: empty waybill {}", waybillNo);
//			throw new OrderException(AuthConstant.ERR_WAYBILL_EMPTY);
//		}
		boolean waybillByOrderCode = false;
		logger.info("submitBoxBooking:: autoGenerateWaybill {} - waybillNo {}", autoGenerateWaybill, waybillNo);
		if(autoGenerateWaybill == null || !autoGenerateWaybill) {
			if(waybillNo == null || waybillNo.isEmpty()) {
				logger.warn("submitBoxBooking:: empty waybill {}", 
						autoGenerateWaybill, waybillNo);
				throw new OrderException(AuthConstant.ERR_WAYBILL_EMPTY);
			}
			
			// Validate unique Waybill No. of each Partner
			OrderBooking ord = orderBookingService.findWaybillNo(keyInfo.getServiceId(), waybillNo);
			if (ord != null) {
				logger.warn("submitBoxBooking:: duplicated waybill {}", waybillNo);
				throw new OrderException(AuthConstant.ERR_WAYBILL_DUPLICATED);
			}
		} else {
			waybillByOrderCode = true;
		}
		
		parcelCategory = GoodsCategory.retrieveCategory(parcelCategory);
		if (StringUtils.isEmpty(consigneeName)) {
			consigneeName = consigneePhone;
		}
		
		Boolean sameSenderAndReceiver = keyInfo.getSameSenderAndReceiver();
		Contact ctc = keyInfo.getServiceInfo();
		if (StringUtils.isEmpty(partnerName) && (ctc != null)) {
			if(sameSenderAndReceiver == null || !sameSenderAndReceiver) {
				partnerName = ctc.getName();
			} else {
				partnerName = consigneeName;
			}
		}
		if (StringUtils.isEmpty(partnerPhone) && (ctc != null)) {
			if(sameSenderAndReceiver == null || !sameSenderAndReceiver) {
				partnerPhone = ctc.getPhoneNumber();
			} else {
				partnerPhone = consigneePhone;
			}
		}	
		Hub hub = hubService.findByHubCode(hubCode);
		if (hub == null) {
			throw new OrderException(AuthConstant.ERR_HUB_NOTFOUND);
		}
		// support manual hub
		HubType hubType = hub.getHubType();
		boolean manualHub = HubType.HUB_MANUAL.equals(hubType);
//		if (manualHub) {
//			throw new OrderException(AuthConstant.ERR_HUB_NOTSUPPORT);
//		}
		logger.info("submitBoxBooking: hubType {} - manualHub {}", hubType, manualHub);
		BoxSize boxSize = null;
		if(!manualHub) {
			parcelSize = bookingService.suggestSize(parcelSize, length, width, height);
			boxSize = BoxSize.retrieveBoxSize(parcelSize);
			if (boxSize == null) {
				throw new OrderException(AuthConstant.ERR_BOX_SIZE_CAN_NOT_CONTAIN_ORDER);
			}
		}
		
		if (hours == null) {
			hours = keyInfo.getBoxUsageTimeInHours();
		}
		if (hours <= 0) {
			throw new OrderException(AuthConstant.ERR_BOX_HOUR_INVALID);
		}
		/*
		// Not yet count total fee
		BoxPricingWrapper boxPricing = boxService.getMatchingPricing(BoxPricingType.RENT_BOX,
					hubCode, boxSize, ConditionType.LESS_OR_EQUAL, hours);
		if (boxPricing == null) {
			throw new OrderException(AuthConstant.ERR_BOX_HOUR_INVALID);
		}
        */
		// Payment method ID
		paymentType = (paymentType == null) ? PaymentType.B2B : paymentType;
		Long paymentMethodId = this.retrievePaymentMethodId(paymentType);
		if (paymentMethodId == null) {
			throw new OrderException(AuthConstant.ERR_PAYMENT_INVALID);
		}
		logger.info("Payment method ID {}", paymentMethodId);	
		OrderBooking booking = bookingService.submitOrderBoxBooking(
				hubCode, keyInfo.getServiceId(), boxSize, parcelCategory, parcelSize,
				length, width, height, weight,
				partnerName, partnerPhone, partnerCode,
				consigneeName, consigneePhone, consigneeEmail, hours,
				paymentMethodId, transactionId, offerCode, discount, 
				fee, vat, preTotalFee, totalFee, codAmount, null,
				reserveBox);	
		if (booking == null) {
			throw new OrderException(AuthConstant.ERR_ORDER_NOTSUPPORT);
		}
		// External creator
		if (!StringUtils.isEmpty(senderAddress)) {
			this.setLocation(booking, senderAddress, true);
		}
		if(waybillByOrderCode) {
			String waybillPrefix = keyInfo.getWaybillPrefix();
			if(waybillPrefix == null || waybillPrefix.isEmpty()) {
				waybillPrefix = keyInfo.getServiceId();
			}
			waybillNo = waybillPrefix + String.format("%08d", booking.getId());
			logger.info("submitBoxBooking:: waybillByOrderCode {} - {}", autoGenerateWaybill, waybillNo);
		}
		booking.setPartnerWaybill(waybillNo);
		booking.setCreatedBy(keyInfo.getServiceId());	
		booking.setOrderType(OrderType.EXTERNAL_LEL);
		// Preferred drop-off box date
		if (preferredDropoffDate != null){
			booking.setPreferredPickupTime(preferredDropoffDate);
		}
		if (minPromisedDate != null) {
			booking.setMinPromisedDate(minPromisedDate);
		}
		if (maxPromisedDate != null) {
			booking.setMaxPromisedDate(maxPromisedDate);
		}
		booking = bookingService.saveBooking(booking);
		// Tracking code
		if (StringUtils.isEmpty(trackingCode)) {
			trackingCode = keyService.generateExternalTrackingCode(keyInfo.getServiceId());
		}		
		ExternalOrderBooking exOrd = externalOrderBookingService.createExternalOrder(
				keyInfo.getServiceId(), trackingCode, booking, null, extraParams, partnerNote);
		// Track external order
		externalOrderTrackingService.track(exOrd, ExternalTrackingState.IN_PROGRESS);
		// Notify SSE event
		externalOrderBookingService.notifySseEvent(booking, hub, "");
		
		// Station mapping
		externalHubService.saveStation(keyInfo.getServiceId(), hubCode, partnerStationName);
		
		ExternalBoxBookingWrapper ret = null;
		String sk = secretKeyService.getSecretKey(booking.getOrderCode());
		if (reserveBox) {
			BoxToken bt = boxTokenService.getLatestBoxToken(booking.getOrderCode());
			ret = new ExternalBoxBookingWrapper(
					keyInfo, trackingCode, booking, 
					parcelCategory, parcelSize, hub, bt.getBox().getBoxSize(), sk);	
		} else {
			ret = new ExternalBoxBookingWrapper(
					keyInfo, trackingCode, booking,
					parcelCategory, parcelSize, hub, null, sk);	
		}
		ret.setExtraParams(extraParams);
		return ret;
	}
	
	public Object getBookingDetail(String apiKey, String orderCode) throws OrderException {
		ExternalApiKey keyInfo = apiKeyService.findByApiKey(apiKey);
		logger.info("serviceId {} getOrderDetail - orderCode {}", 
				keyInfo.getServiceId(), orderCode);	
		ExternalOrderBooking exOrd = externalOrderBookingService.accessOrderPermission(keyInfo, orderCode);
		return externalOrderBookingService.wrapExternalOrder(keyInfo, exOrd);
	}
	
	public List<Object> filterBookings(String apiKey, 
			List<String> orderCodes, List<OrderType> orderTypes, List<OrderStatus> statuses,
			String keyword, SortingOption sortingOption,
			int page, int size) {
		ExternalApiKey keyInfo = apiKeyService.findByApiKey(apiKey);
		List<ExternalOrderBooking> exOrdList = externalOrderBookingService.filterOrders(
				 keyInfo.getServiceId(), null, null,
				 orderCodes, orderTypes, statuses, 
				 keyword, sortingOption,
				 page, size);		
		return exOrdList.stream()
				.map(exOrd -> externalOrderBookingService.wrapExternalOrder(keyInfo, exOrd))
				.collect(Collectors.toList());
	}
		
	private Long retrievePaymentMethodId(PaymentType paymentType) {
		List<PaymentMethod> lst = paymentMethodRepo.findByPaymentType(paymentType);
		if (lst != null) {
			return lst.get(0).getId();
		}
		return null;
	}
	
	private OrderBooking setLocation(OrderBooking booking, 
			String address, boolean isPickup) {
		Location loc = locationService.saveLocation(address);
		if (booking != null) {
			if (isPickup) {
				booking.setPickupLocation(loc);
			} else {
				booking.setDropOffLocation(loc);
			}
		}
		return booking;
	}
	
	public void partnerBoxBookingCron() {
		logger.info("cleanExternalBoxBooking::");

		// Active external service 
		List<ExternalApiKey> apiKeyList = apiKeyRepo.findActive();
		List<String> autoCleanServiceIds = new ArrayList<>();
		List<String> overdueServiceIds = new ArrayList<>();
		
		Map<String, ExternalApiKey> apiKeysMap = new HashMap<String, ExternalApiKey>();
		for (ExternalApiKey apiKey : apiKeyList) {
			String serviceId = apiKey.getServiceId();
			apiKeysMap.put(serviceId, apiKey);
			
			Boolean autoCleanBox = apiKey.getAutoCleanBox();
			Integer waitingTime = apiKey.getWaitingTime();
			if(autoCleanBox != null && autoCleanBox && waitingTime != null && waitingTime > 0) {
				autoCleanServiceIds.add(serviceId);
			}
			
			Boolean overdueChecking = apiKey.getOverdueChecking();
			if(overdueChecking != null && overdueChecking) {
				overdueServiceIds.add(serviceId);
			}
		}
		
		this.cleanExternalBoxBooking(apiKeysMap, autoCleanServiceIds);
		this.overdueExternalBoxBooking(apiKeysMap, overdueServiceIds);
	}
	
	private void cleanExternalBoxBooking(Map<String, ExternalApiKey> apiKeysMap, List<String> autoCleanServiceIds) {
		List<OrderBooking> waitingForDropOffOrders = new ArrayList<>();
		
		if(autoCleanServiceIds != null && !autoCleanServiceIds.isEmpty()) {
			waitingForDropOffOrders = orderService.waitingForDropOff(Arrays.asList(OrderType.EXTERNAL_LEL), autoCleanServiceIds);
		}
		logger.info("cleanExternalBoxBooking:: autoCleanServiceIds {} - ordList {}", 
				this.gs.toJson(autoCleanServiceIds), waitingForDropOffOrders.size());
		
		for(OrderBooking orderBooking : waitingForDropOffOrders) {
			String orderCode = orderBooking.getOrderCode();
			try {
				OrderReport rpt = orderReportService.retrieveReport(orderCode);
//				Date created = orderBooking.getCreated();
				Date created = rpt.getReservedDropoffBoxTime();
				if(created != null) {
					Date current = new Date();
					String serviceId = orderBooking.getCreatedBy();
					ExternalApiKey externalApiKey = apiKeysMap.get(serviceId);
					Integer waitingTime = externalApiKey.getWaitingTime();
					
					Long differenceMinutes = DateUtil.getDifferenceMinutes(created, current);
					logger.info("cleanExternalBoxBooking:: serviceId {} - orderCode {} - created {} - current {} - waitingTime {} - differenceMinutes {}", 
							serviceId, orderCode, created, current, waitingTime, differenceMinutes);
					
					if(differenceMinutes >= waitingTime) {
						logger.info("cleanExternalBoxBooking::{}-{}::notUsed:: created {} - current {} - waitingTime {} - differenceMinutes {}", 
								orderCode, serviceId, created, current, waitingTime, differenceMinutes);
						
						bookingService.changeBookingStatus(orderCode, 
								OrderStatus.BOX_BOOKING_NOT_USED, AuthConstant.ILOGIC_SYSTEM, true);
						// Clean up secret key
						secretKeyRepo.removeSecretKeyByOrderCode(orderCode);
						// Release box
						boxService.notUsedOrder(orderCode);
					}
				}
			} catch(Exception ex) {
				logger.warn("cleanExternalBoxBooking:: orderCode {} - error {}", orderCode, ex.getMessage());
			}
		}
	}
	
	private void overdueExternalBoxBooking(Map<String, ExternalApiKey> apiKeysMap, List<String> overdueServiceIds) {
		List<OrderBooking> waitingForPickupOrders = new ArrayList<>();
		
		if(overdueServiceIds != null && !overdueServiceIds.isEmpty()) {
			waitingForPickupOrders = orderService.waitingForPickup(Arrays.asList(OrderType.EXTERNAL_LEL, OrderType.RETURN_BOX_BOOKING, OrderType.MULTI_ORDER_BOX_BOOKING, OrderType.INSTANT_ORDER_BOX_BOOKING), overdueServiceIds);
		}
		logger.info("overdueExternalBoxBooking:: overdueServiceIds {} - ordList {}", 
				this.gs.toJson(overdueServiceIds), waitingForPickupOrders.size());
		
		for(OrderBooking orderBooking : waitingForPickupOrders) {
			String orderCode = orderBooking.getOrderCode();
			String serviceId = orderBooking.getCreatedBy();
			try {
				ExternalApiKey externalApiKey = apiKeysMap.get(serviceId);
				
				Boolean fromReservedDate = externalApiKey.getFromReservedDate();
				Boolean fromDropOffDate = externalApiKey.getFromDropOffDate();
				Boolean fixedOverdueTime = externalApiKey.getFixedOverdueTime();
				Long overdueWaitingTime = externalApiKey.getOverdueWaitingTime();
				
				Long waitingTime = null;
				if(fixedOverdueTime) {
					waitingTime = overdueWaitingTime;
				} else {
					// used for box booking with hour
					Long estimatedHour = orderBooking.getEstimatedHour();
					waitingTime = estimatedHour * 60; // in minutes
				}
				
				Boolean overdueFastCheck = externalApiKey.getOverdueFastCheck();
				if(overdueFastCheck != null && overdueFastCheck) {
					Date updated = orderBooking.getUpdated();
					Long maxBoxMinutes = externalApiKey.getOverdueWaitingTime();
					
					Date overdueDate = DateUtil.addMinutes(new Date(updated.getTime()), maxBoxMinutes);
					long now = System.currentTimeMillis();
					logger.info("overdueExternalBoxBooking:: fast-check - order {} - updated {} - maxBoxMinutes {} - overdueDate {} - overdueTime {} - currentDate {} - currentTime {} - overdue {}", 
							orderBooking.getOrderCode(), updated, maxBoxMinutes, overdueDate, overdueDate.getTime(), new Date(now), now, !(now < overdueDate.getTime()));
					if(now < overdueDate.getTime()) {
						logger.info("overdueExternalBoxBooking:: fast-check - order {} - skip overdue..", orderBooking.getOrderCode());
						continue;
					}
				}
				
				OrderReport rpt = orderReportService.retrieveReport(orderCode);
				
				logger.info("overdueExternalBoxBooking:: serviceId {} - orderCode {} - "
						+ "fromReservedDate {} - fromDropOffDate {} - fixedOverdueTime {} - overdueWaitingTime {} - "
						+ "reservedDropoffBoxTime {} - putDropoffBoxTime {} - estimatedHour {}", 
						serviceId, orderCode, fromReservedDate, fromDropOffDate, fixedOverdueTime, overdueWaitingTime,
						rpt.getReservedDropoffBoxTime(), rpt.getPutDropoffBoxTime(), orderBooking.getEstimatedHour());
				
				Date reservedDropOffDate = null;
				// used for AEON
				if(fromReservedDate != null && fromReservedDate) {
					reservedDropOffDate = rpt.getReservedDropoffBoxTime();
				}
				
				// used for Lotte, VNPost, Instant Order (Office)
				if(fromDropOffDate != null && fromDropOffDate) {
					reservedDropOffDate = rpt.getPutDropoffBoxTime();
				}
				
				if(reservedDropOffDate != null) {
					Date current = new Date();
					Long differenceMinutes = DateUtil.getDifferenceMinutes(reservedDropOffDate, current);
					
					boolean overdue = differenceMinutes >= waitingTime;
					logger.info("overdueExternalBoxBooking:: serviceId {} - orderCode {} - "
							+ "from {} - to {} - differenceMinutes {} - waitingTime {} - overdue {}", 
							serviceId, orderCode, reservedDropOffDate, current, differenceMinutes, waitingTime, overdue);
					
					if(overdue) {
						orderService.overdueParcel(orderCode);
						try {
							this.externalOrderBookingService.changeExternalOrderParcelStatus(orderCode,
									OrderStatus.BOX_BOOKING_DELIVERY_FAIL);
						} catch(Exception ex) {
							logger.warn("overdueExternalBoxBooking:: {}", ex.getMessage());
						}
					}
				}
			} catch(Exception ex) {
				logger.warn("overdueExternalBoxBooking:: orderCode {} - error {}", orderCode, ex.getMessage());
			}
		}
	}
	
	public List<OrderWrapper> filterBoxBookingOrders(String apiKey, 
			OrderType orderType, List<OrderStatus> orderStatus, String phoneNumber, String orderBy, 
			int page, int size) {
		logger.info("filterBoxBookingOrders - apiKey {} - orderType {} - orderStatus {} - phoneNumber {} - page {} - size {}",
				orderType, this.gs.toJson(orderStatus), phoneNumber, page, size);
		
		ExternalApiKey keyInfo = apiKeyService.findByApiKey(apiKey);
		String serviceId = keyInfo.getServiceId();
		
		final CriteriaBuilder cb = em.getCriteriaBuilder();
		final CriteriaQuery<OrderBooking> query = cb.createQuery(OrderBooking.class);
		final Root<OrderBooking> root = query.from(OrderBooking.class);		
		final Join<OrderBooking, Contact> dropOffInfo = root.join("dropOffInfo");
		
		List<Predicate> conditions = new ArrayList<Predicate>();
		String username = phoneNumber;
		conditions.add(cb.equal(dropOffInfo.get("phoneNumber"), username));
		if (orderType != null) {
			conditions.add(cb.equal(root.get("orderType"), orderType));
		}
		if ((orderStatus != null) && (orderStatus.size() > 0)) {
			conditions.add(root.get("orderStatus").in(orderStatus));
		}

		conditions.add(root.get("createdBy").in(serviceId));
		
		query.where(cb.and(conditions.toArray(new Predicate[0]))).orderBy(cb.desc(root.get(orderBy)));
		final List<OrderBooking> ordList = em.createQuery(query)
				.setFirstResult((page) * size).setMaxResults(size)
				.getResultList();
		
		return OrderWrapper.wrapOrderList(ordList);
	}
	
	public ExternalBoxBookingWrapper boxBookingDetail(String apiKey, String phoneNumber, String waybillNo) 
			throws BoxException, OrderException{
		ExternalBoxBookingWrapper externalBoxBookingWrapper = null;
		ExternalApiKey keyInfo = apiKeyService.findByApiKey(apiKey);
		String serviceId = keyInfo.getServiceId();
		OrderBooking ord = this.orderBookingRepo.findByWaybillAndCreatedBy(waybillNo, serviceId);
		
		if (ord == null) {
			throw new OrderException(AuthConstant.ERR_ORDER_NOT_FOUND);
		}
		
		if(phoneNumber.equals(ord.getDropOffInfo().getPhoneNumber())) {
			String orderCode = ord.getOrderCode();
			BoxTokenWrapper bt = this.externalBoxTokenUtilsService.getOpenBoxToken(serviceId, orderCode, false);
			
			Hub hub = hubService.findByHubCode(ord.getDropOffHubCode());
			
			externalBoxBookingWrapper = new ExternalBoxBookingWrapper(
					keyInfo, "", 
					ord, ord.getCategory(), ord.getParcelSize(), hub, null);
			externalBoxBookingWrapper.setBoxToken(bt);
		}
		return externalBoxBookingWrapper;
	}
	
}
