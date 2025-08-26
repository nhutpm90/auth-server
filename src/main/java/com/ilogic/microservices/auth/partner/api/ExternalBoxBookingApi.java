package com.ilogic.microservices.auth.partner.api;

import java.lang.reflect.UndeclaredThrowableException;
import java.util.Date;
import java.util.List;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.MediaType;
import org.springframework.util.StringUtils;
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
import com.ilogic.microservices.auth.asset.service.AssetService;
import com.ilogic.microservices.auth.model.BoxSize;
import com.ilogic.microservices.auth.model.ConditionType;
import com.ilogic.microservices.auth.model.common.SortingOption;
import com.ilogic.microservices.auth.model.external.ExternalApiKey;
import com.ilogic.microservices.auth.model.external.wrapper.ExternalBoxBookingWrapper;
import com.ilogic.microservices.auth.model.offer.OfferWrapper;
import com.ilogic.microservices.auth.model.order.GoodsCategory;
import com.ilogic.microservices.auth.model.order.ParcelDimension;
import com.ilogic.microservices.auth.model.payment.PaymentType;
import com.ilogic.microservices.auth.model.pricing.BoxPricingType;
import com.ilogic.microservices.auth.model.wrapper.BoxPricingWrapper;
import com.ilogic.microservices.auth.model.wrapper.OrderWrapper;
import com.ilogic.microservices.auth.service.BoxService;
import com.ilogic.microservices.auth.service.OrderBookingService;
import com.ilogic.microservices.auth.service.exception.BoxException;
import com.ilogic.microservices.auth.service.exception.OrderException;
import com.ilogic.microservices.auth.service.external.ExternalBoxBookingService;
import com.ilogic.microservices.auth.service.externalapikey.ExternalApiKeyService;
import com.ilogic.microservices.auth.service.externalorder.ExternalOrderBookingService;
import com.ilogic.microservices.auth.service.externalorder.ExternalOrderTrackingApiService;
import com.ilogic.microservices.auth.service.offer.OfferService;
import com.ilogic.microservices.auth.util.AuthConstant;
import com.ilogic.microservices.model.order.OrderStatus;
import com.ilogic.microservices.model.order.OrderType;

@RestController
@RequestMapping(value = "/api/v1/box-booking")
public class ExternalBoxBookingApi {
	
	private static Logger logger = LoggerFactory.getLogger(ExternalBoxBookingApi.class);
	
	@Autowired
	private ExternalApiKeyService externalApiKeyService;
	
	@Autowired
	private ExternalBoxBookingService externalBoxBookingService;	
	
	@Autowired
	private ExternalOrderBookingService externalOrderBookingService;	
	
	@Autowired
	private BoxService boxService;
	
	@Autowired
	private OfferService offerService;
	
	@Autowired
	private AssetService assetService;
	
	@Autowired
	private ExternalOrderTrackingApiService externalOrderTrackingApiService;
	
	@Autowired
	private OrderBookingService orderBookingService;
	
	@Autowired
	private Gson gs;
	
	@PostMapping("/submit")
	public @ResponseBody ResponseWrapper submitBoxBooking(
			@RequestHeader(value="ilogic-api-key") String apiKey,
			@RequestParam(required=false) String trackingCode,
			@RequestParam(required=false) String waybillNo,
			@RequestParam(required=false, defaultValue = "SMALL_SIZED") ParcelDimension parcelSize,
			@RequestParam(required=false, defaultValue = "FASHION") GoodsCategory parcelCategory,
			@RequestParam(required = false) Long length,	
			@RequestParam(required = false) Long width,	
			@RequestParam(required = false) Long height,
			@RequestParam(required = false) Double weight,			
			@RequestParam(required=false) String senderAddress, 
			@RequestParam(required=false) String consigneeName, 
			@RequestParam String consigneePhone,
			@RequestParam(required=false) String consigneeEmail, 
			@RequestParam(required=false) String partnerName, 
			@RequestParam(required=false) String partnerPhone,
			@RequestParam(required=false) String partnerCode,
			@RequestParam String hubCode,
			@RequestParam(required=false) String hubName,
			@RequestParam(required=false) Long hours,
			@RequestParam(required=false) String remark,
			@RequestParam(required=false) @DateTimeFormat(pattern = "dd-MM-yyyy HH:mm") Date preferredDropoffDate,
			@RequestParam(required=false) @DateTimeFormat(pattern = "dd-MM-yyyy") Date minPromisedDate,
			@RequestParam(required=false) @DateTimeFormat(pattern = "dd-MM-yyyy") Date maxPromisedDate,
			@RequestParam(required = false) PaymentType paymentType,
			@RequestParam(required = false) Long transactionId,
			@RequestParam(required = false) String offerCode,
			@RequestParam(required = false, defaultValue = "0") Long discount,
			@RequestParam(required = false, defaultValue = "0") Long fee,
			@RequestParam(required = false, defaultValue = "0") Long vat,
			@RequestParam(required = false, defaultValue = "0") Long preTotalFee,
			@RequestParam(required = false, defaultValue = "0") Long totalFee,
			@RequestParam(required = false, defaultValue = "0") Long codAmount,
			@RequestParam(required = false) String extraParams,
			@RequestParam(required = false) String partnerNote) {
		ResponseWrapper resp = new ResponseWrapper(true);
		try {
			resp.setData(externalBoxBookingService.submitBoxBooking(apiKey, 
					trackingCode, waybillNo, 
					parcelSize, parcelCategory,
					length, width, height, weight,
					senderAddress,
					consigneeName, consigneePhone, consigneeEmail,
					partnerName, partnerPhone, partnerCode,
					hubCode, hubName,
					hours, remark,
					preferredDropoffDate,
					minPromisedDate, maxPromisedDate,
					paymentType, transactionId,
					offerCode, discount,
					fee, vat, preTotalFee, totalFee, codAmount, extraParams, partnerNote));
		} catch (OrderException oEx) {
			resp.setError(oEx.getErrorCode());
		} catch (BoxException bEx) {
			resp.setError(bEx.getErrorCode());
		} catch (UndeclaredThrowableException e) {
			resp.setError(e.getUndeclaredThrowable().getMessage());
		}
		return resp;
	}
	
	@PostMapping("/cancel")
	public @ResponseBody ResponseWrapper cancelBooking(
			@RequestHeader(value="ilogic-api-key") String apiKey,
			@RequestParam String waybillNo,
			@RequestParam(required = false) String reason) {
		ResponseWrapper resp = new ResponseWrapper(true);
		try {
			resp.setData(externalBoxBookingService.cancelBooking(apiKey, waybillNo, reason));
		} catch (OrderException oEx) {
			resp.setError(oEx.getErrorCode());
		} catch (UndeclaredThrowableException e) {
			resp.setError(e.getUndeclaredThrowable().getMessage());
		}
		return resp;
    }
	
	@GetMapping("/{phoneNumber}/filter")
	public @ResponseBody ResponseWrapper filter(
		@RequestHeader(value="ilogic-api-key") String apiKey,
		@PathVariable String phoneNumber,
		@RequestParam(required = false) List<OrderStatus> orderStatus,
		@RequestParam(required=false, defaultValue = "updated") String orderBy,
		@RequestParam(defaultValue = "0") int page, 
		@RequestParam(defaultValue = "50") int size) {
		ResponseWrapper resp = new ResponseWrapper(true);
		List<OrderWrapper> orderList = this.externalBoxBookingService.filterBoxBookingOrders(
				apiKey, OrderType.EXTERNAL_LEL, orderStatus, phoneNumber, orderBy, page, size);
		resp.setData(orderList);
		return resp;
	}
	
	@GetMapping("/{phoneNumber}/filter/{waybillNo}")
	public @ResponseBody ResponseWrapper orderDetail(
		@RequestHeader(value="ilogic-api-key") String apiKey,
		@PathVariable String phoneNumber,
		@PathVariable String waybillNo) {
		ResponseWrapper resp = new ResponseWrapper(true);
		try {
			ExternalBoxBookingWrapper data = this.externalBoxBookingService.boxBookingDetail(
					apiKey, phoneNumber, waybillNo);
			resp.setData(data);
		} catch (OrderException oex) {
			resp.setError(oex.getErrorCode());
		} catch (BoxException bex) {
			resp.setError(bex.getErrorCode());
		} catch (UndeclaredThrowableException e) {
			resp.setError(e.getUndeclaredThrowable().getMessage());
		}
		return resp;
	}
}