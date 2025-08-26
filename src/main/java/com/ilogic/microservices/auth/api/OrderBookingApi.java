package com.ilogic.microservices.auth.api;

import java.lang.reflect.UndeclaredThrowableException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

import com.ilogic.microservices.ResponseWrapper;
import com.ilogic.microservices.auth.model.BoxSize;
import com.ilogic.microservices.auth.model.Contact;
import com.ilogic.microservices.auth.model.VehicleType;
import com.ilogic.microservices.auth.model.app.AppInfo;
import com.ilogic.microservices.auth.model.external.ExternalUsers;
import com.ilogic.microservices.auth.model.external.wrapper.ExternalInstantBoxBookingWrapper;
import com.ilogic.microservices.auth.model.order.GoodsCategory;
import com.ilogic.microservices.auth.model.order.GoodsProperty;
import com.ilogic.microservices.auth.model.order.OrderBooking;
import com.ilogic.microservices.auth.model.order.ParcelDimension;
import com.ilogic.microservices.auth.model.wrapper.OrderDetailWrapper;
import com.ilogic.microservices.auth.model.wrapper.OrderWaybillStatusWrapper;
import com.ilogic.microservices.auth.model.wrapper.OrderWaybillWrapper;
import com.ilogic.microservices.auth.model.wrapper.OrderWrapper;
import com.ilogic.microservices.auth.model.wrapper.PricingWrapper;
import com.ilogic.microservices.auth.model.wrapper.PublicKeyWrapper;
import com.ilogic.microservices.auth.repo.app.AppInfoRepo;
import com.ilogic.microservices.auth.repo.externalapikey.ExternalUsersRepo;
import com.ilogic.microservices.auth.repo.order.OrderBookingRepo;
import com.ilogic.microservices.auth.service.AccountService;
import com.ilogic.microservices.auth.service.OrderBookingService;
import com.ilogic.microservices.auth.service.SecretKeyService;
import com.ilogic.microservices.auth.service.accountreward.AccountRewardService;
import com.ilogic.microservices.auth.service.booking.BookingService;
import com.ilogic.microservices.auth.service.exception.BoxException;
import com.ilogic.microservices.auth.service.exception.OrderException;
import com.ilogic.microservices.auth.util.AuthConstant;
import com.ilogic.microservices.model.order.OrderStatus;
import com.ilogic.microservices.model.order.OrderType;

@RestController
@RequestMapping("/orders")
public class OrderBookingApi {

	private static Logger logger = LoggerFactory.getLogger(OrderBookingApi.class);
	
	@Autowired
	private OrderBookingService orderBookingService;
	
	@Autowired
	private BookingService bookingService;
	
	@Autowired
	private OrderBookingRepo orderBookingRepo;
	
	@Autowired
	private AccountRewardService accountRewardService;
	
	@Autowired
	private AccountService accountService;
	
	@Autowired
	private SecretKeyService secretKeyService;
	
	@Autowired
	private ExternalUsersRepo externalUsersRepo;
	
	@PreAuthorize("isFullyAuthenticated()")
	@PostMapping("/transaction/{orderCode}")
	public @ResponseBody ResponseWrapper addTransaction(
			@PathVariable String orderCode,
			@RequestParam Long transactionId,
			@RequestParam(required=false, defaultValue = "0") Long codAmount,
			@RequestParam(required=false, defaultValue = "0") Long totalFee) {
		ResponseWrapper resp = new ResponseWrapper(true);
		try {
			resp.setData(orderBookingService.addTransaction(
					orderCode, transactionId, totalFee, codAmount));
		} catch (OrderException oex) {
			resp.setError(oex.getErrorCode());
		}
		return resp;
	}
	
	@PreAuthorize("isFullyAuthenticated()")
	@GetMapping("/publicKey/{orderCode}")
	public @ResponseBody ResponseWrapper getPublicKey(@PathVariable String orderCode){
		ResponseWrapper resp = new ResponseWrapper(true);	
		String publicKey = secretKeyService.getPublicKey(orderCode);
		if (!StringUtils.isEmpty(publicKey)) {
			resp.setData(publicKey);
		} else {
			resp.setError(AuthConstant.ERR_PUBLICKEY_NOTFOUND);
		}		
		return resp;
	}
	
	@PreAuthorize("isFullyAuthenticated()")
	@GetMapping("/publicKey-detail/{orderCode}")
	public @ResponseBody ResponseWrapper getPublicKeyDetail(@PathVariable String orderCode){
		ResponseWrapper resp = new ResponseWrapper(true);	
		PublicKeyWrapper publicKeyWrapper = secretKeyService.getPublicKeyDetail(orderCode);
		if (publicKeyWrapper != null) {
			resp.setData(publicKeyWrapper);
		} else {
			resp.setError(AuthConstant.ERR_PUBLICKEY_NOTFOUND);
		}		
		return resp;
	}
	
	@PreAuthorize("isFullyAuthenticated()")
	@GetMapping("/{id}")
	public @ResponseBody ResponseWrapper orderDetail(@PathVariable Long id){
		ResponseWrapper resp = new ResponseWrapper(true);	
		OrderDetailWrapper ord = orderBookingService.findOrderById(id);
		if (ord != null) {
			resp.setData(ord);
		} else {
			resp.setError(AuthConstant.ERR_ORDER_NOT_FOUND);
		}		
		return resp;
	}
	
	@PreAuthorize("isFullyAuthenticated()")
	@GetMapping("/deliver/{id}")
	public @ResponseBody ResponseWrapper deliverOrderDetail(@PathVariable Long id){
		ResponseWrapper resp = new ResponseWrapper(true);	
		OrderDetailWrapper ord = orderBookingService.findDeliveredOrderById(id);
		if (ord != null) {
			resp.setData(ord);
		} else {
			resp.setError(AuthConstant.ERR_ORDER_NOT_FOUND);
		}		
		return resp;
	}
	
	@PreAuthorize("isFullyAuthenticated()")
	@GetMapping("/code")
	public @ResponseBody ResponseWrapper getOrderDetailByCode(@RequestParam String code){
		ResponseWrapper resp = new ResponseWrapper(true);	
		if ((code != null) && !code.isEmpty()) {
			OrderDetailWrapper ord = orderBookingService.orderDetailByOrderCode(code);
			if (ord != null) {
				resp.setData(ord);
			} else {
				resp.setError(AuthConstant.ERR_ORDER_NOT_FOUND);
			}	
		}
		return resp;
	}
	
	@PreAuthorize("isFullyAuthenticated()")
	@GetMapping("/waybill/mutual-check/{waybillNo}")
	public @ResponseBody ResponseWrapper getOrderDetailByWaybillNo(@PathVariable String waybillNo) {
		ResponseWrapper resp = new ResponseWrapper(true);
		OrderDetailWrapper ord = orderBookingService.orderDetailByWaybillNo(waybillNo);
		if (ord != null) {
			resp.setData(ord);
		} else {
			resp.setError(AuthConstant.ERR_ORDER_NOT_FOUND);
		}
		return resp;
	}
	
    @PreAuthorize("isFullyAuthenticated()")
	@PostMapping("/waybill/mutual-check/{orderCode}")
	public @ResponseBody ResponseWrapper mutualCheck(@PathVariable String orderCode) {
		ResponseWrapper resp = new ResponseWrapper(true);
		boolean result = orderBookingService.partnerMutualCheck(orderCode);
		if (!result) {
			resp.setError(AuthConstant.ERR_ORDER_NOT_FOUND);
		}
		return resp;
	}
    
	@PreAuthorize("isFullyAuthenticated()")
	@GetMapping("/miles/{code}")
	public @ResponseBody ResponseWrapper getMileInfo(@PathVariable String code){
		ResponseWrapper resp = new ResponseWrapper(true);	
		resp.setData(orderBookingService.getMileInfo(code));
		return resp;
	}
	
	@PreAuthorize("isFullyAuthenticated()")
	@GetMapping("/miles/active/{code}")
	public @ResponseBody ResponseWrapper getActiveMileInfo(
			@PathVariable String code){
		ResponseWrapper resp = new ResponseWrapper(true);	
		resp.setData(orderBookingService.getActiveMileInfo(code));
		return resp;
	}
	
	@PreAuthorize("isFullyAuthenticated()")
	@GetMapping("/sorting/miles/{code}")
	public @ResponseBody ResponseWrapper getSortingMileInfo(@PathVariable String code){
		ResponseWrapper resp = new ResponseWrapper(true);	
		resp.setData(orderBookingService.getSortingMileInfo(code));
		return resp;
	}
	
	/**
	 * 
	 * @param code Sorting/Hub code
	 * @param orderCode
	 * @return
	 */
	@PreAuthorize("isFullyAuthenticated()")
	@GetMapping("/contact/{orderCode}")
	public @ResponseBody ResponseWrapper getStopPoints(
			@PathVariable String orderCode,
			@RequestParam(required = false) String code ){
		ResponseWrapper resp = new ResponseWrapper(true);	
		List<Contact> retList = orderBookingService.getStopPoints(orderCode, code);
		if (retList == null) {
			resp.setError(AuthConstant.ERR_ORDER_NOT_FOUND);
		} else {
			resp.setData(retList);
		}
		return resp;
	}
	
	@PreAuthorize("isFullyAuthenticated()")
	@PostMapping("/single")
	public @ResponseBody ResponseWrapper submitOrder(
			@RequestParam(defaultValue = "FO") OrderType orderType,
			@RequestParam(required = false) VehicleType vehicleType,
			@RequestParam(defaultValue = "SMALL_SIZED") ParcelDimension parcelSize,	
			@RequestParam(required = false) Long dSize,	
			@RequestParam(required = false) Long rSize,	
			@RequestParam(required = false) Long cSize,	
			@RequestParam(required = false) Double weight, // kg
			@RequestParam(required = false, defaultValue = "FASHION") GoodsCategory goodsCategory,
			@RequestParam(required = false) Long distance,
			@RequestParam(required = false) Long pickupBoxId,
			@RequestParam(required = false) String pickupHubCode,
			@RequestParam(required = false, defaultValue = "") String pickupPlace,
			@RequestParam String pickupAddress,
			@RequestParam(required = false) Double pickupLat,
			@RequestParam(required = false) Double pickupLng,
			@RequestParam String pickupName,
			@RequestParam String pickupPhoneNumber,
			@RequestParam(required = false) String dropOffHubCode,
			@RequestParam(required = false, defaultValue = "") String dropOffPlace,
			@RequestParam String dropOffAddress,
			@RequestParam(required = false) Double dropOffLat,
			@RequestParam(required = false) Double dropOffLng,
			@RequestParam String dropOffName,
			@RequestParam String dropOffPhoneNumber,
			@RequestParam(required = false) @DateTimeFormat(pattern="dd-MM-yyyy HH:mm") Date preferredPickupTime,
			@RequestParam(required = false, defaultValue = "0") Long codAmount,
			@RequestParam(required = false, defaultValue = "0") Long cashAdvancedAmount,
			@RequestParam(required = false) String offerCode,
			@RequestParam(required = false, defaultValue = "0") Long discount,
			@RequestParam Long paymentMethodId,
			@RequestParam(required = false) Long transactionId,
			@RequestParam(defaultValue = "0") Long shippingFee,
			@RequestParam(required = false, defaultValue = "0") Long codFee,
			@RequestParam(required = false, defaultValue = "0") Long cashAdvancedFee,
			@RequestParam(required = false, defaultValue = "0") Long doorToDoorFee,
			@RequestParam(required = false, defaultValue = "0") Long handleWithCareFee,
			@RequestParam(required = false, defaultValue = "0") Long highValueFee,
			@RequestParam(required = false, defaultValue = "0") Long dangerousFee,
			@RequestParam(required = false, defaultValue = "0") Long smellingFee,
			@RequestParam(required = false, defaultValue = "0") Long pickupAtBoxFee,
			@RequestParam(required = false, defaultValue = "0") Long deliverToBoxFee,
			@RequestParam(defaultValue = "0") Long vat,
			@RequestParam(defaultValue = "0") Long preTotalFee,
			@RequestParam(defaultValue = "0") Long totalFee,
			@RequestParam(required = false) String remark,
			@RequestParam(required = false, defaultValue = "false") Boolean doorToDoor,
			@RequestParam(required = false, defaultValue = "false") Boolean handleWithCare,
			@RequestParam(required = false, defaultValue = "false") Boolean highValue,
			@RequestParam(required = false, defaultValue = "false") Boolean dangerous,
			@RequestParam(required = false, defaultValue = "false") Boolean smelling,
			@RequestParam(required = false) List<String> images,
			@RequestParam(required = false) Long routeId,
			@RequestParam(required = false) Long deliveryLocationId,
			@RequestParam(required = false) String deliveryHubCode){
		ResponseWrapper resp = new ResponseWrapper(true);
		OrderDetailWrapper ord;
		try {
			ord = orderBookingService.submitOrder(
					orderType, vehicleType,
					parcelSize, dSize, rSize, cSize, weight,
					goodsCategory, distance,
					pickupBoxId, pickupHubCode, pickupPlace, pickupAddress, pickupLat, pickupLng, pickupName, pickupPhoneNumber, 
					dropOffHubCode, dropOffPlace, dropOffAddress, dropOffLat, dropOffLng, dropOffName, dropOffPhoneNumber, 
					preferredPickupTime, codAmount, cashAdvancedAmount,  
					offerCode, discount, 
					paymentMethodId, transactionId, 
					shippingFee, codFee, cashAdvancedFee, doorToDoorFee,
					handleWithCareFee, highValueFee, dangerousFee, smellingFee,
					pickupAtBoxFee, deliverToBoxFee,
					preTotalFee, totalFee, vat, remark,
					doorToDoor, handleWithCare, highValue, dangerous, smelling,
					images, routeId, deliveryLocationId, deliveryHubCode);
			if (ord == null) {
				resp.setError(AuthConstant.ERR_ORDER_NOTSUPPORT);
			} else {
				resp.setData(ord);
				// B2CPD-1496: begin
//				this.accountRewardService.onCreateOrder(ord.getId());
				// B2CPD-1496: end
			}
		} catch (OrderException oex) {
			resp.setError(oex.getErrorCode());
		} catch (BoxException bex) {
			resp.setError(bex.getErrorCode());
		} catch (UndeclaredThrowableException e) {
			resp.setError(e.getUndeclaredThrowable().getMessage());
		}
		
		return resp;
	}
	
	/**
	 * Get estimated pricing.
	 */
	@PreAuthorize("isFullyAuthenticated()")
	@GetMapping("/pricing")
	public @ResponseBody ResponseWrapper orderPricing(
			@RequestParam(required = false) String templateName,
			@RequestParam(defaultValue = "0") Long distance,
			@RequestParam(defaultValue = "SMALL_SIZED") ParcelDimension size,
			@RequestParam(required = false) Long dSize,	
			@RequestParam(required = false) Long rSize,	
			@RequestParam(required = false) Long cSize,	
			@RequestParam(required = false) String pickupHubCode,
			@RequestParam(required = false) Double pickupLat,
			@RequestParam(required = false) Double pickupLng,
			@RequestParam(required = false) String pickupLevel1,
			@RequestParam(required = false) String pickupLevel2,
			@RequestParam(required = false) String dropOffHubCode,
			@RequestParam(required = false) Double dropOffLat,
			@RequestParam(required = false) Double dropOffLng,
			@RequestParam(required = false) String dropOffLevel1,
			@RequestParam(required = false) String dropOffLevel2,
			@RequestParam(required = false, defaultValue = "0") Long codAmount,
			@RequestParam(required = false, defaultValue = "0") Long cashAdvancedAmount,
			@RequestParam(required = false, defaultValue = "false") Boolean doorToDoor,
			@RequestParam(required = false) Long goodsPricing,
			@RequestParam(required = false) List<GoodsProperty> goodsProperties){
		ResponseWrapper resp = new ResponseWrapper(true);	
		if (ParcelDimension.BULKY.equals(size) 
				&& (dSize == null || rSize == null || cSize == null)) {
			resp.setError(AuthConstant.ERR_PARCEL_SIZE);
			return resp;
		}
		Map<OrderType, List<PricingWrapper>> pricingList = orderBookingService.estimatePricing(
				templateName,
				distance, size, dSize, rSize, cSize,
				pickupHubCode, pickupLat, pickupLng, pickupLevel1, pickupLevel2,
				dropOffHubCode, dropOffLat, dropOffLng, dropOffLevel1, dropOffLevel2,
				codAmount, cashAdvancedAmount, doorToDoor,
				goodsPricing, goodsProperties);
		resp.setData(pricingList);		
		return resp;
	}	
	
	@PreAuthorize("isFullyAuthenticated()")
	@GetMapping("/fee/cashAdvance")
	public @ResponseBody ResponseWrapper feeCashAdvance(
			@RequestParam Long cashAdvancedAmount){
		ResponseWrapper resp = new ResponseWrapper(true);

		Long fee = orderBookingService.feeCashAdvance(cashAdvancedAmount);
		resp.setData(fee);
		
		return resp;
	}
	

	@PreAuthorize("isFullyAuthenticated()")
	@GetMapping("/fee/cod")
	public @ResponseBody ResponseWrapper feeCod(
			@RequestParam Long codAmount){
		ResponseWrapper resp = new ResponseWrapper(true);
		Long fee = orderBookingService.feeCod(codAmount);
		resp.setData(fee);		
		return resp;
	}
	
	@PreAuthorize("isFullyAuthenticated()")
	@GetMapping("/fee/doorToDoor")
	public @ResponseBody ResponseWrapper feeDoorToDoor(){
		ResponseWrapper resp = new ResponseWrapper(true);

		Long fee = orderBookingService.feeDoorToDoor();
		resp.setData(fee);
		
		return resp;
	}

	/**
	 * List of orders created by this account.
	 * Used by Customer APP (Sender)
	 * @param page
	 * @param size
	 * @return
	 */
	@PreAuthorize("isFullyAuthenticated()")
	@GetMapping("/me")
	public @ResponseBody ResponseWrapper getCreatedOrderList(
		@RequestParam(required = false) OrderType orderType,
		@RequestParam(required = false) List<OrderStatus> orderStatus,
		@RequestParam(defaultValue = "0") int page, 
		@RequestParam(defaultValue = "50") int size) {
		ResponseWrapper resp = new ResponseWrapper(true);		
		List<OrderWrapper> orderList = orderBookingService.getCreatedOrderList(orderType, orderStatus, page, size);
		resp.setData(orderList);
		return resp;
	}
	
	/**
	 * List of orders received by this account
	 * Used by Customer APP (Receiver)
	 * @param page
	 * @param size
	 * @return
	 */
	@PreAuthorize("isFullyAuthenticated()")
	@GetMapping("/deliver")
	public @ResponseBody ResponseWrapper getReceivedOrderList(
		@RequestParam(required = false) OrderType orderType,
		@RequestParam(required = false) List<OrderStatus> orderStatus,
		@RequestParam(defaultValue = "0") int page, 
		@RequestParam(defaultValue = "50") int size) {
		ResponseWrapper resp = new ResponseWrapper(true);		
		List<OrderWrapper> orderList = orderBookingService.getReceivedOrderList(orderType, orderStatus, page, size);
		resp.setData(orderList);
		return resp;
	}	
	
    /**
     * Cancel a specific order
     * @param id
     * @param cancelReason
     * @return
     */
    @PreAuthorize("isFullyAuthenticated()")
	@PostMapping("/cancel/{id}")
	public @ResponseBody ResponseWrapper cancelOrder(
		@PathVariable Long id,
		@RequestParam(required = false) String cancelReason) {
		ResponseWrapper resp = new ResponseWrapper(true);	
		String errorCode = orderBookingService.cancelOrder(id, cancelReason);
		if (errorCode != null) {
			resp.setError(errorCode);
		}
		return resp;
	}
    
    @PreAuthorize("isFullyAuthenticated()")
	@GetMapping("/orderstatus/{id}")
	public @ResponseBody ResponseWrapper getOrderStatusById(@PathVariable Long id){
		ResponseWrapper resp = new ResponseWrapper(true);	
		if (id != null) {
			OrderBooking ord = orderBookingRepo.findOne(id);
			if (ord != null) {
				resp.setData(ord.getOrderStatus());
			} else {
				resp.setError(AuthConstant.ERR_ORDER_NOT_FOUND);
			}	
		}
		return resp;
	}
    
    @PreAuthorize("isFullyAuthenticated()")
   	@GetMapping("/orderstatus/code/{code}")
   	public @ResponseBody ResponseWrapper getOrderStatusByCode(@PathVariable String code){
   		ResponseWrapper resp = new ResponseWrapper(true);	
   		if (!StringUtils.isEmpty(code)) {
   			OrderBooking ord = orderBookingRepo.findByOrderCode(code);
   			if (ord != null) {
   				resp.setData(ord.getOrderStatus());
   			} else {
   				resp.setError(AuthConstant.ERR_ORDER_NOT_FOUND);
   			}	
   		}
   		return resp;
   	}
    
    @PreAuthorize("isFullyAuthenticated()")
	@PostMapping("/waybill/{id}")
	public @ResponseBody ResponseWrapper updateWaybill(
			@PathVariable Long id,
			@RequestParam String waybill){
		ResponseWrapper resp = new ResponseWrapper(true);	
		String retWaybill = orderBookingService.updateWaybill(id, waybill);
		if (retWaybill != null) {
			resp.setData(retWaybill);
		} else {
			resp.setError(AuthConstant.ERR_ORDER_NOT_FOUND);
		}		
		return resp;
	}
    
    /**
     * Add evidence images
     * @param orderCode: Order code or Stamp ID
     * @param images
     * @return
     */
    @PreAuthorize("isFullyAuthenticated()")
	@PostMapping("/evidence/{orderCode}")
	public @ResponseBody ResponseWrapper addEvidenceImages(
			@PathVariable String orderCode,
			@RequestParam List<String> images){
		ResponseWrapper resp = new ResponseWrapper(true);	
		String err = orderBookingService.addEvidenceImages(orderCode, images);
		if (err != null) {
			resp.setError(err);
		}		
		return resp;
	}
    
    /**
     * Add signature images
     * @param orderCode: order code or stamp ID
     * @param images
     * @return
     */
    @PreAuthorize("isFullyAuthenticated()")
	@PostMapping("/signature/{orderCode}")
	public @ResponseBody ResponseWrapper addSignatureImages(
			@PathVariable String orderCode,
			@RequestParam String signature){
		ResponseWrapper resp = new ResponseWrapper(true);	
		String err = orderBookingService.addSignature(orderCode, signature);
		if (err != null) {
			resp.setError(err);
		}
		return resp;
	}
    
    
    /**
     * Add locker images
     * @param orderCode Order code or stamp ID
     * @param images
     * @return
     */
    //@PreAuthorize("isFullyAuthenticated()")
	@PostMapping("/locker/{orderCode}")
	public @ResponseBody ResponseWrapper addLockerImages(
			@PathVariable String orderCode,
			@RequestParam List<String> images){
		ResponseWrapper resp = new ResponseWrapper(true);	
		String err = orderBookingService.addLockerImages(orderCode, images);
		if (err != null) {
			resp.setError(err);
		}		
		return resp;
	}
	
	@PreAuthorize("isFullyAuthenticated()")
	@GetMapping("/partnerWaybill")
	public @ResponseBody ResponseWrapper getPartnerWaybill(){
		ResponseWrapper resp = new ResponseWrapper(true);	
		List<OrderWaybillWrapper> orders = orderBookingService.getOrderListWithWayBill();
		resp.setData(orders);
		return resp;
	}
	
	@PreAuthorize("isFullyAuthenticated()")
	@RequestMapping(value = "/waybill/speedlink/updateStatus", produces = "application/json", method = RequestMethod.POST)
	public @ResponseBody ResponseWrapper updateOrderPartnerWaybill(@RequestBody List<OrderWaybillStatusWrapper> orders){
		ResponseWrapper resp = new ResponseWrapper(true);	
		orderBookingService.updateOrdersPartnerWaybill(orders);
		return resp;
	}
	
	@PreAuthorize("isFullyAuthenticated()")
	@RequestMapping(value = "/waybill/createOrders", produces = "application/json", method = RequestMethod.POST)
	public @ResponseBody ResponseWrapper createOrdersPartnerWaybill(@RequestBody List<OrderWaybillWrapper> ordersWaybill){
		ResponseWrapper resp = new ResponseWrapper(true);	
		resp.setData(orderBookingService.createOrdersPartnerWaybill(ordersWaybill));
		return resp;
	}
	
	// DROP_OFF_BOX_BOOKING begin
	@PostMapping("/drop-off/scan")
	public @ResponseBody ResponseWrapper scan(
//			@RequestParam(required=false) String serviceId,
			@RequestParam String hubCode,
			@RequestParam String waybill,
			@RequestParam OrderType orderType,
			@RequestParam(required=false, defaultValue = "SMALL_SIZED") ParcelDimension parcelSize,
			@RequestParam(required=false) String firstWaybill,
			@RequestParam(required=false) String boxCode) throws OrderException, BoxException{
		ResponseWrapper resp = new ResponseWrapper(true);
		try {
			resp.setData(this.bookingService.createBoxBookingOrderForPartner(waybill, hubCode, orderType, firstWaybill, boxCode));
		} catch (OrderException oEx) {
			resp.setError(oEx.getErrorCode());
		} catch (BoxException bEx) {
			resp.setError(bEx.getErrorCode());
		} catch (UndeclaredThrowableException e) {
			resp.setError(e.getUndeclaredThrowable().getMessage());
		}
		return resp;
	}
	
//	@PreAuthorize("isFullyAuthenticated()")
//	@PostMapping("/return/scan")
//	public @ResponseBody ResponseWrapper submitDropOffBooking(
////			@RequestParam(required=false) String serviceId,
//			@RequestParam String hubCode,
//			@RequestParam String waybill,
//			@RequestParam OrderType orderType,
//			@RequestParam(required=false, defaultValue = "SMALL_SIZED") ParcelDimension parcelSize,
//			@RequestParam(required=false) String firstWaybill,
//			@RequestParam(required=false) String boxCode) throws OrderException, BoxException{
//		ResponseWrapper resp = new ResponseWrapper(true);
//		try {
//			resp.setData(this.bookingService.createBoxBookingOrderForPartner(waybill, hubCode, orderType, firstWaybill, boxCode));
//		} catch (OrderException oEx) {
//			resp.setError(oEx.getErrorCode());
//		} catch (BoxException bEx) {
//			resp.setError(bEx.getErrorCode());
//		} catch (UndeclaredThrowableException e) {
//			resp.setError(e.getUndeclaredThrowable().getMessage());
//		}
//		return resp;
//	}
	// DROP_OFF_BOX_BOOKING end
	
	@Autowired
	AppInfoRepo appInfoRepo;
	
	@GetMapping("/instant-booking/users")
	public @ResponseBody ResponseWrapper checkInstantBookingUsers(@RequestParam String phoneNumber,
			@RequestParam(required = false) String hubCode) {
		logger.info("checkInstantBookingUsers:: phoneNumber {} - hubCode {}", phoneNumber, hubCode);
		ResponseWrapper resp = new ResponseWrapper(true);
		ExternalUsers user = null;
		List<ExternalUsers> usersByPhoneNumber = this.externalUsersRepo.findByPhoneNumber(phoneNumber);
		if(usersByPhoneNumber != null && !usersByPhoneNumber.isEmpty()) {
			user = usersByPhoneNumber.get(0);
			resp.setData(user);
		}
		
		AppInfo info = appInfoRepo.findByAppName("SYSTEM");
		if(info != null) {
			Boolean skip = info.getSkipCheckCustomerInstantOrder();
			String hubCodesStr = info.getSkipCheckCustomerHubCodes();
			logger.info("checkInstantBookingUsers:: skip {} - hubCodesStr {}", skip, hubCodesStr);
			if(skip != null && skip) {
				boolean skipCheckHub = false;
				if(hubCodesStr != null && !hubCodesStr.isEmpty()) {
					String[] hubCodesArr = hubCodesStr.split(",");
					List<String> hubCodes = new ArrayList<>(Arrays.asList(hubCodesArr));
					if(hubCodes.contains(hubCode)) {
						skipCheckHub = true;
					}
				}
		        
				if(user == null && skipCheckHub) {
					user = new ExternalUsers();
					user.setPhoneNumber(phoneNumber);
					user.setFullName(phoneNumber);
					user.setEmail("");
					user.setUserStatus(true);
					user.setServiceId("");
				}
				resp.setData(user);
//				return resp;
			}
		}
		
		if(user == null) {
			resp.setError(AuthConstant.ERR_ACCOUNT_NOTFOUND);
		}
		return resp;
	}
	
	@PostMapping("/instant-booking")
	public @ResponseBody ResponseWrapper submitInstantOrderBooking(
			@RequestParam(defaultValue = "INSTANT_ORDER_BOX_BOOKING") OrderType orderType,
			@RequestParam String hubCode,
			@RequestParam(required=false) String senderName,
			@RequestParam(required=false) String senderPhone,
			@RequestParam String receiverName,
			@RequestParam String receiverPhone,
			@RequestParam String receiverEmail,
			@RequestParam BoxSize boxSize,
			@RequestParam(required = false, defaultValue = "true") Boolean availableBooking) {
		ResponseWrapper resp = new ResponseWrapper(true);
		ExternalInstantBoxBookingWrapper ord;
		try {
			ord = bookingService.createInstantBooking(hubCode, senderName, senderPhone, 
					receiverName, receiverPhone, receiverEmail, boxSize, availableBooking);
			if (ord == null) {
				resp.setError(AuthConstant.ERR_ORDER_NOTSUPPORT);
			} else {
				resp.setData(ord);
			}
		} catch (OrderException oex) {
			resp.setError(oex.getErrorCode());
		} catch (UndeclaredThrowableException e) {
			resp.setError(e.getUndeclaredThrowable().getMessage());
		}
		
		return resp;
	}
	
	@GetMapping("/instant-booking/available")
	public @ResponseBody ResponseWrapper availableInstantBooking(@RequestParam String hubCode) {
		ResponseWrapper resp = new ResponseWrapper(true);
		try {
			boolean ret = bookingService.availableInstantOrderBooking(hubCode);
			resp.setData(ret);
		} catch (OrderException oex) {
			resp.setError(oex.getErrorCode());
		} catch (UndeclaredThrowableException e) {
			resp.setError(e.getUndeclaredThrowable().getMessage());
		}
		
		return resp;
	}
	
	@GetMapping("/instant-booking/exceed-quota-pricing")
	public @ResponseBody ResponseWrapper exceedQuotaPricinng(@RequestParam String hubCode) {
		ResponseWrapper resp = new ResponseWrapper(true);
		try {
			Long ret = bookingService.exceedQuotaPricing(hubCode);
			resp.setData(ret);
		} catch (OrderException oex) {
			resp.setError(oex.getErrorCode());
		} catch (UndeclaredThrowableException e) {
			resp.setError(e.getUndeclaredThrowable().getMessage());
		}
		
		return resp;
	}
}