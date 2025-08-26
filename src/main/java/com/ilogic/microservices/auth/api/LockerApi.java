package com.ilogic.microservices.auth.api;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.ilogic.microservices.ResponseWrapper;
import com.ilogic.microservices.auth.model.Box;
import com.ilogic.microservices.auth.model.BoxActionType;
import com.ilogic.microservices.auth.model.BoxSize;
import com.ilogic.microservices.auth.model.BoxToken;
import com.ilogic.microservices.auth.model.audit.ExternalOrderTrackingApi;
import com.ilogic.microservices.auth.model.audit.ExternalOrderTrackingApiCache;
import com.ilogic.microservices.auth.model.external.ExternalHubProfileType;
import com.ilogic.microservices.auth.model.external.ExternalOrderPartial;
import com.ilogic.microservices.auth.model.external.ExternalOrderTracking;
import com.ilogic.microservices.auth.model.external.ExternalPartnerApi;
import com.ilogic.microservices.auth.model.external.ExternalPartnerHubProfile;
import com.ilogic.microservices.auth.model.external.fado.FadoResponseWrapper;
import com.ilogic.microservices.auth.model.external.lel.wrapper.TplToTpsUpdateStatusRequestWrapper;
import com.ilogic.microservices.auth.model.external.lel.wrapper.TriggerParterApiResponse;
import com.ilogic.microservices.auth.model.external.wrapper.ExternalBoxBookingWrapper;
import com.ilogic.microservices.auth.model.external.wrapper.ExternalDropOffBoxBookingWrapper;
import com.ilogic.microservices.auth.model.external.wrapper.ExternalOrderSchedulingWrapper;
import com.ilogic.microservices.auth.model.locker.LockerAction;
import com.ilogic.microservices.auth.model.order.GoodsCategory;
import com.ilogic.microservices.auth.model.order.LockerMonitorProfile;
import com.ilogic.microservices.auth.model.order.OrderBooking;
import com.ilogic.microservices.auth.model.order.ParcelDimension;
import com.ilogic.microservices.auth.model.wrapper.BoxTokenWrapper;
import com.ilogic.microservices.auth.model.wrapper.BoxWrapper;
import com.ilogic.microservices.auth.repo.BoxTokenRepo;
import com.ilogic.microservices.auth.repo.externalapikey.ExternalApiKeyRepo;
import com.ilogic.microservices.auth.repo.externalapikey.ExternalPartnerHubProfileRepo;
import com.ilogic.microservices.auth.repo.externalorder.ExternalOrderPartialRepo;
import com.ilogic.microservices.auth.repo.externalorder.ExternalOrderTrackingApiCacheRepo;
import com.ilogic.microservices.auth.repo.externalorder.ExternalOrderTrackingApiRepo;
import com.ilogic.microservices.auth.repo.externalorder.ExternalPartnerApiRepo;
import com.ilogic.microservices.auth.repo.order.LockerMonitorProfileRepo;
import com.ilogic.microservices.auth.repo.order.OrderBookingRepo;
import com.ilogic.microservices.auth.service.BoxService;
import com.ilogic.microservices.auth.service.BoxTokenService;
import com.ilogic.microservices.auth.service.HubService;
import com.ilogic.microservices.auth.service.OrderBookingService;
import com.ilogic.microservices.auth.service.booking.BookingService;
import com.ilogic.microservices.auth.service.exception.BoxException;
import com.ilogic.microservices.auth.service.exception.OrderException;
import com.ilogic.microservices.auth.service.external.ExternalBoxBookingService;
import com.ilogic.microservices.auth.service.external.ExternalDeliveryService;
import com.ilogic.microservices.auth.service.external.ExternalEventRuleService;
import com.ilogic.microservices.auth.service.externalorder.ExternalPartnerApiService;
import com.ilogic.microservices.auth.service.schedule.LockerScheduledService;
import com.ilogic.microservices.auth.util.AuthConstant;
import com.ilogic.microservices.auth.util.DateUtil;
import com.ilogic.microservices.model.order.OrderStatus;
import com.ilogic.microservices.model.order.OrderType;

@RestController
@RequestMapping("/locker")
public class LockerApi {
	private static Logger logger = LoggerFactory.getLogger(LockerApi.class);
	
	@Autowired
	BoxService boxService;
	
	@Autowired
	BookingService bookingService;
	
	@Autowired
	HubService hubService;	
	
	@Autowired
	OrderBookingRepo orderBookingRepo;
	
	@Autowired
	ExternalOrderPartialRepo externalOrderPartialRepo;
	
	@PostMapping("/live/{hubCode}")
	public @ResponseBody ResponseWrapper live(
			@PathVariable(name = "hubCode") String hubCode,
			@RequestParam(required = false) String version,
			@RequestParam(required = false) String resourceVersion,
			@RequestParam(required = false) String ipAddress,
			@RequestParam(required = false) Boolean isActiveApp,
			@RequestParam(required = false) Long restartAppPerWeekCounter,
			@RequestParam(required = false) String dcdzStatus,
			@RequestParam(required = false) Boolean restartedApp,
			@RequestParam(required = false) LockerAction lockerAction){
		ResponseWrapper resp = new ResponseWrapper(true);
		logger.info("Live iLogic Box (Locker) {}", hubCode);
		resp.setData(hubService.live(hubCode, version, resourceVersion, ipAddress, 
				isActiveApp, restartAppPerWeekCounter, 
				dcdzStatus, restartedApp, lockerAction, null));
		return resp;
	}
	
	@PostMapping("/live/new/{hubCode}")
	public @ResponseBody ResponseWrapper liveNew(
			@PathVariable(name = "hubCode") String hubCode,
			@RequestParam(required = false) String version,
			@RequestParam(required = false) String resourceVersion,
			@RequestParam(required = false) String ipAddress,
			@RequestParam(required = false) Boolean isActiveApp,
			@RequestParam(required = false) Long restartAppPerWeekCounter,
			@RequestParam(required = false) String dcdzStatus,
			@RequestParam(required = false) Boolean restartedApp,
			@RequestParam(required = false) LockerAction lockerAction){
		ResponseWrapper resp = new ResponseWrapper(true);
		logger.info("Live iLogic Box (Locker) {}", hubCode);
		resp.setData(hubService.liveNew(hubCode, version, resourceVersion, ipAddress, 
				isActiveApp, restartAppPerWeekCounter, 
				dcdzStatus, restartedApp, lockerAction, null));
		return resp;
	}
	
	@PreAuthorize("isFullyAuthenticated()")
	@PostMapping("/setting/{hubCode}")
	public @ResponseBody ResponseWrapper lockerSetting(
			@PathVariable(name = "hubCode") String hubCode) {
		ResponseWrapper resp = new ResponseWrapper(true);
		logger.info("Configure iLogic Box (Locker) {}", hubCode);
		// TODO
		return resp;
	}	

	/**
	 * Get RESERVED box info. Only order's assignee (shipper) can get box information
	 * @param hubCode
	 * @param orderCode order code
	 * @return
	 */
	@PreAuthorize("isFullyAuthenticated()")
	@GetMapping("/{hubCode}/boxes/{orderCode}")
	public @ResponseBody ResponseWrapper getBoxes(
			@PathVariable(name = "hubCode") String hubCode,
			@PathVariable(name = "orderCode") String orderCode,
			@RequestParam(required = false) String last4DigitPhone) {
		ResponseWrapper resp = new ResponseWrapper(true);		
		try {
			resp.setData(boxService.getBoxesByOrderCodeOrWaybillNo(hubCode, orderCode, last4DigitPhone));
		} catch (BoxException bex) {
			resp.setError(bex.getErrorCode());
		}
		return resp;
	}
	
	/**
	 * Get RESERVED box info. Only order's assignee (shipper) can get box information
	 * @param hubCode
	 * @param orderCode order code
	 * @return
	 */
//	@PreAuthorize("isFullyAuthenticated()")
	@GetMapping("/lel/{hubCode}/boxes/{orderCode}")
	public @ResponseBody ResponseWrapper getLelBoxes(
			@PathVariable(name = "hubCode") String hubCode,
			@PathVariable(name = "orderCode") String orderCode,
			@RequestParam(required = false) String last4DigitPhone) {
		ResponseWrapper resp = new ResponseWrapper(true);		
		try {
			resp.setData(boxService.getBoxesByOrderCodeOrWaybillNo(hubCode, orderCode, last4DigitPhone));
		} catch (BoxException bex) {
			resp.setError(bex.getErrorCode());
		}
		return resp;
	}
	
	/**
	 * Get RESERVED box info. 
	 * @param hubCode Hub code
	 * @param secretKey Secret key
	 * @return
	 */
	@GetMapping("/{hubCode}/boxes/secret/{secretKey}")
	public @ResponseBody ResponseWrapper getBoxesBySecretKey(
			@PathVariable(name = "hubCode") String hubCode,
			@PathVariable(name = "secretKey") String secretKey,
			@RequestParam(required=false) OrderType orderType,
			@RequestParam(required=false, defaultValue = "SMALL_SIZED") ParcelDimension parcelSize,
			@RequestParam(required=false) String firstWaybill,
			@RequestParam(required=false) String boxCode) {
		ResponseWrapper resp = new ResponseWrapper(true);		
		try {
//			List<OrderBooking> orderBookings = this.orderBookingRepo.findByWaybillNumber(secretKey);
			List<ExternalOrderPartial> orderBookings = this.externalOrderPartialRepo.findByWaybill(secretKey);
			if(orderBookings == null || orderBookings.isEmpty()) {
				resp.setData(boxService.getBoxesBySecretKey(hubCode, secretKey));
			} else if(orderBookings.size() == 1) {
				// seller drop-off orders
				ExternalDropOffBoxBookingWrapper data = this.bookingService.createBoxBookingOrderForPartner(
						secretKey, hubCode, orderType, firstWaybill, boxCode);
				List<BoxTokenWrapper> ret = new ArrayList<BoxTokenWrapper>();
				BoxTokenWrapper btw = new BoxTokenWrapper(data.getBoxId(), null, data.getBoxCode(),
						data.getOrderCode(), data.getOrderType(), null, null);
				btw.setConsigneePhone(data.getConsigneePhone());
				btw.setConsigneeEmail(data.getConsigneeEmail());
				btw.setWaybill(data.getWaybill());
				btw.setParcelSize(data.getParcelSize());
				btw.setOrderMode(data.getOrderMode());
				
				ret.add(btw);
				resp.setData(ret);
			} else {
				resp.setError(AuthConstant.ERR_WAYBILL_DUPLICATED);
			}
		} catch (BoxException bex) {
			resp.setError(bex.getErrorCode());
		} catch (OrderException oex) {
			resp.setError(oex.getErrorCode());
		}
		return resp;
	}
	
	/**
	 * Drop-off parcel & change order status
	 * @param hubCode
	 * @param boxId
	 * @param orderCode
	 * @param orderSize
	 * @return
	 */
	//@PreAuthorize("isFullyAuthenticated()")
	@PostMapping("/{hubCode}/dropoff/{boxId}")
	public @ResponseBody ResponseWrapper dropoffParcel(
			@PathVariable(name = "hubCode") String hubCode,
			@PathVariable(required = false, name = "boxId") Long boxId,
			@RequestParam String orderCode,
			@RequestParam ParcelDimension orderSize,
			@RequestParam(required = false) String publicKey,
			@RequestParam(required = false) List<String> waybills) {
		ResponseWrapper resp = new ResponseWrapper(true);
		try {
			BoxWrapper wrp = boxService.dropOffOrder(hubCode, boxId, orderCode, orderSize, publicKey, waybills);
			resp.setData(wrp);
		} catch (BoxException bex) {
			resp.setError(bex.getErrorCode());
		} catch (OrderException oex) {
			resp.setError(oex.getErrorCode());
		}
		return resp;
	}
	
	/**
	 * Release box
	 * @param orderCode
	 * @param boxId
	 * @return
	 */
	//@PreAuthorize("isFullyAuthenticated()")
	@PostMapping("/releaseBox/{orderCode}")
	public @ResponseBody ResponseWrapper releaseBox(
			@PathVariable(name = "orderCode") String orderCode,
			@RequestParam Long boxId) {
		boolean result = false;
		try {
			this.boxService.removeBoxById(orderCode, boxId);
			result = true;
		} catch (Exception ex) {
			logger.error(ex.getMessage());
		}
		logger.info("releaseBox::{}:: boxId {} - result {}", orderCode, boxId, result);
		ResponseWrapper resp = new ResponseWrapper(result);
		return resp;
	}
	
	/**
	 * Drop-off parcel to new box
	 * @param hubCode
	 * @param orderCode
	 * @param boxId
	 * @param orderSize
	 * @param newBoxSize
	 * @return
	 */
	//@PreAuthorize("isFullyAuthenticated()")
	@PostMapping("/{hubCode}/changeBox/{orderCode}")
	public @ResponseBody ResponseWrapper changeBox(
			@PathVariable(name = "hubCode") String hubCode,
			@PathVariable(name = "orderCode") String orderCode,
			@RequestParam Long boxId,
			@RequestParam ParcelDimension orderSize,
			@RequestParam BoxSize newBoxSize) {
		ResponseWrapper resp = new ResponseWrapper(true);
		logger.info("iLogic Box (Locker) {} - order {} size {} - change box from box {} to new box size {}", 
				hubCode, orderCode, orderSize, boxId, newBoxSize);
		try {
			resp.setData(boxService.changeBox(hubCode, orderCode, boxId, orderSize, newBoxSize));
		} catch (BoxException bex) {
			resp.setError(bex.getErrorCode());
		}
		return resp;
	}
	
	/**
	 * Get box info based on secure code
	 * @param secureCode Format <4 digit receiver's phone number>-<OTP>
	 * @return
	 */
	//@PreAuthorize("isFullyAuthenticated()")
	@GetMapping("/{hubCode}/openBox/{secureCode}")
	public @ResponseBody ResponseWrapper openBox(
			@PathVariable(name = "hubCode") String hubCode,
			@PathVariable(name = "secureCode") String secureCode,
			@RequestParam(required = false) Boolean returnedOrder) {
		ResponseWrapper resp = new ResponseWrapper(true);
		logger.info("Pick up order out of iLogic Box (Locker) {} - secure code {} - returnedOrder {}", 
				hubCode, secureCode, returnedOrder);
		try {
			resp.setData(boxService.openBox(hubCode, secureCode, returnedOrder));
		} catch (BoxException bex) {
			resp.setError(bex.getErrorCode());
		}
		return resp;
	}	
	
	/**
	 * Pick up parcel - DELIVERED, DELIVERY_FAIL (OVERDUE), LOST
	 * @param hubCode
	 * @param boxId
	 * @return
	 */
	//@PreAuthorize("isFullyAuthenticated()")
	@PostMapping("/{hubCode}/pickup/{boxId}")
	public @ResponseBody ResponseWrapper pickupParcel(
			@PathVariable(name = "hubCode") String hubCode,
			@PathVariable(required = false, name = "boxId") Long boxId,
			@RequestParam String orderCode,
			@RequestParam(required = false) String signature,
			@RequestParam(required = false) String reporterImage,
			@RequestParam(required = false) String reporterPhoneNo,
			@RequestParam(required = false) String reporterPin,
			@RequestParam(required = false) String option,
			@RequestParam(required = false) List<String> waybills) {
		ResponseWrapper resp = new ResponseWrapper(true);
		logger.info("iLogic Box (Locker) {} - box ID {} - pickup order {} - option {} - signature {} - reporter {} {} {} - waybills {}", 
				hubCode, boxId, orderCode, option, signature,
				reporterPhoneNo, reporterPin, reporterImage, waybills);
		try {
			BoxWrapper wrp = boxService.pickupOrder(hubCode, boxId, orderCode, signature, option,
					reporterPhoneNo, reporterPin, reporterImage, waybills);
			resp.setData(wrp);
		} catch (BoxException bex) {
			resp.setError(bex.getErrorCode());
		} catch (OrderException oex) {
			resp.setError(oex.getErrorCode());
		}	
		return resp;
	}
	
	/**
	 * Get available boxes at a iLogic Box (Locker)
	 * @param hubCode
	 * @return
	 */
	@PreAuthorize("isFullyAuthenticated()")
	@GetMapping("/{hubCode}/availableBoxNum")
	public @ResponseBody ResponseWrapper getAvailableBoxNum(
			@PathVariable(name = "hubCode") String hubCode) {
		ResponseWrapper resp = new ResponseWrapper(true);
		resp.setData(boxService.getNumberOfAvailableBoxes("", hubCode));
		return resp;
	}
	
	@GetMapping("/instant-booking/{hubCode}/availableBoxNum")
	public @ResponseBody ResponseWrapper getAvailableBoxNumInstantBooking(
			@PathVariable(name = "hubCode") String hubCode) {
		ResponseWrapper resp = new ResponseWrapper(true);
		resp.setData(boxService.getNumberOfAvailableBoxes("", hubCode));
		return resp;
	}
	
	@PreAuthorize("isFullyAuthenticated()")
	@PostMapping("/{hubCode}/reserve")
	public @ResponseBody ResponseWrapper reserveBox(
			@PathVariable(name = "hubCode") String hubCode,
			@RequestParam ParcelDimension parcelSize) {
		ResponseWrapper resp = new ResponseWrapper(true);
		resp.setData(hubService.reserveRandomBox(hubCode, parcelSize, false));
		return resp;
	}
	
	@PreAuthorize("isFullyAuthenticated()")
	@PostMapping("/release")
	public @ResponseBody ResponseWrapper releaseBox(
			@RequestParam Long boxId) {
		ResponseWrapper resp = new ResponseWrapper(true);
		try {
			resp.setData(boxService.releaseBox(boxId));
		} catch (BoxException bex) {
			resp.setError(bex.getErrorCode());
		}
		return resp;
	}
	
	@GetMapping("/overtime/pricing")
	public @ResponseBody ResponseWrapper getOvertimePricing(
        @RequestParam String orderCode){
		ResponseWrapper resp = new ResponseWrapper(true);
		try {
			resp.setData(boxService.getOvertimePricing(orderCode));
		} catch (OrderException oex) {
			resp.setError(oex.getErrorCode());
		}
		return resp;
	}
	
	@PreAuthorize("isFullyAuthenticated()")
	@PostMapping("/{hubCode}/auto-reserve/{orderCode}")
	public @ResponseBody ResponseWrapper reserveBox(
			@PathVariable(name = "hubCode") String hubCode,
			@PathVariable(name = "orderCode") String orderCode,
			@RequestParam(required = false) ParcelDimension parcelSize) {
		ResponseWrapper resp = new ResponseWrapper(true);
		try {
			Object ret = boxService.manualReserveBox(hubCode, orderCode, parcelSize);
			if (ret == null) {
				resp.setError(AuthConstant.ERR_UNKNOWN);
			} else {
				resp.setData(ret);
			}
		} catch (BoxException oex) {
			resp.setError(oex.getErrorCode());
		} catch (Exception ex) {
			resp.setError(AuthConstant.ERR_UNKNOWN);
		}
		return resp;
	}
	
	@GetMapping("/{hubCode}/manual-openBox/{secureCode}")
	public @ResponseBody ResponseWrapper manualOpenBox(
			@PathVariable(name = "hubCode") String hubCode,
			@PathVariable(name = "secureCode") String secureCode) {
		ResponseWrapper resp = new ResponseWrapper(true);
		logger.info("manualOpenBox:: hubCode {} - secureCode {}", hubCode, secureCode);
		try {
			resp.setData(boxService.manualOpenBox(hubCode, secureCode));
		} catch (BoxException bex) {
			resp.setError(bex.getErrorCode());
		}
		return resp;
	}
	
	@GetMapping("/{hubCode}/static-openBox/{secureCode}")
	public @ResponseBody ResponseWrapper staticOpenBox(
			@PathVariable(name = "hubCode") String hubCode,
			@PathVariable(name = "secureCode") String secureCode) {
		ResponseWrapper resp = new ResponseWrapper(true);
		logger.info("staticOpenBox:: hubCode {} - secureCode {}", hubCode, secureCode);
		try {
			resp.setData(boxService.staticOpenBox(hubCode, secureCode));
		} catch (BoxException bex) {
			resp.setError(bex.getErrorCode());
		}
		return resp;
	}
	
	@PostMapping("/partner/ticket")
	public @ResponseBody ResponseWrapper submitLockerTicket(
			@RequestParam String ticketType,
			@RequestParam(defaultValue = "MEDIUM") String priority,
			@RequestParam String summary,
			@RequestParam String description,
			@RequestParam String reporter,
			@RequestParam(required = false) String reporterPhoneNo,
			@RequestParam(required = false) String reporterPin,
			@RequestParam(required = false) String reporterImage,
			@RequestParam(required = false) String phoneNumber,
			@RequestParam(required = false) String message,
			@RequestParam(required=false) @DateTimeFormat(pattern = "dd-MM-yyyy HH:mm:ss") Date triggered,
			@RequestParam String hubCode
			) {
		ResponseWrapper resp = new ResponseWrapper(true);
		logger.info("submitLockerTicket:: hubCode {} - ticketType {} - priority {} - summary {} - description {} - reporter {}",
				hubCode, ticketType, priority, summary, description, reporter);
//		resp.setData(ticketService.submitTicket(
//				ticketType, priority, summary, description, reporter, 
//				reporterPhoneNo, reporterPin, reporterImage,
//				phoneNumber, message, triggered));
		return resp;
	}
	
	// DROP_OFF_BOX_BOOKING start
	@PreAuthorize("isFullyAuthenticated()")
	@GetMapping("/pickup/orders")
	public @ResponseBody ResponseWrapper getPickupOrders(
//			@RequestParam(required=false) String serviceId,
			@RequestParam String hubCode) throws OrderException, BoxException{
		ResponseWrapper resp = new ResponseWrapper(true);	
		resp.setData(this.bookingService.getPickupOrders(hubCode));
		return resp;
	}
	// DROP_OFF_BOX_BOOKING end
	
	// debug begin
	@Autowired
	private BoxTokenService boxTokenService;
	
	@Autowired
	private BoxTokenRepo boxTokenRepo;
	
	@Autowired
	private OrderBookingService orderBookingService;
	
	@Autowired
	private ExternalBoxBookingService externalBoxBookingService;	
	
	@Autowired
	private ExternalPartnerApiService externalPartnerApiService;
	
	@Autowired
	private ExternalPartnerApiRepo externalPartnerApiRepo;
	
	@Autowired
	private ExternalApiKeyRepo externalApiKeyRepo;
	
	@Autowired
	private ExternalOrderTrackingApiRepo externalOrderTrackingApiRepo;
	
	@Autowired
	ExternalOrderTrackingApiCacheRepo externalOrderTrackingApiCacheRepo;
	
	@Autowired
	private LockerScheduledService lockerScheduledService;
	
	@Autowired
	private ExternalDeliveryService externalDeliveryService;
	
	@Autowired
	private Gson gs;
	
	@GetMapping("/debug/submit-order")
	public @ResponseBody ResponseWrapper debugCompleteDropOffOrder(
			@RequestParam String apiKey,
			@RequestParam String consigneeName,
			@RequestParam String consigneePhone,
			@RequestParam String consigneeEmail,
			@RequestParam String hubCode,
			@RequestParam(required = false) Integer numOfOrders,
			@RequestParam(required = false) String extraParams) {
		ResponseWrapper resp = new ResponseWrapper(true);
		try {
			logger.info("debugCompleteDropOffOrder:: apiKey {} - consigneeName {} - consigneePhone {} - consigneeEmail {} - hubCode {} - numOfOrders {}", 
					apiKey, consigneeName, consigneePhone, consigneeEmail, hubCode, numOfOrders);
			if(numOfOrders == null) {
				numOfOrders = 1;
			}
			List<String> orderCodes = new ArrayList<>();
			for(int i=0; i<numOfOrders; i++) {
				try {
					ExternalBoxBookingWrapper submitBoxBooking = externalBoxBookingService.submitBoxBooking(apiKey, 
							null, null, 
							ParcelDimension.SMALL_SIZED, GoodsCategory.FASHION,
							null, null, null, null,
							null,
							consigneeName, consigneePhone, consigneeEmail,
							null, null, null,
							hubCode, null,
							null, null,
							null,
							null, null,
							null, null,
							null, 0L,
							0L, 0L, 0L, 0L, 0L, extraParams, null);
					orderCodes.add(submitBoxBooking.getOrderBooking().getOrderCode());
				} catch(Exception ex) {
					ex.printStackTrace();
				}
			}
			resp.setData(orderCodes);
			resp.setSuccess(true);
		} catch (Exception ex) {
			resp.setError(ex.getMessage());
		}
		return resp;
	}
	
	@PreAuthorize("isFullyAuthenticated()")
	@GetMapping("/debug/complete/dropoff")
	public @ResponseBody ResponseWrapper debugCompleteDropOffOrder(
			@RequestParam(required = false) List<String> orderCodes) {
		ResponseWrapper resp = new ResponseWrapper(true);		
		try {
			List<ResponseWrapper> rets = new ArrayList<>();
			for(String orderCode : orderCodes) {
				logger.info("debugCompleteDropOffOrder:: orderCode {} - orderCods {}", orderCode, orderCodes);
				// drop off flow
				OrderBooking orderBooking = this.orderBookingRepo.findByOrderCode(orderCode);
				String hubCode = orderBooking.getDropOffHubCode();
				String waybill = orderBooking.getPartnerWaybill();
				
				// scan parcel
				ResponseWrapper ret = this.getBoxes(hubCode, orderCode, null);
				
				List<BoxTokenWrapper> data = (List<BoxTokenWrapper>) ret.getData();
				
				BoxTokenWrapper boxTokenWrapper = data.get(0);
				Long boxId = boxTokenWrapper.getBoxId();
				
				// drop off parcel
				ret = this.dropoffParcel(hubCode, boxId, orderCode, orderBooking.getParcelSize(), null, null);
				rets.add(ret);
			}
			resp.setData(rets);
			resp.setSuccess(true);
		} catch (Exception ex) {
			resp.setError(ex.getMessage());
		}
		return resp;
	}
	
	@GetMapping("/debug/complete/pickup")
	public @ResponseBody ResponseWrapper debugCompletePickupOrder(
			@RequestParam(required = false) List<String> orderCodes) {
		ResponseWrapper resp = new ResponseWrapper(true);		
		try {
			List<ResponseWrapper> rets = new ArrayList<>();
			for(String orderCode : orderCodes) {
				logger.info("debugCompletePickupOrder:: orderCode {}", orderCode);
				// drop off flow
				OrderBooking orderBooking = this.orderBookingRepo.findByOrderCode(orderCode);
				String hubCode = orderBooking.getDropOffHubCode();
				String waybill = orderBooking.getPartnerWaybill();
				
				// pickup flow
				// open box
				List<BoxToken> boxTokens = this.boxTokenRepo.getBoxTokenByOrderCode(BoxActionType.PICKUP, orderCode);
				BoxToken boxToken = boxTokens.get(0);
				Box box = boxToken.getBox();
				Long boxId = box.getId();
				
				String phoneNumber = boxToken.getPhoneNumber();
				String token = boxToken.getToken();
				String last4PhoneNumber = phoneNumber.substring(phoneNumber.length()-4, phoneNumber.length());
				ResponseWrapper ret = this.openBox(hubCode, last4PhoneNumber+"-"+token, null);
//			Map<String, Object> boxInfo = (Map<String, Object>) ret.getData();
				
				// pickup parcel
				ret = this.pickupParcel(hubCode, boxId, orderCode, "./asset/SIGNATURE/locker_signature_1601363835256.jpg", null, null, null, null, null);
				rets.add(ret);
			}
			
			resp.setSuccess(true);
			resp.setData(rets);
		} catch (Exception ex) {
			resp.setError(ex.getMessage());
		}
		return resp;
	}
	
	@GetMapping("/debug/trigger")
	public @ResponseBody Map<String, Object> triggerApi(@RequestParam Long trackingId,
			@RequestParam(required = false, defaultValue = "0") String trigger,
			@RequestParam(required = false, defaultValue = "0") String cached) {
		Gson gson = new GsonBuilder().disableHtmlEscaping().create();
		Map<String, Object> ret = new HashMap<String, Object>();

		logger.info("triggerApi:: trackingId {} - trigger {} - cached {}", 
				trackingId, trigger, cached);
		
		if("cached".equals("1")) {
			ExternalOrderTrackingApiCache failedApi = externalOrderTrackingApiCacheRepo.findByTrackingId(trackingId);
			
			if("1".equals(trigger)) {
				TriggerParterApiResponse result = this.externalPartnerApiService.retriggerFailedApi(failedApi, 1000);
				ret.put("response", result.getResponse());
			}
		} else {
			ExternalOrderTrackingApi externalOrderTrackingApi = externalOrderTrackingApiRepo.findOne(trackingId);
			
			Long apiId = externalOrderTrackingApi.getApiId();
			ExternalPartnerApi api = this.externalPartnerApiRepo.findOne(apiId);
			
			String requestStr = externalOrderTrackingApi.getRequest();
//		TplToTpsUpdateStatusRequestWrapper requestEntity = gson.fromJson(requestStr, TplToTpsUpdateStatusRequestWrapper.class);
			
			ret.put("api", api);
			ret.put("request", requestStr);
			
			logger.info("triggerApi:: trackingId {} - trigger {} - api endpoint {} - request {}", 
					trackingId, trigger, api.getApiEndpoint(), requestStr);
			if("1".equals(trigger)) {
				// trigger
				TriggerParterApiResponse result = this.externalPartnerApiService.manualTriggerApi(
						api.getApiEndpoint(), api.getJwtToken(), api.getTimeout(), requestStr, api.getTokenKey());
				ret.put("response", result.getResponse());
				
				externalOrderTrackingApi.setReTriggerResponse(result.getResponse());
				externalOrderTrackingApi.setReTriggerError(result.getError());
				
				this.externalOrderTrackingApiRepo.save(externalOrderTrackingApi);
			}
		}
		return ret;
	}
	
	@GetMapping("/debug/auto-trigger")
	public @ResponseBody Map<String, Object> autoTriggerApi(
			@RequestParam(required = false, defaultValue = "0") String trigger) {
		return this.externalPartnerApiService.retriggerFailedApis(trigger, 1000);
//		Gson gson = new GsonBuilder().disableHtmlEscaping().create();
//		Map<String, Object> ret = new HashMap<String, Object>();
//		
//		List<TriggerParterApiResponse> responses = new ArrayList<>();
//		List<ExternalOrderTrackingApiCache> apis = externalOrderTrackingApiCacheRepo.findFailedTrackingApi();
//		ret.put("apis", apis);
//		ret.put("result", responses);
//		
//		if("1".equals(trigger)) {
//			for(ExternalOrderTrackingApiCache failed : apis) {
//				Long trackingId = failed.getTrackingId();
//				ExternalOrderTrackingApi externalOrderTrackingApi = externalOrderTrackingApiRepo.findOne(trackingId);
//				
//				Long apiId = externalOrderTrackingApi.getApiId();
//				ExternalPartnerApi api = this.externalPartnerApiRepo.findOne(apiId);
//				
//				String requestStr = externalOrderTrackingApi.getRequest();
//				
//				// trigger
//				TriggerParterApiResponse result = this.externalPartnerApiService.manualTriggerApi(
//						api.getApiEndpoint(), api.getJwtToken(), requestStr, api.getTokenKey());
//				String responseStr = result.getResponse();
//				ret.put("response", responseStr);
//				
//				boolean success = false;
//				try {
//					String responseType = api.getResponseType();
//					if("VNPOST".equals(responseType)) {
//						FadoResponseWrapper response = this.gs.fromJson(responseStr, FadoResponseWrapper.class);
//						success = response.getSuccess() != null && response.getSuccess();
//					}
//				} catch(Exception ex) {
//					logger.error("autoTriggerApi:: trackingId {} - error {}", 
//							trackingId, ex.getMessage());
//				}
//				
//				externalOrderTrackingApi.setReTriggerError(result.getError());
//				externalOrderTrackingApi.setReTriggerResponse(responseStr);
//				this.externalOrderTrackingApiRepo.save(externalOrderTrackingApi);
//				
//				failed.setRetryCount(failed.getRetryCount()+1);
//				failed.setSuccess(success);
//				failed.setLatestResponse(responseStr);
//				this.externalOrderTrackingApiCacheRepo.save(failed);
//				
//				responses.add(result);
//			}
//		}
//		return ret;
	}
	
//	@GetMapping("/debug/complete/by-hub")
//	public @ResponseBody ResponseWrapper debugCompleteOrderByHubCode(
//			@RequestParam String serviceId,
//			@RequestParam(required = false) List<String> hubCodes,
//			@RequestParam(required = false) List<OrderType> orderTypes,
//			@RequestParam(required = false, defaultValue = "false") Boolean dropOff,
//			@RequestParam(required = false, defaultValue = "false") Boolean pickup,
//			@RequestParam(required = false) OrderStatus orderStatusExtra,
//			@RequestParam(required = false, defaultValue = "false") Boolean onlyOneItem) {
//		ResponseWrapper resp = new ResponseWrapper(true);		
//		try {
//			logger.info("debugCompleteDropOffOrderByHubCode:: serviceId {} - hubCodes {} - orderTypes {} - dropOff {} - pickup {}", 
//					serviceId, hubCodes, orderTypes, dropOff, pickup);
//			List<OrderBooking> orders = null;
//			
//			OrderStatus orderStatus = null;
//			if(dropOff) {
//				orderStatus = OrderStatus.BOX_BOOKING_SUBMITTED;
//			} else if(pickup) {
//				orderStatus = OrderStatus.BOX_BOOKING_AT_HUB_FOR_COLLECTION;
//			}
//			
//			if(orderStatusExtra != null) {
//				orderStatus = orderStatusExtra;
//			}
//			orders = this.orderBookingService.filterOrders("", serviceId, 
//					orderTypes, orderStatus, hubCodes, null, 
//					"", "", "", "", "", false, "created", 0, 100);
//			
//			logger.info("debugCompleteDropOffOrderByHubCode:: orders:: size {}", orders.size());
//			
//			List<String> orderCodes = new ArrayList<>();
//			for(OrderBooking ob : orders) {
//				String orderCode = ob.getOrderCode();
//				if(dropOff) {
//					try {
//						logger.info("debugCompleteDropOffOrderByHubCode:: debugCompleteDropOffOrder:: orderCode {}", orderCode);
//						new Thread(new Runnable() {
//							@Override
//							public void run() {
//								debugCompleteDropOffOrder(orderCode);
//							}
//						}).start();
//						Thread.sleep(1000);
//					} catch(Exception ex) {
//						ex.printStackTrace();
//					}
//					orderCodes.add(orderCode);
//				}
//				if(pickup) {
//					try {
//						logger.info("debugCompleteDropOffOrderByHubCode:: debugCompletePickupOrder:: orderCode {}", orderCode);
//						new Thread(new Runnable() {
//							@Override
//							public void run() {
//								debugCompletePickupOrder(orderCode);
//							}
//						}).start();
//						Thread.sleep(1000);
//					} catch(Exception ex) {
//						ex.printStackTrace();
//					}
//					orderCodes.add(orderCode);
//				}
//				
//				if(onlyOneItem != null && onlyOneItem) {
//					break;
//				}
//			}
//			
//			resp.setData(orderCodes);
//			resp.setSuccess(true);
//		} catch (Exception ex) {
//			resp.setError(ex.getMessage());
//		}
//		return resp;
//	}
	
	public static void main(String[] args) {
//		int id = 7614;
//		int temp = id+10;
////		int temp = id+1;
//		for(; id<temp; id++) {
//			final int aa = id;
//			new Thread(new Runnable() {
//				@Override
//				public void run() {
//					String orderCode = "ILG00"+aa;
//					pickup(orderCode);
//				}
//			}).start();
//		}
//		
		List<String> dropOffOrders = dropoffOrdersByHub();
		List<String> pickupOrders = pickupOrdersByHub();
		
		System.out.println("Drop off orders:: \nsize:: " + dropOffOrders.size() + "\n" + dropOffOrders);
		System.out.println("\nPickup orders:: \nsize::  " + pickupOrders.size() + "\n" + pickupOrders);
		
		String token = "eyJhbGciOiJSUzI1NiIsInR5cCI6IkpXVCJ9.eyJhdWQiOlsib2F1dGgyX2lkIl0sInVzZXJfbmFtZSI6InF1ZS5hbSIsInNjb3BlIjpbInJlYWQiLCJ3cml0ZSJdLCJleHAiOjE2MDIwNjg5OTgsImF1dGhvcml0aWVzIjpbIlJPTEVfVVNFUiIsIlJPTEVfQURNSU4iXSwianRpIjoiNjNkYTc1YjYtNTVlYi00NjNmLWI4ZjYtOWIwYTY0NTI3MGI0IiwiY2xpZW50X2lkIjoidHJ1c3RlZC1hcHAifQ.bkqZywhmKjSmsKMMAhYqeFpUtAnOWPBP9DWNe7JW7NGc1ezylJBIUxoga3cJhSZWzcbrOtmtYbe9Ke9tsaqU-E3T5Mn5_MdS1UnHCLmSWPrjX4Bhbcqjhaue-N3JjfHoW8SgL5iSlJQB0O2lhpRBK364pUIkra6zXMtVOJbIGVsF5K6JQka1Di1L9EUT8IGJjdcV-3LgzD51S9e04Czw5sEWv4jsciQ-3r4WiMcE3fP0SuJQq6Q_lieYoa5HVj4kjC7BHLUgn1NKjjwXozg3CarWHyNBouSBbbIwv5auSk-_ltgx_ocvCEyfS8qIHQqIlYT_XXg_1f1wcoFjj3E9Ng";
		
		int count = 0;
		boolean dropoff = true;
//		boolean dropoff = false;
		Integer total = 1;
//		Integer total = 33;
		if(dropoff) {
			for(String orderCode : dropOffOrders) {
				if(total != null) {
					if(count >= total) {
						break;
					}
				}
				
				try {
					new Thread(new Runnable() {
						@Override
						public void run() {
							System.out.println("Drop off order:: " + orderCode);
							dropOff(orderCode, token);
						}
					}).start();
					Thread.sleep(300l);
				} catch(Exception ex) {
					ex.printStackTrace();
				}
//				break;
				
				count++;
			}
		}
		
//		boolean pickup = true;
		boolean pickup = false;
		if(pickup) {
			for(String orderCode : pickupOrders) {
				try {
					new Thread(new Runnable() {
						@Override
						public void run() {
							System.out.println("Pickup order:: " + orderCode);
							pickup(orderCode);
						}
					}).start();
					Thread.sleep(300l);
				} catch(Exception ex) {
					ex.printStackTrace();
				}
//				break;
			}
		}
		
		System.out.println("done");
		try {
			Thread.sleep(3600*1000l);
		} catch (InterruptedException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
	}
	
	private static List<String> dropoffOrdersByHub() {
		String url = "https://alpha.ilogic.vn:8080/auth/app/debug/orders/by-hub?serviceId=iLogic_Testing&hubCodes=HQ7-03&orderTypes=EXTERNAL_LEL&dropOff=true";
		String response = doGet(url);
//		System.out.println(response);
		Gson gs = new Gson();
		List<String> fromJson = gs.fromJson(response, List.class);
		return fromJson;
	}
	
	private static List<String> pickupOrdersByHub() {
		String url = "https://alpha.ilogic.vn:8080/auth/app/debug/orders/by-hub?serviceId=iLogic_Testing&hubCodes=HQ7-03&orderTypes=EXTERNAL_LEL&pickup=true";
		String response = doGet(url);
//		System.out.println(response);
		Gson gs = new Gson();
		List<String> fromJson = gs.fromJson(response, List.class);
		return fromJson;
	}
	
	private static String dropOff(String orderCode, String token) {
		String url = "https://alpha.ilogic.vn:8080/auth/locker/debug/complete/dropoff/"+orderCode;
		return doGet(url, token);
	}
	
	private static String pickup(String orderCode) {
		String url = "https://alpha.ilogic.vn:8080/auth/locker/debug/complete/pickup/"+orderCode;
		return doGet(url);
	}
	
	private static String doGet(String url) {
		return doGet(url, null);
	}
	
	private static String doGet(String url, String token) {
		HttpHeaders headers = new HttpHeaders();
		headers.add("Content-Type", "application/json");
		if(token != null) {
			headers.add("Authorization", "Bearer " + token);
		}
		
		String requestBody = null;
		HttpEntity<String> request = new HttpEntity<String>(requestBody, headers);

		RestTemplate restTemplate = new RestTemplate();
		
		ResponseEntity<String> responseEntity = restTemplate.exchange(
				url, HttpMethod.GET, request, String.class);
		
		String responseStr = responseEntity.getBody();
		return responseStr;
	}
	
	@GetMapping("/debug/monitor/locker")
	public @ResponseBody Boolean monitorLockers() {
		this.lockerScheduledService.monitorLockers();
		return true;
	}
	
    @GetMapping("/debug/detail/{orderCode}")
	public @ResponseBody ResponseWrapper debugOrderDetail(
			@PathVariable("orderCode") String orderCode,
			@RequestParam(required=false) String qrGeneratorUrl,
			@RequestParam(required=false) String pickup,
			@RequestParam(required=false) String manualOpenBox,
			@RequestParam(required=false) String offline) {
		ResponseWrapper resp = new ResponseWrapper(true);
		resp.setData(orderBookingService.debugOrderDetail(orderCode, qrGeneratorUrl, pickup, manualOpenBox, offline));
		return resp;
	}
	// debug end
    
    // debug saas begin
//    @PostMapping("/debug/po-order/submit-order")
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
//			@RequestParam(required = false) Integer numOfOrders,
//			@RequestParam(required = false, defaultValue = "0") Long codAmount) {
//		ResponseWrapper resp = new ResponseWrapper(true);
//		if(numOfOrders == null) {
//			numOfOrders = 1;
//		}
//		List<String> orderCodes = new ArrayList<>();
//		for(int i=0; i<numOfOrders; i++) {
//			try {
//				ExternalDeliveryWrapper poOrder = externalDeliveryService.poOrder(
//						apiKey, waybillNo, parcelSize, parcelCategory,
//						consigneeName, consigneePhone, consigneeEmail, dropOffAddress, partnerHubCode, codAmount, null);
//				orderCodes.add(poOrder.getOrderBooking().getOrderCode());
//			} catch(Exception ex) {
//				ex.printStackTrace();
//			}
//		}
//		resp.setData(orderCodes);
//		return resp;
//	}
    // debug saas end
    
    @Autowired
	ExternalEventRuleService eventRuleService;	
    
    @PostMapping("/debug/template")
	public @ResponseBody ResponseWrapper poOrder(
			@RequestParam(required=false) String serviceId,
			@RequestParam(required = false, defaultValue = "0") Integer day,
			@RequestParam(required=false) String type) {
    	ResponseWrapper resp = new ResponseWrapper(true);
    	resp.setData(eventRuleService.getTemplate(serviceId, day, type));
    	return resp;
    }
 
	@GetMapping("/debug/order/find-like-waybill")
	public @ResponseBody ResponseWrapper findLikeWaybill(
			@RequestParam(required=false) String orderCode,
			@RequestParam(required=false) OrderType orderType,
			@RequestParam(required=false) OrderStatus orderStatus,
			@RequestParam(required=false) String createdBy) {
		ResponseWrapper resp = new ResponseWrapper(true);
		
		logger.info("findLikeWaybill:: orderCode {} - orderType {} - orderStatus {} - createdBy {}", 
				orderCode, orderType, orderStatus, createdBy);
		
		List<OrderType> orderTypes = Arrays.asList(orderType);
		List<OrderStatus> orderStatuses = Arrays.asList(orderStatus);
		List<String> createdByList = Arrays.asList(createdBy);
		
		List<OrderBooking> orders = this.orderBookingRepo.findLikeWaybill(orderCode, orderTypes, orderStatuses, createdByList);
		if(orders != null && !orders.isEmpty()) {
			resp.setData(orders.get(0));
		}
    	return resp;
	}
	
	// Locker monitor profile begin
	@Autowired
	LockerMonitorProfileRepo lockerMonitorProfileRepo;
	
	@Autowired
	ExternalPartnerHubProfileRepo externalPartnerHubProfileRepo;
	
	@GetMapping("/locker-offline-profiles")
	public @ResponseBody ResponseWrapper lockerMonitorProfiles() {
		ResponseWrapper resp = new ResponseWrapper(true);
    	resp.setData(this.lockerMonitorProfileRepo.findAll());
    	return resp;
	}
	
	@PostMapping("/locker-offline-profiles")
	public @ResponseBody ResponseWrapper addOrUpdateLockerMonitorProfile(
			@RequestBody LockerMonitorProfile lockerMonitorProfile) {
		return this.hubService.addOrUpdateLockerMonitorProfile(lockerMonitorProfile);
	}
	@PostMapping("/locker-offline-profiles/{id}")
	public @ResponseBody ResponseWrapper deleteLockerMonitor(@PathVariable Long id){
		ResponseWrapper resp = new ResponseWrapper(true);
		try {
			this.lockerMonitorProfileRepo.delete(id);
		} catch (Exception e) {
			resp.setError(AuthConstant.ERR_NO_ENTITY);
		}
		return resp;
	}
	// debug begin
	@PostMapping("/locker-offline-profiles/debug")
	public @ResponseBody ResponseWrapper debugLockerMonitorProfile() {
		ResponseWrapper resp = new ResponseWrapper(true);
    	resp.setData(this.lockerScheduledService.monitorOfflineLockers());
    	return resp;
	}
	// debug end
	// Locker monitor profile end
	
	@PostMapping("/external-api-key/debug")
	public @ResponseBody ResponseWrapper debugExternalApiKey(
			@RequestParam(required=false) String hubCode) {
		ResponseWrapper resp = new ResponseWrapper(true);
    	resp.setData(this.externalApiKeyRepo.findInstantOrderServiceByHubCode(hubCode));
    	return resp;
	}
	
	@PostMapping("/debug/scheduling/orders")
	public @ResponseBody ResponseWrapper debugOverdueSchedulingByServiceId(
			@RequestParam(required=false) String serviceId,
			@RequestParam(required=false) String orderCodeOrWaybill,
			@RequestParam(required=false) String useCached,
			@RequestParam(required=false) String cacheOnSelect) {
		logger.info("debugOverdueSchedulingByServiceId:: serviceId {} - orderCodeOrWaybill {} - useCached {} - cacheOnSelect {}",
				serviceId, orderCodeOrWaybill, useCached, cacheOnSelect);
		ResponseWrapper resp = new ResponseWrapper(true);
		List<ExternalOrderSchedulingWrapper> ret = new ArrayList<>();
		boolean findAll = true;
		if(serviceId != null && !serviceId.isEmpty()) {
			findAll = false;
			ret = this.bookingService.findSchedulingOrderDetailByServiceId(serviceId, useCached, cacheOnSelect);
		}
		if(orderCodeOrWaybill != null && !orderCodeOrWaybill.isEmpty()) {
			findAll = false;
			ExternalOrderSchedulingWrapper orderSchedulingWrapper = this.bookingService.findSchedulingOrderDetail(orderCodeOrWaybill);
			if(orderSchedulingWrapper != null) {
				ret.add(orderSchedulingWrapper);
			}
		}
		if(findAll) {
			ret = this.bookingService.findSchedulingOrderDetail(useCached, cacheOnSelect);
		}
    	resp.setData(ret);
    	return resp;
	}
	
//	@PostMapping("/debug/orders/count")
//	public @ResponseBody ResponseWrapper debugCountOrder(
//			@RequestParam(required=false) String serviceId,
//			@RequestParam(required=false) OrderType orderType,
//			@RequestParam @DateTimeFormat(pattern = "dd-MM-yyyy") Date fromDate,
//			@RequestParam @DateTimeFormat(pattern = "dd-MM-yyyy") Date toDate) {
//		ResponseWrapper resp = new ResponseWrapper(true);
//		fromDate = DateUtil.beginOfDay(fromDate);
//		toDate = DateUtil.endOfDay(toDate);
//		long count = this.orderBookingRepo.countOrders(serviceId, orderType, fromDate, toDate);
//    	resp.setData(count);
//    	logger.info("debugCountOrder:: serviceId {} - orderType {} - fromDate {} - toDate {} - count {}",
//    			serviceId, orderType, fromDate, toDate, count);
//    	return resp;
//	}
	
	@GetMapping("/debug/orders/count")
	public @ResponseBody ResponseWrapper debugCountOrder(
			@RequestParam String serviceId,
			@RequestParam OrderType orderType,
			@RequestParam String hubCode,
			@RequestParam @DateTimeFormat(pattern = "dd-MM-yyyy") Date fromDate,
			@RequestParam @DateTimeFormat(pattern = "dd-MM-yyyy") Date toDate) {
		ResponseWrapper resp = new ResponseWrapper(true);
		fromDate = DateUtil.beginOfDay(fromDate);
		toDate = DateUtil.endOfDay(toDate);
		long count = this.orderBookingRepo.countOrders(serviceId, orderType, fromDate, toDate, hubCode);
    	resp.setData(count);
    	logger.info("debugCountOrder:: serviceId {} - orderType {} - fromDate {} - toDate {} - count {}",
    			serviceId, orderType, fromDate, toDate, count);
    	return resp;
	}
	
	@GetMapping("/debug/instant-orders/config")
	public @ResponseBody ResponseWrapper findByHubCode(
			@RequestParam String serviceId,
			@RequestParam String hubCode) {
		ResponseWrapper resp = new ResponseWrapper(true);
		List<ExternalPartnerHubProfile> ret = this.externalPartnerHubProfileRepo.findByHubCode(serviceId, ExternalHubProfileType.INSTANT_ORDER_CONFIG, hubCode);
    	resp.setData(ret);
    	return resp;
	}
	
	@PostMapping("/config/hub/clear")
	public @ResponseBody ResponseWrapper clearLockerBoxes(
			@RequestParam(required=false) String hubCode) {
		ResponseWrapper resp = new ResponseWrapper(true);
		this.boxService.clearLockerBoxes(hubCode);
    	return resp;
	}
	
	@PostMapping("/config/boxes/clone")
	public @ResponseBody ResponseWrapper cloneLockerBoxes(
			@RequestParam(required=false) String hubCode,
			@RequestParam(required=false) String cloneHubCode) {
		ResponseWrapper resp = new ResponseWrapper(true);
    	resp.setData(this.boxService.cloneLockerBoxes(hubCode, cloneHubCode));
    	return resp;
	}
}
