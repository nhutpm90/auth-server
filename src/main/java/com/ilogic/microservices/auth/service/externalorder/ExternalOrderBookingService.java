package com.ilogic.microservices.auth.service.externalorder;

import java.lang.reflect.UndeclaredThrowableException;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import com.google.gson.Gson;
import com.ilogic.microservices.auth.model.Account;
import com.ilogic.microservices.auth.model.Box;
import com.ilogic.microservices.auth.model.BoxActionType;
import com.ilogic.microservices.auth.model.BoxSize;
import com.ilogic.microservices.auth.model.BoxToken;
import com.ilogic.microservices.auth.model.Contact;
import com.ilogic.microservices.auth.model.Hub;
import com.ilogic.microservices.auth.model.HubType;
import com.ilogic.microservices.auth.model.VehicleType;
import com.ilogic.microservices.auth.model.common.SortingOption;
import com.ilogic.microservices.auth.model.external.ExternalApiKey;
import com.ilogic.microservices.auth.model.external.ExternalOrderBooking;
import com.ilogic.microservices.auth.model.external.ExternalOrderPartial;
import com.ilogic.microservices.auth.model.external.ExternalTrackingState;
import com.ilogic.microservices.auth.model.external.wrapper.ExternalBoxBookingWrapper;
import com.ilogic.microservices.auth.model.external.wrapper.ExternalDeliveryWrapper;
import com.ilogic.microservices.auth.model.external.wrapper.ExternalOrderPartialWrapper;
import com.ilogic.microservices.auth.model.external.wrapper.ExternalOrderWrapper;
import com.ilogic.microservices.auth.model.order.GoodsCategory;
import com.ilogic.microservices.auth.model.order.GoodsProperty;
import com.ilogic.microservices.auth.model.order.OrderBooking;
import com.ilogic.microservices.auth.model.order.ParcelDimension;
import com.ilogic.microservices.auth.model.org.PartnerAccount;
import com.ilogic.microservices.auth.model.route.Location;
import com.ilogic.microservices.auth.model.secure.SecretKey;
import com.ilogic.microservices.auth.model.selling.DropOffTokenWrapper;
import com.ilogic.microservices.auth.model.wrapper.BoxTokenWrapper;
import com.ilogic.microservices.auth.model.wrapper.BoxWrapper;
import com.ilogic.microservices.auth.model.wrapper.HubDetailWrapper;
import com.ilogic.microservices.auth.model.wrapper.PricingWrapper;
import com.ilogic.microservices.auth.repo.BoxTokenRepo;
import com.ilogic.microservices.auth.repo.externalorder.ExternalOrderBookingRepo;
import com.ilogic.microservices.auth.repo.externalorder.ExternalOrderPartialRepo;
import com.ilogic.microservices.auth.repo.order.OrderBookingRepo;
import com.ilogic.microservices.auth.service.AccountService;
import com.ilogic.microservices.auth.service.BoxService;
import com.ilogic.microservices.auth.service.BoxTokenService;
import com.ilogic.microservices.auth.service.ContactService;
import com.ilogic.microservices.auth.service.HubService;
import com.ilogic.microservices.auth.service.KeyService;
import com.ilogic.microservices.auth.service.LocationService;
import com.ilogic.microservices.auth.service.OrderBookingService;
import com.ilogic.microservices.auth.service.SecretKeyService;
import com.ilogic.microservices.auth.service.audit.OrderTrackingService;
import com.ilogic.microservices.auth.service.booking.BookingService;
import com.ilogic.microservices.auth.service.exception.BoxException;
import com.ilogic.microservices.auth.service.exception.OrderException;
import com.ilogic.microservices.auth.service.externalapikey.ExternalApiKeyService;
import com.ilogic.microservices.auth.service.route.RouteService;
import com.ilogic.microservices.auth.util.AuthConstant;
import com.ilogic.microservices.auth.util.RestUtil;
import com.ilogic.microservices.model.order.OrderStatus;
import com.ilogic.microservices.model.order.OrderType;

@Service
public class ExternalOrderBookingService {
	
	// The logger
	private static Logger logger = LoggerFactory.getLogger(ExternalOrderBookingService.class);
	
	@Autowired
	RestUtil restUtil;	
	
	@Autowired
	AccountService accountService;
	
	@Autowired
	BoxTokenService boxTokenService;
	
	@Autowired
	ExternalApiKeyService apiKeyService;
	
	@Autowired
	ExternalOrderBookingRepo externalOrderBookingRepo;
	
	@Autowired
	ExternalApiKeyService externalApiKeyService;
	
	@Autowired
	OrderBookingService orderBookingService;
	
	@Autowired
	OrderBookingRepo orderBookingRepo;
	
	@Autowired
	OrderTrackingService orderTrackingService;
	
	@Autowired
	ContactService contactService;
	
	@Autowired
	BookingService bookingService;
	
	@Autowired
	HubService hubService;
	
	@Autowired
	BoxService boxService;
	
	@Autowired
	ExternalOrderTrackingService externalOrderTrackingService;
	
	@Autowired
	ExternalOrderPartialRepo externalOrderPartialRepo;
	
	@Autowired
	KeyService keyService;
	
	@Autowired
	LocationService locationService;
	
	@Autowired
	RouteService routeService;
	
	@Autowired
	SecretKeyService secretKeyService;
	
	@Autowired
	Gson gs;
	
	@Autowired
	ExternalPartnerApiService externalPartnerApiService;
	
	@Autowired
	BoxTokenRepo boxTokenRepo;
	
	public ExternalOrderBooking findByServiceIdOrderIdAndPhoneNumber(String serviceId, String orderCode, String driverPhone) {
		return externalOrderBookingRepo.findByServiceIdOrderIdAndPhoneNumber(serviceId, orderCode);
	}
	
	public ExternalOrderBooking findByServiceIdOrderId(String serviceId, String orderCode) {
		return externalOrderBookingRepo.findByServiceIdOrderId(serviceId, orderCode);
	}
	
	public ExternalOrderBooking findByTrackingCode(String orderCode) {
		return externalOrderBookingRepo.findByTrackingCode(orderCode);
	}
	
	public ExternalOrderBooking findByOrderCode(String orderCode) {
		return externalOrderBookingRepo.findByOrderCode(orderCode);
	}	
	
	public ExternalOrderBooking findByOrderCodeWithPartials(String orderCode) {
		return externalOrderBookingRepo.findByOrderCodeWithPartials(orderCode);
	}
	
	public ExternalApiKey retrieveApiKey(String orderCode) {
        ExternalOrderBooking exOrd = this.findByOrderCode(orderCode);
        if (exOrd != null) {
			return externalApiKeyService.findByServiceId(exOrd.getServiceId());
		}
		return null;
	}
	
	public ExternalApiKey retrieveApiKey(OrderType orderType, String orderCode) {
		if (OrderType.isExternalOrderType(orderType) 
				|| orderType == OrderType.RETURN_BOX_BOOKING || orderType == OrderType.MULTI_ORDER_BOX_BOOKING
				|| orderType == OrderType.INSTANT_ORDER_BOX_BOOKING) {
			ExternalOrderBooking exOrd = this.findByOrderCode(orderCode);
			return externalApiKeyService.findByServiceId(exOrd.getServiceId());
		}
		return null;
	}
	
	public ExternalApiKey retrieveApiKey(OrderBooking ord) {		
		return this.retrieveApiKey(ord.getOrderType(), ord.getOrderCode());
	}
	
	public ExternalOrderBooking insetContactInfo(String apiKey, String contactName, String contactPhone,
			String trackingOrderCode, boolean isPickup) {
		//1. Check apikey
		ExternalApiKey externalApiKey = externalApiKeyService.findByApiKey(apiKey);
		if(externalApiKey != null) {
			//2. Checked OrderCode
			ExternalOrderBooking ord = this.findByServiceIdOrderId(externalApiKey.getServiceId(), trackingOrderCode);
			if (ord != null) {
				//3.1 Check Status of order = submitted
				OrderBooking ordBooking = ord.getOrderBooking();
				if(ordBooking != null && (ordBooking.getOrderStatus() == OrderStatus.BOX_BOOKING_SUBMITTED)) {
					Contact contact = contactService.saveContact(contactName, contactPhone);
					if(isPickup) {
						ordBooking.setPickupInfo(contact);
					} else {
						ordBooking.setDropOffInfo(contact);
					}
					return externalOrderBookingRepo.save(ord);
				}
			}
		}
		return null;
	}
	
	@Transactional(rollbackFor = Exception.class)
	private ExternalOrderBooking submitExternalOrder(ExternalApiKey externalApiKey,
			String trackingOrderCode,
			OrderType orderType, VehicleType vehicleType, ParcelDimension parcelSize,	
			Long dSize,	Long rSize,	Long cSize,	Double weight, GoodsCategory goodsCategory,
			Long distance, String pickupHubCode, String pickupPlace,
			String pickupAddress, Double pickupLat, Double pickupLng,
			String pickupName, String pickupPhoneNumber, String dropOffHubCode,
			String dropOffPlace, String dropOffAddress, Double dropOffLat,
			Double dropOffLng, String dropOffName, String dropOffPhoneNumber,
			Date preferredPickupTime, Long codAmount, Long cashAdvancedAmount,
			String offerCode, Long discount, Long paymentMethodId,
			Long shippingFee, Long codFee, Long cashAdvancedFee,
			Long doorToDoorFee, Long handleWithCareFee, Long highValueFee,
			Long dangerousFee, Long smellingFee, Long vat,
			Long preTotalFee, Long totalFee, String remark, Boolean doorToDoor,
			Boolean handleWithCare, Boolean highValue, Boolean dangerous,
			Boolean smelling, List<String> images, Long routeId,
			Long deliveryLocationId, String deliveryHubCode, List<ExternalOrderPartial> partials
			) throws BoxException, UndeclaredThrowableException, OrderException {
		//Check existed of Tracking Order
		logger.info(
				"submitExternalOrder - orderType {} - vehicleType {} - pickupAddress {} - dropOffAddress {}",
				orderType, vehicleType, pickupAddress, dropOffAddress);	
		// TODO: Not yet apply box fee & reserve pickup box of Locker
		OrderBooking ord = orderBookingService.submitNewOrder(
				orderType, vehicleType,
				parcelSize, dSize, rSize, cSize, weight, goodsCategory,
				distance,
				null, pickupHubCode, pickupPlace, pickupAddress, pickupLat, pickupLng, pickupName, pickupPhoneNumber, 
				dropOffHubCode, dropOffPlace, dropOffAddress, dropOffLat, dropOffLng, dropOffName, dropOffPhoneNumber, 
				preferredPickupTime, codAmount, cashAdvancedAmount,  
				offerCode, discount, 
				paymentMethodId, null,
				shippingFee, codFee, cashAdvancedFee, doorToDoorFee,
				handleWithCareFee, highValueFee, dangerousFee, smellingFee,
				0L, 0L,
				preTotalFee, totalFee, vat, remark,
				doorToDoor, handleWithCare, highValue, dangerous, smelling,
				images, routeId, deliveryLocationId, deliveryHubCode, 
				externalApiKey.getServiceId());
		
		ExternalOrderBooking externalOrderBooking;
		if (ord == null) {
			return null;
		}
		externalOrderBooking = new ExternalOrderBooking();
		externalOrderBooking.setTrackingCode(trackingOrderCode);
		externalOrderBooking.setServiceId(externalApiKey.getServiceId());
		externalOrderBooking.setOrderBooking(ord);
		
		//insert partials
		if(partials != null && partials.size() > 0) {
			externalOrderBooking.setPartials(partials);
		}
		externalOrderBookingRepo.save(externalOrderBooking);
		
		//Track External order
		externalOrderTrackingService.track(externalOrderBooking, ExternalTrackingState.IN_PROGRESS);
		
		return externalOrderBooking;
			
	}
	
	public ExternalOrderBooking createExternalOrder(
			String serviceId, String trackingCode, 
			OrderBooking ord, List<ExternalOrderPartial> partials, String extraParams, String partnerNote) {
		return this.createExternalOrder(serviceId, trackingCode, ord, partials, null, 0l, extraParams, partnerNote);
	}
	
	public ExternalOrderBooking createExternalOrder(
			String serviceId, String trackingCode, 
			OrderBooking ord, List<ExternalOrderPartial> partials, String partnerHubCode, Long codAmount, String extraParams,
			String partnerNote) {
		ExternalOrderBooking externalOrderBooking = new ExternalOrderBooking();
		externalOrderBooking.setTrackingCode(trackingCode);
		externalOrderBooking.setServiceId(serviceId);
		externalOrderBooking.setOrderBooking(ord);
		externalOrderBooking.setPartnerHubCode(partnerHubCode);
		if(partials != null && partials.size() > 0) {
			for(ExternalOrderPartial partial : partials) {
				partial.setExternalOrderBooking(externalOrderBooking);
			}
			externalOrderBooking.setPartials(partials);
		}
		externalOrderBooking.setCodAmount(codAmount);
		externalOrderBooking.setExtraParams(extraParams);
		externalOrderBooking.setNote(partnerNote);
		return externalOrderBookingRepo.save(externalOrderBooking);
	}
	
	public ExternalOrderBooking submitExternalOrder(String apiKey,
		    String dropOffName, String dropOffPhone, 
			String trackingOrderCode, OrderType orderType,
			VehicleType vehicleType,
			ParcelDimension parcelSize,
			Long D, Long R, Long C,
			GoodsCategory goodsCategory,
			List<GoodsProperty> goodsProperties,
			Long goodsPricing, Boolean doorToDoor,
			String pickupPlace, String pickupAddress,
			Double pickupLat, Double pickupLng,
			String remark, String pickupName, 
			String pickupPhoneNumber, String pickupHubCode,
			String dropOffHubCode,
			String dropOffAddress, Double dropOffLat, Double dropOffLng,
			Long deliveryLocationId, String deliveryHubCode, Long paymentMethodId,	
			List<ExternalOrderPartial> partials) throws BoxException, UndeclaredThrowableException, OrderException {
		ExternalApiKey externalApiKey = externalApiKeyService.findByApiKey(apiKey);

		//Parse lat, long for pickup and dropoff address in case nullable.
		Location pickupLocation = new Location();
		Location dropOffLocation = new Location();

		pickupLocation = locationService.findLocationByLatLng(pickupLat, pickupLng);
		if(pickupLocation == null) {
			pickupLocation = keyService.extractLocationFromAddress(pickupAddress);
			logger.info("submitExternalOrder:: pickupLocation {}", this.gs.toJson(pickupLocation));
		} else {
			logger.info("submitExternalOrder:: not found pickupLocation - lat {} - lng {}", pickupLat, pickupLng);
		}
		
		dropOffLocation = locationService.findLocationByLatLng(dropOffLat, dropOffLng);
		if(dropOffLocation == null) {
			dropOffLocation = keyService.extractLocationFromAddress(dropOffAddress);
			logger.info("submitExternalOrder:: dropOffLocation {}", this.gs.toJson(dropOffLocation));
		} else {
			logger.info("submitExternalOrder:: not found dropOffLocation - lat {} - lng {}", dropOffLat, dropOffLng);
		}
		
		//Estimate Distance
		Double distance = routeService.calculateDistance(pickupLocation.getLat(), pickupLocation.getLng(), dropOffLocation.getLat(), dropOffLocation.getLng());
		
		//Estimate pricing for External Order
		//COD Amount and CashAdvancedAmount need to update later (default = 0)
		Long codAmount = 0L;
		Long cashAdvanceAmount = 0L;
		String offerCode = null;
		Long discount = 0L;
		Long shippingFee = 0L;
		Long codFee = 0L;
		Long cashAdvanceFee = 0L;
		Long doorToDoorFee = 0L;
		Long handleWithCareFee = 0L;
		Long highValueFee = 0L;
		Long dangerousFee = 0L;
		Long smellingFee = 0L;
		Long vat = 0L;
		Long preTotalFee = 0L;
		Long totalFee = 0L;
		Long routeId = 0L;
		
		if(pickupLocation != null && dropOffLocation != null) {
			Map<OrderType, List<PricingWrapper>> mapPricingMapper = orderBookingService.estimatePricingExternalOrders(
					externalApiKey.getPricingSchema(),
					distance.longValue() * 1000, parcelSize, D, R, C, 
					pickupHubCode, pickupLocation.getLat(), pickupLocation.getLng(), 
					pickupLocation.getLevel1(), pickupLocation.getLevel2(), dropOffHubCode, dropOffLocation.getLat(), 
					dropOffLocation.getLng(), dropOffLocation.getLevel1(), dropOffLocation.getLevel2(), codAmount, cashAdvanceAmount,
					doorToDoor, goodsPricing, goodsProperties);
			
			if(mapPricingMapper != null && !mapPricingMapper.isEmpty()) {
				List<PricingWrapper> pricings = mapPricingMapper.get(orderType);
				if(pricings != null && pricings.size() > 0) {
					PricingWrapper orderPricing = null;
					if(OrderType.EXTERNAL_FO.equals(orderType)) {
						orderPricing = this.getPricingWithVehicleType(pricings, vehicleType);
					} else if(OrderType.EXTERNAL_SO.equals(orderType)
								|| OrderType.EXTERNAL_EO.equals(orderType)) {
						orderPricing = pricings.get(0);
					}
					if(orderPricing != null) {
						discount = orderPricing.getDiscount();
						if(discount == null) {
							discount = 0L;
						}
						shippingFee = orderPricing.getShippingFee();
						codFee = orderPricing.getCodFee();
						cashAdvanceFee = orderPricing.getCashAdvancedFee();
						doorToDoorFee = orderPricing.getDoorToDoorFee();
						handleWithCareFee = orderPricing.getHandleWithCareFee();
						highValueFee = orderPricing.getHighValueFee();
						dangerousFee = orderPricing.getDangerousFee();
						smellingFee = orderPricing.getSmellingFee();
						vat = orderPricing.getVat();
						preTotalFee =  orderPricing.getTotalFee();
						// TODO: Not yet applied offer
						totalFee = preTotalFee;
						routeId = orderPricing.getRouteId();
					}
				}
				
			}
		}
		
		return this.submitExternalOrder(externalApiKey,
				trackingOrderCode, orderType, vehicleType, 
				parcelSize, 0L, 0L, 0L, 0D, goodsCategory, 
				distance.longValue(), pickupHubCode, pickupPlace, pickupAddress, 
				pickupLocation.getLat(), pickupLocation.getLng(), pickupName, pickupPhoneNumber, 
				dropOffHubCode, "", dropOffAddress, dropOffLocation.getLat(), 
				dropOffLocation.getLng(), dropOffName, dropOffPhone, null, 
				codAmount, cashAdvanceAmount, offerCode, discount, paymentMethodId,
				shippingFee, codFee, cashAdvanceFee, doorToDoorFee, handleWithCareFee, 
				highValueFee, dangerousFee, smellingFee, vat, preTotalFee, totalFee, remark,
				false, false, false, false, false,//Update later for properties goods
				null, routeId, deliveryLocationId, deliveryHubCode, partials);
		
	}
	

	public List<HubDetailWrapper> getListHubAvailable() {
		return hubService.getAvailableHubList(HubType.HUB_AUTO);
	}
	
	public List<HubDetailWrapper> getListHubNearbyAndAvailable(Double lat, Double lng, Double maxDistance) {
		return hubService.availableAndNearbyHub(HubType.HUB_AUTO, lat, lng, maxDistance);
	}
	
	public List<HubDetailWrapper> getListHubNearbyAndActive(Double lat, Double lng, Double maxDistance) {
		// TODO: Some Locker will NOT support Box Booking
		return hubService.activeAndNearbyHub(HubType.HUB_AUTO, lat, lng, maxDistance, true);
	}
	
	public Map<BoxSize, Integer> getListBoxesAvailable(String hubCode) {
		return boxService.getNumberOfAvailableBoxes("", hubCode);
	}
	
	private PricingWrapper getPricingWithVehicleType(List<PricingWrapper> listPricing, VehicleType vehicleType) {
		for(PricingWrapper p : listPricing) {
			if(p.getVehicleType() == vehicleType) {
				return p;
			}
		}
		return null;
	}
	
	public List<ExternalOrderBooking> filterOrders(String serviceId, 
			Date fromDate, Date toDate,
			List<String> orderCodes, List<OrderType> orderTypes, List<OrderStatus> statuses,
			String keyword, SortingOption sortingOption,
			int page, int size){
		List<OrderBooking> ordList = orderBookingService.filterOrdersDropOffAtBox(
				serviceId, fromDate, toDate,
				orderCodes, orderTypes, statuses,
				keyword, sortingOption,
				page, size);
		
		logger.info("filterOrders:: ordList {}", this.gs.toJson(ordList));
		
		return ordList.stream().map(o -> {
			try {
				ExternalOrderBooking exOrd = externalOrderBookingRepo.findByOrderCode(o.getOrderCode());
				return exOrd;
			} catch (Exception ex) {
				logger.info("filterOrders:: ex {} - orderCode {}", ex.getMessage(), o.getOrderCode());
			}
			return null;
		}).collect(Collectors.toList());
	}
	
	public List<Object> filterOrdersByApiKey(String apiKey, 
			List<String> orderCodes, List<OrderType> orderTypes, List<OrderStatus> statuses,
			String keyword, SortingOption sortingOption,
			int page, int size) {
		ExternalApiKey keyInfo = apiKeyService.findByApiKey(apiKey);
		List<ExternalOrderBooking> exOrdList = this.filterOrders(
				 keyInfo.getServiceId(), null, null,
				 orderCodes, orderTypes, statuses, 
				 keyword, sortingOption,
				 page, size);		
		return exOrdList.stream()
				.map(exOrd -> this.wrapExternalOrder(keyInfo, exOrd))
				.collect(Collectors.toList());
	}
	
	public List<Object> filterByServiceId(String serviceId, 
			Date fromDate, Date toDate,
			List<String> orderCodes, List<OrderType> orderTypes, List<OrderStatus> statuses,
			String keyword, SortingOption sortingOption,
			int page, int size) {
		ExternalApiKey keyInfo = apiKeyService.findByServiceId(serviceId);
		List<ExternalOrderBooking> exOrdList = this.filterOrders(
				serviceId, fromDate, toDate,
				orderCodes, orderTypes, statuses, 
				keyword, sortingOption,
				page, size);		
		
		logger.info("filterByServiceId:: exOrdList {}", this.gs.toJson(exOrdList));
		
		return exOrdList.stream()
				.map(exOrd -> this.wrapExternalOrder(keyInfo, exOrd))
				.collect(Collectors.toList());
	}
	
	public List<Object> filterByServiceIdNew(String serviceId, 
			Date fromDate, Date toDate,
			List<String> orderCodes, List<OrderType> orderTypes, List<OrderStatus> statuses,
			String keyword, SortingOption sortingOption,
			int page, int size) {
		
		List<OrderBooking> ordList = orderBookingService.filterOrdersDropOffAtBox(
				serviceId, fromDate, toDate,
				orderCodes, orderTypes, statuses,
				keyword, sortingOption,
				page, size);
		
		List<Object> ret = new ArrayList<>();
		ExternalApiKey keyInfo = apiKeyService.findByServiceId(serviceId);
		Boolean showCustomerInfo = keyInfo.getShowCustomerInfo();
		if(showCustomerInfo == null) {
			showCustomerInfo = false;
		}
		for(OrderBooking ord : ordList) {
			Object wrapExternalOrder = this.wrapExternalOrder(keyInfo, ord);
			if(wrapExternalOrder != null) {
				try {
					if(!showCustomerInfo) {
						ExternalBoxBookingWrapper temp = (ExternalBoxBookingWrapper) wrapExternalOrder;
						temp.setPickupInfo(null);
						temp.setDropoffInfo(null);
					}
				} catch(Exception ex) {
					logger.info("filterByServiceIdNew:: error {}", ex.getMessage());
				}
				ret.add(wrapExternalOrder);
			} else {
				logger.warn("filterByServiceIdNew:: cannot wrap ExternalOrder:: serviceId {} - orderCode {}", 
						serviceId, ord.getOrderCode());
			}
		}
		return ret;
	}
	
	public Object wrapExternalOrder(ExternalApiKey keyInfo, ExternalOrderBooking exOrd){
		if (exOrd == null) {
			return null;
		}
		OrderBooking ord = exOrd.getOrderBooking();
		Map<String,Object> map = this.wrapExternalOrder(keyInfo, ord, false);
		return (map != null) ? map.get(AuthConstant.ORDER) : null;
	}
	
	public Object wrapExternalOrder(ExternalApiKey keyInfo, OrderBooking ord){
		Map<String,Object> map = this.wrapExternalOrder(keyInfo, ord, false);
		Object ret = null;
		if(map != null) {
			ret = map.get(AuthConstant.ORDER);
		}
		return ret;
	}
	
	public Map<String,Object> wrapExternalOrder(ExternalApiKey keyInfo, 
			OrderBooking ord, boolean isReport){
		if (ord == null) {
			return null;
		}
		Map<String,Object> ret = new HashMap<String,Object>();
		if (OrderType.isBookingType(ord.getOrderType())) {
			Hub hub = hubService.findByHubCode(ord.getDropOffHubCode());
			// Box info
			BoxToken bt = boxTokenService.getLatestBoxToken(ord.getOrderCode());
			Box box = (bt != null) ? bt.getBox() : null;
			BoxSize bs = (box != null)? box.getBoxSize() : null;
			
			ExternalBoxBookingWrapper externalBoxBookingWrapper = new ExternalBoxBookingWrapper(
					keyInfo, "", 
					ord, ord.getCategory(), ord.getParcelSize(), hub, bs);
			ret.put(AuthConstant.ORDER, externalBoxBookingWrapper);
			
			BoxWrapper boxWrapper = new BoxWrapper();
			if(box != null) {
				boxWrapper.setCode(box.getCode());
			}
			externalBoxBookingWrapper.setBoxWrapper(boxWrapper);
			
			ExternalOrderBooking externalOrderBooking = this.findByOrderCode(ord.getOrderCode());
			
			List<ExternalOrderPartialWrapper> partialsWrapper = new ArrayList<>();
			externalBoxBookingWrapper.setPartials(partialsWrapper);
			if(externalOrderBooking != null) {
				externalBoxBookingWrapper.getOrderBooking().setNote(externalOrderBooking.getNote());
				externalBoxBookingWrapper.getOrderBooking().setExtraParams(externalOrderBooking.getExtraParams());
				List<ExternalOrderPartial> partials = externalOrderBooking.getPartials();
				for(ExternalOrderPartial partial : partials) {
					partialsWrapper.add(new ExternalOrderPartialWrapper(partial));
				}
			}
			
			
			if (isReport) {
				ret.put(AuthConstant.HUB, hub);
				if (box != null) {
					ret.put(AuthConstant.BOX, box);
				}
				// Rider/Customer
				BoxToken dropoffToken = boxTokenService.getLatestBoxTokenByType(ord.getOrderCode(), 
						BoxActionType.DROPOFF);
				if (dropoffToken != null){
					Account acct = accountService.retrieveAccountByUsername(dropoffToken.getUsedBy());
					if (acct != null) {
						ret.put(AuthConstant.DRIVER, acct);
					} else {
						logger.warn("Not found DROP-OFF account {}", dropoffToken.getUsedBy());
					}
				}	
				// Staff
				BoxToken returnToken = boxTokenService.getLatestBoxTokenByType(ord.getOrderCode(), 
						BoxActionType.RETURN);
				if (returnToken != null){
					Account acct = accountService.retrieveAccountByUsername(returnToken.getUsedBy());
					if (acct != null) {
						ret.put(AuthConstant.STAFF, acct);
					} else {
						logger.warn("Not found RETURN account {}", returnToken.getUsedBy());
					}
				}
			}
		} else {
			Hub pickupHub = hubService.findByHubCode(ord.getPickupHubCode());		
			Hub dropoffHub = hubService.findByHubCode(ord.getDropOffHubCode());
			// Drop-off box info
			BoxToken bt = boxTokenService.getLatestBoxToken(ord.getOrderCode());
			Box box = (bt != null) && (dropoffHub != null) &&
					(bt.getHub().getCode().equals(dropoffHub.getCode())) ? bt.getBox() : null;
			BoxSize bs = (box != null)? box.getBoxSize() : null;	
			ExternalDeliveryWrapper externalDeliveryWrapper = new ExternalDeliveryWrapper(
					keyInfo, "", 
					ord, ord.getParcelSize(), bs,
					pickupHub, dropoffHub);
			ret.put(AuthConstant.ORDER, externalDeliveryWrapper);
			try {
				ExternalOrderBooking externalOrderBooking = this.findByOrderCode(ord.getOrderCode());
				ExternalOrderWrapper externalOrderWrapper = externalDeliveryWrapper.getOrderBooking();
				externalOrderWrapper.setCustomerName(externalOrderBooking.getCustomerName());
				externalOrderWrapper.setPickupName(externalOrderBooking.getPickupName());
				externalOrderWrapper.setTransferPlace(externalOrderBooking.getTransferPlace());
				externalOrderWrapper.setBranchSend(externalOrderBooking.getBranchSend());
				externalOrderWrapper.setBranchReceive(externalOrderBooking.getBranchReceive());
				
			} catch(Exception ex) {
				logger.warn("wrapExternalOrder:: {} - {}", ord.getOrderCode(), ex.getMessage());
			}
		}
		return ret;
	}
	
	public void sendPartnerEmail(String serviceId,
			String orderCode, String orderStatus,
			String waybillNo,
			String consigneeName, String consigneePhone, 
			String dropoffHubCode,
			String attachmentName, String attachmentPath,
			String websiteDomain) {
		if (StringUtils.isEmpty(serviceId)) {
			return;
		}
		ExternalApiKey apiKey = externalApiKeyService.findByServiceId(serviceId);
		if (apiKey == null) {
			return;
		}
		String mailGroup = apiKey.getServiceInfo() != null ? apiKey.getServiceInfo().getEmail() : "";
		if (StringUtils.isEmpty(mailGroup)) {
			return;
		}		

		String serviceName = apiKey.getServiceInfo() != null ? apiKey.getServiceInfo().getName() 
				: apiKey.getServiceName();
		Hub hub = null;
		if (!StringUtils.isEmpty(dropoffHubCode)) {
			hub = hubService.findByHubCode(dropoffHubCode);
		}
		restUtil.sendPartnerOrderTrackingEmail(mailGroup, serviceName,
				orderCode, orderStatus, 
				waybillNo, 
				consigneeName, consigneePhone, 
				hub, attachmentName, attachmentPath,
				websiteDomain);
	}
	
	public void notifySseEvent(OrderBooking ord, Hub hub, String signature) {
		ExternalOrderBooking exOrd = this.findByOrderCode(ord.getOrderCode());
		if (exOrd != null) {
			String serviceId = exOrd.getServiceId();
			this.notifySseEvent(serviceId, ord, hub, signature, false);
		}
	}
	
	public void notifySseEvent(OrderBooking ord, boolean sync) {
		ExternalOrderBooking exOrd = this.findByOrderCode(ord.getOrderCode());
		if (exOrd != null) {
			String serviceId = exOrd.getServiceId();
			this.notifySseEvent(serviceId, ord, null, null, sync);
		}
	}
	
	public void notifySseEvent(String serviceId, OrderBooking ord) {
		restUtil.notifySseEvent(serviceId, ord.getOrderCode(), ord.getOrderStatus(), ord.getPartnerWaybill(), 
					null, null, null, null, null);
	}
	
	@Transactional
	public void notifySseEvent(String serviceId, OrderBooking ord, Hub hub, String signature,
			boolean sync) {
		String orderCode = ord.getOrderCode();
		if (OrderType.isBookingType(ord.getOrderType())) {
			if (hub != null) {
				restUtil.notifySseEvent(serviceId, orderCode, ord.getOrderStatus(), ord.getPartnerWaybill(), 
						secretKeyService.getSecretKey(orderCode), null, 
						hub.getCode(), hub.getName(), hub.getLocation().getAddress());
			} else {
				restUtil.notifySseEvent(serviceId, orderCode, ord.getOrderStatus(), ord.getPartnerWaybill(), 
						secretKeyService.getSecretKey(orderCode), null, 
						null, null, null);
			}
		} else {
			this.notifySseEvent(serviceId, ord);
		}
        // B2CPD-1681: begin
		externalPartnerApiService.triggerPartnerApi(serviceId, 
				ord.getOrderCode(), ord.getPartnerWaybill(),
				ord.getOrderStatus(), ord.getParcels(), signature, sync);
        // B2CPD-1681: end
	}

	public ExternalOrderBooking accessOrderPermission(String apiKey, String orderCode) throws OrderException {
		ExternalApiKey keyInfo = apiKeyService.findByApiKey(apiKey);
		return this.accessOrderPermission(keyInfo, orderCode);
	}
	
	public ExternalOrderBooking accessOrderPermission(ExternalApiKey keyInfo, String orderCode) throws OrderException {
		ExternalOrderBooking exOrd = this.findByOrderCode(orderCode);
		if (exOrd == null) {
			throw new OrderException(AuthConstant.ERR_ORDER_NOT_FOUND);
		}
		if (!apiKeyService.sameServiceId(keyInfo, exOrd.getServiceId())) {
			throw new OrderException(AuthConstant.ERR_NOPERMISSION);
		}
		return exOrd;
	}	
	
	public Object updateConsigneeInfo(String apiKey, String orderCode,
			String consigneeName, String consigneePhone, String consigneeEmail) throws OrderException {
		ExternalApiKey keyInfo = apiKeyService.findByApiKey(apiKey);
		logger.info("serviceId {} updateConsigneeInfo - orderCode {} - consigneeName {} - consigneePhone {}", 
				keyInfo.getServiceId(), orderCode, consigneeName, consigneePhone);	
		ExternalOrderBooking exOrd = this.accessOrderPermission(keyInfo, orderCode);
		if (StringUtils.isEmpty(consigneeName)) {
			consigneeName = consigneePhone;
		}
		OrderBooking ord = exOrd.getOrderBooking();
		ord = orderBookingService.setContact(ord, consigneeName, consigneePhone, consigneeEmail, "", false);
		ord = orderBookingRepo.save(ord);
		return this.wrapExternalOrder(keyInfo, exOrd);		
	}
	
	public void changeExternalOrderParcelStatus(String orderCode, OrderStatus orderStatus) {
		logger.info("changeExternalOrderParcelStatus:: orderCode {} - orderStatus {}", orderCode, orderStatus);
		ExternalOrderBooking externalOrderBooking = this.findByOrderCodeWithPartials(orderCode);
		if(externalOrderBooking != null) {
			List<ExternalOrderPartial> partials = externalOrderBooking.getPartials();
			for(ExternalOrderPartial partial : partials) {
				try {
					partial.setOrderStatus(orderStatus);
					partial.setUpdated(new Date());
					this.externalOrderPartialRepo.save(partial);
				} catch(Exception ex) {
					logger.warn("changeExternalOrderParcelStatus:: waybill {} - error {}", partial.getWaybill(), ex.getMessage());
				}
			}
		}
	}
}
