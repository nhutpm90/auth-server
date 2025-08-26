package com.ilogic.microservices.auth.service;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

import javax.persistence.EntityNotFoundException;
import javax.transaction.Transactional;

import org.apache.commons.lang.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.PageRequest;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.RequestParam;

import com.google.gson.Gson;
import com.ilogic.microservices.auth.model.Account;
import com.ilogic.microservices.auth.model.Box;
import com.ilogic.microservices.auth.model.BoxActionType;
import com.ilogic.microservices.auth.model.BoxAudit;
import com.ilogic.microservices.auth.model.BoxGoodsStatus;
import com.ilogic.microservices.auth.model.BoxOpenStatus;
import com.ilogic.microservices.auth.model.BoxSize;
import com.ilogic.microservices.auth.model.BoxToken;
import com.ilogic.microservices.auth.model.ConditionType;
import com.ilogic.microservices.auth.model.Hub;
import com.ilogic.microservices.auth.model.HubType;
import com.ilogic.microservices.auth.model.LocationType;
import com.ilogic.microservices.auth.model.SubBox;
import com.ilogic.microservices.auth.model.app.AppInfo;
import com.ilogic.microservices.auth.model.audit.ExternalOrderTrackingApi;
import com.ilogic.microservices.auth.model.audit.ExternalOrderTriggerResult;
import com.ilogic.microservices.auth.model.audit.ExternalOrderTriggerType;
import com.ilogic.microservices.auth.model.external.ExternalApiKey;
import com.ilogic.microservices.auth.model.external.ExternalOrderBooking;
import com.ilogic.microservices.auth.model.external.ExternalOrderPartial;
import com.ilogic.microservices.auth.model.external.ExternalPartnerHubProfile;
import com.ilogic.microservices.auth.model.order.OrderBooking;
import com.ilogic.microservices.auth.model.order.ParcelDimension;
import com.ilogic.microservices.auth.model.org.PartnerAccount;
import com.ilogic.microservices.auth.model.pricing.BoxPricingRule;
import com.ilogic.microservices.auth.model.pricing.BoxPricingType;
import com.ilogic.microservices.auth.model.report.PaymentDetailReport;
import com.ilogic.microservices.auth.model.report.SaleLockerReport;
import com.ilogic.microservices.auth.model.secure.SecretKey;
import com.ilogic.microservices.auth.model.wrapper.BoxPricingWrapper;
import com.ilogic.microservices.auth.model.wrapper.BoxTokenWrapper;
import com.ilogic.microservices.auth.model.wrapper.BoxWrapper;
import com.ilogic.microservices.auth.model.wrapper.OvertimeWrapper;
import com.ilogic.microservices.auth.model.wrapper.PublicKeyWrapper;
import com.ilogic.microservices.auth.partner.service.ExternalAccountService;
import com.ilogic.microservices.auth.partner.service.ExternalPricingService;
import com.ilogic.microservices.auth.repo.BoxAuditRepo;
import com.ilogic.microservices.auth.repo.BoxRepo;
import com.ilogic.microservices.auth.repo.BoxTokenRepo;
import com.ilogic.microservices.auth.repo.HubRepo;
import com.ilogic.microservices.auth.repo.app.AppInfoRepo;
import com.ilogic.microservices.auth.repo.externalapikey.ExternalApiKeyRepo;
import com.ilogic.microservices.auth.repo.externalorder.ExternalOrderBookingRepo;
import com.ilogic.microservices.auth.repo.externalorder.ExternalOrderPartialRepo;
import com.ilogic.microservices.auth.repo.order.OrderBookingRepo;
import com.ilogic.microservices.auth.service.accounting.AccountingService;
import com.ilogic.microservices.auth.service.audit.OrderTrackingService;
import com.ilogic.microservices.auth.service.booking.BookingService;
import com.ilogic.microservices.auth.service.exception.BoxException;
import com.ilogic.microservices.auth.service.exception.OrderException;
import com.ilogic.microservices.auth.service.external.ExternalEventRuleService;
import com.ilogic.microservices.auth.service.externalapikey.ExternalApiKeyService;
import com.ilogic.microservices.auth.service.externalorder.ExternalOrderBookingService;
import com.ilogic.microservices.auth.service.externalorder.ExternalOrderTrackingApiService;
import com.ilogic.microservices.auth.service.externalorder.ExternalPartnerApiService;
import com.ilogic.microservices.auth.service.operation.OrderReportService;
import com.ilogic.microservices.auth.service.pricing.BoxPricingRuleService;
import com.ilogic.microservices.auth.service.pricing.PricingRuleService;
import com.ilogic.microservices.auth.service.selling.SellingService;
import com.ilogic.microservices.auth.service.stamp.StampService;
import com.ilogic.microservices.auth.util.AuthConstant;
import com.ilogic.microservices.auth.util.BoxUtil;
import com.ilogic.microservices.auth.util.DateUtil;
import com.ilogic.microservices.auth.util.RestUtil;
import com.ilogic.microservices.auth.util.SecurityUtil;
import com.ilogic.microservices.model.order.OrderStatus;
import com.ilogic.microservices.model.order.OrderType;

@Service
public class BoxService {

	private static Logger logger = LoggerFactory.getLogger(BoxService.class);
	
	@Value("${boxBooking.freeCharge.minutes}")
	private long freeChargeMinutes;	
	
	@Value("${boxBooking.overtime.minutes}")
	private long maxOvertimeMinutes;
	
	@Value("${language}")
	private String language;	
	
	@Value("${locker.capacity.percentage}")
	private long capacityPercentage;	
	
	@Autowired
	ExternalEventRuleService eventRuleService;	

	@Autowired
	BoxRepo boxRepo;
	
	@Autowired
	BoxPricingRuleService boxPricingService;
	
	@Autowired
	PricingRuleService pricingService;

	@Autowired
	OrderBookingRepo orderBookingRepo;
	
	@Autowired
	OrderReportService orderReportService;
	
	@Autowired
	SecretKeyService secretKeyService;

	@Autowired
	RestUtil restUtil;
	
	@Autowired
	AccountService accountService;

	@Autowired
	BoxTokenService boxTokenService;
	
	@Autowired
	BoxTokenRepo boxTokenRepo;

	@Autowired
	BoxAuditRepo boxAuditRepo;

	@Autowired
	ThreadPoolTaskExecutor executor;

	@Autowired
	HubService hubService;

	@Autowired
	StampService stampService;

	@Autowired
	OrderBookingService orderBookingService;
	
	@Autowired
	ExternalOrderBookingService exOrderBookingService;
	
	@Autowired
	BookingService bookingService;
	
	@Autowired
	ExternalApiKeyService apiKeyService;

	@Autowired
	private HubRepo hubRepo;
	
	@Autowired
	private SellingService sellingService;
	
	@Autowired
	private OrderTrackingService trackingService;
	
	@Autowired
	private ExternalOrderPartialRepo externalOrderPartialRepo;
	
	@Autowired
	private ExternalOrderBookingRepo externalOrderBookingRepo;
	
	@Autowired
	private ExternalOrderBookingService externalOrderBookingService; 
	
	@Autowired
	private ExternalOrderTrackingApiService externalOrderTrackingApiService;
	
	@Autowired
	private ExternalPartnerApiService externalPartnerApiService;
	
	@Autowired
	private ExternalAccountService externalAccountService;
	
	@Autowired
	private ExternalApiKeyRepo externalApiKeyRepo;
	
	@Autowired
	private Gson gs;
	
	@Autowired
	private KeyService keyService;
	
	@Value("${website.domain}")
	private String websiteDomain;

	@Autowired
	private ExternalPricingService externalPricingService;
	
	@Autowired
	private AppInfoRepo appInfoRepo;
	
	@Autowired
	private AccountingService accountingService;
	
	public BoxWrapper updateBox(long boxId, String code, BoxSize boxSize, String driverBoard,
			BoxGoodsStatus boxGoodsStatus, BoxOpenStatus boxOpenStatus) {

		Box box = boxRepo.findOne(boxId);
		if (box == null) {
			throw new EntityNotFoundException("No Box with value:" + boxId);
		}
		box.setCode(code);
		box.setBoxSize(boxSize);
		box.setDriverBoard(driverBoard);
		box.setBoxGoodsStatus(boxGoodsStatus);
		box.setBoxOpenStatus(boxOpenStatus);

		return new BoxWrapper(boxRepo.save(box));
	}

	public boolean deleteBox(long boxId) throws BoxException {

		Box box = boxRepo.findOne(boxId);
		if (box == null) {
			throw new EntityNotFoundException("No Box with value:" + boxId);
		}
		// if (box.getOrderBooking() != null) {
		// throw new BoxException(Constant.ERR_BOX_NOT_EMPTY, "BOX_NOT_EMPTY");
		// }
		if (!box.getSubBoxes().isEmpty()) {
			throw new BoxException(AuthConstant.ERR_BOX_NOT_EMPTY, "BOX_NOT_EMPTY");
		}
		try {
			boxRepo.delete(boxId);
		} catch (Exception e) {
			return false;
		}
		return true;
	}
	
	public BoxTokenWrapper changeBox(String hubCode, String orderCode, Long boxId,
			ParcelDimension orderSize, BoxSize newBoxSize) throws BoxException {
		if (boxId == null) {
			logger.info("DEBUG::dropOffOrder::{}::change-box:: invalid box id", orderCode);
			throw new BoxException(AuthConstant.ERR_BOX_INVALID, "Invalid box ID");
		}
		
		Box box = hubService.getRandomBox(hubCode, newBoxSize, false);
		if(box == null) {
			logger.error("DEBUG::dropOffOrder::{}::error:: no box available:: currentBoxId {} - newBoxSize {}", 
					orderCode, boxId, newBoxSize);
			throw new BoxException(AuthConstant.ERR_NO_BOX_AVAILABLE);
		}
		
		String usedBy = SecurityUtil.getCurrentUserName();
		// Deactivate token if not yet
		BoxToken boxToken = boxTokenRepo.getActiveBoxTokenByHubCodeAndOrderCodeAndBoxId(BoxActionType.DROPOFF, 
				hubCode, orderCode, boxId);
		if (boxToken != null) {
			boxTokenService.deactivateBoxToken(boxToken, usedBy);
		}
		// Remove associated box
		this.removeBoxById(orderCode, boxId);
		// Look up matching box then reserve it
		BoxTokenWrapper ret = boxTokenService.useNewBox(hubCode, orderCode, orderSize, newBoxSize, usedBy);
		logger.info("DEBUG::dropOffOrder::{}::change-box:: hubCode {} - boxId {} - orderSize {} - newBoxSize {} - ret {}",
				orderCode, hubCode, boxId, orderSize, newBoxSize, this.gs.toJson(ret));
		return ret;
	}
	
	private boolean isManualHub(String hubCode) {
		Hub hub = hubService.findByHubCode(hubCode);
		return this.isManualHub(hub);
	}
	
	private boolean isManualHub(Hub hub) {
		HubType hubType = hub.getHubType();
		return HubType.HUB_MANUAL.equals(hubType);
	}
	
	private List<BoxTokenWrapper> getBoxTokens(BoxActionType actionType, String hubCode, OrderBooking ord, String usedBy) 
			throws BoxException {
		Hub hub = hubService.findByHubCode(hubCode);
		// support manual hub
		boolean manualHub = this.isManualHub(hub);
		if(manualHub) {
			
			BoxToken b = boxTokenService.generateDropoffBoxToken(hub, null, ord, ord.getParcelSize(), "");
			b = boxTokenRepo.save(b);
			
			List<BoxToken> boxToken = boxTokenRepo.getActiveBoxTokenByHubCodeAndOrderCode(
					actionType, hubCode, ord.getOrderCode());
			
			String receiverPhone = ord.getDropOffInfo().getPhoneNumber();
			return boxToken.stream()
					.map(t -> { 
						t = boxTokenService.deactivateBoxToken(t, usedBy);
						return new BoxTokenWrapper(null, null, null,
								ord.getOrderCode(), ord.getOrderType(), t.getParcelDimension(), receiverPhone); 
					}).collect(Collectors.toList());		
		} else {
			List<BoxToken> boxToken = boxTokenRepo.getActiveBoxTokenByHubCodeAndOrderCode(
					actionType, hubCode, ord.getOrderCode());
			logger.info("Get active {} BoxTokens: Order {} hub {} #tokens: {}",
					actionType, ord.getOrderCode(), hubCode, boxToken.size());
			// External order/booking - Reserve later
			if (((boxToken == null) || (boxToken.size() == 0)) 			
					&& (OrderType.isExternalOrderType(ord.getOrderType()))) {
				ExternalApiKey keyInfo = apiKeyService.findByServiceId(ord.getCreatedBy());
				if ((keyInfo != null) && (keyInfo.reserveLater())) {
					ParcelDimension parcelSize = ord.getParcelSize();				
					Box box = hubService.reserveRandomBox(hubCode, parcelSize, true);				
					if (box == null) {
						logger.info("Partner RESERVE_LATER: no box available Order {} - parcelSize {}", 
								ord.getOrderCode(), parcelSize);
						throw new BoxException(AuthConstant.ERR_NO_BOX_AVAILABLE);
					}				
					logger.info("Partner RESERVE_LATER: Order {} hub {} box ID {} box no{} - size {}", 
							ord.getOrderCode(), hubCode, box.getId(), box.getCode(), box.getBoxSize());
					// Link reserved box & order
					hubService.reserveSubBoxForOrder(hubCode, box, ord);
					boxToken = boxTokenRepo.getActiveBoxTokenByHubCodeAndOrderCode(
							actionType, hubCode, ord.getOrderCode());
				}			
			}
			
			if ((boxToken == null) || (boxToken.size() == 0)) {
				logger.warn("Not found RESERVED box: Order{} hub {}", ord.getOrderCode(), hubCode);
				throw new BoxException(AuthConstant.ERR_BOX_NOTFOUND);
			}
			
			String receiverPhone = ord.getDropOffInfo().getPhoneNumber();
			return boxToken.stream()
					.map(t -> { 
						t = boxTokenService.deactivateBoxToken(t, usedBy);
						Box b = t.getBox();
						BoxTokenWrapper ret = new BoxTokenWrapper(b.getId(), b.getDriverBoard(), b.getCode(),
								ord.getOrderCode(), ord.getOrderType(), t.getParcelDimension(), receiverPhone);
						ret.setWaybill(ord.getPartnerWaybill());
						return ret;
					}).collect(Collectors.toList());		
		}
	}
	
	private void validateHub(String hubCode, OrderBooking ord) throws BoxException {
		String validHubCode = "";
		switch (ord.getOrderStatus()){
		case FO_SUBMITTED:
		case SO_SUBMITTED:
		case EO_SUBMITTED:
			validHubCode = StringUtils.isEmpty(ord.getPickupHubCode()) ? "" : ord.getPickupHubCode();
			break;
		default:
			validHubCode = StringUtils.isEmpty(ord.getDropOffHubCode()) ? "" : ord.getDropOffHubCode();
			break;
		}
		logger.info("validateHub {} - ord {} - hub {}", hubCode, ord.getOrderCode(), validHubCode);
		if (!hubCode.equals(validHubCode)) {
			logger.error("DEBUG::dropOffOrder::{}::scan:: invalid:: hubCode {} - orderCode {}", 
					ord.getPartnerWaybill(), hubCode, ord.getOrderCode());
			throw new BoxException(AuthConstant.ERR_HUB_INVALID, "Intend to drop off parcel at hub " + hubCode + " for order " 
						+ ord.getOrderCode() + " & " + validHubCode);
		}
	}
	
	public List<BoxTokenWrapper> getBoxesBySecretKey(String hubCode, String secretKey) throws BoxException {
		logger.info("Get boxes of box booking with secret key {} at iLogic Box (Locker) {}", secretKey, hubCode);
		SecretKey s = secretKeyService.findBySecretKey(secretKey);
		if (s == null) {
			throw new BoxException(AuthConstant.ERR_ORDER_NOT_FOUND, "Not found order with secretKey " + secretKey);
		}	
		OrderBooking ord = orderBookingRepo.findByOrderCode(s.getOrderCode());
		if (ord == null) {
			throw new BoxException(AuthConstant.ERR_ORDER_NOT_FOUND, "Not found order " + s.getOrderCode());
		}		
		this.validateHub(hubCode, ord);		
		return this.getBoxTokens(BoxActionType.DROPOFF, hubCode, ord, AuthConstant.ILOGIC_SYSTEM);	
	}
	
	public List<String> getPartnerHubCodes(String serviceId) {
		List<String> hubCodes = new ArrayList<>();
		ExternalApiKey externalApiKey = this.apiKeyService.findByServiceId(serviceId);
		if(externalApiKey != null 
				&& externalApiKey.getHubCodes() != null 
				&& !externalApiKey.getHubCodes().isEmpty()) {
			hubCodes = externalApiKey.getHubCodes();
		}
		return hubCodes;
	}
	
	private OrderBooking validateHubRole(Account account, List<OrderBooking> ordList) {
		logger.info("validateHubRole:: account {}", account.getUsername());
		List<PartnerAccount> partnerInfo = account.getPartnerInfo();
		if(partnerInfo != null && !partnerInfo.isEmpty()) {
			PartnerAccount partnerAccount = partnerInfo.get(0);
			String serviceId = partnerAccount.getServiceId();
//			ExternalApiKey externalApiKey = this.apiKeyService.findByServiceId(serviceId);
//			if(externalApiKey == null) {
//				logger.info("validateHubRole:: not found serviceId {}", serviceId);
//				return null;
//			}
////			List<String> hubCodes = partnerAccount.getHubCodes();
//			List<String> hubCodes = externalApiKey.getHubCodes();
			
			List<String> hubCodes = getPartnerHubCodes(serviceId);
			logger.info("validateHubRole:: account {} - hubCodes {}", account.getUsername(), hubCodes);
			for (OrderBooking ord : ordList) {
				String dropoffHubCode = ord.getDropOffHubCode();
				logger.info("validateHubRole:: ord {} - serviceId {} - hub {}", 
						ord.getPartnerWaybill(), serviceId, dropoffHubCode);
				if (hubCodes != null && hubCodes.contains(dropoffHubCode)) {
					return ord;
				}
			}
		} else {
			logger.info("validateHubRole:: not found partner info {}", account.getUsername());
		}
		return null;
	}
	
//	private OrderBooking findByWaybillNoAndCreatedBy(String waybillNo, String username) {
//		logger.info("findByWaybillNoAndCreatedBy: waybillNo {} rider {}", 
//				waybillNo, username);
//		List<OrderBooking> ordList = orderBookingRepo.findByWaybillNumber(waybillNo);
//		Account acct = accountService.findAccountByUsername(username);
//		for (OrderBooking ord : ordList) {
//			logger.info("ord {} rider {} createdBy {}", 
//					waybillNo, username, ord.getCreatedBy());
//			if (acct.matchPartnerInfo(ord.getCreatedBy())) {
//				return ord;
//			}
//		}
//		return validateHubRole(acct, ordList);
//	}
	
	private OrderBooking findByWaybillNoAndCreatedBy(String waybillNo, String username) {
		logger.info("findByWaybillNoAndCreatedBy: waybillNo {} rider {}", 
				waybillNo, username);
		OrderBooking ret = null;
		List<OrderBooking> ordList = orderBookingRepo.findByWaybillNumber(waybillNo);
		if(ordList != null && !ordList.isEmpty()) {
			ret = ordList.get(0);
		}
		return ret;
//		Account acct = accountService.retrieveAccountByUsername(username);
//		for (OrderBooking ord : ordList) {
//			logger.info("ord {} rider {} createdBy {}", 
//					waybillNo, username, ord.getCreatedBy());
//			if (acct.matchPartnerInfo(ord.getCreatedBy())) {
//				return ord;
//			}
//		}
//		return validateHubRole(acct, ordList);
	}
	
	//@Transactional
	public List<BoxTokenWrapper> getBoxesByOrderCodeOrWaybillNo(String hubCode, String orderCode,
			String last4DigitPhone) throws BoxException {
		String usedBy = SecurityUtil.getCurrentUserName();
		logger.info("Get boxes of order {} at iLogic Box (Locker) {} by {}", 
				orderCode, hubCode, usedBy);	
		OrderBooking ord = this.findByWaybillNoAndCreatedBy(orderCode, usedBy);	
		if (ord == null) {
			String code = stampService.retrieveOrderCode(orderCode);
			logger.info("Retrieve order {}", code);
			ord = orderBookingRepo.findByOrderCode(code);
		}
//		try {
//			if(ord == null) {
//				String serviceId  = this.externalAccountService.getServiceIdOfCurrentAccount();
//				ExternalApiKey externalApiKey = this.externalApiKeyRepo.findByServiceId(serviceId);
//				
//				if(externalApiKey != null) {
//					Boolean findByLastWaybill = externalApiKey.getFindByLastWaybill();
//					Integer findByLastWaybillCharacter = externalApiKey.getFindByLastWaybillCharacter();
//					
//					if(findByLastWaybill != null && findByLastWaybill 
//							&& findByLastWaybillCharacter != null && orderCode.length() == findByLastWaybillCharacter) {
//						
//						List<OrderType> orderTypes = Arrays.asList(OrderType.EXTERNAL_LEL);
//						List<OrderStatus> orderStatuses = Arrays.asList(OrderStatus.BOX_BOOKING_SUBMITTED);
//						List<String> createdByList = Arrays.asList(serviceId);
//						
//						List<OrderBooking> orders = this.orderBookingRepo.findLikeWaybill(orderCode, orderTypes, orderStatuses, createdByList);
//						if(orders != null && !orders.isEmpty()) {
//							ord = orders.get(0);
//						}
//					}
//					logger.info("getBoxesByOrderCodeOrWaybillNo:: serviceId {} - findByLastWaybill {} - findByLastWaybillCharacter {} - orderCode {} - found {}", 
//							serviceId, findByLastWaybill, findByLastWaybillCharacter, orderCode, ord != null);
//				}
//			}
//		} catch(Exception ex) {
//			logger.error("getBoxesByOrderCodeOrWaybillNo:: error {}", ex.getMessage());
//		}
		
		if (ord == null) {
			logger.error("DEBUG::dropOffOrder::{}::scan:: order not found", orderCode);
			throw new BoxException(AuthConstant.ERR_ORDER_NOT_FOUND, "Not found order " + orderCode);
		}
		
		// Check last4DigitPhone
		if (!StringUtils.isEmpty(last4DigitPhone) 
				&& (!ord.getDropOffInfo().getPhoneNumber().endsWith(last4DigitPhone))) {
			throw new BoxException(AuthConstant.ERR_ORDER_INVALID_RECIPIENT, "Not found order " + orderCode);
		}
		this.validateHub(hubCode, ord);
		
		String shipper = ord.getShipper();
		String createdBy = ord.getCreatedBy();		
		switch (ord.getOrderType()) {
			case BOX_BOOKING:
			case EXTERNAL_LEL:
				if (!OrderStatus.BOX_BOOKING_SUBMITTED.equals(ord.getOrderStatus())) {
					throw new BoxException(AuthConstant.ERR_NO_DROPOFF_BOX);
				}
				/*
				if(!usedBy.equals(createdBy)) {
					logger.info("BOX_BOOKING Invalid sender:: usedBy {} - createdBy {}", usedBy, createdBy);
					throw new BoxException(AuthConstant.ERR_ORDER_NOPERMISSION, usedBy + " isn't creator of order " + orderCode);
				}
				*/
				break;
			default: 
				// Put to PICKUP box or DROP-OFF box
				if (!OrderStatus.FO_SUBMITTED.equals(ord.getOrderStatus())
					&& !OrderStatus.SO_SUBMITTED.equals(ord.getOrderStatus())
					&& !OrderStatus.EO_SUBMITTED.equals(ord.getOrderStatus())
					&& !OrderStatus.FO_IN_DELIVERY.equals(ord.getOrderStatus())
					&& !OrderStatus.SO_IN_DELIVERY.equals(ord.getOrderStatus()) 
					&& !OrderStatus.EO_IN_DELIVERY.equals(ord.getOrderStatus())) {
					throw new BoxException(AuthConstant.ERR_NO_DROPOFF_BOX);
				}
				/*
	     		if (StringUtils.isEmpty(ord.getShipper()) || !usedBy.equals(ord.getShipper())) {
					throw new BoxException(AuthConstant.ERR_ORDER_NOPERMISSION, usedBy + " isn't shipper/assignee of order " + orderCode);
				}
	            */
				if(StringUtils.isEmpty(shipper)) {
					if(!usedBy.equals(createdBy)) {
						logger.info("Invalid sender:: usedBy {} - createdBy {}", usedBy, createdBy);
						throw new BoxException(AuthConstant.ERR_NOPERMISSION, usedBy + " isn't creator of order " + orderCode);
					}
				} else if(!usedBy.equals(shipper)) {
					logger.info("Invalid shipper:: usedBy {} - shipper {}", usedBy, shipper);
					throw new BoxException(AuthConstant.ERR_NOPERMISSION, usedBy + " isn't shipper/assignee of order " + orderCode);
				}
				break;
		}
		// hot fix scan order twice begin
		boolean scanTwice = false;
		try {
			List<BoxToken> boxTokens = this.boxTokenRepo.getBoxTokenByOrderCode(BoxActionType.DROPOFF, ord.getOrderCode());
			logger.info("DEBUG::dropOffOrder::{}::scan:: check scanTwice - boxTokens {}", orderCode, boxTokens.size());
			for(BoxToken bt : boxTokens) {
				Box box = bt.getBox();
				if(box != null && box.getBoxGoodsStatus() != BoxGoodsStatus.NOTHING) {
					logger.error("DEBUG::dropOffOrder::{}::scan:: check scanTwice:: boxId {} - boxGoodsStatus {}", 
							orderCode, box.getId(), box.getBoxGoodsStatus());
					// scan twice
					scanTwice = true;
					break;
				}
			}
		} catch(Exception ex) {
			logger.info("DEBUG::dropOffOrder::{}::scan:: scanTwice::{} - ex {}", orderCode, scanTwice, ex.getMessage());
		}
		logger.info("DEBUG::dropOffOrder::{}::scan:: scanTwice::{}", orderCode, scanTwice);
		if(scanTwice) {
			throw new BoxException(AuthConstant.ERR_ORDER_NOT_FOUND, "Not found order " + orderCode);
		}
		
		// hot fix scan order twice end
		List<BoxTokenWrapper> ret = this.getBoxTokens(BoxActionType.DROPOFF, hubCode, ord, usedBy);
		logger.info("DEBUG::dropOffOrder::{}::scan:: hubCode {} - orderCode {} - last4DigitPhone {} - ret {}", 
				ord.getPartnerWaybill(), hubCode, ord.getOrderCode(), last4DigitPhone, this.gs.toJson(ret));
		return ret;
	}

	public BoxWrapper dropOffOrder(final String hubCode, final Long boxId, 
			final String orderCode, final ParcelDimension parcelSize, final String publicKey, List<String> waybills)
			throws BoxException, OrderException {
		String userName = SecurityUtil.getCurrentUserName();
		logger.info("iLogic Box (Locker) {} - box ID {} - drop off order {} parcel size {} by {}", 
				hubCode, boxId, orderCode, parcelSize, userName);
		final OrderBooking order = orderBookingRepo.findByOrderCode(orderCode);
		if (order == null) {
			throw new BoxException(AuthConstant.ERR_ORDER_NOT_FOUND, "Not found order " + orderCode);
		}
		
		OrderType oType = order.getOrderType();
		if(oType == OrderType.DROP_OFF_BOX_BOOKING
				|| oType == OrderType.RETURN_BOX_BOOKING
				|| oType == OrderType.MULTI_ORDER_BOX_BOOKING) {
			
			OrderStatus orderStatus = order.getOrderStatus();
			if (orderStatus != OrderStatus.BOX_BOOKING_SUBMITTED) {
				logger.info("dropOffOrder:: invalid order status:: orderCode {} - current {} - expected {}", 
						orderCode, orderStatus, OrderStatus.BOX_BOOKING_SUBMITTED);
				throw new BoxException(AuthConstant.ERR_ORDERSTATUS_CHANGED, "Invalid order status");
			}
			
			Hub hub = hubRepo.findHubByHubCode(hubCode);
			if (hub == null) {
				logger.info("dropOffOrder:: hub not found:: hubCode {}", hubCode);
				throw new BoxException(AuthConstant.ERR_HUB_NOTFOUND, "Hub not found");
			}
			
			logger.info("dropOffOrder:: hubCode {} - boxId {} - orderCode {} - orderType {} - parcelSize {} - userName {}", 
					hubCode, boxId, orderCode, oType, parcelSize, userName);
			
			orderStatus = OrderStatus.BOX_BOOKING_AT_HUB_FOR_COLLECTION;
			order.setOrderStatus(orderStatus);
			
			Box box = this.placeOrderToBox(boxId, orderCode, parcelSize);
			BoxWrapper ret = new BoxWrapper(box);
			
			trackingService.track(order, null, null, null);
			
			ExternalOrderBooking externalOrderBooking = this.externalOrderBookingService.findByOrderCode(orderCode);
			List<ExternalOrderPartial> partials = externalOrderBooking.getPartials();
			
			Long codAmount = 0L;
			String phoneNumber = null;
			String email = null;
			for(String waybill : waybills) {
				OrderType orderType = order.getOrderType();
				ExternalOrderPartial externalOrderPartial = 
						this.externalOrderPartialRepo.findByWaybillAndOrderType(waybill, orderType);
				externalOrderPartial.setUpdated(new Date());
				externalOrderPartial.setHubCode(hubCode);
				externalOrderPartial.setOrderStatus(orderStatus);
				externalOrderPartial.setExternalOrderBooking(externalOrderBooking);
				
				partials.add(externalOrderPartial);
				
				if(phoneNumber == null) {
					phoneNumber = externalOrderPartial.getConsigneePhone();
				}
				if(email == null) {
					email = externalOrderPartial.getConsigneeEmail();
				}
				
				Long partialCodAmount = externalOrderPartial.getCodAmount();
				if(partialCodAmount != null) {
					codAmount += partialCodAmount;
				}
			}
			
			order.setCodAmount(codAmount);
			
			this.externalOrderBookingRepo.save(externalOrderBooking);
			this.orderBookingRepo.save(order);
			
			BoxToken boxToken = new BoxToken();
			boxToken.setBox(box);
			boxToken.setCreateDate(new Date());
			boxToken.setHub(hub);
			boxToken.setOrder(order);
			boxToken.setParcelDimension(parcelSize);
			boxToken.setBoxTokenType(BoxActionType.PICKUP);
			
			if(oType == OrderType.RETURN_BOX_BOOKING || oType == OrderType.MULTI_ORDER_BOX_BOOKING) {
				boxToken.setActive(true);
				boxToken.setToken(keyService.generateOtp(6));
				boxToken.setPhoneNumber(phoneNumber);
			}
			
			boxTokenRepo.save(boxToken);	
			
			if(oType == OrderType.RETURN_BOX_BOOKING || oType == OrderType.MULTI_ORDER_BOX_BOOKING) {
				try {
					ExternalApiKey apiKey = exOrderBookingService.retrieveApiKey(orderCode);
					
					String smsTemplate = (apiKey != null) ? 
			        		eventRuleService.getTemplate(apiKey.getServiceId(), 0, AuthConstant.RETURN_SMS) : "";
			        String emailTemplate = (apiKey != null) ? 
			        		 eventRuleService.getTemplate(apiKey.getServiceId(), 0, AuthConstant.RETURN_EMAIL) : "";
			        		 
	        		logger.info("dropOffOrder:: orderCode {} - boxId {} - smsTemplate {} - emailTemplate {}", 
								orderCode, boxId, smsTemplate, emailTemplate);
					String smsContent = null;
					if(smsTemplate != null) {
						// Kien hang {order_code} da duoc giao den diem lay hang {place_name}. Vui long den nhan hang truoc ngay {expired_date}! Ma nhan hang {otp}.
						
						smsTemplate = smsTemplate.replace("{order_code}", orderCode);
						smsTemplate = smsTemplate.replace("{place_name}", hub.getPlaceName());
						smsTemplate = smsTemplate.replace("{place_address}", hub.getLocation().getAddress());
						smsTemplate = smsTemplate.replace("{otp}", boxToken.getToken());
						smsContent = smsTemplate;
					}
					String emailContent = "";
					this.boxTokenService.sendReturnBoxToken(smsContent, phoneNumber, emailContent, email);
					
				} catch(Exception e) {
					logger.error("dropOffOrder:: Failed to generate PICKUP token {}", e.getMessage());
				}
			}
			
			orderReportService.putToBox(order.getOrderCode(), 
					order.getPickupHubCode(), order.getDropOffHubCode(),
					hubCode);
			logger.info("DEBUG::dropOffOrder::{}::complete-dropoff:: boxId {} - orderCode {} - waybills {} - codAmount {} - parcelSize {} - publicKey {} - ret {}", 
					hubCode, boxId, orderCode, this.gs.toJson(waybills), codAmount, parcelSize, publicKey, this.gs.toJson(ret));
			
			try {
				List<BoxToken> dropOffBoxTokens = boxTokenRepo.getActiveBoxTokenByHubCodeAndOrderCode(
						BoxActionType.DROPOFF, hubCode, orderCode);
				if(dropOffBoxTokens != null && !dropOffBoxTokens.isEmpty()) {
					boxTokenService.deactivateBoxToken(dropOffBoxTokens.get(0), AuthConstant.ILOGIC_SYSTEM);
				}
			} catch(Exception ex) {
				logger.error("dropOffOrder:: Failed to de-active dropoff token:: {}", ex.getMessage());
			}
			
			executor.execute(() -> {
				try {
					orderBookingService.notifySseEvent(order, publicKey, boxToken.getToken(), boxToken.getHub());
				} catch (Exception ex) {
					logger.error("notifySseEvent:: err:: {}", ex.getMessage());
				}
			});
			return ret;
		}
		
		BoxWrapper ret = null;
		String serviceId = "";
		String partnerWaybill = "";
		
		ExternalApiKey apiKey = exOrderBookingService.retrieveApiKey(order);
		if(apiKey != null) {
			Boolean trackApi = apiKey.getTrackApi();
			if(trackApi != null && trackApi) {
				ExternalOrderTrackingApi partnerApiStatus = 
						externalOrderTrackingApiService.partnerApiStatus(order, ExternalOrderTriggerType.DROPOFF);
				if(partnerApiStatus == null) {
					logger.info("DEBUG::dropOffOrder::{}::tracking-api:: track status changing", order.getPartnerWaybill());
					externalOrderTrackingApiService.trackPartnerApi(order, 
							ExternalOrderTriggerType.DROPOFF, ExternalOrderTriggerResult.INIT);
				} else {
					logger.error("DEBUG::dropOffOrder::{}::tracking-api:: waiting for status changed result", 
							order.getPartnerWaybill());
					throw new BoxException(AuthConstant.ERR_ORDERSTATUS_CHANGED, "Error change status " + orderCode);
				}
			}
		}
		
		try {
	        final String smsTemplate = (apiKey != null) ? 
	        		eventRuleService.getTemplate(apiKey.getServiceId(), 0, AuthConstant.SMS) : "";
	        final String emailTemplate = (apiKey != null) ? 
	        		 eventRuleService.getTemplate(apiKey.getServiceId(), 0, AuthConstant.EMAIL) : "";
			final String zaloTemplate = (apiKey != null) ? 
					 eventRuleService.getTemplate(apiKey.getServiceId(), 0, AuthConstant.ZALO) : "";
					 
//	        final String latestDate = (apiKey != null) ? 
//	        		DateUtil.formatDateTime(language, DateUtil.addHours(apiKey.getBoxUsageTimeInHours())) : "";
					 
    		final String latestDate = (apiKey != null) ? 
 	        		DateUtil.formatDate(language, DateUtil.addHours(apiKey.getBoxUsageTimeInHours())) : "";
	        boolean smsTemp = (apiKey != null) ? !StringUtils.isEmpty(smsTemplate) : true;
	        boolean emailTemp = (apiKey != null) ? !StringUtils.isEmpty(emailTemplate) : true;
	        boolean zaloTemp = (apiKey != null) ? !StringUtils.isEmpty(zaloTemplate) : true;
	        
	        // exclude spam email, sms
	        try {
				AppInfo info = appInfoRepo.findByAppName("SYSTEM");
				String toEmail = order.getDropOffInfo().getEmail();
				if(info != null) {
					List<String> spamEmails = info.getSpamEmail();
					if(spamEmails != null) {
						if(toEmail != null && !toEmail.isEmpty()) {
							if(spamEmails.contains(toEmail)) {
								emailTemp = false;
							}
						}
					}
					
					if(order.getOrderType() == OrderType.BOX_BOOKING) {
						List<String> disableBoxBookingSms = info.getDisableBoxBookingSms();
						if(disableBoxBookingSms != null && disableBoxBookingSms.contains(hubCode)) {
							smsTemp = false;
						}
					}
				}
				
				logger.info("DEBUG::dropOffOrder::skip spam email:: {} - result {}", toEmail, emailTemp);
			} catch(Exception ex) {
				logger.error("DEBUG::dropOffOrder::skip spam email:: err {}", ex.getMessage());
			}
	        
	        final boolean sms = smsTemp;
	        final boolean email = emailTemp;
	        final boolean zalo = zaloTemp;
	        
	        String serviceName = (apiKey != null) ? apiKey.getServiceName() : "";
	        // Store public key for emergency OPEN BOX case
			secretKeyService.setPublicKey(orderCode, publicKey);
			
			if(apiKey != null) {
				serviceId = apiKey.getServiceId();
			}
			partnerWaybill = order.getPartnerWaybill();
			
			// Change order status
			OrderStatus newStatus = null;
			switch (order.getOrderStatus()) {
			case FO_SUBMITTED:
				newStatus = OrderStatus.FO_AT_HUB;
				break;
			case SO_SUBMITTED:
				newStatus = OrderStatus.SO_AT_HUB;
				break;
			case EO_SUBMITTED:
				newStatus = OrderStatus.EO_AT_HUB;
				break;
			case FO_IN_DELIVERY:
				newStatus = OrderStatus.FO_AT_HUB_FOR_COLLECTION;
				break;
			case SO_IN_DELIVERY:
				newStatus = OrderStatus.SO_AT_HUB_WAITING_FOR_COLLECT;
				break;
			case EO_IN_DELIVERY:
				newStatus = OrderStatus.EO_AT_HUB_WAITING_FOR_COLLECT;
				break;
			case BOX_BOOKING_SUBMITTED:
				newStatus = OrderStatus.BOX_BOOKING_AT_HUB_FOR_COLLECTION;
				break;
			default:
				break;
			}
			logger.info("dropOffOrder:: currentStatus:: {} - newStatus:: {}", order.getOrderStatus(), newStatus);
			
			if (newStatus == null) {
				throw new OrderException(AuthConstant.ERR_ORDER_INVALID_STATUS);
			}
			if (OrderType.isBookingType(order.getOrderType())) {
				bookingService.changeBookingStatus(order, newStatus, userName, "", false);
			} else { // Not notify SSE event
				orderBookingService.changeOrderStatus(
						order, newStatus, null, null,
						userName, "", false, false, null, null, null, 
						false, sms, email);
				
			}
			
			Box box = null;
			boolean manualHub = this.isManualHub(hubCode);
			logger.info("dropOffOrder:: hubCode:: {} - manualHub:: {}", hubCode, manualHub);
			if(!manualHub) {
				// PICKUP box token
				box = this.placeOrderToBox(boxId, orderCode, parcelSize);
			}
			
			if(box != null) {
				ret = new BoxWrapper(box);
			} else {
				ret = new BoxWrapper();
			}
			executor.execute(() -> {
				try {
					logger.info("Insert box audit record for dropoff order {} to boxId {} and send PICKUP token to Receiver", 
							 orderCode, boxId);
					this.insertBoxAudit(BoxActionType.DROPOFF, boxId, orderCode, parcelSize);
					BoxToken boxToken = boxTokenService.generatePickupBoxToken(
							hubCode, boxId, order, parcelSize, 
							sms, smsTemplate, latestDate, 
							email, emailTemplate, serviceName, zalo, zaloTemplate);
					// Notify SSE event after generated OTP token
					orderBookingService.notifySseEvent(order, publicKey, boxToken.getToken(), boxToken.getHub());
				} catch (BoxException e) {
					logger.error(e.getMessage(), e);
				}
			});
		} catch(Exception ex) {
			logger.error("dropOffOrder:: orderCode {} - error {}", orderCode, ex.getMessage());
		}
		logger.info("DEBUG::dropOffOrder::{}::complete-dropoff:: hubCode {} - boxId {} - orderCode {} - parcelSize {} - publicKey {} - ret {}", 
				partnerWaybill, hubCode, boxId, orderCode, parcelSize, publicKey, this.gs.toJson(ret));
		return ret;
	}
	
	public String renewOtpForCollection(String orderCode){
		BoxToken latestToken = boxTokenService.getLatestBoxToken(orderCode);
		if ((latestToken != null) 
				&& BoxActionType.PICKUP.equals(latestToken.getBoxTokenType())
				&& orderBookingService.atHubForCollection(latestToken.getOrder().getOrderStatus())) {
			latestToken = boxTokenService.renewToken(latestToken);
			return latestToken.getToken();
		}
		return null;
	}

	protected Box placeOrderToBox(long boxId, String orderCode, ParcelDimension orderSize) throws BoxException {
		Box box = boxRepo.findOne(boxId);
		if (box == null) {
			throw new BoxException(AuthConstant.ERR_BOX_NOTFOUND, "Box is not found");
		}

		if (box.getBoxGoodsStatus() == BoxGoodsStatus.SOMETHING || box.getBoxGoodsStatus() == BoxGoodsStatus.UNKNOWN) {
			throw new BoxException(AuthConstant.ERR_BOX_NOT_EMPTY, "Box is not empty");
		}
		
		List<SubBox> sbl = box.getSubBoxes();
		if (sbl.size() == 0) {
			SubBox subBox = new SubBox(orderCode, orderSize, BoxGoodsStatus.SOMETHING);
			sbl.add(subBox);
			box.setSubBoxes(sbl);
		} else {
			box.getSubBoxes().get(0).setBoxGoodsStatus(BoxGoodsStatus.SOMETHING);
		}
		box.setBoxGoodsStatus(BoxGoodsStatus.SOMETHING);
		return (boxRepo.save(box));
	}
	
	public void removeBoxById(String orderCode, long boxId) {
		Box b = boxRepo.findOne(boxId);
		if (b == null) {
			return;
		}
		this.removeAssociatedSubBox(b, orderCode);
	}
	
	private int removeBoxesByOrderCode(String hubCode, String orderCode) {
		List<Box> pBoxes = boxRepo.searchOrders(hubCode, orderCode);
		for (Box b : pBoxes) {
			this.removeAssociatedSubBox(b, orderCode);
		}
		return pBoxes.size();
	}
	
	public void releaseBoxAndSubBox(String orderCode) {
		BoxToken bt = boxTokenService.getLatestBoxToken(orderCode);
		if (bt == null) {
			return;
		}
		// Deactivate box token
		if (bt.isActive()) {
			bt.setActive(false);
			boxTokenRepo.save(bt);
		}
		// Release associated box & sub-boxes
		this.releaseBoxAndSubBox(bt.getBox(), orderCode);
	}
	
	private void removeAssociatedSubBox(Box b, String orderCode){
		List<SubBox> sbl = b.getSubBoxes();
		logger.info("Orginal box {} - #sub-boxes {}", b.getId(), sbl.size());
		List<SubBox> nsbl = sbl.stream().filter(sb -> !orderCode.equals(sb.getOrderCode())).collect(Collectors.toList());
		logger.info("Box {} - Removed associated sub-box of order {} - #sub-boxes {}", 
				b.getId(), orderCode, nsbl.size());	
		b.setSubBoxes(nsbl);
		if (nsbl.size() == 0) {
			//logger.info("Set box {} status to NOTHING", b.getCode());
			b.setBoxGoodsStatus(BoxGoodsStatus.NOTHING);
		}
		boxRepo.save(b);
	}

	/**
	 * Change order status then drop off -> send SMS if at Hub for collection
	 * @param hubCode
	 * @param boxCode
	 * @param orderCode
	 * @param orderSize
	 * @return
	 * @throws BoxException
	 */
	@Transactional
	public BoxWrapper dropOffOrderManual(final String hubCode, final String boxCode, final String orderCode, final ParcelDimension orderSize)
			throws BoxException {
		String code = stampService.retrieveOrderCode(orderCode);
		OrderBooking orderBooking = orderBookingRepo.findByOrderCode(code);
		if (orderBooking == null)
			throw new EntityNotFoundException(AuthConstant.ERR_ORDER_NOT_FOUND);
		// Remove previous associated box if having
		int prevBoxCount = this.removeBoxesByOrderCode(hubCode, code);
		//logger.info("Already associated with #boxes {}", prevBoxCount);
		// Associate new box
		Box box = this.getBoxByCode(hubCode, boxCode);
		final Box b = addOrderManual(box, orderBooking, orderSize);
		hubService.removeHomelessOrder(hubCode, code);	
		executor.execute(() -> {
			//logger.info("Insert box audit record for dropoff/putaway boxId {} - orderCode {} - prevBoxCount {}", 
			//		b.getId(), code, prevBoxCount);
			insertBoxAudit(BoxActionType.DROPOFF, b.getId(), code, orderSize);
			try {
				if (prevBoxCount == 0) {
					//logger.info("Hub {}. First-time dropoff orderCode {}. Generate pickup box token - box {}", 
					//		hubCode, code, b.getCode());								
					boxTokenService.generatePickupBoxToken(b.getId(), code, orderSize);
				}
			} catch (BoxException e) {
				logger.error(e.getMessage(), e);
			}
		});
		return new BoxWrapper(box);
	}

	protected Box addOrderManual(Box box, OrderBooking orderBooking, ParcelDimension orderSize) 
			throws BoxException {
		String orderCode = orderBooking.getOrderCode();		
		// Add new associated sub-box
		List<SubBox> sbl = box.getSubBoxes();
		SubBox subBox = new SubBox(orderCode, orderSize, BoxGoodsStatus.SOMETHING);
		sbl.add(subBox);
		//logger.info("Added sub-box to box {} - #sub-boxes {} - orderCode {} - package size {}", 
		//		box.getId(), sbl.size(),
		//		orderCode, orderSize);
		box.setSubBoxes(sbl);
		box.setBoxGoodsStatus(BoxGoodsStatus.SOMETHING);
		return (boxRepo.save(box));
	}	
	
	//@Transactional
	public Map<String, Object> openBox(String hubCode, String secureCode, Boolean returnedOrder) throws BoxException {
		logger.info("DEBUG::pickupOrder::{}::open-box:: hubCode {} - returnedOrder {}", 
				secureCode, hubCode, returnedOrder);
		if (StringUtils.isEmpty(secureCode)) {
			throw new BoxException(AuthConstant.ERR_SECURECODE_INVALID, "Secure code is empty");
		}		
		// Parse secure code
		String[] parsed = secureCode.split("-");
		if (parsed.length < 2) {
			throw new BoxException(AuthConstant.ERR_SECURECODE_INVALID, "Invalid secure code");
		}
		String last4PhoneNo =  parsed[0];
		if (last4PhoneNo.length() != 4) {
			throw new BoxException(AuthConstant.ERR_SECURECODE_INVALID, "Invalid secure code");
		}
		
		Map<String, Object> ret = null;
		if (parsed.length == 2) {
			// open selling box begin
//			ret = this.sellingService.openSellingBox(hubCode, last4PhoneNo, parsed[1]);
//			if(ret != null) {
//				return ret;
//			}
			// open selling box end
			
			ret = boxTokenService.verifyToken(returnedOrder, hubCode, last4PhoneNo, parsed[1]);
		} else {
			ret = boxTokenService.verifyToken(returnedOrder, hubCode, last4PhoneNo, parsed[1], parsed[2]);
		} 
     	return ret;	
	}
	
	@Transactional
	public void notUsedOrder(String orderCode) {
		// Deactivate DROPOFF box token
		List<BoxToken> dtl = boxTokenRepo.getBoxTokenByOrderCode(
				BoxActionType.DROPOFF, orderCode);
		for (BoxToken boxToken : dtl){
			boxTokenService.deactivateBoxToken(boxToken, AuthConstant.ILOGIC_SYSTEM);
			// Release box & sub-box
			this.releaseBoxAndSubBox(boxToken.getBox(), orderCode);
		}		
	}
	
	public Box releaseBox(Long boxId) throws BoxException{
		Box box = boxRepo.findOne(boxId);
		if (box == null) {
			throw new BoxException(AuthConstant.ERR_BOX_NOTFOUND);
		}
		List<SubBox> subBoxes = box.getSubBoxes();
		// Locker box & not associate with any order
		if (HubType.HUB_AUTO.equals(box.getBoxType())) {
			if ((subBoxes == null) || (subBoxes.size() == 0)) {
				box.setBoxGoodsStatus(BoxGoodsStatus.NOTHING);
				return boxRepo.save(box);
			} else {
				throw new BoxException(AuthConstant.ERR_BOX_NOT_EMPTY);
			}
		} else {
			throw new BoxException(AuthConstant.ERR_HUB_NOTSUPPORT);
		}
	}
	
	@Transactional
	private ParcelDimension releaseBoxAndSubBox(Box box, String orderCode){
		if(box == null) {
			return null;
		}
		// Sweet-Box only has single sub-box
		SubBox matchingSb = null;
		for(SubBox sb : box.getSubBoxes()) {
			if (orderCode.equals(sb.getOrderCode())) {
				matchingSb = sb;
				break;
			}
		}
		if (matchingSb == null) {
			return null;
		}

		// Get out auto-box
		logger.info("Order {}: Release sub-box of box {}", orderCode, box.getId());
		box.setBoxGoodsStatus(BoxGoodsStatus.NOTHING);
		box.getSubBoxes().remove(matchingSb);
		box = boxRepo.save(box);
		
		return matchingSb.getParcelDimension();
	}
	
	private String getServiceId(OrderBooking ord){
		if (OrderType.isExternalOrderType(ord.getOrderType())){
			return ord.getCreatedBy();
		}
		return "";
	}

	//@Transactional
	public BoxWrapper pickupOrder(String hubCode, Long boxId, String orderCode, 
			String signature, String option,
			String reporterPhoneNo, String reporterPin, String reporterImage,
			List<String> waybills) throws BoxException, OrderException {
		
		OrderBooking order = orderBookingRepo.findByOrderCode(orderCode);
		if(order.getOrderType() == OrderType.DROP_OFF_BOX_BOOKING
				|| order.getOrderType() == OrderType.RETURN_BOX_BOOKING
				|| order.getOrderType() == OrderType.MULTI_ORDER_BOX_BOOKING) {
			logger.info("pickupOrder:: hubCode {} - boxId {} - orderCode {} - waybills {}", 
					hubCode, boxId, orderCode, waybills);
			Box box = boxRepo.findOne(boxId);
			if (box == null) {
				throw new BoxException(AuthConstant.ERR_BOX_NOTFOUND, "Not found box " + boxId);
			}
			logger.info("Trying pickup box - ID {} - code {} - goods status {} - signature {]", 
					box.getId(), box.getCode(), box.getBoxGoodsStatus(), signature);
			if (!HubType.HUB_AUTO.equals(box.getBoxType())){
				throw new BoxException(AuthConstant.ERR_BOX_INVALID, "Box type is NOT locker " + box.getBoxType());
			}
			final ParcelDimension orderSize = this.releaseBoxAndSubBox(box, orderCode);
			
			OrderStatus orderStatus = OrderStatus.BOX_BOOKING_DELIVERED;
			ExternalApiKey apiKeyTemp = this.apiKeyService.findByServiceId(order.getCreatedBy());
			Boolean collectOverduePartial = apiKeyTemp.getCollectOverduePartial();
			if (AuthConstant.OVERDUE.equalsIgnoreCase(option)) {
				orderStatus = OrderStatus.BOX_BOOKING_COLLECTED_BY_ILOGIC;
				if(collectOverduePartial != null && collectOverduePartial) {
					orderStatus = OrderStatus.BOX_BOOKING_RETURNED_TO_SENDER;
				}
			}
			order.setOrderStatus(orderStatus);
			
			trackingService.track(order, null, null, null);
			
			ExternalOrderBooking externalOrderBooking = this.externalOrderBookingService.findByOrderCode(orderCode);
			List<ExternalOrderPartial> partials = externalOrderBooking.getPartials();

			if(order.getOrderType() == OrderType.RETURN_BOX_BOOKING 
					|| order.getOrderType() == OrderType.MULTI_ORDER_BOX_BOOKING) {
				for(ExternalOrderPartial partial : partials) {
					partial.setUpdated(new Date());
					partial.setOrderStatus(orderStatus);
				}
				// payment type
				logger.info("pickupOrder:: orderId {} - transactions {}", order.getOrderCode(), order.getTransactionList());
				PaymentDetailReport paymentDetailReport = restUtil.getPaymentType(order.getTransactionList());
				if(paymentDetailReport != null) {
					Long transactionId = paymentDetailReport.getTransId();
					String paymentType = paymentDetailReport.getPaymentType();
					externalOrderBooking.setTransactionId(transactionId);
					externalOrderBooking.setPaymentType(paymentType);
				}
			} else if(order.getOrderType() == OrderType.DROP_OFF_BOX_BOOKING) {
				if(waybills != null && !waybills.isEmpty()) {
					for(ExternalOrderPartial partial : partials) {
						logger.info("pickupOrder:: checking waybill:: partial.getWaybill {} - in waybills {}", 
							partial.getWaybill(), waybills);
						if(waybills.contains(partial.getWaybill())) {
							partial.setUpdated(new Date());
							partial.setOrderStatus(orderStatus);
						} else {
							logger.warn("pickupOrder:: checking waybill:: not found waybill {}");
						}
					}
				}
			}
			
			this.externalOrderBookingRepo.save(externalOrderBooking);
			this.orderBookingRepo.save(order);
			// Save signature
			orderBookingService.addSignature(order, signature);
			
			Hub hub = hubRepo.getHubByBoxId(boxId);
			orderReportService.collectFromBox(orderCode, 
					order.getPickupHubCode(), order.getDropOffHubCode(),
					hub.getCode());
			
			if(order.getOrderType() == OrderType.DROP_OFF_BOX_BOOKING) {
				List<BoxToken> boxTokens = this.boxTokenRepo.getBoxTokenByOrderCode(BoxActionType.PICKUP, orderCode);
				String usedBy = order.getCreatedBy();
				if(boxTokens != null && !boxTokens.isEmpty()) {
					BoxToken boxToken = boxTokens.get(0);
					boxToken.setActive(false);
					boxToken.setUsedBy(usedBy);
					boxToken.setUsedDate(new Date());
					boxTokenRepo.save(boxToken);
				}
			}
	    	
			executor.execute(() -> {
				try {
					externalOrderBookingService.notifySseEvent(order, hub, signature);
				} catch (Exception ex) {
					logger.error("notifySseEvent:: err:: {}", ex.getMessage());
				}
			});
			
			BoxWrapper ret = new BoxWrapper(box);
			logger.info("DEBUG::pickupOrder::{}::complete-pickup:: boxId {} - orderCode {} - waybills {} - signature {} - ret {}", 
					hubCode, boxId, order.getOrderCode(), this.gs.toJson(waybills), signature, this.gs.toJson(ret));
			return ret;
		}
		
		Hub pickupHub = this.hubService.findByHubCode(hubCode);
		boolean manualHub = this.isManualHub(pickupHub);
		logger.info("pickupOrder:: hubCode {} - manualHub {}", hubCode, manualHub);
		if(!manualHub) {
			Box box = boxRepo.findOne(boxId);
			if (box == null) {
				throw new BoxException(AuthConstant.ERR_BOX_NOTFOUND, "Not found box " + boxId);
			}
			logger.info("Trying pickup box - ID {} - code {} - goods status {} - signature {]", 
					box.getId(), box.getCode(), box.getBoxGoodsStatus(), signature);
			if (!HubType.HUB_AUTO.equals(box.getBoxType())){
				throw new BoxException(AuthConstant.ERR_BOX_INVALID, "Box type is NOT locker " + box.getBoxType());
			}
			final ParcelDimension orderSize = this.releaseBoxAndSubBox(box, orderCode);
			// Change order status
			OrderBooking orderBooking = orderBookingRepo.findByOrderCode(orderCode);       
			OrderStatus newStatus = null;
			String username = "";
			String assignee = "";
			
			ExternalApiKey apiKeyTemp = exOrderBookingService.retrieveApiKey(orderBooking);
			
			if (StringUtils.isEmpty(option)) { // Delivered			
				switch (orderBooking.getOrderStatus()) {
				case FO_DELIVERY_FAIL:
				case FO_AT_HUB_FOR_COLLECTION:
					newStatus = OrderStatus.FO_DELIVERED;
					username = orderBooking.getDropOffInfo().getPhoneNumber();
					break;
				case SO_DELIVERY_FAIL:
				case SO_AT_HUB_WAITING_FOR_COLLECT:
					newStatus = OrderStatus.SO_DELIVERED;
					username = orderBooking.getDropOffInfo().getPhoneNumber();
					break;
				case EO_DELIVERY_FAIL:
				case EO_AT_HUB_WAITING_FOR_COLLECT:
					newStatus = OrderStatus.EO_DELIVERED;
					username = orderBooking.getDropOffInfo().getPhoneNumber();
					break;
				case BOX_BOOKING_DELIVERY_FAIL:
				case BOX_BOOKING_AT_HUB_FOR_COLLECTION:
					newStatus = OrderStatus.BOX_BOOKING_DELIVERED;
					username = orderBooking.getDropOffInfo().getPhoneNumber();
					break;
				case FO_ACCEPTED:
					newStatus = OrderStatus.FO_WITH_RIDER;
					username = orderBooking.getShipper();
					break;
				case SO_PICKUP_ACCEPTED:
					newStatus = OrderStatus.SO_WITH_PICKUP;
					username = orderBooking.getShipper();
					break;
				case EO_PICKUP_ACCEPTED:
					newStatus = OrderStatus.EO_WITH_PICKUP;
					username = orderBooking.getShipper();
					break;
				default:
					break;
				}
			} else if (AuthConstant.OVERDUE.equalsIgnoreCase(option)){
				username = SecurityUtil.getCurrentUserName();
				assignee = username;
				// Mark as used token
				boxTokenService.deactivateBoxToken(username, 
						BoxActionType.RETURN, orderCode, boxId);
				
				Boolean collectOverduePartial = apiKeyTemp.getCollectOverduePartial();
				
				switch (orderBooking.getOrderStatus()) {
				case FO_DELIVERY_FAIL:
				case FO_AT_HUB_FOR_COLLECTION:
					newStatus = OrderStatus.FO_COLLECTED_BY_ILOGIC;
					break;
				case SO_DELIVERY_FAIL:
				case SO_AT_HUB_WAITING_FOR_COLLECT:
					newStatus = OrderStatus.SO_COLLECTED_BY_ILOGIC;
					break;
				case EO_DELIVERY_FAIL:
				case EO_AT_HUB_WAITING_FOR_COLLECT:
					newStatus = OrderStatus.EO_COLLECTED_BY_ILOGIC;
					break;
				case BOX_BOOKING_DELIVERY_FAIL:
				case BOX_BOOKING_AT_HUB_FOR_COLLECTION:
					newStatus = OrderStatus.BOX_BOOKING_COLLECTED_BY_ILOGIC;
					if(collectOverduePartial != null && collectOverduePartial) {
						newStatus = OrderStatus.BOX_BOOKING_RETURNED_TO_SENDER;
					}
					break;
				default:
					break;
				}
			} else if (AuthConstant.LOST_PARCEL.equalsIgnoreCase(option)){	
				username = orderBooking.getDropOffInfo().getPhoneNumber();
				switch (orderBooking.getOrderStatus()) {
				case FO_DELIVERY_FAIL:
				case FO_AT_HUB_FOR_COLLECTION:
					newStatus = OrderStatus.FO_LOST;
					break;
				case SO_DELIVERY_FAIL:
				case SO_AT_HUB_WAITING_FOR_COLLECT:
					newStatus = OrderStatus.SO_LOST_HUB;
					break;
				case EO_DELIVERY_FAIL:
				case EO_AT_HUB_WAITING_FOR_COLLECT:
					newStatus = OrderStatus.EO_LOST_HUB;
					break;
				case BOX_BOOKING_DELIVERY_FAIL:
				case BOX_BOOKING_AT_HUB_FOR_COLLECTION:
					newStatus = OrderStatus.BOX_BOOKING_LOST;
					break;
				default:
					break;
				}
			} 
			
			if(apiKeyTemp != null) {
				Boolean trackApi = apiKeyTemp.getTrackApi();
				if(trackApi != null && trackApi) {
					ExternalOrderTrackingApi partnerApiStatus = 
							externalOrderTrackingApiService.partnerApiStatus(order, ExternalOrderTriggerType.PICKUP);
					if(partnerApiStatus == null) {
						logger.info("DEBUG::pickupOrder::{}::tracking-api:: track status changing", orderBooking.getPartnerWaybill());
						externalOrderTrackingApiService.trackPartnerApi(order, 
								ExternalOrderTriggerType.PICKUP, ExternalOrderTriggerResult.INIT);
					} else {
						logger.error("DEBUG::pickupOrder::{}::tracking-api:: waiting for status changed result", 
								orderBooking.getPartnerWaybill());
						throw new BoxException(AuthConstant.ERR_ORDERSTATUS_CHANGED, "Error change status " + orderCode);
					}
				}
			}
			
			if (newStatus == null) {
				throw new OrderException(AuthConstant.ERR_ORDER_INVALID_STATUS);
			}
			
			// Save signature
			orderBookingService.addSignature(orderBooking, signature);	
			
			logger.info("Order {} - current status {} - update to status {} by username {}", 
					orderBooking.getOrderCode(), orderBooking.getOrderStatus(), newStatus, username);
			if (OrderType.isBookingType(orderBooking.getOrderType())) {
//				bookingService.changeBookingStatus(orderBooking, newStatus, username, signature, true);
				bookingService.changeBookingStatus(orderBooking, newStatus, username, signature, false);
				// Clean up secret key
				secretKeyService.cleanupSecretKey(orderBooking);			
			} else {
				orderBookingService.changeOrderStatus(
						orderBooking.getId(), newStatus, 
						assignee, null,
						username, box.getCode(), false, false, null, null, null, true);		
			}
			
			Hub hub = hubRepo.getHubByBoxId(boxId);
			final String reporter = username;
			executor.execute(() -> {
				if (StringUtils.isEmpty(option)) {
					logger.info("Audit record - Action {} - boxId {} - order code {} - package size {}", 
							BoxActionType.PICKUP, boxId, orderCode, orderSize);
					insertBoxAudit(BoxActionType.PICKUP, boxId, orderCode, orderSize);
				} else if (AuthConstant.OVERDUE.equalsIgnoreCase(option)){
					logger.info("Audit record - Action {} - boxId {} - order code {} - package size {}", 
							BoxActionType.RETURN, boxId, orderCode, orderSize);
					insertBoxAudit(BoxActionType.RETURN, boxId, orderCode, orderSize);
					// Send SMS & Email
//					String lostFoundAddress = hub.getLostFoundAddress();
//					String receiverEmail = accountService.getEmail(orderBooking.getDropOffInfo().getPhoneNumber());
//					ExternalApiKey apiKey = exOrderBookingService.retrieveApiKey(orderBooking);
//					boolean sms = (apiKey != null) ? apiKey.isSms() : true;
//					boolean email = (apiKey != null) ? apiKey.isEmail() : true;
//					boolean collectAtIlogic = (apiKey != null) ? apiKey.isCollectAtIlogic() : true;
//					String orderCodeOrWaybillNo = (apiKey != null) ? orderBooking.getPartnerWaybill() : orderCode;
//					if (collectAtIlogic && sms) {
//						restUtil.sendSmsCollectedByiLogic(this.getServiceId(orderBooking),
//								orderBooking.getDropOffInfo().getPhoneNumber(),
//								orderCodeOrWaybillNo, lostFoundAddress);
//					}
//					if (email && !StringUtils.isEmpty(receiverEmail)) {
//						restUtil.sendEmailCollectedByiLogic(receiverEmail, orderCodeOrWaybillNo, lostFoundAddress, 
//								websiteDomain, collectAtIlogic);
//					}
				} else if (AuthConstant.LOST_PARCEL.equalsIgnoreCase(option)){
					// Order report - Lost time
					orderReportService.lostParcel(orderCode, reporter);
					// CS ticket				
					restUtil.noParcelTicket(orderCode, hub, box, reporter, 
							reporterPhoneNo, reporterPin, reporterImage);
				}
				
				externalOrderBookingService.notifySseEvent(order, hub, signature);
			});
			
			orderReportService.collectFromBox(orderCode, 
					orderBooking.getPickupHubCode(), orderBooking.getDropOffHubCode(),
					hub.getCode());
			
			BoxWrapper ret = new BoxWrapper(box);
			logger.info("DEBUG::pickupOrder::{}::complete-pickup:: hubCode {} - boxId {} - orderCode {} - signature {} - newStatus {} - ret {}", 
					order.getPartnerWaybill(), hubCode, boxId, order.getOrderCode(), signature, newStatus, this.gs.toJson(ret));
			
			try {
				if(orderBooking.getOrderType() == OrderType.RETURN_BOX_BOOKING
						|| orderBooking.getOrderType() == OrderType.MULTI_ORDER_BOX_BOOKING) {
//					 newStatus == OrderStatus.BOX_BOOKING_RETURNED_TO_SENDER
					 this.externalOrderBookingService.changeExternalOrderParcelStatus(orderCode, newStatus);
				}
			} catch(Exception ex) {
				logger.info("DEBUG::pickupOrder::{}::complete-pickup:: error change external order partial status:: ex {}", ex.getMessage());
			}
			
			// cache report begin
			try {
				logger.info("pickupOrder:: cacheReport:: serviceId {} - orderCode {} - orderType {}", 
						order.getCreatedBy(), order.getOrderCode(), order.getOrderType());
				if(OrderType.EXTERNAL_LEL.equals(order.getOrderType())
						&& StringUtils.isEmpty(option)) {
					this.accountingService.generateExternalBookingReport(order.getCreatedBy(), order.getOrderCode(), 
							"1", "1");
				}
			} catch(Exception ex) {
				logger.error("pickupOrder:: cacheReport:: err:: {}", ex.getMessage());
			}
			// cache report end
			
			// deactivate Box Token begin 
			try {
				int deactivatedTokens = boxTokenRepo.deactivateBoxToken(orderBooking.getId());
				logger.info("pickupOrder:: deactivateBoxToken:: orderId {} - orderCode {} - deactivatedTokens {}", 
						orderBooking.getId(), orderBooking.getOrderCode(), deactivatedTokens);
			} catch(Exception ex) {
				logger.error("pickupOrder:: deactivateBoxToken:: err:: {}", ex.getMessage());
			}
			// deactivate Box Token end
			
			return ret;
		} else {
			OrderBooking orderBooking = orderBookingRepo.findByOrderCode(orderCode);
			OrderStatus newStatus = null;
			String username = "";
			String assignee = "";
			
			switch (orderBooking.getOrderStatus()) {
			case BOX_BOOKING_DELIVERY_FAIL:
			case BOX_BOOKING_AT_HUB_FOR_COLLECTION:
				newStatus = OrderStatus.BOX_BOOKING_DELIVERED;
				username = orderBooking.getDropOffInfo().getPhoneNumber();
				break;
			default:
				break;
			}
			
			// Save signature
			orderBookingService.addSignature(orderBooking, signature);	
			
			logger.info("Order {} - current status {} - update to status {} by username {}", 
					orderBooking.getOrderCode(), orderBooking.getOrderStatus(), newStatus, username);
			if (OrderType.isBookingType(orderBooking.getOrderType())) {
				bookingService.changeBookingStatus(orderBooking, newStatus, username, signature, true);
				// Clean up secret key
				secretKeyService.cleanupSecretKey(orderBooking);			
			}
		
			executor.execute(() -> {
				insertBoxAudit(BoxActionType.PICKUP, boxId, orderCode, null);
			});
			
			orderReportService.collectFromBox(orderCode, 
					orderBooking.getPickupHubCode(), orderBooking.getDropOffHubCode(),
					pickupHub.getCode());
			return new BoxWrapper();
		}
	}
	
	public Map<BoxSize, Integer> getNumberOfAvailableBoxes(String serviceId, String hubCode) {
		//logger.info("Get number of available boxes at iLogic Box (Locker) {}", hubCode);
		Map<BoxSize, Integer> ret = new HashMap<BoxSize, Integer>();
		PageRequest pageRequest = new PageRequest(0, Integer.MAX_VALUE);
		for (BoxSize bs : BoxSize.values()) {
			List<Box> boxes = boxRepo.findAutoBoxesAvailableBySize(hubCode, bs, pageRequest);
			if (boxes != null) {
				int numBox = StringUtils.isEmpty(serviceId) ?
						boxes.size()
						: (int)Math.ceil(boxes.size() * this.capacityPercentage / 100);
				if (numBox > 0) { 
					ret.put(bs, numBox);
				}
			}
		}
		
		return ret;
	}

	private Box getBoxByCode(String hubCode, String boxCode) {
		List<Box> bl = boxRepo.findBoxByHubCodeAndBoxCode(hubCode, boxCode);
		if ((bl == null) || (bl.isEmpty())) {
			throw new EntityNotFoundException(AuthConstant.ERR_BOX_NOTFOUND);
		}
		if (bl.size() > 1) {
			logger.warn("Found duplicated box codes - Hub {} - Box {}", hubCode, boxCode);
		}

		return bl.get(0);
	}
	@Transactional
	public BoxWrapper pickUpOrderManual(String hubCode, String boxCode, String orderCode) {
		final Box box = this.getBoxByCode(hubCode, boxCode);
		String code = stampService.retrieveOrderCode(orderCode);
		final SubBox subBox = BoxUtil.searchOrderInBox(box, code);
		if (subBox == null || subBox.getBoxGoodsStatus() == BoxGoodsStatus.NOTHING)
			throw new EntityNotFoundException(AuthConstant.ERR_SUBBOX_NOTFOUND);
        // Release sub-boxes & update BoxGoodsStatus of cell (box)	
		box.getSubBoxes().removeIf(sb -> sb == subBox);
		if (box.getSubBoxes().isEmpty()) {
			box.setBoxGoodsStatus(BoxGoodsStatus.NOTHING);
		}
		final ParcelDimension orderSize = subBox.getParcelDimension();
		//Hub hub = hubService.getHubByBoxId(boxId);
		//hubService.updateHubUsedCapacity(BoxActionType.PICKUP ,Arrays.asList(box), hub.getCode());
		executor.execute(() -> {
			//logger.info("Audit record - Action {} - boxId {} - orderCode {}", BoxActionType.PICKUP, box.getId(), code);
			insertBoxAudit(BoxActionType.PICKUP, box.getId(), code, orderSize);
		});
		return new BoxWrapper(box);
	}

	private void insertBoxAudit(BoxActionType boxActionType, Long boxId, String orderCode, ParcelDimension orderSize) {
		BoxAudit boxAudit = new BoxAudit();
		boxAudit.setAction(boxActionType);
		boxAudit.setActionDate(new Date());
		boxAudit.setBoxId(boxId);
		boxAudit.setOrderCode(orderCode);
		if (orderSize != null) {
			boxAudit.setOrderSize(orderSize.toString());
		}
		boxAuditRepo.save(boxAudit);
	}

	public List<BoxWrapper> searchOrder(String orderCode, String hubCode) {
		List<Box> boxes = boxRepo.searchOrders(hubCode, orderCode);
		return boxes.stream().map(box -> new BoxWrapper(box, false)).collect(Collectors.toList());
	}
	
	public BoxWrapper getOrderInfoInBox(Long boxId) {
		List<Object[]> subBoxes = boxRepo.getOrderInfoInBox(boxId);
		List<SubBox> sub = subBoxes.stream().map(t -> new SubBox((String)t[0], (ParcelDimension)t[1], (BoxGoodsStatus)t[2], (OrderStatus)t[3])).collect(Collectors.toList());
		Box box = boxRepo.findOne(boxId);
		return new BoxWrapper(box, sub);		
	}
	
	public BoxPricingWrapper getOvertimePricing(String orderCode) throws OrderException {
		OrderBooking ord = orderBookingRepo.findByOrderCode(orderCode);
		if (ord == null){
			throw new OrderException(AuthConstant.ERR_ORDER_NOT_FOUND, "Not found order " + orderCode);
		}		
		if (StringUtils.isEmpty(ord.getDropOffHubCode())) {
			throw new OrderException(AuthConstant.ERR_NO_DROPOFF_BOX, "Not found drop-off box of order " + orderCode);
		}		
		return this.getOvertimePricing(ord);
	}
	
	private void adaptMakePayment(BoxPricingWrapper wrapper) {
		boolean makePayment = false;
		Long totalFee = wrapper.getTotalFee();
		if(totalFee != null && totalFee > 0) {
			makePayment = true;
//			wrapper.setMomoTotalFee(totalFee);
//			wrapper.setVnpayTotalFee(totalFee);
		}
		wrapper.setMakePayment(makePayment);
	}
	
	public BoxPricingWrapper getRemainingPayment(OrderBooking ord, boolean codCheck) throws OrderException {
		logger.info("Get remaining pricing - order code {}", ord.getOrderCode());	
		Long estimatedUsedHour = ord.getEstimatedHour();
		// eCOD check 
		Long codAmount = codCheck ? ord.getCodAmount() : 0L;
		
		OrderType orderType = ord.getOrderType();
		// Overtime check
		if (OrderType.isExternalOrderType(orderType)
				|| orderType == OrderType.RETURN_BOX_BOOKING
				|| orderType == OrderType.MULTI_ORDER_BOX_BOOKING
				|| orderType == OrderType.INSTANT_ORDER_BOX_BOOKING) {
			ExternalApiKey apiKey = apiKeyService.findByServiceId(ord.getCreatedBy());
			// No charge or free charge
			if((apiKey != null)) {
				if(orderType == OrderType.INSTANT_ORDER_BOX_BOOKING) {
					Long totalFee = ord.getTotalFee();
					Long overdueFee = 0L;
					if(ord.getOrderStatus() == OrderStatus.BOX_BOOKING_DELIVERY_FAIL) {
						ExternalPartnerHubProfile partnerInstantOrderConfig = this.externalPricingService.getPartnerInstantOrderConfig(ord.getCreatedBy(), ord.getDropOffHubCode());
						if(partnerInstantOrderConfig != null && partnerInstantOrderConfig.getOverdueFee() != null) {
							overdueFee = partnerInstantOrderConfig.getOverdueFee();
							ord.setOverdueFee(overdueFee);
							orderBookingRepo.save(ord);
						}
					}
					logger.info("getRemainingPayment:: orderCode {} - orderType {} - orderStatus {} - totalFee {} - overdueFee {}", 
							ord.getOrderCode(), orderType, ord.getOrderStatus(), totalFee, overdueFee);
					BoxPricingWrapper wrp = new BoxPricingWrapper(ord.getCreated(), 0L, 0L, 
							0L, 0L, 0L , totalFee + overdueFee);
					this.adaptMakePayment(wrp);
					return wrp;
				}
				
				Boolean usingCharge = apiKey.isUsingCharge();
				logger.info("getRemainingPayment:: orderCode {} - usingCharge {}", ord.getOrderCode(), usingCharge);
				
				if(usingCharge) {
					ExternalOrderBooking externalOrderBooking = this.externalOrderBookingService.findByOrderCode(ord.getOrderCode());
					Boolean skipPayment = externalOrderBooking.getSkipPayment();
					
					BoxPricingWrapper boxPricingRule = 
							this.externalPricingService.getPartnerCustomerPricing(apiKey.getPricingSchema(), ord.getOrderCode());
					Long totalFee = boxPricingRule.getTotalFee();
					
					// Using charge
					BoxPricingWrapper wrp = new BoxPricingWrapper(ord.getCreated(), estimatedUsedHour, 0L, 
							codAmount, 0L, 0L , totalFee + codAmount);
					wrp.setOvertimeDetail(boxPricingRule.getOvertimeDetail());

					this.adaptMakePayment(wrp);
					if(skipPayment != null && skipPayment) {
						wrp.setMakePayment(false);
					}
					return wrp;
				}
				
				Boolean overtimeCharge = apiKey.isOvertimeCharge();
				if(!overtimeCharge) {
					// free overtime charge
					logger.info("Service Id {} is free of overtime charge - codAmount {}", 
							ord.getCreatedBy(), codAmount);
					BoxPricingWrapper boxPricingWrapper = new BoxPricingWrapper(estimatedUsedHour, 0L, codAmount, 0L, 0L, codAmount);
					PublicKeyWrapper publicKeyDetail = secretKeyService.getPublicKeyDetail(ord.getOrderCode());
					boxPricingWrapper.setPublicKeyWrapper(publicKeyDetail);
					this.adaptMakePayment(boxPricingWrapper);
					
					ExternalOrderBooking externalOrderBooking = this.externalOrderBookingService.findByOrderCode(ord.getOrderCode());
					Boolean skipPayment = externalOrderBooking.getSkipPayment();
					if(skipPayment != null && skipPayment) {
						boxPricingWrapper.setMakePayment(false);
					}
					// payment fee begin
//					if(boxPricingWrapper.getMakePayment()) {
//						Long totalFee = boxPricingWrapper.getTotalFee();
//						Long 
//					}
					// payment fee end
					return boxPricingWrapper;
				}
			}
		} 
		
		Long usedHour = 0L;
		Long usedMinutes = 0L;
		BoxPricingType pricingType = BoxPricingType.RENT_BOX;
		if (OrderType.isBookingType(ord.getOrderType())) { // From created to now
			usedHour = DateUtil.getDifferenceHours(ord.getCreated(), new Date(), this.freeChargeMinutes);
			usedMinutes = DateUtil.getDifferenceMinutes(ord.getCreated(), new Date());
		} else { // From dop-off time to now
			pricingType = BoxPricingType.DELIVER_TO_BOX;
			Date putDropoffBoxTime = orderReportService.getPutDropoffBoxTime(ord.getOrderCode());
			if (putDropoffBoxTime != null) {
				usedHour = DateUtil.getDifferenceHours(putDropoffBoxTime, new Date(), this.freeChargeMinutes);
				usedMinutes = DateUtil.getDifferenceMinutes(putDropoffBoxTime, new Date());
			}
		}
       
		Long overtimeMinutes = usedMinutes - estimatedUsedHour * 60;
		logger.info("UsedMinutes {} - estimatedUsedMinutes {} - overtimeMinutes {}",
				 usedMinutes, estimatedUsedHour * 60, overtimeMinutes);
		// No charge or free charge
		if ((usedHour <= estimatedUsedHour) || (overtimeMinutes <= this.freeChargeMinutes)) {
			logger.info("Not over iLogic's free of overtime charge policy: overtimeMinutes {} - freeChargeMinutes {} - codAmount {}", 
					overtimeMinutes, this.freeChargeMinutes, codAmount);
			BoxPricingWrapper boxPricingWrapper = new BoxPricingWrapper(estimatedUsedHour, 0L, codAmount, 0L, 0L, codAmount);
			this.adaptMakePayment(boxPricingWrapper);
			return boxPricingWrapper;
		} else {
			// Only calculate overtime pricing at Drop-off Locker
			String hubCode = ord.getDropOffHubCode();
			// Get pricing
			List<Box> bl = boxRepo.findBoxByOrderCode(hubCode, ord.getOrderCode());
			if ((bl == null) || (bl.size() == 0)) { // No box
				throw new OrderException(AuthConstant.ERR_BOX_NOTFOUND, "Not found box associated with order " + ord.getOrderCode());
			}
			List<BoxPricingWrapper> pl = this.getPricing(pricingType, hubCode, bl.get(0).getBoxSize(), ConditionType.LESS_OR_EQUAL);
			List<OvertimeWrapper> overtimeDetails = new ArrayList<OvertimeWrapper>();
			Long chargeTotalFee = 0L;
			Long overtimeHours = usedHour - estimatedUsedHour;
			for (int i = pl.size() - 1; i >= 0 ; i--) {				
				BoxPricingWrapper pricing = pl.get(i);
				Long multiply = overtimeHours / pricing.getHours();
				// First option
				if ((i == 0) && ((overtimeHours % pricing.getHours()) > 0)) {
					multiply++;
				}
				if (multiply > 0) {
					OvertimeWrapper ot = new OvertimeWrapper(pricing.getHours(), pricing.getTotalFee(), multiply);
					overtimeDetails.add(ot);
					overtimeHours = overtimeHours - pricing.getHours() * multiply;
					chargeTotalFee += ot.getOvertimeFee();
					logger.info("Overtime block {} hours - fee {} - multiply {} - remaining overtimeHours {}",
							pricing.getHours(), pricing.getTotalFee(), multiply, overtimeHours);
				} 
				// Break if no remaining overtime hours
				if (overtimeHours == 0) {
					break;
				}
			}
			logger.info("Box Booking - extra overtime charge {} - overtimeMinutes {} - overtimeHours {} - codAmount {}", 
					chargeTotalFee, overtimeMinutes, usedHour - estimatedUsedHour, codAmount);
			Long vat = pricingService.getVatAmount(chargeTotalFee, AuthConstant.VAT);
			Long fee = chargeTotalFee - vat;
			BoxPricingWrapper wrp = new BoxPricingWrapper(ord.getCreated(), estimatedUsedHour, usedHour - estimatedUsedHour, 
					codAmount, vat, fee, chargeTotalFee + codAmount);
			wrp.setOvertimeDetail(overtimeDetails);
			this.adaptMakePayment(wrp);
			return wrp;
		}
	}
	
	public BoxPricingWrapper getOvertimePricing(OrderBooking ord) throws OrderException {
		logger.info("Get overtime pricing - order code {}", ord.getOrderCode());	
		// Only get overtime pricing (No COD)
		return this.getRemainingPayment(ord, false);
	}	
	
	private List<BoxPricingRule> getPricingRules(
			String templateName, BoxPricingType pricingType,
			String hubCode, BoxSize boxSize, ConditionType condition){
		LocationType locationType = hubService.getLocationType(hubCode);
		if (condition == null) {
			condition = ConditionType.LESS_OR_EQUAL;
		}
		logger.info("Box Booking pricing type {} - location type {} - box size {} - condition type {}",
				pricingType, locationType, boxSize, condition);
	
		return boxPricingService.getPricingRules(templateName, pricingType, locationType, boxSize, condition);
	}	
	
	public BoxPricingWrapper getMatchingPricing(String templateName, BoxPricingType pricingType,
			String hubCode, BoxSize boxSize, ConditionType condition, Long hours){
		List<BoxPricingRule> pl = this.getPricingRules(templateName, pricingType, hubCode, boxSize, condition);
		for(BoxPricingRule p : pl) {
			if (hours <= p.getHourLimit()) {
				return this.wrapPricing(p);
			}
		}
		return null;
	}
	
	public List<BoxPricingWrapper> getPricing(BoxPricingType pricingType,
			String hubCode, BoxSize boxSize, ConditionType condition, String apiKey){
		ExternalApiKey keyInfo = apiKeyService.findByApiKey(apiKey);
		if ((keyInfo != null) && (!StringUtils.isEmpty(keyInfo.getPricingSchema()))) {	
			boolean makePayment = AuthConstant.ILOGIC_TEMPLATE.equals(keyInfo.getPricingSchema());
			List<BoxPricingRule> pl = this.getPricingRules(
					keyInfo.getPricingSchema(), pricingType, hubCode, boxSize, condition);
			return pl.stream().map(p -> {	
				BoxPricingWrapper bp = this.wrapPricing(p);
				bp.setMakePayment(makePayment);
				return bp;
		    }).collect(Collectors.toList());
		}
		
		return new ArrayList<BoxPricingWrapper>();
	}	
	
	public List<BoxPricingWrapper> getPricing(BoxPricingType pricingType,
			String hubCode, BoxSize boxSize, ConditionType condition){
		List<BoxPricingRule> pl = this.getPricingRules(
				AuthConstant.ILOGIC_TEMPLATE, pricingType, hubCode, boxSize, condition);
		return pl.stream().map(p -> {				
			return this.wrapPricing(p);
	    }).collect(Collectors.toList());
	}	
	
	private BoxPricingWrapper wrapPricing(BoxPricingRule p){
		// B2CPD-649 - Base price included VAT
		Long totalFee = p.getBasePrice();
		Long vat = pricingService.getVatAmount(totalFee, AuthConstant.VAT);
		Long orderFee = totalFee - vat;
		//logger.info("Wrap box booking pricing: Total fee {} - Fee {} - orderFee {} - vat {}", 
		//		totalFee, totalFee, orderFee, vat);
   		return new BoxPricingWrapper(p.getBoxSize(), p.getHourLimit(), 
			vat, orderFee, totalFee);
	}
	
	public void releaseUnusedReservedBox(List<BoxWrapper> unusedBoxes) {
		for (BoxWrapper bw : unusedBoxes) {
			try {
				this.releaseBox(bw.getId());
			} catch (BoxException bex) {
				logger.warn("Failed to release un-used RESERVED box ID {} driverboard {} updated {}- Error code {}", 
						bw.getId(), bw.getDriverBooard(), bw.getUpdated(), bex.getErrorCode());
			}
		}
	}
	
	public BoxWrapper saveStatus(Long boxId, boolean active){
		Box b = boxRepo.findOne(boxId);
		if (b == null) {
			return null;
		}
		b.setActive(active);
		b = boxRepo.save(b);
		return new BoxWrapper(b);
	}
	
	public List<Box> doorStatuses(String hubCode, List<Box> boxes, List<BoxWrapper> doorStatuses){
		if ((boxes == null) || (doorStatuses == null)) {
			return boxes;
		}
		logger.info("doorStatuses {}- #boxes {}", hubCode, doorStatuses.size());
	    boxes = boxes.stream().map(b -> {
		    	    Optional<BoxWrapper> m = doorStatuses.stream().filter(d -> 
		    	    		d.getCode().equals(b.getCode())).findFirst();
		    	    if (m.isPresent()){		    	    	
		    	    	b.setBoxOpenStatus(m.get().getBoxOpenStatus());
		    	    	//logger.info("Set box {} - door status {}", 
		    	    	//		b.getCode(), b.getBoxOpenStatus());
		    	    }
		    	    boxRepo.save(b);
		    		return b;
	    		}).collect(Collectors.toList());
		return boxes;
	}
	
	public List<BoxTokenWrapper> manualReserveBox(String hubCode, String orderCode, ParcelDimension parcelSize) 
			throws BoxException {
		BoxActionType actionType = BoxActionType.DROPOFF;
		logger.info("manualReserveBox:: hubCode {} - actionType {} - orderCode {}",
				hubCode, actionType, orderCode);
		
		OrderBooking ord = this.orderBookingRepo.findByOrderCode(orderCode);
		if(ord == null) {
			logger.warn("manualReserveBox:: not found order {}", orderCode);
			throw new BoxException(AuthConstant.ERR_ORDER_NOT_FOUND);
		}
		
		OrderStatus orderStatus = ord.getOrderStatus();
		if(orderStatus != OrderStatus.BOX_BOOKING_SUBMITTED) {
			logger.warn("manualReserveBox:: invalid order status {}", orderStatus);
			throw new BoxException(AuthConstant.ERR_ORDER_INVALID_STATUS);
		}
		
		List<BoxToken> boxToken = boxTokenRepo.getActiveBoxTokenByHubCodeAndOrderCode(
				actionType, hubCode, ord.getOrderCode());
		logger.info("manualReserveBox:: Get active {} BoxTokens: Order {} hub {} #tokens: {}",
				actionType, ord.getOrderCode(), hubCode, boxToken.size());
		
		// External order/booking - Reserve later
		if (((boxToken == null) || (boxToken.size() == 0)) 			
			&& (OrderType.isExternalOrderType(ord.getOrderType()))) {
			String createdBy = ord.getCreatedBy();
			ExternalApiKey keyInfo = apiKeyService.findByServiceId(createdBy);
			if ((keyInfo != null) && (keyInfo.reserveLater())) {
				if(parcelSize == null) {
					parcelSize = ord.getParcelSize();				
				}
				Box box = hubService.reserveRandomBox(hubCode, parcelSize, false);				
				if (box == null) {
					throw new BoxException(AuthConstant.ERR_NO_BOX_AVAILABLE);
				}				
				logger.info("manualReserveBox:: Partner RESERVE_LATER: Order {} hub {} box ID {} box no {} - size {}", 
						ord.getOrderCode(), hubCode, box.getId(), box.getCode(), box.getBoxSize());
				// Link reserved box & order
				hubService.reserveSubBoxForOrder(hubCode, box, ord);
				boxToken = boxTokenRepo.getActiveBoxTokenByHubCodeAndOrderCode(
						actionType, hubCode, ord.getOrderCode());
			} else {
				logger.info("manualReserveBox:: not found service_id {}", createdBy);
			}
		}
		
		if ((boxToken == null) || (boxToken.size() == 0)) {
			logger.warn("manualReserveBox:: Not found RESERVED box: Order {} hub {}", ord.getOrderCode(), hubCode);
			throw new BoxException(AuthConstant.ERR_BOX_NOTFOUND);
		}
		
		String receiverPhone = ord.getDropOffInfo().getPhoneNumber();
		return boxToken.stream()
			.map(t -> { 
//				t = boxTokenService.deactivateBoxToken(t, usedBy);
				Box b = t.getBox();
				return new BoxTokenWrapper(b.getId(), b.getDriverBoard(), b.getCode(),
						ord.getOrderCode(), ord.getOrderType(), t.getParcelDimension(), receiverPhone); 
			}).collect(Collectors.toList());		
	}
	
	public BoxWrapper manualOpenBox(String hubCode, String secureCode) throws BoxException {
		logger.info("manualOpenBox:: hubCode {} - secureCode {}",
				hubCode, secureCode);
		if (StringUtils.isEmpty(secureCode)) {
			throw new BoxException(AuthConstant.ERR_SECURECODE_INVALID, "Secure code is empty");
		}		
		BoxToken boxToken = boxTokenRepo.getActiveBoxToken(hubCode, secureCode, BoxActionType.MANUAL_OPENBOX);

		if(boxToken == null) {
			logger.info("manualOpenBox:: not found boxToken:: hubCode {} - token {}",
					hubCode, secureCode);
			throw new BoxException(AuthConstant.ERR_SECURECODE_INVALID, "Invalid secure code");
		}
		
		Boolean oneTimeUse = boxToken.getOneTimeUse();
		Boolean isActive = false;
		if(oneTimeUse != null && !oneTimeUse) {
			isActive = true;
		}
		
		logger.info("manualOpenBox:: hubCode {} - secureCode {} - oneTimeUse {}",
				hubCode, secureCode, oneTimeUse);
		
		String username = SecurityUtil.getCurrentUserName();
		boxToken.setActive(isActive);
		boxToken.setUsedBy(username);
		boxToken.setUsedDate(new Date());
		
		boxToken = boxTokenRepo.save(boxToken);
		
		Box b = boxToken.getBox();
		BoxWrapper boxWrapper = new BoxWrapper();
		boxWrapper.setCode(b.getCode());
    	
		return boxWrapper;
	}
	
	public BoxWrapper staticOpenBox(String hubCode, String secureCode) throws BoxException {
		logger.info("staticOpenBox:: hubCode {} - secureCode {}",
				hubCode, secureCode);
		if (StringUtils.isEmpty(secureCode)) {
			throw new BoxException(AuthConstant.ERR_SECURECODE_INVALID, "Secure code is empty");
		}		
		List<Box> boxes = boxRepo.findBoxByHubCodeAndToken(hubCode, secureCode);

		if(boxes == null || boxes.isEmpty()) {
			logger.info("staticOpenBox:: not found boxToken:: hubCode {} - token {}",
					hubCode, secureCode);
			throw new BoxException(AuthConstant.ERR_SECURECODE_INVALID, "Invalid secure code");
		}
		
		if(boxes.size() != 1) {
			logger.info("staticOpenBox:: hubCode {} - secureCode {} - boxes.size {}",
					hubCode, secureCode, boxes.size());
			throw new BoxException(AuthConstant.ERR_SECURECODE_INVALID, "Invalid secure code");
		}
		
		Box b = boxes.get(0);
		Boolean assignedBox = b.getAssignedBox();
		
		if(assignedBox == null || !assignedBox) {
			logger.info("staticOpenBox:: hubCode {} - secureCode {} - invalid box {}",
					hubCode, secureCode, boxes.size());
			throw new BoxException(AuthConstant.ERR_BOX_INVALID, "Invalid secure code");
		}
		
		
//		b.setSyncToken(true);
//		String username = SecurityUtil.getCurrentUserName();
//		boxToken.setActive(isActive);
//		boxToken.setUsedBy(username);
//		boxToken.setUsedDate(new Date());
		
		b = boxRepo.save(b);
		
		BoxWrapper boxWrapper = new BoxWrapper();
		boxWrapper.setCode(b.getCode());
    	
		return boxWrapper;
	}
	
	public BoxWrapper assignStaticBox(String serviceId, Long boxId, Boolean assignedBox, 
			Long userId, String phoneNumber, String email) throws BoxException {
		logger.info("assignStaticBox:: serviceId {} - boxId {} - userId {} - phoneNumber {} - email {}",
				serviceId, boxId, phoneNumber, email);
		
		Box box = this.boxRepo.findOne(boxId);
		
		if(box == null) {
			logger.info("assignStaticBox:: not found box:: boxId {}", boxId);
			throw new BoxException(AuthConstant.ERR_BOX_NOTFOUND, "Box not found");
		}
		
		box.setAssignedBox(assignedBox);
		box.setUserId(userId);
		box.setPhoneNumber(phoneNumber);
		box.setEmail(email);

//		String token = keyService.generateOtp(6);
//		box.setToken(token);
		
//		box.setSyncToken(true);
//		String username = SecurityUtil.getCurrentUserName();
//		boxToken.setActive(isActive);
//		boxToken.setUsedBy(username);
//		boxToken.setUsedDate(new Date());
		
		box = boxRepo.save(box);
		
		BoxWrapper boxWrapper = new BoxWrapper();
		boxWrapper.setCode(box.getCode());
    	
		return boxWrapper;
	}
	
	public BoxWrapper sendOtp(Long boxId) throws BoxException {
		logger.info("sendOtp:: boxId {}", boxId);
		
		Box box = this.boxRepo.findOne(boxId);
		
		if(box == null) {
			logger.info("assignStaticBox:: not found box:: boxId {}", boxId);
			throw new BoxException(AuthConstant.ERR_BOX_NOTFOUND, "Box not found");
		}

		Hub hub = this.hubRepo.getHubByBoxId(boxId);
		
		String token = keyService.generateOtp(6);
		box.setToken(token);
		box.setSyncToken(true);
		box = boxRepo.save(box);

		this.restUtil.sendStaticBoxTokenEmail(box.getEmail(), "staticqr", token, token, 
				hub.getPlaceName(), hub.getCode(), box.getCode());
		
		BoxWrapper boxWrapper = new BoxWrapper();
		boxWrapper.setCode(box.getCode());
    	
		return boxWrapper;
	}
	
	public void clearLockerBoxes(String hubCode) {
		logger.info("clearLockerBoxes2:: hubCode {}", hubCode);
		Hub hub = this.hubRepo.findHubByHubCode(hubCode);
		List<Box> boxes = hub.getBoxes();
		List<Long> ids = new ArrayList<>();
		for(Box b : boxes) {
			ids.add(b.getId());
		}
		
		hub.getBoxes().clear();
		this.hubRepo.save(hub);
		
		for(Long id : ids) {
			this.boxRepo.delete(id);
		}
	}
	
	public List<BoxWrapper> cloneLockerBoxes(String hubCode, String cloneHubCode) {
		logger.info("configLockerBoxes:: hubCode {} - cloneHubCode {}", hubCode, cloneHubCode);
		
		Hub hub = this.hubRepo.findHubByHubCode(hubCode);
		Hub cloneHub = this.hubRepo.findHubByHubCode(cloneHubCode);
		
		List<Box> cloneBoxes = new ArrayList<>();
		List<Box> boxes = cloneHub.getBoxes();
		
		for(Box box : boxes) {
			Box cloneBox = new Box(box.getCode(), box.getBoxSize(), "", box.getBoxType());
			cloneBox.setAssignedBox(false);
			cloneBoxes.add(cloneBox);
		}
		
		hub.getBoxes().addAll(cloneBoxes);
		this.hubRepo.save(hub);
		
		List<BoxWrapper> ret = new ArrayList<>();
		List<Box> returnBoxes = hub.getBoxes();
		for(Box b : returnBoxes) {
			ret.add(new BoxWrapper(b));
		}
		return ret;
	}
}
