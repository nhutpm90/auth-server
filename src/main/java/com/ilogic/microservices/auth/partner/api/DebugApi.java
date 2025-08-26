package com.ilogic.microservices.auth.partner.api;

import java.lang.reflect.UndeclaredThrowableException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RestTemplate;

import com.fasterxml.classmate.util.ResolvedTypeCache.Key;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.ilogic.microservices.ResponseWrapper;
import com.ilogic.microservices.auth.model.Box;
import com.ilogic.microservices.auth.model.BoxActionType;
import com.ilogic.microservices.auth.model.BoxSize;
import com.ilogic.microservices.auth.model.BoxToken;
import com.ilogic.microservices.auth.model.audit.ExternalOrderTrackingApi;
import com.ilogic.microservices.auth.model.external.ExternalApiKey;
import com.ilogic.microservices.auth.model.external.ExternalOrderPartial;
import com.ilogic.microservices.auth.model.external.ExternalPartnerApi;
import com.ilogic.microservices.auth.model.external.ExternalPartnerApiType;
import com.ilogic.microservices.auth.model.external.lel.wrapper.TplToTpsUpdateStatusRequestWrapper;
import com.ilogic.microservices.auth.model.external.lel.wrapper.TriggerParterApiResponse;
import com.ilogic.microservices.auth.model.external.wrapper.ExternalBoxBookingWrapper;
import com.ilogic.microservices.auth.model.external.wrapper.ExternalDeliveryWrapper;
import com.ilogic.microservices.auth.model.external.wrapper.ExternalDropOffBoxBookingWrapper;
import com.ilogic.microservices.auth.model.locker.LockerAction;
import com.ilogic.microservices.auth.model.order.GoodsCategory;
import com.ilogic.microservices.auth.model.order.OrderBooking;
import com.ilogic.microservices.auth.model.order.ParcelDimension;
import com.ilogic.microservices.auth.model.wrapper.BoxTokenWrapper;
import com.ilogic.microservices.auth.model.wrapper.BoxWrapper;
import com.ilogic.microservices.auth.model.wrapper.HubDetailWrapper;
import com.ilogic.microservices.auth.model.wrapper.PricingWrapper;
import com.ilogic.microservices.auth.partner.service.ExternalAccountService;
import com.ilogic.microservices.auth.partner.service.ExternalApiKeyUtilsService;
import com.ilogic.microservices.auth.partner.service.ExternalBoxTokenUtilsService;
import com.ilogic.microservices.auth.partner.service.ExternalDropOffBoxBookingService;
import com.ilogic.microservices.auth.partner.service.ExternalOrderUtilsService;
import com.ilogic.microservices.auth.partner.service.ExternalPricingService;
import com.ilogic.microservices.auth.repo.BoxTokenRepo;
import com.ilogic.microservices.auth.repo.externalapikey.ExternalApiKeyRepo;
import com.ilogic.microservices.auth.repo.externalorder.ExternalOrderPartialRepo;
import com.ilogic.microservices.auth.repo.externalorder.ExternalOrderTrackingApiRepo;
import com.ilogic.microservices.auth.repo.externalorder.ExternalPartnerApiRepo;
import com.ilogic.microservices.auth.repo.order.OrderBookingRepo;
import com.ilogic.microservices.auth.service.BoxService;
import com.ilogic.microservices.auth.service.BoxTokenService;
import com.ilogic.microservices.auth.service.HubService;
import com.ilogic.microservices.auth.service.KeyService;
import com.ilogic.microservices.auth.service.OrderBookingService;
import com.ilogic.microservices.auth.service.SecretKeyService;
import com.ilogic.microservices.auth.service.audit.OrderTrackingService;
import com.ilogic.microservices.auth.service.booking.BookingService;
import com.ilogic.microservices.auth.service.exception.BoxException;
import com.ilogic.microservices.auth.service.exception.OrderException;
import com.ilogic.microservices.auth.service.external.ExternalBoxBookingService;
import com.ilogic.microservices.auth.service.external.ExternalDeliveryService;
import com.ilogic.microservices.auth.service.externalorder.ExternalPartnerApiService;
import com.ilogic.microservices.auth.service.schedule.LockerScheduledService;
import com.ilogic.microservices.auth.util.AuthConstant;
import com.ilogic.microservices.auth.util.RestUtil;
import com.ilogic.microservices.model.order.OrderStatus;
import com.ilogic.microservices.model.order.OrderType;
import com.netflix.discovery.converters.Auto;

@RestController
@RequestMapping("/debug")
public class DebugApi {
	
	private static Logger logger = LoggerFactory.getLogger(DebugApi.class);
	
	@Autowired
	private ExternalAccountService externalAccountService;
	
	@Autowired
	private ExternalApiKeyUtilsService externalApiKeyUtilsService;
	
	@Autowired
	private ExternalBoxTokenUtilsService externalBoxTokenUtilsService;
	
	@Autowired
	private ExternalDropOffBoxBookingService externalDropOffBoxBookingService;
	
	@Autowired
	private ExternalOrderUtilsService externalOrderUtilsService;
	
	@Autowired
	private ExternalPricingService externalPricingService;
	
	@Autowired
	private ExternalBoxBookingService externalBoxBookingService;
	
	@Autowired
	private Gson gs;
	
	@Autowired
	private KeyService keyService;
	
	@Autowired
	private RestUtil restUtil;
	
	// ExternalBoxBookingService BEGIN
	@GetMapping("/externalBoxBookingService/cleanExternalBoxBooking")
	public @ResponseBody ResponseWrapper cleanExternalBoxBooking() {
		ResponseWrapper resp = new ResponseWrapper(true);
		try {
			this.externalBoxBookingService.partnerBoxBookingCron();
		} catch (Exception ex) {
			resp.setError(ex.getMessage());
		}
		return resp;
	}
	// ExternalBoxBookingService END
	
	// ExternalAccountService BEGIN
	
	// ExternalAccountService END
	
	// ExternalAccountService BEGIN
	@GetMapping("/externalPricingService/getPartnerCustomerPricing")
	public @ResponseBody ResponseWrapper getPartnerCustomerPricing(
			@RequestParam String templateName,
			@RequestParam String orderCode) {
		ResponseWrapper resp = new ResponseWrapper(true);
		try {
			resp.setData(this.externalPricingService.getPartnerCustomerPricing(templateName, orderCode));
		} catch (Exception ex) {
			resp.setError(ex.getMessage());
		}
		return resp;
	}
	// ExternalPricingService END
	
	// ExternalBoxBookingService BEGIN
	@GetMapping("/externalBoxBookingService/externalBoxTokenUtilsService")
	public @ResponseBody ResponseWrapper findBoxOfOrder(
			@RequestParam String hubCode, 
			@RequestParam String orderCode) {
		ResponseWrapper resp = new ResponseWrapper(true);
		try {
			resp.setData(this.externalBoxTokenUtilsService.findBoxOfOrder(hubCode, orderCode));
		} catch (Exception ex) {
			resp.setError(ex.getMessage());
		}
		return resp;
	}
	
	@GetMapping("/externalBoxBookingService/reactivateNotUsedOrder")
	public @ResponseBody ResponseWrapper reactivateNotUsedOrder(
			@RequestParam String orderCode) {
		ResponseWrapper resp = new ResponseWrapper(true);
		try {
			resp.setData(this.externalOrderUtilsService.reactivateNotUsedOrder(orderCode));
		} catch (Exception ex) {
			resp.setError(ex.getMessage());
		}
		return resp;
	}
	// ExternalBoxBookingService END
	
	// PO Order BEGIN
	@GetMapping("/po-order/dispatch-order")
	public @ResponseBody ResponseWrapper dispatchOrder(
			@RequestParam String driverUserName,
			@RequestParam String orderCode,
			@RequestParam(required = false) String content) {
		ResponseWrapper resp = new ResponseWrapper(true);
		try {
			logger.info("dispatchOrder:: driverUserName {} - orderCode {} - content {}",
					driverUserName, orderCode, content);
			resp.setData(this.restUtil.dispatchDriverNew(driverUserName, orderCode, content));
		} catch (Exception ex) {
			resp.setError(ex.getMessage());
		}
		return resp;
	}
	// PO Order END
	
//	@GetMapping("/debug/submit-order")
//	public @ResponseBody ResponseWrapper debugCompleteDropOffOrder(
//			@RequestParam String apiKey,
//			@RequestParam String consigneeName,
//			@RequestParam String consigneePhone,
//			@RequestParam String consigneeEmail,
//			@RequestParam String hubCode,
//			@RequestParam(required = false) Integer numOfOrders) {
//		ResponseWrapper resp = new ResponseWrapper(true);
//		try {
//			logger.info("debugCompleteDropOffOrder:: apiKey {} - consigneeName {} - consigneePhone {} - consigneeEmail {} - hubCode {} - numOfOrders {}", 
//					apiKey, consigneeName, consigneePhone, consigneeEmail, hubCode, numOfOrders);
//			if(numOfOrders == null) {
//				numOfOrders = 1;
//			}
//			List<String> orderCodes = new ArrayList<>();
//			for(int i=0; i<numOfOrders; i++) {
//				try {
//					ExternalBoxBookingWrapper submitBoxBooking = externalBoxBookingService.submitBoxBooking(apiKey, 
//							null, null, 
//							ParcelDimension.SMALL_SIZED, GoodsCategory.FASHION,
//							null, null, null, null,
//							null,
//							consigneeName, consigneePhone, consigneeEmail,
//							null, null, null,
//							hubCode, null,
//							null, null,
//							null,
//							null, null,
//							null, null,
//							null, 0L,
//							0L, 0L, 0L, 0L, 0L);
//					orderCodes.add(submitBoxBooking.getOrderBooking().getOrderCode());
//				} catch(Exception ex) {
//					ex.printStackTrace();
//				}
//			}
//			resp.setData(orderCodes);
//			resp.setSuccess(true);
//		} catch (Exception ex) {
//			resp.setError(ex.getMessage());
//		}
//		return resp;
//	}
//	
//	@PreAuthorize("isFullyAuthenticated()")
//	@GetMapping("/debug/complete/dropoff/{orderCode}")
//	public @ResponseBody ResponseWrapper debugCompleteDropOffOrder(
//			@PathVariable(name = "orderCode") String orderCode) {
//		ResponseWrapper resp = new ResponseWrapper(true);		
//		try {
//			logger.info("debugCompleteDropOffOrder:: orderCode {}", orderCode);
//			// drop off flow
//			OrderBooking orderBooking = this.orderBookingRepo.findByOrderCode(orderCode);
//			String hubCode = orderBooking.getDropOffHubCode();
//			String waybill = orderBooking.getPartnerWaybill();
//			
//			// scan parcel
//			ResponseWrapper ret = this.getBoxes(hubCode, orderCode, null);
//			
//			List<BoxTokenWrapper> data = (List<BoxTokenWrapper>) ret.getData();
//			
//			BoxTokenWrapper boxTokenWrapper = data.get(0);
//			Long boxId = boxTokenWrapper.getBoxId();
//			
//			// drop off parcel
//			ret = this.dropoffParcel(hubCode, boxId, orderCode, orderBooking.getParcelSize(), null, null);
//			
//			resp.setData(ret);
//			resp.setSuccess(true);
//		} catch (Exception ex) {
//			resp.setError(ex.getMessage());
//		}
//		return resp;
//	}
//	
//	@GetMapping("/debug/complete/pickup/{orderCode}")
//	public @ResponseBody ResponseWrapper debugCompletePickupOrder(
//			@PathVariable(name = "orderCode") String orderCode) {
//		ResponseWrapper resp = new ResponseWrapper(true);		
//		try {
//			logger.info("debugCompletePickupOrder:: orderCode {}", orderCode);
//			// drop off flow
//			OrderBooking orderBooking = this.orderBookingRepo.findByOrderCode(orderCode);
//			String hubCode = orderBooking.getDropOffHubCode();
//			String waybill = orderBooking.getPartnerWaybill();
//			
//			// pickup flow
//			// open box
//			List<BoxToken> boxTokens = this.boxTokenRepo.getBoxTokenByOrderCode(BoxActionType.PICKUP, orderCode);
//			BoxToken boxToken = boxTokens.get(0);
//			Box box = boxToken.getBox();
//			Long boxId = box.getId();
//			
//			String phoneNumber = boxToken.getPhoneNumber();
//			String token = boxToken.getToken();
//			String last4PhoneNumber = phoneNumber.substring(phoneNumber.length()-4, phoneNumber.length());
//			Object ret = this.openBox(hubCode, last4PhoneNumber+"-"+token, null);
////			Map<String, Object> boxInfo = (Map<String, Object>) ret.getData();
//
//			// pickup parcel
//			ret = this.pickupParcel(hubCode, boxId, orderCode, "./asset/SIGNATURE/locker_signature_1601363835256.jpg", null, null, null, null, null);
//			
//			resp.setSuccess(true);
//			resp.setData(ret);
//		} catch (Exception ex) {
//			resp.setError(ex.getMessage());
//		}
//		return resp;
//	}
//	
//	@GetMapping("/debug/trigger")
//	public @ResponseBody Map<String, Object> triggerApi(@RequestParam Long trackingId,
//			@RequestParam(required = false, defaultValue = "0") String trigger) {
//
//		Gson gson = new GsonBuilder().disableHtmlEscaping().create();
//		Map<String, Object> ret = new HashMap<String, Object>();
//		
//		ExternalOrderTrackingApi externalOrderTrackingApi = externalOrderTrackingApiRepo.findOne(trackingId);
//		
//		Long apiId = externalOrderTrackingApi.getApiId();
//		ExternalPartnerApi api = this.externalPartnerApiRepo.findOne(apiId);
//		
//		String requestStr = externalOrderTrackingApi.getRequest();
//		TplToTpsUpdateStatusRequestWrapper requestEntity = gson.fromJson(requestStr, TplToTpsUpdateStatusRequestWrapper.class);
//		
//		ret.put("api", api);
//		ret.put("request", requestEntity);
//		
//		logger.info("triggerApi:: trackingId {} - trigger {} - api endpoint {} - request {}", 
//				trackingId, trigger, api.getApiEndpoint(), gson.toJson(requestEntity));
//		if("1".equals(trigger)) {
//			// trigger
//			TriggerParterApiResponse result = this.externalPartnerApiService.manualTriggerApi(api.getApiEndpoint(), api.getJwtToken(), requestEntity);
//			ret.put("response", result.getResponse());
//			
//			externalOrderTrackingApi.setReTriggerResponse(result.getResponse());
//			externalOrderTrackingApi.setReTriggerError(result.getError());
//			
//			this.externalOrderTrackingApiRepo.save(externalOrderTrackingApi);
//		}
//		return ret;
//	}
//	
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
//	
//	public static void main(String[] args) {
////		int id = 7614;
////		int temp = id+10;
//////		int temp = id+1;
////		for(; id<temp; id++) {
////			final int aa = id;
////			new Thread(new Runnable() {
////				@Override
////				public void run() {
////					String orderCode = "ILG00"+aa;
////					pickup(orderCode);
////				}
////			}).start();
////		}
////		
//		List<String> dropOffOrders = dropoffOrdersByHub();
//		List<String> pickupOrders = pickupOrdersByHub();
//		
//		System.out.println("Drop off orders:: \nsize:: " + dropOffOrders.size() + "\n" + dropOffOrders);
//		System.out.println("\nPickup orders:: \nsize::  " + pickupOrders.size() + "\n" + pickupOrders);
//		
//		String token = "eyJhbGciOiJSUzI1NiIsInR5cCI6IkpXVCJ9.eyJhdWQiOlsib2F1dGgyX2lkIl0sInVzZXJfbmFtZSI6InF1ZS5hbSIsInNjb3BlIjpbInJlYWQiLCJ3cml0ZSJdLCJleHAiOjE2MDIwNjg5OTgsImF1dGhvcml0aWVzIjpbIlJPTEVfVVNFUiIsIlJPTEVfQURNSU4iXSwianRpIjoiNjNkYTc1YjYtNTVlYi00NjNmLWI4ZjYtOWIwYTY0NTI3MGI0IiwiY2xpZW50X2lkIjoidHJ1c3RlZC1hcHAifQ.bkqZywhmKjSmsKMMAhYqeFpUtAnOWPBP9DWNe7JW7NGc1ezylJBIUxoga3cJhSZWzcbrOtmtYbe9Ke9tsaqU-E3T5Mn5_MdS1UnHCLmSWPrjX4Bhbcqjhaue-N3JjfHoW8SgL5iSlJQB0O2lhpRBK364pUIkra6zXMtVOJbIGVsF5K6JQka1Di1L9EUT8IGJjdcV-3LgzD51S9e04Czw5sEWv4jsciQ-3r4WiMcE3fP0SuJQq6Q_lieYoa5HVj4kjC7BHLUgn1NKjjwXozg3CarWHyNBouSBbbIwv5auSk-_ltgx_ocvCEyfS8qIHQqIlYT_XXg_1f1wcoFjj3E9Ng";
//		
//		int count = 0;
//		boolean dropoff = true;
////		boolean dropoff = false;
//		Integer total = 1;
////		Integer total = 33;
//		if(dropoff) {
//			for(String orderCode : dropOffOrders) {
//				if(total != null) {
//					if(count >= total) {
//						break;
//					}
//				}
//				
//				try {
//					new Thread(new Runnable() {
//						@Override
//						public void run() {
//							System.out.println("Drop off order:: " + orderCode);
//							dropOff(orderCode, token);
//						}
//					}).start();
//					Thread.sleep(300l);
//				} catch(Exception ex) {
//					ex.printStackTrace();
//				}
////				break;
//				
//				count++;
//			}
//		}
//		
////		boolean pickup = true;
//		boolean pickup = false;
//		if(pickup) {
//			for(String orderCode : pickupOrders) {
//				try {
//					new Thread(new Runnable() {
//						@Override
//						public void run() {
//							System.out.println("Pickup order:: " + orderCode);
//							pickup(orderCode);
//						}
//					}).start();
//					Thread.sleep(300l);
//				} catch(Exception ex) {
//					ex.printStackTrace();
//				}
////				break;
//			}
//		}
//		
//		System.out.println("done");
//		try {
//			Thread.sleep(3600*1000l);
//		} catch (InterruptedException e) {
//			// TODO Auto-generated catch block
//			e.printStackTrace();
//		}
//	}
//	
//	private static List<String> dropoffOrdersByHub() {
//		String url = "https://alpha.ilogic.vn:8080/auth/app/debug/orders/by-hub?serviceId=iLogic_Testing&hubCodes=HQ7-03&orderTypes=EXTERNAL_LEL&dropOff=true";
//		String response = doGet(url);
////		System.out.println(response);
//		Gson gs = new Gson();
//		List<String> fromJson = gs.fromJson(response, List.class);
//		return fromJson;
//	}
//	
//	private static List<String> pickupOrdersByHub() {
//		String url = "https://alpha.ilogic.vn:8080/auth/app/debug/orders/by-hub?serviceId=iLogic_Testing&hubCodes=HQ7-03&orderTypes=EXTERNAL_LEL&pickup=true";
//		String response = doGet(url);
////		System.out.println(response);
//		Gson gs = new Gson();
//		List<String> fromJson = gs.fromJson(response, List.class);
//		return fromJson;
//	}
//	
//	private static String dropOff(String orderCode, String token) {
//		String url = "https://alpha.ilogic.vn:8080/auth/locker/debug/complete/dropoff/"+orderCode;
//		return doGet(url, token);
//	}
//	
//	private static String pickup(String orderCode) {
//		String url = "https://alpha.ilogic.vn:8080/auth/locker/debug/complete/pickup/"+orderCode;
//		return doGet(url);
//	}
//	
//	private static String doGet(String url) {
//		return doGet(url, null);
//	}
//	
//	private static String doGet(String url, String token) {
//		HttpHeaders headers = new HttpHeaders();
//		headers.add("Content-Type", "application/json");
//		if(token != null) {
//			headers.add("Authorization", "Bearer " + token);
//		}
//		
//		String requestBody = null;
//		HttpEntity<String> request = new HttpEntity<String>(requestBody, headers);
//
//		RestTemplate restTemplate = new RestTemplate();
//		
//		ResponseEntity<String> responseEntity = restTemplate.exchange(
//				url, HttpMethod.GET, request, String.class);
//		
//		String responseStr = responseEntity.getBody();
//		return responseStr;
//	}
//	
//	@GetMapping("/debug/monitor/locker")
//	public @ResponseBody Boolean monitorLockers() {
//		this.lockerScheduledService.monitorLockers();
//		return true;
//	}
//	
//    @GetMapping("/debug/detail/{orderCode}")
//	public @ResponseBody ResponseWrapper debugOrderDetail(
//			@PathVariable("orderCode") String orderCode,
//			@RequestParam(required=false) String qrGeneratorUrl,
//			@RequestParam(required=false) String pickup,
//			@RequestParam(required=false) String manualOpenBox,
//			@RequestParam(required=false) String offline) {
//		ResponseWrapper resp = new ResponseWrapper(true);
//		resp.setData(orderBookingService.debugOrderDetail(orderCode, qrGeneratorUrl, pickup, manualOpenBox, offline));
//		return resp;
//	}
//	// debug end
    
    // debug drop off order begin
	@GetMapping("/drop-off/submit-order")
	public @ResponseBody ResponseWrapper debugDropOffSubmitOrder(
			@RequestParam String apiKey,
			@RequestParam String hubCode,
			@RequestParam(required = false) Integer numOfOrders) {
		ResponseWrapper resp = new ResponseWrapper(true);
		try {
			logger.info("debugCompleteDropOffOrder:: apiKey {} - numOfOrders {}", 
					apiKey, numOfOrders);
			
			if(numOfOrders == null) {
				numOfOrders = 1;
			}
			List<String> orderIds = new ArrayList<>();
			for(int i=0; i<numOfOrders; i++) {
				try {
					String waybillNo = this.keyService.generateRandomKey(10);
					ExternalOrderPartial createExternalOrderBookingPartial = this.externalDropOffBoxBookingService.createExternalOrderBookingPartial(
							apiKey, waybillNo, OrderType.DROP_OFF_BOX_BOOKING, null, null, hubCode);
					orderIds.add(waybillNo);
				} catch(Exception ex) {
					ex.printStackTrace();
				}
			}
			resp.setData(orderIds);
			resp.setSuccess(true);
		} catch (Exception ex) {
			resp.setError(ex.getMessage());
		}
		return resp;
	}
    // debug drop off order end
    
	// debug return order begin
	@GetMapping("/return/submit-order")
	public @ResponseBody ResponseWrapper debugReturnSubmitOrder(
			@RequestParam String apiKey,
			@RequestParam(required=false) String consigneePhone,
			@RequestParam(required=false) String consigneeEmail,
			@RequestParam(required=false) String hubCode,
			@RequestParam(required = false) Integer numOfOrders,
			@RequestParam(required = false, defaultValue = "0") Long codAmount) {
		ResponseWrapper resp = new ResponseWrapper(true);
		try {
			logger.info("debugCompleteDropOffOrder:: apiKey {} - numOfOrders {}", 
					apiKey, numOfOrders);
			
			if(numOfOrders == null) {
				numOfOrders = 1;
			}
			List<String> orderIds = new ArrayList<>();
			for(int i=0; i<numOfOrders; i++) {
				try {
					String waybillNo = this.keyService.generateRandomKey(10);
					ExternalOrderPartial createExternalOrderBookingPartial = this.externalDropOffBoxBookingService.createExternalOrderBookingPartial(
							apiKey, waybillNo, OrderType.RETURN_BOX_BOOKING, consigneePhone, consigneeEmail, hubCode, codAmount);
					orderIds.add(waybillNo);
				} catch(Exception ex) {
					ex.printStackTrace();
				}
			}
			resp.setData(orderIds);
			resp.setSuccess(true);
		} catch (Exception ex) {
			resp.setError(ex.getMessage());
		}
		return resp;
	}
    // debug return order end
		
	// debug return order begin
	@GetMapping("/multi-order/submit-order")
	public @ResponseBody ResponseWrapper debugMultiOrderSubmitOrder(
			@RequestParam String apiKey,
			@RequestParam(required=false) String consigneePhone,
			@RequestParam(required=false) String consigneeEmail,
			@RequestParam(required=false) String hubCode,
			@RequestParam(required = false) Integer numOfOrders,
			@RequestParam(required = false, defaultValue = "0") Long codAmount) {
		ResponseWrapper resp = new ResponseWrapper(true);
		try {
			logger.info("debugCompleteDropOffOrder:: apiKey {} - numOfOrders {}", 
					apiKey, numOfOrders);
			
			if(numOfOrders == null) {
				numOfOrders = 1;
			}
			List<String> orderIds = new ArrayList<>();
			for(int i=0; i<numOfOrders; i++) {
				try {
					String waybillNo = this.keyService.generateRandomKey(10);
					ExternalOrderPartial createExternalOrderBookingPartial = this.externalDropOffBoxBookingService.createExternalOrderBookingPartial(
							apiKey, waybillNo, OrderType.MULTI_ORDER_BOX_BOOKING, consigneePhone, consigneeEmail, hubCode, codAmount);
					orderIds.add(waybillNo);
				} catch(Exception ex) {
					ex.printStackTrace();
				}
			}
			resp.setData(orderIds);
			resp.setSuccess(true);
		} catch (Exception ex) {
			resp.setError(ex.getMessage());
		}
		return resp;
	}
    // debug return order end
		
//    // debug saas begin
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
//						consigneeName, consigneePhone, consigneeEmail, dropOffAddress, partnerHubCode, codAmount);
//				orderCodes.add(poOrder.getOrderBooking().getOrderCode());
//			} catch(Exception ex) {
//				ex.printStackTrace();
//			}
//		}
//		resp.setData(orderCodes);
//		return resp;
//	}
//    // debug saas end
    
}
