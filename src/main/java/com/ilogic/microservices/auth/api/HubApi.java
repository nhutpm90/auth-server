package com.ilogic.microservices.auth.api;

import java.util.Arrays;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.annotation.Nonnull;
import javax.persistence.EntityNotFoundException;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.MediaType;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

import com.ilogic.microservices.ResponseWrapper;
import com.ilogic.microservices.auth.model.Box;
import com.ilogic.microservices.auth.model.BoxGoodsStatus;
import com.ilogic.microservices.auth.model.BoxOpenStatus;
import com.ilogic.microservices.auth.model.BoxSize;
import com.ilogic.microservices.auth.model.HubOperation;
import com.ilogic.microservices.auth.model.HubType;
import com.ilogic.microservices.auth.model.LocationType;
import com.ilogic.microservices.auth.model.Role;
import com.ilogic.microservices.auth.model.external.ExternalApiKey;
import com.ilogic.microservices.auth.model.external.standard.wrapper.ExternalPartnerHubTriggerType;
import com.ilogic.microservices.auth.model.locker.LockerAction;
import com.ilogic.microservices.auth.model.order.OrderBooking;
import com.ilogic.microservices.auth.model.payment.PaymentType;
import com.ilogic.microservices.auth.model.wrapper.BoxListWrapper;
import com.ilogic.microservices.auth.model.wrapper.BoxWrapper;
import com.ilogic.microservices.auth.model.wrapper.HubDetailWrapper;
import com.ilogic.microservices.auth.model.wrapper.HubOrderWrapper;
import com.ilogic.microservices.auth.model.wrapper.OrderInfoWrapper;
import com.ilogic.microservices.auth.model.wrapper.OrderListWrapper;
import com.ilogic.microservices.auth.service.DriverService;
import com.ilogic.microservices.auth.service.HubService;
import com.ilogic.microservices.auth.service.OrderBookingService;
import com.ilogic.microservices.auth.service.exception.HubException;
import com.ilogic.microservices.auth.service.exception.OrderException;
import com.ilogic.microservices.auth.service.externalapikey.ExternalApiKeyService;
import com.ilogic.microservices.auth.service.externalorder.ExternalPartnerApiService;
import com.ilogic.microservices.auth.util.AuthConstant;
import com.ilogic.microservices.model.order.OrderStatus;

@RestController
@RequestMapping("/hub")
public class HubApi {

	@Autowired
	HubService hubService;

	@Autowired
	private OrderBookingService orderBookingService;

	@Autowired
	DriverService driverService;

	@Autowired
	ExternalApiKeyService externalApiKeyService;
	
	@Autowired
	ExternalPartnerApiService externalPartnerApiService;
	
	private static Logger logger = LoggerFactory.getLogger(HubApi.class);

	@GetMapping("/filter")
	public @ResponseBody ResponseWrapper filterHub(
			@RequestParam(required = false) String province,
			@RequestParam(required = false) HubType hubType,
			@RequestParam(required = false) String keyword,
			@RequestParam(required = false) Boolean isBoxBooking,
			@RequestParam(defaultValue = "0") int page, 
			@RequestParam(defaultValue = "50") int size) {
		ResponseWrapper resp = new ResponseWrapper(true);
		resp.setData(hubService.filterHubs(province, hubType, keyword, isBoxBooking, true, page, size));
		return resp;
	}
	/**
	 * Return list of Hub with available boxes
	 * 
	 * @param hubType
	 * @return
	 */
	@GetMapping("/list")
	@PreAuthorize("isFullyAuthenticated()")
	public @ResponseBody ResponseWrapper getAvailableHub(
			@RequestParam(name = "hubType", required = false) HubType hubType) {
		ResponseWrapper resp = new ResponseWrapper(true);
		resp.setData(hubService.getAvailableHubList(hubType));
		return resp;
	}
	
	@GetMapping("/nearbyAndAvailable")
	@PreAuthorize("isFullyAuthenticated()")
	public @ResponseBody ResponseWrapper getAvailableAndNearbyHub(
			@RequestParam Double lat, @RequestParam Double lng,
			@RequestParam(name = "hubType", required = false) HubType hubType,
			@RequestParam(defaultValue = "1") Double maxDistance) {
		ResponseWrapper resp = new ResponseWrapper(true);
		resp.setData(hubService.availableAndNearbyHub(hubType, lat, lng, maxDistance));
		return resp;
	}
	
	@GetMapping("/nearbyAndActive")
	@PreAuthorize("isFullyAuthenticated()")
	public @ResponseBody ResponseWrapper getActiveAndNearbyHub(
			@RequestParam Double lat, @RequestParam Double lng,
			@RequestParam(name = "hubType", required = false) HubType hubType,
			@RequestParam(defaultValue = "1") Double maxDistance,
			@RequestParam(required = false) Boolean isBoxBooking) {
		ResponseWrapper resp = new ResponseWrapper(true);
		resp.setData(hubService.activeAndNearbyHub(hubType, lat, lng, maxDistance, isBoxBooking));
		return resp;
	}
	
	@PreAuthorize("isFullyAuthenticated()")
	@GetMapping("/nearby")
	public @ResponseBody ResponseWrapper getNearbyHub(
			@RequestParam Double lat, @RequestParam Double lng,
			@RequestParam(required = false) HubType hubType, 
			@RequestParam(required = false) String province,
			@RequestParam(required = false) String keyword,
			@RequestParam(required = false, defaultValue = "1") Double maxDistance,
			@RequestParam(required = false) Boolean isBoxBooking,
			@RequestParam(required = false, defaultValue = "5") int maxResult) {
		ResponseWrapper resp = new ResponseWrapper(true);
		List<HubDetailWrapper> nearbyHub = hubService.nearbyHub(hubType, lat, lng, 
				province, keyword, maxDistance, isBoxBooking, maxResult);
		resp.setData(nearbyHub);
		return resp;
	}

	@GetMapping("/sorting/list")
	@PreAuthorize("isFullyAuthenticated()")
	public @ResponseBody ResponseWrapper getSortingList() {
		ResponseWrapper resp = new ResponseWrapper(true);
		resp.setData(hubService.getSortingList());
		return resp;
	}

	@GetMapping("/{hubCode}")
	@PreAuthorize("isFullyAuthenticated()")
	public @ResponseBody ResponseWrapper getHubByHubCode(@PathVariable("hubCode") String hubCode) {

		ResponseWrapper resp = new ResponseWrapper(true);
		try {
			resp.setData(hubService.getDetailByHubCode(hubCode));
		} catch (EntityNotFoundException e) {
			logger.error("Failed to get Hub by code ... ", e);
			resp.setError(AuthConstant.ERR_NO_ENTITY);
		}

		return resp;
	}

	@DeleteMapping("/{hubId}")
	@PreAuthorize("isFullyAuthenticated()")
	public @ResponseBody ResponseWrapper deleteHub(@PathVariable("hubId") Long hubId) {
		ResponseWrapper resp = new ResponseWrapper(true);
		try {
			hubService.deleteHub(hubId);
		} catch (EmptyResultDataAccessException e) {
			logger.error("Failed to delete Hub ... ", e);
			resp.setError(AuthConstant.ERR_NO_ENTITY);
		}
		return resp;
	}

	@PostMapping("/{hubId}/update")
	@PreAuthorize("isFullyAuthenticated()")
	public @ResponseBody ResponseWrapper updateHub(
			@PathVariable(name = "hubId") Long hubId,
			@RequestParam(defaultValue = "") String name, 
			@RequestParam(required = false) String description, 
			@RequestParam(defaultValue = "") String image,
			@RequestParam(defaultValue = "") String code, 
			@RequestParam String phone,
			@RequestParam(defaultValue = "HUB_AUTO") HubType hubType,
			@RequestParam(defaultValue = "0") long smallSizeCapacity,
			@RequestParam(defaultValue = "0") long mediumSizeCapacity,
			@RequestParam(defaultValue = "0") long largeSizeCapacity, 
			@RequestParam Double lat,
			@RequestParam Double lng, 
			@RequestParam String address,
			@RequestParam(defaultValue = "true") boolean isActive,
			@RequestParam @DateTimeFormat(pattern = "HH:mm") Date startWorkingHour,
			@RequestParam @DateTimeFormat(pattern = "HH:mm") Date endWorkingHour,
			@RequestParam(required = false) String placeName, 
			@RequestParam(required = false) String street,
			@RequestParam(required = false) String level1, 
			@RequestParam(required = false) String level2,
			@RequestParam(required = false) String mapUrl,
			@RequestParam(required = false) String shortenMapUrl,
			@RequestParam(required = false) Boolean partnerHub,
			@RequestParam(required = false) String hubRegion,
			@RequestParam(required = false) Boolean monitor) {
		ResponseWrapper resp = new ResponseWrapper(true);	
		Map<BoxSize, Long> capacity = new HashMap<BoxSize, Long>();
		capacity.put(BoxSize.B_SMALL, smallSizeCapacity);
		capacity.put(BoxSize.B_MEDIUM, mediumSizeCapacity);
		capacity.put(BoxSize.B_LARGE, largeSizeCapacity);

		HubDetailWrapper hub = hubService.updateHub(hubId, name, description, image, code, phone, hubType, capacity, lat, lng, address,
				isActive, startWorkingHour, endWorkingHour, placeName, street, level1, level2,
				mapUrl, shortenMapUrl, partnerHub, hubRegion, monitor);
		if (hub == null) {
			resp.setError(AuthConstant.ERR_HUB_NOTFOUND);
		} else {
			resp.setData(hub);
		}
		return resp;
	}

	@PostMapping()
	@PreAuthorize("isFullyAuthenticated()")
	public @ResponseBody ResponseWrapper saveHub(@RequestParam(defaultValue = "") String name,
			@RequestParam(defaultValue = "") String image, @RequestParam(defaultValue = "") String code,
			@RequestParam String phone, @RequestParam(defaultValue = "HUB_AUTO") HubType hubType,
			@RequestParam(defaultValue = "0") long smallSizeCapacity,
			@RequestParam(defaultValue = "0") long mediumSizeCapacity,
			@RequestParam(defaultValue = "0") long largeSizeCapacity, @RequestParam Double lat,
			@RequestParam Double lng, @RequestParam String address, @RequestParam(defaultValue = "true") boolean active,
			@RequestParam @DateTimeFormat(pattern = "HH:mm") Date startWorkingHour,
			@RequestParam @DateTimeFormat(pattern = "HH:mm") Date endWorkingHour,
			@RequestParam(required = false) String placeName, @RequestParam(required = false) String street,
			@RequestParam(required = false) String level1, @RequestParam(required = false) String level2) {

		ResponseWrapper resp = new ResponseWrapper(true);
		Map<BoxSize, Long> capacity = new HashMap<BoxSize, Long>();

		capacity.put(BoxSize.B_SMALL, smallSizeCapacity);
		capacity.put(BoxSize.B_MEDIUM, mediumSizeCapacity);
		capacity.put(BoxSize.B_LARGE, largeSizeCapacity);

		try {

			resp.setData(hubService.saveHub(name, image, code, phone, hubType, capacity, lat, lng, address, active,
					startWorkingHour, endWorkingHour, placeName, street, level1, level2));
		} catch (DataIntegrityViolationException e) {
			logger.error("Failed to save Hub ... ", e);
			resp.setError(AuthConstant.ERR_ENTITY_DUPLICATE_UNIQUE_CODE);
		}
		return resp;
	}
	
	@PreAuthorize("isFullyAuthenticated()")
	@GetMapping("/{hubCode}/size/{boxSize}")
	public @ResponseBody ResponseWrapper getRandomBox(
			@PathVariable(name = "hubCode") String hubCode,
			@PathVariable(name = "boxSize") BoxSize boxSize) {
		ResponseWrapper resp = new ResponseWrapper(true);
		Box b = hubService.getRandomBox(hubCode, boxSize, false);
		if (b == null) {
			resp.setError(AuthConstant.ERR_NO_BOX_AVAILABLE);
		} else {
			resp.setData(new BoxWrapper(b));
		}
		return resp;
	}
	
	@PreAuthorize("isFullyAuthenticated()")
	@PostMapping(value = "/boxes", consumes = MediaType.APPLICATION_JSON_VALUE)
	public @ResponseBody ResponseWrapper addBoxes(
			@RequestBody BoxListWrapper boxList) {
		ResponseWrapper resp = new ResponseWrapper(true);
		try {
			List<String> errBoxes = hubService.addBoxes(boxList);			
			if ((errBoxes != null) && (errBoxes.size() > 0)) {
				resp.setError(AuthConstant.ERR_BOX_INVALID, errBoxes);
			}
		} catch (HubException e) {
			logger.error("Failed to add boxes ... ", e);
			resp.setError(e.getErrorCode(), Arrays.asList(e.getMessage()));
		} 
		return resp;
	}

	@PostMapping("/{hubId}/box")
	@PreAuthorize("isFullyAuthenticated()")
	public @ResponseBody ResponseWrapper addBox(@PathVariable(name = "hubId") Long hubId,
			@RequestParam(name = "boxCode") String code, @RequestParam(name = "boxSize") @Nonnull BoxSize boxSize,
			@RequestParam(name = "driverBoard") @Nonnull String driverBoard,
			@RequestParam(name = "boxGoodsStatus", defaultValue = "NOTHING") BoxGoodsStatus boxGoodsStatus,
			@RequestParam(name = "boxOpenStatus", defaultValue = "CLOSE") BoxOpenStatus boxOpenStatus) {
		ResponseWrapper resp = new ResponseWrapper(true);
		try {
			resp.setData(hubService.addBox(hubId, code, boxSize, driverBoard, boxGoodsStatus, boxOpenStatus));
		} catch (HubException e) {
			resp.setError(e.getErrorCode(), Arrays.asList(e.getMessage()));
		} catch (DataIntegrityViolationException e) {
			logger.error("Failed to add box ... ", e);
			resp.setError(AuthConstant.ERR_ENTITY_DUPLICATE_UNIQUE_CODE);
		}
		return resp;
	}

	@DeleteMapping("/{hubId}/box/{boxId}")
	@PreAuthorize("isFullyAuthenticated()")
	public @ResponseBody ResponseWrapper removeBoxFromHub(@PathVariable(name = "hubId") Long hubId,
			@PathVariable(name = "boxId") Long boxId) {
		ResponseWrapper resp = new ResponseWrapper(true);
		try {
			resp.setData(hubService.removeBox(hubId, boxId));
		} catch (EntityNotFoundException e) {
			logger.error("Failed to remove box from hub ... ", e);
			resp.setError(AuthConstant.ERR_NO_ENTITY);
		}
		return resp;
	}

	/**
	 * return a list of order in a given hub
	 * 
	 * @param hubId
	 * @return
	 */
	@GetMapping("/{hubId}/order/list")
	@PreAuthorize("isFullyAuthenticated()")
	public @ResponseBody ResponseWrapper getOrderList(@PathVariable(name = "hubId") Long hubId) {
		ResponseWrapper resp = new ResponseWrapper(true);
		resp.setData(hubService.getOrderListByHubId(hubId));
		return resp;
	}

	/**
	 * Get Inbound/Outbound order list of Hub/Sorting
	 * @param hubCode Hub/Sorting code
	 * @param driverCode Driver/Staff code
	 * @param role
	 * @return
	 */
	@GetMapping("/{hubCode}/driver/{driverCode}")
	@PreAuthorize("isFullyAuthenticated()")
	public @ResponseBody ResponseWrapper getOrdersByDriverCode(@PathVariable("hubCode") String hubCode,
			@PathVariable("driverCode") String driverCode,
			@RequestParam(required = false) Role role) {
		ResponseWrapper resp = new ResponseWrapper(true);
		Map<HubOperation, HubOrderWrapper> orders = hubService.getOrdersByDriverCodeOrStaffCode(hubCode, driverCode, role);
		resp.setData(orders);

		return resp;
	}

	@GetMapping("/search")
	@PreAuthorize("isFullyAuthenticated()")
	public ResponseWrapper getHubInfoByUsername(@RequestParam(required = true) String username) {
		ResponseWrapper resp = new ResponseWrapper(true);
		try {
			resp.setData(hubService.getHubInfoByUsername(username));
		} catch (UsernameNotFoundException ex) {
			logger.error("Failed to get Hub info by username... ", ex);
			resp.setError(AuthConstant.ERR_HUB_ERR_ACCOUNT_NOTFOUND_OR_NOT_ACTIVATE);
		}
		return resp;
	}

	@PreAuthorize("hasRole('HUB_STAFF') or hasRole('SORTING_STAFF') or hasRole('STATION_STAFF')")
	@PostMapping("/manual/orders/{orderCode}")
	public @ResponseBody ResponseWrapper changeOrderStatus(@PathVariable String orderCode,
			@RequestParam(defaultValue = "FO_AT_HUB_FOR_COLLECTION") OrderStatus status,
			@RequestParam(required = false, defaultValue = "false") boolean collectFee,
			@RequestParam(required = false, defaultValue = "false") boolean collectCod,
			@RequestParam(required = false) PaymentType paymentType,
			@RequestParam(required = false) String note,
			@RequestParam(required = false) String hubCode,
			@RequestParam(required = false) Double lat,
			@RequestParam(required = false) Double lng) {
		ResponseWrapper resp = new ResponseWrapper(true);
		if (!orderBookingService.canMakeChange(status, Role.ROLE_HUB_STAFF)) {
			resp.setError(AuthConstant.ERR_NOPERMISSION);
			return resp;
		}
		try {
			OrderBooking ord = hubService.changeOrderStatus(hubCode, orderCode, status, note, 
					collectFee, collectCod, paymentType, lat, lng, true);
			resp.setData(ord.getOrderStatus());
		} catch (OrderException oex) {
			logger.error("Staff - Failed to change order status... ", oex);
			resp.setError(oex.getErrorCode());
		}
		return resp;
	}
	
	@PreAuthorize("hasRole('HUB_STAFF') or hasRole('SORTING_STAFF') or hasRole('STATION_STAFF')")
	@PostMapping(value = "/manual/orders/list", consumes = MediaType.APPLICATION_JSON_VALUE)
	public @ResponseBody ResponseWrapper changeOrderStatusList(
			@RequestBody OrderListWrapper orders) {		
		ResponseWrapper resp = new ResponseWrapper(true);
		if ((orders == null) || orders.getOrderList() == null
				|| (orders.getOrderList().size() == 0)) {
			return resp;
		}	
		Map<Boolean,List<OrderInfoWrapper>> mapList = hubService.changeOrderStatusList(orders.getOrderList(), 
				 orders.getHubCode(), orders.getLat(), orders.getLng());
		List<OrderInfoWrapper> errorList = mapList.get(false);
		List<OrderInfoWrapper> successList = mapList.get(true);
		if (errorList.size() > 0){
			resp.setSuccess(false);
		} 
		// Success & error list
		successList.addAll(errorList);
		resp.setData(successList);
		return resp;
	}		

	@PreAuthorize("isFullyAuthenticated()")
	@PostMapping("/{hubId}/capacity/update")
	public @ResponseBody ResponseWrapper updateHubCapacity(@PathVariable(name = "hubId") Long id,
			@RequestParam long smallSizeCapacity, @RequestParam long mediumSizeCapacity,
			@RequestParam long largeSizeCapacity) {
		ResponseWrapper resp = new ResponseWrapper(true);
		try {
			resp.setData(hubService.updateHubCapacity(id, smallSizeCapacity, mediumSizeCapacity, largeSizeCapacity));
		} catch (EntityNotFoundException e) {
			logger.error("Failed to update Hub capacity... ", e);
			resp.setError(AuthConstant.ERR_NO_ENTITY, Arrays.asList(e.getMessage()));
		}
		return resp;
	}

	@PreAuthorize("isFullyAuthenticated()")
	@GetMapping("/search/driver/{driverCode}")
	public @ResponseBody ResponseWrapper searchDriver(@PathVariable(name = "driverCode") String driverCode) {
		ResponseWrapper resp = new ResponseWrapper(true);
		try {
			resp.setData(driverService.getDriverInfoByDriverCode(driverCode));
		} catch (EntityNotFoundException e) {
			logger.error("Failed to search driver by code... ", e);
			resp.setError(AuthConstant.ERR_NO_ENTITY, Arrays.asList(e.getMessage()));
		}
		return resp;
	}
	
	@PreAuthorize("isFullyAuthenticated()")
	@GetMapping("/nearest")
	public @ResponseBody ResponseWrapper getNearestHub(
			@RequestParam Double lat, @RequestParam Double lng,
			@RequestParam(required = false) HubType hubType) {
		ResponseWrapper resp = new ResponseWrapper(true);
		resp.setData(hubService.nearestHub(hubType, lat, lng));
		return resp;
	}
	
	@PostMapping("/{hubId}/action")
	@PreAuthorize("isFullyAuthenticated()")
	public @ResponseBody ResponseWrapper doAction(
			@PathVariable(name = "hubId") Long hubId,
			@RequestParam LockerAction action) {
		ResponseWrapper resp = new ResponseWrapper(true);
		resp.setData(hubService.doAction(hubId, action));
		return resp;
	}
	
    @PostMapping("/{hubCode}/notify-status")
	public @ResponseBody ResponseWrapper notifyHubStatus(
			@PathVariable("hubCode") String hubCode,
			@RequestParam String serviceId,
			@RequestParam(required=false, defaultValue = "UPDATE_HUB") ExternalPartnerHubTriggerType triggerType,
			@RequestParam(required = false) List<String> hubCodes) {
		ResponseWrapper resp = new ResponseWrapper(true);
		ExternalApiKey externalApiKey = externalApiKeyService.findByServiceId(serviceId);
		logger.info("HubApi:: notifyHubStatus:: serviceId {} - hubCode {} - triggerType {}", 
				externalApiKey.getServiceId(), hubCode, triggerType);
		if(hubCodes != null && !hubCodes.isEmpty()) {
			Map<String, Object> ret = new HashMap<String, Object>();
			for(String hubCodeTemp : hubCodes) {
				ret.put(hubCodeTemp, this.externalPartnerApiService.notifyHubStatusApi(externalApiKey.getServiceId(), hubCodeTemp, triggerType));
			}
			resp.setData(ret);
		} else {
			resp.setData(this.externalPartnerApiService.notifyHubStatusApi(externalApiKey.getServiceId(), hubCode, triggerType));
		}
		return resp;
	}
	@PostMapping("/add")
	public @ResponseBody ResponseWrapper addHub(
			@RequestParam(defaultValue = "HUB_AUTO") HubType hubType,
			@RequestParam(required = false) String code,
			@RequestParam(required = false) String name,
			@RequestParam(defaultValue = "true")  Boolean isActive,
			@RequestParam(defaultValue = "true") Boolean isBoxBooking,
			@RequestParam(defaultValue = "BUILDING") LocationType locationType,
			@RequestParam(required = false) String address,
			@RequestParam(required = false) Double lat,
			@RequestParam(required = false) Double lng,
			@RequestParam(required = false) String placeName,
			@RequestParam(required = false) String street,
			@RequestParam(required = false) String level1,
			@RequestParam(required = false) String level2) {
		ResponseWrapper resp = new ResponseWrapper(true);
		try {
			resp.setData(hubService.addHubNew(hubType, code, name, isActive, isBoxBooking, locationType, address, lat, lng, placeName, street, level1, level2));
		} catch (Exception ex) {
			logger.error("addNotNew:: hubCode {} - err {}", code, ex.getMessage());
		}
		return resp;
	}
}
