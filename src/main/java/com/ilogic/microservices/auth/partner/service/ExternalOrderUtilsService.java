package com.ilogic.microservices.auth.partner.service;

import java.lang.reflect.UndeclaredThrowableException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Calendar;
import java.util.Collections;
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

import com.google.protobuf.Api;
import com.ilogic.microservices.auth.asset.service.AssetService;
import com.ilogic.microservices.auth.model.Account;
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
import com.ilogic.microservices.auth.model.SubBox;
import com.ilogic.microservices.auth.model.VehicleType;
import com.ilogic.microservices.auth.model.asset.AssetType;
import com.ilogic.microservices.auth.model.audit.OrderTracking;
import com.ilogic.microservices.auth.model.common.SortingOption;
import com.ilogic.microservices.auth.model.external.ExternalApiKey;
import com.ilogic.microservices.auth.model.external.ExternalOrderBooking;
import com.ilogic.microservices.auth.model.external.ExternalOrderPartial;
import com.ilogic.microservices.auth.model.external.ExternalPartnerAccount;
import com.ilogic.microservices.auth.model.external.ExternalTrackingState;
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
import com.ilogic.microservices.auth.model.wrapper.OvertimeWrapperPartial;
import com.ilogic.microservices.auth.model.wrapper.ParcelWrapper;
import com.ilogic.microservices.auth.model.wrapper.PricingWrapper;
import com.ilogic.microservices.auth.model.wrapper.SpeedLinkResponseWrapper;
import com.ilogic.microservices.auth.repo.AccountRepo;
import com.ilogic.microservices.auth.repo.BoxRepo;
import com.ilogic.microservices.auth.repo.BoxTokenRepo;
import com.ilogic.microservices.auth.repo.HubRepo;
import com.ilogic.microservices.auth.repo.ParcelRepo;
import com.ilogic.microservices.auth.repo.externalapikey.ExternalPartnerAccountRepo;
import com.ilogic.microservices.auth.repo.externalorder.ExternalOrderBookingRepo;
import com.ilogic.microservices.auth.repo.operation.OrderReportRepo;
import com.ilogic.microservices.auth.repo.order.OrderBookingRepo;
import com.ilogic.microservices.auth.repo.order.PaymentMethodRepo;
import com.ilogic.microservices.auth.repo.pricing.BoxPricingRuleRepo;
import com.ilogic.microservices.auth.repo.route.LocationRepo;
import com.ilogic.microservices.auth.repo.route.RouteRepo;
import com.ilogic.microservices.auth.repo.secure.SecretKeyRepo;
import com.ilogic.microservices.auth.service.BoxTokenService;
import com.ilogic.microservices.auth.service.HubService;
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
public class ExternalOrderUtilsService {
	
	private static Logger logger = LoggerFactory.getLogger(ExternalOrderUtilsService.class);

	@PersistenceContext
	private EntityManager em;		
	
	@Autowired
	private OrderBookingRepo orderBookingRepo;
	
	@Autowired
	private ExternalAccountService externalAccountService;
	
	@Autowired
	private ExternalPartnerAccountRepo externalPartnerAccountRepo;
	
	@Autowired
	private ExternalApiKeyService externalApiKeyService;
	
	@Autowired
	private BoxTokenRepo boxTokenRepo;
	
	@Autowired
	private BoxTokenService boxTokenService;
	
	@Autowired
	private BoxRepo boxRepo;
	
	@Autowired
	private BookingService bookingService;
	
	@Autowired
	private SecretKeyRepo secretKeyRepo;
	
	@Autowired
	private OrderReportService orderReportService;
	
	@Autowired
	private OrderReportRepo orderReportRepo;
	
	@Autowired
	private HubService hubService;
	
	@Autowired
	private OrderTrackingService orderTrackingService;
	
	@Autowired
	private ExternalOrderBookingRepo externalOrderBookingRepo;
	
	public OrderBooking findByOrderCodeOrWaybill(String orderCodeOrWaybill) {
		OrderBooking orderBooking = this.orderBookingRepo.findByOrderCode(orderCodeOrWaybill);
		if(orderBooking == null) {
			List<OrderBooking> orders = this.orderBookingRepo.findByWaybillNumber(orderCodeOrWaybill);
			if(orders != null && !orders.isEmpty()) {
				orderBooking = orders.get(0);
			}
		}
		return orderBooking;
	}
	
	public List<OvertimeWrapper> overtimeOrders(String hubCode) throws OrderException {
		List<OvertimeWrapper> ret = new ArrayList<>();
		boolean authenticated = SecurityUtil.isAuthenticated();
		if(!authenticated) {
			logger.warn("overtimeOrders:: no permission {}", hubCode);
			throw new OrderException(AuthConstant.ERR_NOPERMISSION);
		}
		
		authenticated = false;
		String username = SecurityUtil.getCurrentUserName();
		ExternalPartnerAccount externalPartnerAccount = this.externalPartnerAccountRepo.findByUsername(username);
		if(externalPartnerAccount != null) {
			String collectOverdueType = externalPartnerAccount.getCollectOverdueType();
			if(collectOverdueType != null && !AuthConstant.PARTNER_COLLECT_OVERDUE_TYPE_ALL_HUB
					.equals(collectOverdueType)) {
				List<String> overdueHubCodes = externalPartnerAccount.getOverdueHubCodes();
				if(overdueHubCodes != null && overdueHubCodes.contains(hubCode)) {
					authenticated = true;
				}
			} else {
				authenticated = true;
			}
		}
		if(!authenticated) {
			logger.warn("overtimeOrders:: no permission over hub:: username {} - hubCode {}", username, hubCode);
			throw new OrderException(AuthConstant.ERR_NOPERMISSION);
		}
		
		String serviceId = this.externalAccountService.getServiceIdOfCurrentAccount();
		try {
			ExternalApiKey apiKey = this.externalApiKeyService.findByServiceId(serviceId);
			if (serviceId != null && !serviceId.isEmpty()) {
				String serviceName = apiKey.getServiceName();

				List<OrderType> orderTypes = Arrays.asList(OrderType.EXTERNAL_LEL, OrderType.DROP_OFF_BOX_BOOKING,
						OrderType.RETURN_BOX_BOOKING, OrderType.MULTI_ORDER_BOX_BOOKING);
				List<OrderStatus> orderStatuses = Arrays.asList(OrderStatus.BOX_BOOKING_DELIVERY_FAIL);

				List<OrderBooking> orderBookings = this.orderBookingRepo
						.findByOrderTypeAndOrderStatusAndCreatedByAndDropOffHubCode(orderTypes, orderStatuses, Arrays.asList(serviceId), hubCode);

				for (OrderBooking ob : orderBookings) {
					OvertimeWrapper otw = new OvertimeWrapper(serviceName, ob.getOrderCode(), ob.getOrderType(), ob.getPartnerWaybill());
					otw.setPartials(this.overtimeWraperPartials(ob.getOrderCode()));
					ret.add(otw);
				}
			} else {
				logger.info("overtimeOrders:: not found serviceId {} - ", serviceId);
			}
		} catch (Exception ex) {
			logger.error("overtimeOrders:: serviceId {} - error {}", serviceId, ex.getMessage());
		}
		logger.info("overtimeOrders:: serviceId {} - hubCode {} - ret {}", serviceId, hubCode, ret.size());
		return ret;
	}
	
	private List<OvertimeWrapperPartial> overtimeWraperPartials(String orderCode) {
		List<OvertimeWrapperPartial> ret = new ArrayList<>();
		try {
			ExternalOrderBooking externalOrderBooking = this.externalOrderBookingRepo.findByOrderCodeWithPartials(orderCode);
			List<ExternalOrderPartial> partials = externalOrderBooking.getPartials();
			for(ExternalOrderPartial partial : partials) {
				ret.add(new OvertimeWrapperPartial(partial.getWaybill()));
			}
		} catch(Exception ex) {
			logger.error("overtimeWraperPartials:: orderCode {} - error {}", orderCode, ex.getMessage());
		}
		logger.error("overtimeWraperPartials:: orderCode {} - ret.size {}", orderCode, ret.size());
		return ret;
	}
	
	public boolean releaseOrder(String orderCode) {
		Boolean result = false;
		String serviceId = this.externalAccountService.getServiceIdOfCurrentAccount();
		if(serviceId != null) {
			List<BoxToken> dtl = boxTokenRepo.getBoxTokenByOrderCode(
					BoxActionType.PICKUP, orderCode);
			for (BoxToken boxToken : dtl) {
				OrderBooking orderBooking = boxToken.getOrder(); 
				if(serviceId.equals(orderBooking.getCreatedBy()) 
						&& boxToken.getBoxTokenType() == BoxActionType.PICKUP) {
					boxTokenService.deactivateBoxToken(boxToken, serviceId);
					bookingService.changeBookingStatus(orderCode, 
							OrderStatus.BOX_BOOKING_DELIVERED, serviceId, false);
					
//					secretKeyRepo.removeSecretKeyByOrderCode(orderCode);
//					Box box = boxToken.getBox();
//					box.setBoxGoodsStatus(BoxGoodsStatus.NOTHING);
//					box.getSubBoxes().clear();
//					box = boxRepo.save(box);
					// Clean up secret key
					result = true;
				}
			}
		}
		return result;
	}
	
	
	public Boolean reactivateNotUsedOrder(String orderCode) 
			throws BoxException, UndeclaredThrowableException, OrderException {
		//Check existed of Tracking Order
		logger.info("reactivateNotUsedOrder:: orderCode {}", orderCode);
		
		OrderReport rpt = this.orderReportService.retrieveReport(orderCode);
		OrderBooking ord = this.orderBookingRepo.findByOrderCode(orderCode);
		
		if(ord == null) {
			logger.error("reactivateNotUsedOrder:: not found order {}", orderCode);
			throw new BoxException(AuthConstant.ERR_ORDER_NOT_FOUND);
		}
		
		OrderStatus orderStatus = ord.getOrderStatus();
		if(orderStatus != OrderStatus.BOX_BOOKING_NOT_USED) {
			logger.error("reactivateNotUsedOrder:: invalid order status:: expected {} - current {}", 
					OrderStatus.BOX_BOOKING_NOT_USED, orderStatus);
			throw new BoxException(AuthConstant.ERR_ORDER_INVALID_STATUS);
		}
		
		String hubCode = ord.getDropOffHubCode();
		// reserve box
		ParcelDimension parcelSize = ord.getParcelSize();				
		Box box = hubService.reserveRandomBox(hubCode, parcelSize, true);				
		if (box == null) {
			logger.error("reactivateNotUsedOrder:: no box available:: orderCode {} - parcelSize {}", 
					orderCode, parcelSize);
			throw new BoxException(AuthConstant.ERR_NO_BOX_AVAILABLE);
		}
//		keyService.generateSecretKey(secretKeyLength, booking.getOrderCode());
		
		// Link reserved box & order
		hubService.reserveSubBoxForOrder(hubCode, box, ord);

		// update order report
		Date current = new Date();
		rpt.setReservedDropoffBoxTime(current);
		rpt.setPutDropoffBoxTime(null);
		this.orderReportRepo.save(rpt);
		
		// update order status
		ord.setOrderStatus(OrderStatus.BOX_BOOKING_SUBMITTED);
		this.orderBookingRepo.save(ord);
		
		this.orderTrackingService.track(ord, null, null, null);
		
		return true;
	}
	
//	public List<BoxToken> filterBoxUsageHistory(Long boxId,
//			int page, int size) {
//		final CriteriaBuilder cb = em.getCriteriaBuilder();
//		final CriteriaQuery<BoxToken> query = cb.createQuery(BoxToken.class);
//		final Root<BoxToken> root = query.from(BoxToken.class);
//		final Join<BoxToken, Box> box = root.join("box");
//		
//		List<Predicate> conditions = new ArrayList<Predicate>();
//		conditions.add(cb.equal(box.get("id"), boxId));
//		
////		if (fromDate != null) {
////			conditions.add(cb.greaterThanOrEqualTo(root.<Date> get("created"),
////					DateUtil.beginOfDay(fromDate)));
////		}
////		if (toDate != null) {
////			conditions.add(cb.lessThanOrEqualTo(root.<Date> get("created"),
////					DateUtil.endOfDay(toDate)));
////		}
////		if ((orderCodes != null) && (orderCodes.size() > 0)) {
////			conditions.add(root.get("orderCode").in(orderCodes));
////		}		
////		if ((orderTypes != null) && (orderTypes.size() > 0)) {
////			conditions.add(root.get("orderType").in(orderTypes));
////		}
////		if ((statuses != null) && (statuses.size() > 0)) {
////			conditions.add(root.get("orderStatus").in(statuses));
////		}	
////		
////		if (!StringUtils.isEmpty(keyword)) {
////			keyword = "%" + keyword.trim() + "%";			
////			conditions.add(cb.or(cb.like(root.get("orderCode"), keyword),
////					             cb.like(root.get("partnerWaybill"), keyword),
////					             cb.like(root.get("dropOffHubCode"), keyword)));
////		}
////		
////		if (sortingOption != null) {
////			switch (sortingOption) {
////			case ORDER_DESC:
////				query.select(root).distinct(true)
////					.where(cb.and(conditions.toArray(new Predicate[0]))).orderBy(
////						cb.desc(root.get("orderCode")));
////				break;
////			case DELIVERY_TIME_DESC:
////				query.select(root).distinct(true)
////					.where(cb.and(conditions.toArray(new Predicate[0]))).orderBy(
////						cb.desc(root.get("delivered")));
////				break;
////			default: // Recently updated orders
////				query.select(root).distinct(true)
////					.where(cb.and(conditions.toArray(new Predicate[0]))).orderBy(
////						cb.desc(root.get("updated")));
////				break;			
////			}
////		} else { // Recently created orders
////			query.select(root).distinct(true)
////				.where(cb.and(conditions.toArray(
////					new Predicate[0]))).orderBy(cb.desc(root.get("created")));
////		}
//
//		query.select(root).where(cb.and(conditions.toArray(
//			new Predicate[0]))).orderBy(cb.desc(root.get("id")));
//		
//		if ((page >= 0) && (size > 0)) { 
//			return em.createQuery(query)
//					.setFirstResult((page) * size).setMaxResults(size)
//					.getResultList();
//		} else { // Get all
//			return em.createQuery(query).getResultList();
//		}
//	}
}