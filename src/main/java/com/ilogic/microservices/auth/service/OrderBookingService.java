package com.ilogic.microservices.auth.service;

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
import org.springframework.security.core.userdetails.UsernameNotFoundException;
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
import com.ilogic.microservices.auth.model.external.ExternalOrderBooking;
import com.ilogic.microservices.auth.model.external.ExternalOrderPartial;
import com.ilogic.microservices.auth.model.external.ExternalPaymentRule;
import com.ilogic.microservices.auth.model.external.wrapper.ExternalBoxBookingWrapper;
import com.ilogic.microservices.auth.model.external.wrapper.ExternalOrderPartialPaymentWrapper;
import com.ilogic.microservices.auth.model.external.wrapper.ExternalOrderPartialWrapper;
import com.ilogic.microservices.auth.model.external.wrapper.ExternalOrderWrapper;
import com.ilogic.microservices.auth.model.external.wrapper.ExternalPaymentDetailWrapper;
import com.ilogic.microservices.auth.model.external.wrapper.ExternalPaymentRuleWrapper;
import com.ilogic.microservices.auth.model.offer.Offer;
import com.ilogic.microservices.auth.model.offer.OfferAccountDetail;
import com.ilogic.microservices.auth.model.offer.OfferEntity;
import com.ilogic.microservices.auth.model.order.GoodsCategory;
import com.ilogic.microservices.auth.model.order.GoodsProperty;
import com.ilogic.microservices.auth.model.order.MileInfo;
import com.ilogic.microservices.auth.model.order.MileStatus;
import com.ilogic.microservices.auth.model.order.OrderBooking;
import com.ilogic.microservices.auth.model.order.Parcel;
import com.ilogic.microservices.auth.model.order.ParcelDimension;
import com.ilogic.microservices.auth.model.payment.PaymentMethod;
import com.ilogic.microservices.auth.model.payment.PaymentType;
import com.ilogic.microservices.auth.model.pricing.BoxPricingRule;
import com.ilogic.microservices.auth.model.pricing.BoxPricingType;
import com.ilogic.microservices.auth.model.pricing.MileType;
import com.ilogic.microservices.auth.model.pricing.SpecialPricingRule;
import com.ilogic.microservices.auth.model.report.PaymentDetailReport;
import com.ilogic.microservices.auth.model.route.Location;
import com.ilogic.microservices.auth.model.route.Route;
import com.ilogic.microservices.auth.model.secure.SecretKey;
import com.ilogic.microservices.auth.model.stamp.Stamp;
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
import com.ilogic.microservices.auth.model.wrapper.ParcelWrapper;
import com.ilogic.microservices.auth.model.wrapper.PricingWrapper;
import com.ilogic.microservices.auth.model.wrapper.SpeedLinkResponseWrapper;
import com.ilogic.microservices.auth.repo.AccountRepo;
import com.ilogic.microservices.auth.repo.BoxRepo;
import com.ilogic.microservices.auth.repo.BoxTokenRepo;
import com.ilogic.microservices.auth.repo.HubRepo;
import com.ilogic.microservices.auth.repo.ParcelRepo;
import com.ilogic.microservices.auth.repo.audit.OrderTrackingRepo;
import com.ilogic.microservices.auth.repo.externalorder.ExternalOrderBookingRepo;
import com.ilogic.microservices.auth.repo.externalorder.ExternalPaymentRuleRepo;
import com.ilogic.microservices.auth.repo.order.OrderBookingRepo;
import com.ilogic.microservices.auth.repo.order.PaymentMethodRepo;
import com.ilogic.microservices.auth.repo.route.LocationRepo;
import com.ilogic.microservices.auth.repo.route.RouteRepo;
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

@RefreshScope
@Service
public class OrderBookingService {
	// The logger
	private static Logger logger = LoggerFactory
			.getLogger(OrderBookingService.class);

	@PersistenceContext
	private EntityManager em;		
	
	@Autowired
	RevertPartnerService revertService;
	
	@Autowired
	ExternalApiKeyService apiKeyService;
	
	@Autowired
	OrderReportService orderReportService;
	
	@Autowired
	ExternalOrderBookingService externalOrderBookingService;
	
	@Autowired
	ExternalOrderBookingRepo externalOrderBookingRepo;
	
	@Autowired 
	BookingService bookingService;
	
	@Autowired 
	ParcelService parcelService;
	
	@Autowired
	private DispatchingService dispatchingService;
	
	@Autowired
	private SecretKeyService secretKeyService;
	
	@Autowired
	private BoxPricingRuleService boxPricingService;

	@Autowired
	private LocationRepo locationRepo;
	
	@Autowired
	private OrderTrackingRepo orderTrackingRepo;

	@Autowired
	private ResourceLoader resourceLoader;

	@Autowired
	private LocaleMessageService msgService;

	@Autowired
	private AssetService assetService;

	@Autowired
	private AccountService accountService;

	@Autowired
	private ContactService contactService;

	@Autowired
	private LocationService locationService;

	@Autowired
	private GoodsService goodsService;

	@Autowired
	private FOPricingService foPricingService;

	@Autowired
	private SOPricingService soPricingService;

	@Autowired
	private SEOPricingService seoPricingService;

	@Autowired
	private KeyService keyService;

	@Autowired
	private PricingRuleService pricingRuleService;

	@Autowired
	private OrderBookingRepo orderBookingRepo;

	@Autowired
	private PaymentMethodRepo paymentMethodRepo;

	@Autowired
	private PaymentExecutionService paymentExecutionService;

	@Autowired
	private ParcelRepo parcelRepo;

	@Autowired
	private RestUtil restUtil;

	@Autowired
	private SocketService socketService;

	@Autowired
	private ThreadPoolTaskExecutor executor;

	@Autowired
	private BoxTokenService boxTokenService;

	@Autowired
	private BoxTokenRepo boxTokenRepo;

	@Autowired
	private HubService hubService;

	@Autowired
	private StampService stampService;

	@Autowired
	AccountRepo accountRepo;

	@Autowired
	MileInfoService mileInfoService;

	@Autowired
	OrderTrackingService trackingService;

	@Autowired
	RouteService routeService;

	@Autowired
	RouteRepo routeRepo;

	@Autowired
	BoxRepo boxRepo;
	
	@Autowired
	DistrictService districtService;

	@Autowired
	BoxService boxService;
	
	@Autowired
	OfferService offerService;
	
	@Autowired
	private ExternalPaymentRuleRepo ExternalPaymentRuleRepo;
	
	@Value("${order.mailGroup}")
	private String orderMailGroup;

	@Value("${website.domain}")
	private String websiteDomain;
	
	@Value("${fo.option}")
	private boolean foOption;
	
	@Value("${so.option}")
	private boolean soOption;

	@Value("${so.lastmile.boundary.km}")
	private double lastmileKm;

	@Value("${order.pending.limited.time:3}")
	private int pendingLimitedTime;
	
	@Value("${soeo.scheduledDispatch.minutes:30}")
	private long scheduledDispatch;
	
	@Value("${box.deliver.default.hours:12}")
	private long deliverToBoxHourLimit;
	
	@Value("${secretKey.length}")
	private int secretKeyLength;
	
    @Value("${payment.orders.refund.enabled}")
	private boolean enabledRefund;
	
	@Value("${payment.orders.refund.message}")
	private String refundMessage;

	private List<OrderStatus> customerFOStatuses;
	private List<OrderStatus> driverFOStatuses;
	private List<OrderStatus> systemFOStatuses;
	private List<OrderStatus> operatorFOStatuses;
	private List<OrderStatus> manualHubberFOStatuses;

	private List<OrderStatus> driverPOStatuses;
	
	private List<OrderStatus> customerSOStatuses;
	private List<OrderStatus> driverSOStatuses;
	private List<OrderStatus> sortingSOStatuses;
	private List<OrderStatus> linehaulSOStatuses;
	private List<OrderStatus> shuttleSOStatuses;
	private List<OrderStatus> systemSOStatuses;
	private List<OrderStatus> operatorSOStatuses;
	private List<OrderStatus> manualHubberSOStatuses;

	private List<OrderStatus> customerEOStatuses;
	private List<OrderStatus> driverEOStatuses;
	private List<OrderStatus> sortingEOStatuses;
	private List<OrderStatus> linehaulEOStatuses;
	private List<OrderStatus> shuttleEOStatuses;
	private List<OrderStatus> systemEOStatuses;
	private List<OrderStatus> operatorEOStatuses;
	private List<OrderStatus> manualHubberEOStatuses;

	private List<OrderStatus> deliveredStatuses;

	private List<OrderStatus> refundStatuses;
	private List<OrderStatus> pickupAcceptedStatuses;
	private List<OrderStatus> atHubForCollectionStatuses;
	
	private List<OrderStatus> returniLogicStatuses;
	
	@Autowired
	private HubRepo hubRepo;

	private ConcurrentMap<String, OrderStatus> lockedOrders = new ConcurrentHashMap<String, OrderStatus>();

	@Autowired
	private AccountRewardService accountRewardService;
	
	@Autowired
	private ExternalPartnerApiService externalPartnerApiService;
	
	public OrderBookingService() {
		returniLogicStatuses = Arrays.asList(
				OrderStatus.FO_RETURNED_TO_ILOGIC,
				OrderStatus.SO_RETURNED_TO_ILOGIC,
				OrderStatus.EO_RETURNED_TO_ILOGIC);
		deliveredStatuses = Arrays.asList(OrderStatus.FO_DELIVERED, OrderStatus.FO_DELIVERED_BY_ILOGIC, 
				OrderStatus.SO_DELIVERED, OrderStatus.SO_DELIVERED_BY_ILOGIC, 
				OrderStatus.EO_DELIVERED, OrderStatus.EO_DELIVERED_BY_ILOGIC );
		// List of order status that will be notified to Customer
		customerFOStatuses = Arrays.asList(OrderStatus.FO_ACCEPTED,
				OrderStatus.FO_REJECTED_BY_SHIPPER,
				OrderStatus.FO_REJECTED_BY_SYSTEM,
				OrderStatus.FO_AT_HUB_FOR_COLLECTION, OrderStatus.FO_DELIVERED,
				OrderStatus.FO_DELIVERY_FAIL, OrderStatus.FO_AT_HUB_FOR_RETURN,
				OrderStatus.FO_COLLECTED_BY_ILOGIC,
				OrderStatus.FO_RETURNED_TO_ILOGIC,
				OrderStatus.FO_RETURNED_TO_SENDER,
				OrderStatus.FO_DELIVERED_BY_ILOGIC, OrderStatus.FO_DISPOSED );

		customerSOStatuses = Arrays.asList(OrderStatus.SO_REJECTED_BY_SYSTEM,
				OrderStatus.SO_REJECTED_BY_SHIPPER,
				OrderStatus.SO_PICKUP_ACCEPTED,
				OrderStatus.SO_AT_HUB_WAITING_FOR_COLLECT,
				OrderStatus.SO_DELIVERED, OrderStatus.SO_DELIVERED_BY_ILOGIC,
				OrderStatus.SO_DELIVERY_FAIL, OrderStatus.SO_RETURNED_TO_HUB,
				OrderStatus.SO_RETURNED_TO_SENDER,
				OrderStatus.SO_COLLECTED_BY_ILOGIC,
				OrderStatus.SO_RETURNED_TO_ILOGIC, OrderStatus.SO_DISPOSED );

		customerEOStatuses = Arrays.asList(OrderStatus.EO_REJECTED_BY_SYSTEM,
				OrderStatus.EO_REJECTED_BY_SHIPPER,
				OrderStatus.EO_PICKUP_ACCEPTED,
				OrderStatus.EO_AT_HUB_WAITING_FOR_COLLECT,
				OrderStatus.EO_DELIVERED, OrderStatus.EO_DELIVERED_BY_ILOGIC,
				OrderStatus.EO_DELIVERY_FAIL, OrderStatus.EO_RETURNED_TO_HUB,
				OrderStatus.EO_RETURNED_TO_SENDER,
				OrderStatus.EO_COLLECTED_BY_ILOGIC,
				OrderStatus.EO_RETURNED_TO_ILOGIC, OrderStatus.EO_DISPOSED);

		driverFOStatuses = Arrays.asList(OrderStatus.FO_ACCEPTED,
				OrderStatus.FO_REJECTED_BY_SHIPPER, OrderStatus.FO_WITH_RIDER,
				OrderStatus.FO_IN_DELIVERY,
				OrderStatus.FO_AT_HUB_FOR_COLLECTION, OrderStatus.FO_DELIVERED,
				OrderStatus.FO_DELIVERY_FAIL,
				// OrderStatus.FO_AT_HUB_FOR_RETURN,
				OrderStatus.FO_RETURNED_TO_ILOGIC,
				OrderStatus.FO_RETURNED_TO_SENDER );

		driverSOStatuses = Arrays.asList(OrderStatus.SO_PICKUP_ACCEPTED,
				OrderStatus.SO_ACCEPTED, OrderStatus.SO_REJECTED_BY_SHIPPER,
				OrderStatus.SO_IN_DELIVERY, OrderStatus.SO_DELIVERED,
				OrderStatus.SO_DELIVERY_FAIL, OrderStatus.SO_WITH_DRIVER,
				OrderStatus.SO_WITH_PICKUP, OrderStatus.SO_WITH_SHUTTLE,
				OrderStatus.SO_WITH_SORTING, OrderStatus.SO_WITH_LINEHAUL,
				OrderStatus.SO_RETURNED_TO_SENDER,
				OrderStatus.SO_RETURNED_TO_ILOGIC,
				OrderStatus.SO_RETURNED_TO_HUB, OrderStatus.SO_LOST_DRIVER,
				OrderStatus.SO_LOST_LINEHAUL, OrderStatus.SO_LOST_PICKUP,
				OrderStatus.SO_LOST_SHUTTLE);

		driverEOStatuses = Arrays.asList(OrderStatus.EO_PICKUP_ACCEPTED,
				OrderStatus.EO_ACCEPTED, OrderStatus.EO_REJECTED_BY_SHIPPER,
				OrderStatus.EO_IN_DELIVERY, OrderStatus.EO_DELIVERED,
				OrderStatus.EO_DELIVERY_FAIL, OrderStatus.EO_WITH_DRIVER,
				OrderStatus.EO_WITH_PICKUP, OrderStatus.EO_WITH_SHUTTLE,
				OrderStatus.EO_WITH_SORTING, OrderStatus.EO_WITH_LINEHAUL,
				OrderStatus.EO_RETURNED_TO_SENDER,
				OrderStatus.EO_RETURNED_TO_ILOGIC,
				OrderStatus.EO_RETURNED_TO_HUB, OrderStatus.EO_LOST_DRIVER,
				OrderStatus.EO_LOST_LINEHAUL, OrderStatus.EO_LOST_PICKUP,
				OrderStatus.EO_LOST_SHUTTLE);

		driverPOStatuses = Arrays.asList(OrderStatus.PO_ACCEPTED,
				OrderStatus.PO_REJECTED_BY_SHIPPER, OrderStatus.PO_WITH_RIDER,
				OrderStatus.PO_IN_DELIVERY,
				OrderStatus.PO_AT_HUB_FOR_COLLECTION, OrderStatus.PO_DELIVERED,
				OrderStatus.PO_DELIVERY_FAIL,
				// OrderStatus.FO_AT_HUB_FOR_RETURN,
				OrderStatus.PO_RETURNED_TO_ILOGIC,
				OrderStatus.PO_RETURNED_TO_SENDER );
		
		sortingSOStatuses = Arrays.asList(OrderStatus.SO_WITH_SORTING,
				OrderStatus.SO_WITH_LINEHAUL, OrderStatus.SO_LOST_SORTING);

		sortingEOStatuses = Arrays.asList(OrderStatus.EO_WITH_SORTING,
				OrderStatus.EO_WITH_LINEHAUL, OrderStatus.EO_LOST_SORTING);

		linehaulSOStatuses = Arrays.asList(OrderStatus.SO_WITH_SORTING,
				OrderStatus.SO_WITH_LINEHAUL, OrderStatus.SO_LOST_LINEHAUL);

		linehaulEOStatuses = Arrays.asList(OrderStatus.EO_WITH_SORTING,
				OrderStatus.EO_WITH_LINEHAUL, OrderStatus.EO_LOST_LINEHAUL);

		shuttleSOStatuses = Arrays.asList(OrderStatus.SO_WITH_SHUTTLE,
				OrderStatus.SO_LOST_SHUTTLE);

		shuttleEOStatuses = Arrays.asList(OrderStatus.EO_WITH_SHUTTLE,
				OrderStatus.EO_LOST_SHUTTLE );

		systemFOStatuses = Arrays.asList(OrderStatus.FO_DISPATCHED,
				OrderStatus.FO_DISPATCHED_FAIL,
				OrderStatus.FO_REJECTED_BY_SYSTEM);
		
		systemSOStatuses = Arrays.asList(OrderStatus.SO_PICKUP_DISPATCHED,
				OrderStatus.SO_PICKUP_DISPATCHED_FAIL,
				OrderStatus.SO_DISPATCHED, OrderStatus.SO_DISPATCHED_FAIL,
				OrderStatus.SO_REJECTED_BY_SYSTEM);
		
		systemEOStatuses = Arrays.asList(OrderStatus.EO_PICKUP_DISPATCHED,
				OrderStatus.EO_PICKUP_DISPATCHED_FAIL,
				OrderStatus.EO_DISPATCHED, OrderStatus.EO_DISPATCHED_FAIL,
				OrderStatus.EO_REJECTED_BY_SYSTEM );

		operatorFOStatuses = Arrays.asList(OrderStatus.FO_CANCELLED,
				OrderStatus.FO_REJECTED_BY_SHIPPER, // B2CPD-266
				OrderStatus.FO_DISPATCHED, OrderStatus.FO_WITH_RIDER,
				OrderStatus.FO_IN_DELIVERY, OrderStatus.FO_DELIVERED,
				OrderStatus.FO_DELIVERED_BY_ILOGIC,
				OrderStatus.FO_DELIVERY_FAIL, OrderStatus.FO_AT_HUB,
				OrderStatus.FO_AT_HUB_FOR_COLLECTION,
				OrderStatus.FO_AT_HUB_FOR_RETURN,
				OrderStatus.FO_RETURNED_TO_ILOGIC,
				OrderStatus.FO_RETURNED_TO_SENDER, OrderStatus.FO_LOST,
				OrderStatus.FO_LOST_CONFIRMED, OrderStatus.FO_FOUND,
				OrderStatus.FO_DISPOSED);
		
		operatorSOStatuses = Arrays.asList(OrderStatus.SO_CANCELLED,
				OrderStatus.SO_REJECTED_BY_SHIPPER, // B2CPD-266
				OrderStatus.SO_PICKUP_DISPATCHED, OrderStatus.SO_DISPATCHED,
				OrderStatus.SO_WITH_PICKUP,
				OrderStatus.SO_WITH_HUB_FOR_SHUTTLE,
				OrderStatus.SO_WITH_SHUTTLE, OrderStatus.SO_WITH_LINEHAUL,
				OrderStatus.SO_WITH_SORTING, OrderStatus.SO_WITH_DRIVER,
				OrderStatus.SO_IN_DELIVERY, OrderStatus.SO_DELIVERED,
				OrderStatus.SO_DELIVERED_BY_ILOGIC,
				OrderStatus.SO_DELIVERY_FAIL, OrderStatus.SO_RETURNED_TO_HUB,
				OrderStatus.SO_RETURNED_TO_ILOGIC,
				OrderStatus.SO_RETURNED_TO_SENDER, OrderStatus.SO_LOST_PICKUP,
				OrderStatus.SO_LOST_DRIVER, OrderStatus.SO_LOST_HUB,
				OrderStatus.SO_LOST_SHUTTLE, OrderStatus.SO_LOST_LINEHAUL,
				OrderStatus.SO_LOST_SORTING, OrderStatus.SO_FOUND,
				OrderStatus.SO_DISPOSED);
		
		operatorEOStatuses = Arrays.asList(OrderStatus.EO_CANCELLED,
				OrderStatus.EO_REJECTED_BY_SHIPPER, // B2CPD-266
				OrderStatus.EO_PICKUP_DISPATCHED, OrderStatus.EO_DISPATCHED,
				OrderStatus.EO_WITH_PICKUP,
				OrderStatus.EO_WITH_HUB_FOR_SHUTTLE,
				OrderStatus.EO_WITH_SHUTTLE, OrderStatus.EO_WITH_LINEHAUL,
				OrderStatus.EO_WITH_SORTING, OrderStatus.EO_WITH_DRIVER,
				OrderStatus.EO_IN_DELIVERY, OrderStatus.EO_DELIVERED,
				OrderStatus.EO_DELIVERED_BY_ILOGIC,
				OrderStatus.EO_DELIVERY_FAIL, OrderStatus.EO_RETURNED_TO_HUB,
				OrderStatus.EO_RETURNED_TO_ILOGIC,
				OrderStatus.EO_RETURNED_TO_SENDER, OrderStatus.EO_LOST_PICKUP,
				OrderStatus.EO_LOST_DRIVER, OrderStatus.EO_LOST_HUB,
				OrderStatus.EO_LOST_SHUTTLE, OrderStatus.EO_LOST_LINEHAUL,
				OrderStatus.EO_LOST_SORTING, OrderStatus.EO_FOUND,
				OrderStatus.EO_DISPOSED );

		manualHubberFOStatuses = Arrays.asList(// OrderStatus.FO_IN_DELIVERY,
				OrderStatus.FO_SUBMITTED, OrderStatus.FO_AT_HUB,
				OrderStatus.FO_AT_HUB_FOR_COLLECTION, OrderStatus.FO_DELIVERED,
				OrderStatus.FO_DELIVERY_FAIL, OrderStatus.FO_AT_HUB_FOR_RETURN,
				OrderStatus.FO_RETURNED_TO_SENDER, OrderStatus.FO_LOST,
				OrderStatus.FO_FOUND );
		
		manualHubberSOStatuses = Arrays.asList(OrderStatus.SO_SUBMITTED,
				OrderStatus.SO_AT_HUB,
				OrderStatus.SO_AT_HUB_WAITING_FOR_COLLECT,
				OrderStatus.SO_DELIVERED, OrderStatus.SO_DELIVERY_FAIL,
				OrderStatus.SO_RETURNED_TO_SENDER,
				OrderStatus.SO_RETURNED_TO_HUB,
				OrderStatus.SO_RETURNED_TO_ILOGIC,
				OrderStatus.SO_WITH_LINEHAUL, OrderStatus.SO_WITH_SORTING,
				OrderStatus.SO_LOST_HUB, OrderStatus.SO_LOST_SORTING,
				OrderStatus.SO_LOST_LINEHAUL, OrderStatus.SO_FOUND );
		
		manualHubberEOStatuses = Arrays.asList(OrderStatus.EO_SUBMITTED,
				OrderStatus.EO_AT_HUB,
				OrderStatus.EO_AT_HUB_WAITING_FOR_COLLECT,
				OrderStatus.EO_DELIVERED, OrderStatus.EO_DELIVERY_FAIL,
				OrderStatus.EO_RETURNED_TO_SENDER,
				OrderStatus.EO_RETURNED_TO_HUB,
				OrderStatus.EO_RETURNED_TO_ILOGIC,
				OrderStatus.EO_WITH_LINEHAUL, OrderStatus.EO_WITH_SORTING,
				OrderStatus.EO_LOST_HUB, OrderStatus.EO_LOST_SORTING,
				OrderStatus.EO_LOST_LINEHAUL, OrderStatus.EO_FOUND);
		
        refundStatuses = Arrays.asList(
        		OrderStatus.FO_CANCELLED,
                OrderStatus.FO_REJECTED_BY_SYSTEM,
                OrderStatus.SO_CANCELLED,
                OrderStatus.SO_REJECTED_BY_SYSTEM,
                OrderStatus.EO_CANCELLED,
                OrderStatus.EO_REJECTED_BY_SYSTEM,
                OrderStatus.BOX_BOOKING_CANCELLED);
        
        pickupAcceptedStatuses = Arrays.asList(
        		OrderStatus.FO_ACCEPTED,
                OrderStatus.SO_PICKUP_ACCEPTED,
                OrderStatus.EO_PICKUP_ACCEPTED);
        
        atHubForCollectionStatuses = Arrays.asList(
        		OrderStatus.FO_AT_HUB_FOR_COLLECTION,
                OrderStatus.SO_AT_HUB_WAITING_FOR_COLLECT,
                OrderStatus.EO_AT_HUB_WAITING_FOR_COLLECT,
                OrderStatus.BOX_BOOKING_AT_HUB_FOR_COLLECTION);
	}

	public long countOrdersByShipper(String shipper) {
		return orderBookingRepo.countFOOrdersByShipper(shipper,
				OrderType.getFOTypes());
	}

	public String removeShipper(Long orderId, String username, OrderStatus status) {
		OrderBooking ord = orderBookingRepo.findOne(orderId);
		String shippers = ord.getShipper();
		if (status.equals(ord.getOrderStatus()) && username.equals(shippers)) {
			logger.warn("Not remove shipper {} from order {} - status {}", 
					username, orderId, status);
			return "";
		}
		
		if ((shippers != null) && !shippers.isEmpty()) {
			List<String> shipperLst = new ArrayList<String>(
					Arrays.asList(shippers.split(",")));
			shipperLst.remove(username);
			String ret = String.join(",", shipperLst);
			ord.setShipper(ret);
			orderBookingRepo.save(ord);
		}
		return username;
	}

	public List<OrderStatus> getOperatorOrderStatuses(OrderType orderType) {
		List<OrderStatus> ret = null;
		switch (orderType) {
		case FO:
			ret = operatorFOStatuses;
			break;
		case SO:
			ret = operatorSOStatuses;
			break;
		case EO:
			ret = operatorEOStatuses;
			break;
		default:
			break;
		}
		return ret;
	}

	public OrderDetailWrapper getAssignedOrder(String waybillNo, Long mileInfoId) {
		List<OrderBooking> orders = this.orderBookingRepo.findByWaybillNumber(waybillNo);
		Long orderId = null;
		if(orders != null && !orders.isEmpty()) {
			orderId = orders.get(0).getId();
		} else {
			orderId = Long.parseLong(waybillNo);
		}
		return this.getAssignedOrder(orderId, mileInfoId);
	}
	
	public OrderDetailWrapper getAssignedOrder(Long orderId, Long mileInfoId) {
		OrderBooking ord = orderBookingRepo.findOne(orderId);
		if (mileInfoId != null) {
			MileInfo mi = mileInfoService.findOne(mileInfoId);
			return this.wrapOrderHub(ord, mi, AuthConstant.DRIVER);
		} else {
			return this.wrapOrderHub(ord, AuthConstant.DRIVER);
		}
	}

	public OrderDetailWrapper findOrderById(Long id) {
		OrderBooking ord = orderBookingRepo.findOne(id);
		return this.findOrder(ord);
	}
	
	public OrderDetailWrapper findOrder(OrderBooking ord) {
		return this.wrapOrderHub(ord, AuthConstant.SENDER);
	}
	
	public OrderDetailWrapper findDeliveredOrderById(Long id) {
		OrderBooking ord = orderBookingRepo.findOne(id);
		return this.wrapOrderHub(ord, AuthConstant.RECIPIENT);
	}

	public List<MileInfo> getMileInfo(String orderCode) {
		OrderBooking ord = orderBookingRepo.findByOrderCode(orderCode);
		return ord.getMileInfo();
	}

	public List<MileInfo> getActiveMileInfo(String orderCode) {
		List<MileInfo> ml = this.getMileInfo(orderCode);
		return ml.stream()
				.filter(m -> !MileStatus.INITIAL.equals(m.getMileStatus()))
				.collect(Collectors.toList());
	}

	public List<Contact> getStopPoints(String orderCode, String hubSortingCode) {
		OrderBooking ord = orderBookingRepo.findByOrderCode(orderCode);
		if (ord == null) {
			return null;
		}
		List<MileInfo> mileList = ord.getMileInfo();
		if (mileList == null) {
			return new ArrayList<Contact>();
		}

		// Stop points
		List<Contact> pl = new ArrayList<Contact>();
		Contact curr = null;
		boolean matching = false;
		if (StringUtils.isEmpty(hubSortingCode)) {
			hubSortingCode = "";
			matching = true;
		}
		for (MileInfo mi : mileList) {
			if (matching) {
				if ((curr == null)
						|| (!curr.getName()
								.equals(mi.getPickupInfo().getName()))) {
					pl.add(mi.getPickupInfo());
					curr = mi.getPickupInfo();
				}
				if ((curr == null)
						|| (!curr.getName().equals(
								mi.getDropoffInfo().getName()))) {
					pl.add(mi.getDropoffInfo());
					curr = mi.getDropoffInfo();
				}
			} else { // Determine matching hub/sorting code
				matching = hubSortingCode.equals(mi.getDropoffHubCode())
						|| hubSortingCode.equals(mi.getPickupHubCode());
			}
		}
		// logger.info("#stop points {} - order {} - hubSortingCode {}",
		// pl.size(), orderCode, hubSortingCode);
		return pl;
	}

	public List<MileInfo> getSortingMileInfo(String orderCode) {
		OrderBooking ord = orderBookingRepo.findByOrderCode(orderCode);
		List<MileInfo> retList = new ArrayList<MileInfo>();
		MileInfo currentMile = ord.getCurrentMileInfo();
		if (currentMile != null) {
			retList.add(currentMile);
		}
		MileInfo nextMile = ord.getNextMileInfo();
		if (nextMile != null) {
			retList.add(nextMile);
		}
		return retList;
	}

	public OrderDetailWrapper orderDetailByOrderCode(String code){
		String orderCode = stampService.retrieveOrderCode(code);
		OrderBooking ord = orderBookingRepo.findByOrderCode(orderCode);
		return this.wrapOrderHub(ord, AuthConstant.SENDER);
	}
	
	public OrderDetailWrapper orderDetailByWaybillNo(String waybillNo){
		OrderBooking ord = findUniqueOrderByWaybillNumber(waybillNo);
		return this.wrapOrderHub(ord, AuthConstant.SENDER);
	}
	
	public Object findOrderByCode(String code){
		String orderCode = stampService.retrieveOrderCode(code);
		OrderBooking ord = orderBookingRepo.findByOrderCode(orderCode);
		if (ord == null) {
			orderCode = keyService.retrieveOrderCode(code);
			ord = orderBookingRepo.findByOrderCode(orderCode);
		}
		if (ord == null) {
			return null;
		}		
		try {
			if (OrderType.isBookingType(ord.getOrderType()) 
					|| OrderType.isDropOffBookingType(ord.getOrderType())){
				return bookingService.getBoxBooking(ord);
			} else {
				return this.findOrder(ord);
			}
		} catch (OrderException ex){
			return null;
		}
	}

	private OrderDetailWrapper wrapOrderHub(OrderBooking ord, MileInfo mileInfo, 
			String type) {
		if (ord != null) {
			OrderDetailWrapper ordWrapper = new OrderDetailWrapper(ord, mileInfo);
			ordWrapper.setSecretKey(this.getContextSecretKey(ord, type));
			
			if (!StringUtils.isEmpty(ordWrapper.getDropOffHubCode())) {
				ordWrapper.setDropOffHub(
						this.getHub(ordWrapper.getDropOffHubCode(), ord.getOrderCode()));
			}
			if (!StringUtils.isEmpty(ordWrapper.getPickupHubCode())) {
				ordWrapper.setPickupHub(
						this.getHub(ordWrapper.getPickupHubCode(), ord.getOrderCode()));
			}
			if (!StringUtils.isEmpty(ordWrapper.getReceiverHubCode())) {
				ordWrapper.setReceiverHub(
						this.getHub(ordWrapper.getReceiverHubCode(), ord.getOrderCode()));
			}
			if (!StringUtils.isEmpty(ordWrapper.getSenderHubCode())) {
				ordWrapper.setSenderHub(
						this.getHub(ordWrapper.getSenderHubCode(), ord.getOrderCode()));
			}
			Stamp stamp = stampService.getStampByOrderCode(ord.getOrderCode());
			if (stamp != null) {
				ordWrapper.setStampId(stamp.getStampId());
			}
			return ordWrapper;
		}

		return null;
	}

	private HubWrapper getHub(String hubCode, String orderCode) {
		try {
			return hubService.getByHubCode(hubCode, orderCode);
		} catch (EntityNotFoundException ex) {
			return null;
		}
	}
		
	/**
	 * 
	 * @param ord
	 * @param type SENDER, RECIPIENT, DRIVER
	 * @return
	 */
	public String getContextSecretKey(OrderBooking ord, String type){
		String username = SecurityUtil.getCurrentUserName();
		// Secret key
		String secretKey = "";
		if (this.atHubForCollectionStatuses.contains(ord.getOrderStatus())) {
			// Use secret key of PICKUP box token
			secretKey = boxTokenService.getSecretKey(BoxActionType.PICKUP, ord.getId(), username);
		} else if (ord.getPickupAtBox() 
				&& this.pickupAcceptedStatuses.contains(ord.getOrderStatus())) {
			// Use secret key of PICKUP box token
			secretKey = boxTokenService.getSecretKey(BoxActionType.PICKUP, ord.getId(), username);
		} else if (AuthConstant.DRIVER.equalsIgnoreCase(type)
				|| AuthConstant.SENDER.equalsIgnoreCase(type)){
			secretKey = secretKeyService.getSecretKey(ord.getOrderCode());
		} 
		logger.info("Order {} - secret key {}", ord.getOrderCode(), secretKey);
		return secretKey;
	}
	
	private OrderDetailWrapper wrapOrderHub(OrderBooking ord, String type) {
		if (ord != null) {
			String secretKey = this.getContextSecretKey(ord, type);
			OrderDetailWrapper ordWrapper = new OrderDetailWrapper(ord, secretKey);
			
			String senderHubCode = ord.getPickupHubCode();
			if (!StringUtils.isEmpty(senderHubCode)) {
				ordWrapper.setSenderHub(this.getHub(senderHubCode, ord.getOrderCode()));
			}
			String receiverHubCode = ord.getDropOffHubCode();
			if (!StringUtils.isEmpty(receiverHubCode)) {
				ordWrapper.setReceiverHub(this.getHub(receiverHubCode, ord.getOrderCode()));
			}
			List<BoxWrapper> doBoxes = new ArrayList<BoxWrapper>();
			List<BoxWrapper> puBoxes = new ArrayList<BoxWrapper>();
			String pickupHubCode = this.getPickupHubCode(ord);
			ordWrapper.setPickupHubCode(pickupHubCode);
			if (!StringUtils.isEmpty(pickupHubCode)) {
				ordWrapper.setPickupHub(this.getHub(pickupHubCode, ord.getOrderCode()));
				puBoxes = boxService.searchOrder(ord.getOrderCode(),
						pickupHubCode);
				// logger.info("Order {} - Pickup Hub {} - Found #boxes {}",
				// ord.getOrderCode(), pickupHubCode, puBoxes.size());
			}
			String dropOffHubCode = this.getDropOffHubCode(ord);
			ordWrapper.setDropOffHubCode(dropOffHubCode);
			if (!StringUtils.isEmpty(dropOffHubCode)) {
				ordWrapper.setDropOffHub(this.getHub(dropOffHubCode, ord.getOrderCode()));
				if (!dropOffHubCode.equals(pickupHubCode)) {
					doBoxes = boxService.searchOrder(ord.getOrderCode(),
							dropOffHubCode);
					// logger.info("Order {} - Drop off Hub {} - Found #boxes {}",
					// ord.getOrderCode(), dropOffHubCode, doBoxes.size());
				}
			}
			String deliveryHubCode = ord.getDeliveryHubCode();
			if (!StringUtils.isEmpty(deliveryHubCode)) {
				ordWrapper.setDeliveryHub(
						 new HubWrapper(hubRepo.findHubByHubCode(deliveryHubCode)));
			}
			doBoxes.addAll(puBoxes);
			ordWrapper.setBoxes(doBoxes);

			Stamp stamp = stampService.getStampByOrderCode(ord.getOrderCode());
			if (stamp != null) {
				ordWrapper.setStampId(stamp.getStampId());
			}
			
			// Revert address			
			if (returniLogicStatuses.contains(ord.getOrderStatus())
					&& OrderType.isExternalOrderType(ord.getOrderType())
					&& !StringUtils.isEmpty(ord.getDropOffHubCode())) {
				String revertAddress = revertService.retrieveRevertAddress(
						ord.getCreatedBy(), ord.getDropOffHubCode());
				ordWrapper.setRevertAddress(revertAddress);
			}
			return ordWrapper;
		}

		return null;
	}

	private String getDropOffHubCode(OrderBooking ord) {
		String dropOffHubCode = ord.getDropOffHubCode();
		switch (ord.getOrderType()) {
		case SO:
			dropOffHubCode = ord.getCurrentMileInfo().getDropoffHubCode();
			break;
		default:
			break;
		}
		return dropOffHubCode;
	}

	private String getPickupHubCode(OrderBooking ord) {
		String pickupHubCode = "";
		switch (ord.getOrderType()) {
		case FO:
		case EXTERNAL_FO:
			pickupHubCode = ord.getPickupHubCode();
			break;
		case SO:
		case EXTERNAL_SO:
		case EO:
		case EXTERNAL_EO:
			pickupHubCode = ord.getCurrentMileInfo().getPickupHubCode();
			break;
		default:
			break;
		}
		return pickupHubCode;
	}
	/**
	 * Shipping fee & add-on fee included VAT
	 * 
	 * @return
	 */
	private PricingWrapper estimateCommonPricing(PricingWrapper priWrapper,
			Long shippingFee, Long codAmount, Long cashAdvancedAmount,
			Boolean doorToDoor, Long goodsPricing,
			List<GoodsProperty> goodsProperties,
			Long pickupAtBoxFee, Long deliverToBoxFee) {
		// Shipping fee
		Long minShippingFee = pricingRuleService.applySpecialRule(shippingFee,
				AuthConstant.MIN_SHIPPING_FEE);
		if (minShippingFee > shippingFee) {
			priWrapper.setShippingFee(minShippingFee);
		} else {
			priWrapper.setShippingFee(shippingFee);
		}
		// Door to Door fee
		priWrapper.setDoorToDoor(doorToDoor);
		if (doorToDoor) {
			Long ddFee = this.feeDoorToDoor();
			priWrapper.setDoorToDoorFee(ddFee);
		} else {
			priWrapper.setDoorToDoorFee(0L);			
		}
		
		// COD fee
		if (codAmount > 0) {
			Long codFee = pricingRuleService.applySpecialRule(codAmount,
					AuthConstant.COD_FEE);
			priWrapper.setCodFee(codFee);
			priWrapper.setCod(true);
		} else {
			priWrapper.setCodFee(0L);
			priWrapper.setCod(false);
		}
		// Prepaid/Cash Advanced fee
		if (cashAdvancedAmount > 0) {
			Long cashAdvancedFee = this.feeCashAdvance(cashAdvancedAmount);
			priWrapper.setCashAdvancedFee(cashAdvancedFee);
			priWrapper.setCashAdvanced(true);
		} else {
			priWrapper.setCashAdvancedFee(0L);
			priWrapper.setCashAdvanced(false);
		}
		// Special fee
		if (goodsProperties != null) {
			for (GoodsProperty pro : goodsProperties) {
				Long proFee = pricingRuleService.applySpecialRule(goodsPricing,
						pro.name());
				if (proFee != null) {
					switch (pro) {
					case HIGH_VALUE:
						priWrapper.setHighValueFee(proFee);
						break;
					case HANDLE_WITH_CARE:
						priWrapper.setHandleWithCareFee(proFee);
						break;
					case DANGEROUS:
						priWrapper.setDangerousFee(proFee);
						break;
					case SMELLING:
						priWrapper.setSmellingFee(proFee);
						break;
					default:
						break;

					}
				}
			}
		}
		// Box pricing fee
		priWrapper.setPickupAtBoxFee(pickupAtBoxFee);
		priWrapper.setDeliverToBoxFee(deliverToBoxFee);
			
		// Total fee
		Long totalFee = priWrapper.calculateTotalFee();
		// Round up total fee
		List<SpecialPricingRule> rl = pricingRuleService
				.getSpecialRules(AuthConstant.ROUND_UP_TOTAL_FEE);
		if ((rl != null) && (rl.size() > 0)) {
			Long roundUpVal = rl.get(0).getRuleValue();
			priWrapper.roundUpTotalFee(totalFee, roundUpVal);
		} else {
			priWrapper.roundUpTotalFee(totalFee, new Long(1000));
		}		
		// Break down VAT & order fee
		Long vatAmount = pricingRuleService.getVatAmount(totalFee, AuthConstant.VAT);
		Long feeAmount = totalFee - vatAmount;
		logger.info("Total fee {} - Order fee {} - Shipping fee {} - VAT {}", totalFee, 
				shippingFee, feeAmount, vatAmount);
		priWrapper.setVat(vatAmount);
		priWrapper.setOrderFee(feeAmount);

		// Collect from customer
		priWrapper.calculateCollectedFromCustomer();	
		return priWrapper;
	}

	private List<PricingWrapper> estimateSEOPricing(
			String templateName, Long distance,
			ParcelDimension size, Long D, Long R, Long C, String pickupHubCode,
			Double pickupLat, Double pickupLng, String pickupLevel1,
			String pickupLevel2, String dropOffHubCode, Double dropOffLat,
			Double dropOffLng, String dropOffLevel1, String dropOffLevel2,
			Long codAmount, Long cashAdvancedAmount, Long goodsPricing,
			List<GoodsProperty> goodsProperties, OrderType orderType,
			Long pickupAtBoxFee, Long deliverToBoxFee) {
		// SEO pricing for each miles
		Map<MileType, List<Object>> seoPricing = 
				seoPricingService.getShippingFee(templateName, 
						size, D, R, C, 
						pickupHubCode, pickupLat, pickupLng, 
						pickupLevel1, pickupLevel2,
						dropOffHubCode, dropOffLat, dropOffLng, 
						dropOffLevel1, dropOffLevel2);
		if (seoPricing == null) {
			return null;
		}
        List<PricingWrapper> ret = new ArrayList<PricingWrapper>();
		Double fsf = (Double) seoPricing.get(MileType.FIRST_MILE).get(0);
		Double msf = (Double) seoPricing.get(MileType.MIDDLE_MILE).get(0);
		Integer lType = (Integer) seoPricing.get(MileType.LAST_MILE).get(0);

		Double lsf = new Double(0);
		Hub locker = hubService.getLocker(dropOffHubCode);		
		if (locker == null) {
			// OPTION 1: HUB/BUS delivery
			Double bsf = fsf + msf;
			logger.info("SEO Deliver to iLogic SP - FIRST MILE fee {} - MIDDLE MILE fee {}",
					fsf, msf);
			Long roundedBSf = MathUtil.roundUp(bsf.longValue(), (long) 1000);
			PricingWrapper deliveryPriWrapper = new PricingWrapper(OrderType.EO, distance);
			deliveryPriWrapper.setType(orderType);
			// Not support Cash Advanced for SEO
			deliveryPriWrapper = this.estimateCommonPricing(deliveryPriWrapper,
					roundedBSf, codAmount, new Long(0), false, goodsPricing,
					goodsProperties, pickupAtBoxFee, 0L);
	
			// Show 2 options if exist iLogic Hub/Station
			if (lType == AuthConstant.IS_ZONE_HUB) {
				// Collect at zone hub
				HubLocationWrapper zoneHub = 
						(HubLocationWrapper) seoPricing.get(MileType.LAST_MILE).get(1);
				lsf = (Double) seoPricing.get(MileType.LAST_MILE).get(2);
				Location zhLoc = locationRepo.findOne(zoneHub.getLocationId());
				deliveryPriWrapper.setDeliveryLocation(zhLoc);
				deliveryPriWrapper.setDeliverySPName(zoneHub.getName());
				deliveryPriWrapper.setDeliverySPCode(zoneHub.getCode());
				
				// Receiver location is at Zone Hub
				// Only provide 1 option at Zone Hub
				if ((!StringUtils.isEmpty(dropOffHubCode))
						&& (zoneHub.getCode().equals(dropOffHubCode))) {
					ret.add(deliveryPriWrapper);
					return ret;
				}
				ret.add(deliveryPriWrapper);
			} else {
				lsf = (Double) seoPricing.get(MileType.LAST_MILE).get(1);
			}
		} else {
			lsf = (Double) seoPricing.get(MileType.LAST_MILE).get(2);
		}
		
		// OPTION 2: Deliver to Home/iLogic Box
		Double sf = fsf + msf + lsf;
		logger.info("SEO Deliver to home - FIRST MILE fee {} - MIDDLE MILE fee {} - LAST MILE fee {} ",
				fsf, msf, lsf);
		Long roundedSf = MathUtil.roundUp(sf.longValue(), (long) 1000);
		PricingWrapper priWrapper = new PricingWrapper(OrderType.EO, distance);
		priWrapper.setType(orderType);
		priWrapper = this.estimateCommonPricing(priWrapper, roundedSf, codAmount,
				new Long(0), false, goodsPricing, goodsProperties, 
				pickupAtBoxFee, deliverToBoxFee);
		if (lType == AuthConstant.IS_BUS) {
			priWrapper.setBusDelivery(true);
		}
		ret = this.sortPricing(ret, priWrapper);

		return ret;
	}

	private List<PricingWrapper> estimateSOPricing(
			String templateName,
			Long distance,
			ParcelDimension size, Long D, Long R, Long C, String pickupHubCode,
			Double pickupLat, Double pickupLng, String pickupLevel1,
			String pickupLevel2, String dropOffHubCode, Double dropOffLat,
			Double dropOffLng, String dropOffLevel1, String dropOffLevel2,
			Long codAmount, Long cashAdvancedAmount, Long goodsPricing,
			List<GoodsProperty> goodsProperties, OrderType orderType,
			Long pickupAtBoxFee, Long deliverToBoxFee) {
		// Find matching bus
		Route rt = routeService.findSameDayBus(pickupLevel1, dropOffLevel1,
				dropOffLat, dropOffLng);
		OrderType rtType = orderType;
		if (rt == null) {
			rt = routeService.findNextDayBus(pickupLevel1, dropOffLevel1,
					dropOffLat, dropOffLng);
			// rtType = OrderType.NO;
		}
		if ((rt == null) || (rt.getSrcLocation() == null)
				|| (rt.getDesLocation() == null)) { // No suitable bus
			return null;
		}
		// SO pricing for each miles
		Map<MileType, List<Object>> soPricing = soPricingService
				.getShippingFee(templateName,
						rt, distance, size, D, R, C, pickupHubCode,
						pickupLat, pickupLng, pickupLevel1, pickupLevel2,
						dropOffHubCode, dropOffLat, dropOffLng, dropOffLevel1,
						dropOffLevel2);
		if (soPricing == null) {
			return null;
		}
		logger.info(
				"Found bus {} - route ID {} - deliver to home fee {} - boundary {} ",
				rt.getProvider(), rt.getId(), rt.getDeliverToHomeFee(),
				rt.getDeliverToHomeBoundary());
		List<PricingWrapper> ret = new ArrayList<PricingWrapper>();
		Double fsf = (Double) soPricing.get(MileType.FIRST_MILE).get(0);
		Double msf = (Double) soPricing.get(MileType.MIDDLE_MILE).get(0);
		Integer lType = (Integer) soPricing.get(MileType.LAST_MILE).get(0);
		
		Double lsf = new Double(0);
		Double ldis = new Double(0);
		Hub locker = hubService.getLocker(dropOffHubCode);		
		if (locker == null) {
			// OPTION 1: HUB or BUS delivery
			Double bsf = fsf + msf;
			logger.info("SO Deliver to iLogic SP/Bus Delivery - FIRST MILE fee {} - MIDDLE MILE fee {}",
					fsf, msf);
			Long roundedBSf = MathUtil.roundUp(bsf.longValue(), (long) 1000);
			PricingWrapper deliveryPriWrapper = new PricingWrapper(OrderType.SO, distance);
			// Not support Cash Advanced for SO
			deliveryPriWrapper = this.estimateCommonPricing(deliveryPriWrapper,
					roundedBSf, codAmount, new Long(0), false, goodsPricing,
					goodsProperties, pickupAtBoxFee, 0L);
			deliveryPriWrapper.setProvider(rt.getProvider());
			deliveryPriWrapper.setRouteId(rt.getId());
			deliveryPriWrapper.setType(rtType);
	
			// only provide SO if exist iLogic Hub/Station
			if (lType != AuthConstant.IS_ZONE_HUB) {
				return ret;
			}
			// Collect at zone hub
			HubLocationWrapper zoneHub = (HubLocationWrapper) soPricing.get(
					MileType.LAST_MILE).get(1);
			lsf = (Double) soPricing.get(MileType.LAST_MILE).get(2);
			ldis = (Double) soPricing.get(MileType.LAST_MILE).get(3);
			Location zhLoc = locationRepo.findOne(zoneHub.getLocationId());
			deliveryPriWrapper.setDeliveryLocation(zhLoc);
			deliveryPriWrapper.setDeliverySPName(zoneHub.getName());
			deliveryPriWrapper.setDeliverySPCode(zoneHub.getCode());
	
			// Receiver location is at Zone Hub
			// Only provide 1 option at Zone Hub
			if ((!StringUtils.isEmpty(dropOffHubCode))
					&& (zoneHub.getCode().equals(dropOffHubCode))) {
				ret.add(deliveryPriWrapper);
				return ret;
			}
			
			ret.add(deliveryPriWrapper);
		} else {
			lsf = (Double) soPricing.get(MileType.LAST_MILE).get(2);
			ldis = (Double) soPricing.get(MileType.LAST_MILE).get(3);
		}

		// OPTION 2: Deliver to Home/Ilogic Box
		// 3PL or Bus supports Home Delivery within boundary (km)
		if ((rt.is3PL()) || 
			((rt.getDeliverToHomeBoundary() != null) 
				&& (rt.getDeliverToHomeBoundary() > 0)
				&& (ldis <= this.lastmileKm))) {
			// Can deliver to home
			Double sf = fsf + msf + lsf;
			logger.info(
				 "SO Deliver to home - FIRST MILE fee {} - MIDDLE MILE fee {} - LAST MILE fee {} - LAST MILE distance {} - iLogic boundary {} - Bus boundary {}",
				 fsf, msf, lsf, ldis, this.lastmileKm,
				 rt.getDeliverToHomeBoundary());
			Long roundedSf = MathUtil.roundUp(sf.longValue(), (long) 1000);
			PricingWrapper priWrapper = new PricingWrapper(OrderType.SO, distance);
			priWrapper = this.estimateCommonPricing(priWrapper, roundedSf,
					codAmount, new Long(0), false, goodsPricing,
					goodsProperties, pickupAtBoxFee, deliverToBoxFee);
			priWrapper.setProvider(rt.getProvider());
			priWrapper.setRouteId(rt.getId());
			priWrapper.setType(rtType);
			if (lType == AuthConstant.IS_BUS) {
				priWrapper.setBusDelivery(true);
			}
			ret = this.sortPricing(ret, priWrapper);
		}
		return ret;
	}

	private PricingWrapper estimateFOPricing(
			String templateName, VehicleType vehicleType,
			Long distance, ParcelDimension size, Long codAmount,
			Long cashAdvancedAmount, Boolean doorToDoor, Long goodsPricing,
			List<GoodsProperty> goodsProperties,
			Long pickupAtBoxFee, Long deliverToBoxFee) {
		Long shippingFee = foPricingService.getShippingFee(
				templateName, vehicleType,
				distance, size);
		if (shippingFee == null) {
			return null;
		}
		// Min shipping fee per kind of vehicles
		// MIN_SHIPPING_FEE_<Vehicle Type> ie MIN_SHIPPING_FEE_V_CAR
		Long msf = pricingRuleService.applySpecialRule(shippingFee,
				AuthConstant.MIN_SHIPPING_FEE + "_" + vehicleType.name());
		if (msf > shippingFee) {
			shippingFee = msf;
		}
		PricingWrapper priWrapper = new PricingWrapper(OrderType.FO, distance);
		// Vehicle
		priWrapper.setVehicleType(vehicleType);

		priWrapper = this.estimateCommonPricing(priWrapper, shippingFee, codAmount,
				cashAdvancedAmount, doorToDoor, goodsPricing, goodsProperties,
				pickupAtBoxFee, deliverToBoxFee);
		return priWrapper;
	}

	public Long feeCashAdvance(Long cashAdvancedAmount) {
		// Prepaid/Cash Advanced fee
		Long cashAdvancedFee = pricingRuleService.applySpecialRule(
				cashAdvancedAmount, AuthConstant.CASH_ADVANCED_FEE);
		return cashAdvancedFee;
	}

	public Long feeCod(Long codAmount) {
		// COD fee
		Long codFee = pricingRuleService.applySpecialRule(codAmount,
				AuthConstant.COD_FEE);
		return codFee;
	}

	public Long feeDoorToDoor() {
		Long ddFee = pricingRuleService.applySpecialRule(new Long(0),
				AuthConstant.DOOR_TO_DOOR_FEE);
		return ddFee;
	}
	
	private Long estimateBoxPricing(String templateName, BoxPricingType pricingType, ParcelDimension parcelSize, Hub hub) {
		if (hub == null) {
			return 0L;
		}
		
		BoxSize boxSize = BoxUtil.convertBoxSize(parcelSize);
		List<BoxPricingRule> pl = null;
		switch (pricingType) {
		case PICKUP_AT_BOX:
			pl = boxPricingService.getPricingRules(templateName, pricingType, boxSize);
			break;
		case DELIVER_TO_BOX:
			LocationType locType = hub.getLocationType() == null ? LocationType.SHOPPING_MALL : hub.getLocationType();	
			pl = boxPricingService.getPricingRules(templateName, pricingType, locType,  
					boxSize, ConditionType.LESS_OR_EQUAL, this.deliverToBoxHourLimit);
			break;
		default:
			break;
		}

		if ((pl == null) || (pl.size() == 0)) { // No matching rule
			return 0L;
		}
		Long basePrice = pl.get(0).getBasePrice();
		logger.info("estimateBoxPricing {} - type {} - box size {} - hub {} - {}",
				basePrice, pricingType, boxSize, hub.getCode(), hub.getLocationType());
		return basePrice;
	}

	public Map<OrderType, List<PricingWrapper>> estimatePricing(
			String templateName, Long distance,
			ParcelDimension size, Long D, Long R, Long C, String pickupHubCode,
			Double pickupLat, Double pickupLng, String pickupLevel1,
			String pickupLevel2, String dropOffHubCode, Double dropOffLat,
			Double dropOffLng, String dropOffLevel1, String dropOffLevel2,
			Long codAmount, Long cashAdvancedAmount, Boolean doorToDoor,
			Long goodsPricing, List<GoodsProperty> goodsProperties) {
		logger.info("Estimate pricing  - pickupHubCode {} - level2 {} - level1 {} - lat {} - lng {}", 
				pickupHubCode, pickupLevel2, pickupLevel1, pickupLat, pickupLng);
		logger.info("Estimate pricing  - dropOffHubCode {} - level2 {} - level1 {} - lat {} - lng {}",
				dropOffHubCode, dropOffLevel2, dropOffLevel1, dropOffLat, dropOffLng);
		
		Map<OrderType, List<PricingWrapper>> priList = new HashMap<OrderType, List<PricingWrapper>>();		
		// B2CPD-1351: Not provide FO if pick-up at iLogic Box
		// B2CPD-1356: Apply box pricing for Delivery order
		boolean pickupBox = false;
		Hub pickupHub = null;
		Long pickupAtBoxFee = 0L;
		if (!StringUtils.isEmpty(pickupHubCode)) {
			pickupHub = hubRepo.findHubByHubCode(pickupHubCode);
			pickupBox = (pickupHub != null) && HubType.HUB_AUTO.equals(pickupHub.getHubType());
			if (pickupBox) {
				// Box pricing
				pickupAtBoxFee = this.estimateBoxPricing(
						AuthConstant.ILOGIC_TEMPLATE,
						BoxPricingType.PICKUP_AT_BOX, size, pickupHub);
			}
		}	
		boolean dropOffBox = false;
		Hub dropOffHub = null;
		Long deliverToBoxFee = 0L;
		if (!StringUtils.isEmpty(dropOffHubCode)) {
			dropOffHub = hubRepo.findHubByHubCode(dropOffHubCode);
			dropOffBox = (dropOffHub != null) && HubType.HUB_AUTO.equals(dropOffHub.getHubType());
			if (dropOffBox) {
				// Box pricing
				deliverToBoxFee = this.estimateBoxPricing(
						templateName,
						BoxPricingType.DELIVER_TO_BOX, size, dropOffHub);
			}
		}
		
		// Estimate distance if not yet calculated
		if ((distance == null) || (distance.longValue() == 0)) {
			Double kmDistance = routeService.calculateDistance(pickupLat, pickupLng, dropOffLat, dropOffLng);
			distance = new Double(kmDistance * 1000).longValue(); // meter
			logger.info("Estimate distance {} in meter", distance);
		}
		
		List<PricingWrapper> foPricing = null;
		if (this.foOption && !pickupBox) {
			// FO
			foPricing = this.getFOPricing(
					templateName, distance, size,
					codAmount, cashAdvancedAmount, doorToDoor, goodsPricing,
					goodsProperties, pickupAtBoxFee, deliverToBoxFee);
			if (foPricing.size() > 0) {
				priList.put(OrderType.FO, foPricing);
			}
		}	
				
		if ((pickupLat != null) && (pickupLng != null) && (dropOffLat != null)
				&& (dropOffLng != null)) {
			List<PricingWrapper> soPricing = null;
			if (this.soOption) {
				// SO
				soPricing = this.estimateSOPricing(
						templateName, distance,
						size, D, R, C, pickupHubCode, pickupLat, pickupLng,
						pickupLevel1, pickupLevel2, dropOffHubCode, dropOffLat,
						dropOffLng, dropOffLevel1, dropOffLevel2, codAmount,
						cashAdvancedAmount, goodsPricing, goodsProperties,
						OrderType.SO, pickupAtBoxFee, deliverToBoxFee);
				// SO pricing must be cheaper than FO pricing.
				// Otherwise not provide SO option
				if ((soPricing != null) && (soPricing.size() > 0)) {
					PricingWrapper sop = soPricing.get(0);
					boolean cheaper = this.isCheaper(sop, foPricing);
					if (cheaper) {
						priList.put(OrderType.SO, soPricing);
					} else {
						logger.warn("Not provide SO option due to more expensive than FO");
					}
				}
			}
			// SEO
			List<PricingWrapper> seoPricing = this.estimateSEOPricing(
					templateName, distance,
					size, D, R, C, pickupHubCode, pickupLat, pickupLng,
					pickupLevel1, pickupLevel2, dropOffHubCode, dropOffLat,
					dropOffLng, dropOffLevel1, dropOffLevel2, codAmount,
					cashAdvancedAmount, goodsPricing, goodsProperties,
					OrderType.EO, pickupAtBoxFee, deliverToBoxFee);
			// SEO pricing must be cheaper than SO/FO pricing.
			// Otherwise not provide SEO option
			if ((seoPricing != null) && (seoPricing.size() > 0)) {
				PricingWrapper eop = seoPricing.get(0);
				boolean cheaper = this.isCheaper(eop, soPricing) && isCheaper(eop, foPricing);
				if (cheaper) {
					priList.put(OrderType.EO, seoPricing);
				} else {
					logger.warn("Not provide SEO option due to more expensive than SO/FO");
				}
			}
		}

		return priList;
	}
	
	private boolean isCheaper(PricingWrapper pricing, List<PricingWrapper> pricingList) {
		boolean cheaper = true;
		if (pricingList != null) {
			for (PricingWrapper item : pricingList) {
				if (pricing.getTotalFee() > item.getTotalFee()) {
					cheaper = false;
					break;
				}
			}
		}
		return cheaper;
	}

	public Map<OrderType, List<PricingWrapper>> estimatePricingExternalOrders(
			String templateName,
			Long distance, ParcelDimension size, Long D, Long R, Long C,
			String pickupHubCode, Double pickupLat, Double pickupLng,
			String pickupLevel1, String pickupLevel2, String dropOffHubCode,
			Double dropOffLat, Double dropOffLng, String dropOffLevel1,
			String dropOffLevel2, Long codAmount, Long cashAdvancedAmount,
			Boolean doorToDoor, Long goodsPricing,
			List<GoodsProperty> goodsProperties) {
		Map<OrderType, List<PricingWrapper>> priList = new HashMap<OrderType, List<PricingWrapper>>();
		// External FO
		// TODO: Box pricing
		Long pickupAtBoxFee = 0L; 
		Long deliverToBoxFee = 0L;
		
		List<PricingWrapper> foPricing = this.getFOPricing(
				templateName, 
				distance, size,
				codAmount, cashAdvancedAmount, doorToDoor, goodsPricing,
				goodsProperties, pickupAtBoxFee, deliverToBoxFee);
		if (foPricing.size() > 0) {
			priList.put(OrderType.EXTERNAL_FO, foPricing);
		}
		
		// Same province, only provide FO.
		// Waiting for discuss on SO/EO pricing 
		if (pickupLevel1.equalsIgnoreCase(dropOffLevel1)) {
			return priList;
		}
		
		if ((pickupLat != null) && (pickupLng != null) && (dropOffLat != null)
				&& (dropOffLng != null)) {
			// External SO
			List<PricingWrapper> soPricing = this.estimateSOPricing(
					templateName,
					distance,
					size, D, R, C, pickupHubCode, pickupLat, pickupLng,
					pickupLevel1, pickupLevel2, dropOffHubCode, dropOffLat,
					dropOffLng, dropOffLevel1, dropOffLevel2, codAmount,
					cashAdvancedAmount, goodsPricing, goodsProperties,
					OrderType.EXTERNAL_SO, pickupAtBoxFee, deliverToBoxFee);
			// External SO pricing must be cheaper than External FO pricing.
			// Otherwise not provide External SO option
			if ((soPricing != null) && (soPricing.size() > 0)) {
				PricingWrapper sop = soPricing.get(0);
				boolean cheaper = true;
				for (PricingWrapper fop : foPricing) {
					if (sop.getTotalFee() > fop.getTotalFee()) {
						cheaper = false;
						logger.warn(
								"Not provide External SO option due to more expensive than External FO - totalFee External SO '{}' - External FO '{}'",
								sop.getTotalFee(), fop.getTotalFee());
						break;
					}
				}
				if (cheaper) {
					priList.put(OrderType.EXTERNAL_SO, soPricing);
				}
			}
			// EO
			List<PricingWrapper> eoPricing = this.estimateSEOPricing(
					templateName, distance,
					size, D, R, C, pickupHubCode, pickupLat, pickupLng,
					pickupLevel1, pickupLevel2, dropOffHubCode, dropOffLat,
					dropOffLng, dropOffLevel1, dropOffLevel2, codAmount,
					cashAdvancedAmount, goodsPricing, goodsProperties,
					OrderType.EXTERNAL_EO, pickupAtBoxFee, deliverToBoxFee);
			// EO pricing must be cheaper than SO pricing.
			// Otherwise not provide EO option
			if ((eoPricing != null) && (eoPricing.size() > 0)) {
				PricingWrapper eop = eoPricing.get(0);
				boolean cheaper = true;
				for (PricingWrapper sop : soPricing) {
					if (eop.getTotalFee() > sop.getTotalFee()) {
						cheaper = false;
						logger.warn(
								"Not provide External EO option due to more expensive than External SO - totalFee External EO '{}' - External SO '{}'",
								eop.getTotalFee(), sop.getTotalFee());
						break;
					}
				}
				if (cheaper) {
					priList.put(OrderType.EXTERNAL_EO, eoPricing);
				}
			}
		}

		return priList;
	}

	/*
	 * FO: Flash order Different pricing for each vehicle type
	 */
	private List<PricingWrapper> getFOPricing(
			String templateName, 
			Long distance,
			ParcelDimension size, Long codAmount, Long cashAdvancedAmount,
			Boolean doorToDoor, Long goodsPricing,
			List<GoodsProperty> goodsProperties,
			Long pickupAtBoxFee, Long deliverToBoxFee) {
		List<PricingWrapper> foPricingList = new ArrayList<PricingWrapper>();
		for (VehicleType vecType : VehicleType.values()) {
			PricingWrapper foPricing = this.estimateFOPricing(templateName, vecType,
					distance, size, codAmount, cashAdvancedAmount, doorToDoor,
					goodsPricing, goodsProperties, 
					pickupAtBoxFee, deliverToBoxFee);
			foPricingList = this.sortPricing(foPricingList, foPricing);
		}

		return foPricingList;
	}

	private List<PricingWrapper> sortPricing(List<PricingWrapper> pl,
			PricingWrapper pricing) {
		if (pricing != null) {
			int i = 0;
			for (PricingWrapper p : pl) {
				if (p.getTotalFee() > pricing.getTotalFee()) {
					break;
				}
				i++;
			}
			pl.add(i, pricing);
		}
		return pl;
	}

	/**
	 * Set location of an order. If same GPS location, update the address text.
	 * 
	 * @param order
	 * @param address
	 * @param lat
	 *            GPS latitude
	 * @param lng
	 *            GPS longitude
	 * @param isPickup
	 *            Pick-up or Drop-off
	 * @return
	 */
	public OrderBooking setLocation(OrderBooking order, String hubCode,
			String placeName, String address, Double lat, Double lng,
			boolean isPickup) throws OrderException {
		Location loc = null;
		if (StringUtils.isEmpty(hubCode)) {
			loc = locationService.saveLocation(placeName, address, lat,
				lng);
		} else {
			Hub hub = hubRepo.findHubByHubCode(hubCode);
			if (hub == null) {
				throw new OrderException(AuthConstant.ERR_HUB_NOTFOUND);
			}
			loc = hub.getLocation();
		}

		if (order != null) {
			if (isPickup) {
				order.setPickupHubCode(hubCode);
				order.setPickupLocation(loc);
			} else {
				order.setDropOffHubCode(hubCode);
				order.setDropOffLocation(loc);
			}
		}

		return order;
	}
	
	public OrderBooking setLocation(OrderBooking order, 
			Hub hub, boolean isServicePoint, boolean isPickup) throws OrderException {
		if (hub == null) {
			throw new OrderException(AuthConstant.ERR_HUB_NOTFOUND);
		}
		boolean validType = 
			(isServicePoint && HubType.HUB_MANUAL.equals(hub.getHubType())) // iLogic SP
			||	(!isServicePoint && HubType.HUB_AUTO.equals(hub.getHubType())); // iLogic Box
		
		if (!validType) {
			throw new OrderException(AuthConstant.ERR_HUB_NOTSUPPORT);
		}
		if (order != null) {
			if (isPickup) {
				order.setPickupHubCode(hub.getCode());
				order.setPickupLocation(hub.getLocation());
			} else {
				order.setDropOffHubCode(hub.getCode());
				order.setDropOffLocation(hub.getLocation());
			}
		}

		return order;
	}

	/**
	 * Set contact of an order
	 * 
	 * @param order
	 * @param name
	 * @param phoneNumber
	 * @param isPickup
	 *            Pick-up or Drop-off
	 * @return
	 */
	public OrderBooking setContact(OrderBooking order, 
			String name, String phoneNumber, 
			String email, String hubCode, 
			boolean isPickup) {
		if (order != null) {
			Contact ct = contactService.saveContact(name, phoneNumber, email, hubCode);
			if (isPickup) {
				order.setPickupInfo(ct);
			} else {
				order.setDropOffInfo(ct);
			}
		}
		return order;
	}

	/**
	 * this method is used to validate the offer and payment of OrderBooking before creating order
	 * @param ord
	 * @param paymentTransId
	 * @param offerTransId
	 * @return
	 */
	private String validateTransaction(OrderBooking ord, Long fee, 
			PaymentType paymentType, Long paymentTransId, Long offerTransId) {
		String ret = null;
		try {
			OrderType orderType = ord.getOrderType();
			long totalFee = fee.longValue();
			
			logger.info("validateTransaction:: orderType {} - paymentType {} - totalFee {} - paymentTransId {} - offerTransId {}",
					orderType, paymentType, totalFee, paymentTransId, offerTransId);
			
			if(offerTransId != null) {
				OfferAccountDetail offerAccountDetail = offerService.getOfferAccountDetailById(offerTransId);
				if(offerAccountDetail == null) {
					logger.error("validateTransaction:: error: not found offerTransId: result {} - offerTransId {}", 
							false, offerTransId);
					return AuthConstant.ERR_OFFER_INVALID;
				}
				
				// if user applied offer, then the order totalFee MUST BE equal with offer totalFee (rounded)
				Long offerTotalFee = offerAccountDetail.getRoundedRemainingOrderValue();
				if(totalFee != offerTotalFee.longValue()) {
					logger.error("validateTransaction:: error: inconsistent between order and offer:: "
							+ "result {} - totalFee {} - offerTotalFee {}", 
							false, totalFee, offerTotalFee);
					return AuthConstant.ERR_OFFER_INVALID;
				}
				logger.info("validateTransaction:: offer is valid - offerTransId {} - totalFee {} - offerTotalFee {}",
						offerTransId, totalFee, offerTotalFee);
			} else {
				if(totalFee <= 0) {
					// if user doesn't apply offer, the total fee cannot be 0
					logger.error("validateTransaction:: error: invalid order totalFee result {}", false);
					return AuthConstant.ERR_OFFER_INVALID;
				}
			}
			
			if(paymentType == PaymentType.MOMO || paymentType == PaymentType.VNPAY) {
				PaymentOrderWrapper paymentOrderWrapper = paymentTransId != null? restUtil.getPaymentStatus(paymentTransId) : null;
				if(paymentOrderWrapper == null) {
					logger.error("validateTransaction:: error: not found paymentTransId: result {} - transId {}", 
							false, paymentTransId);
					return AuthConstant.ERR_PAYMENT_INVALID;
				}
				
				// if user paid by MoMo or VNPay, then the order totalFee MUST BE equal with payment totalFee
				long paymentTotalFee = Long.parseLong(paymentOrderWrapper.getAmount());
				if(totalFee != paymentTotalFee) {
					logger.error("validateTransaction:: error: inconsistent between order and payment:: "
							+ "result {} - totalFee {} - offerTotalFee {}", 
							false, totalFee, paymentTotalFee);
					return AuthConstant.ERR_PAYMENT_INVALID;
				}
				
				// we should check the paymentTransactionId has never been used by any other orderBooking
				List<OrderBooking> orderBookingsByPaymentTransId = this.orderBookingRepo.findByPaymentTransId(paymentTransId);
				if(orderBookingsByPaymentTransId != null && !orderBookingsByPaymentTransId.isEmpty()) {
					OrderBooking orderBooking = orderBookingsByPaymentTransId.get(0);
					logger.error("validateTransaction:: error: paymentTransId {} has already been used by orderCode {}", 
							paymentTransId, orderBooking.getOrderCode());
					return AuthConstant.ERR_PAYMENT_INVALID;
				}
				
				logger.info("validateTransaction:: payment is valid - paymentTransId {} - totalFee {} - paymentTotalFee {}",
						paymentTransId, totalFee, paymentTotalFee);
			}
		} catch(Exception ex) {
			ret = AuthConstant.ERR_UNKNOWN;;
			logger.error("validatePaymentTransaction:: error {}", ex.getMessage());
		}
		return ret;
	}
	
	/**
	 * Create new order
	 */
	private OrderBooking createOrder(OrderType orderType,
			ParcelDimension parcelSize, VehicleType vehicleType, Long distance,
			String pickupHubCode, String pickupPlace, String pickupAddress,
			Double pickupLat, Double pickupLng, String pickupName,
			String pickupPhoneNumber, String dropOffHubCode,
			String dropOffPlace, String dropOffAddress, Double dropOffLat,
			Double dropOffLng, String dropOffName, String dropOffPhoneNumber,
			Date preferredPickupTime, Long codAmount, Long cashAdvancedAmount,
			Long offerId, Long offerTransId, String offerCode, Long discount, Long paymentMethodId,
			Long transactionId, Long shippingFee, Long codFee,
			Long cashAdvancedFee, Long doorToDoorFee, Long handleWithCareFee,
			Long highValueFee, Long dangerousFee, Long smellingFee,
			Long pickupAtBoxFee, Long deliverToBoxFee,
			Long totalFee, Long vat, String remark, List<String> images,
			Long routeId, Long deliveryLocationId, String dHubCode, 
			String externalServiceId)
			throws OrderException {
		PaymentMethod mth = this.paymentMethodRepo.findOne(paymentMethodId);
		if (mth == null) {
			throw new OrderException(AuthConstant.ERR_PAYMENT_INVALID);
		}
		OrderBooking ord = new OrderBooking();
		try {
			ord.setOrderType(orderType);
			
			// validate payment and offer transaction
			String orderValid = validateTransaction(ord, totalFee, mth.getType(), transactionId, offerTransId);
			if (orderValid == null) {
				// only monitor the log for testing first
//				throw new OrderException(orderValid);
			}
						
			if (vehicleType != null) {
				ord.setVehicleType(vehicleType);
			}
			String username = SecurityUtil.getCurrentUserName();
			// Set username in case of external orders
			if (OrderType.isExternalOrderType(orderType)) {
				username = externalServiceId;
			}
			ord.setCreatedBy(username);

			// Pick-up
			ord = this.setContact(ord, pickupName, pickupPhoneNumber, "", "", true);
			ord = this.setLocation(ord, pickupHubCode, pickupPlace,
					pickupAddress, pickupLat, pickupLng, true);
			// Drop-off
			ord = setContact(ord, dropOffName, dropOffPhoneNumber, "", "", false);
			ord = this.setLocation(ord, dropOffHubCode, dropOffPlace,
					dropOffAddress, dropOffLat, dropOffLng, false);
			// Delivery location
			if (deliveryLocationId != null) {
				Location dLoc = locationRepo.findOne(deliveryLocationId);
				ord.setDeliveryLocation(dLoc);
				ord.setDeliveryHubCode(dHubCode);
			}
			// Payment transaction
			ord.setPaymentType(mth.getType());
			logger.info("Total fee {} - transactionId {}", totalFee, transactionId);
			if ((transactionId == null) 
					&& !PaymentType.CASH.equals(mth.getType()) 
					&& !PaymentType.WALLET.equals(mth.getType()) 
					&& !PaymentType.B2B.equals(mth.getType()) 
					&& (totalFee.longValue() == 0)) {
				logger.info("Generate manual transaction - total fee {}", totalFee);
				transactionId = restUtil.generateManualTransaction();
			}
			if (transactionId != null) {
				ord.addTransaction(transactionId);
				ord.setPaidBySender(true);
				ord.setAmountPaidBySender(totalFee);
			} else if (totalFee.longValue() == 0) {
				ord.setPaidBySender(true);
				ord.setAmountPaidBySender(totalFee);
			}

			if (distance != null) {
				ord.setEstimatedDistance(distance);
			}
			if (preferredPickupTime != null) {
				ord.setPreferredPickupTime(preferredPickupTime);
			}

			// COD
			ord.setCodAmount(codAmount);
			ord.setCodFee(codFee);
			// Cash Advanced
			ord.setCashAdvancedAmount(cashAdvancedAmount);
			ord.setCashAdvancedFee(cashAdvancedFee);

			// Fee
			ord.setShippingFee(shippingFee);
			ord.setDoorToDoorFee(doorToDoorFee);
			ord.setHighValueFee(highValueFee);
			ord.setHandleWithCareFee(handleWithCareFee);
			ord.setDangerousFee(dangerousFee);
			ord.setSmellingFee(smellingFee);
			ord.setPickupAtBoxFee(pickupAtBoxFee);
			if (deliverToBoxFee != null) {
				ord.setDeliverToBoxFee(deliverToBoxFee);
				ord.setEstimatedHour(this.deliverToBoxHourLimit);
			}
			ord.setVat(vat);
			ord.setTotalFee(totalFee);
			ord.setCollectedFromCustomer(totalFee);

			// Offer
			if (offerId != null) {
				ord.setOfferId(offerId);
				ord.setOfferTransId(offerTransId);
				ord.setOfferCode(offerCode);
				ord.setDiscount(discount);
			}			
			// Remark
			if (remark != null) {
				ord.setRemark(remark);
			}
			if (images != null) {
				ord.setImages(images);
			}

			// Status
			switch (orderType) {
			case FO:
			case EXTERNAL_FO:
				ord.setOrderStatus(OrderStatus.FO_SUBMITTED);
				ord.setRetryCount(1); // Dispatching immediately
				break;
			case SO:
			case EXTERNAL_SO:
				ord.setOrderStatus(OrderStatus.SO_SUBMITTED);
				// Mile Info
				ord = this.generateSOMileInfo(ord, parcelSize, routeId);
				break;
			case EO:
			case EXTERNAL_EO:
				ord.setOrderStatus(OrderStatus.EO_SUBMITTED);
				// Mile Info
				ord = this.generateEOMileInfo(ord, parcelSize);
				break;
			default:
				break;
			}
		} catch (Exception ex) {
			logger.error("Failed to create order {}", ex);
			return null;
		}

		return ord;
	}

	private OrderBooking generateSOMileInfo(OrderBooking ord,
			ParcelDimension parcelSize, Long routeId) {
		// Chosen route
		Route rt = null;
		if (routeId != null) {
			rt = routeRepo.findOne(routeId);
		}

		if (rt == null) {
			return null;
		}
		logger.info("generateMileInfo ... route ID {} - partner {}", rt.getId(), rt.getProvider());
		// Partner info
		ord.setPartner(rt.getProvider());

		List<MileInfo> lst = new ArrayList<MileInfo>();
		// From Sender/Hub to Sorting
		MileInfo fMile = this.generateFirstMileInfo(ord, parcelSize);
		if (fMile == null) {
			return null;
		}
		lst.add(fMile);
		// From Sorting/Zone Hub to Bus
		Contact busSrcInfo = contactService.saveContact(rt.getSrcLocation()
				.getPlaceName(), "");
		MileInfo busTransitInfo = mileInfoService.generateMileInfo(ord
				.getPickupLocation().getLevel1(), ord.getDropOffLocation()
				.getLevel1(), MileType.MIDDLE_MILE, MileStatus.INITIAL, fMile
				.getDropoffHubCode(), fMile.getDropoffInfo(), fMile
				.getDropoffLocation(), "", busSrcInfo, rt.getSrcLocation(),
				new Double(0), new Long(0), parcelSize);
		busTransitInfo = this.setBagInfo(busTransitInfo, rt);	
		busTransitInfo.setBusDropoff(true);
		busTransitInfo.setPartner(rt.getProvider());
		busTransitInfo.setRouteId(rt.getId());

		lst.add(busTransitInfo);	
		lst.addAll(this.generateLastMileInfo(ord, parcelSize, rt));
		ord.setMileInfo(lst);
		// logger.info("Delivered by bus {}", ord.getBusDelivery());
		return ord;
	}
	
	private MileInfo setBagInfo(MileInfo mi, Route rt){
		Location src = rt.getSrcLocation();
		Location des = rt.getDesLocation();
		mi.setBagSrcProvince(src.getLevel1());
		mi.setBagDesProvince(des.getLevel1());
		mi.setBagCode(districtService.getBagCode(
				src.getLevel1(), src.getLevel2(),
				des.getLevel1(), des.getLevel2()));
		return mi;
	}
	
	private OrderBooking generateEOMileInfo(OrderBooking ord,
			ParcelDimension parcelSize) {
		// Find route
		List<Route> rl = routeService.findEORoute(
				ord.getPickupLocation().getLevel1(), 
				ord.getDropOffLocation().getLevel1());
		
		if (rl.isEmpty()) {
			logger.info("NOT FOUND ROUTES from {} to {}", 
				ord.getPickupLocation().getLevel1(), 
				ord.getDropOffLocation().getLevel1());
			return null;
		}

		List<MileInfo> lst = new ArrayList<MileInfo>();
		// From Sender/Hub to Sorting
		MileInfo fMile = this.generateFirstMileInfo(ord, parcelSize);
		Route firstRoute = rl.get(0);
		if (fMile == null) {
			if (!firstRoute.is3PL()) {
				return null; // Not support this EO route due to no 3PL
			} else {
				Contact rSrcInfo = contactService.saveContact(firstRoute.getSrcLocation().getPlaceName(), "");
				fMile = mileInfoService.generateMileInfo(
						ord.getPickupLocation().getLevel1(), ord.getDropOffLocation().getLevel1(),
						MileType.FIRST_MILE, MileStatus.INITIAL, 
						"", ord.getPickupInfo(), ord.getPickupLocation(), 
					    "", rSrcInfo, firstRoute.getSrcLocation(), 
					    new Double(0), new Long(0), parcelSize);
				fMile.setPartner(firstRoute.getProvider());
				fMile = this.setBagInfo(fMile, firstRoute);				
				fMile.setBusDropoff(true);
			}			
		}
		lst.add(fMile);
	
		// Transit interchange	
		HubLocationWrapper sorting = null;
		HubLocationWrapper station = null;
		Location desStationLoc = null;
		Contact desStationContact = null;
		for (Route rt : rl) {
			sorting = null;
			station = null;
			logger.info("Middle mile - route ID {} - {} - {}", 
					rt.getId(), rt.getSrcLocation().getPlaceName(), rt.getDesLocation().getPlaceName());
			Contact routeSrcInfo = contactService.saveContact(rt.getSrcLocation().getPlaceName(), "");
			Contact routeDesInfo = contactService.saveContact(rt.getDesLocation().getPlaceName(), "");
			// From Sorting/Zone Hub to Linehaul/3PL
			MileInfo prevMile = lst.get(lst.size() - 1);
			if (!prevMile.getBusDropoff()) {
				MileInfo srcSorting = mileInfoService.generateMileInfo(
						rt.getSource(), rt.getDestination(), 
						MileType.MIDDLE_MILE, MileStatus.INITIAL, 
						prevMile.getDropoffHubCode(), prevMile.getDropoffInfo(), prevMile.getDropoffLocation(), 
						"", routeSrcInfo, rt.getSrcLocation(),
						new Double(0), new Long(0), parcelSize);
				srcSorting.setBusDropoff(true);
				srcSorting = this.setBagInfo(srcSorting, rt);	
				srcSorting.setPartner(rt.getProvider());
				lst.add(srcSorting);
			}
			// From Linehaul/3pL to Sorting/Zone Hub
			Location destination = rt.getDesLocation();
			List<HubLocationWrapper> fsl = hubService.nearbySorting(
					destination.getLevel1(), destination.getLat(), destination.getLng(), 1);
			List<HubLocationWrapper> zhl = hubService.nearbyZoneHub(
					destination.getLevel1(), destination.getLevel2(), 
					destination.getLat(), destination.getLng(), 1);
			if ((zhl != null) && (zhl.size() > 0)) {
				station = zhl.get(0);
				desStationLoc = locationRepo.findOne(station.getLocationId());
				desStationContact = contactService.saveContact(
						station.getName(), "");
			}
			if ((fsl != null) && (fsl.size() > 0)) {
				sorting = fsl.get(0);
				logger.info("Nearby sorting name {} - location ID {}",
						sorting.getName(), sorting.getLocationId());
				Location desSortingLoc = locationRepo.findOne(sorting.getLocationId());
				Contact desSortingContact = contactService.saveContact(
						sorting.getName(), "");
				MileInfo desSorting = mileInfoService.generateMileInfo(
						rt.getSource(), rt.getDestination(), 
						MileType.MIDDLE_MILE, MileStatus.INITIAL, 
						"", routeDesInfo, destination, 
						sorting.getCode(), desSortingContact, desSortingLoc,
						new Double(0), new Long(0), parcelSize);
				desSorting.setPartner(rt.getProvider());
				lst.add(desSorting);
			} else if (station != null) {
				logger.info("Nearby station name {} - location ID {}",
						station.getName(), station.getLocationId());				
				MileInfo desStation = mileInfoService.generateMileInfo(
						rt.getSource(), rt.getDestination(), 
						MileType.MIDDLE_MILE, MileStatus.INITIAL, 
						"", routeDesInfo, destination, 
						station.getCode(), desStationContact, desStationLoc,
						new Double(0), new Long(0), parcelSize);
				desStation.setPartner(rt.getProvider());
				lst.add(desStation);		
			}
		}		
		// From Sorting/Linehaul to Receiver
		Route prevRoute = rl.get(rl.size() - 1);
		MileInfo prevMileInfo = lst.get(lst.size() - 1);
		Location desLoc = ord.getDeliveryLocation();
		if (desLoc == null) {
			desLoc = ord.getDropOffLocation();
		}
		// Linehaul to Receiver
		if (prevMileInfo.getBusDropoff()) {
			MileInfo lastMile = mileInfoService.generateMileInfo(
					prevRoute.getSource(), prevRoute.getDestination(), 
					MileType.LAST_MILE, MileStatus.INITIAL, 
					prevMileInfo.getDropoffHubCode(), prevMileInfo.getDropoffInfo(), prevMileInfo.getDropoffLocation(), 
					"", ord.getDropOffInfo(), desLoc,
					new Double(0), new Long(0), parcelSize);
			lastMile.setPartner(prevRoute.getProvider());
			lst.add(lastMile);
		} else if ((sorting != null) && (station != null)){ // Sorting -> Station -> to Receiver	
			logger.info("Sorting loc {} to station loc {}", 
					prevMileInfo.getDropoffLocation());
			MileInfo desSortingMile = mileInfoService.generateMileInfo(
					prevRoute.getSource(), prevRoute.getDestination(), 
					MileType.MIDDLE_MILE, MileStatus.INITIAL, 
					prevMileInfo.getDropoffHubCode(), prevMileInfo.getDropoffInfo(), prevMileInfo.getDropoffLocation(), 
					station.getCode(), desStationContact, desStationLoc,
					new Double(0), new Long(0), parcelSize);
			lst.add(desSortingMile);
			MileInfo lastMile = mileInfoService.generateMileInfo(
					prevRoute.getSource(), prevRoute.getDestination(), 
					MileType.LAST_MILE, MileStatus.INITIAL, 
					station.getCode(), desStationContact, desStationLoc, 
					ord.getDropOffHubCode(), ord.getDropOffInfo(), desLoc,
					new Double(0), new Long(0), parcelSize);
			lst.add(lastMile);					
		} else if (station != null) { // Station -> Receiver
			MileInfo lastMile = mileInfoService.generateMileInfo(
					prevRoute.getSource(), prevRoute.getDestination(), 
					MileType.LAST_MILE, MileStatus.INITIAL, 
					station.getCode(), desStationContact, desStationLoc,  
					ord.getDropOffHubCode(), ord.getDropOffInfo(), desLoc,
					new Double(0), new Long(0), parcelSize);
			lst.add(lastMile);
		}
		ord.setMileInfo(lst);
		return ord;
	}	

	private MileInfo generateFirstMileInfo(OrderBooking ord,
			ParcelDimension parcelSize) {
		// Get nearby Sorting
		List<HubLocationWrapper> fsl = hubService.nearbySorting(ord
				.getPickupLocation().getLevel1(), ord.getPickupLocation()
				.getLat(), ord.getPickupLocation().getLng(), 1);
		if ((fsl != null) && (fsl.size() > 0)) {
			HubLocationWrapper sorting = fsl.get(0);
			logger.info("Nearby sorting name {} - location ID {}",
					sorting.getName(), sorting.getLocationId());
			Location sortingLoc = locationRepo.findOne(sorting.getLocationId());
			Contact sortingContact = contactService.saveContact(
					sorting.getName(), "");
			Long shipperEarning = soPricingService.calculateDriverEarning(
					MileType.FIRST_MILE, parcelSize, ord.getPickupLocation()
							.getLevel1(), ord.getDropOffLocation().getLevel1(),
					sorting.getDistance());
			if (StringUtils.isEmpty(ord.getPickupHubCode())) {
				return mileInfoService.generateMileInfo(ord.getPickupLocation()
						.getLevel1(), ord.getDropOffLocation().getLevel1(),
						MileType.FIRST_MILE, MileStatus.INPROCESS, ord
								.getPickupHubCode(), ord.getPickupInfo(), ord
								.getPickupLocation(), sorting.getCode(),
						sortingContact, sortingLoc, sorting.getDistance(),
						shipperEarning, parcelSize);
			} else {
				HubDetailWrapper pickupHub = hubService.getDetailByHubCode(ord
						.getPickupHubCode());
				Contact pickupHubContact = contactService.saveContact(
						pickupHub.getName(), "");
				return mileInfoService.generateMileInfo(ord.getPickupLocation()
						.getLevel1(), ord.getDropOffLocation().getLevel1(),
						MileType.FIRST_MILE, MileStatus.INITIAL, pickupHub
								.getCode(), pickupHubContact, pickupHub
								.getLocation(), sorting.getCode(),
						sortingContact, sortingLoc, sorting.getDistance(),
						shipperEarning, parcelSize);
			}
		} else { // Without Sorting
			List<HubLocationWrapper> zhl = hubService.nearbyZoneHub(ord
					.getPickupLocation().getLevel1(), ord.getPickupLocation()
					.getLevel2(), ord.getPickupLocation().getLat(), ord
					.getPickupLocation().getLng(), 1);
			if ((zhl != null) && (zhl.size() > 0)) {
				HubLocationWrapper zoneHub = zhl.get(0);
				Location zhLoc = locationRepo.findOne(zoneHub.getLocationId());
				Contact zhInfo = contactService.saveContact(zoneHub.getName(),
						"");
				Long shipperEarning = soPricingService.calculateDriverEarning(
						MileType.FIRST_MILE, parcelSize, ord
								.getPickupLocation().getLevel1(), ord
								.getDropOffLocation().getLevel1(), zoneHub
								.getDistance());
				if (StringUtils.isEmpty(ord.getPickupHubCode())) { // Sender ->
																	// Zone Hub
					return mileInfoService.generateMileInfo(ord
							.getPickupLocation().getLevel1(), ord
							.getDropOffLocation().getLevel1(),
							MileType.FIRST_MILE, MileStatus.INPROCESS, ord
									.getPickupHubCode(), ord.getPickupInfo(),
							ord.getPickupLocation(), zoneHub.getCode(), zhInfo,
							zhLoc, zoneHub.getDistance(), shipperEarning,
							parcelSize);
				} else { // Pickup Hub -> Zone Hub
					HubDetailWrapper pickupHub = hubService.getDetailByHubCode(ord
							.getPickupHubCode());
					Contact pickupHubContact = contactService.saveContact(
							pickupHub.getName(), "");
					return mileInfoService.generateMileInfo(ord
							.getPickupLocation().getLevel1(), ord
							.getDropOffLocation().getLevel1(),
							MileType.FIRST_MILE, MileStatus.INITIAL, pickupHub
									.getCode(), pickupHubContact, pickupHub
									.getLocation(), zoneHub.getCode(), zhInfo,
							zhLoc, zoneHub.getDistance(), shipperEarning,
							parcelSize);
				}
			}
		}
		return null;
	}	
	

	private List<MileInfo> generateLastMileInfo(OrderBooking ord,
			ParcelDimension parcelSize, Route rt) {
		List<MileInfo> ml = new ArrayList<MileInfo>();
		Location dLoc = ord.getDeliveryLocation();
		Contact linehaulDesInfo = contactService.saveContact(rt.getDesLocation().getPlaceName(), "");

		// Get nearby Sorting & Zone Hub
		List<HubLocationWrapper> fsl = hubService.nearbySorting(ord
				.getDropOffLocation().getLevel1(), ord.getDropOffLocation()
				.getLat(), ord.getDropOffLocation().getLng(), 1);
		List<HubLocationWrapper> zhl = hubService.nearbyZoneHub(ord
				.getDropOffLocation().getLevel1(), ord.getDropOffLocation()
				.getLevel2(), ord.getDropOffLocation().getLat(), ord
				.getDropOffLocation().getLng(), 1);

		if ((fsl != null) && (fsl.size() > 0) && (zhl != null)
				&& (zhl.size() > 0)) {
			HubLocationWrapper sorting = fsl.get(0);
			Location sortingLoc = locationRepo.findOne(sorting.getLocationId());
			Contact sortingInfo = contactService.saveContact(sorting.getName(),
					"");
			// Bus -> Sorting
			MileInfo mMileInfo = mileInfoService.generateMileInfo(ord
					.getPickupLocation().getLevel1(), ord.getDropOffLocation()
					.getLevel1(), MileType.MIDDLE_MILE, MileStatus.INITIAL, "",
					linehaulDesInfo, rt.getDesLocation(), sorting.getCode(),
					sortingInfo, sortingLoc, new Double(0), new Long(0),
					parcelSize);
			ml.add(mMileInfo);

			HubLocationWrapper zoneHub = zhl.get(0);
			Location zhLoc = locationRepo.findOne(zoneHub.getLocationId());
			Contact zhInfo = contactService.saveContact(zoneHub.getName(), "");
			MileInfo hMileInfo = mileInfoService.generateMileInfo(ord
					.getPickupLocation().getLevel1(), ord.getDropOffLocation()
					.getLevel1(), MileType.MIDDLE_MILE, MileStatus.INITIAL,
					sorting.getCode(), sortingInfo, sortingLoc, zoneHub
							.getCode(), zhInfo, zhLoc, new Double(0), new Long(
							0), parcelSize);
			ml.add(hMileInfo);
			ml = this.zoneHubToDestination(ml, ord, dLoc, zoneHub, zhInfo,
					zhLoc, parcelSize, rt);
		} else if ((zhl != null) && (zhl.size() > 0)) {
			// Bus -> Zone Hub
			HubLocationWrapper zoneHub = zhl.get(0);
			Location zhLoc = locationRepo.findOne(zoneHub.getLocationId());
			Contact zhInfo = contactService.saveContact(zoneHub.getName(), "");
			MileInfo bhMileInfo = mileInfoService.generateMileInfo(ord
					.getPickupLocation().getLevel1(), ord.getDropOffLocation()
					.getLevel1(), MileType.MIDDLE_MILE, MileStatus.INITIAL, "",
					linehaulDesInfo, rt.getDesLocation(), zoneHub.getCode(), zhInfo,
					zhLoc, new Double(0), new Long(0), parcelSize);
			ml.add(bhMileInfo);
			ml = this.zoneHubToDestination(ml, ord, dLoc, zoneHub, zhInfo,
					zhLoc, parcelSize, rt);
		} else { // Linehaul or 3PL delivery
			ord.setBusDelivery(true);
			if (dLoc != null) {
				MileInfo lMileInfo = mileInfoService.generateMileInfo(ord
						.getPickupLocation().getLevel1(), ord
						.getDropOffLocation().getLevel1(), MileType.LAST_MILE,
						MileStatus.INITIAL, "", linehaulDesInfo,
						rt.getDesLocation(), "", ord.getDropOffInfo(), dLoc,
						new Double(0), new Long(0), parcelSize);
				ml.add(lMileInfo);
			} else { // Bus -> Home
				MileInfo lMileInfo = mileInfoService.generateMileInfo(ord
						.getPickupLocation().getLevel1(), ord
						.getDropOffLocation().getLevel1(), MileType.LAST_MILE,
						MileStatus.INITIAL, "", linehaulDesInfo,
						rt.getDesLocation(), "", ord.getDropOffInfo(), ord
								.getDropOffLocation(), new Double(0), new Long(
								0), parcelSize);
				ml.add(lMileInfo);
			}
		}

		return ml;
	}

	private List<MileInfo> zoneHubToDestination(List<MileInfo> ml,
			OrderBooking ord, Location dLoc, HubLocationWrapper zoneHub,
			Contact zhInfo, Location zhLoc, ParcelDimension parcelSize, Route rt) {
		if (dLoc != null) { // Collect at Zone Hub
			MileInfo lMileInfo = mileInfoService.generateMileInfo(ord
					.getPickupLocation().getLevel1(), ord.getDropOffLocation()
					.getLevel1(), MileType.LAST_MILE, MileStatus.INITIAL,
					zoneHub.getCode(), zhInfo, zhLoc, zoneHub.getCode(), ord
							.getDropOffInfo(), zhLoc, new Double(0),
					new Long(0), parcelSize);
			ml.add(lMileInfo);
		} else if (StringUtils.isEmpty(ord.getDropOffHubCode())) {
			// Zone Hub -> Home
			MileInfo lMileInfo = mileInfoService.generateMileInfo(ord
					.getPickupLocation().getLevel1(), ord.getDropOffLocation()
					.getLevel1(), MileType.LAST_MILE, MileStatus.INITIAL,
					zoneHub.getCode(), zhInfo, zhLoc, ord.getDropOffHubCode(),
					ord.getDropOffInfo(), ord.getDropOffLocation(), zoneHub
							.getDistance(), new Long(0), parcelSize);
			ml.add(lMileInfo);
		} else { // Zone Hub to Service Point
			HubDetailWrapper dropoffHub = hubService.getDetailByHubCode(ord
					.getDropOffHubCode());
			Contact dropoffHubInfo = contactService.saveContact(
					dropoffHub.getName(), "");
			if (!ord.getDropOffHubCode().equals(zoneHub.getCode())) {
				// Zone Hub -> Service Point
				MileInfo spMileInfo = mileInfoService.generateMileInfo(ord
						.getPickupLocation().getLevel1(), ord
						.getDropOffLocation().getLevel1(), MileType.LAST_MILE,
						MileStatus.INITIAL, zoneHub.getCode(), zhInfo, zhLoc,
						dropoffHub.getCode(), dropoffHubInfo, dropoffHub
								.getLocation(), zoneHub.getDistance(),
						new Long(0), parcelSize);
				ml.add(spMileInfo);
			}
			MileInfo lMileInfo = mileInfoService.generateMileInfo(ord
					.getPickupLocation().getLevel1(), ord.getDropOffLocation()
					.getLevel1(), MileType.LAST_MILE, MileStatus.INITIAL,
					dropoffHub.getCode(), dropoffHubInfo, dropoffHub
							.getLocation(), ord.getDropOffHubCode(), ord
							.getDropOffInfo(), ord.getDropOffLocation(),
					new Double(0), new Long(0), parcelSize);
			ml.add(lMileInfo);
		}
		return ml;
	}

	/**
	 * Submit order with single parcel.
	 * 
	 * @param orderType
	 * @param parcelSize
	 * @param goodsCategory
	 * @param distance
	 * @param pickupAddress
	 * @param pickupLat
	 * @param pickupLng
	 * @param pickupName
	 * @param pickupPhoneNumber
	 * @param dropOffAddress
	 * @param dropOffLat
	 * @param dropOffLng
	 * @param dropOffName
	 * @param dropOffPhoneNumber
	 * @param preferredPickupTime
	 * @param codAmount
	 * @param cashAdvancedAmount
	 * @param offerCode
	 * @param paymentMethodId
	 * @param shippingFee
	 * @param codFee
	 * @param cashAdvancedFee
	 * @param handleWithCareFee
	 * @param highValueFee
	 * @param dangerousFee
	 * @param smellingFee
	 * @param totalFee
	 * @return
	 * @throws BoxException
	 */
	@Transactional(rollbackFor = Exception.class)
	public OrderDetailWrapper submitOrder(
			OrderType orderType, VehicleType vehicleType, 
			ParcelDimension parcelSize, Long dSize, Long rSize, Long cSize, Double weight,
			GoodsCategory goodsCategory, Long distance,
			Long pickupBoxId, String pickupHubCode, String pickupPlace, String pickupAddress, Double pickupLat, Double pickupLng, 
			String pickupName, String pickupPhoneNumber, 
			String dropOffHubCode, String dropOffPlace, String dropOffAddress, Double dropOffLat, Double dropOffLng, 
			String dropOffName, String dropOffPhoneNumber,
			Date preferredPickupTime, Long codAmount, Long cashAdvancedAmount,
			String offerCode, Long discount, 
			Long paymentMethodId, Long transactionId, 
			Long shippingFee, Long codFee, Long cashAdvancedFee, Long doorToDoorFee, 
			Long handleWithCareFee, Long highValueFee, Long dangerousFee, Long smellingFee,
			Long pickupAtBoxFee, Long deliverToBoxFee,
			Long preTotalFee, Long totalFee, Long vat, 
			String remark, Boolean doorToDoor,
			Boolean handleWithCare, Boolean highValue, Boolean dangerous, Boolean smelling, 
			List<String> images, Long routeId, Long deliveryLocationId, String deliveryHubCode) throws BoxException, OrderException {
		logger.info(
				"submitOrder - orderType {} - vehicleType {} - pickupAddress {} - dropOffAddress {}",
				orderType, vehicleType, pickupAddress, dropOffAddress);
		OrderBooking ord = this.submitNewOrder(orderType, vehicleType,
				parcelSize, dSize, rSize, cSize, weight, goodsCategory, distance,
				pickupBoxId, pickupHubCode, pickupPlace, pickupAddress, pickupLat,
				pickupLng, pickupName, pickupPhoneNumber, dropOffHubCode,
				dropOffPlace, dropOffAddress, dropOffLat, dropOffLng,
				dropOffName, dropOffPhoneNumber, preferredPickupTime,
				codAmount, cashAdvancedAmount, offerCode, discount,
				paymentMethodId, transactionId, shippingFee, codFee,
				cashAdvancedFee, doorToDoorFee, handleWithCareFee,
				highValueFee, dangerousFee, smellingFee, 
				pickupAtBoxFee, deliverToBoxFee,
				preTotalFee, totalFee, vat, remark,
				doorToDoor, handleWithCare, highValue, dangerous, smelling,
				images, routeId, deliveryLocationId, deliveryHubCode, null);

		return new OrderDetailWrapper(ord);
	}

	/**
	 * Only reserve cell for Locker. Not support to reserve Service Point for
	 * maximize capacity.
	 */
	private void reserveBoxForOrder(String hubCode, Long boxId, 
			OrderBooking order, String secretKey) {
		logger.info("reserveBoxForOrder {} at hub {} for orderCode {} - secretKey {}", 
				boxId, hubCode, order.getOrderCode(), secretKey);
		if (boxId == null) {
			return;
		}
		try {
			Hub hub = hubService.validateLocker(hubCode);
			Box box = hub.getBox(boxId);		
			logger.info("Found box {} {} at hub {}", 
					box.getId(), box.getCode(), hub.getCode());
			hubService.reserveBox(hub, box, order, secretKey);
			order.setPickupAtBox(true);
		} catch (BoxException bx) {
			logger.warn("{} - NOT RESERVE BOX {} at hub {} for orderCode {}", 
					bx.getErrorCode(), boxId, hubCode, order.getOrderCode());
		} catch (Exception ex) {
			logger.warn("NOT RESERVE BOX {} at hub {} for orderCode {}", 
					boxId, hubCode, order.getOrderCode());
			logger.error("Exception {}", ex);
		}
	}
	
	public void reserveBoxForOrder(String hubCode, String orderCode,
			ParcelDimension parcelSize) {
		// Validate locker
		try {
			Hub hub = hubService.validateLocker(hubCode);		
			Box box = hubService.validateBox(hub, orderCode);
			// Only reserve box if no associated box
			if (box == null) {
				boxTokenService.generateBoxToken(orderCode, parcelSize, hub);
			}
		} catch (BoxException bx) {
			logger.info("Not reserve box at hub {} - orderCode {} - parcelSize {}", 
					hubCode, orderCode, parcelSize);
		}
	}
	
	public void reserveDropoffBoxForOrder(String orderCode) throws BoxException, OrderException {
		OrderBooking ord = orderBookingRepo.findByOrderCode(orderCode);
		if (ord == null) {
			throw new OrderException(AuthConstant.ERR_ORDER_NOT_FOUND);
		}	
		
		ExternalApiKey apiKey = apiKeyService.findByServiceId(ord.getCreatedBy());
		String mailGroup = (apiKey != null) && (apiKey.getServiceInfo() != null) ? 
				apiKey.getServiceInfo().getEmail() : "";
		
		this.reserveDropoffBoxForOrder(ord, mailGroup);
	}
	
	public void reserveDropoffBoxForOrder(String orderCode, String mailGroup) throws BoxException, OrderException {
		OrderBooking ord = orderBookingRepo.findByOrderCode(orderCode);
		if (ord == null) {
			throw new OrderException(AuthConstant.ERR_ORDER_NOT_FOUND);
		}
		this.reserveDropoffBoxForOrder(ord, mailGroup);
	}
	
	// Only support to drop-off at iLogic Locker
	public void reserveDropoffBoxForOrder(OrderBooking ord, String mailGroup) throws BoxException, OrderException{	
		String hubCode = ord.getDropOffHubCode();
		if (StringUtils.isEmpty(hubCode)) {
			throw new OrderException(AuthConstant.ERR_HUB_NOTFOUND);
		}
		// Validate locker
		Hub hub = hubService.validateLocker(hubCode);
		Box box = hubService.validateBox(hub, ord.getOrderCode());
		// Only reserve box if no associated box
		if (box == null) {		
			ParcelDimension parcelSize = ord.getParcels().get(0).getSize();
			boxTokenService.generateBoxToken(ord, parcelSize, hub);
		}
		// Send email		
		if (!StringUtils.isEmpty(mailGroup)) {
			restUtil.sendBoxReservationEmail(mailGroup, ord.getOrderCode(), ord.getPartnerWaybill(), 
					hub, this.websiteDomain);
		}
	}

	/**
	 * Get driver & iLogic earning ie 80% of order fee
	 * 
	 * @return
	 */
	private OrderBooking calculateEarning(OrderBooking ord) {
		switch (ord.getOrderType()) {
		case FO:
		case EXTERNAL_FO:
			// Driver earning
			Long orderFee = ord.getOrderFee();
			Long driverEarning = pricingRuleService.applySpecialRule(
					orderFee, AuthConstant.DRIVER_EARNING);
			List<SpecialPricingRule> rl = pricingRuleService
					.getSpecialRules(AuthConstant.ROUND_UP_DRIVER_EARNING);
			if ((rl != null) && (rl.size() > 0)) {
				Long roundUpVal = rl.get(0).getRuleValue();
				driverEarning = MathUtil.roundUp(driverEarning, roundUpVal);
			}
			ord.setDriverEarning(driverEarning);
			// iLogic earning
			ord.setiLogicEarning(ord.getTotalFee() - driverEarning - ord.getVat());
			logger.info("FO order - orderFee {} - driverEarning {} - iLogic earning {}",
					orderFee, driverEarning, ord.getiLogicEarning());
			break;
		default:
			break;
		}

		return ord;
	}

	public OrderBooking generateCodes(OrderBooking ord) {
		// Order code
		String orderCode = keyService.generateOrderCode(ord);
		//logger.info("Generated order code {}", orderCode);
		ord.setOrderCode(orderCode);

		// Generate route
		String route = keyService.generateRoute(ord);
		// logger.info("Generated order route {}", route);
		ord.setRoute(route);

		return orderBookingRepo.save(ord);
	}

	public List<OrderBooking> getDeliveredOrderList(String dropOffPhoneNumber,
			int page, int size) {
		PageRequest pageRequest = new PageRequest(page, size,
				Sort.Direction.DESC, "created");
		List<OrderBooking> ordList = orderBookingRepo.findByDropOffInfoPhoneNumber(dropOffPhoneNumber, pageRequest);
		return ordList;
	}

	/**
	 * Get list of created orders by this account.
	 * 
	 * @param page
	 *            zero-based page index.
	 * @param size
	 *            the size of the page to be returned.
	 * @return
	 */

	public List<OrderWrapper> getCreatedOrderList(OrderType orderType, List<OrderStatus> orderStatus, int page, int size) {		
		logger.info(
				"getCreatedOrderList - orderType {} - #orderStatus {} - page {} - size {}",
				orderType, orderStatus != null ? orderStatus.size() : "ALL STATUS", page, size);
		
		final CriteriaBuilder cb = em.getCriteriaBuilder();
		final CriteriaQuery<OrderBooking> query = cb.createQuery(OrderBooking.class);
		final Root<OrderBooking> root = query.from(OrderBooking.class);		

		List<Predicate> conditions = new ArrayList<Predicate>();
		String username = SecurityUtil.getCurrentUserName();
		conditions.add(cb.equal(root.get("createdBy"), username));
		if (orderType != null) {
			conditions.add(cb.equal(root.get("orderType"), orderType));
		}
		if ((orderStatus != null) && (orderStatus.size() > 0)) {
			conditions.add(root.get("orderStatus").in(orderStatus));
		}

		query.where(cb.and(conditions.toArray(new Predicate[0]))).orderBy(cb.desc(root.get("orderCode")));
		final List<OrderBooking> ordList = em.createQuery(query)
				.setFirstResult((page) * size).setMaxResults(size)
				.getResultList();
		
		return OrderWrapper.wrapOrderList(ordList);
	}

	/**
	 * Get list of delivered orders.
	 * 
	 * @param page
	 *            zero-based page index.
	 * @param size
	 *            the size of the page to be returned.
	 * @return
	 */
	public List<OrderWrapper> getReceivedOrderList(OrderType orderType, List<OrderStatus> orderStatus, int page, int size) {
		logger.info(
				"getCreatedOrderList - orderType {} - #orderStatus {} - page {} - size {}",
				orderType, orderStatus != null ? orderStatus.size() : "ALL STATUS", page, size);
		
		final CriteriaBuilder cb = em.getCriteriaBuilder();
		final CriteriaQuery<OrderBooking> query = cb.createQuery(OrderBooking.class);
		final Root<OrderBooking> root = query.from(OrderBooking.class);		
		final Join<OrderBooking, Contact> dropOffInfo = root.join("dropOffInfo");
		
		List<Predicate> conditions = new ArrayList<Predicate>();
		String username = SecurityUtil.getCurrentUserName();
		conditions.add(cb.equal(dropOffInfo.get("phoneNumber"), username));
		if (orderType != null) {
			conditions.add(cb.equal(root.get("orderType"), orderType));
		}
		if ((orderStatus != null) && (orderStatus.size() > 0)) {
			conditions.add(root.get("orderStatus").in(orderStatus));
		}

		query.where(cb.and(conditions.toArray(new Predicate[0]))).orderBy(cb.desc(root.get("orderCode")));
		final List<OrderBooking> ordList = em.createQuery(query)
				.setFirstResult((page) * size).setMaxResults(size)
				.getResultList();
		
		return OrderWrapper.wrapOrderList(ordList);
	}

	/**
	 * Get list of assigned orders to this account
	 * 
	 * @param page
	 *            zero-based page index.
	 * @param size
	 *            the size of the page to be returned.
	 * @return
	 */
	public List<OrderWrapper> getAssignedOrderList(
			List<OrderStatus> statusList, Role role, Boolean operating,
			int page, int size) {
		String username = SecurityUtil.getCurrentUserName();
		logger.info(
				"getAssignedOrderList - username {} - statusList {} - role {} - operating {} - page {} - size {}",
				username, statusList, role, operating, page, size);
		final CriteriaBuilder cb = em.getCriteriaBuilder();
		final CriteriaQuery<Tuple> query = cb.createTupleQuery();
		final Root<OrderBooking> root = query.from(OrderBooking.class);
		final Join<OrderBooking, MileInfo> mileInfo = root.join("mileInfo", JoinType.LEFT);

		List<Predicate> conditions = new ArrayList<Predicate>();
		// Current mile -> Get current assignment. Otherwise -> Get history
		if ((operating != null) && (operating)) { 
				conditions.add(
					cb.or(root.get("orderType").in(OrderType.getFOTypes()),
						  root.get("orderType").in(OrderType.getPOTypes()),
						  cb.and(root.get("orderType").in(OrderType.getSOEOTypes()), 
							     cb.equal(mileInfo.get("mileStatus"), MileStatus.INPROCESS))));
		}
		String likeUserName = "%" + username + "%";
		if (role == null) {
			conditions.add(
					cb.or(
						cb.and(root.get("orderType").in(OrderType.getFOTypes()),
					           cb.like(root.get("shipper"), likeUserName)), 
						cb.and(root.get("orderType").in(OrderType.getPOTypes()),
						           cb.like(root.get("shipper"), likeUserName)),
					    cb.and(root.get("orderType").in(OrderType.getSOEOTypes()), 
					    	   cb.like(mileInfo.get("assignee"), likeUserName))));
		} else {
			conditions.add(
					cb.or(
						cb.and(root.get("orderType").in(OrderType.getFOTypes()),
							   cb.like(root.get("shipper"), likeUserName),
						       cb.equal(root.get("shipperRole"), role)),
						cb.and(root.get("orderType").in(OrderType.getPOTypes()),
								   cb.like(root.get("shipper"), likeUserName),
							       cb.equal(root.get("shipperRole"), role)), 
					    cb.and(root.get("orderType").in(OrderType.getSOEOTypes()),
							   cb.like(mileInfo.get("assignee"), likeUserName), 
						       cb.equal(mileInfo.get("assigneeRole"), role))));
		}

		if ((statusList != null) && (statusList.size() > 0)) {
			conditions.add(root.get("orderStatus").in(statusList));
		}

		query.multiselect(root, mileInfo);
		query.where(cb.and(conditions.toArray(new Predicate[0]))).orderBy(
				cb.desc(root.get("created")));
		final List<Tuple> ordList = em.createQuery(query)
				.setFirstResult((page) * size).setMaxResults(size)
				.getResultList();

		// Wrap data
		List<OrderWrapper> retList = ordList.stream().map(t -> {			
				OrderBooking od = (OrderBooking) t.get(0);
				MileInfo mi = (MileInfo) t.get(1);	
				return new OrderWrapper(od, mi);		
			}).collect(Collectors.toList());
		return retList;
	}

	/**
	 * Get list of INBOUND/OUTBOUND sorting orders working with linehaul
	 * 
	 * @param page
	 *            zero-based page index.
	 * @param size
	 *            the size of the page to be returned.
	 * @return
	 */
	public List<OrderWrapper> getLinehaulOrderList(String code,
			SortingOperation operation, int page, int size) {
		logger.info(
				"getSortingOrderList - sorting code {} - operation {} - page {} - size {}",
				code, operation, page, size);
		final CriteriaBuilder cb = em.getCriteriaBuilder();
		final CriteriaQuery<Tuple> query = cb.createTupleQuery();

		final Root<OrderBooking> root = query.from(OrderBooking.class);
		final Join<OrderBooking, MileInfo> mileInfo = root.join("mileInfo", JoinType.INNER);

		List<Predicate> conditions = new ArrayList<Predicate>();
		// Current mile
		conditions.add(cb.equal(mileInfo.get("mileStatus"), MileStatus.INPROCESS));
		
		if (SortingOperation.SORTING_OUTBOUND.equals(operation)) {
			OrderStatus[] st = { OrderStatus.SO_WITH_SORTING, OrderStatus.EO_WITH_SORTING };
			List<OrderStatus> statusList = Arrays.asList(st);
			conditions.add(root.get("orderStatus").in(statusList));
			conditions.add(cb.equal(mileInfo.get("pickupHubCode"), code));
			// Sorting to Linehaul
			conditions.add(cb.equal(mileInfo.get("busDropoff"), true));
		} else { // SORTING_INBOUND
			OrderStatus[] st = { OrderStatus.SO_WITH_LINEHAUL, OrderStatus.EO_WITH_LINEHAUL };
			List<OrderStatus> statusList = Arrays.asList(st);
			conditions.add(root.get("orderStatus").in(statusList));
			conditions.add(cb.equal(mileInfo.get("dropoffHubCode"), code));
		}

		query.multiselect(root, mileInfo);
		query.where(cb.and(conditions.toArray(new Predicate[0]))).orderBy(
				cb.asc(root.get("created")));
		List<Tuple> ordList = null;
		if (size > 0) {
			ordList = em.createQuery(query)
				.setFirstResult((page) * size).setMaxResults(size)
				.getResultList();
		} else {
			ordList = em.createQuery(query).getResultList();
		}

		List<OrderWrapper> retList = 
				ordList.stream().map(t -> {			
					OrderBooking od = (OrderBooking) t.get(0);
					MileInfo mi = (MileInfo) t.get(1);	
					return new OrderWrapper(od, mi);		
				}).collect(Collectors.toList());		
		return retList;
	}

	/**
	 * Get list of INBOUND/OUTBOUND zone hub orders working with linehaul
	 * 
	 * @param page
	 *            zero-based page index.
	 * @param size
	 *            the size of the page to be returned.
	 * @return
	 */
	public List<OrderWrapper> getStationLinehaulOrderList(String code,
			HubOperation operation, int page, int size) {
		logger.info(
				"getStationOrderList - hub code {} - operation {} - page {} - size {}",
				code, operation, page, size);
		final CriteriaBuilder cb = em.getCriteriaBuilder();
		final CriteriaQuery<Tuple> query = cb.createTupleQuery();

		final Root<OrderBooking> root = query.from(OrderBooking.class);
		final Join<OrderBooking, MileInfo> mileInfo = root.join("mileInfo", JoinType.INNER);
		
		List<Predicate> conditions = new ArrayList<Predicate>();
		// Only current mile
		conditions.add(cb.equal(mileInfo.get("mileStatus"), MileStatus.INPROCESS));		
		
		if (HubOperation.HUB_OUTBOUND.equals(operation)) {
			OrderStatus[] st = { OrderStatus.SO_AT_HUB, OrderStatus.EO_AT_HUB };
			List<OrderStatus> statusList = Arrays.asList(st);
			conditions.add(root.get("orderStatus").in(statusList));			
			conditions.add(cb.equal(mileInfo.get("pickupHubCode"), code));
			// Zone hub to Linehaul
			conditions.add(cb.equal(mileInfo.get("busDropoff"), true));
		} else { // HUB_INBOUND
			OrderStatus[] st = { OrderStatus.SO_WITH_LINEHAUL, OrderStatus.EO_WITH_LINEHAUL };
			List<OrderStatus> statusList = Arrays.asList(st);
			conditions.add(root.get("orderStatus").in(statusList));
			conditions.add(cb.equal(mileInfo.get("dropoffHubCode"), code));
		}

		query.multiselect(root, mileInfo);
		query.where(cb.and(conditions.toArray(new Predicate[0]))).orderBy(
				cb.asc(root.get("created")));
		final List<Tuple> ordList = em.createQuery(query)
				.setFirstResult((page) * size).setMaxResults(size)
				.getResultList();

		return ordList.stream().map(t -> {			
					OrderBooking od = (OrderBooking) t.get(0);
					MileInfo mi = (MileInfo) t.get(1);
					return new OrderWrapper(od, mi);		
				}).collect(Collectors.toList());
	}

	public String updateBlackList(Long orderId, String blUserName) {
		OrderBooking ord = orderBookingRepo.findOne(orderId);
		if (ord == null) {
			return AuthConstant.ERR_ORDER_NOT_FOUND;
		}
		// Update black list
		String bl = ord.getBlackList();
		bl = (bl != null) ? (bl + "," + blUserName) : blUserName;
		ord.setBlackList(bl);
		// Update list of potential shippers
		String shipper = ord.getShipper();
		shipper = (shipper != null) ? shipper.replace(blUserName, "").replace(
				"," + blUserName, "") : "";
		ord.setShipper(shipper.trim());

		if (shipper.isEmpty()) {
			switch (ord.getOrderStatus()) {
			case FO_ACCEPTED:
				ord.setOrderStatus(OrderStatus.FO_REJECTED_BY_SHIPPER);
				break;
			case FO_DISPATCHED:
				ord.setOrderStatus(OrderStatus.FO_DISPATCHED_FAIL);
				break;
			case SO_PICKUP_ACCEPTED:
				ord.setOrderStatus(OrderStatus.SO_REJECTED_BY_SHIPPER);
				break;
			case SO_PICKUP_DISPATCHED:
				ord.setOrderStatus(OrderStatus.SO_PICKUP_DISPATCHED_FAIL);
				break;
			case EO_PICKUP_ACCEPTED:
				ord.setOrderStatus(OrderStatus.EO_REJECTED_BY_SHIPPER);
				break;
			case EO_PICKUP_DISPATCHED:
				ord.setOrderStatus(OrderStatus.EO_PICKUP_DISPATCHED_FAIL);
				break;
			default:
				break;
			}
		}

		ord = orderBookingRepo.save(ord);

		// Notify customer about order status changed
		if (customerFOStatuses.contains(ord.getOrderStatus())
				|| customerSOStatuses.contains(ord.getOrderStatus())
				|| customerEOStatuses.contains(ord.getOrderStatus())) {
			// TODO Will be removed if already handling socket
			restUtil.notifyFcm(ord.getId(), ord.getCreatedBy(), "",
					ord.getOrderCode(), ord.getOrderStatus(), "", "", "");
		}

		logger.info(
				"updateBlackList - order {} - orderStatus {} - assignee {} - blackList {} ",
				ord.getId(), ord.getOrderStatus(), ord.getShipper(),
				ord.getBlackList());
		return null;

	}

	private List<OrderStatus> getFOStatusTransition(OrderStatus orderStatus) {
		List<OrderStatus> currentStatusList = new ArrayList<OrderStatus>();
		switch (orderStatus) {
		case FO_AT_HUB:
			currentStatusList.add(OrderStatus.FO_SUBMITTED);
			currentStatusList.add(OrderStatus.FO_FOUND);
			break;
		case FO_CANCELLED:
			currentStatusList.add(OrderStatus.FO_SUBMITTED);
			currentStatusList.add(OrderStatus.FO_DISPATCHED);
			currentStatusList.add(OrderStatus.FO_DISPATCHED_FAIL);
			currentStatusList.add(OrderStatus.FO_ACCEPTED);
			currentStatusList.add(OrderStatus.FO_REJECTED_BY_SHIPPER);
			break;
		case FO_DISPATCHED:
			currentStatusList.add(OrderStatus.FO_SUBMITTED);
			currentStatusList.add(OrderStatus.FO_AT_HUB);
			currentStatusList.add(OrderStatus.FO_DISPATCHED_FAIL);
			currentStatusList.add(OrderStatus.FO_DISPATCHED);
			currentStatusList.add(OrderStatus.FO_REJECTED_BY_SHIPPER);
			break;
		case FO_DISPATCHED_FAIL:
			currentStatusList.add(OrderStatus.FO_SUBMITTED);
			currentStatusList.add(OrderStatus.FO_AT_HUB);
			currentStatusList.add(OrderStatus.FO_DISPATCHED_FAIL);
			currentStatusList.add(OrderStatus.FO_DISPATCHED);
			break;
		case FO_REJECTED_BY_SHIPPER:
			currentStatusList.add(OrderStatus.FO_ACCEPTED);
			currentStatusList.add(OrderStatus.FO_DISPATCHED);
			break;
		case FO_REJECTED_BY_SYSTEM:
			currentStatusList.add(OrderStatus.FO_SUBMITTED);
			currentStatusList.add(OrderStatus.FO_ACCEPTED);
			currentStatusList.add(OrderStatus.FO_AT_HUB);
			currentStatusList.add(OrderStatus.FO_DISPATCHED_FAIL);
			currentStatusList.add(OrderStatus.FO_DISPATCHED);
			break;
		case FO_ACCEPTED:
			currentStatusList.add(OrderStatus.FO_DISPATCHED);
			break;
		case FO_WITH_RIDER:
			currentStatusList.add(OrderStatus.FO_ACCEPTED);
			break;
		case FO_IN_DELIVERY:
			currentStatusList.add(OrderStatus.FO_WITH_RIDER);
			break;
		case FO_AT_HUB_FOR_COLLECTION:
			currentStatusList.add(OrderStatus.FO_IN_DELIVERY);
			currentStatusList.add(OrderStatus.FO_FOUND);
			break;
		case FO_DELIVERED:
			currentStatusList.add(OrderStatus.FO_IN_DELIVERY);
			currentStatusList.add(OrderStatus.FO_AT_HUB_FOR_COLLECTION);
			currentStatusList.add(OrderStatus.FO_FOUND);
			currentStatusList.add(OrderStatus.FO_DELIVERY_FAIL);
			break;
		case FO_DELIVERY_FAIL:
			currentStatusList.add(OrderStatus.FO_IN_DELIVERY);
			currentStatusList.add(OrderStatus.FO_AT_HUB_FOR_COLLECTION);
			break;
		case FO_AT_HUB_FOR_RETURN:
			currentStatusList.add(OrderStatus.FO_AT_HUB);
			currentStatusList.add(OrderStatus.FO_DELIVERY_FAIL);
			currentStatusList.add(OrderStatus.FO_FOUND);
			break;
		case FO_COLLECTED_BY_ILOGIC:
			currentStatusList.add(OrderStatus.FO_AT_HUB_FOR_COLLECTION);
			currentStatusList.add(OrderStatus.FO_DELIVERY_FAIL);
			break;
		case FO_RETURNED_TO_ILOGIC:
			currentStatusList.add(OrderStatus.FO_DELIVERY_FAIL);
			currentStatusList.add(OrderStatus.FO_AT_HUB_FOR_RETURN);
			currentStatusList.add(OrderStatus.FO_COLLECTED_BY_ILOGIC);
			break;
		case FO_RETURNED_TO_SENDER:
			currentStatusList.add(OrderStatus.FO_DELIVERY_FAIL);
			currentStatusList.add(OrderStatus.FO_FOUND);
			break;
		case FO_DELIVERED_BY_ILOGIC:
			currentStatusList.add(OrderStatus.FO_AT_HUB_FOR_RETURN);
			currentStatusList.add(OrderStatus.FO_RETURNED_TO_ILOGIC);
			break;
		case FO_DISPOSED:
			currentStatusList.add(OrderStatus.FO_RETURNED_TO_ILOGIC);
			break;
		case FO_LOST:
			currentStatusList.add(OrderStatus.FO_AT_HUB);
			currentStatusList.add(OrderStatus.FO_WITH_RIDER);
			currentStatusList.add(OrderStatus.FO_IN_DELIVERY);
			currentStatusList.add(OrderStatus.FO_DELIVERY_FAIL);
			currentStatusList.add(OrderStatus.FO_AT_HUB_FOR_COLLECTION);
			currentStatusList.add(OrderStatus.FO_AT_HUB_FOR_RETURN);
			currentStatusList.add(OrderStatus.FO_RETURNED_TO_ILOGIC);
			break;
		case FO_FOUND:
			currentStatusList.add(OrderStatus.FO_LOST);
			currentStatusList.add(OrderStatus.FO_LOST_CONFIRMED);
			break;
		case FO_LOST_CONFIRMED:
			currentStatusList.add(OrderStatus.FO_LOST);
			break;
		default:
			break;
		}

		return currentStatusList;
	}

	private List<OrderStatus> getSOStatusTransition(OrderStatus orderStatus) {
		List<OrderStatus> currentStatusList = new ArrayList<OrderStatus>();
		switch (orderStatus) {
		case SO_AT_HUB:
			currentStatusList.add(OrderStatus.SO_SUBMITTED);
			currentStatusList.add(OrderStatus.SO_WITH_PICKUP);
			currentStatusList.add(OrderStatus.SO_FOUND);
			currentStatusList.add(OrderStatus.SO_WITH_SHUTTLE);
			currentStatusList.add(OrderStatus.SO_WITH_SORTING);
			currentStatusList.add(OrderStatus.SO_WITH_LINEHAUL);
			break;
		case SO_CANCELLED:
			currentStatusList.add(OrderStatus.SO_SUBMITTED);
			currentStatusList.add(OrderStatus.SO_PICKUP_DISPATCHED);
			currentStatusList.add(OrderStatus.SO_PICKUP_DISPATCHED_FAIL);
			currentStatusList.add(OrderStatus.SO_PICKUP_ACCEPTED);
			currentStatusList.add(OrderStatus.SO_REJECTED_BY_SHIPPER);
			break;
		case SO_PICKUP_DISPATCHED:
			currentStatusList.add(OrderStatus.SO_SUBMITTED);
			currentStatusList.add(OrderStatus.SO_AT_HUB);
			currentStatusList.add(OrderStatus.SO_PICKUP_DISPATCHED_FAIL);
			currentStatusList.add(OrderStatus.SO_PICKUP_DISPATCHED);
			currentStatusList.add(OrderStatus.SO_REJECTED_BY_SHIPPER);
			break;
		case SO_PICKUP_DISPATCHED_FAIL:
			currentStatusList.add(OrderStatus.SO_SUBMITTED);
			currentStatusList.add(OrderStatus.SO_PICKUP_DISPATCHED_FAIL);
			currentStatusList.add(OrderStatus.SO_PICKUP_DISPATCHED);
			break;
		case SO_REJECTED_BY_SHIPPER:
			currentStatusList.add(OrderStatus.SO_PICKUP_ACCEPTED);
			currentStatusList.add(OrderStatus.SO_PICKUP_DISPATCHED);
			break;
		case SO_REJECTED_BY_SYSTEM:
			currentStatusList.add(OrderStatus.SO_PICKUP_DISPATCHED_FAIL);
			currentStatusList.add(OrderStatus.SO_PICKUP_DISPATCHED);
			break;
		case SO_PICKUP_ACCEPTED:
			currentStatusList.add(OrderStatus.SO_PICKUP_DISPATCHED);
			break;
		case SO_WITH_PICKUP:
			currentStatusList.add(OrderStatus.SO_PICKUP_ACCEPTED);
			currentStatusList.add(OrderStatus.SO_FOUND);
			break;
		case SO_LOST_PICKUP:
			currentStatusList.add(OrderStatus.SO_WITH_PICKUP);
			break;
		case SO_LOST_HUB:
			currentStatusList.add(OrderStatus.SO_AT_HUB);
			currentStatusList.add(OrderStatus.SO_WITH_HUB_FOR_SHUTTLE);
			break;
		case SO_DISPATCHED:
			currentStatusList.add(OrderStatus.SO_AT_HUB);
			currentStatusList.add(OrderStatus.SO_DISPATCHED);
			currentStatusList.add(OrderStatus.SO_DISPATCHED_FAIL);
			currentStatusList.add(OrderStatus.SO_ACCEPTED);
			break;
		case SO_DISPATCHED_FAIL:
			currentStatusList.add(OrderStatus.SO_DISPATCHED_FAIL);
			currentStatusList.add(OrderStatus.SO_DISPATCHED);
			break;
		case SO_WITH_HUB_FOR_SHUTTLE:
			currentStatusList.add(OrderStatus.SO_AT_HUB);
			currentStatusList.add(OrderStatus.SO_DISPATCHED_FAIL);
			break;
		case SO_WITH_SHUTTLE:
			currentStatusList.add(OrderStatus.SO_WITH_HUB_FOR_SHUTTLE);
			currentStatusList.add(OrderStatus.SO_LOST_SHUTTLE);
			currentStatusList.add(OrderStatus.SO_WITH_SORTING);
			break;
		case SO_LOST_SHUTTLE:
			currentStatusList.add(OrderStatus.SO_WITH_SHUTTLE);
			break;
		case SO_WITH_SORTING:
			currentStatusList.add(OrderStatus.SO_WITH_PICKUP);
			currentStatusList.add(OrderStatus.SO_IN_DELIVERY);
			currentStatusList.add(OrderStatus.SO_AT_HUB);
			currentStatusList.add(OrderStatus.SO_WITH_SHUTTLE);
			currentStatusList.add(OrderStatus.SO_LOST_SORTING);
			currentStatusList.add(OrderStatus.SO_WITH_LINEHAUL);
			break;
		case SO_LOST_SORTING:
			currentStatusList.add(OrderStatus.SO_WITH_SORTING);
			break;
		case SO_WITH_LINEHAUL:
			currentStatusList.add(OrderStatus.SO_AT_HUB);
			currentStatusList.add(OrderStatus.SO_WITH_SORTING);
			currentStatusList.add(OrderStatus.SO_LOST_LINEHAUL);
			break;
		case SO_LOST_LINEHAUL:
			currentStatusList.add(OrderStatus.SO_WITH_LINEHAUL);
			break;
		case SO_ACCEPTED:
			currentStatusList.add(OrderStatus.SO_DISPATCHED);
			break;
		case SO_WITH_DRIVER:
			currentStatusList.add(OrderStatus.SO_ACCEPTED);
			break;
		case SO_LOST_DRIVER:
			currentStatusList.add(OrderStatus.SO_WITH_DRIVER);
			currentStatusList.add(OrderStatus.SO_IN_DELIVERY);
			currentStatusList.add(OrderStatus.SO_DELIVERY_FAIL);
			break;
		case SO_IN_DELIVERY:
			currentStatusList.add(OrderStatus.SO_WITH_DRIVER);
			break;
		case SO_DELIVERED:
			currentStatusList.add(OrderStatus.SO_IN_DELIVERY);
			currentStatusList.add(OrderStatus.SO_AT_HUB_WAITING_FOR_COLLECT);
			currentStatusList.add(OrderStatus.SO_WITH_SORTING);
			currentStatusList.add(OrderStatus.SO_WITH_LINEHAUL);
			currentStatusList.add(OrderStatus.SO_DELIVERY_FAIL);
			break;
		case SO_AT_HUB_WAITING_FOR_COLLECT:
			currentStatusList.add(OrderStatus.SO_IN_DELIVERY);
			currentStatusList.add(OrderStatus.SO_AT_HUB);
			currentStatusList.add(OrderStatus.SO_WITH_LINEHAUL);
			break;
		case SO_DELIVERY_FAIL:
			currentStatusList.add(OrderStatus.SO_IN_DELIVERY);
			currentStatusList.add(OrderStatus.SO_AT_HUB_WAITING_FOR_COLLECT);
			break;
		case SO_RETURNED_TO_SENDER:
			currentStatusList.add(OrderStatus.SO_DELIVERY_FAIL);
			break;
		case SO_RETURNED_TO_HUB:
			currentStatusList.add(OrderStatus.SO_DELIVERY_FAIL);
			break;
		case SO_COLLECTED_BY_ILOGIC:
			currentStatusList.add(OrderStatus.SO_AT_HUB_WAITING_FOR_COLLECT);
			currentStatusList.add(OrderStatus.SO_DELIVERY_FAIL);
			break;
		case SO_RETURNED_TO_ILOGIC:
			currentStatusList.add(OrderStatus.SO_DELIVERY_FAIL);
			currentStatusList.add(OrderStatus.SO_RETURNED_TO_HUB);
			currentStatusList.add(OrderStatus.SO_COLLECTED_BY_ILOGIC);
			break;
		case SO_LOST_ILOGIC:
			currentStatusList.add(OrderStatus.SO_RETURNED_TO_ILOGIC);
			break;
		case SO_DELIVERED_BY_ILOGIC:
			currentStatusList.add(OrderStatus.SO_RETURNED_TO_ILOGIC);
			currentStatusList.add(OrderStatus.SO_RETURNED_TO_HUB);
			break;
		case SO_DISPOSED:
			currentStatusList.add(OrderStatus.SO_RETURNED_TO_ILOGIC);
			break;
		case SO_FOUND:
		case SO_LOST_CONFIRMED:
			currentStatusList.add(OrderStatus.SO_LOST_DRIVER);
			currentStatusList.add(OrderStatus.SO_LOST_HUB);
			currentStatusList.add(OrderStatus.SO_LOST_ILOGIC);
			currentStatusList.add(OrderStatus.SO_LOST_LINEHAUL);
			currentStatusList.add(OrderStatus.SO_LOST_PICKUP);
			currentStatusList.add(OrderStatus.SO_LOST_SHUTTLE);
			currentStatusList.add(OrderStatus.SO_LOST_SORTING);
			break;
		default:
			break;
		}

		return currentStatusList;
	}

	private List<OrderStatus> getEOStatusTransition(OrderStatus orderStatus) {
		// TODO
		List<OrderStatus> currentStatusList = new ArrayList<OrderStatus>();
		switch (orderStatus) {
		case EO_AT_HUB:
			currentStatusList.add(OrderStatus.EO_SUBMITTED);
			currentStatusList.add(OrderStatus.EO_WITH_PICKUP);
			currentStatusList.add(OrderStatus.EO_FOUND);
			currentStatusList.add(OrderStatus.EO_WITH_SHUTTLE);
			currentStatusList.add(OrderStatus.EO_WITH_SORTING);
			currentStatusList.add(OrderStatus.EO_WITH_LINEHAUL);
			break;
		case EO_CANCELLED:
			currentStatusList.add(OrderStatus.EO_SUBMITTED);
			currentStatusList.add(OrderStatus.EO_PICKUP_DISPATCHED);
			currentStatusList.add(OrderStatus.EO_PICKUP_DISPATCHED_FAIL);
			currentStatusList.add(OrderStatus.EO_PICKUP_ACCEPTED);
			currentStatusList.add(OrderStatus.EO_REJECTED_BY_SHIPPER);
			break;
		case EO_PICKUP_DISPATCHED:
			currentStatusList.add(OrderStatus.EO_SUBMITTED);
			currentStatusList.add(OrderStatus.EO_AT_HUB);
			currentStatusList.add(OrderStatus.EO_PICKUP_DISPATCHED_FAIL);
			currentStatusList.add(OrderStatus.EO_PICKUP_DISPATCHED);
			currentStatusList.add(OrderStatus.EO_REJECTED_BY_SHIPPER);
			break;
		case EO_PICKUP_DISPATCHED_FAIL:
			currentStatusList.add(OrderStatus.EO_SUBMITTED);
			currentStatusList.add(OrderStatus.EO_PICKUP_DISPATCHED_FAIL);
			currentStatusList.add(OrderStatus.EO_PICKUP_DISPATCHED);
			break;
		case EO_REJECTED_BY_SHIPPER:
			currentStatusList.add(OrderStatus.EO_PICKUP_ACCEPTED);
			currentStatusList.add(OrderStatus.EO_PICKUP_DISPATCHED);
			break;
		case EO_REJECTED_BY_SYSTEM:
			currentStatusList.add(OrderStatus.EO_PICKUP_DISPATCHED_FAIL);
			currentStatusList.add(OrderStatus.EO_PICKUP_DISPATCHED);
			break;
		case EO_PICKUP_ACCEPTED:
			currentStatusList.add(OrderStatus.EO_PICKUP_DISPATCHED);
			break;
		case EO_WITH_PICKUP:
			currentStatusList.add(OrderStatus.EO_PICKUP_ACCEPTED);
			currentStatusList.add(OrderStatus.EO_FOUND);
			break;
		case EO_LOST_PICKUP:
			currentStatusList.add(OrderStatus.EO_WITH_PICKUP);
			break;
		case EO_LOST_HUB:
			currentStatusList.add(OrderStatus.EO_AT_HUB);
			currentStatusList.add(OrderStatus.EO_WITH_HUB_FOR_SHUTTLE);
			break;
		case EO_DISPATCHED:
			currentStatusList.add(OrderStatus.EO_AT_HUB);
			currentStatusList.add(OrderStatus.EO_DISPATCHED);
			currentStatusList.add(OrderStatus.EO_DISPATCHED_FAIL);
			currentStatusList.add(OrderStatus.EO_ACCEPTED);
			break;
		case EO_DISPATCHED_FAIL:
			currentStatusList.add(OrderStatus.EO_DISPATCHED_FAIL);
			currentStatusList.add(OrderStatus.EO_DISPATCHED);
			break;
		case EO_WITH_HUB_FOR_SHUTTLE:
			currentStatusList.add(OrderStatus.EO_AT_HUB);
			currentStatusList.add(OrderStatus.EO_DISPATCHED_FAIL);
			break;
		case EO_WITH_SHUTTLE:
			currentStatusList.add(OrderStatus.EO_WITH_HUB_FOR_SHUTTLE);
			currentStatusList.add(OrderStatus.EO_LOST_SHUTTLE);
			currentStatusList.add(OrderStatus.EO_WITH_SORTING);
			break;
		case EO_LOST_SHUTTLE:
			currentStatusList.add(OrderStatus.EO_WITH_SHUTTLE);
			break;
		case EO_WITH_SORTING:
			currentStatusList.add(OrderStatus.EO_WITH_PICKUP);
			currentStatusList.add(OrderStatus.EO_IN_DELIVERY);
			currentStatusList.add(OrderStatus.EO_AT_HUB);
			currentStatusList.add(OrderStatus.EO_WITH_SHUTTLE);
			currentStatusList.add(OrderStatus.EO_LOST_SORTING);
			currentStatusList.add(OrderStatus.EO_WITH_LINEHAUL);
			break;
		case EO_LOST_SORTING:
			currentStatusList.add(OrderStatus.EO_WITH_SORTING);
			break;
		case EO_WITH_LINEHAUL:
			currentStatusList.add(OrderStatus.EO_AT_HUB);
			currentStatusList.add(OrderStatus.EO_WITH_SORTING);
			currentStatusList.add(OrderStatus.EO_LOST_LINEHAUL);
			currentStatusList.add(OrderStatus.EO_DELIVERED);
			break;
		case EO_LOST_LINEHAUL:
			currentStatusList.add(OrderStatus.EO_WITH_LINEHAUL);
			break;
		case EO_ACCEPTED:
			currentStatusList.add(OrderStatus.EO_DISPATCHED);
			break;
		case EO_WITH_DRIVER:
			currentStatusList.add(OrderStatus.EO_ACCEPTED);
			break;
		case EO_LOST_DRIVER:
			currentStatusList.add(OrderStatus.EO_WITH_DRIVER);
			currentStatusList.add(OrderStatus.EO_IN_DELIVERY);
			currentStatusList.add(OrderStatus.EO_DELIVERY_FAIL);
			break;
		case EO_IN_DELIVERY:
			currentStatusList.add(OrderStatus.EO_WITH_DRIVER);
			break;
		case EO_DELIVERED:
			currentStatusList.add(OrderStatus.EO_IN_DELIVERY);
			currentStatusList.add(OrderStatus.EO_AT_HUB_WAITING_FOR_COLLECT);
			currentStatusList.add(OrderStatus.EO_WITH_SORTING);
			currentStatusList.add(OrderStatus.EO_WITH_LINEHAUL);
			currentStatusList.add(OrderStatus.EO_DELIVERY_FAIL);
			break;
		case EO_AT_HUB_WAITING_FOR_COLLECT:
			currentStatusList.add(OrderStatus.EO_IN_DELIVERY);
			currentStatusList.add(OrderStatus.EO_AT_HUB);
			currentStatusList.add(OrderStatus.EO_WITH_LINEHAUL);
			break;
		case EO_DELIVERY_FAIL:
			currentStatusList.add(OrderStatus.EO_IN_DELIVERY);
			currentStatusList.add(OrderStatus.EO_AT_HUB_WAITING_FOR_COLLECT);
			break;
		case EO_RETURNED_TO_SENDER:
			currentStatusList.add(OrderStatus.EO_DELIVERY_FAIL);
			break;
		case EO_RETURNED_TO_HUB:
			currentStatusList.add(OrderStatus.EO_DELIVERY_FAIL);
			break;
		case EO_COLLECTED_BY_ILOGIC:
			currentStatusList.add(OrderStatus.EO_AT_HUB_WAITING_FOR_COLLECT);
			currentStatusList.add(OrderStatus.EO_DELIVERY_FAIL);
			break;
		case EO_RETURNED_TO_ILOGIC:
			currentStatusList.add(OrderStatus.EO_DELIVERY_FAIL);
			currentStatusList.add(OrderStatus.EO_RETURNED_TO_HUB);
			currentStatusList.add(OrderStatus.EO_COLLECTED_BY_ILOGIC);
			break;
		case EO_LOST_ILOGIC:
			currentStatusList.add(OrderStatus.EO_RETURNED_TO_ILOGIC);
			break;
		case EO_DELIVERED_BY_ILOGIC:
			currentStatusList.add(OrderStatus.EO_RETURNED_TO_ILOGIC);
			currentStatusList.add(OrderStatus.EO_RETURNED_TO_HUB);
			break;
		case EO_DISPOSED:
			currentStatusList.add(OrderStatus.EO_RETURNED_TO_ILOGIC);
			break;
		case EO_FOUND:
		case EO_LOST_CONFIRMED:
			currentStatusList.add(OrderStatus.EO_LOST_DRIVER);
			currentStatusList.add(OrderStatus.EO_LOST_HUB);
			currentStatusList.add(OrderStatus.EO_LOST_ILOGIC);
			currentStatusList.add(OrderStatus.EO_LOST_LINEHAUL);
			currentStatusList.add(OrderStatus.EO_LOST_PICKUP);
			currentStatusList.add(OrderStatus.EO_LOST_SHUTTLE);
			currentStatusList.add(OrderStatus.EO_LOST_SORTING);
			break;
		default:
			break;
		}
		return currentStatusList;
	}

	public OrderStatus validOrderStatusTransition(OrderType orderType,
			OrderStatus currentStatus, OrderStatus newStatus) {
		List<OrderStatus> transitionList = null;
		switch (orderType) {
		case FO:
		case EXTERNAL_FO:
			transitionList = this.getFOStatusTransition(newStatus);
			break;
		case SO:
		case EXTERNAL_SO:
			transitionList = this.getSOStatusTransition(newStatus);
			break;
		case EO:
		case EXTERNAL_EO:
			transitionList = this.getEOStatusTransition(newStatus);
			break;
		default:
			break;
		}

		if (transitionList.contains(currentStatus)) {
			return newStatus;
		}
		logger.warn("Invalid status transition from {} to {}", 
				currentStatus, newStatus);
		return null;
	}

	

	@Transactional
	public OrderBooking changeOrderStatus(String orderCode,
			OrderStatus newStatus, String assignee, Role assigneeRole,
			String updatedBy, String note, 
			Boolean collectFee, Boolean collectCod, PaymentType paymentType,
			Double lat, Double lng, 
			boolean notifySseEvent, boolean notifySms, boolean notifyEmail) throws OrderException {
		OrderBooking ord = orderBookingRepo.findByOrderCode(orderCode);
		if (ord == null) {
			throw new OrderException(AuthConstant.ERR_ORDER_NOT_FOUND);
		}
		return this.changeOrderStatus(ord, newStatus, assignee, assigneeRole,
				updatedBy, note, collectFee, collectCod, paymentType, lat, lng, 
				notifySseEvent, notifySms, notifyEmail);
	}

	@Transactional
	public String changeOrderStatus(Long orderId, OrderStatus newStatus,
			String assignee, Role assigneeRole, String updatedBy, String note,
			Boolean collectFee, Boolean collectCod, PaymentType paymentType,
			Double lat, Double lng, 
			boolean notifySseEvent) {
		OrderBooking ord = orderBookingRepo.findOne(orderId);
		if (ord == null) {
			return AuthConstant.ERR_ORDER_NOT_FOUND;
		}
		try {
			ExternalApiKey apiKey = externalOrderBookingService.retrieveApiKey(ord.getOrderCode());
			boolean notifySms = (apiKey != null) ? apiKey.isSms() : true;
		    boolean notifyEmail = (apiKey != null) ? apiKey.isEmail() : true;
			
			ord = this.changeOrderStatus(ord, newStatus, assignee,
					assigneeRole, updatedBy, note, collectFee, collectCod, 
					paymentType, lat, lng, 
					notifySseEvent, notifySms, notifyEmail);
		} catch (OrderException oex) {
			return oex.getErrorCode();
		}
		return null;
	}

	@Transactional
	public OrderBooking changeOrderStatus(OrderBooking ord,
			OrderStatus newStatus, String assignee, Role assigneeRole,
			String updatedBy, String note, 
			Boolean collectFee, Boolean collectCod, PaymentType paymentType,
			Double lat, Double lng,
			boolean notifySseEvent,
			boolean notifySms,
			boolean notifyEmail) throws OrderException {
		logger.info("Trying to update order {} from {} to {} - assignee {} -  by {}",
				ord.getOrderCode(), ord.getOrderStatus(), newStatus, 
				assignee, SecurityUtil.getCurrentUserName());
		OrderStatus changingStatus = lockedOrders.get(ord.getOrderCode());
		if ((changingStatus != null) && (newStatus.equals(changingStatus))) {
			logger.warn("Order {} is changing to status {} - new status {}",
					ord.getOrderCode(), changingStatus, newStatus);
			throw new OrderException(AuthConstant.ERR_ORDERSTATUS_CHANGED);
		}
		newStatus = this.validOrderStatusTransition(ord.getOrderType(),
				ord.getOrderStatus(), newStatus);
		if (newStatus == null) {
			throw new OrderException(AuthConstant.ERR_ORDERSTATUS_CHANGED);
		}
		//logger.info("Trying to update order {} from {} to {}",
		//		ord.getOrderCode(), ord.getOrderStatus(), newStatus);
		// Orders that is changing status
		lockedOrders.put(ord.getOrderCode(), newStatus);
		try {
			logger.info("LOCKED ORDERS - Put order {} with changing status {}",
			ord.getOrderCode(), newStatus);
			boolean notifyDriver = (OrderStatus.FO_CANCELLED.equals(newStatus) && OrderStatus.FO_ACCEPTED.equals(ord.getOrderStatus()))
					|| (OrderStatus.SO_CANCELLED.equals(newStatus) && OrderStatus.SO_PICKUP_ACCEPTED.equals(ord.getOrderStatus()))
					|| (OrderStatus.EO_CANCELLED.equals(newStatus) && OrderStatus.EO_PICKUP_ACCEPTED.equals(ord.getOrderStatus()));

			GoodsCategory cat = ord.getParcels().get(0).getCategory();
			ord = this.performStatusChanged(ord, cat, newStatus, null,
					assignee, assigneeRole, updatedBy, note, 
					collectFee,	collectCod, paymentType,
					notifyDriver, ord.getOrderStatus(), lat, lng, 
					notifySseEvent, notifySms, notifyEmail);
		} finally {
			lockedOrders.remove(ord.getOrderCode());
			logger.info("LOCKED ORDERS - Remove order {}", ord.getOrderCode());
		}		 
		return ord;
	}

	private void sendDeliveredOrderEmail(OrderBooking ord, boolean notifyEmail) {
		if (!notifyEmail) {
			return;
		}
		logger.info("sendDeliveredOrderEmail {} ", ord.getOrderCode());
		Optional<Account> maker = accountRepo
				.findByUsername(ord.getCreatedBy());
		if (maker.isPresent()) {
			Account makerAcct = maker.get();
			if (!StringUtils.isEmpty(makerAcct.getEmail())) {
				
				Optional<Account> shipperAcct = 
						accountRepo.findByUsername(ord.getShipper());
				String shipper = shipperAcct.isPresent() ? shipperAcct.get().getFullName() + " (" + ord.getShipper() + ")" : ord.getShipper();
				restUtil.sendDeliveredOrderEmail(
						makerAcct.getEmail(),
						StringUtils.isEmpty(makerAcct.getFullName()) ? makerAcct.getUsername() : makerAcct.getFullName(), 
								ord.getOrderCode(), ord.getOrderType(), 
								shipper, 
								ord.getDelivered(), 
								ord.getPickupLocation().getAddress(), 
								ord.getDeliveryLocation() != null ? ord.getDeliveryLocation().getAddress() : ord.getDropOffLocation().getAddress(), 
								ord.getDropOffInfo().getName(), 
								ord.getPaymentType(), ord.getTotalFee(), 
								ord.getShippingFee(), ord.getAddonFee(), 
								ord.getVat(), ord.getDiscount(), 
								websiteDomain);
			}
		}
	}

	private void sendTrackingOrderEmail(OrderBooking ord, String iLogicPoint,
			String reason, EmailType emailType, boolean notifyEmail) {
		if (!notifyEmail) {
			return;
		}
		Optional<Account> maker = accountRepo
				.findByUsername(ord.getCreatedBy());
		if (maker.isPresent()) {
			Account makerAcct = maker.get();
			if (!StringUtils.isEmpty(makerAcct.getEmail())) {
				restUtil.sendTrackingOrderEmail(
						makerAcct.getEmail(),
						StringUtils.isEmpty(
								makerAcct.getFullName()) ? makerAcct.getUsername() : makerAcct.getFullName(), 
							    ord.getOrderCode(), ord.getOrderType(), 
							    ord.getShipper(), ord.getDelivered(), 
							    ord.getPickupLocation().getAddress(), 
							    ord.getDeliveryLocation() != null ? ord.getDeliveryLocation().getAddress() : ord.getDropOffLocation().getAddress(), 
							    ord.getDropOffInfo().getName(), 
							    ord.getPaymentType(), 
							    ord.getTotalFee(), ord.getShippingFee(), ord.getAddonFee(), 
							    ord.getVat(), ord.getDiscount(), 
							    websiteDomain, iLogicPoint, reason, emailType);
			}
		}
	}
	
	private OrderBooking performStatusChanged(OrderBooking ord,
			GoodsCategory catGoods, OrderStatus orderStatus,
			Date deliveredDate, String assignee, Role assigneeRole,
			String updatedBy, String note, 
			boolean collectFee, boolean collectCod, PaymentType paymentType,
			boolean notifyDriver, OrderStatus prevStatus,
			Double lat, Double lng,
			boolean notifySseEvent,
			boolean notifySms,
			boolean notifyEmail) {
		logger.info("performStatusChanged {} - new status {} - assignee {}", 
				ord.getOrderCode(), orderStatus, assignee);
		ord.setOrderStatus(orderStatus);
		ord.setUpdatedBy(updatedBy);
		ord.setNote(note);
		if (!StringUtils.isEmpty(assignee)) {
			ord.setShipper(assignee);
			ord.setShipperRole(assigneeRole);
			mileInfoService.setAssignee(ord, assignee, assigneeRole);
		}
		if (this.deliveredStatuses.contains(orderStatus)) {
			if (deliveredDate != null) {
				ord.setDelivered(deliveredDate);
			} else {
				ord.setDelivered(new Date());
			}
			// Send email
			this.sendDeliveredOrderEmail(ord, notifyEmail);
			
			// B2CPD-1496: begin
//			this.accountRewardService.onCompleteOrder(ord);
			// B2CPD-1496: end
		}
		
		secretKeyService.cleanupSecretKey(ord);
		this.executePaymentAndTracking(ord, catGoods, assignee, 
				collectFee, collectCod, paymentType, notifyDriver, prevStatus, lat, lng);
		// Tracking email
		if (!(OrderType.FO.equals(ord.getOrderType()) || OrderType.EXTERNAL_FO
				.equals(ord.getOrderType()))) {
			MileInfo currentMile = ord.getCurrentMileInfo();
			boolean inDeliveryEmail = (currentMile != null)
					&& MileType.FIRST_MILE.equals(currentMile.getMileType())
					&& (OrderStatus.SO_WITH_SORTING.equals(orderStatus)
							|| OrderStatus.EO_WITH_SORTING.equals(orderStatus)
							|| OrderStatus.SO_AT_HUB.equals(orderStatus) 
							|| OrderStatus.EO_AT_HUB.equals(orderStatus));
			logger.info("inDelivery {} - current mile type {} - order status {}", 
					inDeliveryEmail, currentMile.getMileType(), orderStatus);
			if (inDeliveryEmail) {
				logger.info("Send tracking email to inform about In Delivery - order status {}", orderStatus);
				this.sendTrackingOrderEmail(ord,
						currentMile.getDropoffHubCode(), "",
						EmailType.IN_DELIVERY_ORDER_EMAIL, notifyEmail);
			}
		}
		boolean failDeliveryEmail = OrderStatus.FO_DELIVERY_FAIL.equals(orderStatus)
				|| OrderStatus.SO_DELIVERY_FAIL.equals(orderStatus)
				|| OrderStatus.EO_DELIVERY_FAIL.equals(orderStatus);
		if (failDeliveryEmail) {
			logger.info("Send tracking email to inform about Failed Delivery - order status {}", orderStatus);
			this.sendTrackingOrderEmail(ord, "", note,
					EmailType.FAIL_DELIVERY_ORDER_EMAIL, notifyEmail);
		}
		
		// Report order
		orderReportService.reportOrder(ord.getOrderCode(), ord.getOrderType(),
				ord.getOrderStatus(), prevStatus,
				ord.getCurrentMileInfo(), note, updatedBy);
		
		this.sendPartnerEmail(ord, ord.getCurrentMileInfo());

		// Next mile
		ord = mileInfoService.nextMile(orderStatus, ord);
		// At Hub
		boolean atHub = OrderStatus.SO_AT_HUB.equals(orderStatus)
				|| OrderStatus.EO_AT_HUB.equals(orderStatus)
				|| OrderStatus.SO_AT_HUB_WAITING_FOR_COLLECT.equals(orderStatus) 
				|| OrderStatus.EO_AT_HUB_WAITING_FOR_COLLECT.equals(orderStatus);
		if (atHub) {
			// Reset retry count
			ord.setRetryCount(0);
		}		
		ord = orderBookingRepo.save(ord);

		if (!(OrderType.FO.equals(ord.getOrderType()) || OrderType.EXTERNAL_FO
				.equals(ord.getOrderType()))) {
			MileInfo mi = ord.getCurrentMileInfo();
			// Dispatch order
			if ((mi != null) && (MileType.LAST_MILE.equals(mi.getMileType()))) {
				switch (orderStatus) {
				case SO_AT_HUB:
					dispatchingService.dispatchWorkingZone(Role.ROLE_DRIVER_STAFF, mi
							.getPickupLocation().getLevel2(), ord, OrderStatus.SO_DISPATCHED);
					break;
				case EO_AT_HUB:
					dispatchingService.dispatchWorkingZone(Role.ROLE_DRIVER_STAFF, mi
							.getPickupLocation().getLevel2(), ord, OrderStatus.EO_DISPATCHED);
					break;
				default:
					break;
			    }
			}
			
			boolean readyDeliveryEmail = (mi != null)
					&& MileType.LAST_MILE.equals(mi.getMileType())
					&& atHub;
			if (readyDeliveryEmail) {
				this.sendTrackingOrderEmail(ord, mi.getPickupHubCode(), "",
						EmailType.READY_DELIVERY_ORDER_EMAIL, notifyEmail);
			}
		}

		this.sendBoxTokenOrReserveBox(ord);
        // Deactivate token & release box 
		this.restoreReservedBox(ord.getId(), ord.getOrderStatus(),
				ord.getPickupHubCode());
		this.restoreReservedBox(ord.getId(), ord.getOrderStatus(),
				ord.getDropOffHubCode());
		logger.info(
				"updateOrderStatus - orderId {} - status {} - assignee {} - updatedBy {} - note {}",
				ord.getId(), ord.getOrderStatus(), ord.getShipper(),
				ord.getCreatedBy(), ord.getRemark());
		this.refundTransaction(ord);
		this.reverseOffer(ord);
		// Notify SSE event
		if (notifySseEvent) {
			externalOrderBookingService.notifySseEvent(ord, false);			
		}
		return ord;
	}	
	
	private void sendPartnerEmail(OrderBooking ord, MileInfo mileInfo){
		boolean sendEmail = false;
		String hubCode = null;
		String attachmentName = "";
		String attachmentPath = "";
		switch (ord.getOrderStatus()) {
		case FO_AT_HUB:
			sendEmail = true;
			hubCode = ord.getPickupHubCode();
			break;
		case SO_AT_HUB:
		case EO_AT_HUB:
			if (MileType.FIRST_MILE.equals(mileInfo.getMileType())) {
				sendEmail = true;
				hubCode = ord.getPickupHubCode();
			} // LAST_MILE: Internal SP
			break;
		case FO_AT_HUB_FOR_COLLECTION:
		case SO_AT_HUB_WAITING_FOR_COLLECT:
		case EO_AT_HUB_WAITING_FOR_COLLECT:
		case FO_COLLECTED_BY_ILOGIC:
		case SO_COLLECTED_BY_ILOGIC:
		case EO_COLLECTED_BY_ILOGIC:
		case FO_RETURNED_TO_ILOGIC:
		case SO_RETURNED_TO_ILOGIC:
		case EO_RETURNED_TO_ILOGIC:
			sendEmail = true;
			hubCode = ord.getDropOffHubCode();
			break;
		case FO_DELIVERED:
		case SO_DELIVERED:
		case EO_DELIVERED:
		case FO_DELIVERED_BY_ILOGIC:
		case SO_DELIVERED_BY_ILOGIC:
		case EO_DELIVERED_BY_ILOGIC:
			sendEmail = true;
			hubCode = ord.getDropOffHubCode();
			String receiverPhone = ord.getDropOffInfo().getPhoneNumber();
			// Receiver's signature
			List<String> sigList = ord.getSignatureImages();			
			if ((sigList != null) && (sigList.size() > 0)) {
				Optional<String> path = sigList.stream().filter(sig -> sig.contains(receiverPhone)).findFirst();
				if (path.isPresent()) {
					attachmentPath = path.get();
					String ext = attachmentPath.substring(attachmentPath.lastIndexOf("."), attachmentPath.length());
					attachmentName = AssetType.SIGNATURE + "_" + receiverPhone + ext;
				} else {
					logger.warn("Order {}: No matching signature image - Receiver phone {}", 
							ord.getOrderCode(), receiverPhone);
				}
			} else {
				logger.warn("Order {}: No signature image", ord.getOrderCode());
			}
			break;
		case FO_RETURNED_TO_SENDER:
		case SO_RETURNED_TO_SENDER:
		case EO_RETURNED_TO_SENDER:
			sendEmail = true;
			break;
		default:
			break;
		}
		
		if (sendEmail) {
			externalOrderBookingService.sendPartnerEmail(
					ord.getCreatedBy(),
					ord.getOrderCode(), ord.getOrderStatus().name(),
					ord.getPartnerWaybill(),
					ord.getDropOffInfo().getName(), ord.getDropOffInfo().getPhoneNumber(), 
					hubCode,attachmentName, attachmentPath,
					this.websiteDomain);
		}
		
	}
	
	private void refundTransaction(OrderBooking ord) {
		try {
			Long orderBookingId = ord.getId();
			OrderStatus orderStatus = ord.getOrderStatus();
			Long totalFee = ord.getTotalFee();
			PaymentType paymentType = ord.getPaymentType();
			logger.info("refundTransaction:: orderBookingId {} - orderStatus {} - totalFee {} - paymentType {}",
					orderBookingId, orderStatus, totalFee, paymentType);
			if(paymentType != PaymentType.CASH && this.enabledRefund) {
				if(refundStatuses.contains(orderStatus)) {
					List<Long> paymentTransactions = ord.getTransactionList();
					if(totalFee > 0 && paymentTransactions != null && !paymentTransactions.isEmpty()) {				
						Long transId = paymentTransactions.get(0);
						String orderInfo = this.refundMessage + " " + orderBookingId;
						switch (paymentType) {
							case MOMO:
							case VNPAY:
								Long refundTransId = restUtil.refundTransaction(transId, String.valueOf(totalFee), orderInfo);
								logger.info("refundTransaction:: transId {} - refundTransId {}", transId, refundTransId);
								break;
							default:
								logger.info("refundTransaction:: refund by paymentType {} is not supported", paymentType);
								break;
						}
					}
				}
			} else {
				logger.error("refundTransaction:: enabledRefund {}", this.enabledRefund);
			}
		} catch(Exception ex) {
			logger.error("refundTransaction:: error {}", ex.getMessage());
		}
	}
	
	private void reverseOffer(OrderBooking ord) {
		try {
			Long orderBookingId = ord.getId();
			OrderStatus orderStatus = ord.getOrderStatus();
			Long offerTransId = ord.getOfferTransId();
			if(offerTransId != null && refundStatuses.contains(orderStatus)) {
				boolean success = this.offerService.reverseOffer(offerTransId);
				logger.info("reverseOffer:: orderBookingId {} - orderStatus {} - offerTransId {} - success {}",
						orderBookingId, orderStatus, offerTransId, success);
				
			}
		} catch(Exception ex) {
			logger.error("reverseOffer:: error {}", ex.getMessage());
		}
	}
	
	private void restoreReservedBox(final Long orderId,
			final OrderStatus orderStatus, String hubCode) {
		if (StringUtils.isEmpty(hubCode)) {
			return;
		}
		Hub hub = hubRepo.findHubByHubCode(hubCode);
		if (HubType.HUB_MANUAL.equals(hub.getHubType())) {
			return;
		}

		OrderStatus[] ordArr = { OrderStatus.FO_CANCELLED,
				OrderStatus.FO_REJECTED_BY_SYSTEM,
				OrderStatus.FO_RETURNED_TO_ILOGIC,
				OrderStatus.FO_RETURNED_TO_SENDER, OrderStatus.FO_DELIVERED,
				OrderStatus.FO_DELIVERED_BY_ILOGIC,
				OrderStatus.FO_LOST_CONFIRMED, OrderStatus.FO_DISPOSED,
				OrderStatus.SO_CANCELLED, OrderStatus.SO_REJECTED_BY_SYSTEM,
				OrderStatus.SO_RETURNED_TO_ILOGIC,
				OrderStatus.SO_RETURNED_TO_HUB,
				OrderStatus.SO_RETURNED_TO_SENDER, OrderStatus.SO_DELIVERED,
				OrderStatus.SO_DELIVERED_BY_ILOGIC,
				OrderStatus.SO_LOST_CONFIRMED, OrderStatus.SO_DISPOSED,
				OrderStatus.EO_CANCELLED, OrderStatus.EO_REJECTED_BY_SYSTEM,
				OrderStatus.EO_RETURNED_TO_ILOGIC,
				OrderStatus.EO_RETURNED_TO_HUB,
				OrderStatus.EO_RETURNED_TO_SENDER, OrderStatus.EO_DELIVERED,
				OrderStatus.EO_DELIVERED_BY_ILOGIC,
				OrderStatus.EO_LOST_CONFIRMED, OrderStatus.EO_DISPOSED };
		if (Arrays.asList(ordArr).contains(orderStatus)) {
			executor.execute(() -> {
				logger.info(
						"Restore boxes reserved for order {} - order status {} - hubcode {}",
						orderId, orderStatus, hubCode);
				boxTokenService.restoreReservedBox(orderId, orderStatus,
						hubCode);
			});
		}
	}

	private void sendBoxTokenOrReserveBox(final OrderBooking orderBooking) {
		logger.info(
				"SendBoxTokenBySms Or ReserveBox - Order code {} status {}",
				orderBooking.getOrderCode(), orderBooking.getOrderStatus());
		switch (orderBooking.getOrderStatus()) {
		case FO_WITH_RIDER:
			if (!StringUtils.isEmpty(orderBooking.getDropOffHubCode())) {
				sendBoxTokenForFOOrder(orderBooking);
			}
			break;
		case SO_WITH_SORTING:
			logger.info("Order mile info - {} ", orderBooking
					.getCurrentMileInfo().getMileType());
			if (orderBooking.getCurrentMileInfo().getMileType() == MileType.MIDDLE_MILE) {
				MileInfo currentMileInfo = orderBooking.getCurrentMileInfo();
				String hubCode = currentMileInfo.getDropoffHubCode();
				if (StringUtils.isNotEmpty(hubCode)
						&& !boxTokenService.isReserveBoxForOrder(hubCode,
								orderBooking.getId())) {
					ParcelDimension parcelSize = orderBooking.getParcels()
							.get(0).getSize();
					reserveBoxForOrder(hubCode,
							orderBooking.getOrderCode(), parcelSize);
				}
			}
			break;
		default:
			break;
		}

	}

	private void sendBoxTokenForFOOrder(OrderBooking orderBooking) {
		Hub hub = hubRepo.findHubByHubCode(orderBooking.getDropOffHubCode());
		if (hub.getHubType() == HubType.HUB_MANUAL) {
			executor.execute(() -> {
				logger.info("Send box token for FO order {} ",
						orderBooking.getOrderCode());
				List<BoxToken> boxTokens = boxTokenRepo
						.getActiveBoxTokenByOrderId(orderBooking.getId());
				boxTokenService.sendBoxTokenToHubberByFCM(boxTokens);
			});
		}
	}
	
	public OrderTracking executeTracking(OrderBooking ord, GoodsCategory cat, 
			Double lat, Double lng){
		return trackingService.track(ord, cat, lat, lng);
	}

	private void executePaymentAndTracking(OrderBooking ord,
			GoodsCategory cat, String assignee, 
			boolean collectFee, boolean collectCod, PaymentType paymentType,
			boolean notifyDriver, OrderStatus prevStatus,
			Double lat, Double lng) {
		//executor.execute(() -> {
			try {
				logger.info("executePaymentAndTracking - order {}", ord.getOrderCode());
				paymentExecutionService.executePayment(ord,
						collectFee, collectCod, paymentType);
				logger.info(
						"Updated order {} with status {} - assignee {} - notifyDriver {} - prevStatus {}",
						ord.getOrderCode(), ord.getOrderStatus(), assignee,
						notifyDriver, prevStatus);
	
				OrderTracking ordTracking = this.executeTracking(ord, cat, lat,
						lng);
				String hubCode = (ordTracking != null) ? ordTracking.getHubCode()
						: "";
				String hubName = "";
				String lostFoundAddress = "";
				if (!StringUtils.isEmpty(hubCode)) {
					Hub hub = hubRepo.findHubByHubCode(hubCode);
					hubName = (hub != null) ? hub.getName() : "";
					lostFoundAddress = hub.getLostFoundAddress();
					// Homeless orders
					hubService.addHomelessOrder(hubCode, ord.getOrderCode(),
							ord.getOrderStatus());
				}
	
				// FCM - Notify customer about order status changed
				if (customerFOStatuses.contains(ord.getOrderStatus())
						|| customerSOStatuses.contains(ord.getOrderStatus())
						|| customerEOStatuses.contains(ord.getOrderStatus())) {
					restUtil.notifyFcm(ord.getId(), ord.getCreatedBy(), assignee,
							ord.getOrderCode(), ord.getOrderStatus(), hubCode,
							hubName, lostFoundAddress);
				}
				// FCM - Notify shipper
				if (notifyDriver) {
					String driverPrefix = restUtil.getFcmDriverPrefix();
					restUtil.notifyFcm(ord.getId(), driverPrefix + ord.getShipper(), "",
							ord.getOrderCode(), ord.getOrderStatus(), hubCode,
							hubName, "");
				}
				// Notify creator
				socketService.orderStatusChanged(ord.getCreatedBy(), ord.getId(),
						ord.getOrderCode(), ord.getOrderStatus(), assignee,
						hubCode, hubName);
				// Notify shipper
				if (!StringUtils.isEmpty(ord.getShipper())) {
					socketService.orderStatusChanged(ord.getShipper(), ord.getId(),
							ord.getOrderCode(), ord.getOrderStatus(), assignee,
							hubCode, hubName);
				}
			} catch (Exception ex) {
				logger.error("Failed to execute payment & tracking - order {}",
						ord.getOrderCode(), ex);
			}
		//});	
	}

	/**
	 * Get list of orders.
	 * 
	 * @param page
	 *            zero-based page index.
	 * @param size
	 *            the size of the page to be returned.
	 * @return
	 */
	public List<OrderBooking> getOrderList(int page, int size) {
		// TODO Validate whether user name is phone number
		// logger.info("getOrderList - page {} - size {}", page, size);
		PageRequest pageRequest = new PageRequest(page, size,
				Sort.Direction.DESC, "created");
		List<OrderBooking> ordList = orderBookingRepo.findAll(pageRequest);
		return ordList;
	}

	/**
	 * Create & save a new parcel.
	 * 
	 * @param goodsCat
	 * @param parcelSize
	 * @param highValue
	 * @param handleWithCare
	 * @param dangerous
	 * @param smelling
	 * @return
	 */
	public Parcel createParcel(GoodsCategory goodsCat,
			ParcelDimension parcelSize) {
		Parcel item = new Parcel();
		item.setSize(parcelSize);
		item.setCategory(goodsCat);
		return parcelRepo.save(item); 
	}
	
	public Parcel createParcel(String parcelId, GoodsCategory goodsCat,
			ParcelDimension parcelSize) {
		Parcel item = new Parcel();
		item.setParcelId(parcelId);
		item.setSize(parcelSize);
		item.setCategory(goodsCat);
		return parcelRepo.save(item); 
	}
	
	private Parcel createParcel(GoodsCategory goodsCat,
			ParcelDimension parcelSize, Long dSize, Long rSize, Long cSize, Double weight,
			Boolean highValue, Boolean handleWithCare, Boolean dangerous,
			Boolean smelling) {
		logger.info("createParcel parcelSize {} - weight {}", parcelSize, weight);
		Parcel item = this.createParcel(goodsCat, parcelSize);		
		if (dSize != null) {
			item.setDSize(dSize);
		}
		if (rSize != null) {
			item.setRSize(rSize);
		}
		if (cSize != null) {
			item.setCSize(cSize);
		}
		if (weight != null) {
			item.setWeight(weight);
		}

		if (highValue != null) {
			item.setHighValue(highValue);
		}
		if (handleWithCare != null) {
			item.setHandleWithCare(handleWithCare);
		}
		if (dangerous != null) {
			item.setDangerous(dangerous);
		}
		if (smelling != null) {
			item.setSmelling(smelling);
		}

		return parcelRepo.save(item);
	}

	public boolean canMakeChange(OrderStatus orderStatus, Role role) {
		boolean makeChange = false;
		switch (role) {
		case ROLE_STATION_STAFF:
			makeChange = sortingSOStatuses.contains(orderStatus)
					|| linehaulSOStatuses.contains(orderStatus)
					|| shuttleSOStatuses.contains(orderStatus)
					|| sortingEOStatuses.contains(orderStatus)
					|| linehaulEOStatuses.contains(orderStatus)
					|| shuttleEOStatuses.contains(orderStatus)
					|| manualHubberFOStatuses.contains(orderStatus)
					|| manualHubberSOStatuses.contains(orderStatus)
					|| manualHubberEOStatuses.contains(orderStatus);
			break;
		case ROLE_DRIVER:
		case ROLE_DRIVER_STAFF:
			makeChange = driverFOStatuses.contains(orderStatus)
					|| driverSOStatuses.contains(orderStatus)
					|| driverEOStatuses.contains(orderStatus)
					|| driverPOStatuses.contains(orderStatus);
			break;
		case ROLE_SORTING_STAFF:
			makeChange = sortingSOStatuses.contains(orderStatus)
					|| sortingEOStatuses.contains(orderStatus);
			break;
		case ROLE_LINEHAUL_STAFF:
			makeChange = linehaulSOStatuses.contains(orderStatus)
					|| linehaulEOStatuses.contains(orderStatus);
			break;
		case ROLE_SHUTTLE_STAFF:
			makeChange = shuttleSOStatuses.contains(orderStatus)
					|| shuttleEOStatuses.contains(orderStatus);
			break;
		case ROLE_SYSTEM:
			makeChange = systemFOStatuses.contains(orderStatus)
					|| systemSOStatuses.contains(orderStatus)
					|| systemEOStatuses.contains(orderStatus);
			break;
		case ROLE_OPERATION_STAFF:
			makeChange = operatorFOStatuses.contains(orderStatus)
					|| operatorSOStatuses.contains(orderStatus)
					|| operatorEOStatuses.contains(orderStatus);
			break;
		case ROLE_HUB_STAFF:
			makeChange = manualHubberFOStatuses.contains(orderStatus)
					|| manualHubberSOStatuses.contains(orderStatus)
					|| manualHubberEOStatuses.contains(orderStatus);
			break;
		default:
			break;
		}
		return makeChange;
	}
	
	public String cancelOrder(OrderBooking ord, String note, boolean isSystem) {
		String username = SecurityUtil.getCurrentUserName();
		List<OrderStatus> lstSubmitted = Arrays.asList(
    		OrderStatus.FO_SUBMITTED,
    		OrderStatus.SO_SUBMITTED,
    		OrderStatus.EO_SUBMITTED);
		if (!StringUtils.isEmpty(ord.getPickupHubCode())
				&& (!lstSubmitted.contains(ord.getOrderStatus()))) {
			return AuthConstant.ERR_ORDERSTATUS_CHANGED;
		}

		// Only creator or system can cancel the order
		if (username.equals(ord.getCreatedBy()) || isSystem) {
			OrderStatus ns = null;
			switch (ord.getOrderType()) {
			case FO:
				ns = OrderStatus.FO_CANCELLED;
				break;
			case SO:
				ns = OrderStatus.SO_CANCELLED;
				break;
			case EO:
				ns = OrderStatus.EO_CANCELLED;
				break;
			default:
				break;
			}
			return this.changeOrderStatus(ord.getId(), ns, "", null, username,
					note, false, false, null, null, null, true);
		}

		return AuthConstant.ERR_NOPERMISSION;	
	}

	public String cancelOrder(Long orderId, String note) {
		OrderBooking ord = orderBookingRepo.findOne(orderId);
		return this.cancelOrder(ord, note, false);
	}

	@Transactional
	@Modifying(clearAutomatically = true)
	public int foDispatchFailedOrder(long secondsAgo, OrderType orderType) {
		String queryStr = "UPDATE order_booking t SET t.order_status = :orderStatus, t.shipper = :assignee, t.updated_by = :updatedBy "
				+ "WHERE (t.order_code IS NOT NULL) AND t.order_type = :orderType "
				+ " AND (t.updated <= NOW() - INTERVAL "
				+ secondsAgo
				+ " SECOND) AND t.order_status in ('"
				+ OrderStatus.FO_DISPATCHED.name()
				+ "', '"
				+ OrderStatus.FO_REJECTED_BY_SHIPPER.name() + "')";

		logger.info("dispatchFailedOrder - secondsAgo {} - queryStr {}",
				secondsAgo, queryStr);
		try {
			Query query = em.createNativeQuery(queryStr);
			query.setParameter("orderStatus",
					OrderStatus.FO_DISPATCHED_FAIL.name());
			query.setParameter("assignee", "");
			query.setParameter("updatedBy", AuthConstant.ILOGIC_SYSTEM);
			query.setParameter("orderType", orderType.name());

			int ret = query.executeUpdate();
			return ret;
		} catch (Exception e) {
			logger.error(
					"Failed to update order status into FO_DISPATCHED_FAIL", e);
		}

		return 0;
	}

	@Transactional
	@Modifying(clearAutomatically = true)
	public int soPickupDispatchFailedOrder(long secondsAgo, OrderType orderType) {
		String queryStr = "UPDATE order_booking t SET t.order_status = :orderStatus, t.shipper = :assignee, t.updated_by = :updatedBy "
				+ "WHERE (t.order_code IS NOT NULL) AND t.order_type = :orderType"
				+ " AND (t.updated <= NOW() - INTERVAL "
				+ secondsAgo
				+ " SECOND) AND t.order_status in ('"
				+ OrderStatus.SO_PICKUP_DISPATCHED.name() + "')";

		// logger.info("soPickupDispatchFailedOrder - secondsAgo {} - queryStr {}",
		// secondsAgo, queryStr);
		try {
			Query query = em.createNativeQuery(queryStr);
			query.setParameter("orderStatus",
					OrderStatus.SO_PICKUP_DISPATCHED_FAIL.name());
			query.setParameter("assignee", "");
			query.setParameter("updatedBy", AuthConstant.ILOGIC_SYSTEM);
			query.setParameter("orderType", orderType.name());

			int ret = query.executeUpdate();
			return ret;
		} catch (Exception e) {
			logger.error(
					"Failed to update order status into SO_PICKUP_DISPATCHED_FAIL",
					e);
		}

		return 0;
	}

	@Transactional
	@Modifying(clearAutomatically = true)
	public int eoPickupDispatchFailedOrder(long secondsAgo, OrderType orderType) {
		String queryStr = "UPDATE order_booking t SET t.order_status = :orderStatus, t.shipper = :assignee, t.updated_by = :updatedBy "
				+ "WHERE (t.order_code IS NOT NULL) AND t.order_type = :orderType"
				+ " AND (t.updated <= NOW() - INTERVAL "
				+ secondsAgo
				+ " SECOND) AND t.order_status in ('"
				+ OrderStatus.EO_PICKUP_DISPATCHED.name() + "')";

		logger.info(
				"eoPickupDispatchFailedOrder - secondsAgo {} - queryStr {}",
				secondsAgo, queryStr);
		try {
			Query query = em.createNativeQuery(queryStr);
			query.setParameter("orderStatus",
					OrderStatus.EO_PICKUP_DISPATCHED_FAIL.name());
			query.setParameter("assignee", "");
			query.setParameter("updatedBy", AuthConstant.ILOGIC_SYSTEM);
			query.setParameter("orderType", orderType.name());
			int ret = query.executeUpdate();
			return ret;
		} catch (Exception e) {
			logger.error(
					"Failed to update order status into EO_PICKUP_DISPATCHED_FAIL",
					e);
		}

		return 0;
	}

	@Transactional
	@Modifying(clearAutomatically = true)
	public int soDispatchFailedOrder(long secondsAgo, OrderType orderType) {
		String queryStr = "UPDATE order_booking t SET t.order_status = :orderStatus, t.shipper = :assignee, t.updated_by = :updatedBy "
				+ "WHERE (t.order_code IS NOT NULL) AND t.order_type = :orderType "
				+ " AND (t.updated <= NOW() - INTERVAL "
				+ secondsAgo
				+ " SECOND) AND t.order_status in ('"
				+ OrderStatus.SO_DISPATCHED.name() + "')";

		logger.info("soDispatchFailedOrder - secondsAgo {} - queryStr {}",
				secondsAgo, queryStr);
		try {
			Query query = em.createNativeQuery(queryStr);
			query.setParameter("orderStatus",
					OrderStatus.SO_DISPATCHED_FAIL.name());
			query.setParameter("assignee", "");
			query.setParameter("updatedBy", AuthConstant.ILOGIC_SYSTEM);
			query.setParameter("orderType", orderType.name());

			int ret = query.executeUpdate();
			return ret;
		} catch (Exception e) {
			logger.error(
					"Failed to update order status into SO_DISPATCHED_FAIL", e);
		}

		return 0;
	}

	@Transactional
	@Modifying(clearAutomatically = true)
	public int eoDispatchFailedOrder(long secondsAgo, OrderType orderType) {
		String queryStr = "UPDATE order_booking t SET t.order_status = :orderStatus, t.shipper = :assignee, t.updated_by = :updatedBy "
				+ "WHERE (t.order_code IS NOT NULL) AND t.order_type = :orderType "
				+ " AND (t.updated <= NOW() - INTERVAL "
				+ secondsAgo
				+ " SECOND) AND t.order_status in ('"
				+ OrderStatus.EO_DISPATCHED.name() + "')";

		logger.info("soDispatchFailedOrder - secondsAgo {} - queryStr {}",
				secondsAgo, queryStr);
		try {
			Query query = em.createNativeQuery(queryStr);
			query.setParameter("orderStatus",
					OrderStatus.EO_DISPATCHED_FAIL.name());
			query.setParameter("assignee", "");
			query.setParameter("updatedBy", AuthConstant.ILOGIC_SYSTEM);
			query.setParameter("orderType", orderType.name());

			int ret = query.executeUpdate();
			return ret;
		} catch (Exception e) {
			logger.error(
					"Failed to update order status into EO_DISPATCHED_FAIL", e);
		}

		return 0;
	}

	public List<OrderBooking> filterOrders(String orderCode, String createdBy, 
			List<OrderType> ordTypeList, OrderStatus ordStatus, List<String> hubCodes, 
			Date shipDate, String sender, String senderAddress, String receiver,
			String receiverAddress, String shipper, boolean pendingInDelivery,
			String orderBy,
			int page, int size) {
		// search pending FO in-delivery order
		if (pendingInDelivery) {
			Calendar cal = Calendar.getInstance();
			cal.add(Calendar.HOUR, -pendingLimitedTime);
			PageRequest pageRequest = new PageRequest(page, size);
			OrderType ordType = OrderType.FO;
			if ((ordTypeList != null)
					&& ordTypeList.contains(OrderType.EXTERNAL_FO)) {
				ordType = OrderType.EXTERNAL_FO;
			}
			return orderBookingRepo.findPendingOrderInDelivery(ordType,
					cal.getTime(), pageRequest);
		}
		// search order based on some given condition
		final CriteriaBuilder cb = em.getCriteriaBuilder();
		final CriteriaQuery<OrderBooking> query = cb
				.createQuery(OrderBooking.class);

		final Root<OrderBooking> root = query.from(OrderBooking.class);
		final Join<OrderBooking, Contact> pickupInfo = root.join("pickupInfo");
		final Join<OrderBooking, Location> pickupLocation = root.join(
				"pickupLocation", JoinType.LEFT);
		final Join<OrderBooking, Contact> dropOffInfo = root
				.join("dropOffInfo");
		final Join<OrderBooking, Location> dropOffLocation = root.join(
				"dropOffLocation", JoinType.LEFT);
		final Join<OrderBooking, MileInfo> mileInfo = root.join("mileInfo",
				JoinType.LEFT);

		List<Predicate> conditions = new ArrayList<Predicate>();
		if ((ordTypeList != null) && (ordTypeList.size() > 0)) {
			conditions.add(root.get("orderType").in(ordTypeList));
		}		
		if (!StringUtils.isEmpty(createdBy)) {
			conditions.add(cb.like(root.get("createdBy"), "%"
					+ createdBy.trim() + "%"));
		}
		if ((hubCodes != null) && (hubCodes.size() > 0)) {
			conditions.add(root.get("dropOffHubCode").in(hubCodes));
		}
		
		if (!StringUtils.isEmpty(orderCode)) {
			conditions.add(cb.or(
					cb.like(root.get("orderCode"), "%"
								+ orderCode.trim() + "%"),
					cb.like(root.get("partnerWaybill"), "%"
							+ orderCode.trim() + "%")));
			
		} else {
			if (ordStatus != null) {
				conditions.add(cb.equal(root.get("orderStatus"), ordStatus));
			}

			if (!StringUtils.isEmpty(sender)) {
				String cSender = "%" + sender.trim() + "%";
				conditions.add(cb.or(
						cb.like(pickupInfo.get("name"),cSender), 
						cb.like(pickupInfo.get("phoneNumber"), cSender)));
			}
			if (!StringUtils.isEmpty(senderAddress)) {
				conditions.add(cb.like(pickupLocation.get("address"),
						"%" + senderAddress.trim() + "%"));
			}
			if (!StringUtils.isEmpty(receiver)) {
				String cReceiver = "%" + receiver.trim() + "%";
				conditions.add(cb.or(
						cb.like(dropOffInfo.get("name"), cReceiver), 
						cb.like(dropOffInfo.get("phoneNumber"), cReceiver)));
			}
			if (!StringUtils.isEmpty(receiverAddress)) {
				conditions.add(cb.like(dropOffLocation.get("address"), 
						"%" + receiverAddress.trim() + "%"));
			}
			if (shipDate != null) {
				conditions.add(cb.between(root.<Date> get("created"),
						DateUtil.beginOfDay(shipDate),
						DateUtil.endOfDay(shipDate)));
			}

			if (!StringUtils.isEmpty(shipper)) {
				String cShipper = "%" + shipper.trim() + "%";
				conditions.add(cb.or(
						cb.like(root.get("shipper"), cShipper),
						cb.like(mileInfo.get("assignee"), cShipper)));
			}
		}

		query.select(root).distinct(true)
			.where(cb.and(conditions.toArray(new Predicate[0])))
				.orderBy(cb.desc(root.get(orderBy)));
		final List<OrderBooking> ordList = em.createQuery(query)
				.setFirstResult((page) * size).setMaxResults(size)
				.getResultList();
		return ordList;
	}
	
	public List<OrderBooking> filterOrdersDropOffAtBox(String createdBy, 
			Date fromDate, Date toDate,
			List<String> orderCodes, List<OrderType> orderTypes, List<OrderStatus> statuses,
			String keyword, SortingOption sortingOption,
			int page, int size) {
		final CriteriaBuilder cb = em.getCriteriaBuilder();
		final CriteriaQuery<OrderBooking> query = cb.createQuery(OrderBooking.class);
		final Root<OrderBooking> root = query.from(OrderBooking.class);
		
		List<Predicate> conditions = new ArrayList<Predicate>();
		if (!StringUtils.isEmpty(createdBy)) {
			conditions.add(cb.equal(root.get("createdBy"), createdBy));
		}	
		if (fromDate != null) {
			conditions.add(cb.greaterThanOrEqualTo(root.<Date> get("created"),
					DateUtil.beginOfDay(fromDate)));
		}
		if (toDate != null) {
			conditions.add(cb.lessThanOrEqualTo(root.<Date> get("created"),
					DateUtil.endOfDay(toDate)));
		}
		if ((orderCodes != null) && (orderCodes.size() > 0)) {
			conditions.add(root.get("orderCode").in(orderCodes));
		}		
		if ((orderTypes != null) && (orderTypes.size() > 0)) {
			conditions.add(root.get("orderType").in(orderTypes));
		}
		if ((statuses != null) && (statuses.size() > 0)) {
			conditions.add(root.get("orderStatus").in(statuses));
		}	
		
		if (!StringUtils.isEmpty(keyword)) {
			keyword = "%" + keyword.trim() + "%";			
			conditions.add(cb.or(cb.like(root.get("orderCode"), keyword),
					             cb.like(root.get("partnerWaybill"), keyword),
					             cb.like(root.get("dropOffHubCode"), keyword)));
		}
		
		if (sortingOption != null) {
			switch (sortingOption) {
			case ORDER_DESC:
				query.select(root).distinct(true)
					.where(cb.and(conditions.toArray(new Predicate[0]))).orderBy(
						cb.desc(root.get("orderCode")));
				break;
			case DELIVERY_TIME_DESC:
				query.select(root).distinct(true)
					.where(cb.and(conditions.toArray(new Predicate[0]))).orderBy(
						cb.desc(root.get("delivered")));
				break;
			default: // Recently updated orders
				query.select(root).distinct(true)
					.where(cb.and(conditions.toArray(new Predicate[0]))).orderBy(
						cb.desc(root.get("updated")));
				break;			
			}
		} else { // Recently created orders
			query.select(root).distinct(true)
				.where(cb.and(conditions.toArray(
					new Predicate[0]))).orderBy(cb.desc(root.get("created")));
		}

		if ((page >= 0) && (size > 0)) { 
			return em.createQuery(query)
					.setFirstResult((page) * size).setMaxResults(size)
					.getResultList();
		} else { // Get all
			return em.createQuery(query).getResultList();
		}
	}

	public List<OrderExportWrapper> filterOrders(String createdBy, String keyword,
			List<OrderType> ordTypes, List<OrderStatus> statuses,
			String orderBy,
			int page, int size) {
		final CriteriaBuilder cb = em.getCriteriaBuilder();
		final CriteriaQuery<OrderBooking> query = cb
				.createQuery(OrderBooking.class);
		final Root<OrderBooking> root = query.from(OrderBooking.class);
		final Join<OrderBooking, Contact> pickupInfo = root.join("pickupInfo");
		final Join<OrderBooking, Location> pickupLocation = root.join(
				"pickupLocation", JoinType.LEFT);
		final Join<OrderBooking, Contact> dropOffInfo = root
				.join("dropOffInfo");
		final Join<OrderBooking, Location> dropOffLocation = root.join(
				"dropOffLocation", JoinType.LEFT);

		List<Predicate> conditions = new ArrayList<Predicate>();
		if ((ordTypes != null) && (ordTypes.size() > 0)) {
			conditions.add(root.get("orderType").in(ordTypes));
		}				
		if (!StringUtils.isEmpty(createdBy)) {
			conditions.add(cb.like(root.get("createdBy"), "%"
					+ createdBy.trim() + "%"));
		}
		if (!StringUtils.isEmpty(keyword)) {
			String cKeyword = "%" + keyword.trim() + "%";
			conditions.add(
				cb.or(cb.like(root.get("orderCode"), cKeyword), 
					  cb.like(root.get("partnerWaybill"), cKeyword), 
					  cb.like(root.get("shipper"), cKeyword), 
					  cb.like(root.get("partner"), cKeyword), 
					  cb.like(pickupInfo.get("name"), cKeyword), 
					  cb.like(pickupInfo.get("phoneNumber"), cKeyword), 
					  cb.like(pickupLocation.get("address"), cKeyword),
					  cb.like(pickupLocation.get("placeName"), cKeyword), 
					  cb.like(dropOffInfo.get("name"), cKeyword), 
					  cb.like(dropOffInfo.get("phoneNumber"), cKeyword), 
					  cb.like(dropOffLocation.get("address"), cKeyword), 
					  cb.like(dropOffLocation.get("placeName"),cKeyword)));
		}
		if ((statuses != null) && (statuses.size() > 0)) {
			conditions.add(root.get("orderStatus").in(statuses));
		}
		query.where(cb.and(conditions.toArray(new Predicate[0]))).orderBy(
				cb.desc(root.get(orderBy)));
		final List<OrderBooking> ordList = em.createQuery(query)
				.setFirstResult((page) * size).setMaxResults(size)
				.getResultList();

		return ordList.stream().map(o -> {			
			if (OrderType.isBookingType(o.getOrderType())) {
				Hub hub = hubRepo.findHubByHubCode(o.getPickupHubCode());
				return new OrderExportWrapper(o, hub.getCode(), hub.getName());
			}
			return new OrderExportWrapper(o, "", "");		
		}).collect(Collectors.toList());

	}

	public List<OrderExportWrapper> exportOrders(OrderType orderType,
			String statusKeyword,
			String customerName, Date shipStartDate, Date shipEndDate,
			String srcProvince, String desProvince, int page, int size) {
		final CriteriaBuilder cb = em.getCriteriaBuilder();
		final CriteriaQuery<OrderBooking> query = cb
				.createQuery(OrderBooking.class);
		final Root<OrderBooking> root = query.from(OrderBooking.class);
		final Join<OrderBooking, Contact> pickupInfo = root.join("pickupInfo");
		final Join<OrderBooking, Location> pickupLocation = root
				.join("pickupLocation", JoinType.LEFT);
		final Join<OrderBooking, Contact> dropOffInfo = root
				.join("dropOffInfo");
		final Join<OrderBooking, Location> dropOffLocation = root
				.join("dropOffLocation", JoinType.LEFT);

		List<Predicate> conditions = new ArrayList<Predicate>();
		if (orderType != null) {
			conditions.add(cb.equal(root.get("orderType"), orderType));
		}
		if (!StringUtils.isEmpty(statusKeyword)) {
			List<OrderStatus> cStatusList = this.getMatchingStatus(statusKeyword.trim());
			if (cStatusList.size() > 0) {
				conditions.add(root.get("orderStatus").in(cStatusList));
			}
		}
		if (!StringUtils.isEmpty(customerName)) {
			String cName = "%" + customerName.trim() + "%";
			conditions.add(cb.or(
					cb.like(pickupInfo.get("name"), cName),
					cb.like(dropOffInfo.get("name"), cName)));
		}
		if (!StringUtils.isEmpty(srcProvince)) {
			conditions.add(cb.like(pickupLocation.get("level1"),
					"%" + srcProvince.trim() + "%"));
		}
		if (!StringUtils.isEmpty(desProvince)) {
			conditions.add(cb.like(dropOffLocation.get("level1"),
					"%" + desProvince.trim() + "%"));
		}
		if (shipStartDate != null) {
			conditions.add(cb.greaterThanOrEqualTo(root.<Date> get("created"),
					DateUtil.beginOfDay(shipStartDate)));
		}
		if (shipEndDate != null) {
			conditions.add(cb.lessThanOrEqualTo(root.<Date> get("created"),
					DateUtil.endOfDay(shipEndDate)));
		}

		query.where(cb.and(conditions.toArray(new Predicate[0]))).orderBy(
				cb.desc(root.get("created")));
		List<OrderBooking> ordList;
		if (size > 0) {
			ordList = em.createQuery(query)
					.setFirstResult((page) * size).setMaxResults(size)
					.getResultList();
		} else {
			ordList = em.createQuery(query).getResultList();
		}
		return ordList.stream().map(o -> {			
			if (OrderType.isBookingType(o.getOrderType())) {
				Hub hub = hubRepo.findHubByHubCode(o.getPickupHubCode());
				if(hub != null) {
					return new OrderExportWrapper(o, hub.getCode(), hub.getName());
				} else {
					return new OrderExportWrapper(o, "", "");
				}
			}
			return new OrderExportWrapper(o, "", "");		
		}).collect(Collectors.toList());
	}

	public List<OrderBooking> filterOrdersByUsername(String username,
			Date fromTradingDate, Date toTradingDate, int page, int size) {

		final CriteriaBuilder cb = em.getCriteriaBuilder();
		final CriteriaQuery<OrderBooking> query = cb
				.createQuery(OrderBooking.class);

		final Root<OrderBooking> root = query.from(OrderBooking.class);

		List<Predicate> conditions = new ArrayList<Predicate>();
		conditions.add(cb.equal(cb.upper(root.get("createdBy")), username.toUpperCase()));

		if (fromTradingDate != null) {
			conditions.add(cb.greaterThanOrEqualTo(root.<Date> get("created"),
					DateUtil.beginOfDay(fromTradingDate)));
		}
		if (toTradingDate != null) {
			conditions.add(cb.lessThanOrEqualTo(root.<Date> get("created"),
					DateUtil.endOfDay(toTradingDate)));
		}

		query.where(cb.and(conditions.toArray(new Predicate[0]))).orderBy(
				cb.desc(root.get("created")));
		final List<OrderBooking> ordList = em.createQuery(query)
				.setFirstResult((page) * size).setMaxResults(size)
				.getResultList();

		return ordList;

	}

	/**
	 * This function is used by operators to update order status manually
	 */
	@Transactional
	public OrderStatus updateOrderStatusByOperator(String orderCode,
			OrderStatus orderStatus, Date deliveredDate, 
			String shipper, Role shipperRole, 
			boolean collectFee, boolean collectCod, PaymentType paymentType,
			String operationRemark) {
		OrderBooking ord = orderBookingRepo.findByOrderCode(orderCode);
        ExternalApiKey apiKey = externalOrderBookingService.retrieveApiKey(ord);
        boolean sms = (apiKey != null) ? apiKey.isSms() : true;
        boolean email = (apiKey != null) ? apiKey.isEmail() : true;
		
		String username = SecurityUtil.getCurrentUserName();
		logger.info(
				"Operator {} - order {} status {} -> {} - collect fee {} - collect COD {} - payment type {} - deliveredDate {}",
				username, ord.getOrderCode(), ord.getOrderStatus(), orderStatus,
				collectFee, collectCod, paymentType, deliveredDate);
		if (OrderType.isBookingType(ord.getOrderType())) {
			ord = bookingService.changeBookingStatus(ord, orderStatus, deliveredDate, 
					username, operationRemark, "", true);
		} else {
			ord = this.performStatusChanged(
					ord, ord.getParcels().get(0).getCategory(), 
					orderStatus, deliveredDate, shipper,
					shipperRole, username, operationRemark, 
					collectFee, collectCod, paymentType,
					false, ord.getOrderStatus(), null, null, 
					true, sms, email);
		}
		return ord.getOrderStatus();
	}

	/**
	 * Get list of orders that are INBOUND/OUTBOUND hub and assigned to shipper.
	 * 
	 * @param operation
	 * @param hubCode
	 * @param shipper
	 * @return
	 */
	public List<OrderDetailWrapper> getHubOrder(HubOperation operation,
			String hubCode, String shipper, Role shipperRole) {
		List<OrderBooking> retList = null;
		List<OrderStatus> foStatusList = new ArrayList<OrderStatus>();
		List<OrderStatus> eosoStatusList = new ArrayList<OrderStatus>();
		boolean isDriver = (shipperRole != null)
				&& (Role.ROLE_DRIVER.equals(shipperRole) || Role.ROLE_DRIVER_STAFF
						.equals(shipperRole));
		switch (operation) {
		case HUB_INBOUND:
			// FO
			if (!isDriver) {
				foStatusList.add(OrderStatus.FO_SUBMITTED);
			}
			foStatusList.add(OrderStatus.FO_IN_DELIVERY);
			foStatusList.add(OrderStatus.FO_DELIVERY_FAIL);
			retList = orderBookingRepo.getInBoundHubOrder(hubCode, shipper,
					foStatusList);
			// SO/EO
			if (!isDriver) {
				eosoStatusList.add(OrderStatus.SO_SUBMITTED);
				eosoStatusList.add(OrderStatus.SO_WITH_SHUTTLE);
				eosoStatusList.add(OrderStatus.EO_SUBMITTED);
				eosoStatusList.add(OrderStatus.EO_WITH_SHUTTLE);
			}
			eosoStatusList.add(OrderStatus.SO_WITH_PICKUP);
			eosoStatusList.add(OrderStatus.SO_IN_DELIVERY);
			eosoStatusList.add(OrderStatus.SO_DELIVERY_FAIL);
			eosoStatusList.add(OrderStatus.EO_WITH_PICKUP);
			eosoStatusList.add(OrderStatus.EO_IN_DELIVERY);
			eosoStatusList.add(OrderStatus.EO_DELIVERY_FAIL);

			List<OrderBooking> inboundOrder = orderBookingRepo
					.getInBoundSOEOOrder(hubCode, shipper, eosoStatusList);
			retList.addAll(inboundOrder);
			break;
		default:
			// FO
			foStatusList.add(OrderStatus.FO_ACCEPTED);
			retList = orderBookingRepo.getOutBoundHubOrder(hubCode, shipper,
					foStatusList);
			// SO/EO
			eosoStatusList.add(OrderStatus.SO_ACCEPTED);
			eosoStatusList.add(OrderStatus.EO_ACCEPTED);
			List<OrderBooking> outboundSOOrder = orderBookingRepo
					.getOutBoundSOEOOrder(hubCode, shipper, eosoStatusList);
			retList.addAll(outboundSOOrder);
			break;
		}

		return OrderDetailWrapper.wrapOrderDetailList(retList);
	}

	public List<OrderDetailWrapper> getSortingHubOrder(HubOperation operation,
			String hubCode, String shipper, Role shipperRole) {
		List<OrderBooking> retList = null;
		// List<OrderBooking> result = null;
		List<OrderStatus> statusList = new ArrayList<OrderStatus>();
		boolean isDriver = (shipperRole != null)
				&& (Role.ROLE_DRIVER.equals(shipperRole) || Role.ROLE_DRIVER_STAFF
						.equals(shipperRole));
		switch (operation) {
		case HUB_INBOUND: // SORTING_INBOUND
			statusList.add(OrderStatus.SO_WITH_PICKUP);
			statusList.add(OrderStatus.SO_IN_DELIVERY);
			statusList.add(OrderStatus.EO_WITH_PICKUP);
			statusList.add(OrderStatus.EO_IN_DELIVERY);

			retList = orderBookingRepo.getInBoundSOEOOrder(hubCode, shipper,
					statusList);
			break;
		default: // SORTING_OUTBOUND
			if (!isDriver) {
				statusList.add(OrderStatus.SO_WITH_SHUTTLE);
				statusList.add(OrderStatus.SO_WITH_LINEHAUL);
				statusList.add(OrderStatus.SO_DISPATCHED);
				statusList.add(OrderStatus.EO_WITH_SHUTTLE);
				statusList.add(OrderStatus.EO_WITH_LINEHAUL);
				statusList.add(OrderStatus.EO_DISPATCHED);
			}
			statusList.add(OrderStatus.SO_ACCEPTED);
			statusList.add(OrderStatus.EO_ACCEPTED);

			retList = orderBookingRepo.getOutBoundSOEOOrder(hubCode, shipper,
					statusList);
			break;
		}

		return OrderDetailWrapper.wrapOrderDetailList(retList);
	}

	public String updateWaybill(Long orderId, String waybill) {
		OrderBooking ord = orderBookingRepo.findOne(orderId);
		if (ord != null) {
			ord.setPartnerWaybill(waybill);
			ord = orderBookingRepo.save(ord);
			return waybill;
		}
		return null;
	}

	public String addLockerImages(String orderCode, List<String> lockerImages) {
		String ordCode = stampService.retrieveOrderCode(orderCode);
		OrderBooking ord = orderBookingRepo.findByOrderCode(ordCode);
		if (ord == null) {
			return AuthConstant.ERR_ORDER_NOT_FOUND;
		}
		ord.addLockerImages(lockerImages);
		orderBookingRepo.save(ord);
		return null;
	}

	public String addEvidenceImages(String orderCode,
			List<String> evidenceImages) {
		String ordCode = stampService.retrieveOrderCode(orderCode);
		OrderBooking ord = orderBookingRepo.findByOrderCode(ordCode);
		if (ord == null) {
			return AuthConstant.ERR_ORDER_NOT_FOUND;
		}
		ord.addEvidenceImages(evidenceImages);
		orderBookingRepo.save(ord);
		return null;
	}

	public List<OrderStatus> getNextTransition(OrderType orderType,
			OrderStatus orderStatus, MileType mileType) {
		List<OrderStatus> ret = null;
		switch (orderType) {
		case FO:
		case EXTERNAL_FO:
			ret = this.getFONextTransition(orderStatus);
			break;
		case SO:
		case EXTERNAL_SO:
			ret = this.getSONextTransition(orderStatus, mileType);
			break;
		case EO:
		case EXTERNAL_EO:
			ret = this.getEONextTransition(orderStatus, mileType);
			break;
		case BOX_BOOKING:
		case EXTERNAL_LEL:
		case INSTANT_ORDER_BOX_BOOKING:
			ret = this.getBBNextTransition(orderStatus);
			break;
		default:
			break;
		}
		return ret;
	}

	private List<OrderStatus> getBBNextTransition(OrderStatus orderStatus) {
		List<OrderStatus> ret = new ArrayList<OrderStatus>();
		switch (orderStatus) {
		case BOX_BOOKING_SUBMITTED:
			ret.add(OrderStatus.BOX_BOOKING_NOT_USED);
			ret.add(OrderStatus.BOX_BOOKING_AT_HUB_FOR_COLLECTION);
			break;
		case BOX_BOOKING_DELIVERY_FAIL:
		case BOX_BOOKING_AT_HUB_FOR_COLLECTION:
			ret.add(OrderStatus.BOX_BOOKING_COLLECTED_BY_ILOGIC);
			ret.add(OrderStatus.BOX_BOOKING_DELIVERED);
			ret.add(OrderStatus.BOX_BOOKING_DELIVERED_BY_ILOGIC);
			ret.add(OrderStatus.BOX_BOOKING_LOST);
			ret.add(OrderStatus.BOX_BOOKING_RETURNED_TO_SENDER);
			break;
		case BOX_BOOKING_LOST:
			ret.add(OrderStatus.BOX_BOOKING_FOUND);
			ret.add(OrderStatus.BOX_BOOKING_LOST_CONFIRMED);
			// In case of Locker action mistake on informed Lost from Receiver.
			ret.add(OrderStatus.BOX_BOOKING_DELIVERED);
			break;
		case BOX_BOOKING_FOUND:
			ret.add(OrderStatus.BOX_BOOKING_RETURNED_TO_ILOGIC);
			break;
		case BOX_BOOKING_COLLECTED_BY_ILOGIC:
			ret.add(OrderStatus.BOX_BOOKING_RETURNED_TO_ILOGIC);
			ret.add(OrderStatus.BOX_BOOKING_LOST);
			break;
		case BOX_BOOKING_RETURNED_TO_ILOGIC:
		case BOX_BOOKING_DAMAGED:
			ret.add(OrderStatus.BOX_BOOKING_DAMAGED);
			ret.add(OrderStatus.BOX_BOOKING_DELIVERED_BY_ILOGIC);
			ret.add(OrderStatus.BOX_BOOKING_RETURNED_TO_SENDER);
			ret.add(OrderStatus.BOX_BOOKING_LOST);
			ret.add(OrderStatus.BOX_BOOKING_DISPOSED);
			break;
		default:
			break;
		}
		return ret;
	}

	private List<OrderStatus> getFONextTransition(OrderStatus orderStatus) {
		List<OrderStatus> ret = new ArrayList<OrderStatus>();
		switch (orderStatus) {
		case FO_SUBMITTED:
			ret.add(OrderStatus.FO_DISPATCHED);
			ret.add(OrderStatus.FO_AT_HUB);
			ret.add(OrderStatus.FO_CANCELLED);
			break;
		case FO_AT_HUB:
			ret.add(OrderStatus.FO_LOST);
			ret.add(OrderStatus.FO_AT_HUB_FOR_RETURN);
			break;
		case FO_DISPATCHED:
			ret.add(OrderStatus.FO_CANCELLED);
			ret.add(OrderStatus.FO_ACCEPTED);
			ret.add(OrderStatus.FO_REJECTED_BY_SHIPPER);
			ret.add(OrderStatus.FO_REJECTED_BY_SYSTEM);
			break;
		case FO_DISPATCHED_FAIL:
			ret.add(OrderStatus.FO_CANCELLED);
			ret.add(OrderStatus.FO_DISPATCHED);
			ret.add(OrderStatus.FO_REJECTED_BY_SYSTEM);
			break;
		case FO_ACCEPTED:
			ret.add(OrderStatus.FO_CANCELLED);
			ret.add(OrderStatus.FO_REJECTED_BY_SHIPPER);
			ret.add(OrderStatus.FO_DISPATCHED);
			ret.add(OrderStatus.FO_WITH_RIDER);
			break;
		case FO_WITH_RIDER:
			ret.add(OrderStatus.FO_LOST);
			ret.add(OrderStatus.FO_IN_DELIVERY);
			break;
		case FO_LOST:
			ret.add(OrderStatus.FO_LOST_CONFIRMED);
			ret.add(OrderStatus.FO_FOUND);
			break;
		case FO_FOUND:
			ret.add(OrderStatus.FO_DELIVERED);
			ret.add(OrderStatus.FO_RETURNED_TO_SENDER);
			break;
		case FO_IN_DELIVERY:
			ret.add(OrderStatus.FO_LOST);
			ret.add(OrderStatus.FO_DELIVERY_FAIL);
			ret.add(OrderStatus.FO_DELIVERED);
			ret.add(OrderStatus.FO_AT_HUB_FOR_COLLECTION);
			break;
		case FO_DELIVERY_FAIL:
			ret.add(OrderStatus.FO_LOST);
			ret.add(OrderStatus.FO_RETURNED_TO_SENDER);
			ret.add(OrderStatus.FO_RETURNED_TO_ILOGIC);
			ret.add(OrderStatus.FO_AT_HUB_FOR_RETURN);
			break;
		case FO_AT_HUB_FOR_COLLECTION:
			ret.add(OrderStatus.FO_LOST);
			ret.add(OrderStatus.FO_DELIVERY_FAIL);
			ret.add(OrderStatus.FO_DELIVERED);
			break;
		case FO_COLLECTED_BY_ILOGIC:
			ret.add(OrderStatus.FO_LOST);
			ret.add(OrderStatus.FO_RETURNED_TO_ILOGIC);
			break;
		case FO_AT_HUB_FOR_RETURN:
			ret.add(OrderStatus.FO_LOST);
			ret.add(OrderStatus.FO_RETURNED_TO_ILOGIC);
			ret.add(OrderStatus.FO_DELIVERED_BY_ILOGIC);
			break;
		case FO_RETURNED_TO_ILOGIC:
			ret.add(OrderStatus.FO_LOST);
			ret.add(OrderStatus.FO_DELIVERED_BY_ILOGIC);
			ret.add(OrderStatus.FO_RETURNED_TO_SENDER);
			ret.add(OrderStatus.FO_DISPOSED);
			break;
		default:
			break;
		}
		return ret;
	}

	private List<OrderStatus> getSONextTransition(OrderStatus orderStatus, MileType mileType) {
		List<OrderStatus> ret = new ArrayList<OrderStatus>();
		switch (orderStatus) {
		case SO_SUBMITTED:
			ret.add(OrderStatus.SO_CANCELLED);
			ret.add(OrderStatus.SO_PICKUP_DISPATCHED);
			ret.add(OrderStatus.SO_AT_HUB);
			ret.add(OrderStatus.SO_WITH_LINEHAUL);
			break;
		case SO_PICKUP_DISPATCHED:
			ret.add(OrderStatus.SO_CANCELLED);
			ret.add(OrderStatus.SO_PICKUP_DISPATCHED_FAIL);
			ret.add(OrderStatus.SO_PICKUP_ACCEPTED);
			break;
		case SO_PICKUP_DISPATCHED_FAIL:
			ret.add(OrderStatus.SO_CANCELLED);
			ret.add(OrderStatus.SO_PICKUP_DISPATCHED);
			ret.add(OrderStatus.SO_REJECTED_BY_SYSTEM);
			break;
		case SO_PICKUP_ACCEPTED:
			ret.add(OrderStatus.SO_CANCELLED);
			ret.add(OrderStatus.SO_PICKUP_DISPATCHED);
			ret.add(OrderStatus.SO_REJECTED_BY_SHIPPER);
			ret.add(OrderStatus.SO_WITH_PICKUP);
			break;
		case SO_WITH_PICKUP:
			ret.add(OrderStatus.SO_LOST_PICKUP);
			ret.add(OrderStatus.SO_AT_HUB);
			ret.add(OrderStatus.SO_WITH_SORTING);
			break;
		case SO_LOST_PICKUP:
			ret.add(OrderStatus.SO_LOST_CONFIRMED);
			ret.add(OrderStatus.SO_FOUND);
			break;
		case SO_AT_HUB:
			if ((mileType != null) && (MileType.FIRST_MILE.equals(mileType))) {
				ret.add(OrderStatus.SO_PICKUP_DISPATCHED);
			} else {
				ret.add(OrderStatus.SO_DISPATCHED);	
			}
			ret.add(OrderStatus.SO_LOST_HUB);
			ret.add(OrderStatus.SO_WITH_HUB_FOR_SHUTTLE);
			ret.add(OrderStatus.SO_WITH_LINEHAUL);
			break;
		case SO_DISPATCHED:
			ret.add(OrderStatus.SO_DISPATCHED_FAIL);
			ret.add(OrderStatus.SO_ACCEPTED);
			break;
		case SO_DISPATCHED_FAIL:
			ret.add(OrderStatus.SO_DISPATCHED);
			ret.add(OrderStatus.SO_WITH_HUB_FOR_SHUTTLE);
			break;
		case SO_WITH_HUB_FOR_SHUTTLE:
			ret.add(OrderStatus.SO_LOST_HUB);
			ret.add(OrderStatus.SO_WITH_SHUTTLE);
			break;
		case SO_LOST_HUB:
			ret.add(OrderStatus.SO_LOST_CONFIRMED);
			ret.add(OrderStatus.SO_FOUND);
			break;
		case SO_WITH_SHUTTLE:
			ret.add(OrderStatus.SO_LOST_SHUTTLE);
			ret.add(OrderStatus.SO_AT_HUB);
			ret.add(OrderStatus.SO_WITH_SORTING);
			break;
		case SO_LOST_SHUTTLE:
			ret.add(OrderStatus.SO_LOST_CONFIRMED);
			ret.add(OrderStatus.SO_FOUND);
			break;
		case SO_WITH_SORTING:
			ret.add(OrderStatus.SO_LOST_SORTING);
			ret.add(OrderStatus.SO_WITH_SHUTTLE);
			ret.add(OrderStatus.SO_WITH_LINEHAUL);
			break;
		case SO_LOST_SORTING:
			ret.add(OrderStatus.SO_LOST_CONFIRMED);
			ret.add(OrderStatus.SO_FOUND);
			break;
		case SO_WITH_LINEHAUL:
			ret.add(OrderStatus.SO_LOST_LINEHAUL);
			ret.add(OrderStatus.SO_WITH_SORTING);
			ret.add(OrderStatus.SO_AT_HUB);
			ret.add(OrderStatus.SO_AT_HUB_WAITING_FOR_COLLECT);
			ret.add(OrderStatus.SO_DELIVERED);
			ret.add(OrderStatus.SO_RETURNED_TO_ILOGIC);
			ret.add(OrderStatus.SO_RETURNED_TO_SENDER);
			break;
		case SO_LOST_LINEHAUL:
			ret.add(OrderStatus.SO_LOST_CONFIRMED);
			ret.add(OrderStatus.SO_FOUND);
			break;
		case SO_ACCEPTED:
			ret.add(OrderStatus.SO_DISPATCHED);
			ret.add(OrderStatus.SO_WITH_DRIVER);
			break;
		case SO_WITH_DRIVER:
			ret.add(OrderStatus.SO_LOST_DRIVER);
			ret.add(OrderStatus.SO_IN_DELIVERY);
			break;
		case SO_IN_DELIVERY:
			ret.add(OrderStatus.SO_LOST_DRIVER);
			ret.add(OrderStatus.SO_DELIVERY_FAIL);
			ret.add(OrderStatus.SO_DELIVERED);
			ret.add(OrderStatus.SO_AT_HUB_WAITING_FOR_COLLECT);
			break;
		case SO_DELIVERY_FAIL:
			ret.add(OrderStatus.SO_LOST_DRIVER);
			ret.add(OrderStatus.SO_RETURNED_TO_SENDER);
			ret.add(OrderStatus.SO_RETURNED_TO_ILOGIC);
			ret.add(OrderStatus.SO_RETURNED_TO_HUB);
			break;
		case SO_LOST_DRIVER:
			ret.add(OrderStatus.SO_LOST_CONFIRMED);
			ret.add(OrderStatus.SO_FOUND);
			break;
		case SO_AT_HUB_WAITING_FOR_COLLECT:
			ret.add(OrderStatus.SO_DELIVERED);
			ret.add(OrderStatus.SO_DELIVERY_FAIL);
			break;
		case SO_RETURNED_TO_HUB:
			ret.add(OrderStatus.SO_LOST_HUB);
			ret.add(OrderStatus.SO_RETURNED_TO_ILOGIC);
			ret.add(OrderStatus.SO_DELIVERED_BY_ILOGIC);
			break;
		case SO_COLLECTED_BY_ILOGIC:
			ret.add(OrderStatus.SO_LOST_ILOGIC);
			ret.add(OrderStatus.SO_RETURNED_TO_ILOGIC);
			break;
		case SO_RETURNED_TO_ILOGIC:
			ret.add(OrderStatus.SO_LOST_ILOGIC);
			ret.add(OrderStatus.SO_DELIVERED_BY_ILOGIC);
			ret.add(OrderStatus.SO_RETURNED_TO_SENDER);
			ret.add(OrderStatus.SO_DISPOSED);
			break;
		case SO_LOST_ILOGIC:
			ret.add(OrderStatus.SO_LOST_CONFIRMED);
			ret.add(OrderStatus.SO_FOUND);
			break;
		case SO_FOUND:
			ret.add(OrderStatus.SO_RETURNED_TO_SENDER);
			ret.add(OrderStatus.SO_RETURNED_TO_ILOGIC);
			ret.add(OrderStatus.SO_RETURNED_TO_HUB);
			ret.add(OrderStatus.SO_DELIVERED);
			ret.add(OrderStatus.SO_DELIVERED_BY_ILOGIC);
			break;
		default:
			break;
		}
		return ret;
	}

	private List<OrderStatus> getEONextTransition(OrderStatus orderStatus, MileType mileType) {
		List<OrderStatus> ret = new ArrayList<OrderStatus>();
		switch (orderStatus) {
		case EO_SUBMITTED:
			ret.add(OrderStatus.EO_CANCELLED);
			ret.add(OrderStatus.EO_PICKUP_DISPATCHED);
			ret.add(OrderStatus.EO_AT_HUB);
			ret.add(OrderStatus.EO_WITH_LINEHAUL);
			break;
		case EO_PICKUP_DISPATCHED:
			ret.add(OrderStatus.EO_CANCELLED);
			ret.add(OrderStatus.EO_PICKUP_DISPATCHED_FAIL);
			ret.add(OrderStatus.EO_PICKUP_ACCEPTED);
			break;
		case EO_PICKUP_DISPATCHED_FAIL:
			ret.add(OrderStatus.EO_CANCELLED);
			ret.add(OrderStatus.EO_PICKUP_DISPATCHED);
			ret.add(OrderStatus.EO_REJECTED_BY_SYSTEM);
			break;
		case EO_PICKUP_ACCEPTED:
			ret.add(OrderStatus.EO_CANCELLED);
			ret.add(OrderStatus.EO_PICKUP_DISPATCHED);
			ret.add(OrderStatus.EO_REJECTED_BY_SHIPPER);
			ret.add(OrderStatus.EO_WITH_PICKUP);
			break;
		case EO_WITH_PICKUP:
			ret.add(OrderStatus.EO_LOST_PICKUP);
			ret.add(OrderStatus.EO_AT_HUB);
			ret.add(OrderStatus.EO_WITH_SORTING);
			break;
		case EO_LOST_PICKUP:
			ret.add(OrderStatus.EO_LOST_CONFIRMED);
			ret.add(OrderStatus.EO_FOUND);
			break;
		case EO_AT_HUB:
			if ((mileType != null) && (MileType.FIRST_MILE.equals(mileType))) {
				ret.add(OrderStatus.EO_PICKUP_DISPATCHED);
			} else {
				ret.add(OrderStatus.EO_DISPATCHED);				
			}
			ret.add(OrderStatus.EO_LOST_HUB);
			ret.add(OrderStatus.EO_WITH_HUB_FOR_SHUTTLE);
			ret.add(OrderStatus.EO_WITH_LINEHAUL);
			break;
		case EO_DISPATCHED:
			ret.add(OrderStatus.EO_DISPATCHED_FAIL);
			ret.add(OrderStatus.EO_ACCEPTED);
			break;
		case EO_DISPATCHED_FAIL:
			ret.add(OrderStatus.EO_DISPATCHED);
			ret.add(OrderStatus.EO_WITH_HUB_FOR_SHUTTLE);
			break;
		case EO_WITH_HUB_FOR_SHUTTLE:
			ret.add(OrderStatus.EO_LOST_HUB);
			ret.add(OrderStatus.EO_WITH_SHUTTLE);
			break;
		case EO_LOST_HUB:
			ret.add(OrderStatus.EO_LOST_CONFIRMED);
			ret.add(OrderStatus.EO_FOUND);
			break;
		case EO_WITH_SHUTTLE:
			ret.add(OrderStatus.EO_LOST_SHUTTLE);
			ret.add(OrderStatus.EO_AT_HUB);
			ret.add(OrderStatus.EO_WITH_SORTING);
			break;
		case EO_LOST_SHUTTLE:
			ret.add(OrderStatus.EO_LOST_CONFIRMED);
			ret.add(OrderStatus.EO_FOUND);
			break;
		case EO_WITH_SORTING:
			ret.add(OrderStatus.EO_LOST_SORTING);
			ret.add(OrderStatus.EO_WITH_SHUTTLE);
			ret.add(OrderStatus.EO_WITH_LINEHAUL);
			break;
		case EO_LOST_SORTING:
			ret.add(OrderStatus.EO_LOST_CONFIRMED);
			ret.add(OrderStatus.EO_FOUND);
			break;
		case EO_WITH_LINEHAUL:
			ret.add(OrderStatus.EO_LOST_LINEHAUL);
			ret.add(OrderStatus.EO_WITH_SORTING);
			ret.add(OrderStatus.EO_AT_HUB);
			ret.add(OrderStatus.EO_AT_HUB_WAITING_FOR_COLLECT);
			ret.add(OrderStatus.EO_DELIVERED);
			ret.add(OrderStatus.EO_RETURNED_TO_ILOGIC);
			ret.add(OrderStatus.EO_RETURNED_TO_SENDER);
			break;
		case EO_LOST_LINEHAUL:
			ret.add(OrderStatus.EO_LOST_CONFIRMED);
			ret.add(OrderStatus.EO_FOUND);
			break;
		case EO_ACCEPTED:
			ret.add(OrderStatus.EO_DISPATCHED);
			ret.add(OrderStatus.EO_WITH_DRIVER);
			break;
		case EO_WITH_DRIVER:
			ret.add(OrderStatus.EO_LOST_DRIVER);
			ret.add(OrderStatus.EO_IN_DELIVERY);
			break;
		case EO_IN_DELIVERY:
			ret.add(OrderStatus.EO_LOST_DRIVER);
			ret.add(OrderStatus.EO_DELIVERY_FAIL);
			ret.add(OrderStatus.EO_DELIVERED);
			ret.add(OrderStatus.EO_AT_HUB_WAITING_FOR_COLLECT);
			break;
		case EO_DELIVERY_FAIL:
			ret.add(OrderStatus.EO_LOST_DRIVER);
			ret.add(OrderStatus.EO_RETURNED_TO_SENDER);
			ret.add(OrderStatus.EO_RETURNED_TO_ILOGIC);
			ret.add(OrderStatus.EO_RETURNED_TO_HUB);
			break;
		case EO_LOST_DRIVER:
			ret.add(OrderStatus.EO_LOST_CONFIRMED);
			ret.add(OrderStatus.EO_FOUND);
			break;
		case EO_AT_HUB_WAITING_FOR_COLLECT:
			ret.add(OrderStatus.EO_DELIVERED);
			ret.add(OrderStatus.EO_DELIVERY_FAIL);
			break;
		case EO_RETURNED_TO_HUB:
			ret.add(OrderStatus.EO_LOST_HUB);
			ret.add(OrderStatus.EO_RETURNED_TO_ILOGIC);
			ret.add(OrderStatus.EO_DELIVERED_BY_ILOGIC);
			break;
		case EO_COLLECTED_BY_ILOGIC:
			ret.add(OrderStatus.EO_LOST_ILOGIC);
			ret.add(OrderStatus.EO_RETURNED_TO_ILOGIC);
			break;
		case EO_RETURNED_TO_ILOGIC:
			ret.add(OrderStatus.EO_LOST_ILOGIC);
			ret.add(OrderStatus.EO_DELIVERED_BY_ILOGIC);
			ret.add(OrderStatus.EO_RETURNED_TO_SENDER);
			ret.add(OrderStatus.EO_DISPOSED);
			break;
		case EO_LOST_ILOGIC:
			ret.add(OrderStatus.EO_LOST_CONFIRMED);
			ret.add(OrderStatus.EO_FOUND);
			break;
		case EO_FOUND:
			ret.add(OrderStatus.EO_RETURNED_TO_SENDER);
			ret.add(OrderStatus.EO_RETURNED_TO_ILOGIC);
			ret.add(OrderStatus.EO_RETURNED_TO_HUB);
			ret.add(OrderStatus.EO_DELIVERED);
			ret.add(OrderStatus.EO_DELIVERED_BY_ILOGIC);
			break;
		default:
			break;
		}
		return ret;
	}

	@Transactional(rollbackFor = Exception.class)
	public OrderBooking submitNewOrder(OrderType orderType,
			VehicleType vehicleType, ParcelDimension parcelSize, Long dSize,
			Long rSize, Long cSize, Double weight, GoodsCategory goodsCategory, Long distance,
			Long pickupBoxId, String pickupHubCode, String pickupPlace, String pickupAddress,
			Double pickupLat, Double pickupLng, String pickupName,
			String pickupPhoneNumber, String dropOffHubCode,
			String dropOffPlace, String dropOffAddress, Double dropOffLat,
			Double dropOffLng, String dropOffName, String dropOffPhoneNumber,
			Date preferredPickupTime, Long codAmount, Long cashAdvancedAmount,
			String offerCode, Long discount, Long paymentMethodId,
			Long transactionId, Long shippingFee, Long codFee,
			Long cashAdvancedFee, Long doorToDoorFee, Long handleWithCareFee,
			Long highValueFee, Long dangerousFee, Long smellingFee,
			Long pickupAtBoxFee, Long deliverToBoxFee,
			Long preTotalFee, Long totalFee, Long vat, String remark, Boolean doorToDoor,
			Boolean handleWithCare, Boolean highValue, Boolean dangerous,
			Boolean smelling, List<String> images, Long routeId,
			Long deliveryLocationId, String dHubCode, String externalServiceName)
			throws BoxException, OrderException {
		// Validate offer
		Long offerId = null;
		Long offerTransId = null;
		if (!StringUtils.isEmpty(offerCode)) {
			List<String> hubCodes = new ArrayList<String>();
			if(pickupHubCode != null) {
				hubCodes.add(pickupHubCode);
			}
			if(dropOffHubCode != null) {
				hubCodes.add(dropOffHubCode);
			}
			OfferEntity offerRet = this.offerService.applyOffer(orderType, offerCode, hubCodes, null, paymentMethodId, preTotalFee);
			if (!AuthConstant.APPLY_OFFER_SUCCESS.equals(offerRet.getErrorCode())) {
				throw new OrderException(offerRet.getErrorCode());
			}
			offerId = offerRet.getOfferId();
			offerTransId = offerRet.getOfferTransId();
		}		
		
		OrderBooking ord = this.createOrder(orderType, parcelSize, vehicleType,
				distance, pickupHubCode, pickupPlace, pickupAddress, pickupLat,
				pickupLng, pickupName, pickupPhoneNumber, dropOffHubCode,
				dropOffPlace, dropOffAddress, dropOffLat, dropOffLng,
				dropOffName, dropOffPhoneNumber, preferredPickupTime,
				codAmount, cashAdvancedAmount, offerId, offerTransId, offerCode, discount,
				paymentMethodId, transactionId, shippingFee, codFee,
				cashAdvancedFee, doorToDoorFee, handleWithCareFee,
				highValueFee, dangerousFee, smellingFee, 
				pickupAtBoxFee, deliverToBoxFee,
				totalFee, vat, remark,
				images, routeId, deliveryLocationId, dHubCode, externalServiceName);
		if (ord == null) {
			// logger.warn("Failed to create order");
			return null;
		}
		// Single parcel
		List<Parcel> lst = new ArrayList<Parcel>();
		Parcel item = this.createParcel(goodsCategory, parcelSize, dSize,
				rSize, cSize, weight, highValue, handleWithCare, dangerous, smelling);
		lst.add(item);
		ord.setParcels(lst);
		// Driver & iLogic earning
		ord = this.calculateEarning(ord);
		// Save order to generate ID
		ord = orderBookingRepo.save(ord);

		// Generate useful codes
		ord = this.generateCodes(ord);
		// Generate secret key
		String secretKey = keyService.generateSecretKey(secretKeyLength, ord.getOrderCode());
		// Reserve pick-up box for order
		this.reserveBoxForOrder(ord.getPickupHubCode(), pickupBoxId, ord, secretKey);
		
		// Reserve drop-off box for FO order
		if (OrderType.getFOTypes().contains(ord.getOrderType())
				&& !StringUtils.isEmpty(ord.getDropOffHubCode())) {
			this.reserveBoxForOrder(ord.getDropOffHubCode(), ord.getOrderCode(),
					parcelSize);
		}

		// Execute Order payment & tracking
		this.executePaymentAndTracking(ord, goodsCategory, "",
				ord.getPaidBySender(), false, null, false, null, null, null);

		// Dispatch now or schedule <scheduledDispatch> minutes before the preferred pick up time 
		boolean dispatchNow = true;
		if (ord.getPreferredPickupTime() != null) {
			long diffMinutes = DateUtil.getDifferenceMinutes(new Date(), ord.getPreferredPickupTime());
			dispatchNow = diffMinutes <= this.scheduledDispatch;
		}
		if (dispatchNow && StringUtils.isEmpty(ord.getPickupHubCode())) {
			this.dispatchWorkingZone(ord);
		}
		
		// Shipment code of order
		ord = this.generateShipmentCode(ord);
		
		// B2CPD-1630 - Send email if there is new order to BD/OP mail group
		restUtil.sendNewOrderEmail(this.orderMailGroup, 
				ord.getOrderCode(), ord.getOrderType(),
				ord.getPickupLocation().getAddress(), ord.getDropOffLocation().getAddress(),
				this.websiteDomain);
		
		return ord;
	}
	
	private void dispatchWorkingZone(OrderBooking ord){
		if (OrderType.isFOType(ord.getOrderType())) {
			dispatchingService.dispatchWorkingZone(
					Role.ROLE_DRIVER_STAFF, 
					ord.getPickupLocation().getLevel2(), 
					ord, OrderStatus.FO_DISPATCHED);
		}
		if (OrderType.isSOType(ord.getOrderType())) {
			dispatchingService.dispatchWorkingZone(
					Role.ROLE_DRIVER_STAFF, 
					ord.getPickupLocation().getLevel2(), 
					ord, OrderStatus.SO_PICKUP_DISPATCHED);
		}
		if (OrderType.isEOType(ord.getOrderType())) {
			dispatchingService.dispatchWorkingZone(
					Role.ROLE_DRIVER_STAFF, 
					ord.getPickupLocation().getLevel2(), 
					ord, OrderStatus.EO_PICKUP_DISPATCHED);
		}
	}

	/**
	 * Get list of orders with way bill.
	 * 
	 * @param page
	 *            zero-based page index.
	 * @param size
	 *            the size of the page to be returned.
	 * @return
	 */
	public List<OrderWaybillWrapper> getOrderListWithWayBill() {
		
		List<OrderBooking> ordList = orderBookingRepo.getPartnerWayBill();
		logger.info("Logistic Tracking - List partner Size : " + ordList.size());
		return ordList.stream().map(p -> {
			OrderWaybillWrapper order = new OrderWaybillWrapper();
			order.setOrderCode(p.getOrderCode());
			order.setPartner(p.getPartner());
			order.setPartnerWaybill(p.getPartnerWaybill());
			order.setOrderType(p.getOrderType());
			return order;
		}).collect(Collectors.toList());
	}
	
	public int updateOrdersPartnerWaybill(List<OrderWaybillStatusWrapper> jplOrders) {
		for(OrderWaybillStatusWrapper jplOrder : jplOrders) {
			List<OrderBooking> bookingOrders = orderBookingRepo.getAllWithWayBill(jplOrder.getTracking_no());
			for(OrderBooking bookingOrder : bookingOrders) {
				OrderStatus mappingStatus = getOrderStatusFromJPL(jplOrder.getStatus(), bookingOrder.getOrderType(), jplOrder.getPartner());
				logger.info("Logistic Tracking - Tracking No : " + jplOrder.getTracking_no() + " - Tracking Status : " + jplOrder.getStatus()
				+ " - Mapping Ilogic Status : " + mappingStatus + " - OrderType : " + bookingOrder.getOrderType());
				if(mappingStatus != null) {
					bookingOrder.setOrderStatus(mappingStatus);
					bookingOrder.setUpdatedBy(AuthConstant.ILOGIC_SYSTEM);
					orderBookingRepo.save(bookingOrder);
				}
			}
		}
		return 0;
	}
	
	public List<String> createOrdersPartnerWaybill(List<OrderWaybillWrapper> orders) {
		List<String> ordersCreated = new ArrayList<String>();
		for(OrderWaybillWrapper order : orders) {
			OrderBooking orderBooking = orderBookingRepo.findByOrderCode(order.getOrderCode());
			if(orderBooking != null) {
				String partner = StringUtils.EMPTY;
				String partnerWaybill = StringUtils.EMPTY;
				//1. Create Order Partner Waybill
				if(AuthConstant.SPEEDLINK_PARTNER.equals(order.getPartner())) {
					SpeedLinkResponseWrapper resp = restUtil.createSpeedLinkOrder(orderBooking);
					if(resp != null && resp.getError_code() == AuthConstant.SPEEDLINK_CREATE_ORDER_SUCCESS) {
						partner = AuthConstant.SPEEDLINK_PARTNER;
						partnerWaybill = orderBooking.getOrderCode();
						ordersCreated.add(partner + " - " + partnerWaybill);
					}
				} else if(AuthConstant.GHTK_PARTNER.equals(order.getPartner())) {
					GhtkResponseWrapper resp = restUtil.createGhtkOrder(orderBooking);
					if(resp != null && resp.getSuccess()) {
						partner = AuthConstant.GHTK_PARTNER;
						partnerWaybill = resp.getPartnerWaybill();
						ordersCreated.add(partner + " - " + partnerWaybill);
					}
				}
				if(StringUtils.isNotBlank(partnerWaybill)) {
					orderBooking.setPartner(partner);
					orderBooking.setPartnerWaybill(partnerWaybill);
					orderBooking.setUpdatedBy(AuthConstant.ILOGIC_SYSTEM);
					orderBookingRepo.save(orderBooking);
				}
			}
		}
		return ordersCreated;
		
	}
	
	private OrderStatus getOrderStatusFromJPL(String status, OrderType orderType, String partner) {
		if(AuthConstant.SPEEDLINK_PARTNER.equals(partner)) {
			return getOrderStatusFromSpeedLink(status, orderType);
		} else if(AuthConstant.GHTK_PARTNER.equals(partner)) {
			return  getOrderStatusFromGhtk(status, orderType);
		}
		return null;
	}
	
	private OrderStatus getOrderStatusFromSpeedLink(String status, OrderType orderType) {
		OrderStatus orderStatus = null;
		switch(status) {
			case AuthConstant.SPEEDLINK_STATUS_PROCESSING:
				//orderStatus = getMappingOrderStatus(orderType, OrderStatus.SO_WITH_LINEHAUL, OrderStatus.EO_WITH_LINEHAUL);
				break;
			case AuthConstant.SPEEDLINK_STATUS_DELAYED:
				orderStatus = getMappingOrderStatus(orderType, OrderStatus.SO_WITH_LINEHAUL, OrderStatus.EO_WITH_LINEHAUL);
				break;
			case AuthConstant.SPEEDLINK_STATUS_RESCHEDULE:
				orderStatus = getMappingOrderStatus(orderType, OrderStatus.SO_WITH_LINEHAUL, OrderStatus.EO_WITH_LINEHAUL);
				break;
			case AuthConstant.SPEEDLINK_STATUS_PICKEDUP:
				orderStatus = getMappingOrderStatus(orderType, OrderStatus.SO_WITH_LINEHAUL, OrderStatus.EO_WITH_LINEHAUL);
				break;
			case AuthConstant.SPEEDLINK_STATUS_CANCELED:
				orderStatus = getMappingOrderStatus(orderType, OrderStatus.SO_DELIVERY_FAIL, OrderStatus.EO_DELIVERY_FAIL);
				break;
			case AuthConstant.SPEEDLINK_STATUS_ON_DELIVERY:
				orderStatus = getMappingOrderStatus(orderType, OrderStatus.SO_WITH_LINEHAUL, OrderStatus.EO_WITH_LINEHAUL);
				break;
			case AuthConstant.SPEEDLINK_STATUS_DELIVERED:
				orderStatus = getMappingOrderStatus(orderType, OrderStatus.SO_DELIVERED, OrderStatus.EO_DELIVERED);
				break;
			default:
				orderStatus = getMappingOrderStatus(orderType, OrderStatus.SO_WITH_LINEHAUL, OrderStatus.EO_WITH_LINEHAUL);
				break;
		}
		return orderStatus;
	}
	
	private OrderStatus getOrderStatusFromGhtk(String status, OrderType orderType) {
		OrderStatus orderStatus = null;
		switch(status) {
			case AuthConstant.DELIVERY_SAVING_STATUS_PROCESSING:
				//orderStatus = getMappingOrderStatus(orderType, OrderStatus.SO_WITH_LINEHAUL, OrderStatus.EO_WITH_LINEHAUL);
				break;
			case AuthConstant.DELIVERY_SAVING_STATUS_ACCEPTED:
				orderStatus = getMappingOrderStatus(orderType, OrderStatus.SO_WITH_LINEHAUL, OrderStatus.EO_WITH_LINEHAUL);
				break;
			case AuthConstant.DELIVERY_SAVING_STATUS_PICKEDUP:
				orderStatus = getMappingOrderStatus(orderType, OrderStatus.SO_WITH_LINEHAUL, OrderStatus.EO_WITH_LINEHAUL);
				break;
			case AuthConstant.DELIVERY_SAVING_STATUS_ON_DELIVERY:
				orderStatus = getMappingOrderStatus(orderType, OrderStatus.SO_WITH_LINEHAUL, OrderStatus.EO_WITH_LINEHAUL);
				break;
			case AuthConstant.DELIVERY_SAVING_STATUS_DELIVERED:
			case AuthConstant.DELIVERY_SAVING_STATUS_DELIVERED_COMPLETED:
				orderStatus = getMappingOrderStatus(orderType, OrderStatus.SO_DELIVERED, OrderStatus.EO_DELIVERED);
				break;
			default:
				orderStatus = getMappingOrderStatus(orderType, OrderStatus.SO_WITH_LINEHAUL, OrderStatus.EO_WITH_LINEHAUL);
				break;
		}
		return orderStatus;
	}
	
	private OrderStatus getMappingOrderStatus(OrderType orderType, OrderStatus soStatus, OrderStatus eoStatus) {
		OrderStatus orderStatus = null;
		if(OrderType.getSOTypes().contains(orderType)) {
			orderStatus = soStatus;
		} else if(OrderType.getEOTypes().contains(orderType)) {
			orderStatus = eoStatus;
		}
		return orderStatus;
	}

	public OrderBooking generateShipmentCode(OrderBooking ord){
		try {
			Location src = ord.getPickupLocation();
			Location des = ord.getDeliveryLocation() != null ? ord.getDeliveryLocation() : ord.getDropOffLocation();
			
			String shipmentCode = districtService.getBagCode(src.getLevel1(), src.getLevel2(),
					des.getLevel1(), des.getLevel2());
			ord.setShipmentCode(shipmentCode);
			ord = orderBookingRepo.save(ord);
		} catch(Exception ex) {
			logger.error("generateShipmentCode:: ex {}", ex.getMessage());
		}
		return ord;
	}
	
	public String getShipmentCode(String orderCode){
		OrderBooking ord = orderBookingRepo.findByOrderCode(orderCode);
		if (ord == null) {
			return "";
		}		
		if (StringUtils.isEmpty(ord.getShipmentCode())) {
			ord = this.generateShipmentCode(ord);
		}
		return ord.getShipmentCode();
	}
	
	public Long addTransaction(String orderCode, Long newTransactionId,
			Long totalFee, Long codAmount) throws OrderException {
		OrderBooking ord = orderBookingRepo.findByOrderCode(orderCode);
		ord.addTransaction(newTransactionId);
        // TODO: Check account statement
		ord = orderBookingRepo.save(ord);
		return newTransactionId;
	}	
	
	public List<OrderStatus> getMatchingStatus(String keyword){
		List<OrderStatus> ret = new ArrayList<OrderStatus>();
		for (OrderStatus os : OrderStatus.values()){
			if (os.name().contains(keyword)){
				ret.add(os);
			}
		}
		return ret;
	}
	
	public List<ParcelWrapper> getParcels(String orderCode) {
		OrderBooking ord = orderBookingRepo.findByOrderCode(orderCode);
		return ord.getParcels().stream()
				.map(p -> new ParcelWrapper(p))
				.collect(Collectors.toList());
	}
	
	public void setParcels(String orderCode, List<ParcelWrapper> parcels) {
		OrderBooking ord = orderBookingRepo.findByOrderCode(orderCode);
		List<Parcel> pl = parcels.stream()
				.map(p -> parcelService.setRealSizeAndWeight(p))
				.collect(Collectors.toList());
		ord.setParcels(pl);
		orderBookingRepo.save(ord);
	}
	
	public void saveParcel(ParcelWrapper parcel){
		parcelService.setRealSizeAndWeight(parcel);
	}
	
	@Transactional
	public void notifySseEvent(OrderBooking ord, 
			String secureCode, String otp, Hub hub) {
		ExternalOrderBooking exOrd = externalOrderBookingService.findByOrderCode(ord.getOrderCode());
		if (exOrd != null) {
			String serviceId = exOrd.getServiceId();
//			this.notifySseEvent(serviceId, ord, secureCode, otp, hub);
		    // B2CPD-1681: begin
			this.externalPartnerApiService.triggerPartnerApi(serviceId, 
					ord.getOrderCode(), ord.getPartnerWaybill(),
					ord.getOrderStatus(), ord.getParcels(), "", false);
		    // B2CPD-1681: end
		}
	}
	private void notifySseEvent(String serviceId, OrderBooking ord, 
			String secureCode, String otp, Hub hub) {
		String hubCode = null;
		String hubName = null;
		String hubAddress = null;
		if (hub != null) {
			hubCode = hub.getCode();
			hubName = hub.getName();
			hubAddress = hub.getLocation() != null? hub.getLocation().getAddress() : null;
		}		
		restUtil.notifySseEvent(serviceId, ord.getOrderCode(), ord.getOrderStatus(), ord.getPartnerWaybill(), 
				secureCode, otp, hubCode, hubName, hubAddress);
	}
	
	public String addSignature(String orderCode, String signature) {
		String ordCode = stampService.retrieveOrderCode(orderCode);
		OrderBooking ord = orderBookingRepo.findByOrderCode(ordCode);
		if (ord == null) {
			return AuthConstant.ERR_ORDER_NOT_FOUND;
		}
		this.addSignature(ord, signature);
		return null;
	}
	
	public OrderBooking addSignature(OrderBooking ord, String signature) {
		if (!StringUtils.isEmpty(signature)) {
			ord.addSignatureImage(signature);
			return orderBookingRepo.save(ord);
		}
		return ord;
	}
	
	public List<OrderBooking> findByOrderStatusAndCreatedBy(List<OrderStatus> statusList, 
			List<String> createdByList) {
		return orderBookingRepo.findByOrderStatusAndCreatedBy(statusList, createdByList);
	}
	
	@Transactional
	public void overdueParcel(String orderCode) {
		OrderBooking ord = orderBookingRepo.findByOrderCode(orderCode);
		OrderStatus newStatus = null;
		switch (ord.getOrderStatus()) {
		case FO_AT_HUB_FOR_COLLECTION:
			newStatus = OrderStatus.FO_DELIVERY_FAIL;
			break;
		case SO_AT_HUB_WAITING_FOR_COLLECT:
			newStatus = OrderStatus.SO_DELIVERY_FAIL;
			break;
		case EO_AT_HUB_WAITING_FOR_COLLECT:
			newStatus = OrderStatus.EO_DELIVERY_FAIL;
			break;
		case BOX_BOOKING_AT_HUB_FOR_COLLECTION:
			newStatus = OrderStatus.BOX_BOOKING_DELIVERY_FAIL;
			break;
		default:
			break;
		}
		if (newStatus != null) {
			ord.setOrderStatus(newStatus);
			ord = orderBookingRepo.save(ord);
			externalOrderBookingService.notifySseEvent(ord, true);
		}
	}
	public List<OrderBooking> waitingForCollect(List<String> createdByList) {
		logger.info("waitingForCollect: #statuses {} - #createdBy {} - first item {}",
				this.atHubForCollectionStatuses, createdByList, createdByList);
		return orderBookingRepo.findByOrderStatusAndCreatedBy(
				this.atHubForCollectionStatuses, createdByList);
	}
	
	public List<OrderBooking> waitingForDropOff(List<OrderType> orderTypeList, List<String> createdByList) {
		List<OrderStatus> submittedStatuses = Arrays.asList(OrderStatus.BOX_BOOKING_SUBMITTED);
		logger.info("waitingForDropOff: #statuses {} - #createdBy {} - first item {}",
				submittedStatuses, createdByList, createdByList);
		return orderBookingRepo.findByOrderTypeAndOrderStatusAndCreatedBy(orderTypeList,
				submittedStatuses, createdByList);
	}
	
	public List<OrderBooking> waitingForPickup(List<OrderType> orderTypeList, List<String> createdByList) {
		List<OrderStatus> atHubStatuses = Arrays.asList(OrderStatus.BOX_BOOKING_AT_HUB_FOR_COLLECTION);
		logger.info("waitingForPickup: #statuses {} - #createdBy {} - first item {}",
				atHubStatuses, createdByList, createdByList);
		return orderBookingRepo.findByOrderTypeAndOrderStatusAndCreatedBy(orderTypeList,
				atHubStatuses, createdByList);
	}
	
	public OrderBooking findWaybillNo(String serviceId, String waybillNo) {
		return orderBookingRepo.findByWaybillAndCreatedBy(waybillNo, serviceId);
	}
	
	public boolean atHubForCollection(OrderStatus orderStatus) {
		return this.atHubForCollectionStatuses.contains(orderStatus);
	}
	
	public OrderBooking findUniqueOrderByWaybillNumber(String waybillNo) {
		OrderBooking order = null;
		String orderCode = null;
		List<OrderBooking> orders = orderBookingRepo.findByWaybillNumber(waybillNo);
		if(orders != null && orders.size() == 1) {
			order = orders.get(0);
			orderCode = order.getOrderCode();
		}
		logger.info("findUniqueOrderByWaybillNumber: waybillNo {} - orderCode {}", waybillNo, orderCode);
		return order;
	}
	
	public boolean partnerMutualCheck(String orderCode) {
		boolean result = false;
		OrderBooking ord = this.orderBookingRepo.findByOrderCode(orderCode);
		if (ord != null) {
			ord.setNote("mutual checked - " + new Date());
			ord = orderBookingRepo.save(ord);
			result = true;
		}
		logger.info("partnerMutualCheck: orderCode {} - result {}", orderCode, result);
		return result;
	}
	
	public boolean changeHub(String orderCode, String newHubCode) throws OrderException {
		logger.info("changeHub:: orderCode {} - newHubCode {}", orderCode, newHubCode);
		boolean result = false;
		OrderBooking ord = this.orderBookingRepo.findByOrderCode(orderCode);
		if(ord == null) {
			logger.warn("changeHub:: not found order - orderCode {}", orderCode);
			throw new OrderException(AuthConstant.ERR_ORDER_NOT_FOUND);
		}
		OrderStatus orderStatus = ord.getOrderStatus();
		if(orderStatus != OrderStatus.BOX_BOOKING_SUBMITTED) {
			logger.warn("changeHub:: invalid orderStatus - orderStatus {} - expected {}", 
					orderStatus, OrderStatus.BOX_BOOKING_SUBMITTED);
			throw new OrderException(AuthConstant.ERR_ORDER_INVALID_STATUS);
		}
		
		String oldHubCode = ord.getDropOffHubCode();
		Hub oldHub = this.hubService.findByHubCode(oldHubCode);
		Hub newHub = this.hubService.findByHubCode(newHubCode);
		
		if(oldHub == null || newHub == null) {
			logger.warn("changeHub:: not found hub - oldHubCode {} - newHubCode {}", 
					oldHubCode, newHubCode);
			throw new OrderException(AuthConstant.ERR_HUB_NOTFOUND);
		}
		
		HubType oldHubType = oldHub.getHubType();
		HubType newHubType = newHub.getHubType();
		if(oldHubType != newHubType) {
			logger.warn("changeHub:: invalid hubType - oldHubType {} - newHubType {}", 
					oldHubType, newHubType);
			throw new OrderException(AuthConstant.ERR_HUB_NOTFOUND);
		}
		
		ord.setPickupHubCode(newHubCode);
		ord.setDropOffHubCode(newHubCode);
		
		orderBookingRepo.save(ord);
		result = true;
		
		return result;
	}
	
	public boolean changeBox(String hubCode, String orderCode, BoxSize newBoxSize) throws OrderException, BoxException {
		logger.info("changeBox:: hubCode {} - orderCode {} - newBoxSize {}", hubCode, orderCode, newBoxSize);
		boolean result = false;
		OrderBooking ord = this.orderBookingRepo.findByOrderCode(orderCode);
		if(ord == null) {
			logger.warn("changeBox:: not found order - orderCode {}", orderCode);
			throw new OrderException(AuthConstant.ERR_ORDER_NOT_FOUND);
		}
		OrderStatus orderStatus = ord.getOrderStatus();
		if(orderStatus != OrderStatus.BOX_BOOKING_AT_HUB_FOR_COLLECTION) {
			logger.warn("changeBox:: invalid orderStatus - orderStatus {} - expected {}", 
					orderStatus, OrderStatus.BOX_BOOKING_AT_HUB_FOR_COLLECTION);
			throw new OrderException(AuthConstant.ERR_ORDER_INVALID_STATUS);
		}
		
		Long orderId = ord.getId();
		List<BoxToken> tokenList = boxTokenRepo.getActiveBoxTokenByOrderIdAndType(
				orderId, BoxActionType.PICKUP);
		if(tokenList == null || tokenList.size() != 1) {
			logger.warn("changeBox:: not found boxToken - orderId {}", orderId);
			throw new OrderException(AuthConstant.ERR_ORDER_NOT_FOUND);
		}
		
		BoxToken boxToken = tokenList.get(0);
		Box oldBox = boxToken.getBox();
		
		Box newBox = hubService.getRandomBox(hubCode, newBoxSize, false);
		newBox = BoxUtil.reserveSubBoxForOrder(newBox, ParcelDimension.LARGE_SIZED, orderCode);
		if (newBox == null) {
			logger.info("changeBox:: Not found any available box of hub {} that matching size {}", hubCode, newBoxSize);
			throw new BoxException(AuthConstant.ERR_NO_BOX_AVAILABLE);
		}
		newBox.setBoxGoodsStatus(oldBox.getBoxGoodsStatus());
		newBox = boxRepo.save(newBox);
		
		// remove current box
		this.boxService.removeBoxById(orderCode, oldBox.getId());
		
		// associate new box
		boxToken.setBox(newBox);
		boxToken.setActive(true);
		this.boxTokenRepo.save(boxToken);
		
		result = true;
		return result;
	}
	
	public boolean skipPayment(String orderCode) throws OrderException {
		logger.info("skipPayment:: orderCode {}", orderCode);
		boolean result = false;
		ExternalOrderBooking externalOrderBooking = externalOrderBookingService.findByOrderCode(orderCode);
		if(externalOrderBooking == null) {
			logger.warn("skipPayment:: not found external order - orderCode {}", orderCode);
			throw new OrderException(AuthConstant.ERR_ORDER_NOT_FOUND);
		}
		externalOrderBooking.setSkipPayment(true);
		this.externalOrderBookingRepo.save(externalOrderBooking);
		result = true;
		return result;
	}
	
	public List<String> autoChangeHub(String[] orderCodes, String[] hubCodes) {
		logger.info("autoChangeHub:: orderCodes {} - hubCodes {}", orderCodes, hubCodes);
		List<String> result = new ArrayList<>();
		for(String orderCode : orderCodes) {
			try {
				OrderBooking ord = this.orderBookingRepo.findByOrderCode(orderCode);
				if(ord == null) {
					logger.warn("autoChangeHub:: not found order - orderCode {}", orderCode);
					continue;
				}
				OrderStatus orderStatus = ord.getOrderStatus();
				if(orderStatus != OrderStatus.BOX_BOOKING_SUBMITTED) {
					logger.warn("autoChangeHub:: invalid orderStatus - orderStatus {} - expected {}", 
							orderStatus, OrderStatus.BOX_BOOKING_SUBMITTED);
					continue;
				}
				
				ParcelDimension parcelSize = ord.getParcelSize();
				BoxSize boxSize = BoxSize.retrieveBoxSize(parcelSize);
				String pickupHubCode = ord.getPickupHubCode();
				String dropoffHubCode = ord.getDropOffHubCode();
				
				if(boxSize != null) {
					for(String hubCode : hubCodes) {
						if(!pickupHubCode.equals(hubCode) && !dropoffHubCode.equals(hubCode)) {
							logger.info("autoChangeHub:: trying to find hub {} for order {} boxSize {}", hubCode, orderCode, boxSize);
							Box newBox = hubService.getRandomBox(hubCode, boxSize, false);
							if(newBox != null) {
								boolean changeHub = this.changeHub(orderCode, hubCode);
								logger.info("autoFindHub:: change hub orderCode {} - hubCode {} - changeHub {}", 
										orderCode, hubCode, changeHub);
								if(changeHub) {
									result.add(orderCode);
								}
								break;
							} else {
								logger.info("autoChangeHub:: box not found ", hubCode, orderCode, boxSize);
							}
						}
					}
				}
			} catch(Exception ex) {
				logger.warn("autoChangeHub:: " + ex.getMessage());
			}
		}
		return result;
	}
	
	public void triggerPartnerApi(String partnerWaybill) {
		
	}
	
	// debug order detail begin
	@Autowired
	private OrderTrackingService orderTrackingService;
	
	public Map<String, Object> debugOrderDetail(String orderCode, String qrGeneratorUrl, String pickupPrefix, String manualOpenBoxPrefix, String offlinePrefix) {
		logger.info("debugOrderDetail:: ordercode {} - qrGeneratorUrl {} - pickupPrefix {} - manualOpenBoxPrefix {} - offlinePrefix {}",
				orderCode, qrGeneratorUrl, pickupPrefix, manualOpenBoxPrefix, offlinePrefix);
		
		if(StringUtils.isEmpty(qrGeneratorUrl)) {
			qrGeneratorUrl = "https://api.qrserver.com/v1/create-qr-code/?size=200x200&data=";
		}
		
		if(StringUtils.isEmpty(pickupPrefix)) {
			pickupPrefix = "3W6q0HCB";
		}
		
		if(StringUtils.isEmpty(manualOpenBoxPrefix)) {
			manualOpenBoxPrefix = "OrX4eKlbP";
		}
		
		if(StringUtils.isEmpty(offlinePrefix)) {
			offlinePrefix = "246357CN";
		}
		
		Map<String, Object> ret = new HashMap<>();
		ret.put("qrGenerator", qrGeneratorUrl);
		ret.put("pickupPrefix", pickupPrefix);
		ret.put("manualOpenBoxPrefix", manualOpenBoxPrefix);
		ret.put("offlinePrefix", offlinePrefix);
		
		Map<String, Object> orderWrapper = new HashMap<>();
		Map<String, String> consigneeWrapper = new HashMap<>();
		List<Map<String, Object>> boxTokenWrapper = new ArrayList<>();
		Map<String, Object> offlineWrapper = new HashMap<>();
		
		Map<String, Object> hubWrapper = new HashMap<>();
		
		ret.put("order", orderWrapper);
		ret.put("hub", hubWrapper);
		ret.put("consignee", consigneeWrapper);
		ret.put("boxToken", boxTokenWrapper);
		ret.put("offline", offlineWrapper);
		
		OrderBooking orderBooking = this.orderBookingRepo.findByOrderCode(orderCode);
		if(orderBooking == null) {
			List<OrderBooking> ordersByWaybill = this.orderBookingRepo.findByWaybillNumber(orderCode);
			orderBooking = ordersByWaybill.get(0);
		}
		
		// order info
		orderCode = orderBooking.getOrderCode();
		
		orderWrapper.put("orderCode", orderCode);
		orderWrapper.put("waybill", orderBooking.getPartnerWaybill());
		orderWrapper.put("createdBy", orderBooking.getCreatedBy());
		orderWrapper.put("created", orderBooking.getCreated());
		orderWrapper.put("updated", orderBooking.getUpdated());
		orderWrapper.put("orderType", orderBooking.getOrderType());
		orderWrapper.put("orderStatus", orderBooking.getOrderStatus());
		orderWrapper.put("signatures", orderBooking.getSignatureImages());
		orderWrapper.put("transactions", orderBooking.getTransactionList());
		orderWrapper.put("cod", orderBooking.getCodAmount());
		
		// public key
		String publicKey = secretKeyService.getPublicKey(orderCode);
		offlineWrapper.put("publicKey", publicKey);
		offlineWrapper.put("qr", qrGeneratorUrl+offlinePrefix+publicKey);
		
		// hub info
		String hubCode = orderBooking.getDropOffHubCode();
		Hub hub = this.hubService.findByHubCode(hubCode);
		if(hub != null) {
			hubWrapper.put("code", hub.getCode());
			hubWrapper.put("name", hub.getPlaceName());
			hubWrapper.put("active", hub.getActive());
			hubWrapper.put("lockerAction", hub.getLockerAction());
			hubWrapper.put("dcdzStatus", hub.getDcdzStatus());
			hubWrapper.put("liveUpdated", hub.getLiveUpdated());
			hubWrapper.put("appVersion", hub.getAppVersion());
			hubWrapper.put("resourceVersion", hub.getResourceVersion());
			hubWrapper.put("hubRegion", hub.getHubRegion());
		}
		
		// consignee info
		Contact consigneeInfo = orderBooking.getDropOffInfo();
		consigneeWrapper.put("name", consigneeInfo.getName());
		consigneeWrapper.put("phoneNumber", consigneeInfo.getPhoneNumber());
		consigneeWrapper.put("email", consigneeInfo.getEmail());
		
		// box token info
		List<BoxToken> boxTokens = this.boxTokenRepo.getBoxTokenByOrderCode(orderCode);
		if(boxTokens != null && !boxTokens.isEmpty()) {
			for(BoxToken boxToken : boxTokens) {
				Map<String, Object> item = new HashMap<>();
				boxTokenWrapper.add(item);
				
				item.put("token", boxToken.getToken());
				item.put("tokenType", boxToken.getBoxTokenType());
				item.put("createDate", boxToken.getCreateDate());
				item.put("usedDate", boxToken.getUsedDate());
				item.put("usedBy", boxToken.getUsedBy());
				item.put("smsCodeResult", boxToken.getSmsCodeResult());
				item.put("phoneNumber", boxToken.getPhoneNumber());
				item.put("active", boxToken.isActive());
				
				Box box = boxToken.getBox();
				Map<String, Object> boxWrapper = new HashMap<>();
				boxWrapper.put("id", box.getId());
				boxWrapper.put("boxCode", box.getCode());
				boxWrapper.put("boxSize", box.getBoxSize());
				boxWrapper.put("active", box.getActive());
				item.put("box", boxWrapper);
				
				BoxActionType boxTokenType = boxToken.getBoxTokenType();
				if(boxTokenType == BoxActionType.PICKUP) {
					String phoneNumber = boxToken.getPhoneNumber();
					String last4PhoneNumber = phoneNumber.substring(phoneNumber.length()-4, phoneNumber.length());
					item.put("qr", qrGeneratorUrl+pickupPrefix+last4PhoneNumber+"-"+boxToken.getToken());
				} else if(boxTokenType == BoxActionType.MANUAL_OPENBOX) {
					item.put("qr", qrGeneratorUrl+manualOpenBoxPrefix+boxToken.getToken());
				}
			}
		}
		
		List<OrderTracking> orderTrackings = orderTrackingService.findByOrderCode(orderCode, false);
		ret.put("orderTrackings", orderTrackings);
		return ret;
	}
	// debug order detail end
	
	
	public List<ExternalOrderPartialWrapper> filterDropOffPartials(String createdBy, 
			Date fromDate, Date toDate,
			List<String> orderCodes, List<String> waybills, 
			List<OrderType> orderTypes, List<OrderStatus> statuses,
			String keyword, String orderBy,
			int page, int size) {
		final CriteriaBuilder cb = em.getCriteriaBuilder();
		final CriteriaQuery<ExternalOrderPartial> query = cb.createQuery(ExternalOrderPartial.class);
		final Root<ExternalOrderPartial> root = query.from(ExternalOrderPartial.class);
		
		List<Predicate> conditions = new ArrayList<Predicate>();
		if (!StringUtils.isEmpty(createdBy)) {
			conditions.add(cb.equal(root.get("serviceId"), createdBy));
		}	
		if (fromDate != null) {
			conditions.add(cb.greaterThanOrEqualTo(root.<Date> get("created"),
					DateUtil.beginOfDay(fromDate)));
		}
		if (toDate != null) {
			conditions.add(cb.lessThanOrEqualTo(root.<Date> get("created"),
					DateUtil.endOfDay(toDate)));
		}
//		if ((orderCodes != null) && (orderCodes.size() > 0)) {
//			conditions.add(root.get("orderCode").in(orderCodes));
//		}
		
		if ((waybills != null) && (waybills.size() > 0)) {
			conditions.add(root.get("waybill").in(waybills));
		}
		
		if ((orderTypes != null) && (orderTypes.size() > 0)) {
			conditions.add(root.get("orderType").in(orderTypes));
		}
		if ((statuses != null) && (statuses.size() > 0)) {
			conditions.add(root.get("orderStatus").in(statuses));
		}	
		
//		if (!StringUtils.isEmpty(keyword)) {
//			keyword = "%" + keyword.trim() + "%";			
//			conditions.add(cb.or(cb.like(root.get("orderCode"), keyword),
//					             cb.like(root.get("partnerWaybill"), keyword),
//					             cb.like(root.get("dropOffHubCode"), keyword)));
//		}
		
		query.select(root).distinct(true)
			.where(cb.and(conditions.toArray(new Predicate[0]))).orderBy(
				cb.desc(root.get(orderBy)));

		List<ExternalOrderPartial> partials = em.createQuery(query)
					.setFirstResult((page) * size).setMaxResults(size)
					.getResultList();
		
		List<ExternalOrderPartialWrapper> ret = new ArrayList<>();
		for(ExternalOrderPartial partial : partials) {
			ExternalOrderPartialWrapper partialWrapper = new ExternalOrderPartialWrapper(partial);
			
			ExternalOrderWrapper externalOrderWrapper = null;
			ExternalOrderBooking externalOrderBooking = partial.getExternalOrderBooking();
			if(externalOrderBooking != null) {
				OrderBooking orderBooking = externalOrderBooking.getOrderBooking();
				if(orderBooking != null) {
					externalOrderWrapper = new ExternalOrderWrapper();
					externalOrderWrapper.setOrderCode(orderBooking.getOrderCode());
					externalOrderWrapper.setOrderStatus(orderBooking.getOrderStatus());
					externalOrderWrapper.setUpdated(orderBooking.getUpdated());
					externalOrderWrapper.setPaymentType(externalOrderBooking.getPaymentType());
					externalOrderWrapper.setTransactionId(externalOrderBooking.getTransactionId());
					if(orderBooking.getOrderCode()!= null) {
						OrderTracking orderTracking = orderTrackingRepo.findOrderSender(orderBooking.getOrderCode(),OrderStatus.BOX_BOOKING_AT_HUB_FOR_COLLECTION);
						if(orderTracking !=null) {
							try {
								Account account = accountService.findAccountByUsername(orderTracking.getActedBy());
								externalOrderWrapper.setShipper(account.getFullName());
								externalOrderWrapper.setPhoneNumber(account.getPhoneNumber());
							} catch (UsernameNotFoundException e) {
								// .do nothing
							}
						}
					}
				} else {
					logger.warn("not found order booking");
				}
			} else {
				logger.warn("not found external order booking");
			}
			partialWrapper.setExternalOrderWrapper(externalOrderWrapper);
			ret.add(partialWrapper);
		}
		
		return ret;
	}
	
	public List<ExternalOrderPartialWrapper> reportDropOffPartials(String createdBy, 
			Date fromDate, Date toDate,
			List<String> orderCodes, List<String> waybills, 
			List<OrderType> orderTypes, List<OrderStatus> statuses, List<String> hubCodes,
			String keyword, String orderBy,
			int page, int size) {
		logger.info("reportDropOffPartials:: createdBy {}  - fromDate {} - toDate {} - orderTypes {} - orderStatuses {} - orderBy {} - page {} - size {}",
				createdBy, fromDate, toDate, orderTypes, statuses, orderBy, page, size);
		final CriteriaBuilder cb = em.getCriteriaBuilder();
		final CriteriaQuery<ExternalOrderPartial> query = cb.createQuery(ExternalOrderPartial.class);
		final Root<ExternalOrderPartial> root = query.from(ExternalOrderPartial.class);
		
		List<Predicate> conditions = new ArrayList<Predicate>();
		if (!StringUtils.isEmpty(createdBy)) {
			conditions.add(cb.equal(root.get("serviceId"), createdBy));
		}	
		if (fromDate != null) {
			conditions.add(cb.greaterThanOrEqualTo(root.<Date> get("updated"),
					DateUtil.beginOfDay(fromDate)));
		}
		if (toDate != null) {
			conditions.add(cb.lessThanOrEqualTo(root.<Date> get("updated"),
					DateUtil.endOfDay(toDate)));
		}
//		if ((orderCodes != null) && (orderCodes.size() > 0)) {
//			conditions.add(root.get("orderCode").in(orderCodes));
//		}
		
		if ((waybills != null) && (waybills.size() > 0)) {
			conditions.add(root.get("waybill").in(waybills));
		}
		
		if ((hubCodes != null) && (hubCodes.size() > 0)) {
			conditions.add(root.get("hubCode").in(hubCodes));
		}
		
		if ((orderTypes != null) && (orderTypes.size() > 0)) {
			conditions.add(root.get("orderType").in(orderTypes));
		}
		if ((statuses != null) && (statuses.size() > 0)) {
			conditions.add(root.get("orderStatus").in(statuses));
		}	
		
//		if (!StringUtils.isEmpty(keyword)) {
//			keyword = "%" + keyword.trim() + "%";			
//			conditions.add(cb.or(cb.like(root.get("orderCode"), keyword),
//					             cb.like(root.get("partnerWaybill"), keyword),
//					             cb.like(root.get("dropOffHubCode"), keyword)));
//		}
		
		query.select(root).distinct(true)
			.where(cb.and(conditions.toArray(new Predicate[0]))).orderBy(
				cb.desc(root.get(orderBy)));

		List<ExternalOrderPartial> partials = em.createQuery(query)
					.setFirstResult((page) * size).setMaxResults(size)
					.getResultList();
		
		List<ExternalOrderPartialWrapper> ret = new ArrayList<>();
		for(ExternalOrderPartial partial : partials) {
			String waybill = partial.getWaybill();
			try {
				ExternalOrderPartialWrapper partialWrapper = new ExternalOrderPartialWrapper(partial);
				Hub hub = this.hubService.findByHubCode(partial.getHubCode());
				if(hub != null) {
					partialWrapper.setPlaceName(hub.getPlaceName());
				}
				ExternalOrderWrapper externalOrderWrapper = null;
				ExternalOrderBooking externalOrderBooking = partial.getExternalOrderBooking();
				if(externalOrderBooking != null) {
					OrderBooking orderBooking = externalOrderBooking.getOrderBooking();
					if(orderBooking != null) {
						externalOrderWrapper = new ExternalOrderWrapper();
						externalOrderWrapper.setOrderCode(orderBooking.getOrderCode());
						externalOrderWrapper.setOrderStatus(orderBooking.getOrderStatus());
						externalOrderWrapper.setUpdated(orderBooking.getUpdated());
						externalOrderWrapper.setPaymentType(externalOrderBooking.getPaymentType());
						List<Long> transactionList = orderBooking.getTransactionList();
						if(transactionList != null && !transactionList.isEmpty()) {
//						externalOrderWrapper.setTransactionId(externalOrderBooking.getTransactionId());
							externalOrderWrapper.setTransactionId(transactionList.get(0));
						}
					} else {
						logger.warn("not found order booking {}", waybill);
					}
				} else {
					logger.warn("not found external order booking {}", waybill);
				}
				partialWrapper.setExternalOrderWrapper(externalOrderWrapper);
				ret.add(partialWrapper);
			} catch(Exception ex) {
				logger.error("reportDropOffPartials:: waybill {} - error {}", waybill, ex.getMessage());
			}
		}
		
		// calculate payment fee begin
		if(ret != null) {
			ExternalPaymentRule momoPaymentRule = this.ExternalPaymentRuleRepo.findPaymentRuleByServiceId(createdBy,
					"MOMO", "WALLET", "report");
			ExternalPaymentRule vnpayQrPaymentRule = this.ExternalPaymentRuleRepo.findPaymentRuleByServiceId(createdBy,
					"VNPAY", "QR", "report");
			ExternalPaymentRule vnpayGatewayPaymentRule = this.ExternalPaymentRuleRepo
					.findPaymentRuleByServiceId(createdBy, "VNPAY", "VNPAY_GATEWAY", "report");
			
//			ExternalPaymentRuleWrapper momoPaymentRule = this.createMoMoPaymentRule();
//			ExternalPaymentRuleWrapper vnpayQrPaymentRule = this.createVNPayQRPaymentRule();
//			ExternalPaymentRuleWrapper vnpayGatewayPaymentRule = this.createVNPayGatewayPaymentRule();
			
			for(ExternalOrderPartialWrapper ord : ret) {
				ExternalOrderWrapper externalOrderWrapper = ord.getExternalOrderWrapper();
				if(externalOrderWrapper != null) {
					String orderCode = externalOrderWrapper.getOrderCode();
					List<OrderTracking> trackings = this.trackingService.findByOrderCode(orderCode, false);
					externalOrderWrapper.setTrackings(trackings);
					
					Long transactionId = externalOrderWrapper.getTransactionId();
					if(transactionId != null) {
						ExternalPaymentDetailWrapper externalPaymentDetailWrapper = restUtil
								.getPaymentDetailNew(transactionId);
						if(externalPaymentDetailWrapper != null) {
							String totalAmount = externalPaymentDetailWrapper.getAmount();
							String bankCode = externalPaymentDetailWrapper.getBankCode();
							String paymentProvider = externalPaymentDetailWrapper.getPaymentProvider();
							String paymentMethod = externalPaymentDetailWrapper.getOrderMethod();
							ord.setTotalAmount(totalAmount);
							ord.setBankCode(bankCode);
							ord.setPaymentProvider(paymentProvider);
							ord.setPaymentMethod(paymentMethod);
							
							this.calculatePayment(momoPaymentRule, vnpayQrPaymentRule, vnpayGatewayPaymentRule, ord);
						}
					}
				} else {
					logger.warn("reportDropOffPartials:: not found orderwrapper:: waybill {}", ord.getWaybill());
				}
			}
		}
		// calculate payment fee end
		return ret;
	}
	
	public List<OrderExportWrapper> reportLocationOrder( 
		List<String> orderCodes,
		Date fromDate, Date toDate,List<String> hubCodes,
		int page, int size) {
		final CriteriaBuilder cb = em.getCriteriaBuilder();
		final CriteriaQuery<OrderBooking> query = cb
				.createQuery(OrderBooking.class);
		final Root<OrderBooking> root = query.from(OrderBooking.class);
		final Join<OrderBooking, Contact> pickupInfo = root.join("pickupInfo");
		final Join<OrderBooking, Location> pickupLocation = root
				.join("pickupLocation", JoinType.LEFT);
		final Join<OrderBooking, Contact> dropOffInfo = root
				.join("dropOffInfo");
		final Join<OrderBooking, Location> dropOffLocation = root
				.join("dropOffLocation", JoinType.LEFT);

		List<Predicate> conditions = new ArrayList<Predicate>();
		if (fromDate != null) {
			conditions.add(cb.greaterThanOrEqualTo(root.<Date> get("updated"),
					DateUtil.beginOfDay(fromDate)));
		}
		if (toDate != null) {
			conditions.add(cb.lessThanOrEqualTo(root.<Date> get("updated"),
					DateUtil.endOfDay(toDate)));
		}		
		if ((hubCodes != null) && (hubCodes.size() > 0)) {
			conditions.add(root.get("dropOffHubCode").in(hubCodes));
		}
		if ((orderCodes != null) && (orderCodes.size() > 0)) {
			conditions.add(root.get("orderCode").in(orderCodes));
		}
		query.where(cb.and(conditions.toArray(new Predicate[0]))).orderBy(
				cb.desc(root.get("updated")));	
		List<OrderBooking> ordList;
		if (size > 0) {
			ordList = em.createQuery(query)
					.setFirstResult((page) * size).setMaxResults(size)
					.getResultList();
		} else {
			ordList = em.createQuery(query).getResultList();
		} 
		return ordList.stream().map(o -> {			
			if (OrderType.isBookingType(o.getOrderType())) {
				Hub hub = hubRepo.findHubByHubCode(o.getPickupHubCode());
				if(hub != null) {
					return new OrderExportWrapper(o, hub.getCode(), hub.getName(),hub.getPlaceName());
				} else {
					return new OrderExportWrapper(o, "", "","");
				}
			}
			return new OrderExportWrapper(o,"","","");		
		}).collect(Collectors.toList());
	}
	public List<ExternalOrderPartialWrapper> reportOrderInstants(String createdBy, 
			Date fromDate, Date toDate,
			List<String> orderCodes,List<OrderStatus> statuses, List<String> hubCodes,
			String keyword, String orderBy,
			int page, int size) {
		logger.info("reportDropOffInstant:: createdBy {}  - fromDate {} - toDate {} - orderTypes {} - orderStatuses {} - orderBy {} - page {} - size {}",
				createdBy, fromDate, toDate, statuses, orderBy, page, size);
		final CriteriaBuilder cb = em.getCriteriaBuilder();
		final CriteriaQuery<OrderBooking> query = cb.createQuery(OrderBooking.class);
		final Root<OrderBooking> root = query.from(OrderBooking.class);
		
		List<Predicate> conditions = new ArrayList<Predicate>();
		conditions.add(cb.equal(root.get("orderType"), OrderType.INSTANT_ORDER_BOX_BOOKING));
		if (!StringUtils.isEmpty(createdBy)) {
			conditions.add(cb.equal(root.get("createdBy"), createdBy));
		}	
		if (fromDate != null) {
			conditions.add(cb.greaterThanOrEqualTo(root.<Date> get("updated"),
					DateUtil.beginOfDay(fromDate)));
		}
		if (toDate != null) {
			conditions.add(cb.lessThanOrEqualTo(root.<Date> get("updated"),
					DateUtil.endOfDay(toDate)));
		}
		if ((orderCodes != null) && (orderCodes.size() > 0)) {
			conditions.add(root.get("orderCode").in(orderCodes));
		}
		
		if ((hubCodes != null) && (hubCodes.size() > 0)) {
			conditions.add(root.get("hubCode").in(hubCodes));
		}
		
		if ((statuses != null) && (statuses.size() > 0)) {
			conditions.add(root.get("orderStatus").in(statuses));
		}	
		query.select(root).distinct(true)
			.where(cb.and(conditions.toArray(new Predicate[0]))).orderBy(
				cb.desc(root.get(orderBy)));

		List<OrderBooking> orderList = em.createQuery(query)
					.setFirstResult((page) * size).setMaxResults(size)
					.getResultList();
		List<ExternalOrderPartialWrapper> ret = new ArrayList<>();
		for(OrderBooking orderBookings : orderList) {
			try {
				ExternalOrderPartialWrapper partialWrapper = new ExternalOrderPartialWrapper();	
				ExternalOrderWrapper externalOrderWrapper = null;
					if(orderBookings != null) {
						externalOrderWrapper = new ExternalOrderWrapper();
						externalOrderWrapper.setOrderCode(orderBookings.getOrderCode());
						externalOrderWrapper.setOrderStatus(orderBookings.getOrderStatus());
						externalOrderWrapper.setUpdated(orderBookings.getUpdated());
						externalOrderWrapper.setCreated(orderBookings.getCreated());
						List<Long> transactionList = orderBookings.getTransactionList();
						if(transactionList != null && !transactionList.isEmpty()) {
							externalOrderWrapper.setTransactionId(transactionList.get(0));
						}
					} else {
						logger.warn("not found order booking");
					}
				partialWrapper.setCodAmount(orderBookings.getCodAmount());
				partialWrapper.setOrderStatus(orderBookings.getOrderStatus());
				partialWrapper.setHubCode(orderBookings.getDropOffHubCode());
				partialWrapper.setOrderType(orderBookings.getOrderType());
				partialWrapper.setServiceId(orderBookings.getCreatedBy());
				partialWrapper.setExternalOrderWrapper(externalOrderWrapper);
				partialWrapper.setOverdueFee(orderBookings.getOverdueFee());
				ret.add(partialWrapper);
			} catch(Exception ex) {
				logger.error("reportDropOffInstant:: error {}", ex.getMessage());
			}
		}
		// calculate payment fee begin
		if(ret != null) {
			for(ExternalOrderPartialWrapper ord : ret) {
				ExternalOrderWrapper externalOrderWrapper = ord.getExternalOrderWrapper();
				if(externalOrderWrapper != null) {
					String orderCode = externalOrderWrapper.getOrderCode();
					List<OrderTracking> trackings = this.trackingService.findByOrderCode(orderCode, false);
					externalOrderWrapper.setTrackings(trackings);
					Long transactionId = externalOrderWrapper.getTransactionId();
					if(transactionId != null) {
						ExternalPaymentDetailWrapper externalPaymentDetailWrapper = restUtil
								.getPaymentDetailNew(transactionId);
						if(externalPaymentDetailWrapper != null) {
							String totalAmount = externalPaymentDetailWrapper.getAmount();
							String bankCode = externalPaymentDetailWrapper.getBankCode();
							String paymentProvider = externalPaymentDetailWrapper.getPaymentProvider();
							String paymentMethod = externalPaymentDetailWrapper.getOrderMethod();
							ord.setTotalAmount(totalAmount);
							ord.setBankCode(bankCode);
							ord.setPaymentProvider(paymentProvider);
							ord.setPaymentMethod(paymentMethod);
						}
					}
				} else {
					logger.warn("reportDropOffInstant:: not found orderwrapper::{}");
				}
			}
		}
		// calculate payment fee end
		return ret;
	}
	
	private void calculatePayment(
			ExternalPaymentRule momoPaymentRule,
			ExternalPaymentRule vnpayQrPaymentRule, 
			ExternalPaymentRule vnpayGatewayPaymentRule,
			ExternalOrderPartialWrapper order) {
		try {
			ExternalOrderPartialPaymentWrapper ret = new ExternalOrderPartialPaymentWrapper();
			String paymentProvider = order.getPaymentProvider();
			if("MOMO".equals(paymentProvider) && momoPaymentRule != null) {
				ret.setIlogicPerCharge(momoPaymentRule.getIlogicPerCharge());
				ret.setIlogicBaseFeeCharge(momoPaymentRule.getIlogicBaseFeeCharge());
				
				ret.setPaymentGatewayPerCharge(momoPaymentRule.getLocalCardPerCharge());
				ret.setPaymentGatewayBaseFeeCharge(momoPaymentRule.getLocalCardBaseFeeCharge());
			} else if("VNPAY".equals(paymentProvider)) {
				String paymentMethod = order.getPaymentMethod();
				String bankCode = order.getBankCode();
				
				ExternalPaymentRule paymentRuleTemp = null;
				if("QR".equals(paymentMethod) && vnpayQrPaymentRule != null) {
					paymentRuleTemp = vnpayQrPaymentRule;
				} else if("VNPAY_GATEWAY".equals(paymentMethod) && vnpayGatewayPaymentRule != null) {
					paymentRuleTemp = vnpayGatewayPaymentRule;
				}
				
				if(paymentRuleTemp != null) {
					ret.setIlogicPerCharge(paymentRuleTemp.getIlogicPerCharge());
					ret.setIlogicBaseFeeCharge(paymentRuleTemp.getIlogicBaseFeeCharge());
					
					if(paymentRuleTemp.getInternationalCards().contains(bankCode)) {
						ret.setPaymentGatewayPerCharge(paymentRuleTemp.getiCardPerCharge());
						ret.setPaymentGatewayBaseFeeCharge(paymentRuleTemp.getiCardBaseFeeCharge());
					} else {
						ret.setPaymentGatewayPerCharge(paymentRuleTemp.getLocalCardPerCharge());
						ret.setPaymentGatewayBaseFeeCharge(paymentRuleTemp.getLocalCardBaseFeeCharge());
					}
				}
			}
			order.setPaymentReport(ret);
		} catch(Exception ex) {
			
		}
	}
	
	public static void main(String[] args) {
		System.out.println(new Gson().toJson(createMoMoPaymentRule()));
		System.out.println(new Gson().toJson(createVNPayQRPaymentRule()));
		System.out.println(new Gson().toJson(createVNPayGatewayPaymentRule()));
		
	}
	
	private static ExternalPaymentRuleWrapper createMoMoPaymentRule() {
		ExternalPaymentRuleWrapper ret = new ExternalPaymentRuleWrapper();
		ret.setIlogicPerCharge(1d);
		ret.setIlogicBaseFeeCharge(1500d);
		
		ret.setPaymentProvider("MOMO");
		ret.setPaymentMethod("WALLET");
		
		ret.setLocalCardPerCharge(2d);
		return ret;
	}
	
	//	QR
	private static ExternalPaymentRuleWrapper createVNPayQRPaymentRule() {
		ExternalPaymentRuleWrapper ret = new ExternalPaymentRuleWrapper();
		ret.setPaymentProvider("VNPAY");
		ret.setPaymentMethod("QR");
		
		ret.setIlogicPerCharge(1d);
		ret.setIlogicBaseFeeCharge(1000d);
		
		ret.setLocalCardPerCharge(0.88d);
		
		ret.setInternationalCards(Arrays.asList("VISA", "MASTERCARD", "JCB", "AMEX", "UPI"));
		
		ret.setiCardPerCharge(2.2d);
		return ret;
	}
	
	//	VNPAY_GATEWAY
	private static ExternalPaymentRuleWrapper createVNPayGatewayPaymentRule() {
		ExternalPaymentRuleWrapper ret = new ExternalPaymentRuleWrapper();
		ret.setPaymentProvider("VNPAY");
		ret.setPaymentMethod("VNPAY_GATEWAY");
		
		ret.setIlogicPerCharge(0.5d);
		ret.setIlogicBaseFeeCharge(500d);
		
		ret.setLocalCardPerCharge(1.1d);
		ret.setLocalCardBaseFeeCharge(1650d);
		
		ret.setInternationalCards(Arrays.asList("VISA", "MASTERCARD", "JCB", "AMEX", "UPI"));
		
		ret.setiCardPerCharge(2.4d);
		ret.setiCardBaseFeeCharge(2200d);
		return ret;
	}
}