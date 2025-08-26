package com.ilogic.microservices.auth.api;

import java.lang.reflect.UndeclaredThrowableException;
import java.util.Date;
import java.util.HashMap;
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
import com.ilogic.microservices.auth.model.audit.ExternalOrderTriggerResult;
import com.ilogic.microservices.auth.model.common.SortingOption;
import com.ilogic.microservices.auth.model.external.ExternalApiKey;
import com.ilogic.microservices.auth.model.external.lel.wrapper.TplToTpsResponseWrapper;
import com.ilogic.microservices.auth.model.external.lel.wrapper.TplToTpsUpdateStatusRequestWrapper;
import com.ilogic.microservices.auth.model.external.lel.wrapper.TpsToTplDestinationWrapper;
import com.ilogic.microservices.auth.model.external.lel.wrapper.TpsToTplLastMileStationWrapper;
import com.ilogic.microservices.auth.model.external.lel.wrapper.TpsToTplPackageCreationRequestWrapper;
import com.ilogic.microservices.auth.model.external.lel.wrapper.TpsToTplReturnInfoWrapper;
import com.ilogic.microservices.auth.model.external.lel.wrapper.TpsToTplShipperWrapper;
import com.ilogic.microservices.auth.model.offer.OfferWrapper;
import com.ilogic.microservices.auth.model.order.GoodsCategory;
import com.ilogic.microservices.auth.model.order.ParcelDimension;
import com.ilogic.microservices.auth.model.payment.PaymentType;
import com.ilogic.microservices.auth.model.pricing.BoxPricingType;
import com.ilogic.microservices.auth.model.wrapper.BoxPricingWrapper;
import com.ilogic.microservices.auth.service.BoxService;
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
@RequestMapping(value = "/api/v1/lel")
public class ExternalBoxBookingLeLApi {
	
	private static Logger logger = LoggerFactory.getLogger(ExternalBoxBookingLeLApi.class);
	
	@Autowired
	ExternalApiKeyService externalApiKeyService;
	
	@Autowired
	ExternalBoxBookingService externalBoxBookingService;	
	
	@Autowired
	ExternalOrderBookingService externalOrderBookingService;	
	
	@Autowired
	BoxService boxService;
	
	@Autowired
	OfferService offerService;
	
	@Autowired
	AssetService assetService;
	
	@Autowired
	ExternalOrderTrackingApiService externalOrderTrackingApiService;
	
	@Autowired
	Gson gs;
	
	@PostMapping("/cancel-booking")
	public @ResponseBody ResponseWrapper cancelBooking(
			@RequestHeader(value="ilogic-api-key") String apiKey,
			@RequestParam String waybillNo,
			@RequestParam(required = false) String reason) {
		ResponseWrapper resp = new ResponseWrapper(true);
		try {
			resp.setData(externalBoxBookingService.cancelBooking(
					apiKey, waybillNo, reason));
		} catch (OrderException oEx) {
			resp.setError(oEx.getErrorCode());
		} catch (UndeclaredThrowableException e) {
			resp.setError(e.getUndeclaredThrowable().getMessage());
		}
		return resp;
    }

	/**
	 * Submit external box booking.
	 * @param apiKey
	 * @param trackingCode
	 * @param waybillNo
	 * @param parcelSize
	 * @param length Unit is cm
	 * @param width Unit is cm
	 * @param height Unit is cm
	 * @param weight Unit is kg
	 * @param parcelCategory
	 * @param consigneeName
	 * @param consigneePhone
	 * @param consigneeEmail
	 * @param partnerName
	 * @param partnerPhone
	 * @param partnerCode
	 * @param hubCode
	 * @param hours
	 * @param remark
	 * @return
	 */
	@PostMapping("/submit-booking")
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
		
		try {
			Map<String, String> data = new HashMap<String, String>();
			data.put("waybillNo", waybillNo);
			data.put("consigneeName", consigneeName);
			data.put("consigneePhone", consigneePhone);
			data.put("consigneeEmail", consigneeEmail);
			data.put("hubCode", hubCode);
			data.put("hours", String.valueOf(hours));
			data.put("extraParams", extraParams);
			
			String error = resp.isSuccess()? "": this.gs.toJson(resp.getData());
			ExternalOrderTriggerResult result = resp.isSuccess()? ExternalOrderTriggerResult.SUCCESS : ExternalOrderTriggerResult.FAIL;
			ExternalApiKey keyInfo = this.externalApiKeyService.findByApiKey(apiKey);
			String serviceId = "";
			if(keyInfo != null) {
				serviceId = keyInfo.getServiceId();
			}
			this.externalOrderTrackingApiService.trackSubmitOrder(serviceId, waybillNo, 
					this.gs.toJson(data), this.gs.toJson(resp), error, result);
		} catch(Exception ex) {
			logger.error("DEBUG::tpsToTpl::{}:: error {}", waybillNo, ex.getMessage());
		}
		return resp;
	}
	
	// LEL new integration begin
	@PostMapping("/tps-to-tpl-test")
	public @ResponseBody ResponseWrapper tpsToTplTest(@RequestBody String dataStr,
//			@RequestHeader(value="ilogic-api-key") String apiKey,
			@RequestHeader(value="Authorization") String token,
			@RequestParam(required=false, defaultValue="1") String trigger) {
		ResponseWrapper resp = new ResponseWrapper(true);
		TpsToTplPackageCreationRequestWrapper data = this.gs.fromJson(dataStr, TpsToTplPackageCreationRequestWrapper.class);
		logger.info("DEBUG::tpsToTplTest::{}:: dataStr {} - data {}", 
				dataStr, this.gs.toJson(data));
		return resp;
	}
	
	@PostMapping("/tps-to-tpl")
	public @ResponseBody ResponseWrapper tpsToTpl(@RequestBody TpsToTplPackageCreationRequestWrapper data,
//			@RequestHeader(value="ilogic-api-key") String apiKey,
			@RequestHeader(value="Authorization") String token,
			@RequestParam(required=false, defaultValue="1") String trigger) {
		ResponseWrapper resp = new ResponseWrapper(true);
		String apiKey = "";
		String waybillNo = "";
		try {
			waybillNo = data.getTrackingNumber();
			TpsToTplDestinationWrapper destination = data.getDestination();
			String senderName = null;
			String senderPhone = null;
			
			TpsToTplShipperWrapper shipper = data.getShipper();
			if(shipper != null) {
				senderName = shipper.getSellerName();
			}
			
			TpsToTplReturnInfoWrapper returnInfo = data.getReturnInfo();
			if(returnInfo != null) {
				senderPhone = returnInfo.getPhone();
			}
			
			String consigneeName = destination.getName();
			String consigneePhone = destination.getPhone();
			String consigneeEmail = destination.getEmail();
			
			TpsToTplLastMileStationWrapper lastMileStation = data.getLastMileStation();
			String hubCode = lastMileStation.getStationId();
			
			apiKey = ExternalApiKeyService.getBearerApiKey(token);
			
			logger.info("DEBUG::tpsToTpl::{}:: data {} - token {} - consigneeName {} - consigneePhone {} - consigneeEmail {} - hubCode {} - trigger {}", 
					data.getTrackingNumber(), gs.toJson(data), token, consigneeName, consigneePhone, consigneeEmail, hubCode, trigger);
			
			if("1".equals(trigger)) {
				resp.setData(externalBoxBookingService.submitBoxBooking(apiKey, 
						null, waybillNo, 
						ParcelDimension.SMALL_SIZED, GoodsCategory.FASHION,
						null, null, null, null,
						null,
						consigneeName, consigneePhone, consigneeEmail,
						senderName, senderPhone, null,
						hubCode, null,
						null, null,
						null,
						null, null,
						null, null,
						null, 0L,
						0L, 0L, 0L, 0L, 0L, null, null));
			}
		} catch (OrderException oEx) {
			resp.setError(oEx.getErrorCode());
		} catch (BoxException bEx) {
			resp.setError(bEx.getErrorCode());
		} catch (UndeclaredThrowableException e) {
			resp.setError(e.getUndeclaredThrowable().getMessage());
		}
		
		try {
			String error = resp.isSuccess()? "": this.gs.toJson(resp.getData());
			ExternalOrderTriggerResult result = resp.isSuccess()? ExternalOrderTriggerResult.SUCCESS : ExternalOrderTriggerResult.FAIL;
			ExternalApiKey keyInfo = this.externalApiKeyService.findByApiKey(apiKey);
			String serviceId = "";
			if(keyInfo != null) {
				serviceId = keyInfo.getServiceId();
			}
			this.externalOrderTrackingApiService.trackSubmitOrder(serviceId, waybillNo, 
					this.gs.toJson(data), this.gs.toJson(resp), error, result);
		} catch(Exception ex) {
			logger.error("DEBUG::tpsToTpl::{}:: error {}", waybillNo, ex.getMessage());
		}
		return resp;
	}
	
	@PostMapping("/tps-to-tpl/cancel-booking")
	public @ResponseBody ResponseWrapper cancelBookingNew(@RequestBody TpsToTplPackageCreationRequestWrapper data,
			@RequestHeader(value="Authorization") String token) {
		ResponseWrapper resp = new ResponseWrapper(true);
		try {
			logger.info("tpsToTpl:: cancelBooking:: data {} - token {}", gs.toJson(data), token);
			String apiKey = ExternalApiKeyService.getBearerApiKey(token);
			String waybillNo = data.getPackageCode();
			
			logger.info("tpsToTpl:: cancelBooking:: waybillNo {} - apiKey {}", waybillNo, apiKey);
			
			resp.setData(externalBoxBookingService.cancelBooking(
					apiKey, waybillNo, null));
		} catch (OrderException oEx) {
			resp.setError(oEx.getErrorCode());
		} catch (UndeclaredThrowableException e) {
			resp.setError(e.getUndeclaredThrowable().getMessage());
		}
		return resp;
    }
	
	@PostMapping("/tps-receiver-gateway?api=TPS_PACKAGE_STATUS_UPDATE")
	public @ResponseBody TplToTpsResponseWrapper updateOrderStatus(@RequestBody TplToTpsUpdateStatusRequestWrapper data,
			@RequestHeader(value="Authorization") String token) {
		TplToTpsResponseWrapper resp = null;
		logger.info("tplToTps:: updateOrderStatus:: data {} - token {}", gs.toJson(data), token);
		try {
			resp = new TplToTpsResponseWrapper();
			resp.setSuccess(true);
		} catch (Exception ex) {
			logger.info("tplToTps:: updateOrderStatus:: ex {}", ex.getMessage());
		}
		return resp;
    }
	
	@PostMapping("/tpl-to-tps/partner-api-v2-success")
	public @ResponseBody TplToTpsResponseWrapper partnerApiV2Success(
			@RequestBody TplToTpsUpdateStatusRequestWrapper data,
			@RequestHeader(value="Authorization") String token) {
		TplToTpsResponseWrapper resp = null;
		try {
			resp = new TplToTpsResponseWrapper();
			resp.setSuccess(true);
		} catch (Exception ex) {
			logger.info("partnerApiV2Success:: error:: ex {}", ex.getMessage());
		}
		logger.info("partnerApiV2Success:: data {} - token {}", gs.toJson(data), token);
		return resp;
    }
	
	@PostMapping("/tpl-to-tps/partner-api-v2-timeout")
	public @ResponseBody TplToTpsResponseWrapper partnerApiV2Timeout(
			@RequestBody TplToTpsUpdateStatusRequestWrapper data,
			@RequestHeader(value="Authorization") String token) {
		TplToTpsResponseWrapper resp = null;
		logger.info("partnerApiV2Timeout:: before sleep - data {} - token {}", gs.toJson(data), token);
		try {
			// sleep for 1 hour
			long sleep = 3600*1000;
			Thread.sleep(sleep);
			resp = new TplToTpsResponseWrapper();
			resp.setSuccess(true);
		} catch (Exception ex) {
			logger.info("partnerApiV2Timeout:: error:: ex {}", ex.getMessage());
		}
		logger.info("partnerApiV2Timeout:: after sleep - data {} - token {}", gs.toJson(data), token);
		return resp;
    }
	// LEL new integration end
	
	@GetMapping("/detail/{orderCode}")
	public @ResponseBody ResponseWrapper getBookingDetail(
			@RequestHeader(value="ilogic-api-key") String apiKey,
			@PathVariable("orderCode") String orderCode){
		ResponseWrapper resp = new ResponseWrapper(true);
		try {		
			resp.setData(externalBoxBookingService.getBookingDetail(apiKey, orderCode));
		} catch (OrderException oex){
			resp.setError(oex.getErrorCode());
		} catch (UndeclaredThrowableException e) {
			resp.setError(e.getUndeclaredThrowable().getMessage());
		}
		return resp;
	}
	
	@GetMapping("/filter")
	public @ResponseBody ResponseWrapper filterBookings(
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

	@PostMapping("/offers/box-booking/calculate-discount")
	public @ResponseBody ResponseWrapper calculateDiscount(
			@RequestHeader(value="ilogic-api-key") String apiKey,
			@RequestParam String offerCode,
			@RequestParam(required = false) PaymentType paymentType,
			@RequestParam(required = false) String hubCode,
			@RequestBody List<BoxPricingWrapper> pricingList) {
//		logger.info("calculateDiscount:: apiKey {} - offerCode {} - paymentType {} - hubCode {} - pricingList {}", 
//				apiKey, offerCode, paymentType, hubCode, gs.toJson(pricingList));
		ResponseWrapper resp = new ResponseWrapper(true);
		//Check Offer is valid
		boolean isValid = offerService.isValidOffer(offerCode);
		if(!isValid) {
			resp.setError(AuthConstant.ERR_OFFER_TYPE_EXPIRED_OR_NOT_APPLICABLE);
			return resp;
		}
		ExternalApiKey externalApiKey = externalApiKeyService.findByApiKey(apiKey);
		OfferWrapper offerWrapper = this.offerService.getBoxBookingOfferDiscount(offerCode, hubCode, 
				externalApiKey.getServiceId(), paymentType, pricingList);
		boolean result = AuthConstant.APPLY_OFFER_SUCCESS.equals(offerWrapper.getErrorCode());
		resp.setSuccess(result);
		if(result) {
			resp.setData(pricingList);
		} else {
			resp.setData(offerWrapper);
		}
		return resp;
	}
	
	@GetMapping("/offers/filter")
	public @ResponseBody ResponseWrapper filterOffers(
			@RequestHeader(value="ilogic-api-key") String apiKey,
			@RequestParam(required = false) List<OrderType> orderTypes) {
		logger.info("filterOffers:: apiKey {} - orderTypes {}", apiKey, orderTypes);
		ResponseWrapper resp = new ResponseWrapper(true);
		ExternalApiKey externalApiKey = externalApiKeyService.findByApiKey(apiKey);
		resp.setData(this.offerService.filterOffersOfService(externalApiKey.getServiceId(), orderTypes));
		return resp;
	}
	
	@GetMapping(value = "/marketings/html", produces = MediaType.TEXT_HTML_VALUE)
	public @ResponseBody byte[] downloadHtmlMarketing(
			@RequestHeader(value="ilogic-api-key") String apiKey,
			@RequestParam String assetKey) {
		logger.info("downloadHtmlMarketing - assetKey '{}'", assetKey);
		if (!StringUtils.isEmpty(assetKey)) {
			byte[] ret = assetService.downloadBytes(assetKey);
			if (ret != null){
				return ret;
			} 
		}
		return null;
	}
}