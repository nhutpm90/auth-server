package com.ilogic.microservices.auth.api;

import java.io.IOException;
import java.io.InputStream;
import java.lang.reflect.UndeclaredThrowableException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.apache.commons.lang.RandomStringUtils;
import org.apache.commons.lang.StringUtils;
import org.apache.tomcat.jdbc.pool.DataSource;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.data.domain.PageRequest;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.util.UriComponentsBuilder;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.ilogic.microservices.ResponseWrapper;
import com.ilogic.microservices.auth.model.Box;
import com.ilogic.microservices.auth.model.BoxSize;
import com.ilogic.microservices.auth.model.Hub;
import com.ilogic.microservices.auth.model.OfferType;
import com.ilogic.microservices.auth.model.OperatorType;
import com.ilogic.microservices.auth.model.common.SortingOption;
import com.ilogic.microservices.auth.model.external.ExternalApiKey;
import com.ilogic.microservices.auth.model.external.ExternalOrderBooking;
import com.ilogic.microservices.auth.model.external.ExternalOrderPartial;
import com.ilogic.microservices.auth.model.external.ExternalPartnerHubProfile;
import com.ilogic.microservices.auth.model.external.ExternalPartnerResourceProfile;
import com.ilogic.microservices.auth.model.external.ExternalPaymentRule;
import com.ilogic.microservices.auth.model.external.ExternalUsers;
import com.ilogic.microservices.auth.model.external.standard.wrapper.ExternalPartnerHubTriggerType;
import com.ilogic.microservices.auth.model.external.wrapper.ExternalDeliveryWrapper;
import com.ilogic.microservices.auth.model.external.wrapper.ExternalHubProfileWrapper;
import com.ilogic.microservices.auth.model.external.wrapper.ExternalOrderWrapper;
import com.ilogic.microservices.auth.model.locker.LockerAction;
import com.ilogic.microservices.auth.model.marketing.MarketingNotification;
import com.ilogic.microservices.auth.model.offer.BoxApplyType;
import com.ilogic.microservices.auth.model.offer.Offer;
import com.ilogic.microservices.auth.model.offer.OfferAccountApplyType;
import com.ilogic.microservices.auth.model.offer.OfferApplyRangeType;
import com.ilogic.microservices.auth.model.offer.OfferPartnerApplyType;
import com.ilogic.microservices.auth.model.order.OrderBooking;
import com.ilogic.microservices.auth.model.route.Location;
import com.ilogic.microservices.auth.model.wrapper.BaseAccountWrapper;
import com.ilogic.microservices.auth.model.wrapper.BoxWrapper;
import com.ilogic.microservices.auth.model.wrapper.HubDetailWrapper;
import com.ilogic.microservices.auth.model.wrapper.SubBoxWrapper;
import com.ilogic.microservices.auth.partner.service.ExternalAccountService;
import com.ilogic.microservices.auth.partner.service.ExternalBoxTokenUtilsService;
import com.ilogic.microservices.auth.partner.service.ExternalOrderUtilsService;
import com.ilogic.microservices.auth.repo.BoxRepo;
import com.ilogic.microservices.auth.repo.HubRepo;
import com.ilogic.microservices.auth.repo.externalapikey.ExternalPartnerHubProfileRepo;
import com.ilogic.microservices.auth.repo.externalapikey.ExternalPartnerResourceProfileRepo;
import com.ilogic.microservices.auth.repo.externalapikey.ExternalPartnerTicketRepo;
import com.ilogic.microservices.auth.repo.externalapikey.ExternalUsersRepo;
import com.ilogic.microservices.auth.repo.externalorder.ExternalPaymentRuleRepo;
import com.ilogic.microservices.auth.repo.order.OrderBookingRepo;
import com.ilogic.microservices.auth.repo.route.LocationRepo;
import com.ilogic.microservices.auth.service.AccountService;
import com.ilogic.microservices.auth.service.BoxService;
import com.ilogic.microservices.auth.service.BoxTokenService;
import com.ilogic.microservices.auth.service.DriverService;
import com.ilogic.microservices.auth.service.HubService;
import com.ilogic.microservices.auth.service.OrderBookingService;
import com.ilogic.microservices.auth.service.StatisticService;
import com.ilogic.microservices.auth.service.audit.ActionTrackingService;
import com.ilogic.microservices.auth.service.exception.AccountCreateException;
import com.ilogic.microservices.auth.service.exception.BoxException;
import com.ilogic.microservices.auth.service.exception.OrderException;
import com.ilogic.microservices.auth.service.external.ExternalDeliveryService;
import com.ilogic.microservices.auth.service.external.ExternalHubService;
import com.ilogic.microservices.auth.service.externalapikey.ExternalApiKeyService;
import com.ilogic.microservices.auth.service.externalorder.ExternalOrderBookingService;
import com.ilogic.microservices.auth.service.externalorder.ExternalPartnerApiService;
import com.ilogic.microservices.auth.service.file.parser.ExcelDataWrapper;
import com.ilogic.microservices.auth.service.file.parser.ExcelUtils;
import com.ilogic.microservices.auth.service.file.parser.OriflameExcelParser;
import com.ilogic.microservices.auth.service.org.PartnerAccountService;
import com.ilogic.microservices.auth.service.schedule.BookingScheduledService;
import com.ilogic.microservices.auth.service.schedule.ExternalBoxBookingScheduledService;
import com.ilogic.microservices.auth.service.schedule.LockerScheduledService;
import com.ilogic.microservices.auth.service.schedule.PartnerScheduledService;
import com.ilogic.microservices.auth.util.AuthConstant;
import com.ilogic.microservices.auth.util.RestUtil;
import com.ilogic.microservices.model.marketing.MarketingNotificationType;
import com.ilogic.microservices.model.order.OrderStatus;
import com.ilogic.microservices.model.order.OrderType;

@RestController
@PreAuthorize("hasRole('ADMIN') or hasRole('PARTNER')")
@RequestMapping("/partner")
public class PartnerApi {	
	
	private static Logger logger = LoggerFactory.getLogger(PartnerApi.class);
	
	@Autowired
	PartnerAccountService partnerAccountService;
	
	@Autowired
	ExternalApiKeyService externalApiKeyService;	
	
	@Autowired
	ExternalOrderBookingService externalOrderBookingService;	
	
	@Autowired
	ExternalBoxTokenUtilsService externalBoxTokenUtilsService;
	
	@Autowired
	HubService hubService;
	
	@Autowired
	StatisticService statisticService;
	
	@Autowired
	ActionTrackingService auditService;
	
	@Autowired
	AccountService accountService;
	
	@Autowired
	ExternalOrderUtilsService externalOrderUtilsService;
	
	@Autowired
	OrderBookingRepo orderBookingRepo;
	
	@Autowired
	BoxTokenService boxTokenService;
	
	@Autowired
	OrderBookingService orderBookingService;
	
	@Autowired
	DriverService driverService;
	
	@Autowired
	ExternalAccountService externalAccountService;
	
	@Autowired
	RestUtil restUtil;
	
	@Autowired
	ExternalDeliveryService externalDeliveryService;
	
	@Autowired
	ExternalPartnerTicketRepo externalPartnerTicketRepo;
	
	@Autowired
	ExternalPartnerHubProfileRepo externalPartnerHubProfileRepo;
	
	@Autowired
	ExternalPartnerResourceProfileRepo externalPartnerResourceProfileRepo;
	
	@Autowired
	ExternalUsersRepo externalUsersRepo;
	
	@Autowired
	ExternalHubService externalHubService;
	
	@Autowired
	HubRepo hubRepo;
	
	@Autowired
	LocationRepo locationRepo;
	
	@Autowired
	BoxService boxService;
	
	@Autowired
	ExternalPaymentRuleRepo externalPaymentRuleRepo;
	
	@Autowired
	ExternalPartnerApiService externalPartnerApiService;
	
	@Value("${live.minutes}")
	int liveMinutes;
	
	@GetMapping("/accounts")
	public @ResponseBody ResponseWrapper filterAccounts(
			@RequestParam String serviceId,
			@RequestParam(required = false) String keyword,
			@RequestParam(defaultValue = "0") int page,
			@RequestParam(defaultValue = "50") int size){
		ResponseWrapper resp = new ResponseWrapper(true);
		resp.setData(partnerAccountService.filterAccounts(serviceId, keyword, null, null, page, size));
		return resp;
	}	
	
	@PostMapping("/account/new")
	public @ResponseBody ResponseWrapper newAccount(
			@RequestParam String serviceId,
			@RequestParam String partnerName,
			@RequestParam(required = false) String fullName,
			@RequestParam String phoneNumber,
			@RequestParam(required = false) String email,
			@RequestParam(required = false) String password){
		ResponseWrapper resp = new ResponseWrapper(true);
		try {
			resp.setData(partnerAccountService.newPartnerAccount(
				serviceId, partnerName,
				fullName, phoneNumber, email, password));
		} catch (AccountCreateException aEx) {
			resp.setError(aEx.getErrorCode());
		}
		return resp;
	}	 
	
	@PostMapping("/account/add")
	public @ResponseBody ResponseWrapper addAccount(
			@RequestParam String serviceId,
			@RequestParam String partnerName,
			@RequestParam String phoneNumber,
			@RequestParam(required = false) String fullName,
			@RequestParam(required = false) String email,
			@RequestParam(required = false) String password) {
		ResponseWrapper resp = new ResponseWrapper(true);
		try {
			resp.setData(partnerAccountService.addPartnerAccount(
				serviceId, partnerName, phoneNumber,fullName, email, password));
		} catch (AccountCreateException aEx) {
			resp.setError(aEx.getErrorCode());
		}
		return resp;
	}	 

	@PostMapping("/account/remove")
	public @ResponseBody ResponseWrapper removeAccount(
			@RequestParam String serviceId,
			@RequestParam String partnerName,
			@RequestParam String phoneNumber){
		ResponseWrapper resp = new ResponseWrapper(true);
		try {
			resp.setData(partnerAccountService.removePartnerAccount(
				serviceId, partnerName, phoneNumber));
		} catch (AccountCreateException aEx) {
			resp.setError(aEx.getErrorCode());
		}
		return resp;
	}	
	
	@PostMapping("/account/forgotPassword")
	public @ResponseBody ResponseWrapper forgotPassword(
			@RequestParam String username,
			@RequestParam String email){
		ResponseWrapper resp = new ResponseWrapper(true);
		try {
			resp.setData(accountService.forgotPassword(username, email));
		} catch (UsernameNotFoundException ex) {
			resp.setError(AuthConstant.ERR_USERNAME_NOTFOUND);
		}
		return resp;
	}	
	
	@GetMapping("/api")
	public @ResponseBody ResponseWrapper apiKeyInfo(
			@RequestParam String serviceId,
			@RequestParam String partnerName){
		ResponseWrapper resp = new ResponseWrapper(true);
		resp.setData(externalApiKeyService.apiKeyInfo(
			serviceId, partnerName));
		return resp;
	}	
	
	@GetMapping("/orders")
	public @ResponseBody ResponseWrapper filterOrders(
			@RequestParam String serviceId,
			@RequestParam(required = false) List<String> orderCodes,
			@RequestParam(required = false) List<OrderType> orderTypes,
			@RequestParam(required = false) List<OrderStatus> statuses,
			@RequestParam(required = false) String keyword,
			@RequestParam(required = false) SortingOption sortingOption,
			@RequestParam(required = false) @DateTimeFormat(pattern = "dd-MM-yyyy") Date fromDate,
			@RequestParam(required = false) @DateTimeFormat(pattern = "dd-MM-yyyy") Date toDate,
			@RequestParam(defaultValue = "0") int page,
			@RequestParam(defaultValue = "50") int size){
		ResponseWrapper resp = new ResponseWrapper(true);
		if(orderTypes == null || orderTypes.isEmpty()) {
			orderTypes = new ArrayList<>();
			orderTypes.add(OrderType.EXTERNAL_LEL);
		}
		resp.setData(externalOrderBookingService.filterByServiceIdNew(
				serviceId, fromDate, toDate, orderCodes, orderTypes, statuses, 
				keyword, sortingOption, 
				page, size));
		return resp;
	}

	/**
	 * Monitor iLogic Box 
	 * @param hubType
	 * @return
	 */	
	@GetMapping("/lockers/monitor")
	public @ResponseBody ResponseWrapper monitorLockers(
			@RequestParam String serviceId,
			@RequestParam(required = false) String keyword,
			@RequestParam(defaultValue = "0") int page, 
			@RequestParam(defaultValue = "50") int size) {
		ResponseWrapper resp = new ResponseWrapper(true);
		resp.setData(
				hubService.monitorLockers(serviceId, keyword, page, size));
		return resp;
	}
	
	/**
	 * Locker statistics report
	 * @param hubType
	 * @return
	 */	
	@GetMapping("/lockers/report")
	public @ResponseBody ResponseWrapper reportLockers(
			@RequestParam String serviceId,
			@RequestParam(required = false) String keyword,
			@RequestParam(required = false) @DateTimeFormat(pattern = "dd-MM-yyyy") Date fromDate,
			@RequestParam(required = false) @DateTimeFormat(pattern = "dd-MM-yyyy") Date toDate) {
		ResponseWrapper resp = new ResponseWrapper(true);
		resp.setData(statisticService.reportLockers(serviceId, keyword, fromDate, toDate));
		return resp;
	}
	
	@GetMapping("/sms")
	public @ResponseBody ResponseWrapper auditSms(
			@RequestParam String serviceId,
			@RequestParam(required = false) String keyword,
			@RequestParam(defaultValue = "0") int page, 
			@RequestParam(defaultValue = "50") int size) {
		ResponseWrapper resp = new ResponseWrapper(true);
		resp.setData(
				auditService.auditSms(serviceId, keyword, page, size));
		return resp;
	}
	
	@PostMapping("/account/roles")
	public @ResponseBody ResponseWrapper addOrUpdateAccountRoles(
			@RequestParam String serviceId,
			@RequestParam String username,
			@RequestParam(required = false) List<String> roles,
			@RequestParam(required = false) String collectOverdueType,
			@RequestParam(required = false) List<String> overdueHubCodes){
		ResponseWrapper resp = new ResponseWrapper(true);
		resp.setData(partnerAccountService.addOrUpdatePartnerAccountRoles(serviceId, username, roles,
				collectOverdueType, overdueHubCodes));
		return resp;
	}
	
	@GetMapping("/orders/token")
	public @ResponseBody ResponseWrapper dropOffToken(
			@RequestParam String serviceId,
			@RequestParam String orderCode) {
		ResponseWrapper resp = new ResponseWrapper(true);
		resp.setData(this.externalBoxTokenUtilsService.getOpenBoxToken(serviceId, orderCode, true));
		return resp;
	}
	
	@GetMapping("/{hubCode}/boxes")
	public @ResponseBody ResponseWrapper boxes(
			@PathVariable String hubCode){
		ResponseWrapper resp = new ResponseWrapper(true);
		List hubs = hubService.filterOperationHubs(false, hubCode, null, null, null, 0, 10);
		if(hubs != null && !hubs.isEmpty()) {
			HubDetailWrapper temp = (HubDetailWrapper) hubs.get(0);
			
			HubDetailWrapper ret = new HubDetailWrapper();
			ret.setLive(temp.isLive());
			ret.setHub(temp.getHub());
			ret.setBoxes(temp.getBoxes());
			
			List<BoxWrapper> boxes = ret.getBoxes();
			for(BoxWrapper box : boxes) {
				List<SubBoxWrapper> orderCodes = box.getOrderCodes();
				if(orderCodes != null && !orderCodes.isEmpty()) {
					SubBoxWrapper subBoxWrapper = orderCodes.get(0);
					String orderCode = subBoxWrapper.getOrderCode();
					subBoxWrapper.setToken(null);
					if(orderCode != null) {
						OrderBooking orderBooking = this.orderBookingRepo.findByOrderCode(orderCode);
						if(orderBooking != null) {
							OrderStatus orderStatus = orderBooking.getOrderStatus();
							box.setOrderStatus(orderStatus);
							box.setWaybillNo(orderBooking.getPartnerWaybill());
						}
					}
				}
			}
			ret.getHub().setBoxes(null);
			
			resp.setData(ret);
		}
		return resp;
	}
	
	@GetMapping("/{hubCode}/overtime")
	public @ResponseBody ResponseWrapper overtimeOrders(
			@PathVariable(name = "hubCode") String hubCode ){
		ResponseWrapper resp = new ResponseWrapper(true);
		try {
			resp.setData(this.externalOrderUtilsService.overtimeOrders(hubCode));
		} catch (OrderException oEx) {
			resp.setError(oEx.getErrorCode());
		} catch (UndeclaredThrowableException e) {
			resp.setError(e.getUndeclaredThrowable().getMessage());
		}
		return resp;
	}
	
	@GetMapping("/{hubCode}/{orderCode}/returned-token")
	public @ResponseBody ResponseWrapper getReturnedToken(
			@PathVariable(name = "hubCode") String hubCode,
			@PathVariable(name = "orderCode") String orderCode){
		ResponseWrapper resp = new ResponseWrapper(true);
		try {
			resp.setData(boxTokenService.generateReturnedToken(hubCode, orderCode));
		} catch (BoxException bex) {
			resp.setError(bex.getErrorCode());
		}
		return resp;
    }	
	
	@PostMapping("/orders/{orderCode}/release")
	public @ResponseBody ResponseWrapper cleanUpBox(@PathVariable String orderCode) {
		ResponseWrapper resp = new ResponseWrapper(true);
		resp.setData(this.externalOrderUtilsService.releaseOrder(orderCode));
		return resp;
	}
	
	/**
	 * Only enable to clean up empty boxes.
	 * @param hubCode
	 * @return
	 */
	@GetMapping("/clean/{hubCode}")
	public @ResponseBody ResponseWrapper cleanUpLocker(
			@PathVariable(name = "hubCode") String hubCode){
		ResponseWrapper resp = new ResponseWrapper(true);
		resp.setData(hubService.cleanUpLocker(hubCode));
		return resp;
	}
	
	@PostMapping("/driver/offline")
	public @ResponseBody ResponseWrapper setOffline() {
		ResponseWrapper resp = new ResponseWrapper(true);
		driverService.unavailable();
		return resp;
	}
	
	@PostMapping("/driver/online")
	public @ResponseBody ResponseWrapper setOnline() {
		ResponseWrapper resp = new ResponseWrapper(true);
		driverService.readyToDrive();
		return resp;
	}
	
	@GetMapping("/dashboard")
	public @ResponseBody ResponseWrapper dashboard(
			@RequestParam String serviceId,
			@RequestParam(required = false) List<OrderType> orderTypes,
			@RequestParam(defaultValue = "0") int page,
			@RequestParam(defaultValue = "50") int size,
			@RequestParam(required = false) @DateTimeFormat(pattern = "dd-MM-yyyy") Date today_from,
			@RequestParam(required = false) @DateTimeFormat(pattern = "dd-MM-yyyy") Date today_to,
			@RequestParam(required = false) @DateTimeFormat(pattern = "dd-MM-yyyy") Date this_week_from,
			@RequestParam(required = false) @DateTimeFormat(pattern = "dd-MM-yyyy") Date this_week_to,
			@RequestParam(required = false) @DateTimeFormat(pattern = "dd-MM-yyyy") Date this_month_from,
			@RequestParam(required = false) @DateTimeFormat(pattern = "dd-MM-yyyy") Date this_month_to){
		ResponseWrapper resp = new ResponseWrapper(true);
		
		List<Object> todayData = externalOrderBookingService.filterByServiceIdNew(
				serviceId, today_from, today_to, null, orderTypes, null, 
				null, null, page, size);
		
		List<Object> thisWeekData = externalOrderBookingService.filterByServiceIdNew(
				serviceId, this_week_from, this_week_to, null, orderTypes, null, 
				null, null, page, size);
		
		List<Object> thisMonthData = externalOrderBookingService.filterByServiceIdNew(
				serviceId, this_month_from, this_month_to, null, orderTypes, null, 
				null, null, page, size);
		
		Map<String, Object> data = new HashMap<>();
		List<Integer> countOrderToday = this.countOrder(todayData);
		List<Integer> countOrderThisWeek = this.countOrder(thisWeekData);
		List<Integer> countOrderThisMonth = this.countOrder(thisMonthData);
		
		data.put("today", countOrderToday);
		data.put("thisWeek", countOrderThisWeek);
		data.put("thisMonth", countOrderThisMonth);
		
		List<BaseAccountWrapper> partnerDrivers = this.externalAccountService.partnerDrivers(serviceId, null, null);
		data.put("accounts", partnerDrivers);
		
//		data.put("today", todayData);
//		data.put("thisWeek", thisWeekData);
//		data.put("thisMonth", thisMonthData);
		
		resp.setData(data);
		return resp;
	}
	
	@GetMapping("/dashboard/location/{username}")
	public @ResponseBody ResponseWrapper location(@PathVariable String username){
		logger.info("location:: username {}", username);
		return this.restUtil.findDriverLocation(username);
	}
	
	private List<Integer> countOrder(List<Object> todayData) {
		int newOrder = 0;
		int inDeliveryOrder = 0;
		int completedOrder = 0;
		try {
			for(Object obj : todayData) {
				ExternalDeliveryWrapper data = (ExternalDeliveryWrapper) obj;
				ExternalOrderWrapper orderBooking = data.getOrderBooking();
				OrderStatus orderStatus = orderBooking.getOrderStatus();
				if(OrderStatus.PO_SUBMITTED.equals(orderStatus)
						|| OrderStatus.PO_DISPATCHED.equals(orderStatus)) {
					newOrder++;
				} else if(OrderStatus.PO_DELIVERED.equals(orderStatus)) {
					completedOrder++;
				} else {
					inDeliveryOrder++;
				}
			}
		} catch(Exception ex) {
			logger.error("countOrder:: ex {}", ex.getMessage());
		}
		List<Integer> ret = new ArrayList<>();
		ret.add(newOrder);
		ret.add(inDeliveryOrder);
		ret.add(completedOrder);
		return ret;
	}
	
	@GetMapping("/hubs")
	public @ResponseBody ResponseWrapper filterPartnerHub(
			@RequestParam String serviceId) {
		ResponseWrapper resp = new ResponseWrapper(true);
		try {
			resp.setData(externalDeliveryService.filterPartnerHub(serviceId));
		} catch (UndeclaredThrowableException e) {
			resp.setError(e.getUndeclaredThrowable().getMessage());
		}
		return resp;
	}
	
	@PostMapping("/hubs")
	public @ResponseBody ResponseWrapper addPartnerHub(
			@RequestParam String serviceId,
			@RequestParam String hubCode,
			@RequestParam String name,
			@RequestParam List<String> drivers) {
		ResponseWrapper resp = new ResponseWrapper(true);
		try {
			resp.setData(externalDeliveryService.addPartnerHub(serviceId, hubCode, name, drivers));
		} catch (UndeclaredThrowableException e) {
			resp.setError(e.getUndeclaredThrowable().getMessage());
		}
		return resp;
	}
	
	@PostMapping("/hubs/assign-driver")
	public @ResponseBody ResponseWrapper assignDriver(
			@RequestParam String serviceId,
			@RequestParam String hubCode,
			@RequestParam String name,
			@RequestParam List<String> drivers) {
		ResponseWrapper resp = new ResponseWrapper(true);
		try {
			resp.setData(externalDeliveryService.addPartnerHub(serviceId, hubCode, name, drivers));
		} catch (UndeclaredThrowableException e) {
			resp.setError(e.getUndeclaredThrowable().getMessage());
		}
		return resp;
	}
	
	@GetMapping("/tickets")
	public @ResponseBody ResponseWrapper filterPartnerTicket(
			@RequestParam String serviceId) {
		ResponseWrapper resp = new ResponseWrapper(true);
		try {
			resp.setData(this.externalPartnerTicketRepo.findByServiceId(serviceId));
		} catch (UndeclaredThrowableException e) {
			resp.setError(e.getUndeclaredThrowable().getMessage());
		}
		return resp;
	}
	
//	public static void main(String[] args) {
////		int total = 10;
////		for(int i=0;i<total;i++) {
////			givenUsingApache_whenGeneratingRandomStringBounded_thenCorrect();
////		}
////		getOffer();
//		createOffer();
//	}
	
	public static String givenUsingApache_whenGeneratingRandomStringBounded_thenCorrect() {
	    int length = 8;
	    boolean useLetters = true;
	    boolean useNumbers = true;
	    return RandomStringUtils.random(length, useLetters, useNumbers);
	}
	
	public static void getOffer() {
		try {
			HttpHeaders headers = new HttpHeaders();
			headers.add("Content-Type", "application/json");
			headers.add("Authorization", "Bearer eyJhbGciOiJSUzI1NiIsInR5cCI6IkpXVCJ9.eyJhdWQiOlsib2F1dGgyX2lkIl0sInVzZXJfbmFtZSI6InF1ZS5hbSIsInNjb3BlIjpbInJlYWQiLCJ3cml0ZSJdLCJleHAiOjE2MTQ0MDk5MjYsImF1dGhvcml0aWVzIjpbIlJPTEVfVVNFUiIsIlJPTEVfQURNSU4iXSwianRpIjoiYzFmMTgyZmQtMTZmYS00Yzk0LWFmOTItNGM5NWU5NTA0OWRkIiwiY2xpZW50X2lkIjoidHJ1c3RlZC1hcHAifQ.J4qRkx5yuY3zr0HKptRYa7o57OK7Npba9N6G2E9BR7pW-h6GrsruEU-s_jv1l7s3opjzsDYFs3c-DcG1YFq6cf0DF_l8bpnYLjkVbxlkzdwdz7wEjvAxa35zbKbuep6kV7SStIvlcAB884cbZdwJWSqhUXQAHgYhlq7qe-PiVGg40QT3baat6zOsETK8qIqZn3OcxK-un_6xocImB7pYC-VaNwHlgbQfd8eJqLyZjUuq31Um1sOLH2JOreQM9tzGBRZP8qO_IuUNeQ9Wgv-5Hsc-PYCVB3T9Fd5MzTbLSWVGU40KMwgWpQ47l2xp6IoGTRkgImTWACt6UxzuGA-nVw");
			
			String url = "https://ilogic.vn:8080/auth/offers/nt2601";
			
			
			HttpEntity<String> request = new HttpEntity<String>(null, headers);
			RestTemplate restTemplate = new RestTemplate();
			
			ResponseEntity<ResponseWrapper> responseEntity = restTemplate.exchange(
					url, HttpMethod.GET, request, ResponseWrapper.class);
			
			Object data = responseEntity.getBody().getData();
			
			Gson gs = new Gson();
			
			String jsonData = gs.toJson(data);
			System.out.println(jsonData);
//			Offer offer = gs.fromJson(jsonData, Offer.class);
			
//			System.out.println(gs.toJson(offer));

		} catch (Exception ex) {
			ex.printStackTrace();
		}
		
	}
	
//	public static void createOffer() {
//		Gson gs = new Gson();
//		
//		HttpHeaders headers = new HttpHeaders();
//		headers.add("Content-Type", "application/json");
//		
////		UriComponentsBuilder uriComponentsBuilder = UriComponentsBuilder.fromHttpUrl(
////				"https://alpha.ilogic.vn:8080/auth/offers");
//		
////		UriComponentsBuilder uriComponentsBuilder = UriComponentsBuilder.fromHttpUrl(
////				"https://ilogic.vn:8080/auth/offers");
//		
//		Offer requestBody = new Offer();
//		requestBody.setOfferCode("nt2602");
//		requestBody.setOfferType(OperatorType.PERCENTAGE);
//		
//		List<OrderType> orderTypes = new ArrayList<>();
//		orderTypes.add(OrderType.BOX_BOOKING);
//		requestBody.setOrderTypes(orderTypes);
//		
//		requestBody.setOfferValue(100L);
//		requestBody.setMaxOfferValue(40000L);
//		requestBody.setMinOrderTotalFee(0L);
//		requestBody.setBudgetLimit(40000L);
////		requestBody.setValidFrom(new Date());
////		requestBody.setValidTo(new Date());
//		requestBody.setApplyRangeType(OfferApplyRangeType.ALL_DAY);
//		requestBody.setAccountApplyType(OfferAccountApplyType.ALL);
//		requestBody.setAccRedemptionLimit(1);
//		
//		String requestBodyJSon = gs.toJson(requestBody);
//		HttpEntity<String> request = new HttpEntity<String>(requestBodyJSon, headers);
//
//		String url = uriComponentsBuilder.build().toUriString();
//		
//		RestTemplate restTemplate = new RestTemplate();
//		
//		ResponseEntity<String> responseEntity = restTemplate.exchange(
//				url, HttpMethod.POST, request, String.class);
//		
//		System.out.println(responseEntity.getBody());
//	}
	
	
	public static void main(String[] args) {
//		List<String> codes = Arrays.asList("40FB9DAB893273",
//				"E6B0964EFFD910",
//				"BBDF9F1CB478CA",
//				"CCBCAA2761A9EF",
//				"92CDEA3411F03F",
//				"AAB3B0E4DBFBD6");
		
//		for(String code : codes) {
//			createOffer(code);
//		}
		
		for(int i=4951;i<=5050;i++) {
			System.out.println(i);
		}
	}
	
	public static void createOffer(String code) {
//		Gson gs = new Gson();
		
		Gson gs = new GsonBuilder().setDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSSZ").create();
		
		HttpHeaders headers = new HttpHeaders();
		headers.add("Content-Type", "application/json");
		headers.add("Authorization", "Bearer eyJhbGciOiJSUzI1NiIsInR5cCI6IkpXVCJ9.eyJhdWQiOlsib2F1dGgyX2lkIl0sInVzZXJfbmFtZSI6InF1ZS5hbSIsInNjb3BlIjpbInJlYWQiLCJ3cml0ZSJdLCJleHAiOjE2MTYxMzUxMTYsImF1dGhvcml0aWVzIjpbIlJPTEVfVVNFUiIsIlJPTEVfQURNSU4iXSwianRpIjoiZjRkYTg5ZmUtYWZiMS00YjZhLTk3YzgtMGNhN2E4OTY1MTcxIiwiY2xpZW50X2lkIjoidHJ1c3RlZC1hcHAifQ.G2ovp1Kr4zsp1uzyDlVU7D61vIPsBmgwnJxE-ABuN4piQ4oY_7Q7yQmsaSJOk5E6LMvl9CrpISwR-h0KKnA35Q1teg-NpB9VmGy3Ganp3lg1Qosfp0ccb5SHzH8y7id0FSE1Cbhr0hhLHEO8fQpQWsKpAFW0MIFvGsiK-pgpqsi-HbIQLVQbSDkSpW1waZf9Cjecr0x7WEiqFSkmk_5d_Cy7xIOmpRamTmNxujo_syhUey50RtAh-4zH-TxGysbp6C1F15Vf_Fq0f3zq54M1XL9ox05cxDoI_TLxMk0jQw1dOMugF29TWyaKgrAzcYUp00PzHoGcjB6i-T7zINTzyg");
		
//		UriComponentsBuilder uriComponentsBuilder = UriComponentsBuilder.fromHttpUrl(
//				"https://alpha.ilogic.vn:8080/auth/offers");
		
//		UriComponentsBuilder uriComponentsBuilder = UriComponentsBuilder.fromHttpUrl(
//				"https://ilogic.vn:8080/auth/offers");
		
//		UriComponentsBuilder uriComponentsBuilder = UriComponentsBuilder.fromHttpUrl(
//				"https://alpha.ilogic.vn:8080/auth/marketing/create-new");
		
		UriComponentsBuilder uriComponentsBuilder = UriComponentsBuilder.fromHttpUrl(
				"https://ilogic.vn:8080/auth/marketing/create-new");
				
		MarketingNotification marketing = new MarketingNotification();
		marketing.setType(MarketingNotificationType.PROMOTION);
		
		Offer offer = new Offer();
		marketing.setOffer(offer);
		
		offer.setType(OfferType.PROMOTION);
		offer.setOfferCode(code);
		offer.setOfferType(OperatorType.PERCENTAGE);
		
		List<OrderType> orderTypes = new ArrayList<>();
		orderTypes.add(OrderType.BOX_BOOKING);
		offer.setOrderTypes(orderTypes);
		
		offer.setOfferValue(100L);
		offer.setMaxOfferValue(null);
		offer.setMinOrderTotalFee(0L);
		offer.setBudgetLimit(null);
		offer.setValidFrom(new Date());
		offer.setValidTo(new Date());
		offer.setAccountApplyType(OfferAccountApplyType.ALL);
		offer.setPartnerApplyType(OfferPartnerApplyType.NONE);
		offer.setApplyRangeType(OfferApplyRangeType.ALL_DAY);
		
		offer.setRedemptionLimit(1L);
		offer.setAccRedemptionLimit(1);
		offer.setIsActive(true);
		offer.setShownInRewards(false);
		offer.setBoxApplyType(BoxApplyType.ALL);
		
		
		String requestBodyJSon = gs.toJson(marketing);
		System.out.println(requestBodyJSon);
		
		HttpEntity<String> request = new HttpEntity<String>(requestBodyJSon, headers);

		String url = uriComponentsBuilder.build().toUriString();
		
		RestTemplate restTemplate = new RestTemplate();
		
		ResponseEntity<String> responseEntity = restTemplate.exchange(
				url, HttpMethod.POST, request, String.class);
		
		System.out.println(responseEntity.getBody());
	}
	
	// vnpost begin
	@GetMapping("/hub-profiles")
	public @ResponseBody ResponseWrapper hubProfiles(){
		ResponseWrapper resp = new ResponseWrapper(true);
		resp.setData(this.externalPartnerHubProfileRepo.findAll());
		return resp;
	}
	
	@PostMapping("/hub-profiles")
	public @ResponseBody ResponseWrapper addPartnerProfile(@RequestBody ExternalPartnerHubProfile externalPartnerHubProfile){
		ResponseWrapper resp = new ResponseWrapper(false);
		try {
			String profileCode = externalPartnerHubProfile.getProfileCode();
			ExternalPartnerHubProfile profile = this.externalPartnerHubProfileRepo.findByProfileCode(profileCode);
			if(profile != null) {
				profile.getHubCodes().clear();
				profile.getHubCodes().addAll(externalPartnerHubProfile.getHubCodes());
				profile.setIsActive(externalPartnerHubProfile.getIsActive());
				profile.setServiceId(externalPartnerHubProfile.getServiceId());
				profile.setInstantOrderLimit(externalPartnerHubProfile.getInstantOrderLimit());
				profile.setProfileType(externalPartnerHubProfile.getProfileType());
				profile.setRentBoxFee(externalPartnerHubProfile.getRentBoxFee());
				profile.setOverdueFee(externalPartnerHubProfile.getOverdueFee());
			} else {
				profile = externalPartnerHubProfile;
			}
			resp.setData(this.externalPartnerHubProfileRepo.save(profile));
			resp.setSuccess(true);
		} catch (Exception ex) {
			logger.info("addPartnerProfile:: {}", ex.getMessage());
		}
		return resp;
	}
	
	@GetMapping("/hub-profiles/{profileCode}")
	public @ResponseBody ResponseWrapper filterPartnerProfile(
			@PathVariable String profileCode){
		ResponseWrapper resp = new ResponseWrapper(true);
		resp.setData(this.externalPartnerHubProfileRepo.findByProfileCode(profileCode));
		return resp;
	}
	
	public HubDetailWrapper toHubDetailWrapper(String hubCode, boolean hasBoxDetail) {
		HubDetailWrapper ret = null;
		
		Hub hub = this.hubService.findByHubCode(hubCode);
		if(hub != null) {
			ret = new HubDetailWrapper(hub, this.liveMinutes, true);
			
			ret.liveCheck(hub.getHubType(), hub.getLiveUpdated(), this.liveMinutes);
			
			Map<BoxSize, Integer> availableBoxes = boxService.getNumberOfAvailableBoxes("", hub.getCode());
			ret.setAvailableBoxes(availableBoxes);
			
			ret.setPlaceName(hub.getPlaceName());
			ret.setShortenMapUrl(hub.getShortenMapUrl());
			ret.setMapUrl(hub.getMapUrl());
			ret.setLiveUpdated(hub.getLiveUpdated());
			
			if(hasBoxDetail) {
				List<BoxWrapper> boxesWrapper = new ArrayList<>();
				ret.setBoxes(boxesWrapper);
				
				List<Box> boxes = hub.getBoxes();
				for(Box box : boxes) {
					BoxWrapper boxWrapper = new BoxWrapper(box);
					List<SubBoxWrapper> orders = boxWrapper.getOrderCodes();
					for(SubBoxWrapper order : orders) {
						String waybill = null;
						try {
							String orderCode = order.getOrderCode();
							ExternalOrderBooking externalOrderBooking = this.externalOrderBookingService.findByOrderCode(orderCode);
							if(externalOrderBooking != null) {
								List<ExternalOrderPartial> partials = externalOrderBooking.getPartials();
								if(partials != null && !partials.isEmpty()) {
									waybill = partials.get(0).getWaybill();
								}
							}
						} catch(Exception ex) {
							logger.error("toHubDetailWrapper:: {}", ex.getMessage());
						}
						order.setWaybill(waybill);
					}
					boxesWrapper.add(boxWrapper);
				}
			}
		}
		return ret;
	}
	
	@GetMapping("/hub-management")
	public @ResponseBody ResponseWrapper filterHubs(
			@RequestParam String serviceId) {
		ResponseWrapper resp = new ResponseWrapper(true);
		try {
			ExternalApiKey externalApiKey = this.externalApiKeyService.findByServiceId(serviceId);
			ExternalHubProfileWrapper hubProfileWrapper = this.externalHubService.hubProfileData(externalApiKey);
			
			List<HubDetailWrapper> ownHubDetails = new ArrayList<>();
			List<HubDetailWrapper> partnerHubDetails = new ArrayList<>();
			
			List<String> ownHubs = hubProfileWrapper.getOwnHubs();
			for(String hubCode : ownHubs) {
//				Hub hub = this.hubService.findByHubCode(hubCode);
//				if(hub != null) {
//					HubDetailWrapper hubDetailWrapper = new HubDetailWrapper(hub, this.liveMinutes, false);
//					hubDetailWrapper.liveCheck(hub.getHubType(), hub.getLiveUpdated(), this.liveMinutes);
////					hubDetailWrapper.setBoxes(null);
//					Map<BoxSize, Integer> availableBoxes = boxService.getNumberOfAvailableBoxes(serviceId, hub.getCode());
//					hubDetailWrapper.setAvailableBoxes(availableBoxes);
//					ownHubDetails.add(hubDetailWrapper);
//				}
				HubDetailWrapper hubDetailWrapper = this.toHubDetailWrapper(hubCode, false);
				if(hubDetailWrapper != null) {
					ownHubDetails.add(hubDetailWrapper);
				}
			}
			
			List<String> partnerHubs = hubProfileWrapper.getPartnerHubs();
			for(String hubCode : partnerHubs) {
//				Hub hub = this.hubService.findByHubCode(hubCode);
//				if(hub != null) {
//					HubDetailWrapper hubDetailWrapper = new HubDetailWrapper(hub, this.liveMinutes, false);
//					hubDetailWrapper.liveCheck(hub.getHubType(), hub.getLiveUpdated(), this.liveMinutes);
////					hubDetailWrapper.setBoxes(null);
//					Map<BoxSize, Integer> availableBoxes = boxService.getNumberOfAvailableBoxes(serviceId, hub.getCode());
//					hubDetailWrapper.setAvailableBoxes(availableBoxes);
//					partnerHubDetails.add(hubDetailWrapper);
//				}
				HubDetailWrapper hubDetailWrapper = this.toHubDetailWrapper(hubCode, false);
				if(hubDetailWrapper != null) {
					partnerHubDetails.add(hubDetailWrapper);
				}
			}
			hubProfileWrapper.setOwnHubDetails(ownHubDetails);
			hubProfileWrapper.setPartnerHubDetails(partnerHubDetails);
			
			resp.setData(hubProfileWrapper);
		} catch (UndeclaredThrowableException e) {
			resp.setError(e.getUndeclaredThrowable().getMessage());
		}
		return resp;
	}
	
	@GetMapping("/hub-management/{hubCode}")
	public @ResponseBody ResponseWrapper hubManagementDetail(
			@RequestParam String serviceId,
			@PathVariable String hubCode) {
		ResponseWrapper resp = new ResponseWrapper(true);
		try {
			ExternalApiKey externalApiKey = this.externalApiKeyService.findByServiceId(serviceId);
			ExternalHubProfileWrapper hubProfileWrapper = this.externalHubService.hubProfileData(externalApiKey);
			
			if(hubProfileWrapper.getAllHubs().contains(hubCode)) {
				HubDetailWrapper hubDetailWrapper = this.toHubDetailWrapper(hubCode, true);
				List<ExternalUsers> users = this.externalUsersRepo.findByServiceId(serviceId);
				hubDetailWrapper.setUsers(users);
				
				resp.setData(hubDetailWrapper);
				
			}
		} catch (Exception ex) {
			logger.warn("hubManagementDetail:: ex {}", ex.getMessage());
		}
		return resp;
	}
	
	@PostMapping("/hub-management/box/{boxId}/update")
	public @ResponseBody ResponseWrapper saveBoxStatus(
			@PathVariable Long boxId,
			@RequestParam boolean active){
		ResponseWrapper resp = new ResponseWrapper(true);
		resp.setData(boxService.saveStatus(boxId, active));
		return resp;
	}
	
	@PostMapping("/hub-management")
	public @ResponseBody ResponseWrapper updateHub(
			@RequestParam String serviceId,
			@RequestParam String code, 
			@RequestParam String address,
			@RequestParam boolean active,
			@RequestParam String placeName) {
		boolean result = false;
		try {
			Hub hub = this.hubService.findByHubCode(code);
			if(hub != null) {
				hub.setActive(active);
				List<Location> locations = locationRepo.findByAddress(address);
				if (locations.isEmpty()) {
//					hub.getLocation().setLat(lat);
//					hub.getLocation().setLng(lng);
					hub.getLocation().setAddress(address);
					hub.getLocation().setPlaceName(placeName);
//					hub.getLocation().setStreet(street);
//					hub.getLocation().setLevel1(level1);
//					hub.getLocation().setLevel2(level2);
				} else {
					Location location = locations.get(0);
					if (StringUtils.isEmpty(location.getPlaceName())) {
						location.setPlaceName(placeName);
					}
//					if (StringUtils.isEmpty(location.getLevel1())) {
//						location.setStreet(street);
//						location.setLevel1(level1);
//						location.setLevel2(level2);
//					}
					location = locationRepo.save(location);
					hub.setLocation(location);
				}
				if (!StringUtils.isEmpty(placeName)) {
					hub.setPlaceName(placeName);
				}
				hubRepo.saveAndFlush(hub);
				result = true;
				
				this.externalPartnerApiService.notifyHubStatusApi(serviceId, code, ExternalPartnerHubTriggerType.UPDATE_HUB);				
			}
		} catch (Exception ex) {
			logger.error("updateHub:: {}", ex.getMessage());
		}
		logger.info("updateHub:: code {} - address {} - active {} - placeName {} - result {}", 
				code, address, active, placeName, result);

		ResponseWrapper resp = new ResponseWrapper(result);
		return resp;
	}
	
	@PostMapping("/hub-management/action")
	public @ResponseBody ResponseWrapper doAction(
			@RequestParam String code,
			@RequestParam LockerAction action) {
		ResponseWrapper resp = new ResponseWrapper(true);
		Hub hub = this.hubService.findByHubCode(code);
		resp.setData(hubService.doAction(hub.getId(), action));
		return resp;
	}
	
//	public HubDetailWrapper updateHub(Long hubId, String name, String description,
//			String image, String code, String phone, HubType hubType,
//			Map<BoxSize, Long> capacity, Double lat, Double lng, String address, boolean active, Date startWorkingHour,
//			Date endWorkingHour, String placeName, String street, String level1, String level2,
//			String mapUrl, String shortenMapUrl, Boolean partnerHub) {
//		Hub hub = hubRepo.findOne(hubId);
//		if (hub == null) {
//			return null;
//		}
//		hub.setName(name);
//		if (!StringUtils.isEmpty(description)) {
//			hub.setDescription(description);
//		}
//		hub.setImage(image);
//		hub.setCode(code);
//		hub.setPhone(phone);
//		hub.setHubType(hubType);
//		hub.setCapacity(capacity);
//		hub.setStartWorkingHour(startWorkingHour);
//		hub.setEndWorkingHour(endWorkingHour);
//		hub.setActive(active);
//		List<Location> locations = locationRepo.findByAddress(address);
//		if (locations.isEmpty()) {
//
//			hub.getLocation().setLat(lat);
//			hub.getLocation().setLng(lng);
//			hub.getLocation().setAddress(address);
//			hub.getLocation().setPlaceName(placeName);
//			hub.getLocation().setStreet(street);
//			hub.getLocation().setLevel1(level1);
//			hub.getLocation().setLevel2(level2);
//		} else {
//			Location location = locations.get(0);
//			if (StringUtils.isEmpty(location.getPlaceName())) {
//				location.setPlaceName(placeName);
//			}
//			if (StringUtils.isEmpty(location.getLevel1())) {
//				location.setStreet(street);
//				location.setLevel1(level1);
//				location.setLevel2(level2);
//			}
//			location = locationRepo.save(location);
//			hub.setLocation(location);
//		}
//		if (!StringUtils.isEmpty(placeName)) {
//			hub.setPlaceName(placeName);
//		}
//		if (!StringUtils.isEmpty(mapUrl)) {
//			hub.setMapUrl(mapUrl);
//		}
//		if (!StringUtils.isEmpty(shortenMapUrl)) {
//			hub.setShortenMapUrl(shortenMapUrl);
//		}
//		if(partnerHub != null) {
//			hub.setPartnerHub(partnerHub);
//		}
//		return new HubDetailWrapper(hubRepo.saveAndFlush(hub));
//	}
	
	@GetMapping("/filter/dropoff-partials")
	public @ResponseBody ResponseWrapper filterDropOffPartials(
			@RequestParam(required = false) String serviceId,
			@RequestParam(required = false) List<String> orderCodes,
			@RequestParam(required = false) List<OrderType> orderTypes,
			@RequestParam(required = false) List<OrderStatus> statuses,
			@RequestParam(required = false) String keyword,
			@RequestParam(required = false, defaultValue = "created") String orderBy,
			@RequestParam(required = false) @DateTimeFormat(pattern = "dd-MM-yyyy") Date fromDate,
			@RequestParam(required = false) @DateTimeFormat(pattern = "dd-MM-yyyy") Date toDate,
			@RequestParam(required = false) List<String> waybills,
			@RequestParam(defaultValue = "0") int page,
			@RequestParam(defaultValue = "50") int size) {
		ResponseWrapper resp = new ResponseWrapper(true);
		resp.setData(orderBookingService.filterDropOffPartials(serviceId, fromDate, toDate, 
				orderCodes, waybills, orderTypes,
				statuses, keyword, orderBy, page, size));
		return resp;
	}
	
	@GetMapping("/report/dropoff-partials")
	public @ResponseBody ResponseWrapper reportDropOffPartials(
			@RequestParam(required = false) String serviceId,
			@RequestParam(required = false) List<String> orderCodes,
			@RequestParam(required = false) List<OrderType> orderTypes,
			@RequestParam(required = false) List<OrderStatus> statuses,
			@RequestParam(required = false) String keyword,
			@RequestParam(required = false, defaultValue = "updated") String orderBy,
			@RequestParam(required = false) @DateTimeFormat(pattern = "dd-MM-yyyy") Date fromDate,
			@RequestParam(required = false) @DateTimeFormat(pattern = "dd-MM-yyyy") Date toDate,
			@RequestParam(required = false) List<String> waybills,
			@RequestParam(required = false) List<String> hubCodes,
			@RequestParam(defaultValue = "0") int page,
			@RequestParam(defaultValue = "5000") int size) {
		ResponseWrapper resp = new ResponseWrapper(true);
		resp.setData(orderBookingService.reportDropOffPartials(serviceId, fromDate, toDate, 
				orderCodes, waybills, orderTypes,
				statuses, hubCodes, keyword, orderBy, page, size));
		return resp;
	}
	
	@GetMapping("/report/location-order")
	public @ResponseBody ResponseWrapper reportLocationPartials(
			@RequestParam(required = false) List<String> orderCodes,
			@RequestParam(required = false) @DateTimeFormat(pattern = "dd-MM-yyyy") Date fromDate,
			@RequestParam(required = false) @DateTimeFormat(pattern = "dd-MM-yyyy") Date toDate,
			@RequestParam(required = false) List<String> hubCodes,
			@RequestParam(defaultValue = "0") int page,
			@RequestParam(defaultValue = "5000") int size) {
		ResponseWrapper resp = new ResponseWrapper(true);
		resp.setData(orderBookingService.reportLocationOrder(orderCodes,fromDate,toDate,hubCodes,page,size));
		return resp;
	}
	
	@GetMapping("/report/test/payment-detail")
	public @ResponseBody ResponseWrapper testPaymentDetail(
			@RequestParam(required = false) Long transactionId) {
		ResponseWrapper resp = new ResponseWrapper(true);
		resp.setData(restUtil.getPaymentDetailNew(transactionId));
		return resp;
	}
	
	@GetMapping("/payment-rules/filter")
	public @ResponseBody ResponseWrapper filterPaymentRule(
			@RequestParam(required = false) String serviceId,
			@RequestParam(required = false) String paymentProvider,
			@RequestParam(required = false) String paymentMethod,
			@RequestParam(required = false) String ruleType) {
		logger.info("filterPaymentRule:: serviceId {} - paymentProvider {} - paymentMethod {} - ruleType {}", 
				serviceId, paymentProvider, paymentMethod, ruleType);
		ResponseWrapper resp = new ResponseWrapper(true);
		resp.setData(this.externalPaymentRuleRepo.findPaymentRuleByServiceId(serviceId, paymentProvider, paymentMethod,
				ruleType));
		return resp;
	}
	
	@GetMapping("/payment-rules")
	public @ResponseBody ResponseWrapper getPaymentRule(
			@RequestParam(required = false) String serviceId) {
		ResponseWrapper resp = new ResponseWrapper(true);
		resp.setData(this.externalPaymentRuleRepo.findPaymentRuleByServiceId(serviceId));
		return resp;
	}
	
	@PostMapping("/payment-rules")
	public @ResponseBody ResponseWrapper addPaymentRule(@RequestBody ExternalPaymentRule externalPaymentRule) {
		logger.info("addPaymentRule:: externalPaymentRule {}", new Gson().toJson(externalPaymentRule));
		ResponseWrapper resp = new ResponseWrapper(false);
		try {
			Long id = externalPaymentRule.getId();
			ExternalPaymentRule paymentRule = null;
			if(id != null) {
				paymentRule = this.externalPaymentRuleRepo.findOne(id);
			}
			if(paymentRule != null) {
				paymentRule.setPaymentProvider(externalPaymentRule.getPaymentProvider());
				paymentRule.setPaymentMethod(externalPaymentRule.getPaymentMethod());
				paymentRule.setIlogicPerCharge(externalPaymentRule.getIlogicPerCharge());
				paymentRule.setIlogicBaseFeeCharge(externalPaymentRule.getIlogicBaseFeeCharge());
				paymentRule.setLocalCardPerCharge(externalPaymentRule.getLocalCardPerCharge());
				paymentRule.setLocalCardBaseFeeCharge(externalPaymentRule.getLocalCardBaseFeeCharge());
				paymentRule.setiCardPerCharge(externalPaymentRule.getiCardPerCharge());
				paymentRule.setiCardBaseFeeCharge(externalPaymentRule.getiCardBaseFeeCharge());
				paymentRule.setServiceId(externalPaymentRule.getServiceId());
				paymentRule.setRuleType(externalPaymentRule.getRuleType());
				
				if(paymentRule.getInternationalCards() == null) {
					paymentRule.setInternationalCards(new ArrayList<>());
				}
				
				paymentRule.getInternationalCards().clear();
				paymentRule.getInternationalCards().addAll(externalPaymentRule.getInternationalCards());
			} else {
				paymentRule = externalPaymentRule;
			}
			resp.setData(this.externalPaymentRuleRepo.save(paymentRule));
			resp.setSuccess(true);
		} catch (Exception ex) {
			logger.info("addPaymentRule:: {}", ex.getMessage());
		}
		return resp;
	}
	
	@GetMapping("/resource-profiles")
	public @ResponseBody ResponseWrapper resourceProfiles(){
		ResponseWrapper resp = new ResponseWrapper(true);
		resp.setData(this.externalPartnerResourceProfileRepo.findAll());
		return resp;
	}
	
	@PostMapping("/resource-profiles")
	public @ResponseBody ResponseWrapper addResourceProfile(
			@RequestBody ExternalPartnerResourceProfile externalPartnerResourceProfile) {
		logger.info("addResourceProfile:: externalPartnerResourceProfile {}", new Gson().toJson(externalPartnerResourceProfile));
		ResponseWrapper resp = new ResponseWrapper(false);
		try {
			ExternalPartnerResourceProfile profile = externalPartnerResourceProfile;
			Long id = externalPartnerResourceProfile.getId();
			if(id != null) {
				logger.info("addResourceProfile:: id {}", id);
				profile = externalPartnerResourceProfileRepo.findOne(id);
				if(profile != null) {
					String profileName = externalPartnerResourceProfile.getProfileName();
					if(!StringUtils.isEmpty(profileName)) {
						profile.setProfileName(profileName);
					}
					Boolean isActive = externalPartnerResourceProfile.getIsActive();
					if(isActive != null) {
						profile.setIsActive(isActive);
					}
					
					List<String> hubCodes = externalPartnerResourceProfile.getHubCodes();
					if(hubCodes != null) {
						profile.getHubCodes().clear();
						profile.getHubCodes().addAll(hubCodes);
					}
					
					String resourceVersion = externalPartnerResourceProfile.getResourceVersion();
					if(!StringUtils.isEmpty(resourceVersion)) {
						profile.setResourceVersion(resourceVersion);
					}
					
					String resourceUrl = externalPartnerResourceProfile.getResourceUrl();
					if(!StringUtils.isEmpty(resourceUrl)) {
						profile.setResourceUrl(resourceUrl);
					}
					
					String apkVersion = externalPartnerResourceProfile.getApkVersion();
					if(!StringUtils.isEmpty(apkVersion)) {
						profile.setApkVersion(apkVersion);
					}
					
					String apkUrl = externalPartnerResourceProfile.getApkUrl();
					if(!StringUtils.isEmpty(apkUrl)) {
						profile.setApkUrl(apkUrl);
					}
					
					String serviceId = externalPartnerResourceProfile.getServiceId();
					if(!StringUtils.isEmpty(serviceId)) {
						profile.setServiceId(serviceId);
					}
					String lockerConfig = externalPartnerResourceProfile.getLockerConfig();
					if(!StringUtils.isEmpty(lockerConfig)) {
						profile.setLockerConfig(lockerConfig);
					}
					String partnerProfile = externalPartnerResourceProfile.getPartnerProfile();
					if(!StringUtils.isEmpty(partnerProfile)) {
						profile.setPartnerProfile(partnerProfile);
					}
				}
			}
			if(profile != null) {
				resp.setData(this.externalPartnerResourceProfileRepo.save(profile));
				resp.setSuccess(true);
			} else {
				resp.setSuccess(false);
			}
		} catch (Exception ex) {
			logger.info("addResourceProfile:: {}", ex.getMessage());
		}
		return resp;
	}
	
	@PostMapping("/resource-profiles/reload/{id}")
	public @ResponseBody ResponseWrapper reloadResourceProfile(@PathVariable Long id) {
		logger.info("reloadResourceProfile:: id {}", id);
		ResponseWrapper resp = new ResponseWrapper(false);
		try {
			ExternalPartnerResourceProfile profile = this.externalPartnerResourceProfileRepo.findOne(id);
			if(profile != null && profile.getIsActive() != null && profile.getIsActive()) {
				List<Hub> ret = new ArrayList<>();
				List<String> hubCodes = profile.getHubCodes();
				String partnerProfile = profile.getPartnerProfile();
				if(partnerProfile != null && !partnerProfile.isEmpty()) {
					ExternalPartnerHubProfile partnerHubProfile = 
							this.externalPartnerHubProfileRepo.findByProfileCode(partnerProfile);
					if(partnerHubProfile != null) {
						List<String> partnerHubCodes = partnerHubProfile.getHubCodes();
						if(partnerHubCodes != null && !partnerHubCodes.isEmpty()) {
							hubCodes.addAll(partnerHubCodes);
						}
					}
				}
				if(hubCodes != null && !hubCodes.isEmpty()) {
					for(String hubCode : hubCodes) {
						logger.info("reloadResourceProfile:: id {} - hubCode {}", id, hubCode);
						Hub hub = this.hubRepo.findHubByHubCode(hubCode);
						if(hub != null) {
							hub.setResourceProfileId(String.valueOf(id));
							ret.add(this.hubRepo.save(hub));
						}
					}
				}
				resp.setData(ret);
				resp.setSuccess(true);
			} else {
				logger.error("reloadResourceProfile:: not found resource profile id {}", id);
			}
		} catch (Exception ex) {
			logger.error("reloadResourceProfile:: {}", ex.getMessage());
		}
		return resp;
	}
	
	@GetMapping("/users")
	public @ResponseBody ResponseWrapper userProfiles(@RequestParam String serviceId,
			@RequestParam(required = false) String keyword) {
		logger.info("userProfiles:: serviceId {} - keyword {}", serviceId, keyword);
		ResponseWrapper resp = new ResponseWrapper(true);
		if(keyword != null && !keyword.isEmpty()) {
			resp.setData(this.externalUsersRepo.findByServiceIdAndPhoneNumber(serviceId, keyword));
		} else {
			resp.setData(this.externalUsersRepo.findByServiceId(serviceId));
		}
		return resp;
	}
	
	@PostMapping(value = "/upload-users", headers = {"content-type=multipart/*"})
	public @ResponseBody ResponseWrapper uploadUsers(
			@RequestParam(value = "file", required = true) MultipartFile file,
			@RequestParam String serviceId, 
			@RequestParam(required = false, defaultValue = "0") String trigger,
			@RequestParam(required = false, defaultValue = "0") String override) {
		
//		{
//		  "fullName": "Test Import User",
//		  "phoneNumber": "0988123321",
//		  "email": "testimport@gmail.com",
//		  "description": "test test",
//		  "userStatus": true,
//		  "serviceId": "OfficeLocker"
//		}		
		Gson gs = new Gson();
		ResponseWrapper resp = new ResponseWrapper(true);
		String fileName = file.getOriginalFilename();
		logger.info("uploadUsers::");
		try {
			InputStream inputStream = file.getInputStream();
			int sheetIndex = 0;
			int startRow = 1;
			List<Integer> colIndexes = Arrays.asList(0,1,2);
	        ExcelDataWrapper excelDataWrapper = ExcelUtils.readExcel(inputStream, 
	        		sheetIndex, startRow, colIndexes); 
	        
	        if(excelDataWrapper.isSuccess()) {
	        	List<ExternalUsers> users = new ArrayList<>();
	        	
	        	List<List<String>> data = excelDataWrapper.getData();
	        	logger.info("uploadUsers:: success:: data::" + gs.toJson(data));
	        	for(List<String> row : data) {
	        		String fullName = row.get(0);
	        		String phoneNumber = row.get(1);
	        		String email = row.get(2);
	        		boolean userStatus = true;
	        		
	        		ExternalUsers user = new ExternalUsers();
	        		user.setFullName(fullName);
	        		user.setPhoneNumber(phoneNumber);
	        		user.setEmail(email);
	        		user.setUserStatus(userStatus);
	        		user.setServiceId(serviceId);
	        		users.add(user);
	        	}
	        	
	        	for(ExternalUsers user : users) {
	        		String phoneNumber = user.getPhoneNumber();
	        		List<ExternalUsers> userDB = this.externalUsersRepo.findByPhoneNumber(phoneNumber);
	        		if(userDB != null && !userDB.isEmpty()) {
	        			user.setId(userDB.get(0).getId());
	        		}
	        	}
	        	
	        	if("1".equals(trigger)) {
	        		for(ExternalUsers user : users) {
	        			try {
	        				this.addUsers(user);
	        			} catch(Exception ex) {
	        				logger.error("uploadUsers:: addUser:: ex {}", ex.getMessage());
	        			}
	        		}
	        	}
	        	resp.setData(users);
	        }
		} catch (Exception ex) {
			logger.error("uploadUsers:: ex {}", ex.getMessage());
		}
		return resp;
	}
	
	@PostMapping("/users")
	public @ResponseBody ResponseWrapper addUsers(
			@RequestBody ExternalUsers externalUsers) {
		logger.info("addUsers:: ExternalUsers {}", new Gson().toJson(externalUsers));
		ResponseWrapper resp = new ResponseWrapper(false);
		try {
			ExternalUsers profile = externalUsers;
			Long id = externalUsers.getId();
			if(id != null) {
				logger.info("addUsers:: id {}", id);
				profile = externalUsersRepo.findOne(id);
				if(profile != null) {
					String fullName = externalUsers.getFullName();
					if(!StringUtils.isEmpty(fullName)) {
						profile.setFullName(fullName);
					}
					Boolean userStatus = externalUsers.getUserStatus();
					if(userStatus != null) {
						profile.setUserStatus(userStatus);
					}
					String email = externalUsers.getEmail();
					if(!StringUtils.isEmpty(email)) {
						profile.setEmail(email);
					}
					
					String phoneNumber = externalUsers.getPhoneNumber();
					if(!StringUtils.isEmpty(phoneNumber)) {
						profile.setPhoneNumber(phoneNumber);
					}
					
					String description = externalUsers.getDescription();
					if(!StringUtils.isEmpty(description)) {
						profile.setDescription(description);;
					}
					
					// update
					List<Box> boxes = this.boxRepo.findBoxUserId(id);
					if(boxes != null && !boxes.isEmpty()) {
						for(Box b : boxes) {
							if(!StringUtils.isEmpty(phoneNumber)) {
								b.setPhoneNumber(phoneNumber);
							}
							if(!StringUtils.isEmpty(email)) {
								b.setEmail(email);
							}
							boxRepo.save(b);
						}
					}
				}
			}
			if(profile != null) {
				resp.setData(this.externalUsersRepo.save(profile));
				resp.setSuccess(true);
			} else {
				resp.setSuccess(false);
			}
		} catch (Exception ex) {
			logger.info("addUsers:: {}", ex.getMessage());
		}
		return resp;
	}
	
	@PostMapping("/users/{id}")
	public @ResponseBody ResponseWrapper deleteUsers(@PathVariable Long id){
		ResponseWrapper resp = new ResponseWrapper(true);
		try {
			this.externalUsersRepo.delete(id);
		} catch (EmptyResultDataAccessException e) {
			resp.setError(AuthConstant.ERR_NO_ENTITY);
		}
		return resp;
	}
	@PostMapping("/boxes/assign-box")
	public @ResponseBody ResponseWrapper assignBox(
			@RequestParam(required = false) String serviceId,
			@RequestParam Long boxId,
			@RequestParam Boolean assignedBox,
			@RequestParam(required = false) Long userId,
			@RequestParam(required = false) String phoneNumber,
			@RequestParam(required = false) String email) {
//		logger.info("assignBox:: serviceId {} - boxId {} - phoneNumber {} - email {}", 
//				serviceId, boxId, phoneNumber, email);
		ResponseWrapper resp = new ResponseWrapper(true);
		try {
			BoxWrapper boxWrapper = this.boxService.assignStaticBox(serviceId, boxId, assignedBox, userId, phoneNumber, email);
			resp.setData(boxWrapper);
		} catch (Exception ex) {
			logger.error("assignBox:: {}", ex.getMessage());
		}
		return resp;
	}
	
	@PostMapping("/boxes/assign-box/send-otp")
	public @ResponseBody ResponseWrapper sendOtp(@RequestParam Long boxId) {
		ResponseWrapper resp = new ResponseWrapper(true);
		try {
			BoxWrapper boxWrapper = this.boxService.sendOtp(boxId);
			resp.setData(boxWrapper);
		} catch (Exception ex) {
			logger.error("assignBox:: {}", ex.getMessage());
		}
		return resp;
	}
	
//	@GetMapping("/hub-profiles/{profileCode}")
//	public @ResponseBody ResponseWrapper filterResourceProfile(
//			@PathVariable String profileCode){
//		ResponseWrapper resp = new ResponseWrapper(true);
//		resp.setData(this.externalPartnerHubProfileRepo.findByProfileCode(profileCode));
//		return resp;
//	}
	// vnpost end
	
//	@GetMapping("/email/testing/send-static-otp")
//	public @ResponseBody ResponseWrapper sendStaticOtp(
//			@RequestParam String email,
//			@RequestParam String emailTemplate,
//			@RequestParam String otp,
//			@RequestParam String qr) {
//		logger.info("sendStaticOtp:: email {} - emailTemplate {} - otp {} - qr {}",
//				email, emailTemplate, otp, qr);
//		ResponseWrapper resp = new ResponseWrapper(this.restUtil.sendStaticBoxTokenEmail(email, emailTemplate, otp, qr));
//		return resp;
//	}
	
	@Autowired
	BoxRepo boxRepo;
	
	@GetMapping("/boxes/available/testing")
	public @ResponseBody ResponseWrapper availableBoxes(
			@RequestParam String hubCode,
			@RequestParam BoxSize boxSize) {
		logger.info("availableBoxes:: hubCode {} - boxSize {}", hubCode, boxSize);
		PageRequest pageRequest = new PageRequest(0, 50);
		List<Box> oldBoxes = this.boxRepo.findAutoBoxesAvailableBySizeOld(hubCode, boxSize, pageRequest);
		List<Box> newBoxes = this.boxRepo.findAutoBoxesAvailableBySize(hubCode, boxSize, pageRequest);
		
		Map<String, Object> data = new HashMap<>();
		data.put("oldBoxes", oldBoxes);
		data.put("newBoxes", newBoxes);
		
		ResponseWrapper resp = new ResponseWrapper(true);
		resp.setData(data);
		return resp;
	}
	
	@Autowired
    DataSource dataSource;
//	
	@GetMapping("/db/testing")
	public @ResponseBody String testingDb() {
		System.out.println("DataSource = " + dataSource);
		logger.info(dataSource.toString());
		return "ok";
	}
	
	@GetMapping("/db/testing/monitor")
	public @ResponseBody ResponseWrapper testingMonitorDb() {
		logger.info(String.format("number of connections in use by the application (active): %d.", dataSource.getNumActive()));
        logger.info(String.format("the number of established but idle connections: %d.", dataSource.getNumIdle()));
        logger.info(String.format("number of threads waiting for a connection: %d.", dataSource.getWaitCount()));
        
        Map<String, Object> ret = new HashMap<>();
        ret.put("getPoolSize", dataSource.getPoolSize());
		ret.put("getNumActive", dataSource.getNumActive());
		ret.put("getNumIdle", dataSource.getNumIdle());
		ret.put("getWaitCount", dataSource.getWaitCount());
        ResponseWrapper resp = new ResponseWrapper(true);
		resp.setData(ret);
		return resp;
	}
	
	@GetMapping("/scheduling/update")
	public @ResponseBody ResponseWrapper updateScheduling(
			@RequestParam Boolean bookingService,
			@RequestParam Boolean lockerService,
			@RequestParam Boolean partnerService,
			@RequestParam Boolean externalBoxBookingService) {
		
		AuthConstant.SCHEDULING_BOOKING_SERVICE = bookingService;
		AuthConstant.SCHEDULING_LOCKER_SERVICE = lockerService;
		AuthConstant.SCHEDULING_PARTNER_SERVICE = partnerService;
		AuthConstant.SCHEDULING_EXTERNAL_BOX_BOOKING_SERVICE = externalBoxBookingService;
		
		Map<String, Boolean> ret = new HashMap<>();
		ret.put("SCHEDULING_BOOKING_SERVICE", AuthConstant.SCHEDULING_BOOKING_SERVICE);
		ret.put("SCHEDULING_LOCKER_SERVICE", AuthConstant.SCHEDULING_LOCKER_SERVICE);
		ret.put("SCHEDULING_PARTNER_SERVICE", AuthConstant.SCHEDULING_PARTNER_SERVICE);
		ret.put("SCHEDULING_EXTERNAL_BOX_BOOKING_SERVICE", AuthConstant.SCHEDULING_EXTERNAL_BOX_BOOKING_SERVICE);
		
		ResponseWrapper resp = new ResponseWrapper(true);
		resp.setData(ret);
		return resp;
	}
	
	@Autowired
	BookingScheduledService bookingService;
	
	@Autowired
	LockerScheduledService lockerService;
	
	@Autowired
	PartnerScheduledService partnerService;
	
	@Autowired
	ExternalBoxBookingScheduledService externalBoxBookingService;
	
	@GetMapping("/scheduling/trigger")
	public @ResponseBody ResponseWrapper triggerAllScheduling() {
		bookingService.process();
		lockerService.process();
		partnerService.process();
		externalBoxBookingService.process();
//		externalBoxBookingService.everydayProcess();
		ResponseWrapper resp = new ResponseWrapper(true);
		return resp;
	}
}