package com.ilogic.microservices.auth.service.external;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import com.ilogic.microservices.auth.api.PartnerTicket;
import com.ilogic.microservices.auth.model.Account;
import com.ilogic.microservices.auth.model.AccountStatus;
import com.ilogic.microservices.auth.model.Contact;
import com.ilogic.microservices.auth.model.Hub;
import com.ilogic.microservices.auth.model.HubType;
import com.ilogic.microservices.auth.model.Role;
import com.ilogic.microservices.auth.model.external.ExternalApiKey;
import com.ilogic.microservices.auth.model.external.ExternalOrderBooking;
import com.ilogic.microservices.auth.model.external.ExternalOrderPartial;
import com.ilogic.microservices.auth.model.external.ExternalOrderSubPartial;
import com.ilogic.microservices.auth.model.external.ExternalPartnerHub;
import com.ilogic.microservices.auth.model.external.ExternalTrackingState;
import com.ilogic.microservices.auth.model.external.wrapper.ExternalDGWOrderPartialWrapper;
import com.ilogic.microservices.auth.model.external.wrapper.ExternalDeliveryWrapper;
import com.ilogic.microservices.auth.model.external.wrapper.ExternalOrderPartialWrapper;
import com.ilogic.microservices.auth.model.order.GoodsCategory;
import com.ilogic.microservices.auth.model.order.OrderBooking;
import com.ilogic.microservices.auth.model.order.Parcel;
import com.ilogic.microservices.auth.model.order.ParcelDimension;
import com.ilogic.microservices.auth.model.payment.PaymentType;
import com.ilogic.microservices.auth.model.wrapper.BaseAccountWrapper;
import com.ilogic.microservices.auth.model.wrapper.BaseHubWrapper;
import com.ilogic.microservices.auth.partner.service.ExternalAccountService;
import com.ilogic.microservices.auth.repo.HubRepo;
import com.ilogic.microservices.auth.repo.externalapikey.ExternalPartnerHubRepo;
import com.ilogic.microservices.auth.repo.externalapikey.ExternalPartnerTicketRepo;
import com.ilogic.microservices.auth.repo.externalorder.ExternalOrderBookingRepo;
import com.ilogic.microservices.auth.repo.order.OrderBookingRepo;
import com.ilogic.microservices.auth.repo.order.PaymentMethodRepo;
import com.ilogic.microservices.auth.service.AccountService;
import com.ilogic.microservices.auth.service.HubService;
import com.ilogic.microservices.auth.service.KeyService;
import com.ilogic.microservices.auth.service.OrderBookingService;
import com.ilogic.microservices.auth.service.exception.BoxException;
import com.ilogic.microservices.auth.service.exception.OrderException;
import com.ilogic.microservices.auth.service.externalapikey.ExternalApiKeyService;
import com.ilogic.microservices.auth.service.externalorder.ExternalOrderBookingService;
import com.ilogic.microservices.auth.service.externalorder.ExternalOrderTrackingService;
import com.ilogic.microservices.auth.service.operation.OrderReportService;
import com.ilogic.microservices.auth.util.AuthConstant;
import com.ilogic.microservices.auth.util.RestUtil;
import com.ilogic.microservices.model.order.OrderStatus;
import com.ilogic.microservices.model.order.OrderType;
import com.netflix.discovery.converters.Auto;

@Service
public class ExternalDeliveryService {
	// The logger
	private static Logger logger = LoggerFactory.getLogger(ExternalDeliveryService.class);
	
	@Value("${secretKey.length}")
	private int secretKeyLength;		
	
	@Autowired
	private ExternalApiKeyService apiKeyService;

	@Autowired
	private KeyService keyService;
	
	@Autowired
	private OrderBookingService orderBookingService;	

	@Autowired
	private ExternalOrderBookingService externalOrderBookingService;	

	@Autowired
	private ExternalOrderBookingRepo externalOrderBookingRepo;
	
	@Autowired
	private ExternalOrderTrackingService externalOrderTrackingService;
	
	@Autowired
	private OrderBookingRepo orderBookingRepo;
	
	@Autowired
	private HubService hubService;
	
	@Autowired
	private HubRepo hubRepo;
	
	@Autowired
	private PaymentMethodRepo paymentMethodRepo;
	
	@Autowired
	private OrderReportService orderReportService;
	
	@Autowired
	private ExternalPartnerHubRepo externalPartnerHubRepo;
	
	@Autowired
	ExternalDeliveryService externalDeliveryService;
	
	@Autowired
	ExternalAccountService externalAccountService;
	
	@Autowired
	AccountService accountService;
	
	@Autowired
	RestUtil restUtil;
	
	@Autowired
	ExternalPartnerTicketRepo externalPartnerTicketRepo;
	
	public ExternalDeliveryWrapper deliverSPToBoxOrder(
			String apiKey,
			String waybillNo,
			String consigneePhone,
			String consigneeEmail,
			String dropoffHubCode,
			List<String> parcelIds) {
		ExternalApiKey keyInfo = apiKeyService.findByApiKey(apiKey);
		Boolean mapPartnerHubCode = keyInfo.getMapPartnerHubCode();
		
		logger.info("deliverSPToBoxOrder: apiKey {} - waybillNo {} - consigneePhone {} - consigneeEmail {} - dropoffHubCode {} - #parcels {} - mapPartnerHubCode {}",
				apiKey, waybillNo, consigneePhone, consigneeEmail, dropoffHubCode, parcelIds.size(), mapPartnerHubCode);
		if(mapPartnerHubCode != null && mapPartnerHubCode) {
			List<ExternalPartnerHub> partnerHubs = keyInfo.getPartnerHubs();
			for(ExternalPartnerHub externalPartnerHub : partnerHubs) {
				String hubCode = externalPartnerHub.getHubCode();
				String ilogicHubCode = externalPartnerHub.getIlogicHubCode();
				if(dropoffHubCode.equals(hubCode)) {
					dropoffHubCode = ilogicHubCode;
					logger.info("deliverSPToBoxOrder: waybillNo {} - map partner hubCode {} to ilogic hubCode {}", hubCode, ilogicHubCode);
					break;
				}
			}
		}
		logger.info("deliverSPToBoxOrder: apiKey {} - waybillNo {} - consigneePhone {} - consigneeEmail {} - dropoffHubCode {} - #parcels {}",
				apiKey, waybillNo, consigneePhone, consigneeEmail, dropoffHubCode, parcelIds.size());
		
		if (StringUtils.isEmpty(dropoffHubCode)){
			logger.warn("deliverSPToBoxOrder: waybillNo {}. Empty locker code", waybillNo);
			return null;
		}
		// Determine pickupHubCode - nearby Service Point
		Hub locker = hubRepo.findHubByHubCode(dropoffHubCode);
		if (locker == null) {
			logger.warn("deliverSPToBoxOrder: waybillNo {}. Not found locker {}", 
					waybillNo, dropoffHubCode);
			return null;
		}
		BaseHubWrapper sp = hubService.nearestHub(HubType.HUB_MANUAL, 
				locker.getLocation().getLat(), locker.getLocation().getLng());
		if (sp == null) {
			logger.warn("deliverSPToBoxOrder: waybillNo {} locker {}. Not found nearest service point ", 
					waybillNo, dropoffHubCode);
			return null;
		}
		String pickupHubCode = sp.getCode();
		GoodsCategory category = GoodsCategory.MIXED;
		ExternalDeliveryWrapper ret = null;
		try {
			ret = this.deliverSPToBoxOrder(apiKey, 
				"", waybillNo, 
				null, category, 
				"", consigneePhone, consigneeEmail, 
				"", "", "", 
				pickupHubCode, dropoffHubCode, "");		
		} catch (OrderException oex){
			logger.error("deliverSPToBoxOrder: failed to submit Last Mile delivery - waybillNo {}",
					waybillNo);
		}
		if (ret != null) {
			this.setParcels(ret.getOrderBooking().getOrderCode(), parcelIds,
					ParcelDimension.SMALL_SIZED, category);
		}
		return ret;
	}
	
	private OrderBooking setParcels(String orderCode, List<String> parcelIds,
			ParcelDimension size, GoodsCategory category){
		if (parcelIds == null) {
			return null;
		}
		OrderBooking ord = orderBookingRepo.findByOrderCode(orderCode);
		List<Parcel> lst = new ArrayList<Parcel>();
		for (String id: parcelIds) {
			Parcel item = orderBookingService.createParcel(id, category, size);
			lst.add(item);
		}
		ord.setParcels(lst);	
		return orderBookingRepo.save(ord);
	}

	public ExternalDeliveryWrapper deliverSPToBoxOrder(
			String apiKey,
			String trackingCode,
			String waybillNo,
			ParcelDimension parcelSize,
			GoodsCategory parcelCategory,
			String consigneeName, 
			String consigneePhone,
			String consigneeEmail,
			String partnerName, 
			String partnerPhone,
			String partnerCode,
			String pickupHubCode,
			String dropoffHubCode,
			String remark) throws OrderException {
		ExternalApiKey keyInfo = apiKeyService.findByApiKey(apiKey);
		logger.info("Service Id {} submitOrder - waybillNo {} - parcelSize {} - parcelCategory {} - consigneeName {} - consigneePhone {} - consigneeEmail {} - partnerName {} - partnerPhone {} - partnerHubCode {} - pickupHubCode {} - dropoffHubCode {} - remark {}",
				keyInfo.getServiceId(), waybillNo, parcelSize, parcelCategory,
				consigneeName, consigneePhone, consigneeEmail,
				partnerName, partnerPhone, partnerCode,
				pickupHubCode, dropoffHubCode, remark);		
		// Validate unique Waybill No. of each Partner
		OrderBooking existedOrd = orderBookingService.findWaybillNo(keyInfo.getServiceId(), waybillNo);
		if (existedOrd != null){
			throw new OrderException(AuthConstant.ERR_WAYBILL_DUPLICATED);
		}
				
		parcelCategory = GoodsCategory.retrieveCategory(parcelCategory);
		if (StringUtils.isEmpty(consigneeName)) {
			consigneeName = consigneePhone;
		}
		Contact ctc = keyInfo.getServiceInfo();
		if (StringUtils.isEmpty(partnerName) && (ctc != null)) {
			partnerName = ctc.getName();
		}
		if (StringUtils.isEmpty(partnerPhone) && (ctc != null)) {			
			partnerPhone = ctc.getPhoneNumber();
		}
		
		Hub pickupHub = hubService.findByHubCode(pickupHubCode);
		Hub dropoffHub = hubService.findByHubCode(dropoffHubCode);
		
		OrderBooking ord = this.newSPToBoxOrder(
				keyInfo.getServiceId(), waybillNo,
				parcelSize, parcelCategory, 
				partnerName, partnerPhone, partnerCode, pickupHub, 
				consigneeName, consigneePhone, consigneeEmail, dropoffHub, remark);
		
		if (StringUtils.isEmpty(trackingCode)) {
			trackingCode = keyService.generateExternalTrackingCode(keyInfo.getServiceId());
		}		
		ExternalOrderBooking exOrd = externalOrderBookingService.createExternalOrder(keyInfo.getServiceId(), trackingCode,
				ord, null, null, null);
		// Track order
		orderBookingService.executeTracking(ord, parcelCategory, null, null);
		// Track external order
		externalOrderTrackingService.track(exOrd, ExternalTrackingState.IN_PROGRESS);
		// Notify SSE event
		externalOrderBookingService.notifySseEvent(keyInfo.getServiceId(), ord);
		return new ExternalDeliveryWrapper(
				keyInfo, trackingCode, ord, parcelSize, null, pickupHub, dropoffHub);		
	}
		
	private OrderBooking newSPToBoxOrder(
			String serviceId,
			String waybillNo,
			ParcelDimension parcelSize,
			GoodsCategory parcelCategory,
			String partnerName, 
			String partnerPhone,
			String partnerHubCode,
			Hub pickupHub,
			String consigneeName, 
			String consigneePhone,
			String consigneeEmail,
			Hub dropoffHub,
			String remark) throws OrderException {
		OrderBooking ord = new OrderBooking();
		ord.setCreatedBy(serviceId);
		ord.setPartner(partnerName);
		ord.setPartnerWaybill(waybillNo);
		ord.setOrderType(OrderType.EXTERNAL_FO);
		ord.setOrderStatus(OrderStatus.FO_SUBMITTED);
		ord.setRetryCount(1); // Dispatching immediately
		// Pick-up at iLogic SP
		ord = orderBookingService.setContact(ord, partnerName, partnerPhone, "", partnerHubCode, true);
		ord = orderBookingService.setLocation(ord, pickupHub, true, true);
		// Drop-off at iLogic Box
		ord = orderBookingService.setContact(ord, consigneeName, consigneePhone, consigneeEmail, "", false);
		ord = orderBookingService.setLocation(ord, dropoffHub, false, false);
		// Payment method
		
		ord.setPaymentType(PaymentType.B2B);
		// Remark
		if (!StringUtils.isEmpty(remark)) {
			ord.setRemark(remark);
		}
		// Single parcel
		if ((parcelSize != null) && (parcelCategory != null)) {
			List<Parcel> lst = new ArrayList<Parcel>();
			Parcel item = orderBookingService.createParcel(parcelCategory, parcelSize);
			lst.add(item);
			ord.setParcels(lst);	
		}
		// Save order to generate ID
		ord = orderBookingRepo.save(ord);
		// Generate useful codes
		ord = orderBookingService.generateCodes(ord);
		// Generate secret key
		keyService.generateSecretKey(secretKeyLength, ord.getOrderCode());
		// Reserve drop-off box for FO order
		//orderBookingService.reserveBoxForOrder(
		//		ord.getDropOffHubCode(), ord.getOrderCode(), parcelSize);

		// Shipment code of order
		ord = orderBookingService.generateShipmentCode(ord);

		return ord;
	}
	
	public Object getOrderDetail(String apiKey, String orderCode) throws OrderException {
		ExternalApiKey keyInfo = apiKeyService.findByApiKey(apiKey);
		logger.info("serviceId {} getOrderDetail - orderCode {}", 
				keyInfo.getServiceId(), orderCode);	
		ExternalOrderBooking exOrd = externalOrderBookingService.accessOrderPermission(keyInfo, orderCode);
		return externalOrderBookingService.wrapExternalOrder(keyInfo, exOrd);
	}
	
	public void reserveBox(String apiKey, String orderCode) throws BoxException, OrderException {
		ExternalApiKey keyInfo = apiKeyService.findByApiKey(apiKey);
		logger.info("serivceId {} reserveBox - orderCode {}", apiKey, orderCode);
		externalOrderBookingService.accessOrderPermission(keyInfo, orderCode);
		String maiGroup = (keyInfo != null) && (keyInfo.getServiceInfo() != null) ?
				keyInfo.getServiceInfo().getEmail() : "";
		orderBookingService.reserveDropoffBoxForOrder(orderCode, maiGroup);
	}
	
	// po-order begin
	public ExternalDeliveryWrapper poOrder(
			String apiKey,
			String waybillNo,
			ParcelDimension parcelSize,
			GoodsCategory parcelCategory,
			String consigneeName, 
			String consigneePhone,
			String consigneeEmail,
			String dropOffAddress,
			String partnerHubCode,
			String doNumber,
			String dgwWaybillNumber,
			String customerName,
			Long codAmount,
			String districtName,
			String pickupName,
			String branchSend,
			String transferPlace,
			String branchReceive,
			String mobileDriver,
			List<ExternalDGWOrderPartialWrapper> partials) throws OrderException {
		ExternalApiKey keyInfo = apiKeyService.findByApiKey(apiKey);
		String serviceId = keyInfo.getServiceId();
		String trackingCode = null;
		logger.info("poOrder:: serviceId {} - waybillNo {} - parcelSize {} - parcelCategory {} - consigneeName {} - consigneePhone {} - consigneeEmail {} - dropOffAddress {} - partnerHubCode {}",
				serviceId, waybillNo, parcelSize, parcelCategory,
				consigneeName, consigneePhone, consigneeEmail, dropOffAddress, partnerHubCode);
		if(!StringUtils.isEmpty(doNumber)) {
			waybillNo = doNumber;
		}
		if(StringUtils.isEmpty(waybillNo)) {
			waybillNo = keyService.generateExternalTrackingCode(serviceId);
			trackingCode = waybillNo;
		}
		OrderBooking existedOrd = orderBookingService.findWaybillNo(keyInfo.getServiceId(), waybillNo);
		if (existedOrd != null){
			throw new OrderException(AuthConstant.ERR_WAYBILL_DUPLICATED);
		}
				
		parcelCategory = GoodsCategory.retrieveCategory(parcelCategory);
		if (StringUtils.isEmpty(consigneeName)) {
			consigneeName = consigneePhone;
		}
		String partnerName = "";
		String partnerPhone = "";
		Contact ctc = keyInfo.getServiceInfo();
		if (ctc != null) {
			partnerName = ctc.getName();
			partnerPhone = ctc.getPhoneNumber();
		}
		OrderBooking ord = this.newPoOrder(
				serviceId, waybillNo,
				parcelSize, parcelCategory, 
				partnerName, partnerPhone, partnerHubCode,
				consigneeName, consigneePhone, consigneeEmail, dropOffAddress);
		
		List<ExternalOrderPartial> externalOrderParcels = new ArrayList<>();
		if(partials != null && !partials.isEmpty()) {
			for(ExternalDGWOrderPartialWrapper partial : partials) {
				ExternalOrderPartial temp = new ExternalOrderPartial();
				temp.setName(partial.getName());
				temp.setQuantity(partial.getQuantity());
				temp.setBaseQuantity(partial.getQuantity());
				externalOrderParcels.add(temp);
			}
		}
		ExternalOrderBooking exOrd = externalOrderBookingService.createExternalOrder(keyInfo.getServiceId(), trackingCode,
				ord, externalOrderParcels, partnerHubCode, codAmount, null, null);
		
		exOrd.setPartnerWaybill(dgwWaybillNumber);
		exOrd.setCustomerName(customerName);
		exOrd.setTransferPlace(transferPlace);
		exOrd.setBranchSend(branchSend);
		exOrd.setBranchReceive(branchReceive);
		exOrd = externalOrderBookingRepo.save(exOrd);
		
		// Track order
		orderBookingService.executeTracking(ord, parcelCategory, null, null);
		// Track external order
		externalOrderTrackingService.track(exOrd, ExternalTrackingState.IN_PROGRESS);
		// Notify SSE event
//		externalOrderBookingService.notifySseEvent(keyInfo.getServiceId(), ord);
		
		// assign drivers begin
		logger.info("poOrder:: assignDriver:: serviceId {} - partnerHubCode {} - mobileDriver {}",
				serviceId, partnerHubCode, mobileDriver);
		
		if(partnerHubCode != null && !partnerHubCode.isEmpty()) {
			this.assignDrivers(ord.getOrderCode());
		} else {
			String assignedDrivers = null;
			List<String> drivers = new ArrayList<>();
			List<BaseAccountWrapper> partnerDrivers = this.externalAccountService.partnerDrivers(serviceId, mobileDriver, AccountStatus.ONLINE);
			for(BaseAccountWrapper partnerDriver : partnerDrivers) {
				String username = partnerDriver.getUsername();
				drivers.add(username);
			}
			
			if(drivers != null && !drivers.isEmpty()) {
				assignedDrivers = String.join(",", drivers);
			}
			
			logger.info("poOrder:: assign drivers orderCode {} - drivers {}", ord.getOrderCode(), assignedDrivers);
			
			if(assignedDrivers != null && !assignedDrivers.isEmpty()) {
				logger.info("_assignDrivers:: orderCode {} - partnerHubCode {} - assigned drivers {}", 
						ord.getOrderCode(), partnerHubCode, assignedDrivers);
				this.externalDeliveryService.assignDriver(ord.getId(), ord.getOrderCode(), OrderStatus.PO_DISPATCHED, 
						assignedDrivers, Role.ROLE_DRIVER_STAFF, AuthConstant.ILOGIC_SYSTEM, "", ord.getOrderStatus());
				try {
					String driverPrefix = restUtil.getFcmDriverPrefix();
//					// Dispatch to these drivers
//					for (String dUsername : drvList) {
//						restUtil.dispatchDriver(driverPrefix + dUsername, ord.getOrderCode());
//					}
					String orderCode = ord.getOrderCode();
					String content = "Bạn gì ơi! Nhấn vào để xem và nhận đơn hàng mới " + orderCode;
					for(String driver : drivers) {
						logger.info("assignDrivers:: orderCode {} - driver {} - content {}", orderCode, driver, content);
						this.restUtil.dispatchDriverNew(driverPrefix + driver, orderCode, content);
					}
				} catch(Exception ex) {
					logger.error("assignDrivers:: error {}", ex.getMessage());
				}
			}
		}
		
		// assign drivers end
		return new ExternalDeliveryWrapper(
				keyInfo, trackingCode, ord, parcelSize, null, null, null);		
	}
	
	public void assignDrivers(String orderCode) {
		logger.info("assignDrivers:: orderCode {}", orderCode);
		if(orderCode != null && !orderCode.isEmpty()) {
			this._assignDrivers(orderCode);
		} else {
			PageRequest pageRequest = new PageRequest(0, 100,
					Sort.Direction.ASC, "updated");
			List<OrderBooking> orders = this.orderBookingRepo.findByOrderStatus(OrderStatus.PO_SUBMITTED, pageRequest);
			logger.info("assignDrivers:: orders:: size {}", orders.size());
			for(OrderBooking order : orders) {
				this._assignDrivers(order.getOrderCode());
			}
		}
	}
	
	public void _assignDrivers(String orderCode) {
		logger.info("_assignDrivers:: orderCode {}", orderCode);
		ExternalOrderBooking externalOrderBooking = this.externalOrderBookingRepo.findByOrderCode(orderCode);
		if(externalOrderBooking != null) {
			OrderBooking ord = externalOrderBooking.getOrderBooking();
			String assignedDrivers = null;
			String partnerHubCode = externalOrderBooking.getPartnerHubCode();
			List<ExternalPartnerHub> partnerHubs = this.externalPartnerHubRepo.findByHubCode(partnerHubCode);
			ExternalPartnerHub partnerHub = null;
			if(partnerHubs != null && !partnerHubs.isEmpty()) {
				partnerHub = partnerHubs.get(0);
				List<String> drivers = partnerHub.getDrivers();
				List<String> onlineDrivers = new ArrayList<>();
				if(drivers != null && !drivers.isEmpty()) {
					for(String driver : drivers) {
						Account account = this.accountService.retrieveAccountByUsername(driver);
						if(account.getAccountStatus() == AccountStatus.ONLINE) {
							onlineDrivers.add(driver);
						}
					}
				}
				if(onlineDrivers != null && !onlineDrivers.isEmpty()) {
					assignedDrivers = String.join(",", onlineDrivers);
				}
			}
			
			if(assignedDrivers != null && !assignedDrivers.isEmpty()) {
				logger.info("_assignDrivers:: orderCode {} - partnerHubCode {} - assigned drivers {}", 
						ord.getOrderCode(), partnerHubCode, assignedDrivers);
				this.externalDeliveryService.assignDriver(ord.getId(), ord.getOrderCode(), OrderStatus.PO_DISPATCHED, 
						assignedDrivers, Role.ROLE_DRIVER_STAFF, AuthConstant.ILOGIC_SYSTEM, "", ord.getOrderStatus());
			} else {
				logger.info("_assignDrivers:: not found drivers:: orderCode {} - partnerHubCode {}", orderCode, partnerHubCode);
			}
		} else {
			logger.info("_assignDrivers:: not found external order booking:: orderCode {}", orderCode);
		}
	}
	
	private OrderBooking newPoOrder(
			String serviceId,
			String waybillNo,
			ParcelDimension parcelSize,
			GoodsCategory parcelCategory,
			String partnerName, 
			String partnerPhone,
			String partnerHubCode,
			String consigneeName, 
			String consigneePhone,
			String consigneeEmail, 
			String dropOffAddress) throws OrderException {
		OrderBooking ord = new OrderBooking();
		ord.setCreatedBy(serviceId);
		ord.setPartner(partnerName);
		ord.setPartnerWaybill(waybillNo);
		ord.setOrderType(OrderType.PO);
		ord.setOrderStatus(OrderStatus.PO_SUBMITTED);
		ord.setRetryCount(1); // Dispatching immediately
//		// Pick-up at iLogic SP
//		ord = orderBookingService.setContact(ord, partnerName, partnerPhone, "", partne rHubCode, true);
//		ord = orderBookingService.setLocation(ord, pickupHub, true, true);
		// Drop-off at iLogic Box
//		ord = orderBookingService.setContact(ord, consigneeName, consigneePhone, consigneeEmail, "", false);
//		ord = orderBookingService.setLocation(ord, dropoffHub, false, false);
		
		
		// Pick-up
		ord = this.orderBookingService.setContact(ord, partnerName, partnerPhone, "", "", true);
//		ord = this.orderBookingService.setLocation(ord, null, pickupPlace,
//				pickupAddress, pickupLat, pickupLng, true);
//		// Drop-off
		ord = this.orderBookingService.setContact(ord, consigneeName, consigneePhone, "", "", false);
		ord = this.orderBookingService.setLocation(ord, null, null,
				dropOffAddress, null, null, false);
					
		// Payment method
		ord.setPaymentType(PaymentType.B2B);
		// Remark
//		if (!StringUtils.isEmpty(remark)) {
//			ord.setRemark(remark);
//		}
		// Single parcel
		if ((parcelSize != null) && (parcelCategory != null)) {
			List<Parcel> lst = new ArrayList<Parcel>();
			Parcel item = orderBookingService.createParcel(parcelCategory, parcelSize);
			lst.add(item);
			ord.setParcels(lst);	
		}
		// Save order to generate ID
		ord = orderBookingRepo.save(ord);
		// Generate useful codes
		ord = orderBookingService.generateCodes(ord);
		// Generate secret key
//		keyService.generateSecretKey(secretKeyLength, ord.getOrderCode());
		// Reserve drop-off box for FO order
		//orderBookingService.reserveBoxForOrder(
		//		ord.getDropOffHubCode(), ord.getOrderCode(), parcelSize);

		// Shipment code of order
//		ord = orderBookingService.generateShipmentCode(ord);

		return ord;
	}
	
	public OrderBooking assignDriver(Long orderId, String orderCode, OrderStatus orderStatus,
			String assignee, Role assigneeRole,
			String updatedBy, String note, OrderStatus prevStatus) {
		logger.info("assignDriver:: orderId {} - orderCode {} - orderStatus {} - assignee {} - role {} - updatedBy {} - note {} - prevStatus {}", 
				orderId, orderCode, orderStatus, assignee, assigneeRole, updatedBy, note, prevStatus);
		
		OrderBooking ord = null;
		if(orderId != null) {
			ord = this.orderBookingRepo.findOne(orderId);
		}
		if(ord == null) {
			ord = this.orderBookingRepo.findByOrderCode(orderCode);
		}
		
		ord.setOrderStatus(orderStatus);
		ord.setUpdatedBy(updatedBy);
		ord.setNote(note);
		if (!StringUtils.isEmpty(assignee)) {
			ord.setShipper(assignee);
			ord.setShipperRole(assigneeRole);
		}
		
		// Report order
		orderReportService.reportOrder(ord.getOrderCode(), ord.getOrderType(),
				ord.getOrderStatus(), prevStatus,
				ord.getCurrentMileInfo(), note, updatedBy);
		
//		this.sendPartnerEmail(ord, ord.getCurrentMileInfo());

		ord = orderBookingRepo.save(ord);

		// Notify SSE event
//		if (notifySseEvent) {
//			externalOrderBookingService.notifySseEvent(ord, false);			
//		}
		return ord;
	}
	
	public ExternalPartnerHub addPartnerHub(String serviceId, String hubCode, String name, List<String> drivers) {
		ExternalApiKey keyInfo = this.apiKeyService.findByServiceId(serviceId);
		List<ExternalPartnerHub> hubs = this.externalPartnerHubRepo.findByHubCode(hubCode);
		ExternalPartnerHub externalPartnerHub = null;
		if(hubs == null || hubs.isEmpty()) {
			externalPartnerHub = new ExternalPartnerHub();
			externalPartnerHub.setExternalApiKey(keyInfo);
		} else {
			externalPartnerHub = hubs.get(0);
		}
		externalPartnerHub.setHubCode(hubCode);
		externalPartnerHub.setName(name);
		List<String> driversDb = externalPartnerHub.getDrivers();
		driversDb.clear();
		driversDb.addAll(drivers);
		externalPartnerHub = this.externalPartnerHubRepo.save(externalPartnerHub);
		return externalPartnerHub;
	}
	
	public List<ExternalPartnerHub> filterPartnerHub(String serviceId) {
		logger.info("filterPartnerHub:: serviceId {}", serviceId);
		List<ExternalPartnerHub> ret = null;
		ExternalApiKey externalApiKey = this.apiKeyService.findByServiceId(serviceId);
		if(externalApiKey != null) {
			ret = externalApiKey.getPartnerHubs();
		}
		return ret;
	}
	
	public List<PartnerTicket> filterPartnerTicket(String serviceId) {
		List<PartnerTicket> ret = this.externalPartnerTicketRepo.findByServiceId(serviceId);
		return ret;
	}
	// po-order end
}
