package com.ilogic.microservices.auth.api;

import java.lang.reflect.UndeclaredThrowableException;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.context.config.annotation.RefreshScope;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

import com.google.gson.Gson;
import com.ilogic.microservices.ResponseWrapper;
import com.ilogic.microservices.auth.model.VehicleType;
import com.ilogic.microservices.auth.model.external.ExternalApiKey;
import com.ilogic.microservices.auth.model.external.ExternalOrderBooking;
import com.ilogic.microservices.auth.model.external.ExternalOrderPartial;
import com.ilogic.microservices.auth.model.external.ExternalOrderTracking;
import com.ilogic.microservices.auth.model.order.GoodsCategory;
import com.ilogic.microservices.auth.model.order.GoodsProperty;
import com.ilogic.microservices.auth.model.order.ParcelDimension;
import com.ilogic.microservices.auth.model.wrapper.GoodsWrapper;
import com.ilogic.microservices.auth.model.wrapper.TrackingNotificationWrapper;
import com.ilogic.microservices.auth.model.wrapper.TrackingWrapper;
import com.ilogic.microservices.auth.service.GoodsService;
import com.ilogic.microservices.auth.service.SecretKeyService;
import com.ilogic.microservices.auth.service.audit.OrderTrackingService;
import com.ilogic.microservices.auth.service.exception.BoxException;
import com.ilogic.microservices.auth.service.exception.OrderException;
import com.ilogic.microservices.auth.service.externalapikey.ExternalApiKeyService;
import com.ilogic.microservices.auth.service.externalorder.ExternalOrderBookingService;
import com.ilogic.microservices.auth.service.externalorder.ExternalOrderTrackingService;
import com.ilogic.microservices.auth.util.AuthConstant;
import com.ilogic.microservices.model.order.OrderType;

@RefreshScope
@RestController
@RequestMapping(value = "/api/v1")
public class ExternalApi {
	
	private static Logger logger = LoggerFactory.getLogger(ExternalApi.class);
	
	@Autowired
	private ExternalApiKeyService externalApiKeyService;
	
	@Autowired
	private ExternalOrderBookingService externalOrderBookingService;
	
	@Autowired
	private ExternalOrderTrackingService externalOrderTrackingService;
	
	@Value("${default.max.pageSize}")
	private Integer defaultPageSize;
	
	@Autowired
	private SecretKeyService secretKeyService;
	
	@Autowired
	private OrderTrackingService orderTrackingService;
	
	@Autowired
	private Gson gs;
	
	@Autowired
	private GoodsService goodsService;	
	
	/**
	 * Get all tracking order of service
	 * @return
	 */
	@RequestMapping(value = "/trackings", produces = "application/json", method = RequestMethod.GET)
	public @ResponseBody ResponseWrapper getAllTrackings(@RequestHeader(value="ilogic-api-key") String apiKey,
			@RequestParam Integer pageNumber) {
		ResponseWrapper resp = new ResponseWrapper(true);
        PageRequest request = new PageRequest(pageNumber - 1, defaultPageSize);
        
		//Check existed of api-key from service
		ExternalApiKey externalApiKey = externalApiKeyService.findByApiKey(apiKey);
		if(externalApiKey != null) {
			List<ExternalOrderTracking> externalOrderTrackings = externalOrderTrackingService.findByServiceId(externalApiKey.getServiceId(), request);
			if(externalOrderTrackings != null) {
	        	TrackingWrapper trackingWrapper = new TrackingWrapper(externalOrderTrackings, pageNumber);
	        	trackingWrapper.setSlug(externalApiKey.getServiceId());
	        	resp.setData(trackingWrapper);
	        }
		} else {
			resp.setError(AuthConstant.ERR_APIKEY_NOT_FOUND);
		}
        
		return resp;
	}
	
	
	
	/**
	 * Get notification tracking order by tracking number
	 * @return
	 */
	@RequestMapping(value = "/trackings/notification/{trackingNumber}", produces = "application/json", method = RequestMethod.GET)
	public @ResponseBody ResponseWrapper getNotificationTrackingExternalOrder(@RequestHeader(value="ilogic-api-key") String apiKey,
			@PathVariable(value = "trackingNumber") String trackingNumber) {
		ResponseWrapper resp = new ResponseWrapper(true);
        
		//Check existed of api-key from service
		ExternalApiKey externalApiKey = externalApiKeyService.findByApiKey(apiKey);
		if(externalApiKey != null) {
			ExternalOrderTracking externalOrderTracking = externalOrderTrackingService.findByTrackingNumber(trackingNumber);
			if(externalOrderTracking != null) {
				TrackingNotificationWrapper notificationWrapper = externalOrderTrackingService.wrapTrackingNotification(externalOrderTracking);
				resp.setData(notificationWrapper);
			} else {
				resp.setError(AuthConstant.ERR_TRACKING_NOT_FOUND);
			}
		} else {
			resp.setError(AuthConstant.ERR_APIKEY_NOT_FOUND);
		}
		return resp;
	}
	
	/**
	 * Update tracking order by tracking number
	 * @return
	 */
	@RequestMapping(value = "/trackings/notification/{trackingNumber}", produces = "application/json", method = RequestMethod.POST,
					consumes = MediaType.APPLICATION_JSON_VALUE)
	public @ResponseBody ResponseWrapper updateNotificationTrackingExternalOrder(@RequestHeader(value="ilogic-api-key") String apiKey,
			@PathVariable(value = "trackingNumber") String trackingNumber,
			@RequestBody TrackingNotificationWrapper trackingNotificationWrapper) {
		ResponseWrapper resp = new ResponseWrapper(true);
        
		//Check existed of api-key from service
		ExternalApiKey externalApiKey = externalApiKeyService.findByApiKey(apiKey);
		if(externalApiKey != null) {
			ExternalOrderTracking externalOrderTracking = externalOrderTrackingService.findByTrackingNumber(trackingNumber);
			if(externalOrderTracking != null) {
				//Update Tracking Order
				externalOrderTrackingService.updateNotificationExternalTrackingOrder(trackingNotificationWrapper, externalOrderTracking);
				resp.setData(externalOrderTrackingService.wrapTrackingNotification(externalOrderTracking));
			} else {
				resp.setError(AuthConstant.ERR_TRACKING_NOT_FOUND);
			}
		} else {
			resp.setError(AuthConstant.ERR_APIKEY_NOT_FOUND);
		}
		return resp;
	}
	
	/**
	 * submit an External Order from service
	 * @return
	 * @throws OrderException 
	 */
	@RequestMapping(value = "/submit-order", produces = "application/json", method = RequestMethod.POST)
	public @ResponseBody ResponseWrapper submitExternalOrder(@RequestHeader(value="ilogic-api-key") String apiKey,
			@RequestParam String dropOffName, @RequestParam String dropOffPhone, 
			@RequestParam String trackingOrderCode, @RequestParam(defaultValue = "EXTERNAL_FO") OrderType orderType,
			@RequestParam(required = false, defaultValue = "V_MOTO") VehicleType vehicleType,
			@RequestParam(defaultValue = "SMALL_SIZED") ParcelDimension parcelSize,
			@RequestParam(defaultValue = "0") Long dSize, 
			@RequestParam(defaultValue = "0") Long rSize, 
			@RequestParam(defaultValue = "0") Long cSize, 
			@RequestParam(defaultValue = "FASHION") GoodsCategory goodsCategory,
			@RequestParam(required = false) List<GoodsProperty> goodsProperties,
			@RequestParam(defaultValue = "0") Long goodsPricing,
			@RequestParam(defaultValue = "false") Boolean doorToDoor, 
			@RequestParam(defaultValue = "") String pickupPlace, @RequestParam String pickupAddress,
			@RequestParam(required = false) Double pickupLat,
			@RequestParam(required = false) Double pickupLng,
			@RequestParam(required = false) String remark, @RequestParam String pickupName, 
			@RequestParam String pickupPhoneNumber, @RequestParam(required = false) String pickupHubCode,
			@RequestParam(required = false) String dropOffHubCode, 
			@RequestParam String dropOffAddress,
			@RequestParam(required = false) Double dropOffLat,
			@RequestParam(required = false) Double dropOffLng,
			@RequestParam(required = false) Long deliveryLocationId,
			@RequestParam(required = false) String deliveryHubCode,
			@RequestParam Long paymentMethodId,
			@RequestBody List<ExternalOrderPartial> partials) throws OrderException {
		ResponseWrapper resp = new ResponseWrapper(true);
		try {
			logger.info("submitExternalOrder - dropOffName {} - dropOffPhone {} - trackingOrderCode {} - orderType {} "
				+ "- vehicleType {} - parcelSize {} - dSize {} - rSize {} - cSize {} "
				+ "- goodsCategory {} - goodsProperties {} - goodsPricing {} - doorToDoor {} - pickupPlace {} - pickupAddress {} "
				+ "- pickupLat {} - pickupLng {} - remark {} - pickupName {} - pickupPhoneNumber {} - pickupHubCode {} - dropOffHubCode {} "
				+ "- dropOffAddress {} - dropOffLat {} - dropOffLng {} - deliveryLocationId {} - paymentMethodId {} - partials {}", 
				dropOffName, dropOffPhone, trackingOrderCode, orderType, vehicleType, parcelSize,
				dSize, rSize, cSize, goodsCategory, this.gs.toJson(goodsProperties), goodsPricing, doorToDoor, 
				pickupPlace, pickupAddress, pickupLat, pickupLng, remark, pickupName, pickupPhoneNumber, pickupHubCode,
				dropOffHubCode, dropOffAddress, dropOffLat, dropOffLng, deliveryLocationId, paymentMethodId, this.gs.toJson(partials));

			//1. Checking OrderType
			//2.Check existed ExternalOrder
			ExternalOrderBooking existedExternalOrder = externalOrderBookingService.findByTrackingCode(trackingOrderCode);
			if(existedExternalOrder == null) {
				//3. Created External Order
				ExternalOrderBooking ord = externalOrderBookingService.submitExternalOrder(apiKey, dropOffName, dropOffPhone, 
						trackingOrderCode, orderType, vehicleType, parcelSize,
						dSize, rSize, cSize, goodsCategory,
						goodsProperties, goodsPricing, doorToDoor,
						pickupPlace, pickupAddress, pickupLat, pickupLng,
						remark, pickupName, pickupPhoneNumber, 
						pickupHubCode, dropOffHubCode,dropOffAddress, dropOffLat,
						dropOffLng, deliveryLocationId, deliveryHubCode, paymentMethodId, partials);
				if (ord == null) {
					resp.setError(AuthConstant.ERR_ORDER_NOTSUPPORT);
				} else {
					resp.setData(ord);
				}
			} else {
				resp.setError(AuthConstant.ERR_ORDER_IS_EXISTED);
			}
			
		} catch (BoxException be) {
			resp.setError(be.getErrorCode());
		} catch (UndeclaredThrowableException e) {
			UndeclaredThrowableException ue = (UndeclaredThrowableException)e;
			resp.setError(ue.getUndeclaredThrowable().getMessage());
		}
		return resp;
	}
	
	/**
	 * Get list of available hub with Hubtype = Auto (Sweet-box)
	 * @return
	 */
	@RequestMapping(value = "/EL/hubs", produces = "application/json", method = RequestMethod.GET)
	public @ResponseBody ResponseWrapper getHubAvailableLEL(@RequestHeader(value="ilogic-api-key") String apiKey) {
		ResponseWrapper resp = new ResponseWrapper(true);
        resp.setData(externalOrderBookingService.getListHubAvailable());
		return resp;
	}
	
	/**
	 * Get list of available hub with Hubtype = Auto (Sweet-box)
	 * @return
	 */
	@RequestMapping(value = "/EL/hubs/nearbyAndAvailable", produces = "application/json", method = RequestMethod.GET)
	public @ResponseBody ResponseWrapper getHubNearbyAndAvailableLEL(@RequestHeader(value="ilogic-api-key") String apiKey,
			@RequestParam Double lat, @RequestParam Double lng,
			@RequestParam(defaultValue = "1") Double maxDistance) {
		ResponseWrapper resp = new ResponseWrapper(true);
        resp.setData(externalOrderBookingService.getListHubNearbyAndAvailable(lat, lng, maxDistance));
		return resp;
	}
	
	
	/**
	 * Get list of available hub with Hubtype = Auto (Sweet-box)
	 * @return
	 */
	@RequestMapping(value = "/EL/hubs/nearbyAndActive", produces = "application/json", method = RequestMethod.GET)
	public @ResponseBody ResponseWrapper getHubAvailableLEL(@RequestHeader(value="ilogic-api-key") String apiKey,
			@RequestParam Double lat, @RequestParam Double lng,
			@RequestParam(defaultValue = "1") Double maxDistance) {
		ResponseWrapper resp = new ResponseWrapper(true);
        resp.setData(externalOrderBookingService.getListHubNearbyAndActive(lat, lng, maxDistance));
		return resp;
	}
	/**
	 * Get list of available boxes with Hubtype = Auto (Sweet-box)
	 * @return
	 */
	@RequestMapping(value = "/EL/{hubCode}/boxes", produces = "application/json", method = RequestMethod.GET)
	public @ResponseBody ResponseWrapper getBoxesAvailableLEL(@RequestHeader(value="ilogic-api-key") String apiKey,
			@PathVariable(name = "hubCode") String hubCode) {
		ResponseWrapper resp = new ResponseWrapper(true);
        resp.setData(externalOrderBookingService.getListBoxesAvailable(hubCode));
		return resp;
	}
	
	/**
	 * Update LEL dropoff info to order
	 * @return
	 */
	@RequestMapping(value = "/EL/dropoff-info", produces = "application/json", method = RequestMethod.POST)
	public @ResponseBody ResponseWrapper insertDropOffInfo(@RequestHeader(value="ilogic-api-key") String apiKey,
			@RequestParam String dropOffName, @RequestParam String dropOffPhone, @RequestParam String trackingOrderCode) {
		ResponseWrapper resp = new ResponseWrapper(true);
		try {
			//1. Assigned driver to order
			ExternalOrderBooking ord =  externalOrderBookingService.insetContactInfo(apiKey, dropOffName, dropOffPhone, trackingOrderCode, false);
			if (ord == null) {
				resp.setError(AuthConstant.ERR_ORDER_NOTSUPPORT);
			} else {
				resp.setData(ord);
			}
		} catch (UndeclaredThrowableException e) {
			UndeclaredThrowableException ue = (UndeclaredThrowableException)e;
			resp.setError(ue.getUndeclaredThrowable().getMessage());
		}
		return resp;
	}
	
	/**
	 * Update LEL pickup info to order
	 * @return
	 */
	@RequestMapping(value = "/EL/pickup-info", produces = "application/json", method = RequestMethod.POST)
	public @ResponseBody ResponseWrapper insertPickupInfo(@RequestHeader(value="ilogic-api-key") String apiKey,
			@RequestParam String pickupName, @RequestParam String pickupPhone, @RequestParam String trackingOrderCode) {
		ResponseWrapper resp = new ResponseWrapper(true);
		try {
			//1. Assigned driver to order
			ExternalOrderBooking ord =  externalOrderBookingService.insetContactInfo(apiKey, pickupName, pickupPhone, trackingOrderCode, false);
			if (ord == null) {
				resp.setError(AuthConstant.ERR_ORDER_NOTSUPPORT);
			} else {
				resp.setData(ord);
			}
		} catch (UndeclaredThrowableException e) {
			UndeclaredThrowableException ue = (UndeclaredThrowableException)e;
			resp.setError(ue.getUndeclaredThrowable().getMessage());
		}
		return resp;
	}
	
	/**
	 * Get LEL BookingId to send to LEL Driver
	 * @return
	 */
	@GetMapping("/EL/dropoff-info/booking-id")
	public @ResponseBody ResponseWrapper getBookingId(@RequestHeader(value="ilogic-api-key") String apiKey, @RequestParam String trackingOrderCode) {
		ResponseWrapper resp = new ResponseWrapper(true);
		try {
			ExternalOrderBooking existedExternalOrder = externalOrderBookingService.findByTrackingCode(trackingOrderCode);
			if (existedExternalOrder == null) {
				resp.setError(AuthConstant.ERR_ORDER_NOTSUPPORT);
			} else {
				resp.setData(secretKeyService.getSecretKey(existedExternalOrder.getOrderBooking().getOrderCode()));
			}
		} catch (UndeclaredThrowableException e) {
			UndeclaredThrowableException ue = (UndeclaredThrowableException)e;
			resp.setError(ue.getUndeclaredThrowable().getMessage());
		}
		return resp;
	}
	
	// New APIs
	@GetMapping("/categories")
	public @ResponseBody ResponseWrapper getGoodCategories(
			@RequestHeader(value="ilogic-api-key") String apiKey){
		ResponseWrapper resp = new ResponseWrapper(true);		
		List<GoodsWrapper> lst = this.goodsService.getGoodsCategories(apiKey);
		resp.setData(lst);
		return resp;
	}	
	
}
