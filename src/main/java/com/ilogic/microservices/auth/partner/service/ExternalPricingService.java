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
import com.ilogic.microservices.auth.model.external.ExternalHubProfileType;
import com.ilogic.microservices.auth.model.external.ExternalOrderBooking;
import com.ilogic.microservices.auth.model.external.ExternalOrderPartial;
import com.ilogic.microservices.auth.model.external.ExternalPartnerHubProfile;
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
import com.ilogic.microservices.auth.model.wrapper.ParcelWrapper;
import com.ilogic.microservices.auth.model.wrapper.PricingWrapper;
import com.ilogic.microservices.auth.model.wrapper.SpeedLinkResponseWrapper;
import com.ilogic.microservices.auth.repo.AccountRepo;
import com.ilogic.microservices.auth.repo.BoxRepo;
import com.ilogic.microservices.auth.repo.BoxTokenRepo;
import com.ilogic.microservices.auth.repo.HubRepo;
import com.ilogic.microservices.auth.repo.ParcelRepo;
import com.ilogic.microservices.auth.repo.externalapikey.ExternalPartnerHubProfileRepo;
import com.ilogic.microservices.auth.repo.order.OrderBookingRepo;
import com.ilogic.microservices.auth.repo.order.PaymentMethodRepo;
import com.ilogic.microservices.auth.repo.pricing.BoxPricingRuleRepo;
import com.ilogic.microservices.auth.repo.route.LocationRepo;
import com.ilogic.microservices.auth.repo.route.RouteRepo;
import com.ilogic.microservices.auth.repo.secure.SecretKeyRepo;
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
public class ExternalPricingService {
	
	private static Logger logger = LoggerFactory.getLogger(ExternalPricingService.class);

	@PersistenceContext
	private EntityManager em;		
	
	@Autowired
	private OrderBookingRepo orderBookingRepo;
	
	@Autowired
	private ExternalBoxTokenUtilsService externalBoxTokenUtilsService;
	
	@Autowired
	private BoxPricingRuleService boxPricingRuleService;
	
	@Autowired
	private OrderReportService orderReportService;
	
	@Autowired
	private ExternalPartnerHubProfileRepo externalPartnerHubProfileRepo;
	
	@Autowired
	private Gson gs;
	
	public ExternalPartnerHubProfile getPartnerInstantOrderConfig(String serviceId, String hubCode) {
		ExternalPartnerHubProfile ret = null;
		List<ExternalPartnerHubProfile> configs = this.externalPartnerHubProfileRepo.findByHubCode(serviceId, ExternalHubProfileType.INSTANT_ORDER_CONFIG, hubCode);
		if(configs != null && !configs.isEmpty()) {
			ret = configs.get(0);
		}
		logger.info("getPartnerInstantOrderConfig:: serviceId {} - hubCode {} - ret {}", 
				serviceId, hubCode, this.gs.toJson(ret));
		return ret;
	}
	
	public BoxPricingWrapper getPartnerCustomerPricing(String templateName, String orderCode) {
		return this.getPartnerCustomerPricing(templateName, this.orderBookingRepo.findByOrderCode(orderCode));
	}
	
	public BoxPricingWrapper getPartnerCustomerPricing(String templateName, OrderBooking orderBooking) {
		String orderCode = orderBooking.getOrderCode();

		Box box = this.externalBoxTokenUtilsService.findBoxOfOrder(orderBooking.getDropOffHubCode(), orderCode);

		List<BoxPricingRule> pricingRules = this.boxPricingRuleService.getPricingRules(templateName,
				BoxPricingType.PARTNER_CUSTOMER_RENT_BOX, box.getBoxSize());

		OrderReport rpt = orderReportService.retrieveReport(orderCode);
		Date from = null;
//		from = rpt.getReservedDropoffBoxTime();
		from = rpt.getPutDropoffBoxTime();
		
		Date currentDate = new Date();

		long usedMinutes = DateUtil.getDifferenceMinutes(from, currentDate);

		BoxPricingWrapper ret = new BoxPricingWrapper();
		ret.setUsedMinutes(usedMinutes);

		List<OvertimeWrapper> overtimeDetails = new ArrayList<>();

		logger.info("getPartnerCustomerPricing:: templateName {} - orderCode {} - totaUsedMinutes {}", 
				templateName, orderCode, usedMinutes);
		
		Long total = 0l;
		for (BoxPricingRule boxPricingRule : pricingRules) {
			Long hourLimit = boxPricingRule.getHourLimit();
			Long basePrice = boxPricingRule.getBasePrice();

			Long minuteLimits = hourLimit * 60;

//			if (usedMinutes <= minuteLimits) {
				total += basePrice;
				usedMinutes -= minuteLimits;
//			}

			OvertimeWrapper ot = new OvertimeWrapper(hourLimit, basePrice);
			overtimeDetails.add(ot);

			logger.info("getPartnerCustomerPricing:: templateName {} - orderCode {} - total {} - usedMinutes {}", 
					templateName, orderCode, total, usedMinutes);
			
			if (usedMinutes <= 0) {
				break;
			}
		}

		ret.setTotalFee(total);
		ret.setOvertimeDetail(overtimeDetails);
		if(total > 0) {
			ret.setMakePayment(true);
		}
		logger.info("getPartnerCustomerPricing:: templateName {} - orderCode {} - totaUsedMinutes {} - ret {}", 
				templateName, orderCode, usedMinutes, this.gs.toJson(ret));
		return ret;
	}
}