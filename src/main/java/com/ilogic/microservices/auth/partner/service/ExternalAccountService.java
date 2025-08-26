package com.ilogic.microservices.auth.partner.service;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.stream.Collectors;

import javax.persistence.EntityManager;
import javax.persistence.EntityNotFoundException;
import javax.persistence.EnumType;
import javax.persistence.Enumerated;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.OneToOne;
import javax.persistence.PersistenceContext;
import javax.persistence.Query;
import javax.persistence.Tuple;
import javax.persistence.criteria.CriteriaBuilder;
import javax.persistence.criteria.CriteriaQuery;
import javax.persistence.criteria.Join;
import javax.persistence.criteria.JoinType;
import javax.persistence.criteria.Predicate;
import javax.persistence.criteria.Root;

import org.apache.commons.lang.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.context.config.annotation.RefreshScope;
import org.springframework.core.io.ResourceLoader;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.google.gson.Gson;
import com.ilogic.microservices.auth.asset.service.AssetService;
import com.ilogic.microservices.auth.model.Account;
import com.ilogic.microservices.auth.model.AccountStatus;
import com.ilogic.microservices.auth.model.Box;
import com.ilogic.microservices.auth.model.BoxActionType;
import com.ilogic.microservices.auth.model.BoxGoodsStatus;
import com.ilogic.microservices.auth.model.BoxSize;
import com.ilogic.microservices.auth.model.BoxToken;
import com.ilogic.microservices.auth.model.ConditionType;
import com.ilogic.microservices.auth.model.Contact;
import com.ilogic.microservices.auth.model.Hub;
import com.ilogic.microservices.auth.model.HubOperation;
import com.ilogic.microservices.auth.model.HubType;
import com.ilogic.microservices.auth.model.LocationType;
import com.ilogic.microservices.auth.model.OperatorType;
import com.ilogic.microservices.auth.model.Role;
import com.ilogic.microservices.auth.model.SortingOperation;
import com.ilogic.microservices.auth.model.VehicleType;
import com.ilogic.microservices.auth.model.asset.AssetType;
import com.ilogic.microservices.auth.model.audit.OrderTracking;
import com.ilogic.microservices.auth.model.common.SortingOption;
import com.ilogic.microservices.auth.model.external.ExternalApiKey;
import com.ilogic.microservices.auth.model.external.ExternalOrderBooking;
import com.ilogic.microservices.auth.model.external.ExternalOrderPartial;
import com.ilogic.microservices.auth.model.external.ExternalPartnerAccount;
import com.ilogic.microservices.auth.model.external.wrapper.ExternalBoxBookingWrapper;
import com.ilogic.microservices.auth.model.external.wrapper.ExternalOrderPartialWrapper;
import com.ilogic.microservices.auth.model.external.wrapper.ExternalOrderWrapper;
import com.ilogic.microservices.auth.model.offer.Offer;
import com.ilogic.microservices.auth.model.offer.OfferAccountDetail;
import com.ilogic.microservices.auth.model.offer.OfferEntity;
import com.ilogic.microservices.auth.model.operation.OrderReport;
import com.ilogic.microservices.auth.model.order.GoodsCategory;
import com.ilogic.microservices.auth.model.order.GoodsProperty;
import com.ilogic.microservices.auth.model.order.MileInfo;
import com.ilogic.microservices.auth.model.order.MileStatus;
import com.ilogic.microservices.auth.model.order.OrderBooking;
import com.ilogic.microservices.auth.model.order.Parcel;
import com.ilogic.microservices.auth.model.order.ParcelDimension;
import com.ilogic.microservices.auth.model.org.PartnerAccount;
import com.ilogic.microservices.auth.model.payment.PaymentMethod;
import com.ilogic.microservices.auth.model.payment.PaymentType;
import com.ilogic.microservices.auth.model.pricing.BoxPricingRule;
import com.ilogic.microservices.auth.model.pricing.BoxPricingType;
import com.ilogic.microservices.auth.model.pricing.MileType;
import com.ilogic.microservices.auth.model.pricing.SpecialPricingRule;
import com.ilogic.microservices.auth.model.route.Location;
import com.ilogic.microservices.auth.model.route.Route;
import com.ilogic.microservices.auth.model.secure.SecretKey;
import com.ilogic.microservices.auth.model.stamp.Stamp;
import com.ilogic.microservices.auth.model.wrapper.BaseAccountWrapper;
import com.ilogic.microservices.auth.model.wrapper.BoxPricingWrapper;
import com.ilogic.microservices.auth.model.wrapper.BoxTokenWrapper;
import com.ilogic.microservices.auth.model.wrapper.BoxWrapper;
import com.ilogic.microservices.auth.model.wrapper.GhtkResponseWrapper;
import com.ilogic.microservices.auth.model.wrapper.HubDetailWrapper;
import com.ilogic.microservices.auth.model.wrapper.HubLocationWrapper;
import com.ilogic.microservices.auth.model.wrapper.HubWrapper;
import com.ilogic.microservices.auth.model.wrapper.OrderDetailWrapper;
import com.ilogic.microservices.auth.model.wrapper.OrderExportWrapper;
import com.ilogic.microservices.auth.model.wrapper.OrderWaybillStatusWrapper;
import com.ilogic.microservices.auth.model.wrapper.OrderWaybillWrapper;
import com.ilogic.microservices.auth.model.wrapper.OrderWrapper;
import com.ilogic.microservices.auth.model.wrapper.OvertimeWrapper;
import com.ilogic.microservices.auth.model.wrapper.ParcelWrapper;
import com.ilogic.microservices.auth.model.wrapper.PricingWrapper;
import com.ilogic.microservices.auth.model.wrapper.SpeedLinkResponseWrapper;
import com.ilogic.microservices.auth.repo.AccountRepo;
import com.ilogic.microservices.auth.repo.BoxRepo;
import com.ilogic.microservices.auth.repo.BoxTokenRepo;
import com.ilogic.microservices.auth.repo.HubRepo;
import com.ilogic.microservices.auth.repo.ParcelRepo;
import com.ilogic.microservices.auth.repo.externalapikey.ExternalPartnerAccountRepo;
import com.ilogic.microservices.auth.repo.order.OrderBookingRepo;
import com.ilogic.microservices.auth.repo.order.PaymentMethodRepo;
import com.ilogic.microservices.auth.repo.pricing.BoxPricingRuleRepo;
import com.ilogic.microservices.auth.repo.route.LocationRepo;
import com.ilogic.microservices.auth.repo.route.RouteRepo;
import com.ilogic.microservices.auth.repo.secure.SecretKeyRepo;
import com.ilogic.microservices.auth.service.AccountService;
import com.ilogic.microservices.auth.service.BoxService;
import com.ilogic.microservices.auth.service.BoxTokenService;
import com.ilogic.microservices.auth.service.accountreward.AccountRewardService;
import com.ilogic.microservices.auth.service.audit.OrderTrackingService;
import com.ilogic.microservices.auth.service.booking.BookingService;
import com.ilogic.microservices.auth.service.dispatching.DispatchingService;
import com.ilogic.microservices.auth.service.exception.BoxException;
import com.ilogic.microservices.auth.service.exception.OrderException;
import com.ilogic.microservices.auth.service.externalapikey.ExternalApiKeyService;
import com.ilogic.microservices.auth.service.externalorder.ExternalOrderBookingService;
import com.ilogic.microservices.auth.service.externalorder.ExternalPartnerApiService;
import com.ilogic.microservices.auth.service.offer.OfferService;
import com.ilogic.microservices.auth.service.operation.OrderReportService;
import com.ilogic.microservices.auth.service.org.PartnerAccountService;
import com.ilogic.microservices.auth.service.payment.PaymentExecutionService;
import com.ilogic.microservices.auth.service.pricing.BoxPricingRuleService;
import com.ilogic.microservices.auth.service.pricing.FOPricingService;
import com.ilogic.microservices.auth.service.pricing.PricingRuleService;
import com.ilogic.microservices.auth.service.pricing.SEOPricingService;
import com.ilogic.microservices.auth.service.pricing.SOPricingService;
import com.ilogic.microservices.auth.service.revert.RevertPartnerService;
import com.ilogic.microservices.auth.service.route.RouteService;
import com.ilogic.microservices.auth.service.stamp.StampService;
import com.ilogic.microservices.auth.util.AuthConstant;
import com.ilogic.microservices.auth.util.BoxUtil;
import com.ilogic.microservices.auth.util.DateUtil;
import com.ilogic.microservices.auth.util.MathUtil;
import com.ilogic.microservices.auth.util.RestUtil;
import com.ilogic.microservices.auth.util.SecurityUtil;
import com.ilogic.microservices.locale.service.LocaleMessageService;
import com.ilogic.microservices.model.email.EmailType;
import com.ilogic.microservices.model.order.OrderStatus;
import com.ilogic.microservices.model.order.OrderType;
import com.ilogic.microservices.model.trans.wrapper.PaymentOrderWrapper;
import com.netflix.discovery.converters.Auto;

@RefreshScope
@Service
public class ExternalAccountService {
	
	private static Logger logger = LoggerFactory.getLogger(ExternalAccountService.class);
	
	@PersistenceContext
	private EntityManager em;		
	
	@Autowired
	private AccountService accountService;
	
	@Autowired
	private ExternalPartnerAccountRepo externalPartnerAccountRepo;
	
	@Autowired
	private Gson gs;
	
	@Autowired
	private PartnerAccountService partnerAccountService;
	
	public Account currentUser() {
		return accountService.findMe();
	}
	
	public String getServiceIdOfCurrentAccount() {
		String serviceId = null;
		try {
			Account account = this.currentUser();
			List<PartnerAccount> partners = account.getPartnerInfo();
			if (partners != null && !partners.isEmpty()) {
				serviceId = partners.get(0).getServiceId();
			}
		} catch (Exception ex) {
			logger.error("getServiceIdOfCurrentAccount:: ex {}", ex.getMessage());
		}
		logger.info("getServiceIdOfCurrentAccount:: serviceId {}", serviceId);
		return serviceId;
	}
	
	public List<Role> partnerRoles(String username) {
		List<Role> ret = new ArrayList<>();
		try {
			ExternalPartnerAccount externalPartnerAccount = this.externalPartnerAccountRepo.findByUsername(username);
			if(externalPartnerAccount != null) {
				ret = externalPartnerAccount.getRoles();
			}
		} catch(Exception ex) {
			logger.error("partnerRoles:: error {}", ex.getMessage());
		}
		logger.info("partnerRoles:: username {} - roles.size {}", username, ret.size());
		return ret;
	}
	
	public List<BaseAccountWrapper> partnerDrivers(String serviceId, String partnerAccount, AccountStatus accountStatus) {
		List<BaseAccountWrapper> ret = new ArrayList<>();
		try {
			List<BaseAccountWrapper> filterAccounts = partnerAccountService.filterAccounts(serviceId, null, partnerAccount, accountStatus, 0, 200);
			if(filterAccounts != null && !filterAccounts.isEmpty()) {
				for(BaseAccountWrapper account : filterAccounts) {
					logger.info("partnerDrivers:: username {} - status {}", account.getUsername(), account.getAccountStatus());
					List<Role> partnerRoles = account.getPartnerRoles();
					if(partnerRoles != null && partnerRoles.contains(Role.ROLE_PARTNER_DRIVER)) {
						ret.add(account);
					}
				}
			} 
		} catch(Exception ex) {
			logger.info("partnerDrivers:: serviceID {} - error {}", serviceId, ex.getMessage());
		}
		logger.info("partnerDrivers:: serviceID {} - ret {}", serviceId, ret.size());
		return ret;
	}
	
	
	
//	
//
////	
////	public boolean isAccountBelongTo(Account account, String serviceId) {
////		boolean ret = false;
////		try {
////			List<PartnerAccount> partners = account.getPartnerInfo();
////			for(PartnerAccount partnerAccount : partners) {
////				if(partnerAccount.getServiceId().equals(serviceId)) {
////					ret = true;
////					break;
////				}
////			}
////		} catch(Exception ex) {
////			logger.error("isAccountBelongTo:: ex {}", ex.getMessage());
////		}
////		return ret;
////	}
////	
////	public boolean isOrderBelongTo(OrderBooking order, Account account) {
////		boolean result = false;
////		try {
////			String serviceId = order.getCreatedBy();
////			
////			boolean accountBelongTo = this.isAccountBelongTo(account, serviceId);
////			if(accountBelongTo) {
////				
////			}
////		} catch(Exception ex) {
////			
////		}
////		return result;
////	}
////
////	public boolean isOrderBelongToCurrentUser(OrderBooking order, Account account) {
////		boolean result = false;
////		try {
////			Account currentUser = this.currentUser();
////			result = isOrderBelongTo(order, account);
////		} catch(Exception ex) {
////			
////		}
////		return result;
////	}
////	
//
////	
////	public void reserveBox(String orderCode) {
////		
////	}
////	
////	public void releaseBox(Long boxId) throws OrderException {
////	}
//	
//	// Order Utils BEGIN
//	public OrderBooking findByOrderCodeOrWaybill(String orderCodeOrWaybill) {
//		OrderBooking orderBooking = this.orderBookingRepo.findByOrderCode(orderCodeOrWaybill);
//		if(orderBooking == null) {
//			List<OrderBooking> orders = this.orderBookingRepo.findByWaybillNumber(orderCodeOrWaybill);
//			if(orders != null && !orders.isEmpty()) {
//				orderBooking = orders.get(0);
//			}
//		}
//		return orderBooking;
//	}
//	// Order Utils END
//	
//	// Check Permission BEGIN

//	
//	public boolean checkAccountPermission(String serviceId) {
//		boolean hasPermission = false;
//		try {
//			Account account = accountService.findMe();
//			List<PartnerAccount> partnerAccounts = account.getPartnerInfo();
//			for(PartnerAccount partnerAccount : partnerAccounts) {
//				if(partnerAccount.getServiceId().equals(serviceId)) {
//					hasPermission = true;
//				}
//			}
//		} catch(Exception ex) {
//			logger.info("checkAccountPermission:: error {}", ex.getMessage());
//		}
//		logger.info("checkAccountPermission:: serviceId {} - hasPermission {}", hasPermission);
//		return hasPermission;
//	}
//	// Check Permission END
//	
//	// Order Status BEGIN
//	public boolean isOrderReserved(String orderCode) {
//		boolean result = false;
//		OrderBooking orderBooking = this.findByOrderCodeOrWaybill(orderCode);
//		BoxToken boxToken = this.getBoxToken(orderCode, BoxActionType.DROPOFF);
//		if(boxToken != null) {
//			result = true;
//		}
//		return result;
//	}
//	
//	public void notUsed(String orderCode) {
//		Account currentUser = this.currentUser();
//		this.notUsed(orderCode, currentUser.getUsername());
//	}
//	
//	public void notUsed(String orderCode, String updatedBy) {
//		secretKeyRepo.removeSecretKeyByOrderCode(orderCode);
//		boxService.notUsedOrder(orderCode);	
//		bookingService.changeBookingStatus(orderCode, 
//    			OrderStatus.BOX_BOOKING_NOT_USED, updatedBy, true);
//	}
//	// Order Status END
//	
//	// Locker Utils BEGIN
//	public BoxToken getBoxToken(String orderCode, BoxActionType tokenType) {
//		BoxToken boxToken = null;
//		List<BoxToken> boxTokens = this.boxTokenRepo.getBoxTokenByOrderCode(tokenType, orderCode);
//		if(boxTokens != null && !boxTokens.isEmpty()) {
//			boxToken = boxTokens.get(0);
//		}
//		return boxToken;
//	}
//
//	
//	public void overdue(String orderCode) {
//		orderService.overdueParcel(w.getOrderCode());
//	}
//	
//	public void cleanBox(Long boxId) {
//		Box box = this.boxRepo.findOne(boxId);
//		if(box != null) {
//			BoxGoodsStatus boxGoodsStatus = box.getBoxGoodsStatus();
//		}
//	}
//	
//	public Box findBoxOfOrder(String hubCode, String orderCode) {
//		Box ret = null;
//		try {
//			List<Box> boxes = this.boxRepo.findBoxByOrderCode(hubCode, orderCode);
//			if(boxes != null && !boxes.isEmpty()) {
//				ret = boxes.get(0);
//			}
//		} catch(Exception ex) {
//			
//		}
//		return ret;
//	}
//	// Locker Utils END
//	
//	// Pricing BEGIN
//	public BoxPricingWrapper getPartnerCustomerPricing(String templateName, OrderBooking orderBooking) {
//		String orderCode = orderBooking.getOrderCode();
//		
//		Box box = this.findBoxOfOrder(orderBooking.getDropOffHubCode(), orderCode);
//		
//		List<BoxPricingRule> pricingRules = this.boxPricingRuleService.getPricingRules(
//				templateName, BoxPricingType.PARTNER_RENT_BOX, box.getBoxSize());
//		
//		OrderReport rpt = reportService.retrieveReport(orderCode);
//		Date reservedDropOffDate = rpt.getReservedDropoffBoxTime();
//		
//		Date currentDate = new Date();
//		
//		long usedMinutes = DateUtil.getDifferenceMinutes(reservedDropOffDate, currentDate);
//		
//		BoxPricingWrapper ret = new BoxPricingWrapper();
//		ret.setUsedMinutes(usedMinutes);
//		
//		List<OvertimeWrapper> overtimeDetails = new ArrayList<>();
//		
//		Long total = 0l;
//		for(BoxPricingRule boxPricingRule : pricingRules) {
//			Long hourLimit = boxPricingRule.getHourLimit();
//			Long basePrice = boxPricingRule.getBasePrice();
//			
//			Long minuteLimits = hourLimit * 60;
//						
//			if(usedMinutes <= minuteLimits) {
//				total += basePrice;
//				usedMinutes -= minuteLimits;
//			}
//			
//			OvertimeWrapper ot = new OvertimeWrapper(hourLimit, basePrice);
//			overtimeDetails.add(ot);
//			
//			if(usedMinutes <= 0) {
//				break;
//			}
//		}
//		
//		ret.setTotalFee(total);
//		return ret;
//	}
//	
//	// Pricing END
//
//	
//	// Box Token BEGIN
//	public BoxTokenWrapper getOpenBoxToken(String serviceId, String orderCode, boolean checkPermission) {
//		BoxTokenWrapper ret = new BoxTokenWrapper();
//		
//		if(checkPermission) {
//			boolean hasPermission = this.checkAccountPermission(serviceId);
//			if(!hasPermission) {
//				return ret;
//			}
//		}
//		
//		OrderBooking orderBooking = this.orderBookingRepo.findByOrderCode(orderCode);
//		if(orderBooking != null && orderBooking.getCreatedBy().equals(serviceId)) {
//			OrderStatus orderStatus = orderBooking.getOrderStatus();
//			if(orderStatus == OrderStatus.BOX_BOOKING_SUBMITTED) {
//				ret = this.getBoxToken(serviceId, orderCode, BoxActionType.DROPOFF);
//			} else if(orderStatus == OrderStatus.BOX_BOOKING_AT_HUB_FOR_COLLECTION) {
//				ret = this.getBoxToken(serviceId, orderCode, BoxActionType.PICKUP);
//			}
//		}
//		return ret;
//	}
//	
//	private BoxTokenWrapper getBoxToken(String serviceId, String orderCode, BoxActionType tokenType) {
//		BoxTokenWrapper bt = new BoxTokenWrapper();
//		ExternalApiKey apiKey = this.apiKeyService.findByServiceId(serviceId);
//		if(apiKey != null) {
//			Boolean showToken = apiKey.getShowOtp();
//			if(showToken != null && showToken) {
//				List<BoxToken> tokens = this.boxTokenRepo.getBoxTokenByOrderCode(tokenType, orderCode);
//				if(tokens != null && !tokens.isEmpty()) {
//					BoxToken boxToken = tokens.get(0);
//					if(BoxActionType.DROPOFF.equals(tokenType)) {
//						SecretKey secretKey = this.secretKeyService.findByOrderCode(orderCode);
//						if(secretKey != null) {
//							bt.setToken(secretKey.getSecretKey());
//						}
//					} else if(BoxActionType.PICKUP.equals(tokenType)) {
//						bt.setToken(boxToken.getToken());
//						bt.setPhoneNumber(boxToken.getPhoneNumber());
//						bt.setActive(boxToken.isActive());
//					}
//				}
//			}
//		}
//		return bt;
//	}
//	// Box Token END
}