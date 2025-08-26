package com.ilogic.microservices.auth.api;

import java.lang.reflect.UndeclaredThrowableException;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

import com.google.gson.Gson;
import com.ilogic.microservices.ResponseWrapper;
import com.ilogic.microservices.auth.model.Role;
import com.ilogic.microservices.auth.model.common.SortingOption;
import com.ilogic.microservices.auth.model.external.wrapper.ExternalDGWOrderPartialWrapper;
import com.ilogic.microservices.auth.model.external.wrapper.ExternalOrderPartialWrapper;
import com.ilogic.microservices.auth.model.external.wrapper.ExternalPODGWRequestWrapper;
import com.ilogic.microservices.auth.model.external.wrapper.ExternalPORequestWrapper;
import com.ilogic.microservices.auth.model.order.GoodsCategory;
import com.ilogic.microservices.auth.model.order.ParcelDimension;
import com.ilogic.microservices.auth.service.exception.BoxException;
import com.ilogic.microservices.auth.service.exception.OrderException;
import com.ilogic.microservices.auth.service.external.ExternalDeliveryService;
import com.ilogic.microservices.auth.service.externalapikey.ExternalApiKeyService;
import com.ilogic.microservices.auth.service.externalorder.ExternalOrderBookingService;
import com.ilogic.microservices.model.order.OrderStatus;
import com.ilogic.microservices.model.order.OrderType;

@RestController
@RequestMapping(value = "/api/v1/delivery")
public class ExternalDeliveryApi {
	
	private static Logger logger = LoggerFactory.getLogger(ExternalDeliveryApi.class);
	
	@Autowired
	ExternalApiKeyService externalApiKeyService;
	
	@Autowired
	ExternalDeliveryService externalDeliveryService;
	
	@Autowired
	ExternalOrderBookingService externalOrderBookingService;	
	
	@Autowired
	DriverApi driverApi;
	
	@Autowired
	Gson gs;
	
	@PostMapping("/submit-order")
	public @ResponseBody ResponseWrapper deliverSPToBoxOrder(
			@RequestHeader(value="ilogic-api-key") String apiKey,
			@RequestParam(required=false) String trackingCode,
			@RequestParam String waybillNo,
			@RequestParam(defaultValue = "SMALL_SIZED") ParcelDimension parcelSize,
			@RequestParam(required=false, defaultValue = "FASHION") GoodsCategory parcelCategory,
			@RequestParam(required=false) String consigneeName, 
			@RequestParam String consigneePhone,
			@RequestParam(required=false) String consigneeEmail, 
			@RequestParam(required=false) String partnerName, 
			@RequestParam(required=false) String partnerPhone,
			@RequestParam(required=false) String partnerCode,
			@RequestParam String pickupHubCode,
			@RequestParam String dropoffHubCode,
			@RequestParam(required=false) String remark) {
		ResponseWrapper resp = new ResponseWrapper(true);
		try {
			resp.setData(externalDeliveryService.deliverSPToBoxOrder(apiKey, trackingCode, waybillNo, 
					parcelSize, parcelCategory,
					consigneeName, consigneePhone, consigneeEmail,
					partnerName, partnerPhone, partnerCode,
					pickupHubCode, dropoffHubCode, remark));
		} catch (OrderException oEx) {
			resp.setError(oEx.getErrorCode());
		} catch (UndeclaredThrowableException e) {
			resp.setError(e.getUndeclaredThrowable().getMessage());
		}
		return resp;
	}
	
	@PostMapping("/dropoff-info/{orderCode}")
	public @ResponseBody ResponseWrapper updateConsigneeInfo(
			@RequestHeader(value="ilogic-api-key") String apiKey,
			@PathVariable("orderCode") String orderCode,
			@RequestParam(required=false) String consigneeName, 
			@RequestParam String consigneePhone,
			@RequestParam(required=false) String consigneeEmail ) {
		ResponseWrapper resp = new ResponseWrapper(true);
		try {		
			resp.setData(externalOrderBookingService.updateConsigneeInfo(
					apiKey, orderCode, consigneeName, consigneePhone, consigneeEmail));
		} catch (OrderException oEx) {
			resp.setError(oEx.getErrorCode());
		} catch (UndeclaredThrowableException e) {
			resp.setError(e.getUndeclaredThrowable().getMessage());
		}
		return resp;
	}
	
	@GetMapping("/detail/{orderCode}")
	public @ResponseBody ResponseWrapper getOrderDetail(
			@RequestHeader(value="ilogic-api-key") String apiKey,
			@PathVariable("orderCode") String orderCode){
		ResponseWrapper resp = new ResponseWrapper(true);
		try {		
			resp.setData(externalDeliveryService.getOrderDetail(apiKey, orderCode));
		} catch (OrderException oex){
			resp.setError(oex.getErrorCode());
		} catch (UndeclaredThrowableException e) {
			resp.setError(e.getUndeclaredThrowable().getMessage());
		}
		return resp;
	}
	
	@PostMapping("/reserve-box/{orderCode}")
	public @ResponseBody ResponseWrapper reserveBox(
			@RequestHeader(value="ilogic-api-key") String apiKey,
			@PathVariable("orderCode") String orderCode){
		ResponseWrapper resp = new ResponseWrapper(true);
		try {		
			externalDeliveryService.reserveBox(apiKey, orderCode);
		} catch (BoxException bex){
			resp.setError(bex.getErrorCode());
		} catch (OrderException oex){
			resp.setError(oex.getErrorCode());
		} catch (UndeclaredThrowableException e) {
			resp.setError(e.getUndeclaredThrowable().getMessage());
		}
		return resp;
	}
	
	@GetMapping("/filter")
	public @ResponseBody ResponseWrapper filterOrders(
			@RequestHeader(value="ilogic-api-key") String apiKey,
			@RequestParam(required = false) List<String> orderCodes,
			@RequestParam(required = false) List<OrderType> orderTypes,
			@RequestParam(required = false) List<OrderStatus> statuses,
			@RequestParam(required = false) String keyword,
			@RequestParam(required = false) SortingOption sortingOption,
			@RequestParam(defaultValue = "0") int page,
			@RequestParam(defaultValue = "50") int size){
		ResponseWrapper resp = new ResponseWrapper(true);
		resp.setData(externalOrderBookingService.filterOrdersByApiKey(
					apiKey, orderCodes, orderTypes, statuses, 
					keyword, sortingOption,
					page, size));
		return resp;
	}

	// po-order begin
//	@PostMapping("/po-order/single")
//	public @ResponseBody ResponseWrapper singlePoOrder(
//			@RequestHeader(value="ilogic-api-key") String apiKey,
//			@RequestParam(required=false) String waybillNo,
//			@RequestParam(required=false, defaultValue = "SMALL_SIZED") ParcelDimension parcelSize,
//			@RequestParam(required=false, defaultValue = "FASHION") GoodsCategory parcelCategory,
//			@RequestParam(required=false) String consigneeName, 
//			@RequestParam String consigneePhone,
//			@RequestParam(required=false) String consigneeEmail,
//			@RequestParam String dropOffAddress,
//			@RequestParam(required=false) String partnerHubCode,
//			@RequestParam(required = false, defaultValue = "0") Long codAmount) {
//		logger.info("single poOrder:: apiKey {} - waybillNo {} - parcelSize {} - parcelCategory {} - consigneeName {} - consigneePhone {} - consigneeEmail {} - partnerHubCode {}",
//				apiKey, waybillNo, parcelSize, parcelCategory, consigneeName, consigneePhone, consigneeEmail, partnerHubCode);
//		ResponseWrapper resp = new ResponseWrapper(true);
//		try {
//			resp.setData(externalDeliveryService.poOrder(
//					apiKey, waybillNo, parcelSize, parcelCategory,
//					consigneeName, consigneePhone, consigneeEmail, 
//					dropOffAddress, partnerHubCode, codAmount, null));
//		} catch (OrderException oEx) {
//			resp.setError(oEx.getErrorCode());
//		} catch (UndeclaredThrowableException e) {
//			resp.setError(e.getUndeclaredThrowable().getMessage());
//		}
//		return resp;
//	}
	
//	@PostMapping("/po-order")
//	public @ResponseBody ResponseWrapper poOrder(
//			@RequestHeader(value="ilogic-api-key") String apiKey,
//			@RequestParam(required=false) String waybillNo,
//			@RequestParam(required=false, defaultValue = "SMALL_SIZED") ParcelDimension parcelSize,
//			@RequestParam(required=false, defaultValue = "FASHION") GoodsCategory parcelCategory,
//			@RequestParam(required=false) String consigneeName, 
//			@RequestParam String consigneePhone,
//			@RequestParam(required=false) String consigneeEmail,
//			@RequestParam String dropOffAddress,
//			@RequestParam(required=false) String partnerHubCode,
//			@RequestParam(required = false, defaultValue = "0") Long codAmount,
//			@RequestBody(required = false) List<ExternalOrderPartialWrapper> parcels) {
//		logger.info("poOrder:: apiKey {} - waybillNo {} - parcelSize {} - parcelCategory {} - consigneeName {} - consigneePhone {} - consigneeEmail {} - partnerHubCode {} - parcels {}",
//				apiKey, waybillNo, parcelSize, parcelCategory, consigneeName, consigneePhone, consigneeEmail, partnerHubCode, this.gs.toJson(parcels));
//		ResponseWrapper resp = new ResponseWrapper(true);
//		try {
//			resp.setData(externalDeliveryService.poOrder(
//					apiKey, waybillNo, parcelSize, parcelCategory,
//					consigneeName, consigneePhone, consigneeEmail, 
//					dropOffAddress, partnerHubCode, codAmount, parcels));
//		} catch (OrderException oEx) {
//			resp.setError(oEx.getErrorCode());
//		} catch (UndeclaredThrowableException e) {
//			resp.setError(e.getUndeclaredThrowable().getMessage());
//		}
//		return resp;
//	}
	
//	@PostMapping("/po-order")
//	public @ResponseBody ResponseWrapper poOrder(
//			@RequestHeader(value="ilogic-api-key") String apiKey,
//			@RequestBody ExternalPORequestWrapper request) {
//		String waybillNo = request.getWaybillNo();
//		String consigneeName = request.getConsigneeName();
//		String consigneePhone = request.getConsigneePhone();
//		String dropOffAddress = request.getDropOffAddress();
//		String partnerHubCode = request.getHubCode();
//		Long codAmount = request.getCodAmount();
//		List<ExternalOrderPartialWrapper> parcels = request.getParcels();
//		logger.info("poOrder:: apiKey {} - waybillNo {} - consigneeName {} - consigneePhone {} - dropOffAddress {} - partnerHubCode {} - codAmount {} - parcels {}",
//				apiKey, waybillNo, consigneeName, consigneePhone, dropOffAddress, partnerHubCode, codAmount, this.gs.toJson(parcels));
//		ResponseWrapper resp = new ResponseWrapper(true);
//		try {
//			resp.setData(externalDeliveryService.poOrder(
//					apiKey, waybillNo, ParcelDimension.SMALL_SIZED, GoodsCategory.FASHION,
//					consigneeName, consigneePhone, null, 
//					dropOffAddress, partnerHubCode, codAmount, parcels));
//		} catch (OrderException oEx) {
//			resp.setError(oEx.getErrorCode());
//		} catch (UndeclaredThrowableException e) {
//			resp.setError(e.getUndeclaredThrowable().getMessage());
//		}
//		return resp;
//	}
	
	@PostMapping("/assign-driver")
	public @ResponseBody ResponseWrapper assignDriver(
			@RequestParam(required=false) Long orderId,
			@RequestParam(required=false) String orderCode,
			@RequestParam(required=false) OrderStatus orderStatus,
			@RequestParam(required=false) String assignee, 
			@RequestParam(required=false) Role assigneeRole, 
			@RequestParam(required=false) String updatedBy,
			@RequestParam(required=false) String note,
			@RequestParam(required=false) OrderStatus prevStatus) {
		ResponseWrapper resp = new ResponseWrapper(true);
		try {
			resp.setData(externalDeliveryService.assignDriver(orderId, orderCode, orderStatus, assignee, assigneeRole, updatedBy, note, prevStatus));
		} catch (UndeclaredThrowableException e) {
			resp.setError(e.getUndeclaredThrowable().getMessage());
		}
		return resp;
	}
	
	@PostMapping("/po-order")
	public @ResponseBody ResponseWrapper poOrderDGW(
			@RequestHeader(value="ilogic-api-key") String apiKey,
			@RequestBody ExternalPODGWRequestWrapper request) {
		String waybillNo = request.getWaybillNo();
		String consigneeName = request.getConsigneeName();
		String consigneePhone = request.getConsigneePhone();
		String dropOffAddress = request.getDropOffAddress();
		String partnerHubCode = request.getHubCode();
		String doNumber = request.getDoNumber();
		String dgwWaybillNumber = request.getDgwWaybillNumber();
		String customerName = request.getCustomerName();
		Long codAmount = request.getCodAmount();
		String districtName = request.getDistrictName();
		String pickupName = request.getPickupName();
		String branchSend = request.getBranchSend();
		String transferPlace = request.getTransferPlace();
		String branchReceive = request.getBranchReceive();
		String mobileDriver = request.getMobileDriver();
		
		List<ExternalDGWOrderPartialWrapper> parcels = request.getParcels();
		
		logger.info("poOrder:: apiKey {} - request {}", apiKey, this.gs.toJson(request));
		ResponseWrapper resp = new ResponseWrapper(true);
		try {
			resp.setData(externalDeliveryService.poOrder(
					apiKey, waybillNo, ParcelDimension.SMALL_SIZED, GoodsCategory.FASHION,
					consigneeName, consigneePhone, null, 
					dropOffAddress, partnerHubCode, doNumber, dgwWaybillNumber, customerName, codAmount,
					districtName, pickupName, branchSend, transferPlace, branchReceive, mobileDriver,
					parcels));
		} catch (OrderException oEx) {
			resp.setError(oEx.getErrorCode());
		} catch (UndeclaredThrowableException e) {
			resp.setError(e.getUndeclaredThrowable().getMessage());
		}
		return resp;
	}
	
//	@PostMapping("/po-order/cancel")
//	public @ResponseBody ResponseWrapper cancelOrder(
//			@RequestHeader(value="ilogic-api-key") String apiKey,
//			@RequestBody ExternalPODGWRequestWrapper request) {
//		String waybillNo = request.getWaybillNo();
//		logger.info("poOrder:: apiKey {} - request {}", apiKey, this.gs.toJson(request));
//		ResponseWrapper resp = new ResponseWrapper(true);
//		try {
//			resp = this.driverApi.updateOrderStatus(resp, id, status, role,
//					collectFee, collectCod, paymentType, 
//					note, lat, lng, parcels);
//		} catch (OrderException oEx) {
//			resp.setError(oEx.getErrorCode());
//		} catch (UndeclaredThrowableException e) {
//			resp.setError(e.getUndeclaredThrowable().getMessage());
//		}
//		return resp;
//	}
	// po-order end
}
