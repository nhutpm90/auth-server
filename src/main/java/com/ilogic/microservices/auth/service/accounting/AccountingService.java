package com.ilogic.microservices.auth.service.accounting;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import javax.persistence.criteria.CriteriaBuilder;
import javax.persistence.criteria.CriteriaQuery;
import javax.persistence.criteria.Predicate;
import javax.persistence.criteria.Root;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import com.google.gson.Gson;
import com.ilogic.microservices.auth.model.Account;
import com.ilogic.microservices.auth.model.Box;
import com.ilogic.microservices.auth.model.BoxGoodsStatus;
import com.ilogic.microservices.auth.model.BoxSize;
import com.ilogic.microservices.auth.model.BoxToken;
import com.ilogic.microservices.auth.model.Contact;
import com.ilogic.microservices.auth.model.Hub;
import com.ilogic.microservices.auth.model.external.ExternalApiKey;
import com.ilogic.microservices.auth.model.external.wrapper.ExternalBoxBookingWrapper;
import com.ilogic.microservices.auth.model.operation.OrderReport;
import com.ilogic.microservices.auth.model.order.OrderBooking;
import com.ilogic.microservices.auth.model.order.Parcel;
import com.ilogic.microservices.auth.model.order.ParcelDimension;
import com.ilogic.microservices.auth.model.pricing.BoxPricingType;
import com.ilogic.microservices.auth.model.report.CachedReport;
import com.ilogic.microservices.auth.model.report.Invoice;
import com.ilogic.microservices.auth.model.report.LockerReport;
import com.ilogic.microservices.auth.model.report.PaymentDetailReport;
import com.ilogic.microservices.auth.model.report.SaleLockerReport;
import com.ilogic.microservices.auth.model.wrapper.BoxWrapper;
import com.ilogic.microservices.auth.repo.report.CachedReportRepo;
import com.ilogic.microservices.auth.service.BoxTokenService;
import com.ilogic.microservices.auth.service.HubService;
import com.ilogic.microservices.auth.service.audit.ActionTrackingService;
import com.ilogic.microservices.auth.service.externalapikey.ExternalApiKeyService;
import com.ilogic.microservices.auth.service.externalorder.ExternalOrderBookingService;
import com.ilogic.microservices.auth.service.operation.OrderReportService;
import com.ilogic.microservices.auth.service.pricing.BoxPricingRuleService;
import com.ilogic.microservices.auth.service.pricing.ReturnPricingRuleService;
import com.ilogic.microservices.auth.service.pricing.SmsPricingRuleService;
import com.ilogic.microservices.auth.service.report.InvoiceService;
import com.ilogic.microservices.auth.util.AuthConstant;
import com.ilogic.microservices.auth.util.DateUtil;
import com.ilogic.microservices.auth.util.RestUtil;
import com.ilogic.microservices.model.order.OrderStatus;
import com.ilogic.microservices.model.order.OrderType;

@Service
public class AccountingService {
	private static Logger logger = 
		LoggerFactory.getLogger(AccountingService.class);
	
	@PersistenceContext
	private EntityManager em;
	
	@Autowired
	private ExternalApiKeyService apiKeyService;
	
	@Autowired
	private ExternalOrderBookingService externalService;
	
	@Autowired
	private OrderReportService reportService;
	
	@Autowired
	private ActionTrackingService actionService;
	
	@Autowired
	private SmsPricingRuleService smsPricing;
	
	@Autowired
	private BoxPricingRuleService boxPricing;
	
	@Autowired
	private ReturnPricingRuleService returnPricing;
	
	@Autowired
	private InvoiceService invoiceService;
	
	@Autowired
	private BoxTokenService boxTokenService;
	
	@Autowired
	private HubService hubService;
	
	@Autowired
	private RestUtil restUtil;
	
	@Autowired
	ThreadPoolTaskExecutor executor;
	
	@Autowired
	private CachedReportRepo cachedReportRepo;
	
	@Autowired
	private Gson gs;
	
	public List<SaleLockerReport> rentalLockerReport(String serviceId, Date fromDate, Date toDate, 
			String cachedData, String useCached, String cacheOnSelect){
		List<OrderStatus> agingStatus = Arrays.asList(
				OrderStatus.BOX_BOOKING_DELIVERED,
				OrderStatus.BOX_BOOKING_DELIVERED_BY_ILOGIC);
		logger.info("rentalLockerReport: serviceId {} from {} to {} cachedData {}",
				serviceId, fromDate, toDate, cachedData);

		List<SaleLockerReport> ret = this.generateExternalBookingReport(serviceId, fromDate, toDate, agingStatus, 
				useCached, cacheOnSelect);
		if("1".equals(cachedData)) {
			executor.execute(() -> {
				try {
					for(SaleLockerReport report : ret) {
						this.cacheReport(report);
					}
				} catch (Exception ex) {
					logger.warn("cachedRentalReport:: error {}", ex.getMessage());
				}
			});		
		}
		return ret;
	}
	
	private void cacheReport(SaleLockerReport report) {
		String orderCode = null; 
		try {
			orderCode = report.getOrderCode();
			CachedReport cachedReport = cachedReportRepo.findByOrderCode(orderCode);
			if(cachedReport == null) {
				String json = gs.toJson(report);
				logger.info("cachedRentalReport:: persist cached report:: orderCode {}", orderCode);
				
				cachedReport = new CachedReport();
				cachedReport.setOrderCode(orderCode);
				cachedReport.setCachedJson(json);
				cachedReportRepo.save(cachedReport);
			} else {
				logger.info("cachedRentalReport:: skip:: orderCode {}", orderCode);
			}
		} catch(Exception ex) {
			logger.error("cachedRentalReport:: error:: orderCode {} - ex {}", orderCode, ex.getMessage());
		}
	
	}
	public SaleLockerReport getCachedRentalReport(String orderCode) {
		SaleLockerReport ret = null;
		logger.info("getCachedRentalReport:: orderCode {}", orderCode);
		CachedReport cachedReport = cachedReportRepo.findByOrderCode(orderCode);
		if(cachedReport != null) {
//			logger.info("getCachedRentalReport:: orderCode {} - cachedJson {}", orderCode, cachedReport.getCachedJson());
			ret = this.gs.fromJson(cachedReport.getCachedJson(), SaleLockerReport.class);
		}
		return ret;
	}
	
	public List<SaleLockerReport> agingLockerReport(String serviceId, Date fromDate, Date toDate){
		List<OrderStatus> agingStatus = Arrays.asList(
				OrderStatus.BOX_BOOKING_AT_HUB_FOR_COLLECTION,
				OrderStatus.BOX_BOOKING_DELIVERY_FAIL, 
				OrderStatus.BOX_BOOKING_COLLECTED_BY_ILOGIC,
				OrderStatus.BOX_BOOKING_RETURNED_TO_ILOGIC);
		logger.info("agingLockerReport: serviceId {} from {} to {}",
				serviceId, fromDate, toDate);
		return this.generateExternalBookingReport(serviceId, fromDate, toDate, agingStatus);
	}
	

	public List<SaleLockerReport> lostLockerReport(String serviceId, Date fromDate, Date toDate){
		List<OrderStatus> agingStatus = Arrays.asList(
				OrderStatus.BOX_BOOKING_LOST,
				OrderStatus.BOX_BOOKING_LOST_CONFIRMED);
		logger.info("lostLockerReport: serviceId {} from {} to {}",
				serviceId, fromDate, toDate);
		return this.generateExternalBookingReport(serviceId, fromDate, toDate, agingStatus);
	}	

	public List<SaleLockerReport> returnLockerReport(String serviceId, Date fromDate, Date toDate,
			String cachedData, String useCached, String cacheOnSelect){
		List<OrderStatus> agingStatus = Arrays.asList(
				OrderStatus.BOX_BOOKING_RETURNED_TO_SENDER);
		logger.info("returnLockerReport: serviceId {} from {} to {}",
				serviceId, fromDate, toDate);
		return this.generateExternalBookingReport(serviceId, fromDate, toDate, agingStatus,
				useCached, cacheOnSelect);
	}
	
	
	public List<SaleLockerReport> generateExternalBookingReport(String serviceId, Date fromDate, Date toDate,
			List<OrderStatus> statusList){
		return this.generateExternalBookingReport(serviceId, fromDate, toDate, statusList, null, null);
	}
	
	/**
	 * Generate report based on updated time
	 * @param serviceId
	 * @param fromDate
	 * @param toDate
	 * @param statusList
	 * @return
	 */
	
	public List<SaleLockerReport> generateExternalBookingReport(String serviceId, Date fromDate, Date toDate,
			List<OrderStatus> statusList, String useCached, String cacheOnSelect){
		final CriteriaBuilder cb = em.getCriteriaBuilder();
		final CriteriaQuery<OrderBooking> query = cb.createQuery(OrderBooking.class);
		final Root<OrderBooking> root = query.from(OrderBooking.class);		
		
		List<Predicate> conditions = new ArrayList<Predicate>();
		conditions.add(cb.equal(root.get("orderType"), OrderType.EXTERNAL_LEL));
		if (!StringUtils.isEmpty(serviceId)) {
			conditions.add(cb.equal(root.get("createdBy"), serviceId));
		}
		if (fromDate != null) {
			conditions.add(cb.greaterThanOrEqualTo(root.<Date> get("updated"),
					DateUtil.beginOfDay(fromDate)));
		}
		if (toDate != null) {
			conditions.add(cb.lessThanOrEqualTo(root.<Date> get("updated"),
					DateUtil.endOfDay(toDate)));
		}		
		if ((statusList != null) && (statusList.size() > 0)) {
			conditions.add(root.get("orderStatus").in(statusList));
		}

		// Sort by serviceId & created date
		query.select(root)
			.where(cb.and(conditions.toArray(new Predicate[0])))
				.orderBy(cb.asc(root.get("createdBy")), cb.desc(root.get("updated")));
		final List<OrderBooking> bookingList = em.createQuery(query).getResultList();
		logger.info("generateExternalBookingReport: serviceId {} from {} to {} first status {} - #bookings {}",
				serviceId, fromDate, toDate, 
				(statusList != null) && (statusList.size() > 0) ? statusList.get(0) : "",
				bookingList.size());
		
		return this.saleLockerReport(bookingList, useCached, cacheOnSelect);
	}
	
	// catch report begin
	public List<SaleLockerReport> generateExternalBookingReport(String serviceId, String orderCode, 
			String useCached, String cacheOnSelect) {
		final CriteriaBuilder cb = em.getCriteriaBuilder();
		final CriteriaQuery<OrderBooking> query = cb.createQuery(OrderBooking.class);
		final Root<OrderBooking> root = query.from(OrderBooking.class);		
		
		List<Predicate> conditions = new ArrayList<Predicate>();
		conditions.add(cb.equal(root.get("orderType"), OrderType.EXTERNAL_LEL));
		if (!StringUtils.isEmpty(serviceId)) {
			conditions.add(cb.equal(root.get("createdBy"), serviceId));
		}
		if (!StringUtils.isEmpty(orderCode)) {
			conditions.add(cb.equal(root.get("orderCode"), orderCode));
		}

		// Sort by serviceId & created date
		query.select(root)
			.where(cb.and(conditions.toArray(new Predicate[0])))
				.orderBy(cb.asc(root.get("createdBy")), cb.desc(root.get("updated")));
		final List<OrderBooking> bookingList = em.createQuery(query).getResultList();
		
		logger.info("generateExternalBookingReport: serviceId {} orderCode {} useCached {} cacheOnSelect {} - #bookings {}",
				serviceId, orderCode, useCached, cacheOnSelect, bookingList.size());
		
		return this.saleLockerReport(bookingList, useCached, cacheOnSelect);
	}
	// catch report end
	
	private List<SaleLockerReport> saleLockerReport(List<OrderBooking> bookingList, String useCached, String cacheOnSelect){
		logger.info("saleLockerReport:: useCached {} - cacheOnSelect {}", useCached, cacheOnSelect);
		List<SaleLockerReport> retList = new ArrayList<SaleLockerReport>();
		ExternalApiKey keyInfo = null;
		String serviceId = null;
		for (OrderBooking booking: bookingList) {
			if("1".equals(useCached)) {
				String orderCode = booking.getOrderCode();
				SaleLockerReport cachedRentalReport = this.getCachedRentalReport(orderCode);
				if(cachedRentalReport != null) {
					retList.add(cachedRentalReport);
					continue;
				}
			}
			
			if (serviceId != booking.getCreatedBy()) {
				serviceId = booking.getCreatedBy();
				keyInfo = apiKeyService.findByServiceId(serviceId);	
			}
			SaleLockerReport saleRpt = new SaleLockerReport();
			saleRpt.setOrderCode(booking.getOrderCode());
			
			Map<String,Object> map = externalService.wrapExternalOrder(keyInfo, booking, true);
			BoxSize bs = BoxSize.B_SMALL;
			ParcelDimension ps = ParcelDimension.SMALL_SIZED;
			if (map != null){
				Object bookingObj = map.get(AuthConstant.ORDER);
				if (bookingObj instanceof ExternalBoxBookingWrapper) {
					ExternalBoxBookingWrapper bookingWrp = (ExternalBoxBookingWrapper)bookingObj;
					bs = bookingWrp.getOrderBooking().getBoxSize();
					ps = bookingWrp.getOrderBooking().getParcelSize();
				}
                saleRpt.setOrder(bookingObj);
				Object box = map.get(AuthConstant.BOX);
				if ((box != null) && (box instanceof Box)){
					saleRpt.setBox(new BoxWrapper((Box)box));
				}
				Object driver = map.get(AuthConstant.DRIVER);
				if ((driver != null) && (driver instanceof Account)){
					Contact riderContact = this.getContact((Account)driver);
					saleRpt.setRider(riderContact);
				}
				Object staff = map.get(AuthConstant.STAFF);
				if ((staff != null) && (staff instanceof Account)){
					Contact staffContact = this.getContact((Account)staff);
					saleRpt.setStaff(staffContact);
				}
				Object locker = map.get(AuthConstant.HUB);
				if ((locker != null) && (locker instanceof Hub)){
					String lfAddress = ((Hub)locker).getLostFoundAddress();
					saleRpt.setLostFoundAddress(lfAddress);
				}
			}
			OrderReport rpt = reportService.retrieveReport(booking.getOrderCode());
			long usedHours = 0;
			if (rpt != null) {
				saleRpt.setReport(rpt);
				saleRpt.setAging(this.lockerAging(rpt, booking.getOrderStatus(), booking.getDelivered()));
				saleRpt.setUsedDays(this.lockerUsedDays(rpt, booking.getOrderStatus()));
				usedHours = DateUtil.getDifferenceHours(rpt.getPutDropoffBoxTime(), rpt.getCollectDropoffBoxTime(), 0);
			}		
			// Calculate total fee
			int countSms = 0;
			long totalFee = 0;
			if (keyInfo != null) {
				countSms = actionService.countSuccessSms(serviceId, booking.getPartnerWaybill());
				saleRpt.setServiceInfo(keyInfo.getServiceInfo());
				usedHours = usedHours > keyInfo.getBoxUsageTimeInHours() ? keyInfo.getBoxUsageTimeInHours() : usedHours;
				totalFee = this.rentBoxTotalFee(
						booking.getDropOffHubCode(), keyInfo.getPricingSchema(),
						bs, ps, usedHours, countSms, booking.getOrderStatus());
				Long codFee = booking.getCodFee();
				if(codFee == null) {
					codFee = 0L;
				}
				// include COD fee in total Fee
				totalFee += codFee; 
				saleRpt.setTotalFee(totalFee);
				
				// COD fee
				saleRpt.setCodFee(codFee);
				
				// COD amount
				Long codAmount = booking.getCodAmount();
				if(codAmount == null) {
					codAmount = 0L;
				}
				saleRpt.setCodAmount(codAmount);
				
				// payment type
				logger.info("saleLockerReport: order_id {} - transactions {}", booking.getId(), booking.getTransactionList());
				PaymentDetailReport paymentDetailReport = restUtil.getPaymentType(booking.getTransactionList());
				saleRpt.setTransId(paymentDetailReport.getTransId());
				saleRpt.setPaymentType(paymentDetailReport.getPaymentType());
			} else {
				countSms = actionService.countSuccessSms("", booking.getOrderCode());
			}
			saleRpt.setCountSms(countSms);
			// Invoice no
			this.retrieveInvoiceNo(saleRpt, booking.getOrderCode());
			logger.info("saleLockerReport: order {} - usedHours {} - #SMS {} - totalFee {}", 
					booking.getOrderCode(), usedHours, countSms, totalFee);
			retList.add(saleRpt);
			
			try {
				if("1".equals(cacheOnSelect)) {
					logger.info("saleLockerReport:: cacheOnSelect {} - orderCode {}", useCached, cacheOnSelect);
					this.cacheReport(saleRpt);
				}
			} catch(Exception ex) {
				logger.error("saleLockerReport:: cacheOnSelect {} - orderCode {} - error {}", 
						useCached, saleRpt.getOrder(), ex.getMessage());
			}
		}
		return retList;
	}
	
	private SaleLockerReport retrieveInvoiceNo(SaleLockerReport saleRpt, String orderCode){
		Invoice invoice = invoiceService.retrieveInvoice(orderCode);
		if (invoice != null){
			saleRpt.setInvoiceNo(invoice.getInvoiceNo());
		}
		return saleRpt;
	}
	
	private long rentBoxTotalFee(String lockerCode, String pricingSchema, 
			BoxSize boxSize, ParcelDimension parcelSize, long usedHours, int countSms, OrderStatus orderStatus){
		long totalFee = 0;
		if (StringUtils.isEmpty(pricingSchema)){
			return 0;
		}
		totalFee += boxPricing.calculateFee(lockerCode, pricingSchema, 
				BoxPricingType.RENT_BOX, boxSize, usedHours);
		totalFee += smsPricing.calculateFee(pricingSchema, countSms);
		// Return fee
		if (OrderStatus.BOX_BOOKING_RETURNED_TO_SENDER.equals(orderStatus)){
			totalFee += returnPricing.calculateFee(pricingSchema, parcelSize);
		}
		
		logger.info("calculateTotalFee: pricingSchema {} - boxSize {} - usedHours {} - countSms {} - total fee {}",
				pricingSchema, boxSize, usedHours, countSms, totalFee);
		return totalFee;
	}
	
	private int lockerAging(OrderReport rpt, OrderStatus orderStatus, Date deliveredTime){
		int aging = 0;
		Date today = new Date();
		switch (orderStatus) {
		case BOX_BOOKING_AT_HUB_FOR_COLLECTION:
		case BOX_BOOKING_DELIVERY_FAIL:
		case BOX_BOOKING_COLLECTED_BY_ILOGIC:
		case BOX_BOOKING_RETURNED_TO_ILOGIC:
			aging = DateUtil.countDaysWithoutTime(rpt.getPutDropoffBoxTime(), today);
			break;
		case BOX_BOOKING_RETURNED_TO_SENDER:
			aging = DateUtil.countDaysWithoutTime(rpt.getPutDropoffBoxTime(), rpt.getReturnTime());
			break;
		case BOX_BOOKING_LOST:
			aging = DateUtil.countDaysWithoutTime(rpt.getPutDropoffBoxTime(), rpt.getLostTime());
			break;
		case BOX_BOOKING_LOST_CONFIRMED:
			aging = DateUtil.countDaysWithoutTime(rpt.getPutDropoffBoxTime(), rpt.getLostConfirmedTime());
			break;
		case BOX_BOOKING_DELIVERED:
		case BOX_BOOKING_DELIVERED_BY_ILOGIC:
			aging = DateUtil.countDaysWithoutTime(rpt.getPutDropoffBoxTime(), deliveredTime);
			break;
		default:
			break;
		}
		logger.info("lockerAging {} days: order {} status {}", 
				aging, rpt.getOrderCode(), orderStatus);
		return aging;
	}
	
	private int lockerUsedDays(OrderReport rpt, OrderStatus orderStatus){
		int usedDays = 0;
		Date today = new Date();
		switch (orderStatus) {
		case BOX_BOOKING_AT_HUB_FOR_COLLECTION:
		case BOX_BOOKING_DELIVERY_FAIL:
			usedDays = DateUtil.countDaysWithoutTime(rpt.getPutDropoffBoxTime(), today);
			break;
		case BOX_BOOKING_COLLECTED_BY_ILOGIC:
		case BOX_BOOKING_RETURNED_TO_ILOGIC:
		case BOX_BOOKING_DELIVERED:
		case BOX_BOOKING_DELIVERED_BY_ILOGIC:
		case BOX_BOOKING_LOST:
		case BOX_BOOKING_LOST_CONFIRMED:
		case BOX_BOOKING_RETURNED_TO_SENDER:
			usedDays = DateUtil.countDaysWithoutTime(rpt.getPutDropoffBoxTime(), rpt.getCollectDropoffBoxTime());
			break;
		default:
			break;
		}
		return usedDays;
	}
	
	private Contact getContact(Account acct) {
		if (acct == null) {
			return null;
		}
		Contact ctc = new Contact();
		ctc.setName(acct.getFullName());
		// Use username for unique identification
		ctc.setPhoneNumber(acct.getUsername());
		return ctc;
	}
	
	public List<LockerReport> generateServiceReport(String serviceType,
			Date fromDate, Date toDate){
		final CriteriaBuilder cb = em.getCriteriaBuilder();
		final CriteriaQuery<OrderBooking> query = cb.createQuery(OrderBooking.class);
		final Root<OrderBooking> root = query.from(OrderBooking.class);		
		
		List<Predicate> conditions = new ArrayList<Predicate>();
		if (!StringUtils.isEmpty(serviceType)) {
			if (serviceType.equalsIgnoreCase("RENT_BOX")){
				conditions.add(cb.or(
						cb.equal(root.get("orderType"), OrderType.BOX_BOOKING),
						cb.equal(root.get("orderType"), OrderType.EXTERNAL_LEL)));
			} else if (serviceType.equalsIgnoreCase("DELIVERY")){
				conditions.add(cb.or(
						cb.equal(root.get("orderType"), OrderType.FO),
						cb.equal(root.get("orderType"), OrderType.SO),
						cb.equal(root.get("orderType"), OrderType.NO),
						cb.equal(root.get("orderType"), OrderType.EO),
						cb.equal(root.get("orderType"), OrderType.EXTERNAL_FO),
						cb.equal(root.get("orderType"), OrderType.EXTERNAL_SO),
						cb.equal(root.get("orderType"), OrderType.EXTERNAL_EO)));
			}
		}
		if (fromDate != null) {
			conditions.add(cb.greaterThanOrEqualTo(root.<Date> get("created"),
					DateUtil.beginOfDay(fromDate)));
		}
		if (toDate != null) {
			conditions.add(cb.lessThanOrEqualTo(root.<Date> get("created"),
					DateUtil.endOfDay(toDate)));
		}		

		// Sort by created date
		query.select(root)
			 .where(cb.and(conditions.toArray(new Predicate[0])))
				.orderBy(cb.desc(root.get("created")));
		final List<OrderBooking> ordList = em.createQuery(query).getResultList();
		logger.info("generateServiceReport: serviceId {} from {} to {} - #orders {}", fromDate, toDate, ordList.size());
		return ordList.stream().map(o -> {			
			OrderReport rpt = reportService.retrieveReport(o.getOrderCode());
			// Box info
			BoxToken bt = boxTokenService.getLatestBoxToken(o.getOrderCode());
			Box box = (bt != null) ? bt.getBox() : null;
			BoxSize bs = (box != null)? box.getBoxSize() : null;	
			// Parcel
			List<Parcel> parcels = o.getParcels();
			return new LockerReport(o, rpt, parcels, bs);		
		}).collect(Collectors.toList());	
	}	
}
