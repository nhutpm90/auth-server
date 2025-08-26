package com.ilogic.microservices.auth.api;

import java.lang.reflect.UndeclaredThrowableException;
import java.util.Date;
import java.util.List;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

import com.ilogic.microservices.ResponseWrapper;
import com.ilogic.microservices.auth.model.Capacity;
import com.ilogic.microservices.auth.model.JobType;
import com.ilogic.microservices.auth.model.Role;
import com.ilogic.microservices.auth.model.SortingOperation;
import com.ilogic.microservices.auth.model.VehicleType;
import com.ilogic.microservices.auth.model.external.ExternalOrderPartial;
import com.ilogic.microservices.auth.model.external.wrapper.ExternalOrderPartialWrapper;
import com.ilogic.microservices.auth.model.order.OrderBooking;
import com.ilogic.microservices.auth.model.payment.PaymentType;
import com.ilogic.microservices.auth.model.wrapper.DriverWrapper;
import com.ilogic.microservices.auth.model.wrapper.OrderDetailWrapper;
import com.ilogic.microservices.auth.model.wrapper.OrderWrapper;
import com.ilogic.microservices.auth.repo.externalorder.ExternalOrderPartialRepo;
import com.ilogic.microservices.auth.repo.order.OrderBookingRepo;
import com.ilogic.microservices.auth.service.BoxTokenService;
import com.ilogic.microservices.auth.service.DriverService;
import com.ilogic.microservices.auth.service.OrderBookingService;
import com.ilogic.microservices.auth.service.exception.BoxException;
import com.ilogic.microservices.auth.service.exception.OrderException;
import com.ilogic.microservices.auth.service.externalorder.ExternalPartnerApiService;
import com.ilogic.microservices.auth.service.payment.PaymentTransactionService;
import com.ilogic.microservices.auth.service.stamp.StampService;
import com.ilogic.microservices.auth.util.AuthConstant;
import com.ilogic.microservices.auth.util.SecurityUtil;
import com.ilogic.microservices.model.order.OrderStatus;
import com.ilogic.microservices.model.order.OrderType;

@RestController
@RequestMapping("/driver")
public class DriverApi {

	private static Logger logger = LoggerFactory.getLogger(DriverApi.class);
	
	@Autowired
	private DriverService driverService;	
	@Autowired
	private StampService stampService;
	@Autowired
	private OrderBookingService orderBookingService;
	@Autowired
	private OrderBookingRepo orderBookingRepo;
	@Autowired
	private BoxTokenService boxTokenService;
	@Autowired
	private PaymentTransactionService payTransService;	

	@Autowired
	private ExternalPartnerApiService externalPartnerApiService;
	
	@Autowired
	private ExternalOrderPartialRepo externalOrderParcelRepo;
	
	@PreAuthorize("hasRole('DRIVER') or hasRole('DRIVER_STAFF')")
	@PostMapping("/info")
	public @ResponseBody ResponseWrapper updateDriverInfo(
		@RequestParam(required = false) String imgProfile,
		@RequestParam String fullName,
		@RequestParam(required = false) String phoneNumber,
		@RequestParam(required = false) String email,
		@RequestParam(required = false) @DateTimeFormat(pattern="dd-MM-yyyy") Date dateOfBirth,
		@RequestParam(required = false, defaultValue = "J_STUDENT") JobType jobType,
		@RequestParam String pin,
		@RequestParam(required = false) String imgFrontPin,
		@RequestParam(required = false) String imgBackPin,
		@RequestParam(required = false) String imgFrontDrivingLicence,
		@RequestParam(required = false) String imgBackDrivingLicence,
		@RequestParam(defaultValue = "V_MOTO") VehicleType vehicleType,
		@RequestParam(required = false, defaultValue = "C_UPTO10KG") Capacity capacity,
		@RequestParam String plateNumber,
		@RequestParam(required = false) String imgFrontRegistrationCard,
		@RequestParam(required = false) String imgBackRegistrationCard,
		@RequestParam(required = false) String imgPlateNumber,
		@RequestParam(required = false) String imgVehicle) {
		ResponseWrapper resp = new ResponseWrapper(true);
		
		Map<String, Object> drvInfo = driverService.saveInfo(imgProfile, fullName, 
				phoneNumber, email,
				dateOfBirth, jobType,
				pin, imgFrontPin, imgBackPin, imgFrontDrivingLicence, imgBackDrivingLicence,
				vehicleType, capacity, plateNumber, 
				imgFrontRegistrationCard, imgBackRegistrationCard, imgPlateNumber, imgVehicle);
		if (drvInfo == null) {
			resp.setError(AuthConstant.ERR_ACCOUNT_NOTFOUND);
		} else {
			resp.setData(drvInfo);
		}
		return resp;
	}
	
	@PreAuthorize("hasRole('DRIVER') or hasRole('DRIVER_STAFF') or hasRole('LINEHAUL_STAFF') or hasRole('SHUTTLE_STAFF') or hasRole('STATION_STAFF')")
	@GetMapping("/me")
	public @ResponseBody ResponseWrapper getMe() {
		ResponseWrapper resp = new ResponseWrapper(true);
		Map<String, Object> drvInfo = driverService.findMe();
		if (drvInfo == null) {
			resp.setError(AuthConstant.ERR_ACCOUNT_NOTFOUND);
		} else {
			resp.setData(drvInfo);
		}
		return resp;
	}
	
	@PreAuthorize("isFullyAuthenticated()")
	@GetMapping("/{username}")
	public @ResponseBody ResponseWrapper getDriverInfo(@PathVariable String username) {
		ResponseWrapper resp = new ResponseWrapper(true);
		try {
			DriverWrapper data = driverService.getDriverInfo(username);				
			resp.setData(data);
		} catch (UsernameNotFoundException ex) {
			resp.setError(AuthConstant.ERR_USERNAME_NOTFOUND);
		}
		return resp;
	}
	
	@PreAuthorize("hasRole('DRIVER') or hasRole('DRIVER_STAFF')")
	@PostMapping("/online")
	public @ResponseBody ResponseWrapper setOnline() {
		ResponseWrapper resp = new ResponseWrapper(true);
		driverService.readyToDrive();
		return resp;
	}
	
	@PreAuthorize("hasRole('DRIVER') or hasRole('DRIVER_STAFF')")
	@PostMapping("/offline")
	public @ResponseBody ResponseWrapper setOffline() {
		ResponseWrapper resp = new ResponseWrapper(true);
		driverService.unavailable();
		return resp;
	}
	
	/**
	 * Get list of orders assigned to this account
	 * @param status
	 * @param page
	 * @param size
	 * @return
	 */
	@PreAuthorize("hasRole('DRIVER') or hasRole('DRIVER_STAFF') or hasRole('SHUTTLE_STAFF') or hasRole('LINEHAUL_STAFF') or hasRole('SORTING_STAFF') or hasRole('STATION_STAFF')")
	@GetMapping("/orders")
	public @ResponseBody ResponseWrapper getAssignedOrderList(
		@RequestParam(required = false) List<OrderStatus> statusList,
		@RequestParam(required = false) Role role,
		@RequestParam(required = false) Boolean operating,
		@RequestParam(defaultValue = "0") int page, 
		@RequestParam(defaultValue = "50") int size) {
		ResponseWrapper resp = new ResponseWrapper(true);
		List<OrderWrapper> orderList = 
				orderBookingService.getAssignedOrderList(statusList, role, operating, page, size);
		resp.setData(orderList);
		return resp;
	}
	
	@PreAuthorize("hasRole('DRIVER') or hasRole('DRIVER_STAFF') or hasRole('SHUTTLE_STAFF') or hasRole('LINEHAUL_STAFF') or hasRole('SORTING_STAFF') or hasRole('STATION_STAFF')")
	@GetMapping("/orders/{id}")
	public @ResponseBody ResponseWrapper orderDetail(@PathVariable Long id,
			@RequestParam(required = false) Long mileInfoId){
		ResponseWrapper resp = new ResponseWrapper(true);	
		OrderDetailWrapper ord = orderBookingService.getAssignedOrder(id, mileInfoId);
		if (ord != null) {
			resp.setData(ord);
		} else {
			resp.setError(AuthConstant.ERR_ORDER_NOT_FOUND);
		}		
		return resp;
	}
	
	/**
	 * Change order status
	 * 
	 * @param id
	 * @param status
	 * @param collectFee Collected fee from Sender/Receiver
	 * @return
	 */
	@PreAuthorize("hasRole('DRIVER') or hasRole('DRIVER_STAFF') or hasRole('LINEHAUL_STAFF') or hasRole('SORTING_STAFF') or hasRole('STATION_STAFF')")
	@PostMapping("/orders/{id}")
	public @ResponseBody ResponseWrapper changeStatusById(
		@PathVariable Long id,
		@RequestParam(defaultValue = "FO_ACCEPTED") OrderStatus status,
		@RequestParam(required = false, defaultValue = "false") boolean collectFee,
		@RequestParam(required = false, defaultValue = "false") boolean collectCod,
		@RequestParam(required = false) PaymentType paymentType,
		@RequestParam(required = false) String note,
		@RequestParam(required = false) Role role,
		@RequestParam(required = false) Double lat,
		@RequestParam(required = false) Double lng) {
		ResponseWrapper resp = new ResponseWrapper(true);
		if (orderBookingService.canMakeChange(status, role)) {	
			resp = this.updateOrderStatus(resp, id, status, role,
					collectFee, collectCod, paymentType, 
					note, lat, lng);
		} else {
			resp.setError(AuthConstant.ERR_NOPERMISSION);
		}
		return resp;
	}	
	
	@PreAuthorize("hasRole('DRIVER') or hasRole('DRIVER_STAFF') or hasRole('SHUTTLE_STAFF') or hasRole('LINEHAUL_STAFF') or hasRole('SORTING_STAFF') or hasRole('STATION_STAFF')")
	@PostMapping("/orders/code/{code}")
	public @ResponseBody ResponseWrapper changeStatusByCode(
		@PathVariable String code,
		@RequestParam(defaultValue = "FO_ACCEPTED") OrderStatus status,
		@RequestParam(required = false, defaultValue = "false") boolean collectFee,
		@RequestParam(required = false, defaultValue = "false") boolean collectCod,
		@RequestParam(required = false) PaymentType paymentType,
		@RequestParam(required = false) String note,
		@RequestParam(required = false) Role role,
		@RequestParam(required = false) Double lat,
		@RequestParam(required = false) Double lng) {
		ResponseWrapper resp = new ResponseWrapper(true);
		if (orderBookingService.canMakeChange(status, role)) {	
			OrderDetailWrapper ord = orderBookingService.orderDetailByOrderCode(code);
			resp = this.updateOrderStatus(resp, ord.getId(), status, role,
					collectFee, collectCod, paymentType, note, lat, lng);
		} else {
			resp.setError(AuthConstant.ERR_NOPERMISSION);
		}
		return resp;
	}
	
	//@PreAuthorize("hasRole('DRIVER') or hasRole('DRIVER_STAFF') or hasRole('SHUTTLE_STAFF') or hasRole('LINEHAUL_STAFF') or hasRole('SORTING_STAFF') or hasRole('STATION_STAFF')")
	@PreAuthorize("isFullyAuthenticated()")
	@GetMapping("/orders/code")
	public @ResponseBody ResponseWrapper getOrderCode(
		@RequestParam String stamp) {
		ResponseWrapper resp = new ResponseWrapper(true);		
		resp.setData(stampService.retrieveOrderCode(stamp));
		return resp;
	}
	
	@PreAuthorize("hasRole('LINEHAUL_STAFF') or hasRole('SORTING_STAFF') or hasRole('STATION_STAFF')")
	@GetMapping("/linehaul/orders/{code}")
	public @ResponseBody ResponseWrapper getLinehaulOrderList(
		@PathVariable String code,
		@RequestParam SortingOperation operation,
		@RequestParam(defaultValue = "0") int page, 
		@RequestParam(defaultValue = "50") int size) {
		ResponseWrapper resp = new ResponseWrapper(true);
		List<OrderWrapper> orderList = 
				orderBookingService.getLinehaulOrderList(code, operation, page, size);
		resp.setData(orderList);
		return resp;
	}
	
	@PreAuthorize("hasRole('LINEHAUL_STAFF') or hasRole('SORTING_STAFF') or hasRole('STATION_STAFF')")
	@PostMapping("/vendor/payment")
	public @ResponseBody ResponseWrapper payVendor(
		@RequestParam String vendor,
		@RequestParam Long amount,
		@RequestParam(required = false) String orderInfo) {
		ResponseWrapper resp = new ResponseWrapper(true);		
		resp.setData(payTransService.payVendor(vendor, amount, orderInfo));
		return resp;
	}
	
	@PreAuthorize("hasRole('DRIVER') or hasRole('DRIVER_STAFF') or hasRole('LINEHAUL_STAFF') or hasRole('SORTING_STAFF') or hasRole('STATION_STAFF')")
	@PostMapping("/orders/list")
	public @ResponseBody ResponseWrapper changeStatusList(
		@RequestParam List<Long> idList,
		@RequestParam(defaultValue = "SO_WITH_LINEHAUL") OrderStatus status,
		@RequestParam(required = false) Role role,
		@RequestParam(required = false) Double lat,
		@RequestParam(required = false) Double lng) {
		ResponseWrapper resp = new ResponseWrapper(true);
		if (orderBookingService.canMakeChange(status, role)) {
			for (Long id : idList){
				resp = this.updateOrderStatus(resp, id, status, role,
						false, false, null, "", lat, lng);
			}			
		} else {
			resp.setError(AuthConstant.ERR_NOPERMISSION);
		}
		return resp;
	}
	
	private ResponseWrapper updateOrderStatus(ResponseWrapper resp,
			Long orderId, OrderStatus status, Role assigneeRole,
			boolean collectFee, boolean collectCod, PaymentType paymentType,
			String note, Double lat, Double lng) {
		return this.updateOrderStatus(resp, orderId, status, assigneeRole, 
				collectFee, collectCod, paymentType, note, lat, lng, null);
	}
	
	private void updateExternalOrderParcels(List<ExternalOrderPartialWrapper> parcels) {
		try {
			if(parcels != null && !parcels.isEmpty()) {
				logger.info("updateExternalOrderParcels:: parcels:: size {}", parcels.size());
				for(ExternalOrderPartialWrapper parcel : parcels) {
					try {
						logger.info("updateExternalOrderParcels:: parcel:: id {} - name {} - quantity {}", 
								parcel.getId(), parcel.getName(), parcel.getQuantity());
						ExternalOrderPartial externalOrderPartial = externalOrderParcelRepo.findOne(parcel.getId());
						if(externalOrderPartial != null) {
							externalOrderPartial.setQuantity(parcel.getQuantity());
//							externalOrderPartial.setOrderStatus(parcel.getOrderStatus());
							externalOrderParcelRepo.save(externalOrderPartial);
						}
					} catch(Exception ex) {
						logger.error("updateExternalOrderParcels:: error {}", ex.getMessage());
					}
				}
			} else {
				logger.info("updateExternalOrderParcels:: empty parcels");
			}
		} catch(Exception ex) {
			logger.error("updateExternalOrderParcels:: error {}", ex.getMessage());
		}
	}
	
	public ResponseWrapper updateOrderStatus(ResponseWrapper resp,
			Long orderId, OrderStatus status, Role assigneeRole,
			boolean collectFee, boolean collectCod, PaymentType paymentType,
			String note, Double lat, Double lng, List<ExternalOrderPartialWrapper> parcels) {
		String userName = SecurityUtil.getCurrentUserName();
		// po-order begin
		OrderBooking orderBooking = this.orderBookingRepo.findOne(orderId);
		if(orderBooking.getOrderType() == OrderType.PO) {
			logger.info("updateOrderStatus:: username {} - status {}", userName, status);
			orderBooking.setOrderStatus(status);
			orderBooking.setNote(note);
			
			this.orderBookingRepo.save(orderBooking);
			resp.setData(status);
			this.updateExternalOrderParcels(parcels);
			
			String serviceId = orderBooking.getCreatedBy();
			String orderCode = orderBooking.getOrderCode();
			String trackingNumber = orderBooking.getPartnerWaybill();
			OrderStatus orderStatus = status;
			
			this.externalPartnerApiService.triggerPartnerApi(
					serviceId, orderCode, trackingNumber, orderStatus, null, null, false);
			return resp;
		}
		// po-order end
		String errCode = null;
		switch (status) {
			case FO_REJECTED_BY_SHIPPER:
			case SO_REJECTED_BY_SHIPPER: 
			case EO_REJECTED_BY_SHIPPER:// Rejected by driver
				errCode = orderBookingService.updateBlackList(orderId, userName);
				break;
			case FO_ACCEPTED:
				// iLogic Driver staff can accept multiple orders
				if (Role.ROLE_DRIVER.equals(assigneeRole)) {
					// Accepted/In-delivery FO
					long count = orderBookingService.countOrdersByShipper(userName);
					if (count > 0) {
						resp.setError(AuthConstant.ERR_FOORDER_INPROCESS);
						String rmv = orderBookingService.removeShipper(orderId, userName, status);
						if (StringUtils.isEmpty(rmv)) {
							resp.setError(AuthConstant.ERR_FOORDER_ACCEPTED);
						}
						return resp;
					}
				}
				errCode = orderBookingService.changeOrderStatus(
						orderId, status, 
						userName, assigneeRole,
						userName, note, 
						collectFee, collectCod, paymentType, lat, lng, false);
				break;
			case SO_PICKUP_ACCEPTED:
			case EO_PICKUP_ACCEPTED:
				errCode = orderBookingService.changeOrderStatus(
						orderId, status, userName, assigneeRole, userName, note, 
						collectFee, collectCod, paymentType, lat, lng, false);
				if (StringUtils.isEmpty(errCode)) {
					boxTokenService.associatePickupBoxToken(orderId, userName);
				}
				break;
			case FO_DELIVERED:
			case SO_DELIVERED:
			case EO_DELIVERED:
				errCode = orderBookingService.changeOrderStatus(
						orderId, status, userName, assigneeRole, userName, note, 
						collectFee, collectCod, paymentType, lat, lng, true);	
				break;
			default:					
				errCode = orderBookingService.changeOrderStatus(
						orderId, status, userName, assigneeRole, userName, note, 
						collectFee, collectCod, paymentType, lat, lng, false);	
				break;
		}
		if (errCode != null) { // Failed to change order status
			resp.setError(errCode);
		} else {
			resp.setData(status);
		}
		return resp;
	}
	
	@PreAuthorize("hasRole('DRIVER') or hasRole('DRIVER_STAFF')")
	@PostMapping("/box/reserve")
	public @ResponseBody ResponseWrapper reserveBox(
		@RequestParam String orderCode) {
		ResponseWrapper resp = new ResponseWrapper(true);
		try {
			orderBookingService.reserveDropoffBoxForOrder(orderCode);
		} catch (BoxException bex){
			resp.setError(bex.getErrorCode());
		} catch (OrderException oex){
			resp.setError(oex.getErrorCode());
		} catch (UndeclaredThrowableException e) {
			resp.setError(e.getUndeclaredThrowable().getMessage());
		}
		return resp;
	}
}