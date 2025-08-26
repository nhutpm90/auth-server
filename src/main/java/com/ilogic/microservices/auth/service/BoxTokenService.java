package com.ilogic.microservices.auth.service;

import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import javax.persistence.EntityNotFoundException;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import com.ilogic.microservices.auth.model.Account;
import com.ilogic.microservices.auth.model.Box;
import com.ilogic.microservices.auth.model.BoxActionType;
import com.ilogic.microservices.auth.model.BoxGoodsStatus;
import com.ilogic.microservices.auth.model.BoxSize;
import com.ilogic.microservices.auth.model.BoxToken;
import com.ilogic.microservices.auth.model.Hub;
import com.ilogic.microservices.auth.model.HubType;
import com.ilogic.microservices.auth.model.external.ExternalApiKey;
import com.ilogic.microservices.auth.model.external.ExternalPartnerCustomConfig;
import com.ilogic.microservices.auth.model.order.MileInfo;
import com.ilogic.microservices.auth.model.order.OrderBooking;
import com.ilogic.microservices.auth.model.order.Parcel;
import com.ilogic.microservices.auth.model.order.ParcelDimension;
import com.ilogic.microservices.auth.model.pricing.MileType;
import com.ilogic.microservices.auth.model.route.Location;
import com.ilogic.microservices.auth.model.wrapper.BoxTokenWrapper;
import com.ilogic.microservices.auth.model.wrapper.BoxWrapper;
import com.ilogic.microservices.auth.model.wrapper.BranchNameZaloSmsMessageRequest;
import com.ilogic.microservices.auth.model.wrapper.BranchNameZaloSmsRequest;
import com.ilogic.microservices.auth.model.wrapper.HubDetailWrapper;
import com.ilogic.microservices.auth.model.wrapper.OrderBoxWrapper;
import com.ilogic.microservices.auth.repo.BoxRepo;
import com.ilogic.microservices.auth.repo.BoxTokenRepo;
import com.ilogic.microservices.auth.repo.HubRepo;
import com.ilogic.microservices.auth.repo.externalapikey.ExternalApiKeyRepo;
import com.ilogic.microservices.auth.repo.externalapikey.ExternalPartnerCustomConfigRepo;
import com.ilogic.microservices.auth.repo.order.OrderBookingRepo;
import com.ilogic.microservices.auth.service.exception.BoxException;
import com.ilogic.microservices.auth.service.external.ExternalEventRuleService;
import com.ilogic.microservices.auth.service.external.ExternalHubService;
import com.ilogic.microservices.auth.service.externalorder.ExternalOrderBookingService;
import com.ilogic.microservices.auth.service.operation.OrderReportService;
import com.ilogic.microservices.auth.util.AuthConstant;
import com.ilogic.microservices.auth.util.BoxUtil;
import com.ilogic.microservices.auth.util.DateUtil;
import com.ilogic.microservices.auth.util.RestUtil;
import com.ilogic.microservices.auth.util.SecurityUtil;
import com.ilogic.microservices.auth.util.StringUtil;
import com.ilogic.microservices.model.order.OrderStatus;
import com.ilogic.microservices.model.order.OrderType;

@Service
public class BoxTokenService {	
	
	@Value("${otp.length}")
	protected int otpLength;	
	@Value("${app.download}")
	protected String appDownload;
	
	@Value("${otp.sms}")
	protected boolean otpSms;
	@Value("${otp.fcm}")
	protected boolean otpFcm;
	@Value("${otp.email}")
	protected boolean otpEmail;
	
	@Value("${website.domain}")
	private String websiteDomain;	
	
	@Autowired
	ExternalEventRuleService eventRuleService;
	
	@Autowired
	ExternalHubService externalHubService;

	@Autowired
	OrderBookingRepo orderBookingRepo;
	
	@Autowired
	OrderReportService orderReportService;	
	
	@Autowired
	ExternalOrderBookingService exOrderBookingService;

	@Autowired
	HubRepo hubRepo;

	@Autowired
	BoxRepo boxRepo;

	@Autowired
	BoxTokenRepo boxTokenRepo;

	@Autowired
	RestUtil restUtil;

	@Autowired
	AccountService accountService;

	@Autowired
	HubService hubService;
	
	@Autowired 
	KeyService keyService;

	@Autowired
	ExternalPartnerCustomConfigRepo externalPartnerCustomConfigRepo;
	
	@Autowired
	ExternalApiKeyRepo externalApiKeyRepo;
	
	@Autowired
	Gson gs;
	
	private static Logger logger = LoggerFactory.getLogger(BoxTokenService.class);
	private static final List<OrderStatus> atHubAcceptedList = 
			Arrays.asList(
					OrderStatus.FO_AT_HUB, 
					OrderStatus.SO_AT_HUB,
					OrderStatus.EO_AT_HUB,
					OrderStatus.FO_ACCEPTED, 
					OrderStatus.SO_PICKUP_ACCEPTED,
					OrderStatus.EO_PICKUP_ACCEPTED);
	private static final List<OrderStatus> atHubForCollectionList = 
			Arrays.asList(
					OrderStatus.FO_AT_HUB_FOR_COLLECTION, 
					OrderStatus.SO_AT_HUB_WAITING_FOR_COLLECT,
					OrderStatus.EO_AT_HUB_WAITING_FOR_COLLECT, 
					OrderStatus.BOX_BOOKING_AT_HUB_FOR_COLLECTION);
	
	private static final List<OrderStatus> deliveryFailList = 
			Arrays.asList(
					OrderStatus.FO_DELIVERY_FAIL, 
					OrderStatus.SO_DELIVERY_FAIL,
					OrderStatus.EO_DELIVERY_FAIL, 
					OrderStatus.BOX_BOOKING_DELIVERY_FAIL);

	public BoxTokenWrapper useNewBox(String hubCode, 
			String orderCode, ParcelDimension parcelSize, 
			BoxSize boxSize, String usedBy) throws BoxException {
		Hub hub = hubRepo.findHubByHubCode(hubCode);
		if (hub == null){
			throw new BoxException(AuthConstant.ERR_HUB_NOTFOUND, "Not found Hub " + hubCode);
		}		
		OrderBooking ord = orderBookingRepo.findByOrderCode(orderCode);
		if (ord == null) {
			throw new BoxException(AuthConstant.ERR_ORDER_NOT_FOUND, "Not found order " + orderCode);
		}		
		// Get random box that is available
//		Box box = hubService.getRandomBox(hubCode, boxSize, false);
		Box box = hubService.reserveRandomBox(hubCode, boxSize, false);
		box = BoxUtil.reserveSubBoxForOrder(box, parcelSize, orderCode);
		if (box == null) {
			logger.info("Not found any available box of hub {} that matching size {}", 
					hubCode, boxSize);
			throw new BoxException(AuthConstant.ERR_NO_BOX_AVAILABLE, "Not available box with size " + boxSize 
					+ " at hub " + hubCode);
		}		
		box = boxRepo.save(box);		
		logger.info("Reserved box {} size {} for order {} at hub {}. Generate box token ...", 
				box.getId(), box.getBoxSize(), orderCode, hubCode);
		BoxToken b = this.generateDropoffBoxToken(hub, box, ord, parcelSize, "");
		BoxTokenWrapper ret = new BoxTokenWrapper(b);
		ret.setWaybill(ord.getPartnerWaybill());
		return ret;
	}
		
	public BoxToken deactivateBoxToken(BoxToken boxToken, String usedBy) {
		boxToken.setActive(false);
		boxToken.setUsedBy(usedBy);
		boxToken.setUsedDate(new Date());
		return boxTokenRepo.save(boxToken);
	}
	
	public BoxToken deactivateBoxToken(String phoneNumber, 
			BoxActionType actionType, String orderCode, long boxId){
		logger.info("deactivateBoxToken if is still active - phoneNumber {} - actionType {} - orderCode {} - boxId {}",
				phoneNumber, actionType, orderCode, boxId);
		BoxToken bt = boxTokenRepo.getActiveBoxTokenByPhoneNumberAndOrderCodeAndBoxId(
				phoneNumber, actionType, orderCode, boxId);
		if (bt == null) {
			return null;
		}
		return this.deactivateBoxToken(bt, phoneNumber);
	}	
	
	//@Transactional
	public List<BoxTokenWrapper> generateBoxToken(String orderCode, String hubCode) throws BoxException {
		Hub hub = hubRepo.findHubByHubCode(hubCode);
		final OrderBooking orderBooking = orderBookingRepo.findByOrderCode(orderCode);
		ParcelDimension parcelSize = orderBooking.getParcels().get(0).getSize();
		return this.generateBoxToken(orderBooking, parcelSize, hub);
	}
		
	//@Transactional
	public List<BoxTokenWrapper> generateBoxToken(String orderCode, ParcelDimension parcelSize, Hub hub) throws BoxException {
		final OrderBooking orderBooking = orderBookingRepo.findByOrderCode(orderCode);
		return this.generateBoxToken(orderBooking, parcelSize, hub);
	}
	
	public List<BoxTokenWrapper> generateBoxToken(OrderBooking orderBooking, 
			ParcelDimension parcelSize, Hub hub) throws BoxException {
        List<Box> availableBoxes = this.findBoxesAvailable(hub);
        ExternalApiKey apiKey = exOrderBookingService.retrieveApiKey(
        		orderBooking.getOrderType(), orderBooking.getOrderCode());
        
        // Determine box mode & choose boxes
        List<Parcel> parcels = orderBooking.getParcels();
        String boxMode = (apiKey == null) ? AuthConstant.MULTI_BOXES
        		: apiKey.getBoxMode();
        int numRequiredBoxes = AuthConstant.SINGLE_BOX.equals(boxMode) ? 1 : parcels.size();        
        List<Box> choosenBoxes = BoxUtil.filterBoxByParcels(availableBoxes, parcels,
				orderBooking.getOrderCode(), boxMode);
		if (choosenBoxes.size() < numRequiredBoxes) {
			throw new BoxException(AuthConstant.ERR_NOT_ENOUGH_BOX_FOR_ORDER);
		}        
		boxRepo.save(choosenBoxes);
		
		//hubService.updateHubUsedCapacity(BoxActionType.DROPOFF, choosenBoxes, hub.getCode());
		if (hub.getCode().equalsIgnoreCase(orderBooking.getPickupHubCode())) {
			logger.info("Reserved box for order {} at Pick-up hub {}. Not generate box token",
					orderBooking.getOrderCode(), hub.getCode());
			return null;
		}
		logger.info("Reserved box for order {} at DropOff hub {}. Generate box token ...", 
	    		orderBooking.getOrderCode(), hub.getCode());
		List<BoxToken> lst = 
				choosenBoxes.stream().map(b -> {
					return this.generateDropoffBoxToken(
							hub, b, orderBooking, parcelSize, "");
				}).collect(Collectors.toList());
		final List<BoxToken> boxTokens = boxTokenRepo.save(lst);
		return boxTokens.stream().map(boxToken -> new BoxTokenWrapper(boxToken)).collect(Collectors.toList());
	}
		
	public BoxToken generateDropoffBoxToken(Hub hub, Box box, OrderBooking ord, 
			ParcelDimension parcelSize, String secretKey){
		BoxToken boxToken = new BoxToken();
		boxToken.setActive(true);
		boxToken.setBox(box);
		boxToken.setCreateDate(new Date());
		boxToken.setHub(hub);
		boxToken.setOrder(ord);
		boxToken.setParcelDimension(parcelSize);
		boxToken.setBoxTokenType(BoxActionType.DROPOFF);
		if (!StringUtils.isEmpty(secretKey)) {
			boxToken.setToken(secretKey);
		}
		orderReportService.reserveBox(ord.getOrderCode(), 
				ord.getPickupHubCode(), ord.getDropOffHubCode(), hub.getCode());
		return boxToken;
	}
	
	@Transactional
	public BoxToken generatePickupBoxToken(long boxId, 
			String orderCode, ParcelDimension parcelDimension) throws BoxException {
		OrderBooking ord = orderBookingRepo.findByOrderCode(orderCode);
		if (ord == null) {
			throw new BoxException(AuthConstant.ERR_ORDER_NOT_FOUND, "Not found order " + orderCode);
		}
		ExternalApiKey apiKey = exOrderBookingService.retrieveApiKey(orderCode);
		String smsTemplate = (apiKey != null) ? 
        		eventRuleService.getTemplate(apiKey.getServiceId(), 0, AuthConstant.SMS) : "";
        String emailTemplate = (apiKey != null) ? 
        		 eventRuleService.getTemplate(apiKey.getServiceId(), 0, AuthConstant.EMAIL) : "";
     
        boolean sms = (apiKey != null) ? !StringUtils.isEmpty(smsTemplate) : true;
        boolean email = (apiKey != null) ? !StringUtils.isEmpty(emailTemplate) : true;
        String serviceName = (apiKey != null) ? apiKey.getServiceName() : "";	        
		return this.generatePickupBoxToken(null, boxId, ord, parcelDimension, 
				sms, smsTemplate, "", email, emailTemplate, serviceName);
	}

	public BoxToken generatePickupBoxToken(
			String hubCode, Long boxId, 
			OrderBooking order, ParcelDimension parcelDimension,
			boolean notifySms, String smsContent, String latestDate,
			boolean notifyEmail, String emailTemplate, String serviceName) throws BoxException {
		return this.generatePickupBoxToken(hubCode, boxId, order, parcelDimension, 
				notifySms, smsContent, latestDate, 
				notifyEmail, emailTemplate, serviceName, false, "");
	}
	
	//@Transactional
	public BoxToken generatePickupBoxToken(
			String hubCode, Long boxId, 
			OrderBooking order, ParcelDimension parcelDimension,
			boolean notifySms, String smsContent, String latestDate,
			boolean notifyEmail, String emailTemplate, String serviceName,
			boolean notifyZalo, String zaloContent) throws BoxException {
		logger.info("Generate PICKUP token hubCode {} boxId {} orderCode {} status {}",
				hubCode, boxId, order.getOrderCode(), order.getOrderStatus());
		logger.info("notifySms {} smsContent {} latestDate {} notifyEmail {} emailTemplate {}",
				notifySms, smsContent, latestDate, notifyEmail, emailTemplate);
		logger.info("notifyZalo {} zaloContent {}", notifyZalo, zaloContent);
		BoxToken b = null;
		try {
			if (!atHubAcceptedList.contains(order.getOrderStatus())
					&& !atHubForCollectionList.contains(order.getOrderStatus())) {
				logger.info("Not generate PICKUP box token if order is not in *_at_hub_for_collection or *_at_hub status");
				return null;
			}
			Hub hub = null;
			if (!StringUtils.isEmpty(hubCode)) {
			   hub = hubRepo.findHubByHubCode(hubCode);
			} else {
			   hub = this.getPickupHubForOrder(order);
			}
			
			logger.info("generatePickupBoxToken:: boxId:: {} ", boxId);
			Box box = null;
			if(boxId != null) {
				box = boxRepo.findOne(boxId);
			}

			BoxToken boxToken = new BoxToken();
			boxToken.setActive(true);
			boxToken.setBox(box);
			boxToken.setCreateDate(new Date());
			boxToken.setHub(hub);
			boxToken.setOrder(order);
			boxToken.setToken(keyService.generateOtp(6));
			boxToken.setParcelDimension(parcelDimension);
			boxToken.setBoxTokenType(BoxActionType.PICKUP);
			// Only receiver can use PICKUP token for collecting parcel
			if (atHubForCollectionList.contains(order.getOrderStatus())) {
				boxToken.setPhoneNumber(order.getDropOffInfo().getPhoneNumber());
			}
			b = boxTokenRepo.save(boxToken);	
			String ordCode = OrderType.isExternalOrderType(order.getOrderType()) ?
					order.getPartnerWaybill() : order.getOrderCode();
			String email = order.getDropOffInfo().getEmail();
			email = StringUtils.isEmpty(email) ? this.getEmail(boxToken.getPhoneNumber()) : email;
			this.sendBoxToken(ordCode, Arrays.asList(b), 
					boxToken.getPhoneNumber(),
					email, 
					notifySms, smsContent, latestDate,
					notifyEmail, emailTemplate, serviceName, notifyZalo, zaloContent);			
			return boxToken;
		} catch(Exception e) {
			logger.error("Failed to generate PICKUP token", e);
			return b;
		} finally {
			orderReportService.putToBox(order.getOrderCode(), 
					order.getPickupHubCode(), order.getDropOffHubCode(),
					hubCode);
		}
	}
	
	private String getEmail(String username){
		try {
			Account acct = accountService.findAccountByUsername(username);
			return acct.getEmail();
		} catch (UsernameNotFoundException ex) {
			return "";
		}		
	}
	
	//@Transactional
	public Map<String, Object> verifyToken(Boolean returnedOrder, String hubCode, String last4phoneNumber, String token) throws BoxException {	
		logger.info("verifyToken - returnedOrder {} - hubCode {} - last4phoneNumber {} - token {}",
				returnedOrder, hubCode, last4phoneNumber, token);
		if ((returnedOrder == null) || (!returnedOrder)) {

			List<BoxToken> boxTokens = boxTokenRepo.getLatestBoxToken(hubCode, token, BoxActionType.PICKUP);
			try {
				for(BoxToken boxToken : boxTokens) {
					if(StringUtils.endsWithIgnoreCase(boxToken.getPhoneNumber(), last4phoneNumber)) {
						OrderBooking ord = boxToken.getOrder();
						OrderStatus orderStatus = ord.getOrderStatus();
						if(OrderStatus.BOX_BOOKING_RETURNED_TO_SENDER.equals(orderStatus)) {
							logger.info("DEBUG::pickupOrder::{}::open-box::found return order hubCode {} - orderCode {} - last4phoneNumber {} - token {}", 
									ord.getPartnerWaybill(), hubCode, ord.getOrderCode(), last4phoneNumber, token);
							throw new BoxException(AuthConstant.ERR_ALREADY_RETURNED_TO_SENDER);
						}
						break;
					}
				}
			} catch(Exception ex) {
				logger.error("DEBUG::pickupOrder::last4phoneNumber {} - token {} - error {}", 
						last4phoneNumber, token, ex.getMessage());
			}
			
			BoxToken boxToken = boxTokenRepo.getActiveBoxToken(hubCode, token, BoxActionType.PICKUP);
			Map<String, Object> ret = this.useBoxToken(boxToken, hubCode, last4phoneNumber, token);
			try {
				OrderBooking ord = boxToken.getOrder();
				logger.info("DEBUG::pickupOrder::{}::open-box:: hubCode {} - orderCode {} - last4phoneNumber {} - token {} - ret {}", 
						ord.getPartnerWaybill(), hubCode, ord.getOrderCode(), last4phoneNumber, token,  this.gs.toJson(ret));
			} catch(Exception ex) {
				logger.error(ex.getMessage());
			}
			return ret;
		}
		
		BoxToken returnToken = boxTokenRepo.getActiveBoxToken(hubCode, token, BoxActionType.RETURN);
		return this.useBoxToken(returnToken, hubCode, last4phoneNumber, token);
	}
	
	//@Transactional
	public Map<String, Object> verifyToken(Boolean returnedOrder, String hubCode, String last4phoneNumber, 
			String token, String orderCode) throws BoxException {	
		if ((returnedOrder == null) || (!returnedOrder)) {
			BoxToken boxToken = boxTokenRepo.getActiveOrderToken(hubCode, token, orderCode, BoxActionType.PICKUP);
			return this.useBoxToken(boxToken, hubCode, last4phoneNumber, token);
		}
		
		BoxToken returnToken = boxTokenRepo.getActiveOrderToken(hubCode, token, orderCode, BoxActionType.RETURN);
		return this.useBoxToken(returnToken, hubCode, last4phoneNumber, token);
	}
	
	
	private Map<String, Object> useBoxToken(BoxToken boxToken, 
			String hubCode, String last4phoneNumber, String token) throws BoxException {
		if (boxToken == null) {
			logger.error("DEBUG::pickupOrder::{}::open-box:: box token not found", token);
			throw new BoxException(AuthConstant.ERR_BOX_NOTFOUND, 
					"Not found any active PICKUP token '" + token + "' at " + hubCode);
		}		
		if (!StringUtils.endsWithIgnoreCase(boxToken.getPhoneNumber(), last4phoneNumber)) {
			logger.error("DEBUG::pickupOrder::{}::open-box:: wrong phone number {} - {}", 
					token, boxToken.getPhoneNumber(), last4phoneNumber);
			throw new BoxException(AuthConstant.ERR_BOX_NOT_MATCH_PHONENUMBER,
					"Token '" + token + "' is not match with 4-digit phone number " + last4phoneNumber);
		}
		OrderBooking ord = boxToken.getOrder();
	    if (this.notAtHubParcel(ord.getOrderStatus())) {
	    	logger.error("DEBUG::pickupOrder::{}::open-box:: wrong status {}", token, ord.getOrderStatus());
			throw new BoxException(AuthConstant.ERR_ORDER_INVALID_STATUS, 
					"Order " + ord.getOrderCode() + " is NOT at " + hubCode);
		}
	    
	    Map<String, Object> ret = new HashMap<String, Object>();
	    
	    Hub hub = this.hubService.findByHubCode(hubCode);
	    if(hub.getHubType() == HubType.HUB_AUTO) {
	    	Box b = boxToken.getBox();
	    	ret.put(AuthConstant.BOX, new BoxWrapper(b, b.getSubBoxes()));
	    	ret.put(AuthConstant.ORDER, new OrderBoxWrapper(ord));	
	    	
	    	String usedBy = boxToken.getPhoneNumber();
//	    	boxTokenRepo.verifyBoxToken(usedBy, new Date(), boxToken.getBox().getId(), boxToken.getBoxTokenType(), token);
	    	boxTokenRepo.verifyBoxTokenWithoutChangeStatus(usedBy, new Date(), boxToken.getBox().getId(), boxToken.getBoxTokenType(), token);
	    	logger.info("Last4phoneNumber {} used token {} of order {} at hub {} at boxCode {}", 
	    			last4phoneNumber, token, ord.getOrderCode(), hubCode, boxToken.getBox().getCode());
	    } else {
	    	// manual hub
	    	ret.put(AuthConstant.ORDER, new OrderBoxWrapper(ord));
	    	String usedBy = boxToken.getPhoneNumber();
	    	
	    	boxToken.setActive(false);
	    	boxToken.setUsedBy(usedBy);
	    	boxToken.setUsedDate(new Date());
	    	boxTokenRepo.save(boxToken);
	    }
		
	    boolean requireSignature = false;
    	ExternalApiKey externalApiKey = this.exOrderBookingService.retrieveApiKey(ord);
    	if(externalApiKey != null && externalApiKey.getPickupSignature() != null) {
    		requireSignature = externalApiKey.getPickupSignature().booleanValue();
    	} else {
    		logger.info("Last4phoneNumber:: not found api key:: orderCode {}", ord.getOrderCode());
    	}
    	
    	String navigation = AuthConstant.NO_SIGNATURE;
    	if(requireSignature) {
    		navigation = AuthConstant.SIGNATURE;
    	}
    	logger.info("useBoxToken:: requireSignature {} - navigation {}", requireSignature, navigation);
    	ret.put(AuthConstant.NAVIGATION, navigation);
		return ret;
	}
	
	//@Transactional
	public BoxTokenWrapper verifyBoxToken(String hubCode, String last4phoneNumber, String token, String orderCode) throws BoxException {
		logger.info("Verify box token - hub {} - last4phoneNumber {} - token {} - order code {}",
				hubCode, last4phoneNumber, token, orderCode);
		HubDetailWrapper hub = hubService.getDetailByHubCode(hubCode);
		if (hub == null) {
			throw new EntityNotFoundException("No Hub with code:" + hubCode);
		}
		
		BoxToken boxToken = boxTokenRepo.getBoxTokenGeneratorByToken(hub.getId(), token);
		if (boxToken == null) {
			throw new EntityNotFoundException("No BoxToken with token: " + token);
		}
		String usedBy = SecurityUtil.getCurrentUserName();
		OrderBooking orderBooking = orderBookingRepo.findByOrderCode(boxToken.getOrder().getOrderCode());
		if (!boxToken.isActive() && StringUtils.isEmpty(boxToken.getUsedBy())) {
			throw new BoxException(AuthConstant.ERR_BOX_TOKEN_EXPIRED, "No BoxToken or BoxToken is not active:" + token);
		} else if (!boxToken.isActive() && usedBy.equals(boxToken.getUsedBy())) {
			return new BoxTokenWrapper(boxToken, orderBooking);
		} 

		Box box = boxToken.getBox();
		// if hub is auto, token will be verified by the last 4 of phoneNumber and token
		if (box.getBoxType() == HubType.HUB_AUTO) {
			if (!StringUtils.endsWithIgnoreCase(boxToken.getPhoneNumber(), last4phoneNumber)) {
				throw new BoxException(AuthConstant.ERR_BOX_NOT_MATCH_PHONENUMBER,
						"BoxToken is not match with phone number:" + last4phoneNumber);
			}
			if (!StringUtils.isEmpty(orderCode) && !orderCode.equalsIgnoreCase(boxToken.getOrder().getOrderCode())) {
				throw new BoxException(AuthConstant.ERR_BOX_NOT_MATCH_ORDER_CODE,
						"BoxToken is not match with order code:" + orderCode);
			}
		}
		boxTokenRepo.verifyBoxToken(usedBy, new Date(), boxToken.getBox().getId(), 
				boxToken.getBoxTokenType(), token);		
		return new BoxTokenWrapper(boxToken, orderBooking);
	}

	//@Transactional
	public List<BoxTokenWrapper> resendBoxToken(String orderCode) throws BoxException {
		List<BoxToken> boxToken = boxTokenRepo.getActiveBoxTokenByOrderCode(
				BoxActionType.PICKUP, orderCode);
		if (boxToken == null || boxToken.isEmpty()) {
			logger.warn("No BoxToken for order:" + orderCode);
			throw new BoxException(AuthConstant.ERR_NO_ENTITY);
		}
		this.sendBoxToken(orderCode, boxToken, this.getEmail(boxToken.get(0).getPhoneNumber()));
		return boxToken.stream().map(b -> new BoxTokenWrapper(b)).collect(Collectors.toList());
	}
	
	public List<BoxTokenWrapper> getBoxTokenByOrderCode(String orderCode,
			BoxActionType boxActionType) throws BoxException {
		List<BoxToken> boxToken = boxTokenRepo.getActiveBoxTokenByOrderCode(
				boxActionType, orderCode);
		if (boxToken == null) {
			throw new BoxException(AuthConstant.ERR_NO_ENTITY);
		}
		return boxToken.stream().map(b -> new BoxTokenWrapper(b)).collect(Collectors.toList());
	}

	public void sendBoxToken(String orderCode, final List<BoxToken> boxTokens, String email) {
		for (BoxToken generator : boxTokens) {
			// Not send SMS/FCM/Email if not yet determined associated phone number
			if (!StringUtils.isEmpty(generator.getPhoneNumber())) {
				Hub hub = hubRepo.findHubByHubCode(generator.getHub().getCode());
				String operatingHour = DateUtil.operatingHour(hub.getStartWorkingHour(), hub.getEndWorkingHour());
				if (otpSms) {
					String smsCodeResult = (restUtil.sendBoxTokenSms(
							this.getServiceId(generator),
							"", "",
							generator.getPhoneNumber(), generator.getToken(), orderCode, 					
							hub.getPlaceName(),
							hub.getLocation().getAddress(),
							operatingHour,
							hub.getShortenMapUrl(),
							hub.getHubType(),
							this.appDownload));
					generator.setSmsCodeResult(smsCodeResult);
				}
				if (otpFcm) {
					restUtil.sendBoxTokenFcm(generator.getPhoneNumber(), generator.getToken(), orderCode, 					
							hub.getPlaceName(),
							hub.getShortenMapUrl());
				}
				if (otpEmail && !StringUtils.isEmpty(email)) {
					OrderBooking ord = generator.getOrder();
					String recipient = ord.getDropOffInfo().getName();
					String otp = generator.getToken();
					String qr = StringUtil.qrCollectionCode(ord.getDropOffInfo().getPhoneNumber(), otp);
					// add prefix for touchless pickup
					qr = this.wrapTouchlessPickup(qr);
					restUtil.sendBoxTokenEmail(
							email, "", "", 
							otp, qr, orderCode, 
							recipient, 
							hub.getPlaceName(), hub.getLocation().getAddress(), 
							operatingHour,
							hub.getShortenMapUrl(), websiteDomain);
				}
			}			
		}
		boxTokenRepo.save(boxTokens);
	}
	
	private String getServiceId(BoxToken bt){
		OrderBooking ord = bt.getOrder();
		if (OrderType.isExternalOrderType(ord.getOrderType())){
			return ord.getCreatedBy();
		}
		return "";
	}
	
	private Map<String, String> partnerCustomConfigs(String serviceId, String hubCode) {
		Map<String, String> ret = new HashMap<>();
		try {
			logger.info("partnerCustomConfigs:: serviceId {}", serviceId);
			if(serviceId == null || serviceId.isEmpty()) {
				logger.warn("partnerCustomConfigs:: not found service {}", serviceId);
				return ret;
			}
			ExternalApiKey externalApiKey = this.externalApiKeyRepo.findByServiceIdNew(serviceId);
			if(externalApiKey == null) {
				logger.warn("partnerCustomConfigs:: not found apiKey:: serviceId {}", serviceId);
				return ret;
			}
			
			Boolean useCustomConfig = externalApiKey.getUseCustomConfig();
			if(useCustomConfig == null || !useCustomConfig) {
				logger.warn("partnerCustomConfigs:: skip customConfigs:: serviceId {} - useCustomConfig {}", 
						serviceId, useCustomConfig);
				return ret;
			}
			
			List<ExternalPartnerCustomConfig> customConfigs = externalApiKey.getCustomConfigs();
			if(customConfigs == null || customConfigs.isEmpty()) {
				logger.warn("partnerCustomConfigs:: not found customConfigs:: serviceId {}", serviceId);
				return ret;
			}
			
			for(ExternalPartnerCustomConfig customConfig : customConfigs) {
				try {
					String customConfigJson = customConfig.getJsonConfig();
					if(hubCode != null && hubCode.equals(customConfig.getHubCode()) 
							&& customConfigJson != null && !customConfigJson.isEmpty()) {
						Type type = new TypeToken<HashMap<String, String>>() {}.getType();
						Map<String, String> customConfigMap = gs.fromJson(customConfigJson, type);
						ret.putAll(customConfigMap);
						break;
					}
				} catch(Exception ex) {
					logger.warn("partnerCustomConfigs:: serviceId {} - customConfigId {} - jsonConfig {} - ex {}", 
							serviceId, customConfig.getId(), customConfig.getJsonConfig(), ex.getMessage());
				}
			}
		} catch(Exception ex) {
			logger.error("partnerCustomConfigs:: serviceId {} - ex {}", serviceId, ex.getMessage());
		}
		
		logger.info("partnerCustomConfigs:: serviceId {} - ret {}", serviceId, gs.toJson(ret));
		return ret;
	}

	public void sendBoxToken(String orderCode, final List<BoxToken> boxTokens, 
			String phoneNumber, String email,
			boolean notifySms, String smsTemplate, String latestDate,
			boolean notifyEmail, String emailTemplate, String serviceName,
			boolean notifyZalo, String zaloTemplate) {
		logger.info("sendBoxToken: serviceName {} - orderCode {} - notifySms {} - phone {} - notifyEmail {} - email {} - notifyZalo {} - zaloTemplate {}", 
				serviceName, orderCode, notifySms, phoneNumber, notifyEmail, email, notifyZalo, zaloTemplate);
		for (BoxToken generator : boxTokens) {
			Hub hub = hubRepo.findHubByHubCode(generator.getHub().getCode());
			String serviceId = this.getServiceId(generator);
			String hubPlaceName = externalHubService.getStationName(serviceId, 
					hub.getCode(), hub.getPlaceName());
			String hubPlaceAddress = hub.getLocation().getAddress();
			
			// custom configs begin
			Map<String, String> partnerCustomConfigs = this.partnerCustomConfigs(serviceId, hub.getCode());
			
			String placeName = partnerCustomConfigs.get("{place_name}");
			if(!StringUtils.isEmpty(placeName)) {
				hubPlaceName = placeName;
			}
			String placeAddress = partnerCustomConfigs.get("{place_address}");
			if(!StringUtils.isEmpty(placeAddress)) {
				hubPlaceAddress = placeAddress;
			}
			String operatingTime = partnerCustomConfigs.get("{operating_time}");
			// custom configs end
			
			String operatingHour = DateUtil.operatingHour(hub.getStartWorkingHour(), hub.getEndWorkingHour());
			// custom configs begin
			if(!StringUtils.isEmpty(operatingTime)) {
				operatingHour = operatingTime;
			}
			logger.info("sendBoxToken:: smsTemplate {} - hubPlaceName {} - hubPlaceAddress {} - operatingHour {}", 
					smsTemplate, hubPlaceName, hubPlaceAddress, operatingHour);
			// custom configs end
			logger.info("sendBoxToken: serviceId {} - hubType {} - notifySms {} - otpSms {} - smsTemplate {}", 
					serviceId, hub.getHubType(), notifySms, otpSms, smsTemplate);
			
			try {
				OrderBooking order = generator.getOrder();
				String smsContent = restUtil.smsContent(smsTemplate, order.getOrderCode(),
						hubPlaceName, hubPlaceAddress, operatingHour, latestDate, generator.getToken());
				logger.info("DEBUG::BOX-TOKEN::{}-{}:: smsContent {}", order.getCreatedBy(), order.getPartnerWaybill(), smsContent);
			} catch(Exception ex) {
				logger.error("sendBoxToken:: error {}", ex.getMessage());
			}
			if (notifySms && otpSms) {
				String smsCodeResult = (restUtil.sendBoxTokenSms(
						this.getServiceId(generator),
						smsTemplate, latestDate,
						phoneNumber, generator.getToken(), orderCode,
						hubPlaceName, hubPlaceAddress,
						operatingHour,
						hub.getShortenMapUrl(),
						hub.getHubType(),
						this.appDownload));
				generator.setPhoneNumber(phoneNumber);
				generator.setSmsCodeResult(smsCodeResult);
			}
			if (otpFcm) {
				restUtil.sendBoxTokenFcm(phoneNumber, generator.getToken(), orderCode, 					
						hubPlaceName,
						hub.getShortenMapUrl());
			}
			if (notifyEmail && otpEmail && !StringUtils.isEmpty(email)) {
				OrderBooking ord = generator.getOrder();
				String recipient = ord.getDropOffInfo().getName();
				String otp = generator.getToken();
				String qr = StringUtil.qrCollectionCode(ord.getDropOffInfo().getPhoneNumber(), otp);
				if(HubType.HUB_AUTO.equals(hub.getHubType())) {
					// add prefix for touchless pickup
					qr = this.wrapTouchlessPickup(qr);
				}
				restUtil.sendBoxTokenEmail(email, emailTemplate, serviceName,
						otp, qr, orderCode, 
						recipient,
						hubPlaceName, hubPlaceAddress,
						operatingHour,
						hub.getShortenMapUrl(), this.websiteDomain);
			}
			if(notifyZalo && !StringUtils.isEmpty(zaloTemplate)) {
				OrderBooking ord = generator.getOrder();
				String otp = generator.getToken();
				String ordCode = ord.getOrderCode();
				String hubName = hubPlaceName;
				
				restUtil.sendZaloMessage(zaloTemplate, phoneNumber, otp, ordCode, hubName);
			}
		}
		boxTokenRepo.save(boxTokens);
	}
	
	// DROP_OFF_BOX_BOOKING start
	public void sendReturnBoxToken(String smsContent, String phoneNumber,
			String emailContent, String email) {
		logger.info("sendReturnBoxToken: smsContent {} - phoneNumber {} - emailContent {} - email {}", 
				smsContent, phoneNumber, emailContent, email);
		
		if(smsContent != null && !smsContent.isEmpty()) {
			restUtil.sendSms(null, phoneNumber, smsContent);
		}
		
		if(emailContent != null) {
//			
		}
//			if (notifyEmail && otpEmail && !StringUtils.isEmpty(email)) {
//				OrderBooking ord = generator.getOrder();
//				String recipient = ord.getDropOffInfo().getName();
//				String otp = generator.getToken();
//				String qr = StringUtil.qrCollectionCode(ord.getDropOffInfo().getPhoneNumber(), otp);
//				if(HubType.HUB_AUTO.equals(hub.getHubType())) {
//					// add prefix for touchless pickup
//					qr = this.wrapTouchlessPickup(qr);
//				}
//				restUtil.sendBoxTokenEmail(email, emailTemplate, serviceName,
//						otp, qr, orderCode, 
//						recipient,
//						hubPlaceName, hub.getLocation().getAddress(),
//						operatingHour,
//						hub.getShortenMapUrl(), this.websiteDomain);
//			}
//		boxTokenRepo.save(boxTokens);
	}
	// DROP_OFF_BOX_BOOKING end
	
	public void sendReminder(String serviceId, String hubCode, 
			String orderCode, String partnerWaybill,
			String latestDate,
			String name, String phoneNumber, String email,
			boolean notifySms, String smsContent, 
			boolean notifyEmail, String emailTemplate, 
			boolean notifyZalo, String zaloTemplate,
			String serviceName) {
		logger.info("Send reminder: serviceName {} orderCode {} hubCode {} latest date {} - notifyEmail {} - email {} - notifySms {} - phoneNumber {} - notifyZalo {} - zaloTemplate {}", 
				serviceName, orderCode, hubCode, latestDate, notifyEmail, email, notifySms, phoneNumber, notifyZalo, zaloTemplate);
		List<BoxToken> boxTokens = boxTokenRepo.getActiveBoxTokenByHubCodeAndOrderCode(
				BoxActionType.PICKUP, hubCode, orderCode);
		Hub hub = hubRepo.findHubByHubCode(hubCode);
		String hubPlaceName = externalHubService.getStationName(serviceId, 
				hub.getCode(), hub.getPlaceName());
		String operatingHour = DateUtil.operatingHour(hub.getStartWorkingHour(), hub.getEndWorkingHour());
		logger.info("#active PICKUP token {} - hub place name {}", boxTokens.size(), hubPlaceName);
		for (BoxToken generator : boxTokens) {
			if (notifySms && !StringUtils.isEmpty(phoneNumber)) {
				restUtil.sendSmsCollectReminder(
						serviceId,
						smsContent, 
						hub, hubPlaceName,hub.getLocation().getAddress() , operatingHour,
						partnerWaybill, phoneNumber, 
						generator.getToken(), latestDate, this.appDownload);
			}
			if (notifyEmail && !StringUtils.isEmpty(email)) {
				String otp = generator.getToken();
				String qr = StringUtil.qrCollectionCode(phoneNumber, otp);
				// add prefix for touchless pickup
				qr = this.wrapTouchlessPickup(qr);
				restUtil.sendEmailCollectReminder(hub, hubPlaceName,
						partnerWaybill, name, 
						email, emailTemplate, serviceName, 
						otp, qr, latestDate, this.websiteDomain);
			}
			if (notifyZalo && !StringUtils.isEmpty(zaloTemplate) && !StringUtils.isEmpty(phoneNumber)) {
//				restUtil.sendSmsCollectReminder(
//						serviceId,
//						smsContent, 
//						hub, hubPlaceName,hub.getLocation().getAddress() , operatingHour,
//						partnerWaybill, phoneNumber, 
//						generator.getToken(), latestDate, this.appDownload);
				OrderBooking ord = generator.getOrder();
				String otp = generator.getToken();
				String ordCode = ord.getOrderCode();
				String hubName = hubPlaceName;
				String latestDateTime = "22:00 " + latestDate;
				restUtil.sendZaloRemindMessage(zaloTemplate, phoneNumber, otp, ordCode, hubName, latestDateTime);
			}
		}
	}

	/**
	 * Send box token to Hubber when shipper receives orders
	 * 
	 * @param boxTokens
	 */
	public void sendBoxTokenToHubberByFCM(final List<BoxToken> boxTokens) {
		for (BoxToken boxToken : boxTokens) {
			restUtil.notifyBoxTokenToHubberByFcm(boxToken.getOrder().getOrderCode(), boxToken.getBox().getCode(),
					boxToken.getBox().getDriverBoard(), boxToken.getHub().getCode());
		}

	}
    
	// TODO
	@Transactional
	public List<Box> restoreReservedBox(final Long orderId, 
			final OrderStatus orderStatus, String hubCode) {
		List<BoxToken> boxTokens = boxTokenRepo.getActiveBoxTokenByOrderId(orderId);
		if ((boxTokens != null) && !boxTokens.isEmpty()) {
			for (BoxToken b : boxTokens) {
				b.setActive(false);
			}
			boxTokenRepo.save(boxTokens);
		}
		final String orderCode = orderBookingRepo.findOne(orderId).getOrderCode();
		List<Box> boxes = boxRepo.findBoxByOrderCode(hubCode, orderCode);
		boxes = this.restoreBox(boxes, hubCode, orderCode);
		boxes = boxRepo.save(boxes);
		//hubService.updateHubUsedCapacity(BoxActionType.PICKUP, boxes, hubCode);
		return boxes;
	}

	private List<Box> findBoxesAvailable(Hub hub) throws BoxException {
		if (hub.getHubType() == HubType.HUB_AUTO) {
			return boxRepo.findAutoBoxesAvailable(hub.getCode());
		}
		return boxRepo.findManualBoxesAvailable(hub.getCode());
	}

	private List<Box> restoreBox(List<Box> boxes, String hubCode, String orderCode) {
		Hub hub = hubRepo.findHubByHubCode(hubCode);
		if (hub.getHubType() == HubType.HUB_AUTO) {
			return boxes.stream().map(box -> {
				box.getSubBoxes().removeIf(sb -> 1 == 1);
				box.setBoxGoodsStatus(BoxGoodsStatus.NOTHING);
				return box;
			}).collect(Collectors.toList());
		}
		// Manual Hub
		return boxes.stream().map(box -> {
			box.getSubBoxes().removeIf(sb -> orderCode.equalsIgnoreCase(sb.getOrderCode()));
			if (box.getSubBoxes().isEmpty()) {
				box.setBoxGoodsStatus(BoxGoodsStatus.NOTHING);
			}
			return box;
		}).collect(Collectors.toList());
	}

	private Hub getPickupHubForOrder(OrderBooking orderBooking) {
		String hubCode = orderBooking.getPickupHubCode();
		switch (orderBooking.getOrderType()) {
		case FO: 
		case EXTERNAL_FO: 
			hubCode = orderBooking.getDropOffHubCode();
			break;
		case SO:
		case EXTERNAL_SO:
			//logger.info("Order status: {} - current mile: {}"
			//		,orderBooking.getOrderCode(), orderBooking.getCurrentMileInfo().getMileType());
			if(orderBooking.getCurrentMileInfo().getMileType() == MileType.LAST_MILE 
			    && (orderBooking.getOrderStatus() == OrderStatus.SO_AT_HUB_WAITING_FOR_COLLECT)) {
				MileInfo currentMileInfo = orderBooking.getCurrentMileInfo();
				hubCode = currentMileInfo.getPickupHubCode();	
			}
			break;
		case EO:
		case EXTERNAL_EO:
			logger.info("Order status: {} - current mile: {}"
					,orderBooking.getOrderCode(), orderBooking.getCurrentMileInfo().getMileType());
			if(orderBooking.getCurrentMileInfo().getMileType() == MileType.LAST_MILE 
			    && (orderBooking.getOrderStatus() == OrderStatus.EO_AT_HUB_WAITING_FOR_COLLECT)) {
				MileInfo currentMileInfo = orderBooking.getCurrentMileInfo();
				hubCode = currentMileInfo.getPickupHubCode();	
			}
			break;
		default:
			break;
		}
		//logger.info("pickup hub code {} for order {} ", hubCode, orderBooking.getOrderCode());
		return hubRepo.findHubByHubCode(hubCode);
	}

	/**
	 * Send order message to receiver to collect when order is at sorting hub at last mile
	 * 
	 * @param boxTokens
	 * @param phoneNumber
	 */
	public void sendOrderMessageToReceiver(final Location pickupLocattion, final String orderCode, final String phoneNumber) {
		restUtil.sendOrderMessage(pickupLocattion.getPlaceName(), pickupLocattion.getAddress(), orderCode, phoneNumber);
	}
	
	public boolean isReserveBoxForOrder(String hubCode, long orderId) {
		List<BoxToken> boxTokens = boxTokenRepo.getActiveBoxTokenByOrderId(orderId);
		return boxTokens.stream().anyMatch(boxToken -> hubCode.equalsIgnoreCase(boxToken.getHub().getCode()));
	}
	
	public BoxToken getLatestBoxToken(String orderCode){
		PageRequest pageRequest = new PageRequest(0, 1,
				Sort.Direction.DESC, "createDate");
		List<BoxToken> tl = boxTokenRepo.getLatestBoxToken(orderCode, pageRequest);
		if ((tl != null) && (tl.size() > 0)) {
			return tl.get(0);
		}
		return null;
	}
	
	public BoxToken getLatestBoxTokenByType(String orderCode, BoxActionType tokenType){
		PageRequest pageRequest = new PageRequest(0, 1,
				Sort.Direction.DESC, "createDate");
		List<BoxToken> tl = boxTokenRepo.getLatestBoxTokenByType(orderCode, tokenType, pageRequest);
		if ((tl != null) && (tl.size() > 0)) {
			return tl.get(0);
		}
		return null;
	}
	
	public BoxTokenWrapper generateReturnedToken(String hubCode, String orderCode) throws BoxException {
		logger.info("Generate RETURN token - orderCode {}", orderCode);
		// Get active RETURN token
		String username = SecurityUtil.getCurrentUserName();
		List<BoxToken> rl = boxTokenRepo.getActiveBoxTokenByHubCodeAndOrderCode(BoxActionType.RETURN, hubCode, orderCode);
		if (rl != null) {
			for (BoxToken returnToken : rl) {
				if (returnToken.getPhoneNumber().equals(username)){
					return new BoxTokenWrapper(returnToken);	
				}
			}
			
			if (rl.size() > 0) {
				BoxToken returnToken = rl.get(0);
				final OrderBooking order = returnToken.getOrder();
				if (this.notAtHubParcel(order.getOrderStatus())) {
					logger.info("Not generate RETURN box token if order is not in *_at_hub_for_collection or *_at_hub or *_delivery_fail status");
					throw new BoxException(AuthConstant.ERR_ORDER_INVALID_STATUS);
				}
				
				// Generate RETURN token			
				return new BoxTokenWrapper(this.newReturnToken(returnToken, username));	
			}
		}
		
		// Get PICKUP token
		List<BoxToken> bl = boxTokenRepo.getBoxTokenByHubCodeAndOrderCode(BoxActionType.PICKUP, hubCode, orderCode);
		if ((bl != null) && (bl.size() > 0)) {
			BoxToken pickupToken = bl.get(0);
			final OrderBooking order = pickupToken.getOrder();
			if (this.notAtHubParcel(order.getOrderStatus())) {
				logger.info("Not generate RETURN box token if order is not in *_at_hub_for_collection or *_at_hub or *_delivery_fail status");
				throw new BoxException(AuthConstant.ERR_ORDER_INVALID_STATUS);
			}		
			// Generate RETURN token			
			return new BoxTokenWrapper(this.newReturnToken(pickupToken, username));	
		}
		return null;
	}
	
	private boolean notAtHubParcel(OrderStatus orderStatus){
		return !atHubAcceptedList.contains(orderStatus)
				&& !atHubForCollectionList.contains(orderStatus)
				&& !deliveryFailList.contains(orderStatus);
	}
	
	private BoxToken newReturnToken(BoxToken b, String username) {
		BoxToken boxToken = new BoxToken();
		boxToken.setActive(true);
		boxToken.setBox(b.getBox());
		boxToken.setCreateDate(new Date());
		boxToken.setHub(b.getHub());
		boxToken.setOrder(b.getOrder());
		boxToken.setToken(keyService.generateOtp(6));
		boxToken.setParcelDimension(b.getParcelDimension());
		boxToken.setBoxTokenType(BoxActionType.RETURN);
		boxToken.setPhoneNumber(username);
		return boxTokenRepo.save(boxToken);
	}
	
	public void associatePickupBoxToken(Long orderId, String phoneNumber) {
		logger.info("associatePickupBoxToken - order ID {} - phone number {}",
				orderId, phoneNumber);
		List<BoxToken> tokenList = boxTokenRepo.getActiveBoxTokenByOrderIdAndType(
				orderId, BoxActionType.PICKUP);
		if (tokenList != null) {
			tokenList = tokenList.stream().map(t -> {
				t.setPhoneNumber(phoneNumber);
				return t;
			}).collect(Collectors.toList());			
			boxTokenRepo.save(tokenList);
		}
	}
	
	public String getSecretKey(BoxActionType tokenType, Long orderId, String phoneNumber) {
		logger.info("getSecretKey - order ID {} - token type {}",
				orderId, tokenType);
		List<BoxToken> tokenList = boxTokenRepo.getActiveBoxTokenByOrderIdAndTypeAndPhoneNumber(
				orderId, tokenType, phoneNumber);
		if ((tokenList != null) && (tokenList.size() > 0)) {
			return tokenList.get(0).getToken();
		}
		
		return null;
	}
	
	public BoxToken renewToken(BoxToken token){
		if (token == null) {
			return token;
		}
		token.setToken(keyService.generateOtp(6));
		token.setActive(true);
		return boxTokenRepo.save(token);	
	}

	public String wrapTouchlessPickup(String qr) {
		String ret = AuthConstant.TOUCHLESS_PICKUP + qr;
		logger.info("wrapTouchless01:: " + ret);
		return ret;
	}
	
	public Boolean generateManualOpenBoxToken(String hubCode, String boxCode, Long orderId) throws BoxException {
		logger.info("generateManualOpenBoxToken:: hubCode {} - boxCode {} - orderId {}", 
				hubCode, boxCode, orderId);
		
		OrderBooking orderBooking = null;
		if(orderId != null) {
			orderBooking = this.orderBookingRepo.findOne(orderId);
			if(orderBooking == null) {
				logger.warn("Order not found:: orderId {}", orderId);
				throw new BoxException(AuthConstant.ERR_ORDER_NOT_FOUND);
			}
		}
		
		Hub hub = this.hubService.findByHubCode(hubCode);
		if(hub == null) {
			logger.warn("Hub not found:: hubCode {}", hubCode);
			throw new BoxException(AuthConstant.ERR_HUB_NOTFOUND);
		}
		
		Box box = null;
		List<Box> boxes = this.boxRepo.findBoxByHubCodeAndBoxCode(hubCode, boxCode);
		if(boxes != null && !boxes.isEmpty()) {
			box = boxes.get(0);
		}
		
		if(hub == null || box == null) {
			logger.warn("Box not found:: hubCode {} - boxCode {}", hubCode, boxCode);
			throw new BoxException(AuthConstant.ERR_BOX_NOTFOUND);
		}
		
		BoxToken boxToken = new BoxToken();
		boxToken.setHub(hub);
		boxToken.setBox(box);
		boxToken.setCreateDate(new Date());
		boxToken.setActive(false);
		boxToken.setOrder(orderBooking);
		boxToken.setOneTimeUse(true);
		boxToken.setBoxTokenType(BoxActionType.MANUAL_OPENBOX);
		boxToken.setToken(keyService.generateOtp(8));
		
		this.boxTokenRepo.save(boxToken);
		return true;
	}
	
	public void activateBoxToken(String orderCode, BoxActionType boxActionType) {
		logger.info("activateBoxToken:: orderCode {} - boxActionType {}", orderCode, boxActionType);
		List<BoxToken> boxTokens = this.boxTokenRepo.getBoxTokenByOrderCode(boxActionType, orderCode);
		for(BoxToken boxToken : boxTokens) {
			logger.info("activateBoxToken:: orderCode {} - phoneNumber {} - token {} - type {}", 
					orderCode, boxToken.getPhoneNumber(), boxToken.getToken(), boxToken.getBoxTokenType());
			boxToken.setActive(true);
			this.boxTokenRepo.save(boxToken);
		}
	}
	
	public List<BoxTokenWrapper> getBoxTokenHistory(String orderCode) throws BoxException {
		List<BoxToken> boxToken = boxTokenRepo.getBoxTokenByOrderCode(orderCode);
		if (boxToken == null) {
			throw new BoxException(AuthConstant.ERR_NO_ENTITY);
		}
		return boxToken.stream().map(b -> {
			BoxTokenWrapper ret = new BoxTokenWrapper(b);
			String token = null;
			if(b.getBoxTokenType() == BoxActionType.MANUAL_OPENBOX) {
				token = b.getToken();
			}
			ret.setToken(token);
			ret.setPhoneNumber(b.getPhoneNumber());
			ret.setTokenType(b.getBoxTokenType());
			return ret;
		}).collect(Collectors.toList());
	}
	
	public void changeBoxTokenPhoneNumber(String orderCode, String phoneNumber, BoxActionType boxActionType) {
		logger.info("changeBoxTokenPhoneNumber:: orderCode {} - phoneNumber {} - boxActionType {}", 
				orderCode, phoneNumber, boxActionType);
		List<BoxToken> boxTokens = this.boxTokenRepo.getBoxTokenByOrderCode(boxActionType, orderCode);
		for(BoxToken boxToken : boxTokens) {
			if(boxToken.getBoxTokenType() == boxActionType) {
				logger.info("changeBoxTokenPhoneNumber:: orderCode {} - old phoneNumber {} - new phoneNumber {}", 
						orderCode, boxToken.getPhoneNumber(), phoneNumber);
				boxToken.setPhoneNumber(phoneNumber);
				this.boxTokenRepo.save(boxToken);
			}
		}
	}
	
	public void generatePickupToken(String orderCode, String phoneNumber) {
		logger.info("generatePickupToken:: orderCode {} - phoneNumber {}", orderCode, phoneNumber);
		List<BoxToken> pickupBoxTokens = this.boxTokenRepo.getBoxTokenByOrderCode(BoxActionType.PICKUP, orderCode);
		if(pickupBoxTokens == null || pickupBoxTokens.isEmpty()) {
			
			List<BoxToken> dropoffBoxTokens = this.boxTokenRepo.getBoxTokenByOrderCode(BoxActionType.DROPOFF, orderCode);
			BoxToken dropOffBoxToken = dropoffBoxTokens.get(0);
			
			BoxToken boxToken = new BoxToken();
			boxToken.setActive(true);
			boxToken.setBox(dropOffBoxToken.getBox());
			boxToken.setCreateDate(new Date());
			boxToken.setHub(dropOffBoxToken.getHub());
			boxToken.setOrder(dropOffBoxToken.getOrder());
			boxToken.setToken(keyService.generateOtp(6));
			boxToken.setParcelDimension(dropOffBoxToken.getParcelDimension());
			boxToken.setBoxTokenType(BoxActionType.PICKUP);
			boxToken.setPhoneNumber(phoneNumber);
			boxTokenRepo.save(boxToken);
		}
	}
}
