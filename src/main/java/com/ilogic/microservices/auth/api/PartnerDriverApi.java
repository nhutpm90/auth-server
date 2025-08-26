package com.ilogic.microservices.auth.api;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

import com.google.gson.Gson;
import com.ilogic.microservices.ResponseWrapper;
import com.ilogic.microservices.auth.model.Role;
import com.ilogic.microservices.auth.model.external.ExternalOrderBooking;
import com.ilogic.microservices.auth.model.external.ExternalOrderPartial;
import com.ilogic.microservices.auth.model.external.wrapper.ExternalOrderPartialWrapper;
import com.ilogic.microservices.auth.model.external.wrapper.ExternalOrderSubPartialWrapper;
import com.ilogic.microservices.auth.model.payment.PaymentType;
import com.ilogic.microservices.auth.model.wrapper.OrderDetailWrapper;
import com.ilogic.microservices.auth.model.wrapper.OrderWrapper;
import com.ilogic.microservices.auth.partner.service.ExternalBoxTokenUtilsService;
import com.ilogic.microservices.auth.partner.service.ExternalOrderUtilsService;
import com.ilogic.microservices.auth.repo.externalorder.ExternalOrderPartialRepo;
import com.ilogic.microservices.auth.repo.order.OrderBookingRepo;
import com.ilogic.microservices.auth.service.AccountService;
import com.ilogic.microservices.auth.service.BoxTokenService;
import com.ilogic.microservices.auth.service.DriverService;
import com.ilogic.microservices.auth.service.HubService;
import com.ilogic.microservices.auth.service.OrderBookingService;
import com.ilogic.microservices.auth.service.StatisticService;
import com.ilogic.microservices.auth.service.audit.ActionTrackingService;
import com.ilogic.microservices.auth.service.externalapikey.ExternalApiKeyService;
import com.ilogic.microservices.auth.service.externalorder.ExternalOrderBookingService;
import com.ilogic.microservices.auth.service.org.PartnerAccountService;
import com.ilogic.microservices.auth.util.AuthConstant;
import com.ilogic.microservices.model.order.OrderStatus;

@RestController
@PreAuthorize("hasRole('ADMIN') or hasRole('PARTNER')")
@RequestMapping("/partner-driver")
public class PartnerDriverApi {
	
	private static Logger logger = LoggerFactory.getLogger(PartnerDriverApi.class);
	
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
	DriverApi driverApi;
	
	@Autowired
	ExternalOrderPartialRepo externalOrderParcelRepo;
	
	@Autowired
	DriverService driverService;
	
	@Autowired
	Gson gs;
	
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
	
	@GetMapping("/orders/{id}")
	public @ResponseBody ResponseWrapper orderDetail(@PathVariable String id,
			@RequestParam(required = false) Long mileInfoId){
		ResponseWrapper resp = new ResponseWrapper(true);	
		OrderDetailWrapper ord = orderBookingService.getAssignedOrder(id, mileInfoId);
		if (ord != null) {
			ExternalOrderBooking externalOrderBooking = this.externalOrderBookingService.findByOrderCode(ord.getOrderCode());
			if(externalOrderBooking != null) {
				ord.setCodAmount(externalOrderBooking.getCodAmount());
				List<ExternalOrderPartialWrapper> externalOrderPartials = new ArrayList<ExternalOrderPartialWrapper>();
				List<ExternalOrderPartial> partials = externalOrderBooking.getPartials();
				for(ExternalOrderPartial partial : partials) {
					externalOrderPartials.add(
							new ExternalOrderPartialWrapper(partial.getId(), partial.getName(), partial.getQuantity(), partial.getBaseQuantity()));
//					externalOrderPartials.add(
//							new ExternalOrderPartialWrapper(
//									partial.getId(), partial.getOrderType(), partial.getOrderStatus(), partial.getCodAmount(), partial.getWaybill(), partial.getSubPartials()));
				}
				ord.setExternalPartials(externalOrderPartials);
			}
			resp.setData(ord);
		} else {
			resp.setError(AuthConstant.ERR_ORDER_NOT_FOUND);
		}		
		return resp;
	}
	
//	@PreAuthorize("hasRole('DRIVER') or hasRole('DRIVER_STAFF') or hasRole('LINEHAUL_STAFF') or hasRole('SORTING_STAFF') or hasRole('STATION_STAFF')")
	@PostMapping("/orders/list")
	public @ResponseBody ResponseWrapper changeStatusList(
		@RequestParam List<Long> idList,
		@RequestParam OrderStatus status,
		@RequestParam(required = false) String note,
		@RequestParam(required = false) Role role,
		@RequestParam(required = false) Double lat,
		@RequestParam(required = false) Double lng,
		@RequestBody(required = false) List<ExternalOrderPartialWrapper> parcels) {
		logger.info("changeStatusById:: id {} - status {} - parcels {}", this.gs.toJson(idList), status, this.gs.toJson(parcels));
		ResponseWrapper resp = new ResponseWrapper(true);
		for (Long id : idList){
			resp = this.driverApi.updateOrderStatus(resp, id, status, role,
					false, false, null, note, lat, lng, parcels);
		}
		return resp;
	}
	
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
		@RequestParam(required = false) Double lng,
		@RequestBody(required = false) List<ExternalOrderPartialWrapper> parcels) {
		logger.info("changeStatusById:: id {} - status {} - parcels {}", id, status, this.gs.toJson(parcels));
		ResponseWrapper resp = new ResponseWrapper(true);
		resp = this.driverApi.updateOrderStatus(resp, id, status, role,
					collectFee, collectCod, paymentType, 
					note, lat, lng, parcels);
//		for(ExternalOrderPartialWrapper parcel : parcels) {
//			try {
//				ExternalOrderPartial externalOrderPartial = externalOrderParcelRepo.findOne(parcel.getId());
//				if(externalOrderPartial != null) {
//					externalOrderPartial.setQuantity(parcel.getQuantity());
//					externalOrderParcelRepo.save(externalOrderPartial);
//				}
//			} catch(Exception ex) {
//				logger.error(ex.getMessage());
//			}
//		}
		return resp;
	}
	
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
}