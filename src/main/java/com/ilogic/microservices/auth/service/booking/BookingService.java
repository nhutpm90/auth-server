package com.ilogic.microservices.auth.service.booking;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import javax.persistence.Query;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.RequestParam;

import com.google.gson.Gson;
import com.ilogic.microservices.auth.model.Account;
import com.ilogic.microservices.auth.model.Box;
import com.ilogic.microservices.auth.model.BoxActionType;
import com.ilogic.microservices.auth.model.BoxSize;
import com.ilogic.microservices.auth.model.BoxToken;
import com.ilogic.microservices.auth.model.ConditionType;
import com.ilogic.microservices.auth.model.Contact;
import com.ilogic.microservices.auth.model.Hub;
import com.ilogic.microservices.auth.model.LocationType;
import com.ilogic.microservices.auth.model.asset.AssetType;
import com.ilogic.microservices.auth.model.audit.ExternalOrderSchedulingCache;
import com.ilogic.microservices.auth.model.external.ExternalApiKey;
import com.ilogic.microservices.auth.model.external.ExternalOrderBooking;
import com.ilogic.microservices.auth.model.external.ExternalOrderPartial;
import com.ilogic.microservices.auth.model.external.ExternalPartnerHubProfile;
import com.ilogic.microservices.auth.model.external.wrapper.ExternalDropOffBoxBookingWrapper;
import com.ilogic.microservices.auth.model.external.wrapper.ExternalDropOffParcelWrapper;
import com.ilogic.microservices.auth.model.external.wrapper.ExternalInstantBoxBookingWrapper;
import com.ilogic.microservices.auth.model.external.wrapper.ExternalOrderSchedulingWrapper;
import com.ilogic.microservices.auth.model.offer.Offer;
import com.ilogic.microservices.auth.model.offer.OfferEntity;
import com.ilogic.microservices.auth.model.operation.OrderReport;
import com.ilogic.microservices.auth.model.order.GoodsCategory;
import com.ilogic.microservices.auth.model.order.OrderBooking;
import com.ilogic.microservices.auth.model.order.Parcel;
import com.ilogic.microservices.auth.model.order.ParcelDimension;
import com.ilogic.microservices.auth.model.org.PartnerAccount;
import com.ilogic.microservices.auth.model.payment.PaymentMethod;
import com.ilogic.microservices.auth.model.payment.PaymentType;
import com.ilogic.microservices.auth.model.pricing.BoxPricingRule;
import com.ilogic.microservices.auth.model.pricing.BoxPricingType;
import com.ilogic.microservices.auth.model.wrapper.BookingDetailWrapper;
import com.ilogic.microservices.auth.model.wrapper.BoxPricingWrapper;
import com.ilogic.microservices.auth.partner.service.ExternalPricingService;
import com.ilogic.microservices.auth.repo.BoxRepo;
import com.ilogic.microservices.auth.repo.BoxTokenRepo;
import com.ilogic.microservices.auth.repo.HubRepo;
import com.ilogic.microservices.auth.repo.ParcelRepo;
import com.ilogic.microservices.auth.repo.externalapikey.ExternalApiKeyRepo;
import com.ilogic.microservices.auth.repo.externalorder.ExternalOrderBookingRepo;
import com.ilogic.microservices.auth.repo.externalorder.ExternalOrderPartialRepo;
import com.ilogic.microservices.auth.repo.externalorder.ExternalOrderSchedulingCacheRepo;
import com.ilogic.microservices.auth.repo.offer.OfferRepo;
import com.ilogic.microservices.auth.repo.operation.OrderReportRepo;
import com.ilogic.microservices.auth.repo.order.OrderBookingRepo;
import com.ilogic.microservices.auth.repo.order.PaymentMethodRepo;
import com.ilogic.microservices.auth.service.AccountService;
import com.ilogic.microservices.auth.service.BoxService;
import com.ilogic.microservices.auth.service.BoxTokenService;
import com.ilogic.microservices.auth.service.ContactService;
import com.ilogic.microservices.auth.service.GoodsService;
import com.ilogic.microservices.auth.service.HubService;
import com.ilogic.microservices.auth.service.KeyService;
import com.ilogic.microservices.auth.service.OrderBookingService;
import com.ilogic.microservices.auth.service.SecretKeyService;
import com.ilogic.microservices.auth.service.SocketService;
import com.ilogic.microservices.auth.service.audit.OrderTrackingService;
import com.ilogic.microservices.auth.service.exception.BoxException;
import com.ilogic.microservices.auth.service.exception.OrderException;
import com.ilogic.microservices.auth.service.externalapikey.ExternalApiKeyService;
import com.ilogic.microservices.auth.service.externalorder.ExternalOrderBookingService;
import com.ilogic.microservices.auth.service.offer.OfferService;
import com.ilogic.microservices.auth.service.operation.OrderReportService;
import com.ilogic.microservices.auth.service.payment.BbExecutionService;
import com.ilogic.microservices.auth.service.pricing.BoxPricingRuleService;
import com.ilogic.microservices.auth.service.pricing.PricingRuleService;
import com.ilogic.microservices.auth.service.revert.RevertPartnerService;
import com.ilogic.microservices.auth.util.AuthConstant;
import com.ilogic.microservices.auth.util.DateUtil;
import com.ilogic.microservices.auth.util.RestUtil;
import com.ilogic.microservices.auth.util.SecurityUtil;
import com.ilogic.microservices.model.order.OrderStatus;
import com.ilogic.microservices.model.order.OrderType;

@Service
public class BookingService {
	// The logger
	private static Logger logger = LoggerFactory.getLogger(BookingService.class);	
	
	@Value("${website.domain}")
	private String websiteDomain;
	
	@Value("${secretKey.length}")
	private int secretKeyLength;
	
	@Value("${boxBooking.freeCharge.minutes}")
	private long freeChargeMinutes;	
	
	@Value("${boxBooking.overtime.minutes}")
	private long maxOvertimeMinutes;		
	
	@Value("${live.minutes}")
	protected int liveMinutes;
	
	@Value("${box.mediumEdge.extra:0}")
	protected long extraMediumEdge;

	@PersistenceContext
	private EntityManager em;
	
	@Autowired
	RevertPartnerService revertService;
	
	@Autowired
	OrderBookingRepo orderBookingRepo;

	@Autowired
	AccountService accouuntService;
	
	@Autowired
	BoxService boxService;
	
	@Autowired
	SocketService socketService;
	
	@Autowired
	ContactService contactService;
	
	@Autowired
	PaymentMethodRepo paymentMethodRepo;
	
	@Autowired
	ParcelRepo parcelRepo;
	
	@Autowired
	ExternalOrderBookingRepo externalOrderBookingRepo;
	
	@Autowired
	GoodsService goodsService;
	
	@Autowired
	KeyService keyService;
	
	@Autowired
	OrderTrackingService trackingService;
	
	@Autowired
	private BbExecutionService paymentService;
	
	@Autowired
	HubRepo hubRepo;
	
	@Autowired
	BoxRepo boxRepo;
	
	@Autowired
	OfferRepo offerRepo;
	
	@Autowired
	HubService hubService;
		
	@Autowired
	BoxPricingRuleService boxPricingService;
	
	@Autowired
	PricingRuleService pricingService;
	
	@Autowired
	SecretKeyService secretKeyService;

	@Autowired
	OfferService offerService;	
	
	@Autowired
	BoxTokenService boxTokenService;

	@Autowired
	RestUtil restUtil;
	
	@Autowired
	OrderBookingService orderBookingService;
	
	@Autowired
	OrderReportService orderReportService;
	
	@Autowired
	ExternalOrderBookingService externalOrderBookingService;
	
	@Autowired
	ExternalApiKeyService apiKeyService;
	
	@Autowired
	ExternalApiKeyRepo externalApiKeyRepo;
	
	@Autowired
	ExternalOrderPartialRepo externalOrderParcelRepo;
	
	@Autowired
	BoxTokenRepo boxTokenRepo;
	
	@Autowired
	ExternalOrderSchedulingCacheRepo externalOrderSchedulingCacheRepo;
	
	@Autowired
	ExternalPricingService externalPricingService;
	
	@Autowired
	Gson gs;
	
	public OrderBooking setContact(OrderBooking order, 
			String name, String phoneNumber, 
			String email, String hubCode,
			boolean isSender) {
		if (order != null) {
			Contact ct = contactService.saveContact(name, phoneNumber, email, hubCode);
			if (isSender) {
				order.setPickupInfo(ct);
			} else {
				order.setDropOffInfo(ct);
			}
		}
		return order;
	}

	private Parcel createParcel(GoodsCategory goodsCat, ParcelDimension parcelSize) {
		Parcel item = new Parcel();
		item.setCategory(goodsCat);
		if (parcelSize != null) {
			item.setSize(parcelSize);
		}
		parcelRepo.save(item);

		return item;
	}
	
	private OrderBooking generateCode(OrderBooking booking) {
		// Order code
		String orderCode = keyService.generateOrderCode(booking);
		logger.info("Generated booking code {}", orderCode);
		booking.setOrderCode(orderCode);
		return booking;
	}
		
	private OrderBooking createBooking(
			String hubCode, 
			String senderName, String senderPhone, String senderHubCode,
			String receiverName, String receiverPhone, String receiverEmail,
			Long hours,
			Long paymentMethodId,
			Long transactionId,
			Long offerId, Long offerTransId, String offerCode, Long discount,
			Long fee, Long vat, Long totalFee, Long codAmount,
			List<String> images) throws OrderException {		
		PaymentMethod mth = this.paymentMethodRepo.findOne(paymentMethodId);
		if (mth == null) {
			logger.warn("Invalid payment method ID {}",paymentMethodId);
			throw new OrderException(AuthConstant.ERR_PAYMENT_INVALID);
		}
		OrderBooking booking = new OrderBooking();
		try {
			booking.setOrderType(OrderType.BOX_BOOKING);
			String username = SecurityUtil.getCurrentUserName();
			booking.setCreatedBy(username);
			// Sender
			booking = this.setContact(booking, senderName, senderPhone, "", senderHubCode, true);
			// Receiver
			booking = this.setContact(booking, receiverName, receiverPhone, receiverEmail, "", false);

			logger.info("BOX_BOOKING - Total fee {} - transactionId {}", 
					totalFee, transactionId);
			if ((transactionId == null) && (totalFee.longValue() == 0)) {
				logger.info("BOX_BOOKING - Generate manual transaction - total fee {}", 
						totalFee);
				transactionId = restUtil.generateManualTransaction();
			}
			// Payment transaction
			booking.setPaymentType(mth.getType());
			if (transactionId != null) {
				booking.addTransaction(transactionId);
			    booking.setPaidBySender(true);
			    booking.setAmountPaidBySender(totalFee);
			}
			if (offerId != null) {			
				booking.setOfferId(offerId);
				booking.setOfferTransId(offerTransId);
				booking.setOfferCode(offerCode);
				booking.setDiscount(discount);
			}
			// Images
			if (images != null) {
				booking.setImages(images);
			}
			booking.setEstimatedHour(hours);
			// Locker - Same location
			Hub hub = hubRepo.findHubByHubCode(hubCode);
			if (hub != null) {
				booking.setRoute(hubCode + "/ " + hub.getName());
			} else {
				booking.setRoute(hubCode);
			}
			booking.setPickupHubCode(hubCode);
			booking.setDropOffHubCode(hubCode);
			// Booking fee
			booking.setShippingFee(fee);
			booking.setVat(vat);
			booking.setTotalFee(totalFee);

			// COD amount
			if(codAmount == null) {
				codAmount = 0L;
			}
			booking.setCodAmount(codAmount);
			
			// iLogic earning
			booking.setiLogicEarning(booking.getTotalFee() - booking.getVat());
			booking.setOrderStatus(OrderStatus.BOX_BOOKING_SUBMITTED);			
		} catch (Exception ex) {
			logger.error("Failed to create booking ", ex);
			return null;
		}
		
		return booking;		
	}
	
	@Transactional(rollbackFor = Exception.class)
	public BookingDetailWrapper submitBoxBooking (
		String hubCode, BoxSize boxSize, GoodsCategory goodsCategory,
		String senderName, String senderPhone,
		String receiverName, String receiverPhone,
		Long hours,
		Long paymentMethodId,
		Long transactionId,
		String offerCode, Long discount,
		Long fee, Long vat, 
		Long preTotalFee, Long totalFee,
		List<String> images,
		String remark) throws OrderException, BoxException {
		logger.info("submitBoxBooking - hubCode {} - boxSize {} - senderName {} - senderPhone {} - receiverName {} - receiverPhone {} - hours {} - paymentMethodId {} - offerCode {} - discount {} - bookingFee {} - vat {} - preTotalFee {} - totalFee {}",
				hubCode, boxSize, senderName, senderPhone, receiverName, receiverPhone, hours, 
				paymentMethodId, offerCode, discount, fee, vat, preTotalFee, totalFee,
				remark);
		OrderBooking booking = this.submitOrderBoxBooking(hubCode, boxSize, goodsCategory, senderName, senderPhone, receiverName, 
				receiverPhone, hours, paymentMethodId, transactionId, 
				offerCode, discount, fee, vat, preTotalFee, totalFee, images,
				remark);
		return this.wrapBooking(booking);
	}
	
	public BoxPricingWrapper getOvertimePricing(String orderCode) throws OrderException {
		logger.info("Get Box Booking overtime pricing - order code {}", orderCode);
		OrderBooking ord = this.getBookingOrder(orderCode);		
		return boxService.getOvertimePricing(ord);
	}	

	public BoxPricingWrapper getRemainingPayment(String orderCode) throws OrderException {
		logger.info("Get Box Booking remaining pricing - order code {}", orderCode);
		OrderBooking ord = this.getBookingOrder(orderCode);		
		return boxService.getRemainingPayment(ord, true);
	}	

	public List<BoxPricingWrapper> getExtendTime(String orderCode, String hubCode, BoxSize boxSize) throws OrderException {
		OrderBooking booking = this.getBookingOrder(orderCode);
		if (booking == null) {
			throw new OrderException(AuthConstant.ERR_ORDER_NOT_FOUND, "Not found booking " + orderCode);
		}
		if (OrderStatus.BOX_BOOKING_DELIVERED.equals(booking.getOrderStatus())
				|| OrderStatus.BOX_BOOKING_DELIVERED_BY_ILOGIC.equals(booking.getOrderStatus())) {
			throw new OrderException(AuthConstant.ERR_ORDER_INVALID_STATUS, "Parcel is delivered. Not enable to extend booking " + orderCode);
		}
		
		LocationType locationType = hubService.getLocationType(hubCode);
		// Used time from submit booking to now		
		logger.info("Box Booking: Extend time pricing - order {} - hubCode {} - locationType {} - boxSize {}", 
				orderCode, hubCode, locationType, boxSize);
		long usedMinutes = DateUtil.getDifferenceMinutes(booking.getCreated(), new Date());
		long overtimeMinutes = usedMinutes - booking.getEstimatedHour() * 60;
		logger.info("order {} - maxOvertimeMinutes {} - overtimeMinutes {} ", 
				orderCode, this.maxOvertimeMinutes, overtimeMinutes);	
		if (overtimeMinutes >= this.maxOvertimeMinutes) {
			throw new OrderException(AuthConstant.ERR_MAX_OVERTIME, "Over " + this.maxOvertimeMinutes + " minutes. Not enable to extend " + orderCode + " anymore");
		}
		
		long usedHours = DateUtil.getDifferenceHours(booking.getCreated(), new Date(), this.freeChargeMinutes);
		long bookedHours = booking.getEstimatedHour();
		long overtimeHours = usedHours - bookedHours;
		logger.info("order {} - bookedHours {} - usedHours {} - freeChargeMinutes {} - overtimeHours {} ", 
				orderCode, bookedHours, usedHours, freeChargeMinutes, overtimeHours);		
		List<BoxPricingRule> pl = boxPricingService.getPricingRules(
				AuthConstant.ILOGIC_TEMPLATE,
				BoxPricingType.RENT_BOX, locationType, boxSize, ConditionType.LESS_OR_EQUAL);
		return pl.stream().map(p -> {	
			Boolean enabled = overtimeHours <= p.getHourLimit();
			// Base price included VAT
			Long totalFee = p.getBasePrice();
			Long vat = pricingService.getVatAmount(totalFee, AuthConstant.VAT);
			Long orderFee = totalFee - vat;
			logger.info("Box Booking {} - Total fee {} - Fee {} - orderFee {} - vat {}", 
					orderCode, totalFee, totalFee, orderFee, vat);
		   	return new BoxPricingWrapper(p.getBoxSize(), p.getHourLimit(), 
	   				vat, orderFee, totalFee, overtimeHours, enabled);
	    }).collect(Collectors.toList());		
	}	
	
	private OrderBooking getBookingOrder(String orderCode) throws OrderException {
		OrderBooking ord = orderBookingRepo.findByOrderCode(orderCode);
		if (ord == null){
			throw new OrderException(AuthConstant.ERR_ORDER_NOT_FOUND, "Not found booking " + orderCode);
		}
		if (!OrderType.isBookingType(ord.getOrderType())) {
			throw new OrderException(AuthConstant.ERR_ORDER_TYPE, "Order " + orderCode + " is NOT an box booking");
		}
		
		return ord;
	}
	
	public Long addTransaction(
			String orderCode, Long newTransactionId, Long hours, 
			Long fee, Long vat, Long totalFee, 
			PaymentType paymentType) throws OrderException {
		logger.info("Add transaction - order {} - trandId {} - hours {} - fee {} - vat {} - totalFee {}",
				orderCode, newTransactionId,
				hours, fee, vat, totalFee);
        if (newTransactionId == null) {
        	throw new OrderException(AuthConstant.ERR_INVALID_TRANS);
        }
		OrderBooking booking = this.getBookingOrder(orderCode);	
		booking.addTransaction(newTransactionId);
		if (hours > 0) {
			booking.addEstimatedHour(hours);
			booking.addShippingFee(fee);
			booking.addVat(vat);
			booking.addTotalFee(totalFee);
			booking.setRetryCount(0);
			// Update amount paid by Sender/Receiver
			// No authentication -> consider as Receiver
			String username = SecurityUtil.getCurrentUserName(booking.getDropOffInfo().getPhoneNumber());
			if (booking.getPickupInfo().getPhoneNumber().equals(username)) {
				booking.addAmountPaidBySender(totalFee);
			} else {
				booking.addAmountPaidByReceiver(totalFee);
			}			
			paymentService.payBoxFee(booking, paymentType, fee, vat);
		}
		booking = orderBookingRepo.save(booking);
		return newTransactionId;
	}
	
	public BookingDetailWrapper getBoxBooking(OrderBooking booking) throws OrderException {
		// Get box info
		BoxToken bt = boxTokenService.getLatestBoxToken(booking.getOrderCode());
		BookingDetailWrapper bookingWrp = wrapBooking(booking, bt, AuthConstant.SENDER);
		// Revert address
		if (OrderStatus.BOX_BOOKING_RETURNED_TO_ILOGIC.equals(booking.getOrderStatus())
				&& OrderType.isExternalOrderType(booking.getOrderType())) {
			String revertAddress = revertService.retrieveRevertAddress(booking.getCreatedBy(), booking.getDropOffHubCode());
			bookingWrp.setRevertAddress(revertAddress);
		}
		return bookingWrp;
	}
	
	public BookingDetailWrapper getBoxBooking(String orderCode) throws OrderException {
		OrderBooking booking = this.getBookingOrder(orderCode);
		return this.getBoxBooking(booking);
	}	
	
	public BookingDetailWrapper getDeliveredBoxBooking(String orderCode) throws OrderException {
		OrderBooking booking = this.getBookingOrder(orderCode);
		// Get box info
		BoxToken bt = boxTokenService.getLatestBoxToken(orderCode);
		BookingDetailWrapper bookingDetailWrapper = wrapBooking(booking, bt, AuthConstant.RECIPIENT);
		
		if(booking.getOrderType() == OrderType.EXTERNAL_LEL) {
			String serviceId = booking.getCreatedBy();
			ExternalApiKey externalApiKey = this.externalApiKeyRepo.findByServiceId(serviceId);
			bookingDetailWrapper.wrapServiceInfo(externalApiKey);
		}
		
		return bookingDetailWrapper;
	}
	
	@Transactional
	public BookingDetailWrapper wrapBooking(OrderBooking ord, BoxToken bt, String type) {
		BookingDetailWrapper wrp = this.wrapBooking(ord);
		// wrap secretKey
		wrp.setSecretKey(this.orderBookingService.getContextSecretKey(ord, type));
		if (bt != null) {
			Box box = bt.getBox();
			if(box != null) {
				wrp.setBoxSize(bt.getBox().getBoxSize());
			}
		}
		wrp.setPrefixTouchless01(AuthConstant.TOUCHLESS_PICKUP);
		return wrp;
	}
	
	@Transactional
	public BookingDetailWrapper wrapBooking(OrderBooking ord) {
		if (ord == null) {
			return null;
		}
		GoodsCategory goodsCategory = ord.getParcels().get(0).getCategory();		
		Hub hub = hubRepo.findHubByHubCode(ord.getPickupHubCode());
		String sk = secretKeyService.getSecretKey(ord.getOrderCode());
		return new BookingDetailWrapper(ord, goodsCategory, 
				this.getOfferCode(ord.getOfferId()), hub, sk, this.liveMinutes);
	}
	
	public String getOfferCode(Long offerId) {
		String offerCode = "";
		if (offerId == null) {
			return offerCode;
		}
		Offer offer = offerRepo.findOne(offerId);
		if (offer != null) {
			offerCode = offer.getOfferCode();
		}		
		return offerCode;
	}
	
	/**
	 * Change status & notify FCM
	 * @param orderCode
	 * @param newStatus
	 * @param updatedBy
	 * @return
	 */
	public OrderBooking changeBookingStatus(String orderCode, OrderStatus newStatus, String updatedBy, boolean notifySse){
		OrderBooking booking = orderBookingRepo.findByOrderCode(orderCode);
		return this.changeBookingStatus(booking, newStatus, updatedBy, "", notifySse);
	}
	
	public OrderBooking changeBookingStatus(OrderBooking booking, OrderStatus newStatus, 
			Date deliveredDate, String updatedBy, String operationRemark, 
			String signature, boolean notifySse){
		booking.setOrderStatus(newStatus);
		booking.setUpdatedBy(updatedBy);
		if (!StringUtils.isEmpty(operationRemark)){
			booking.setNote(operationRemark);
		}
		String lostFoundAddress = "";
		Hub hub = hubRepo.findHubByHubCode(booking.getPickupHubCode());
		switch (booking.getOrderStatus()) {
		case BOX_BOOKING_COLLECTED_BY_ILOGIC:
			// Release box if still existing associated box & sub-boxes
			boxService.releaseBoxAndSubBox(booking.getOrderCode());
			// Lost & found address			
			lostFoundAddress = hub.getLostFoundAddress();
			if (!booking.getCreatedBy().equalsIgnoreCase(booking.getDropOffInfo().getPhoneNumber())) {
				// Notify to Receiver
				restUtil.notifyFcm(booking.getId(), booking.getDropOffInfo().getPhoneNumber(), "",
						booking.getOrderCode(), booking.getOrderStatus(), "", "", lostFoundAddress);
			}
			break;
		case BOX_BOOKING_RETURNED_TO_ILOGIC:
			// Lost & found address
			lostFoundAddress = hub.getLostFoundAddress();
			if (!booking.getCreatedBy().equalsIgnoreCase(booking.getDropOffInfo().getPhoneNumber())) {
				// Notify to Receiver
				restUtil.notifyFcm(booking.getId(), booking.getDropOffInfo().getPhoneNumber(), "",
						booking.getOrderCode(), booking.getOrderStatus(), "", "", lostFoundAddress);
			}
			break;
		case BOX_BOOKING_DELIVERED:
		case BOX_BOOKING_DELIVERED_BY_ILOGIC:
			// Release associated box if not yet
			if (deliveredDate == null) {
				deliveredDate = new Date();
			}
			booking.setDelivered(deliveredDate);
			if (!StringUtils.isEmpty(operationRemark)) {
				booking.setNote(operationRemark);
			}
			// Release box if still existing associated box & sub-boxes
			boxService.releaseBoxAndSubBox(booking.getOrderCode());
			break;
		case BOX_BOOKING_LOST:
			// Release box if still existing associated box & sub-boxes
			boxService.releaseBoxAndSubBox(booking.getOrderCode());
			// Order report - Lost time
			orderReportService.lostParcel(booking.getOrderCode(), updatedBy);
			break;
		case BOX_BOOKING_LOST_CONFIRMED:
			// Release box if still existing associated box & sub-boxes
			boxService.releaseBoxAndSubBox(booking.getOrderCode());
			// Order report - Lost confirmed time
			orderReportService.lostConfirmedParcel(booking.getOrderCode(), operationRemark, updatedBy);
			break;
		case BOX_BOOKING_RETURNED_TO_SENDER:
			// Release box if still existing associated box & sub-boxes
			boxService.releaseBoxAndSubBox(booking.getOrderCode());
			// Order report - Return time
			orderReportService.returnedParcel(booking.getOrderCode(), updatedBy);
			break;
		default:
			break;
		}
		//Change ExternalOrderPartial
		if(booking.getOrderType() == OrderType.MULTI_ORDER_BOX_BOOKING) {
			ExternalOrderBooking externalOrderBooking = this.externalOrderBookingService.findByOrderCode(booking.getOrderCode());
			List<ExternalOrderPartial> partials = externalOrderBooking.getPartials();
			for(ExternalOrderPartial partial : partials) {
				partial.setUpdated(new Date());
				partial.setOrderStatus(newStatus);
			}
			externalOrderBookingRepo.save(externalOrderBooking);
		}
		// FCM notify to Sender
		String sender = booking.getPickupInfo().getPhoneNumber();
		restUtil.notifyFcm(booking.getId(), sender, "",
				booking.getOrderCode(), booking.getOrderStatus(), "", "", 
				lostFoundAddress);
		
		// Socket notify to Sender
		socketService.orderStatusChanged(sender, booking.getId(),
				booking.getOrderCode(), booking.getOrderStatus(), "", 
				hub.getCode(), hub.getName());
		// Notify SSE event
		if (notifySse) {
			externalOrderBookingService.notifySseEvent(booking, hub, signature);
		}
		// Send partner email
		this.sendPartnerEmail(booking);
		
		// Booking tracking
		trackingService.track(booking, null, null, null);		
		return orderBookingRepo.save(booking);
	}
	
	public OrderBooking changeBookingStatus(OrderBooking booking, OrderStatus newStatus, 
			String updatedBy, String signature, boolean notifySse){
		return this.changeBookingStatus(booking, newStatus, null, updatedBy, "", signature, notifySse);
	}
	
	public OrderBooking submitOrderBoxBooking(String hubCode, BoxSize boxSize, GoodsCategory goodsCategory,
			String senderName, String senderPhone,
			String receiverName, String receiverPhone,
			Long hours,
			Long paymentMethodId,
			Long transactionId,
			String offerCode, Long discount,
			Long fee, Long vat, 
			Long preTotalFee, Long totalFee,
			List<String> images,
			String remark) throws OrderException, BoxException {
		OrderBooking booking = this.submitOrderBoxBooking(hubCode, boxSize, goodsCategory, 
			senderName, senderPhone, receiverName, receiverPhone, hours, paymentMethodId, transactionId, offerCode, discount, fee, vat, preTotalFee, totalFee, images);
		if (!StringUtils.isEmpty(remark)) {
			booking.setRemark(remark);
			booking = orderBookingRepo.save(booking);
		}
		return booking;
	}
	
	public OrderBooking submitOrderBoxBooking(String hubCode, BoxSize boxSize, GoodsCategory goodsCategory,
			String senderName, String senderPhone,
			String receiverName, String receiverPhone,
			Long hours,
			Long paymentMethodId,
			Long transactionId,
			String offerCode, Long discount,
			Long fee, Long vat, 
			Long preTotalFee, Long totalFee,
			List<String> images) throws OrderException, BoxException {
		return this.submitOrderBoxBooking(hubCode, null, 
				boxSize, goodsCategory, null,
				null, null, null, null,
				senderName, senderPhone, "",
				receiverName, receiverPhone, "", 
				hours, paymentMethodId, transactionId, offerCode, discount, fee, vat, preTotalFee, totalFee, null, images,
				true);
	}
	
	private OfferEntity validateOffer(String hubCode, String serviceId, String offerCode, 
			Long paymentMethodId, Long preTotalFee) throws OrderException{
		if (StringUtils.isEmpty(offerCode)) {
			return null;
		}
		List<String> hubCodes = new ArrayList<String>();
		hubCodes.add(hubCode);
		OfferEntity offerRet = this.offerService.applyOffer(OrderType.BOX_BOOKING, offerCode, hubCodes, serviceId, paymentMethodId, preTotalFee);
		if (!AuthConstant.APPLY_OFFER_SUCCESS.equals(offerRet.getErrorCode())) {
			throw new OrderException(offerRet.getErrorCode());
		}
		return offerRet;			
	}
	
	@Transactional(rollbackFor = Exception.class)
	public OrderBooking submitOrderBoxBooking(String hubCode, String serviceId, BoxSize boxSize, 
			GoodsCategory goodsCategory, ParcelDimension parcelSize,
			Long length, Long width, Long height, Double weight,
			String senderName, String senderPhone, String senderHubCode,
			String receiverName, String receiverPhone, String receiverEmail,
			Long hours,
			Long paymentMethodId,
			Long transactionId,
			String offerCode, Long discount,
			Long fee, Long vat, 
			Long preTotalFee, Long totalFee, Long codAmount,
			List<String> images,
			boolean reserveBox) throws OrderException, BoxException {
		// Validate offer
		Long offerId = null;
		Long offerTransId = null;
		OfferEntity offerRet = this.validateOffer(
				hubCode, serviceId, offerCode, paymentMethodId, preTotalFee);
		if (offerRet != null) {
			offerId = offerRet.getOfferId();
			offerTransId = offerRet.getOfferTransId();
		}	
		
		// Reserve box	
		Box box = null;
		if (reserveBox) {
			box = hubService.reserveRandomBox(hubCode, boxSize, false);
			if (box == null) {
				throw new BoxException(AuthConstant.ERR_NO_BOX_AVAILABLE, "No matching box with size " + boxSize + " available at Ilogic Box " + hubCode);
			}
		}	
		
		OrderBooking booking = this.createBooking(hubCode, 
				senderName, senderPhone, senderHubCode,
				receiverName, receiverPhone, receiverEmail,
				hours, paymentMethodId, transactionId,
				offerId, offerTransId, offerCode, discount, fee, vat, totalFee, codAmount, images);
		if (booking == null) {
			return null;
		}
		// Single parcel
		if (goodsCategory != null) {
			List<Parcel> lst = new ArrayList<Parcel>();
			Parcel item = this.createParcel(goodsCategory, parcelSize);
			if (length != null) {
				item.setDSize(length);
			}
			if (width != null) {
				item.setRSize(width);
			}
			if (height != null) {
				item.setCSize(height);
			}
			if (weight != null) {
				item.setWeight(weight);
			}
			lst.add(item);
			booking.setParcels(lst);
		}		
		booking.setReceiverPhone(receiverPhone);
		// Save order to generate ID
		booking = orderBookingRepo.save(booking);
		booking = this.generateCode(booking);
		// Generate secret key
		keyService.generateSecretKey(secretKeyLength, booking.getOrderCode());
		// Link reserved box & order
		if (box != null) {
			hubService.reserveSubBoxForOrder(hubCode, box, booking);
		}
		
		// Booking tracking
		trackingService.track(booking, goodsCategory, null, null);
		
		paymentService.payBoxFee(booking, booking.getPaymentType(), fee, vat);
		
		return booking;
	}	
	
	public ParcelDimension suggestSize(ParcelDimension parcelSize, 
			Long length, Long width, Long height){
		ParcelDimension suggestSize = ParcelDimension.suggestSize(this.extraMediumEdge, length, width, height);
		logger.info("Suggest parcel size {} - original size {} - length {} width {} height {} - extraMediumEdge {}",
				suggestSize, parcelSize, length, width, height, extraMediumEdge);
		if (suggestSize == null) {
			suggestSize = parcelSize;
		}
		return suggestSize;
	}

	public List<Object[]> findBooking(
			List<OrderStatus> statusList, OrderType orderType, 
			int remainMinutes, int retryCount, int maxResult) {
		String statusStr = statusList.stream().map(os -> os.name()).collect(Collectors.joining("','"));
        String retryCondition = retryCount > 0 ? " AND t.retry_count < " + retryCount : "";
		String queryStr = "SELECT t.created, t.order_code, t.estimated_hour, t.created_by, t.id FROM order_booking t "
                + "WHERE t.order_status in ('" + statusStr + "')"
        		+ " AND t.order_type = :orderType " 
                + retryCondition                
        		+ " AND t.created <= NOW() - INTERVAL (t.estimated_hour * 60 - " + remainMinutes + ") MINUTE "
                + "ORDER BY t.updated ASC";
		logger.info("findBooking {}", queryStr);
		try {
			Query query = em.createNativeQuery(queryStr);
			query.setParameter("orderType", orderType.name());
			query.setMaxResults(maxResult);
			
			@SuppressWarnings("unchecked")
			List<Object[]> results = query.getResultList();
			return results;
		} catch (Exception e) {
			logger.error("Failed to findBooking", e);
		}

		return null;	
	}
	
	public void informedOvertime(String orderCode, boolean reset) {
		try {
			OrderBooking ord = this.getBookingOrder(orderCode);
			if (reset) {
				ord.setRetryCount(0);
			} else {
				ord.increaseRetryCount();
			}
			orderBookingRepo.save(ord);	
		} catch (OrderException ex) {
			logger.warn("Booking {} - error {} - {}", orderCode, ex.getErrorCode(), ex.getMessage());
		}
	}
	
	public OrderBooking saveBooking(OrderBooking orderBooking){
		return orderBookingRepo.save(orderBooking);
	}
	
	private void sendPartnerEmail(OrderBooking booking){
		boolean sendEmail = false;
		String hubCode = null;
		String attachmentName = "";
		String attachmentPath = "";
		switch (booking.getOrderStatus()) {
		case BOX_BOOKING_AT_HUB_FOR_COLLECTION:
		case BOX_BOOKING_COLLECTED_BY_ILOGIC:
		case BOX_BOOKING_RETURNED_TO_ILOGIC:
			sendEmail = true;
			hubCode = booking.getDropOffHubCode();
			break;
		case BOX_BOOKING_DELIVERED:
		case BOX_BOOKING_DELIVERED_BY_ILOGIC:
			sendEmail = true;
			hubCode = booking.getDropOffHubCode();
			String receiverPhone = booking.getDropOffInfo().getPhoneNumber();
			// Receiver's signature
			List<String> sigList = booking.getSignatureImages();			
			if ((sigList != null) && (sigList.size() > 0)) {
				Optional<String> path = sigList.stream().filter(sig -> sig.contains(receiverPhone)).findFirst();
				if (path.isPresent()) {
					attachmentPath = path.get();
					String ext = attachmentPath.substring(attachmentPath.lastIndexOf("."), attachmentPath.length());
					attachmentName = AssetType.SIGNATURE + "_" + receiverPhone + ext;
				} else {
					logger.warn("Order {}: No matching signature image - Receiver phone {}", 
							booking.getOrderCode(), receiverPhone);
				}
			} else {
				logger.warn("Order {}: No signature image", booking.getOrderCode());
			}
			break;
		case BOX_BOOKING_RETURNED_TO_SENDER:
			sendEmail = true;
			break;
		default:
			break;
		}
		
		if (sendEmail) {
			externalOrderBookingService.sendPartnerEmail(
					booking.getCreatedBy(),
					booking.getOrderCode(), booking.getOrderStatus().name(),
					booking.getPartnerWaybill(),
					booking.getDropOffInfo().getName(), booking.getDropOffInfo().getPhoneNumber(), 
					hubCode,attachmentName, attachmentPath,
					this.websiteDomain);
		}
	}
	
	public OrderBooking cancelBooking(OrderBooking booking, String reason) throws OrderException {
		if (!OrderStatus.BOX_BOOKING_SUBMITTED.equals(booking.getOrderStatus())) {
			throw new OrderException(AuthConstant.ERR_ORDERSTATUS_CHANGED);
		}		
		booking.setOrderStatus(OrderStatus.BOX_BOOKING_CANCELLED);
		booking.setNote(reason);
		// Release box if still existing associated box & sub-boxes
		boxService.releaseBoxAndSubBox(booking.getOrderCode());
		return orderBookingRepo.save(booking);
	}
	
	// DROP_OFF_BOX_BOOKING start
	public ExternalDropOffBoxBookingWrapper createBoxBookingOrderForPartner(
			String waybill, String hubCode, OrderType orderType, 
			String firstWaybill, String boxCode) throws OrderException, BoxException {
		
		logger.info("createBoxBookingOrderForPartner:: waybill {} - hubCode {} - orderType {} - firstWaybill {} - boxCode {}",
				waybill, hubCode, orderType, firstWaybill, boxCode);
		
		if(orderType == null) {
			orderType = OrderType.MULTI_ORDER_BOX_BOOKING;
		}
		// find service by waybill
		ExternalOrderPartial externalOrderPartial = this.externalOrderParcelRepo.findByWaybillAndOrderType(waybill, orderType);
		
		if(externalOrderPartial == null) {
			logger.info("createBoxBookingOrderForPartner:: parcel not found:: waybill {} - type {}", waybill, orderType);
			throw new OrderException(AuthConstant.ERR_ORDER_NOT_FOUND);
		}
		
		String parcelHubCode = externalOrderPartial.getHubCode();
		if(parcelHubCode != null && !parcelHubCode.equals(hubCode)) {
			logger.info("createBoxBookingOrderForPartner:: wrong hub:: waybill {} - currentHub {} - expectedHub {}", 
					waybill, hubCode, parcelHubCode);
			throw new OrderException(AuthConstant.ERR_HUB_INVALID);
		}
		
		OrderStatus orderStatus = externalOrderPartial.getOrderStatus();
		if(orderStatus != OrderStatus.BOX_BOOKING_SUBMITTED) {
			logger.info("createBoxBookingOrderForPartner:: invalid parcel status:: waybill {} - type {} - current {} - expected {}", 
					waybill, orderType, orderStatus, OrderStatus.BOX_BOOKING_SUBMITTED);
			throw new OrderException(AuthConstant.ERR_ORDER_INVALID_STATUS);
		}
		
		String sellerPhone = null;
		String sellerEmail = null;
		if(orderType == OrderType.RETURN_BOX_BOOKING || orderType == OrderType.MULTI_ORDER_BOX_BOOKING) {
			sellerPhone = externalOrderPartial.getConsigneePhone();
			sellerEmail = externalOrderPartial.getConsigneeEmail();
		}
		
		String serviceId = externalOrderPartial.getServiceId();
		
		ExternalApiKey keyInfo = this.apiKeyService.findByServiceId(serviceId);
		if(keyInfo == null) {
			logger.info("createBoxBookingOrderForPartner:: service not found:: serviceId {}", serviceId);
			throw new OrderException(AuthConstant.ERR_PARTNER_NOT_FOUND);
		}
		
		String orderMode = keyInfo.getOrderMode();
		
		// if firstWaybill is null && boxCode is null
		// first time scanning
		boolean firstTimeScanning = firstWaybill == null && boxCode == null;
		if(!firstTimeScanning) {
			logger.info("createBoxBookingOrderForPartner:: next scanning waybill {} - firstWaybill {}",
					waybill, firstWaybill);
			
			ExternalOrderPartial firstExternalOrderPartial = this.externalOrderParcelRepo.findByWaybillAndOrderType(firstWaybill, orderType);
			if(firstExternalOrderPartial == null) {
				logger.info("createBoxBookingOrderForPartner:: parcel not found:: firstWaybill {}", firstWaybill);
				throw new OrderException(AuthConstant.ERR_ORDER_NOT_FOUND);
			}
			
			OrderStatus firstOrderStatus = firstExternalOrderPartial.getOrderStatus();
			if(firstOrderStatus != OrderStatus.BOX_BOOKING_SUBMITTED) {
				logger.info("createBoxBookingOrderForPartner:: invalid parcel status:: waybill {} - type {} - current {} - expected {}", 
						waybill, orderType, orderStatus, OrderStatus.BOX_BOOKING_SUBMITTED);
				throw new OrderException(AuthConstant.ERR_ORDER_INVALID_STATUS);
			}
			
			// check current service id and first service id
			boolean match = serviceId.equals(firstExternalOrderPartial.getServiceId());
			
			logger.info("createBoxBookingOrderForPartner:: next scanning waybill {} - firstWaybill {} - match {}",
					waybill, firstWaybill, match);
			if(!match) {
				throw new OrderException(AuthConstant.ERR_WRONG_SERVICE);
			}
			ExternalDropOffBoxBookingWrapper ret = new ExternalDropOffBoxBookingWrapper();
			ret.setOrderType(orderType);
			ret.setWaybill(waybill);
			ret.setConsigneePhone(sellerPhone);
			ret.setConsigneeEmail(sellerEmail);
			ret.setParcelSize(ParcelDimension.SMALL_SIZED);
			return ret;
		}
		
		// check hub
		Hub hub = hubService.findByHubCode(hubCode);
		if (hub == null) {
			logger.info("createBoxBookingOrderForPartner:: hub not found {}", hubCode);
			throw new OrderException(AuthConstant.ERR_HUB_NOTFOUND);
		}
		
		BoxSize boxSize = BoxSize.B_SMALL;
		// check available box
		Box availableBox = this.hubService.getRandomBox(hubCode, boxSize, true);
		if(availableBox == null) {
			logger.info("createBoxBookingOrderForPartner:: no box available:: hubCode {} - boxSize {}", hubCode, boxSize);
			throw new OrderException(AuthConstant.ERR_NO_BOX_AVAILABLE);
		}
		
		Long hours = keyInfo.getBoxUsageTimeInHours();
		if (hours < 0) {
			logger.info("createBoxBookingOrderForPartner:: invalid box usage time {}", hours);
			throw new OrderException(AuthConstant.ERR_BOX_HOUR_INVALID);
		}
		
		OrderBooking booking = new OrderBooking();
		booking.setOrderType(orderType);
		booking.setOrderStatus(OrderStatus.BOX_BOOKING_SUBMITTED);
		
		booking.setCreatedBy(serviceId);
		if(orderType == OrderType.RETURN_BOX_BOOKING || orderType == OrderType.MULTI_ORDER_BOX_BOOKING) {
			// Sender
			Contact ctc = keyInfo.getServiceInfo();
			booking = this.setContact(booking, ctc.getName(), ctc.getPhoneNumber(), "", null, true);
			// Receiver
			booking = this.setContact(booking, sellerPhone, sellerPhone, sellerEmail, "", false);
		}
		if(orderType == OrderType.DROP_OFF_BOX_BOOKING) {
			// Receiver
			Contact ctc = keyInfo.getServiceInfo();
			booking = this.setContact(booking, ctc.getName(), ctc.getPhoneNumber(), ctc.getEmail(), "", false);
		}
//		booking.setDropOffInfo(keyInfo.getServiceInfo());
		
		// Payment transaction
		booking.setPaymentType(PaymentType.B2B);
		
		booking.setEstimatedHour(hours);
		
		// Locker - Same location
		booking.setRoute(hubCode + "/ " + hub.getName());
		
		GoodsCategory goodsCategory = GoodsCategory.MIXED;
		ParcelDimension parcelSize = ParcelDimension.SMALL_SIZED;
		if (goodsCategory != null) {
			List<Parcel> lst = new ArrayList<Parcel>();
			Parcel item = this.createParcel(goodsCategory, parcelSize);
			lst.add(item);
			booking.setParcels(lst);
		}		
		
		booking.setPickupHubCode(hubCode);
		booking.setDropOffHubCode(hubCode);
		
		// Booking fee
		booking.setShippingFee(0L);
		booking.setVat(0L);
		booking.setTotalFee(0L);
		
		booking.setCodAmount(0L);
		
		booking.setiLogicEarning(0L);
		
		booking = orderBookingRepo.save(booking);
		booking = this.generateCode(booking);
		// Generate secret key
//		keyService.generateSecretKey(secretKeyLength, booking.getOrderCode());
		
		// Booking tracking
		trackingService.track(booking, null, null, null);
//		paymentService.payBoxFee(booking, booking.getPaymentType(), fee, vat);
		
		// Tracking code
		String trackingCode = keyService.generateExternalTrackingCode(keyInfo.getServiceId());
		ExternalOrderBooking exOrd = externalOrderBookingService.createExternalOrder(
				keyInfo.getServiceId(), trackingCode, booking, null, null, null);
		
		Box box = this.reserveBox(booking, hubCode, boxSize);
		
		ExternalDropOffBoxBookingWrapper ret = new ExternalDropOffBoxBookingWrapper();
		ret.setWaybill(waybill);
		ret.setOrderCode(booking.getOrderCode());
		ret.setOrderType(orderType);
		ret.setTrackingCode(exOrd.getTrackingCode());
		ret.setBoxId(box.getId());
		ret.setBoxCode(box.getCode());
		
		ret.setParcelSize(parcelSize);
		
		ret.setConsigneePhone(sellerPhone);
		ret.setConsigneeEmail(sellerEmail);
		
		ret.setOrderMode(orderMode);
		logger.info("DEBUG::dropOffOrder::{}::scan:: hubCode {} - orderCode {} - orderType {} - firstWaybill {} - boxCode {} - firstTimeScanning {} - ret {}", 
				waybill, hubCode, booking.getOrderCode(), booking.getOrderType(), 
				firstWaybill, boxCode, firstTimeScanning, this.gs.toJson(ret)); 
		return ret;
	}
	
	private Box reserveBox(OrderBooking booking, String hubCode, BoxSize boxSize) {
		Box box = null;
		box = hubService.reserveRandomBox(hubCode, boxSize, true);
		if (box != null) {
			hubService.reserveSubBoxForOrder(hubCode, box, booking);
		}
		return box;
	}
	
	public List<ExternalDropOffBoxBookingWrapper> getPickupOrders(String hubCode) throws OrderException {
		logger.info("getPickupOrders:: hubCode {}", hubCode);
		List<ExternalDropOffBoxBookingWrapper> ret = new ArrayList<ExternalDropOffBoxBookingWrapper>();
		
		boolean authenticated = SecurityUtil.isAuthenticated();
		if(!authenticated) {
			logger.warn("getPickupOrders:: no permission {}", hubCode);
			throw new OrderException(AuthConstant.ERR_NOPERMISSION);
		}
		
		Account account = this.accouuntService.findMe();
		List<PartnerAccount> partnerInfo = account.getPartnerInfo();
		if(partnerInfo == null || partnerInfo.isEmpty()) {
			logger.warn("getPickupOrders:: no permission over partner {}", hubCode);
			throw new OrderException(AuthConstant.ERR_NOPERMISSION);
		}
		
		PartnerAccount partnerAccount = partnerInfo.get(0);
		String serviceId = partnerAccount.getServiceId();
		
		List<OrderBooking> data = this.orderBookingRepo.filterDropOffOrdersForPickup(hubCode, serviceId, OrderType.DROP_OFF_BOX_BOOKING,
				Arrays.asList(OrderStatus.BOX_BOOKING_AT_HUB_FOR_COLLECTION, OrderStatus.BOX_BOOKING_DELIVERY_FAIL));
		for(OrderBooking orderBooking : data) {
			String orderCode = orderBooking.getOrderCode();
			
			logger.info("getPickupOrders:: hubCode {} - orderCode {}", hubCode, orderCode);
			ExternalOrderBooking externalOrderBooking = this.externalOrderBookingService.findByOrderCode(orderCode);
			
			ExternalDropOffBoxBookingWrapper externalDropOffWrapper = new ExternalDropOffBoxBookingWrapper();
			externalDropOffWrapper.setOrderCode(orderCode);
			externalDropOffWrapper.setTrackingCode(externalOrderBooking.getTrackingCode());
			
			Long boxId = null;
			String boxCode = null;
			List<BoxToken> boxTokens = this.boxTokenRepo.getBoxTokenByHubCodeAndOrderCode(BoxActionType.PICKUP, hubCode, orderCode);
			if(boxTokens != null && !boxTokens.isEmpty()) {
				BoxToken boxToken = boxTokens.get(0);
				Box box = boxToken.getBox();
				boxId = box.getId();
				boxCode = box.getCode();
			}
			externalDropOffWrapper.setBoxId(boxId);
			externalDropOffWrapper.setBoxCode(boxCode);
			
			List<ExternalOrderPartial> partials = externalOrderBooking.getPartials();
			
			if(partials != null && !partials.isEmpty()) {
				for(ExternalOrderPartial partial : partials) {
					ExternalDropOffParcelWrapper parcelWrapper = new ExternalDropOffParcelWrapper();
					parcelWrapper.setWaybill(partial.getWaybill());
					parcelWrapper.setStatus(partial.getOrderStatus());
					
					externalDropOffWrapper.getParcels().add(parcelWrapper);
				}
				ret.add(externalDropOffWrapper);
			}
		}
		logger.info("DEBUG::dropOffOrder::{}::list-orders:: ret:: size {}", hubCode, ret.size()); 
		return ret;
	}
	// DROP_OFF_BOX_BOOKING end
	
	// Instant order begin
	private ExternalApiKey externalApiKeyByHubCode(String hubCode) {
		ExternalApiKey ret = null;
		try {
			List<ExternalApiKey> services = this.externalApiKeyRepo.findInstantOrderServiceByHubCode(hubCode);
			if(services == null || services.size() != 1) {
				logger.warn("serviceIdByHubCode:: invalid service for hubCode {}", hubCode);
			} else {
				ret = services.get(0);
				logger.info("serviceIdByHubCode:: hubCode {} - serviceId {}", hubCode, ret.getServiceId());
			}
		} catch (Exception ex) {
			logger.error("serviceIdByHubCode:: hubCode {} - error {}", hubCode, ex.getMessage());
		}
		return ret;
	}
	
	private Long getPartnerExceedFreeQuotaCustomerPricing(String serviceId, String hubCode) {
		Long ret = null;
		ExternalPartnerHubProfile config = this.externalPricingService.getPartnerInstantOrderConfig(serviceId, hubCode);
		if(config != null) {
			ret = config.getRentBoxFee();
		}
		logger.info("getPartnerExceedFreeQuotaCustomerPricing:: serviceId {} - hubCode {} - ret {}", 
				serviceId, hubCode, ret);
		return ret;
	}
	
	private Long getPartnerInstantOrderLimit(String serviceId, String hubCode) {
		Long ret = null;
		ExternalPartnerHubProfile config = this.externalPricingService.getPartnerInstantOrderConfig(serviceId, hubCode);
		if(config != null) {
			ret = config.getInstantOrderLimit();
		}
		logger.info("getPartnerInstantOrderLimit:: serviceId {} - hubCode {} - ret {}", 
				serviceId, hubCode, ret);
		return ret;
	}
	
	public ExternalInstantBoxBookingWrapper createInstantBooking(
			String hubCode, 
			String senderName, String senderPhone, 
			String receiverName, String receiverPhone, String receiverEmail,
			BoxSize boxSize, Boolean availableBooking) throws OrderException {
		ExternalInstantBoxBookingWrapper ret = null;

		ExternalApiKey apiKey = externalApiKeyByHubCode(hubCode);
		if(apiKey == null) {
			logger.warn("createInstantBooking:: invalid service for hubCode {}", hubCode);
			throw new OrderException(AuthConstant.ERR_PARTNER_NOT_FOUND);
		}
		
		String serviceId = apiKey.getServiceId();
		
		OrderBooking booking = new OrderBooking();
		booking.setOrderType(OrderType.INSTANT_ORDER_BOX_BOOKING);
		booking.setCreatedBy(serviceId);
		
		if(!availableBooking) {
			// debug code begin
//			Long totalFee = 3000L;
			// debug code end
			Long totalFee = this.getPartnerExceedFreeQuotaCustomerPricing(serviceId, hubCode);
			booking.setTotalFee(totalFee);
		}
		
		if(StringUtils.isEmpty(senderName)) {
			senderName = receiverName;
		}
		if(StringUtils.isEmpty(senderPhone)) {
			senderPhone = receiverPhone;
		}
		// Sender
		booking = this.setContact(booking, senderName, senderPhone, "", "", true);
		// Receiver
		booking = this.setContact(booking, receiverName, receiverPhone, receiverEmail, "", false);

		// Payment transaction
		booking.setPaymentType(PaymentType.B2B); 

		// Locker - Same location
		Hub hub = hubRepo.findHubByHubCode(hubCode);
		if (hub != null) {
			booking.setRoute(hubCode + "/ " + hub.getName());
		} else {
			booking.setRoute(hubCode);
		}
		
		GoodsCategory goodsCategory = GoodsCategory.MIXED;
		ParcelDimension parcelSize = ParcelDimension.SMALL_SIZED;
		if (goodsCategory != null) {
			List<Parcel> lst = new ArrayList<Parcel>();
			Parcel item = this.createParcel(goodsCategory, parcelSize);
			lst.add(item);
			booking.setParcels(lst);
		}
		
		booking.setPickupHubCode(hubCode);
		booking.setDropOffHubCode(hubCode);
		// Booking fee
		booking.setShippingFee(0L);
		booking.setVat(0L);
//		booking.setTotalFee(0L);

		booking.setCodAmount(0L);
		
		// iLogic earning
		booking.setiLogicEarning(0L);
		booking.setOrderStatus(OrderStatus.BOX_BOOKING_SUBMITTED);
		
		booking = orderBookingRepo.save(booking);
		
		booking = this.generateCode(booking);
		booking.setPartnerWaybill(booking.getOrderCode());
		
		String secretKey = keyService.generateSecretKey(secretKeyLength, booking.getOrderCode());
		
		trackingService.track(booking, null, null, null);
		
		Box box = this.reserveBox(booking, hubCode, boxSize);
		
		ExternalOrderBooking externalOrderBooking = new ExternalOrderBooking();
		externalOrderBooking.setTrackingCode("");
		externalOrderBooking.setServiceId(serviceId);
		externalOrderBooking.setOrderBooking(booking);
		
		externalOrderBookingRepo.save(externalOrderBooking);
		
		ret = new ExternalInstantBoxBookingWrapper();
		ret.setOrderCode(booking.getOrderCode());
		ret.setOrderType(booking.getOrderType());
		ret.setBoxId(box.getId());
		ret.setBoxCode(box.getCode());
		ret.setOrderSize(parcelSize);
		ret.setConsigneePhone(receiverPhone);
		ret.setConsigneeEmail(receiverEmail);
		ret.setTotalFee(booking.getTotalFee());
		ret.setSecretKey(secretKey);
		
		logger.info("DEBUG::createInstantBooking::{}:: hubCode {} - senderName {} - senderPhone {} "
				+ "- receiverName {} - receiverPhone {} - receiverEmail {} - boxSize {} - ret {}", 
				hubCode, senderName, senderPhone, receiverName, receiverPhone, receiverEmail, boxSize,
				this.gs.toJson(ret));
		return ret;		
	}
	
	public boolean availableInstantOrderBooking(String hubCode) throws OrderException {
		boolean available = false;
		Date now = new Date();
		ExternalApiKey apiKey = this.externalApiKeyByHubCode(hubCode);
		if(apiKey == null) {
			logger.warn("availableInstantOrderBooking:: invalid service for hubCode {}", hubCode);
			throw new OrderException(AuthConstant.ERR_PARTNER_NOT_FOUND);
		}
		String serviceId = apiKey.getServiceId();
		Date firstDateOfMonth = DateUtil.firstDateOfMonth(now);
		Date lastDateOfMonth = DateUtil.lastDateOfMonth(now);
		
		Long countOrder = this.countOrder(serviceId, OrderType.INSTANT_ORDER_BOX_BOOKING, firstDateOfMonth, lastDateOfMonth, hubCode);
		logger.warn("availableInstantOrderBooking:: hubCode {} - countOrder {}", hubCode, countOrder);
		if(countOrder == null) {
			logger.warn("availableInstantOrderBooking:: error counting order:: serviceId {} - firstDateOfMonth {} - lastDateOfMonth {}", 
					serviceId, firstDateOfMonth, lastDateOfMonth);
			throw new OrderException(AuthConstant.ERR_UNKNOWN);
		}
		
		Long instantOrderLimit = this.getPartnerInstantOrderLimit(serviceId, hubCode);
		if(countOrder >= instantOrderLimit) {
			logger.warn("availableInstantOrderBooking:: exceed quota:: serviceId {} - instantOrderLimit {} - countOrder {}", 
					serviceId, instantOrderLimit, countOrder);
			throw new OrderException(AuthConstant.ERR_PARTNER_INSTANT_ORDER_EXCEED_QUOTA);
		}
		
		available = true;
		
		logger.info("availableInstantOrderBooking:: serviceId {} - hubCode {} - instantOrderLimit {} - countOrder {} - result {}", 
				serviceId, hubCode, instantOrderLimit, countOrder, available);
		return available;
	}
	
	public Long countOrder(String serviceId, OrderType orderType, 
			Date fromDate, Date toDate, String hubCode) {
		Long ret = null;
		try {
			fromDate = DateUtil.beginOfDay(fromDate);
			toDate = DateUtil.endOfDay(toDate);
			ret = this.orderBookingRepo.countOrders(serviceId, orderType, fromDate, toDate, hubCode);
		} catch(Exception ex) {
			logger.error("countOrder:: serviceId {} - orderType {} - fromDate {} - toDate {} - error {}", 
					serviceId, orderType, fromDate, toDate, ex.getMessage());
		}
		logger.info("countOrder:: serviceId {} - orderType {} - hubCode {} - fromDate {} - toDate {} - count {}", 
				serviceId, orderType, fromDate, toDate, ret);
		return ret;
	}
	
	public Long exceedQuotaPricing(String hubCode) throws OrderException {
		Long ret = 0L;
		ExternalApiKey apiKey = this.externalApiKeyByHubCode(hubCode);
		if(apiKey != null) {
			ret = this.getPartnerExceedFreeQuotaCustomerPricing(apiKey.getServiceId(), hubCode);
		}
		logger.info("exceedQuotaPricing:: hubCode {} - ret {}", hubCode, ret);
		return ret;
	}
	// Instant order end
	
	// report cached begin
	@Autowired
	OrderReportRepo reportRepo;
	
	@Autowired
	private OrderBookingService orderService;

	@Autowired
	private ExternalApiKeyRepo apiKeyRepo;
	
	public List<ExternalOrderSchedulingWrapper> findSchedulingOrderDetail(String useCached, String cacheOnSelect) {
		List<ExternalOrderSchedulingWrapper> ret = new ArrayList<>();
		List<ExternalApiKey> apiKeys = this.apiKeyRepo.findActive();
		for(ExternalApiKey apiKey : apiKeys) {
			List<ExternalOrderSchedulingWrapper> orders = this.findSchedulingOrderDetailByServiceId(apiKey, useCached, cacheOnSelect);
			if(orders != null && !orders.isEmpty()) {
				ret.addAll(orders);
			}
		}
		return ret;
	}
	
	public List<ExternalOrderSchedulingWrapper> findSchedulingOrderDetailByServiceId(String serviceId, String useCached, String cacheOnSelect) {
		ExternalApiKey externalApiKey = apiKeyRepo.findByServiceId(serviceId);
		return this.findSchedulingOrderDetailByServiceId(externalApiKey, useCached, cacheOnSelect);
	}
	
	public List<ExternalOrderSchedulingWrapper> findSchedulingOrderDetailByServiceId(
			ExternalApiKey externalApiKey, String useCached, String cacheOnSelect) {
		List<ExternalOrderSchedulingWrapper> ret = new ArrayList<>();
		String serviceId = externalApiKey.getServiceId();
		
		List<String> serviceIds = Arrays.asList(serviceId);
		
		List<OrderBooking> ordList = orderService.waitingForCollect(
				new ArrayList<String>(serviceIds));
		
		Date now = new Date();
		for(OrderBooking orderBooking : ordList) {
			ExternalOrderSchedulingWrapper orderSchedulingWrapper = null;
			String orderCode = orderBooking.getOrderCode();
			ExternalOrderSchedulingCache externalOrderSchedulingCache = null;
			if("1".equals(useCached)) {
				externalOrderSchedulingCache = this.externalOrderSchedulingCacheRepo.findByOrderCode(orderCode);
				if(externalOrderSchedulingCache != null) {
					logger.info("findSchedulingOrderDetailByServiceId:: use cache:: orderCode {}", orderCode);
					orderSchedulingWrapper = this.convertToExternalOrderSchedulingWrapper(externalOrderSchedulingCache); 
				}
			}
			if(orderSchedulingWrapper == null) {
				orderSchedulingWrapper = findSchedulingOrderDetail(orderBooking, externalApiKey);
			}
			if(orderSchedulingWrapper != null) {
				if("1".equals(cacheOnSelect)) {
					if(externalOrderSchedulingCache == null) {
						logger.info("findSchedulingOrderDetailByServiceId:: cache data:: orderCode {}", orderCode);
						this.saveSchedulingCache(orderSchedulingWrapper);
					}
				}
				
				orderSchedulingWrapper.setCurrentDate(now);
				ret.add(orderSchedulingWrapper);
			}
		}
		
		logger.info("findSchedulingOrderDetail:: serviceId {} - ordList {} - retList {}", 
				serviceId, ordList.size(), ret.size());
		return ret;
	}
	
	private void saveSchedulingCache(ExternalOrderSchedulingWrapper orderSchedulingWrapper) {
		ExternalOrderSchedulingCache externalOrderSchedulingCache = this.externalOrderSchedulingCacheRepo
				.findByOrderCode(orderSchedulingWrapper.getOrderCode());
		if(externalOrderSchedulingCache == null) {
			externalOrderSchedulingCache = new ExternalOrderSchedulingCache();
		}
		externalOrderSchedulingCache.setOrderCode(orderSchedulingWrapper.getOrderCode());
		externalOrderSchedulingCache.setOrderType(orderSchedulingWrapper.getOrderType());
		externalOrderSchedulingCache.setPartnerWaybill(orderSchedulingWrapper.getPartnerWaybill());
		externalOrderSchedulingCache.setServiceId(orderSchedulingWrapper.getServiceId());
		externalOrderSchedulingCache.setDropOffDate(orderSchedulingWrapper.getDropOffDate());
		externalOrderSchedulingCache.setOverdueDate(orderSchedulingWrapper.getOverdueDate());
		externalOrderSchedulingCache.setOverdueWaitingTime(orderSchedulingWrapper.getOverdueWaitingTime());
		externalOrderSchedulingCache.setUpdated(new Date());
		this.externalOrderSchedulingCacheRepo.save(externalOrderSchedulingCache);
	}
	
	private ExternalOrderSchedulingWrapper convertToExternalOrderSchedulingWrapper(
			ExternalOrderSchedulingCache externalOrderSchedulingCache) {
		ExternalOrderSchedulingWrapper ret = new ExternalOrderSchedulingWrapper();
		ret.setOrderCode(externalOrderSchedulingCache.getOrderCode());
		ret.setOrderType(externalOrderSchedulingCache.getOrderType());
		ret.setPartnerWaybill(externalOrderSchedulingCache.getPartnerWaybill());
		ret.setServiceId(externalOrderSchedulingCache.getServiceId());
		ret.setDropOffDate(externalOrderSchedulingCache.getDropOffDate());
		ret.setOverdueDate(externalOrderSchedulingCache.getOverdueDate());
		ret.setOverdueWaitingTime(externalOrderSchedulingCache.getOverdueWaitingTime());
		return ret;
	}
	
	public ExternalOrderSchedulingWrapper findSchedulingOrderDetail(
			String orderCodeOrWaybill) {
		ExternalOrderSchedulingWrapper ret = null;
		OrderBooking orderBooking = this.orderBookingRepo.findByOrderCode(orderCodeOrWaybill);
		if(orderBooking == null) {
			 List<OrderBooking> orders = this.orderBookingRepo.findByWaybillNumber(orderCodeOrWaybill);
			 if(orders != null && !orders.isEmpty()) {
				 orderBooking = orders.get(0);
			 }
		}
		
		if(orderBooking != null) {
			ret = this.findSchedulingOrderDetail(orderBooking, this.apiKeyRepo.findByServiceId(orderBooking.getCreatedBy()));
		}
		return ret;
	}
	
	public ExternalOrderSchedulingWrapper findSchedulingOrderDetail(
			OrderBooking orderBooking, ExternalApiKey externalApiKey) {
		
		ExternalOrderSchedulingWrapper ret = null;
		
		String orderCode = orderBooking.getOrderCode();
		String waybill = orderBooking.getPartnerWaybill();
		Date dropOffDate = null;
		Date overdueDate = null;
		Long overdueWaitingTime = null;
		Date now = new Date();
		try {
			OrderReport rpt = reportRepo.findByOrderCode(orderCode);
			if(rpt != null) {
				Boolean overdueChecking = externalApiKey.getOverdueChecking();
				if(overdueChecking == null || !overdueChecking) {
					dropOffDate = rpt.getPutDropoffBoxTime();
					
					// used for LEL
					Long boxUsageTimeInHours = externalApiKey.getBoxUsageTimeInHours(); // in hours
					overdueDate = DateUtil.addHours(new Date(dropOffDate.getTime()), boxUsageTimeInHours);
					overdueWaitingTime = boxUsageTimeInHours * 60;
					
				} else {
					Boolean fromReservedDate = externalApiKey.getFromReservedDate();
					Boolean fromDropOffDate = externalApiKey.getFromDropOffDate();
					
					// used for AEON
					if(fromReservedDate != null && fromReservedDate) {
						dropOffDate = rpt.getReservedDropoffBoxTime();
					}
					
					// used for VNPost
					if(fromDropOffDate != null && fromDropOffDate) {
						dropOffDate = rpt.getPutDropoffBoxTime();
					}
					
					Boolean fixedOverdueTime = externalApiKey.getFixedOverdueTime();
					if(fixedOverdueTime) {
						// used for VNPost
						overdueWaitingTime = externalApiKey.getOverdueWaitingTime(); // in minutes
					} else {
						// used for AEON
						// used for box booking with hour
						Long estimatedHour = orderBooking.getEstimatedHour();
						overdueWaitingTime = estimatedHour * 60; // in minutes
					}
					if(dropOffDate != null && overdueWaitingTime != null) {
						overdueDate = DateUtil.addMinutes(new Date(dropOffDate.getTime()), overdueWaitingTime);
					}
					
				}
				ret = new ExternalOrderSchedulingWrapper();
				ret.setOrderCode(orderCode);
				ret.setOrderType(orderBooking.getOrderType().toString());
				ret.setPartnerWaybill(waybill);
				ret.setServiceId(orderBooking.getCreatedBy());
				ret.setCurrentDate(now);
				ret.setDropOffDate(dropOffDate);
				ret.setOverdueDate(overdueDate);
				ret.setOverdueWaitingTime(overdueWaitingTime);
				logger.info("findSchedulingOrderDetail:: orderCode {} - waybill {} - ret {}", 
						orderCode, waybill, this.gs.toJson(ret));
			} else {
				logger.info("findSchedulingOrderDetail:: orderCode {} - waybill {} - not found order report", 
						orderCode, waybill);
			}
		} catch(Exception ex) {
			logger.error("findSchedulingOrderDetail:: orderCode {} - waybill {} - error {}", 
					orderCode, waybill, ex.getMessage());
		}
		return ret;
	}
	// report cached end
}
