package com.ilogic.microservices.auth.service;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.lang.reflect.UndeclaredThrowableException;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.stream.Collectors;

import javax.persistence.ElementCollection;
import javax.persistence.EntityManager;
import javax.persistence.EntityNotFoundException;
import javax.persistence.EnumType;
import javax.persistence.Enumerated;
import javax.persistence.PersistenceContext;
import javax.persistence.Query;
import javax.persistence.criteria.CriteriaBuilder;
import javax.persistence.criteria.CriteriaQuery;
import javax.persistence.criteria.Join;
import javax.persistence.criteria.JoinType;
import javax.persistence.criteria.Predicate;
import javax.persistence.criteria.Root;
import javax.validation.constraints.NotNull;

import org.apache.commons.lang.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.ilogic.microservices.ResponseWrapper;
import com.ilogic.microservices.auth.api.PartnerApi;
import com.ilogic.microservices.auth.model.Account;
import com.ilogic.microservices.auth.model.Box;
import com.ilogic.microservices.auth.model.BoxActionType;
import com.ilogic.microservices.auth.model.BoxGoodsStatus;
import com.ilogic.microservices.auth.model.BoxOpenStatus;
import com.ilogic.microservices.auth.model.BoxSize;
import com.ilogic.microservices.auth.model.BoxToken;
import com.ilogic.microservices.auth.model.Hub;
import com.ilogic.microservices.auth.model.HubOperation;
import com.ilogic.microservices.auth.model.HubType;
import com.ilogic.microservices.auth.model.LocationType;
import com.ilogic.microservices.auth.model.Role;
import com.ilogic.microservices.auth.model.SortingHub;
import com.ilogic.microservices.auth.model.SortingOperation;
import com.ilogic.microservices.auth.model.SubBox;
import com.ilogic.microservices.auth.model.app.AppInfo;
import com.ilogic.microservices.auth.model.external.ExternalApiKey;
import com.ilogic.microservices.auth.model.external.ExternalOrderBooking;
import com.ilogic.microservices.auth.model.external.ExternalOrderPartial;
import com.ilogic.microservices.auth.model.external.ExternalPartnerResourceProfile;
import com.ilogic.microservices.auth.model.external.wrapper.ExternalHubProfileWrapper;
import com.ilogic.microservices.auth.model.locker.LockerAction;
import com.ilogic.microservices.auth.model.offer.Offer;
import com.ilogic.microservices.auth.model.offer.OfferApplyRange;
import com.ilogic.microservices.auth.model.order.LockerMonitorProfile;
import com.ilogic.microservices.auth.model.order.LockerMonitorType;
import com.ilogic.microservices.auth.model.order.MileInfo;
import com.ilogic.microservices.auth.model.order.MileStatus;
import com.ilogic.microservices.auth.model.order.OrderBooking;
import com.ilogic.microservices.auth.model.order.ParcelDimension;
import com.ilogic.microservices.auth.model.payment.PaymentType;
import com.ilogic.microservices.auth.model.route.Location;
import com.ilogic.microservices.auth.model.selling.BoxSelling;
import com.ilogic.microservices.auth.model.selling.BoxSellingWrapper;
import com.ilogic.microservices.auth.model.selling.HubSelling;
import com.ilogic.microservices.auth.model.selling.HubSellingWrapper;
import com.ilogic.microservices.auth.model.selling.Product;
import com.ilogic.microservices.auth.model.selling.ProductWrapper;
import com.ilogic.microservices.auth.model.selling.SellingOrder;
import com.ilogic.microservices.auth.model.selling.SellingOrderStatus;
import com.ilogic.microservices.auth.model.selling.SellingOrderWrapper;
import com.ilogic.microservices.auth.model.wrapper.BaseHubWrapper;
import com.ilogic.microservices.auth.model.wrapper.BoxInfoWrapper;
import com.ilogic.microservices.auth.model.wrapper.BoxListWrapper;
import com.ilogic.microservices.auth.model.wrapper.BoxTokenWrapper;
import com.ilogic.microservices.auth.model.wrapper.BoxWrapper;
import com.ilogic.microservices.auth.model.wrapper.HubDetailWrapper;
import com.ilogic.microservices.auth.model.wrapper.HubLocationWrapper;
import com.ilogic.microservices.auth.model.wrapper.HubMonitorWrapper;
import com.ilogic.microservices.auth.model.wrapper.HubOrderWrapper;
import com.ilogic.microservices.auth.model.wrapper.HubWrapper;
import com.ilogic.microservices.auth.model.wrapper.LockerMonitorProfileWrapper;
import com.ilogic.microservices.auth.model.wrapper.OrderDetailWrapper;
import com.ilogic.microservices.auth.model.wrapper.OrderInfoWrapper;
import com.ilogic.microservices.auth.model.wrapper.OrderWrapper;
import com.ilogic.microservices.auth.model.wrapper.OvertimeWrapper;
import com.ilogic.microservices.auth.model.wrapper.SubBoxWrapper;
import com.ilogic.microservices.auth.repo.BoxRepo;
import com.ilogic.microservices.auth.repo.BoxTokenRepo;
import com.ilogic.microservices.auth.repo.HubAccountRepo;
import com.ilogic.microservices.auth.repo.HubRepo;
import com.ilogic.microservices.auth.repo.SortingHubRepo;
import com.ilogic.microservices.auth.repo.app.AppInfoRepo;
import com.ilogic.microservices.auth.repo.externalapikey.ExternalPartnerHubProfileRepo;
import com.ilogic.microservices.auth.repo.externalapikey.ExternalPartnerResourceProfileRepo;
import com.ilogic.microservices.auth.repo.order.LockerMonitorProfileRepo;
import com.ilogic.microservices.auth.repo.order.OrderBookingRepo;
import com.ilogic.microservices.auth.repo.route.LocationRepo;
import com.ilogic.microservices.auth.repo.selling.SellingOrderRepo;
import com.ilogic.microservices.auth.service.app.AppInfoService;
import com.ilogic.microservices.auth.service.exception.BoxException;
import com.ilogic.microservices.auth.service.exception.HubException;
import com.ilogic.microservices.auth.service.exception.OrderException;
import com.ilogic.microservices.auth.service.external.ExternalHubService;
import com.ilogic.microservices.auth.service.externalapikey.ExternalApiKeyService;
import com.ilogic.microservices.auth.service.externalorder.ExternalOrderBookingService;
import com.ilogic.microservices.auth.service.operation.OrderReportService;
import com.ilogic.microservices.auth.service.selling.SellingService;
import com.ilogic.microservices.auth.service.stamp.StampService;
import com.ilogic.microservices.auth.util.AuthConstant;
import com.ilogic.microservices.auth.util.BoxUtil;
import com.ilogic.microservices.auth.util.DateUtil;
import com.ilogic.microservices.auth.util.RestUtil;
import com.ilogic.microservices.auth.util.SecurityUtil;
import com.ilogic.microservices.auth.util.StringUtil;
import com.ilogic.microservices.model.order.OrderStatus;
import com.ilogic.microservices.model.order.OrderType;

@Service
public class HubService {
	// The logger
	private static Logger logger = LoggerFactory.getLogger(HubService.class);
	
	@Value("${boxBooking.overtime.minutes}")
	private long maxOvertimeMinutes;	
	
	@Autowired
	ExternalApiKeyService apiKeyService;

	@Autowired
	HubRepo hubRepo;

	@Autowired
	SortingHubRepo sortingHubRepo;

	@Autowired
	BoxRepo boxRepo;
	
	@Autowired
	LocationRepo locationRepo;
	
	@Autowired
	OrderReportService reportService;

	@Autowired
	OrderBookingService orderBookingService;
	
	@Autowired
	ExternalOrderBookingService exOrderBookingService;
	
	@Autowired
	OrderBookingRepo orderBookingRepo;

	@Autowired
	DriverService driverService;

	@Autowired
	AccountService accountService;

	@Autowired
	HubAccountRepo hubAccountRepo;	

	@Autowired
	StampService stampService;
	
	@Autowired
	BoxTokenService boxTokenService;
	
	@Autowired
	BoxTokenRepo boxTokenRepo;
	
	@Autowired
	PartnerApi partnerApi; 
	
	@Autowired
	BoxService boxService;
	
	@Autowired
	SellingService sellingService;
	
	@Autowired
	SellingOrderRepo sellingOrderRepo;
	
	@Autowired
	ExternalHubService externalHubService;
	
	@Autowired
	LockerMonitorProfileRepo lockerMonitorProfileRepo;
	
	@Autowired
	AppInfoRepo appInfoRepo;
	
	@Autowired
	ExternalPartnerResourceProfileRepo externalPartnerResourceProfileRepo;
	
	@Autowired
	Gson gs;
	
	@PersistenceContext
	private EntityManager em;
	
	private List<OrderStatus> lstHubCollectStatus;
	private List<OrderStatus> lstHubStatus;
	private List<OrderStatus> lstDeliveryFailStatus;
	
	@Value("${live.minutes}")
	protected int liveMinutes;
	
	@Autowired
	RestUtil restUtil;
	
	public HubService(){
		OrderStatus[] arrHubStatus = {
				OrderStatus.FO_AT_HUB,
				OrderStatus.FO_AT_HUB_FOR_RETURN,
				OrderStatus.SO_AT_HUB,	
				OrderStatus.SO_RETURNED_TO_HUB,
				OrderStatus.EO_AT_HUB,
				OrderStatus.EO_RETURNED_TO_HUB};
		lstHubStatus = Arrays.asList(arrHubStatus);
		
		OrderStatus[] arrHubCollectStatus = {
				OrderStatus.FO_AT_HUB_FOR_COLLECTION,
				OrderStatus.SO_AT_HUB_WAITING_FOR_COLLECT,
				OrderStatus.EO_AT_HUB_WAITING_FOR_COLLECT};
		lstHubCollectStatus = Arrays.asList(arrHubCollectStatus);
		
		OrderStatus[] arrDeliveryFailStatus = {
				OrderStatus.FO_DELIVERY_FAIL,
				OrderStatus.SO_DELIVERY_FAIL,
				OrderStatus.EO_DELIVERY_FAIL};
		lstDeliveryFailStatus = Arrays.asList(arrDeliveryFailStatus);
	}
	
	public LockerAction live(
			String hubCode, 
			String version,
			String resourceVersion,
			String ipAddress,
			Boolean isActiveApp,
			Long restartAppPerWeekCounter,
			String dcdzStatus,
			Boolean restartedApp,
			LockerAction lockerAction,
			List<BoxWrapper> doorStatuses) {
		Hub hub = hubRepo.findHubByHubCode(hubCode);
		if (hub == null) {
			return null;
		}
		
		String currentDcdzStatus = hub.getDcdzStatus();
		logger.info("live:: hubCode:: hub {} - currentDcdzStatus {} - dcdzStatus {}", hubCode, currentDcdzStatus, dcdzStatus);
		if("Disconnected".equals(dcdzStatus)
				&& !"Disconnected".equals(currentDcdzStatus)) {
			this.restUtil.submitTicket("LOCKER_ISSUE", "HIGH", "", 
					"Kết nối DRIVER(dcdz) có vấn đề tại iLogic Box " + hub.getCode(), hub.getCode(), null, null, null);
		}
		
		hub.setLiveUpdated(new Date());
		hub.setAppVersion(version);
		hub.setResourceVersion(resourceVersion);
		hub.setIpAddress(ipAddress);
		hub.setIsActiveApp(isActiveApp);
		hub.setRestartAppPerWeekCounter(restartAppPerWeekCounter);
		hub.setDcdzStatus(dcdzStatus);
		hub.setMonitorCount(0);
		
		LockerAction currentLockerAction = hub.getLockerAction();
		
		logger.info("iLogic Box {} - current lockerAction {} - new lockerAction {}", 
				hubCode, currentLockerAction, lockerAction);
		if(!LockerAction.UNDER_MAINTENANCE.equals(currentLockerAction)) {
			if(currentLockerAction == null || currentLockerAction == lockerAction) {
				hub.setLockerAction(LockerAction.NOTHING);
			}
		}
		
		logger.info("iLogic Box {} - latest lockerAction {}", hubCode, hub.getLockerAction());
		
//		if ((restartedApp != null) 
//				&& (!LockerAction.NOTHING.equals(hub.getLockerAction())) 
//				&& (restartedApp)) {			
//			hub.setLockerAction(LockerAction.NOTHING);
//			logger.info("iLogic Box {}: Reset locker action to {}", 
//					hubCode, hub.getLockerAction());
//		}
		
		// temporary disable door status begin
//		List<Box> boxes = boxService.doorStatuses(hubCode, hub.getBoxes(), doorStatuses);
//		hub.setBoxes(boxes);
		// temporary disable door status end
		hubRepo.save(hub);
		return hub.getLockerAction();	
	}
	
	public Map<String, Object> liveNew(
			String hubCode, 
			String version,
			String resourceVersion,
			String ipAddress,
			Boolean isActiveApp,
			Long restartAppPerWeekCounter,
			String dcdzStatus,
			Boolean restartedApp,
			LockerAction lockerAction,
			List<BoxWrapper> doorStatuses) {
		Map<String, Object> ret = new HashMap<>();
		ret.put("lockerAction", this.live(hubCode, version, resourceVersion, ipAddress, isActiveApp, restartAppPerWeekCounter, dcdzStatus, restartedApp, lockerAction, doorStatuses));
		
		List<Box> boxes = this.boxRepo.findBoxByHubCodeAndBoxSyncToken(hubCode, true);
		List<BoxWrapper> boxesWrapper = new ArrayList<>();
		for(Box box : boxes) {
			try {
				BoxWrapper boxWrapper = new BoxWrapper(box.getCode(), box.getAssignedBox(), box.getPhoneNumber(),
						box.getEmail(), box.getToken());
				boxesWrapper.add(boxWrapper);
				box.setSyncToken(false);
				this.boxRepo.save(box);
			} catch(Exception ex) {
				logger.error("liveNew:: hubCode {} - err {}", hubCode, ex.getMessage());
			}
		}
		ret.put("boxes", boxesWrapper);
		return ret;
	}
	
	public List<HubDetailWrapper> filterHubs(String province, HubType hubType, String keyword, 
			Boolean isBoxBooking, Boolean isActive,
			int page, int size) {
		logger.info("Filter Active Hubs - province {} - type {} - keyword {} - page {} - size {}", 
				province, hubType, keyword, page, size);
		final CriteriaBuilder cb = em.getCriteriaBuilder();
		final CriteriaQuery<Hub> query = cb.createQuery(Hub.class);
		final Root<Hub> root = query.from(Hub.class);
		final Join<Hub, Location> hubLoc = root.join("location");

		List<Predicate> conditions = new ArrayList<Predicate>();
		if (isBoxBooking != null) {
			conditions.add(cb.equal(root.get("isBoxBooking"), isBoxBooking));
		}
		if (isActive != null) {
			conditions.add(cb.equal(root.get("isActive"), isActive));
		}
		if (hubType != null) {
			conditions.add(cb.equal(root.get("hubType"), hubType));
		}
		
		conditions.add(cb.notEqual(root.get("partnerHub"), true));
		
		if (!StringUtils.isEmpty(province)) {
			province = province.trim();
			String unaccentProvince = "%" + StringUtil.unAccent(province) + "%";
			String dProvince = "%" + StringUtil.dAccent(province) + "%";	
			conditions.add(cb.or(
					cb.like(hubLoc.get("level1"), unaccentProvince),
					cb.like(hubLoc.get("level1"), dProvince)));
		}		
		if (!StringUtils.isEmpty(keyword)) {
			keyword = keyword.trim();
			String unaccentText = "%" + StringUtil.unAccent(keyword) + "%";
			String dText = "%" + StringUtil.dAccent(keyword) + "%";	
			conditions.add(
					cb.or(cb.like(root.get("code"), unaccentText),
					      cb.like(root.get("name"), unaccentText),
					      cb.like(root.get("name"), dText),
					      cb.like(hubLoc.get("placeName"), unaccentText),
					      cb.like(hubLoc.get("placeName"), dText),
					      cb.like(hubLoc.get("address"), unaccentText),
					      cb.like(hubLoc.get("address"), dText)));
		}

		query.select(root)
		     .where(cb.and(conditions.toArray(new Predicate[0]))).orderBy(cb.asc(hubLoc.get("level1")), cb.asc(root.get("code")));
		List<Hub> result = null;
		if (page >= 0 && size > 0) {
			result = em.createQuery(query).setFirstResult((page) * size).setMaxResults(size)
				.getResultList();
		} else {
			result = em.createQuery(query).getResultList();
		}
		return result.stream().map(hub -> new HubDetailWrapper(hub, hub.getHomelessOrder().size(), this.liveMinutes)).collect(Collectors.toList());
	}
	
	public List<HubMonitorWrapper> monitorLockers(String serviceId, String keyword, int page, int size){
		logger.info("monitorLockers: serviceId {} - keyword {} - page {} - size {}", 
				serviceId, keyword, page, size);
		final CriteriaBuilder cb = em.getCriteriaBuilder();
		final CriteriaQuery<Hub> query = cb.createQuery(Hub.class);
		final Root<Hub> root = query.from(Hub.class);
		final Join<Hub, Location> hubLoc = root.join("location");

		List<Predicate> conditions = new ArrayList<Predicate>();
		conditions.add(cb.equal(root.get("hubType"), HubType.HUB_AUTO));
		conditions.add(cb.equal(root.get("isActive"), true));
		if (!StringUtils.isEmpty(keyword)) {
			keyword = keyword.trim();
			String unaccentText = "%" + StringUtil.unAccent(keyword) + "%";
			String dText = "%" + StringUtil.dAccent(keyword) + "%";
			conditions.add(cb.or(
					cb.like(root.get("code"), unaccentText),
					cb.like(root.get("name"), unaccentText),
					cb.like(hubLoc.get("address"), unaccentText),
					cb.like(hubLoc.get("level1"), unaccentText),
					cb.like(hubLoc.get("level2"), unaccentText),
					cb.like(hubLoc.get("street"), unaccentText),
					cb.like(root.get("code"), dText),
					cb.like(root.get("name"), dText),
					cb.like(hubLoc.get("address"), dText),
					cb.like(hubLoc.get("level1"), dText),
					cb.like(hubLoc.get("level2"), dText),
					cb.like(hubLoc.get("street"), dText)));
		}

		ExternalApiKey externalApiKey = this.apiKeyService.findByServiceId(serviceId);
		if(externalApiKey != null) {
			List<String> autoHubCodes = externalApiKey.getAutoHubCodes();;
			Boolean connectPartnerHub = externalApiKey.getConnectPartnerHub();
			logger.info("monitorLockers:: connectPartnerHub {}", connectPartnerHub);
			if(connectPartnerHub != null && connectPartnerHub) {
				ExternalHubProfileWrapper hubProfileWrapper = this.externalHubService.hubProfileData(externalApiKey);
				autoHubCodes = hubProfileWrapper.getAllHubs();
			}
			
			if(autoHubCodes != null && !autoHubCodes.isEmpty()) {
				conditions.add(root.get("code").in(autoHubCodes));
			}
			logger.info("monitorLockers: serviceId {} - connectPartnerHub {} - autoHubCodes {}", 
					serviceId, connectPartnerHub, autoHubCodes);
		}
		
		query.where(cb.and(conditions.toArray(new Predicate[0]))).orderBy(cb.asc(root.get("code")));
		List<Hub> result = null;
		if (size == 0) { // Get all
			result = em.createQuery(query).getResultList();
		} else {
			result = em.createQuery(query).setFirstResult((page) * size).setMaxResults(size)
				.getResultList();
		}
		
		return result.stream().map(hub -> {
			Map<BoxSize, Integer> availableBoxNum = boxService.getNumberOfAvailableBoxes(serviceId, hub.getCode());
			return new HubMonitorWrapper(hub, availableBoxNum, this.liveMinutes);
			}).collect(Collectors.toList());
	}
	public boolean checkOpenPort(String ip, Integer port ) {
		try {
				String domainCheck = "https://networkappers.com/api/port.php?ip=";
				String referer = "https://networkappers.com/tools/open-port-checker";
			    String urlCamera = domainCheck + ip + "&port=" + port.toString();
				URL line_api_url = new URL(urlCamera);
			    HttpURLConnection linec = (HttpURLConnection) line_api_url
					    .openConnection();
			    linec.setDoInput(true);
		        linec.setDoOutput(true);
		        linec.setRequestMethod("POST");
		        linec.setRequestProperty("Content-Type", "application/json");
		        linec.setRequestProperty("Referer", referer);
		        BufferedReader in = new BufferedReader(new InputStreamReader(linec.getInputStream()));
		        JsonObject convertedObject = new Gson().fromJson(in.readLine(), JsonObject.class);
		        return  convertedObject.get("msg").toString().contains("open");
		} catch (Exception e) {
	      return false;
		}
	}
	public List filterOperationHubs(Boolean monitor, String hubCode, HubType hubType, 
			String address, Boolean isActive, 
			int page, int size) {
		logger.info("filterHubs - code {} - type {} - address {} -  isActive {} - page {} - size {}", hubCode, hubType,
				address, isActive, page, size);
		final CriteriaBuilder cb = em.getCriteriaBuilder();
		final CriteriaQuery<Hub> query = cb.createQuery(Hub.class);
		final Root<Hub> root = query.from(Hub.class);
		final Join<Hub, Location> hubLoc = root.join("location");

		List<Predicate> conditions = new ArrayList<Predicate>();
		if (!StringUtils.isEmpty(hubCode)) {
			String cCode = "%" + hubCode.trim() + "%";
			conditions.add(cb.like(root.get("code"), cCode));
		}
		if (hubType != null) {
			conditions.add(cb.equal(root.get("hubType"), hubType));
		}
		if (!StringUtils.isEmpty(address)) {
			String cAddress = "%" + address.trim() + "%";
			conditions.add(cb.or(cb.like(hubLoc.get("address"), cAddress),
					             cb.like(hubLoc.get("level1"), cAddress),
					             cb.like(hubLoc.get("level2"), cAddress)));
		}
		if (isActive != null) {
			conditions.add(cb.equal(root.get("isActive"), isActive));
		}

		query.where(cb.and(conditions.toArray(new Predicate[0]))).orderBy(cb.asc(hubLoc.get("level1")), cb.asc(root.get("code")));
		 List<Hub> result = null;
		if (size == 0) { // Get all
			result = em.createQuery(query).getResultList();
		} else {
			result = em.createQuery(query).setFirstResult((page) * size).setMaxResults(size)
				.getResultList();
		}
		if ((monitor != null) && (monitor)) {
			return result.stream().map(hub -> { 
					// #overtime orders
					int numOvertime = this.countOvertimeOrders(hub.getCode());
					return new HubMonitorWrapper(hub, this.liveMinutes, numOvertime);
				}).collect(Collectors.toList());
		} else {
//			return result.stream().map(hub -> {
//						HubDetailWrapper detailWrp = new HubDetailWrapper(hub, hub.getHomelessOrder().size(), this.liveMinutes);
//						return this.getBoxTokenByOrderCode(detailWrp);
//				   }).collect(Collectors.toList());
			
			Map<String, HubSelling> hubsSellingsMap = new HashMap<String, HubSelling>();
			Map<Long, BoxSelling> boxSellingsMap = new HashMap<Long, BoxSelling>();
			try {
				List<HubSelling> hubSellings = this.sellingService.getAllHubSellings();
				if(hubSellings != null && !hubSellings.isEmpty()) {
					for(HubSelling hubSelling : hubSellings) {
						hubsSellingsMap.put(hubSelling.getHubCode(), hubSelling);
						List<BoxSelling> boxSellings = hubSelling.getBoxSellings();
						for(BoxSelling boxSelling : boxSellings) {
							Long boxId = boxSelling.getBoxId();
							boxSellingsMap.put(boxId, boxSelling);
						}
					}
				}
			} catch(Exception ex) {
				logger.error("filterOperationHubs:: ex {}", ex.getMessage());
			}
			
			List<HubDetailWrapper> ret = result.stream().map(hub -> {
				HubDetailWrapper detailWrp = new HubDetailWrapper(hub, hub.getHomelessOrder().size(), this.liveMinutes);
				HubDetailWrapper hubDetail = this.getBoxTokenByOrderCode(detailWrp);
				
				ExternalPartnerResourceProfile resourceProfile = this.findResourceProfile(hub.getCode());
				hubDetail.setResourceProfile(resourceProfile);
				
				try {
					String hCode = hub.getCode();
					HubSelling hSelling = hubsSellingsMap.get(hCode);
					if(hSelling != null) {
						HubSellingWrapper hubSellingWrapper = this.sellingService
								.convertToHubSellingWrapper(hSelling, hub);
						hubDetail.setHubSelling(hubSellingWrapper);
						
						List<BoxWrapper> boxes = hubDetail.getBoxes();
						for(BoxWrapper box : boxes) {
							Long boxId = box.getId();
							BoxSelling boxSelling = boxSellingsMap.get(boxId);
							if(boxSelling != null) {
								BoxSellingWrapper boxSellingWrapper = this.sellingService
										.convertToBoxSellingWrapper(boxSelling);
								box.setBoxSelling(boxSellingWrapper);

								try {
									Long productId = boxSellingWrapper.getProductId();
									Product product = this.sellingService.getProductById(productId);
									
									ProductWrapper productWrapper = this.sellingService.convertToProductWrapper(product);
									box.setProductWrapper(productWrapper);
								} catch(Exception ex) {
									logger.error("filterOperationHubs:: ex {}", ex.getMessage());
								}
								
								try {
									Long boxSellingId = boxSelling.getId();
									
									List<SellingOrder> sellingOrders = sellingOrderRepo.findByBoxSellingIdAndOrderStatus(
											boxSellingId, SellingOrderStatus.WAITING_FOR_COLLECTION);
									
									SellingOrderWrapper sellingOrderWrapper = null;
									if(sellingOrders != null && !sellingOrders.isEmpty()) {
										SellingOrder sellingOrder = sellingOrders.get(0);
										logger.info("filterOperationHubs:: sellingOrders {}", sellingOrders.size());
										sellingOrderWrapper = new SellingOrderWrapper();
										sellingOrderWrapper.setOrderCode(sellingOrder.getOrderCode());
									}
									boxSellingWrapper.setSellingOrder(sellingOrderWrapper);
								} catch(Exception ex) {
									logger.error("filterOperationHubs:: ex {}", ex.getMessage());
								}
							}
						}
					}
				} catch(Exception ex) {
					logger.error("filterOperationHubs:: ex {}", ex.getMessage());
				}
				
				return hubDetail;
			}).collect(Collectors.toList());
			return ret;
		}
	}
	public List filterOperationHubsMonitor(String name) {
		LockerMonitorProfile lockerMonitorProfile = this.lockerMonitorProfileRepo.findByName(name);
		List<String> hubCodes = lockerMonitorProfile.getHubCodes();
		List<HubDetailWrapper> ListHubsMonitor = new ArrayList<HubDetailWrapper>();
		for(String hubCode : hubCodes) {
			HubDetailWrapper hubDetailWrapper = partnerApi.toHubDetailWrapper(hubCode, false);
			ListHubsMonitor.add(hubDetailWrapper);
		}
		return ListHubsMonitor;
	}
	public Hub addHubNew(HubType hubType, String code, String name, Boolean isActive, Boolean isBoxBooking,LocationType locationType, String address, Double lat, Double lng, String placeName, String street,
						 String level1, String level2 ){
		Hub checkHub = hubRepo.findHubByHubCode(code);
		if (checkHub != null) {
			logger.error("addNotNew error:: hubCode {}");
			return null;
		}else{
			Hub hubNew = new Hub();
			hubNew.setHubType(hubType);
			hubNew.setCode(code);
			hubNew.setName(name);
			hubNew.setActive(isActive);
			hubNew.setIsBoxBooking(isBoxBooking);
			hubNew.setLocationType(locationType);
			hubNew.setLiveUpdated(new Date());

			List<Location> locations = locationRepo.findByAddress(address);
			Location location = null;
			if (locations.isEmpty()) {
				location = new Location();
				location.setLat(lat);
				location.setLng(lng);
				location.setAddress(address);
				location.setPlaceName(placeName);
				location.setStreet(street);
				location.setLevel1(level1);
				location.setLevel2(level2);
			} else {
				location = locations.get(0);
				if (StringUtils.isEmpty(location.getPlaceName())) {
					location.setPlaceName(placeName);
				}
				if (StringUtils.isEmpty(location.getLevel1())) {
					location.setStreet(street);
					location.setLevel1(level1);
					location.setLevel2(level2);
				}
			}
			location = locationRepo.save(location);
			hubNew.setLocation(location);
			hubRepo.save(hubNew);
			return hubNew;
		}
	}
	private HubDetailWrapper getBoxTokenByOrderCode(HubDetailWrapper detailWrp) {
		if (HubType.HUB_AUTO.equals(detailWrp.getHubType())) {
			// Retrieve PICKUP OTP if it is existent
			for (BoxWrapper bw : detailWrp.getBoxes()) {
				if (bw.getOrderCodes() != null) {
					for (SubBoxWrapper sbw : bw.getOrderCodes()) {	
						try {
							List<BoxTokenWrapper> tl = boxTokenService.getBoxTokenByOrderCode(sbw.getOrderCode(), BoxActionType.PICKUP);
							sbw.setToken(tl.get(0).getToken());
						} catch (Exception ex) {
							// Do nothing
						}
					}
				}	
			}
		}
		return detailWrp;
	}

	public List<HubDetailWrapper> getAvailableHubList(HubType hubType) {
		List<Hub> result;
		if (hubType == null) {
			result = hubRepo.findAllAvailableHub();
		} else {
			result = hubRepo.findAvailableHubByHubType(hubType);
		}
		return result.stream().map(hub -> new HubDetailWrapper(hub, this.liveMinutes, false)).collect(Collectors.toList());
	}

	public HubDetailWrapper getHubById(@NotNull Long id) throws EntityNotFoundException {
		Hub hub = hubRepo.getOne(id);
		if (hub == null) {
			throw new EntityNotFoundException();
		}
		return new HubDetailWrapper(hub, this.liveMinutes, false);
	}
	
	public HubWrapper getByHubCode(String hubCode, String orderCode) throws EntityNotFoundException {
		Hub hub = hubRepo.findHubByHubCode(hubCode);
		if (hub == null) {
			throw new EntityNotFoundException();
		}
		Box matchingBox = this.validateBox(hub, orderCode);	
		return new HubWrapper(hub, this.liveMinutes, matchingBox);
	}	
	
	public Hub validateLocker(String hubCode) throws BoxException{
		if (StringUtils.isEmpty(hubCode)) {
			throw new BoxException(AuthConstant.ERR_HUB_NOTFOUND);
		}
		Hub hub = hubRepo.findHubByHubCode(hubCode);
		if (hub == null) {
			throw new BoxException(AuthConstant.ERR_HUB_NOTFOUND);
		}
		if (HubType.HUB_MANUAL.equals(hub.getHubType())) {
			throw new BoxException(AuthConstant.ERR_HUB_NOTSUPPORT);
		}	
		
		return hub;
	}
	
	public Box validateBox(Hub hub, String orderCode) {
		Box matchingBox = null;
		for (Box b : hub.getBoxes()) {
			List<SubBox> sbl = b.getSubBoxes().stream().filter(sb -> sb.getOrderCode().equals(orderCode)).collect(Collectors.toList());
			if (sbl.size() > 0) {
				matchingBox = b;
				break;
			}
		}
		return matchingBox;
	}
	
	public Hub findByHubCode(String hubCode) {
		if (!StringUtils.isEmpty(hubCode)) {
			return hubRepo.findHubByHubCode(hubCode);
		}
		return null;
	}

	public HubDetailWrapper getDetailByHubCode(@NotNull String hubCode) throws EntityNotFoundException {
		Hub hub = hubRepo.findHubByHubCode(hubCode);
		if (hub == null) {
			throw new EntityNotFoundException();
		}
		logger.info("Hub {} - #homeless orders {}", 
				hubCode, hub.getHomelessOrder().size());
		return new HubDetailWrapper(hub, hub.getHomelessOrder().size(), this.liveMinutes);
	}

	public Location getHubLocation(String hubCode) {
		Hub hub = hubRepo.findHubByHubCode(hubCode);
		if (hub == null) {
			return null;
		}
		return hub.getLocation();
	}

	public void deleteHub(Long id) {
		hubRepo.delete(id);
	}

	public HubDetailWrapper saveHub(String name, String image, String code, String phone, HubType hubType,
			Map<BoxSize, Long> capacity, Double lat, Double lng, String address, boolean active, Date startWorkingHour,
			Date endWorkingHour, String placeName, String street, String level1, String level2) {
		Hub hub = new Hub();
		hub.setName(name);
		hub.setImage(image);
		hub.setCode(code);
		hub.setPhone(phone);
		hub.setHubType(hubType);
		hub.setCapacity(capacity);
		hub.setStartWorkingHour(startWorkingHour);
		hub.setEndWorkingHour(endWorkingHour);
		hub.setActive(active);
		List<Location> locations = locationRepo.findByAddress(address);
		Location location = null;
		if (locations.isEmpty()) {
			location = new Location();
			location.setLat(lat);
			location.setLng(lng);
			location.setAddress(address);
			location.setPlaceName(placeName);
			location.setStreet(street);
			location.setLevel1(level1);
			location.setLevel2(level2);
		} else {
			location = locations.get(0);
			if (StringUtils.isEmpty(location.getPlaceName())) {
				location.setPlaceName(placeName);
			}
			if (StringUtils.isEmpty(location.getLevel1())) {
				location.setStreet(street);
				location.setLevel1(level1);
				location.setLevel2(level2);
			}
		}
		location = locationRepo.save(location);
		hub.setLocation(location);

		return new HubDetailWrapper(hubRepo.save(hub), this.liveMinutes, false);
	}

	public HubDetailWrapper updateHub(Long hubId, String name, String description,
			String image, String code, String phone, HubType hubType,
			Map<BoxSize, Long> capacity, Double lat, Double lng, String address, boolean active, Date startWorkingHour,
			Date endWorkingHour, String placeName, String street, String level1, String level2,
			String mapUrl, String shortenMapUrl, Boolean partnerHub, String hubRegion, Boolean monitor) {
		Hub hub = hubRepo.findOne(hubId);
		if (hub == null) {
			return null;
		}
		hub.setName(name);
		if (!StringUtils.isEmpty(description)) {
			hub.setDescription(description);
		}
		hub.setImage(image);
		hub.setCode(code);
		hub.setPhone(phone);
		hub.setHubType(hubType);
		hub.setCapacity(capacity);
		hub.setStartWorkingHour(startWorkingHour);
		hub.setEndWorkingHour(endWorkingHour);
		hub.setActive(active);
		List<Location> locations = locationRepo.findByAddress(address);
		if (locations.isEmpty()) {

			hub.getLocation().setLat(lat);
			hub.getLocation().setLng(lng);
			hub.getLocation().setAddress(address);
			hub.getLocation().setPlaceName(placeName);
			hub.getLocation().setStreet(street);
			hub.getLocation().setLevel1(level1);
			hub.getLocation().setLevel2(level2);
		} else {
			Location location = locations.get(0);
			if (StringUtils.isEmpty(location.getPlaceName())) {
				location.setPlaceName(placeName);
			}
			if (StringUtils.isEmpty(location.getLevel1())) {
				location.setStreet(street);
				location.setLevel1(level1);
				location.setLevel2(level2);
			}
			location = locationRepo.save(location);
			hub.setLocation(location);
		}
		if (!StringUtils.isEmpty(placeName)) {
			hub.setPlaceName(placeName);
		}
		if (!StringUtils.isEmpty(mapUrl)) {
			hub.setMapUrl(mapUrl);
		}
		if (!StringUtils.isEmpty(shortenMapUrl)) {
			hub.setShortenMapUrl(shortenMapUrl);
		}
		if(partnerHub != null) {
			hub.setPartnerHub(partnerHub);
		}
		if(hubRegion != null) {
			hub.setHubRegion(hubRegion);
		}
		if(monitor != null) {
			hub.setMonitor(monitor);
		}
		return new HubDetailWrapper(hubRepo.saveAndFlush(hub));
	}
	
	public Box reserveSubBoxForOrder(String hubCode, Box box, OrderBooking order) {
		if (box == null) {
			return null;
		}
		
		Hub hub = hubRepo.findHubByHubCode(hubCode);
		if (hub == null) {
			return null;
		}
		ParcelDimension parcelSize = BoxUtil.convertParcelSize(box.getBoxSize());
		box = BoxUtil.reserveSubBoxForOrder(box, parcelSize, order.getOrderCode());	
		box = boxRepo.save(box);		
		logger.info("Reserved box {} size {} for order {} at hub {}. Generate box token ...", 
				box.getId(), box.getBoxSize(),  order.getOrderCode(), hubCode);
		BoxToken b = boxTokenService.generateDropoffBoxToken(hub, box, order, parcelSize, "");
		b = boxTokenRepo.save(b);
		return box;
	}
	
	public Box reserveBox(Hub hub, Box box, OrderBooking order, String secretKey) {
		if (box == null) {
			return null;
		}
		logger.info("Reserving box {} size {} for order {} at hub {}", 
				box.getId(), box.getBoxSize(), order.getOrderCode(), hub.getCode());

		if (BoxGoodsStatus.NOTHING.equals(box.getBoxGoodsStatus())) {
			// Reserve box
			box.setBoxGoodsStatus(BoxGoodsStatus.RESERVED);
		}
		if (BoxGoodsStatus.RESERVED.equals(box.getBoxGoodsStatus())) {
			// Associate order 
			box = BoxUtil.reserveSubBoxForOrder(box, BoxUtil.convertParcelSize(box.getBoxSize()), 
					order.getOrderCode());	
			box = boxRepo.save(box);	
			// Generate box token via using secure code
			logger.info("Reserved box {} size {} for order {} at hub {}. Generate box token via using secure code ...", 
					box.getId(), box.getBoxSize(), order.getOrderCode(), hub.getCode());
			BoxToken b = boxTokenService.generateDropoffBoxToken(hub, box, order, 
					BoxUtil.convertParcelSize(box.getBoxSize()), secretKey);
			b = boxTokenRepo.save(b);	
		}		
		return box;
	}
	
	public Box reserveRandomBox(String hubCode, ParcelDimension parcelSize, boolean upSize) {
		BoxSize boxSize = BoxUtil.convertBoxSize(parcelSize);
		if (boxSize == null) {
			return null;
		}
		return this.reserveRandomBox(hubCode, boxSize, upSize);
	}
	
	public Box reserveRandomBox(String hubCode, BoxSize boxSize, boolean upSize) {
		Box box = this.getRandomBox(hubCode, boxSize, upSize);
		if (box == null) {
			return null;
		}
		box.setBoxGoodsStatus(BoxGoodsStatus.RESERVED);
	    return boxRepo.save(box);
	}
	
	public Box getRandomBox(String hubCode, BoxSize boxSize, boolean upSize) {
		PageRequest pageRequest = new PageRequest(0, 50);
		List<Box> boxes = null;
		while (boxSize != null) {
			boxes = boxRepo.findAutoBoxesAvailableBySize(hubCode, boxSize, pageRequest);
			if (upSize && (boxes.size() == 0)){ 
				boxSize = BoxUtil.upBoxSize(boxSize);
			} else {
				break;
			}
		}		
		if (boxes.size() == 0) {
			return null;
		}
		Random rand = new Random();
		int rNo = rand.nextInt(boxes.size());
		Box b = boxes.get(rNo);
		logger.info("Hub {} - Get random box ID {} - box no {} with size {}",
				hubCode, b.getId(), b.getCode(), boxSize);
		return b;		
	}
	
	public List<String> addBoxes(BoxListWrapper boxList) throws HubException {
		if (boxList == null) {
			throw new HubException(AuthConstant.ERR_BOX_INVALID, "Invalid box list");
		}
		String hubCode = boxList.getHubCode();
		String driverBoard = boxList.getDriverBoard();
		List<BoxInfoWrapper> boxes = boxList.getBoxes();
		if (StringUtils.isEmpty(hubCode) || StringUtils.isEmpty(driverBoard) 
				|| (boxes == null) || (boxes.size() == 0)) {
			throw new HubException(AuthConstant.ERR_BOX_INVALID, "Invalid box data");
		}
		return this.addBoxes(hubCode, driverBoard, boxes);
	}

	private List<String> addBoxes(String hubCode, String driverBoard, List<BoxInfoWrapper> boxes) 
			throws HubException {
		//logger.info("Add boxes - hub {} - driver board {} - #boxes: {}",
		//		hubCode, driverBoard, boxes.size());
		Hub hub = hubRepo.findHubByHubCode(hubCode);
		if (hub == null) {
			throw new HubException(AuthConstant.ERR_HUB_NOTFOUND, "Not found Hub " + hubCode);
		}
		List<String> errBoxes = new ArrayList<String>();
		List<Box> bl = hub.getBoxes();
		for (BoxInfoWrapper b : boxes) {
			if (StringUtils.isEmpty(b.getCode()) || (b.getBoxSize() == null)) {
				logger.warn("Invalid box configuration - code/name {} - size {}",
						b.getCode(), b.getBoxSize());
				errBoxes.add(b.getCode());
			} else {
				List<Box> matchingBoxes = boxRepo.findBoxByHubCodeAndBoxCode(hubCode, b.getCode());
				if ((matchingBoxes != null) && (matchingBoxes.size() > 0)) {
					logger.warn("Already added box - code/name {}", b.getCode());
					errBoxes.add(b.getCode());
				} else {
					Box box = new Box( b.getCode(), b.getBoxSize(), driverBoard, hub.getHubType());
					box = boxRepo.save(box);
					bl.add(box);
				}
			}
		}
		hub.setBoxes(bl);
		
		// Update capacity
		Map<BoxSize, Long> capacity = new HashMap<BoxSize, Long>();
		this.setCapacity(hubCode, bl, capacity, BoxSize.B_SMALL);
		this.setCapacity(hubCode, bl, capacity, BoxSize.B_MEDIUM);
		this.setCapacity(hubCode, bl, capacity, BoxSize.B_LARGE);		
		hub.setCapacity(capacity);
		hub = hubRepo.save(hub);
		return errBoxes;
	}
	
	private Map<BoxSize, Long> setCapacity(String hubCode, List<Box> boxList, 
			Map<BoxSize, Long> capacity, BoxSize boxSize) {
		List<Box> bl = boxList.stream().filter(b -> boxSize.equals(b.getBoxSize())).collect(Collectors.toList());
		Long bCount = new Long(bl.size());
		capacity.put(boxSize, bCount);
		logger.info("Hub {} - #{} boxes: {}", hubCode, boxSize, bCount);
		return capacity;
	}
	
	public HubDetailWrapper addBox(final Long hubId, final String boxCode, final BoxSize boxSize, final String driverBoard,
			final BoxGoodsStatus boxGoodsStatus, final BoxOpenStatus boxOpenStatus) throws HubException {
		final Hub hub = hubRepo.findOne(hubId);
		if (hub == null) {
			throw new HubException(AuthConstant.ERR_NO_ENTITY, "No Hub with value id:" + hubId);
		}
		Long capacity = hub.getCapacity().get(boxSize);
		if (capacity == null) {
			throw new HubException(AuthConstant.ERR_HUB_FULL_CAPACITY, "Hub is not defined capacity");
		}
		if (capacity <= getOccupiedCapacityByBoxSize(hub.getId(), boxSize)) {
			throw new HubException(AuthConstant.ERR_HUB_FULL_CAPACITY,
					"Hub is full capacity for box with small size " + boxSize);
		}
		Box box = new Box(boxCode, boxSize, driverBoard, hub.getHubType());
		box = boxRepo.save(box);
		hub.getBoxes().add(box);
		return new HubDetailWrapper(hubRepo.save(hub));
	}

	public HubDetailWrapper removeBox(final Long hubId, final Long boxId) {
		final Hub hub = hubRepo.findOne(hubId);
		if (hub == null) {
			throw new EntityNotFoundException("No Hub with value id:" + hubId);
		}
		Box box = boxRepo.findOne(boxId);
		if (box == null) {
			throw new EntityNotFoundException("No Box with value id:" + boxId);
		}
		hub.getBoxes().removeIf(b -> b.getId() == boxId);
		return new HubDetailWrapper(hubRepo.save(hub));
	}

	protected int getOccupiedCapacityByBoxSize(final long hubId, final BoxSize boxSize) {
		return hubRepo.countOccupiedCapacityByBoxSize(hubId, boxSize);
	}
	
	public List<HubLocationWrapper> nearbyZoneHub(String level1, String level2, Double lat, Double lng, Integer maxResult) {
		logger.info("nearbyZoneHub - level1 {} - level2 {} - lat {} - lng {} - maxResult {}", 
				level1, level2, lat, lng, maxResult);

		String cndLevel1 = "";
		if (!StringUtils.isEmpty(level1)) {
			cndLevel1 = " AND '" + level1.trim() + "' LIKE CONCAT('%', l.level1, '%')";
		}
		
		String cndLevel2 = "";
		if (!StringUtils.isEmpty(level2)) {
			cndLevel2 = " AND '" + level2.trim() + "' LIKE CONCAT('%', wz.working_zone, '%')";
		}
		String queryStr = "SELECT t.name, t.code, t.locationId, t.lat, t.lng, t.distance"
				+ " FROM ( SELECT h.name, h.code, l.id as locationId, l.lat, l.lng, (((acos(sin((:lat*pi()/180)) * sin((l.lat*pi()/180)) + cos((:lat*pi()/180)) * cos((l.lat*pi()/180)) * cos(((:lng - l.lng)*pi()/180))))*180/pi())*60*1.1515*1.609344) as distance FROM (SELECT zh.* FROM hub zh, hub_working_zone wz WHERE zh.is_active = TRUE AND zh.hub_type = :hubType AND zh.id = wz.hub_id" 
				+ cndLevel2
				+ " ) h, location l"
				+ " WHERE h.location_id = l.id "
                + cndLevel1
				+ " ) t ORDER BY t.distance ASC";
		logger.info("nearbyZoneHub - queryStr {}", queryStr);
		try {
			Query query = em.createNativeQuery(queryStr);
			query.setParameter("lat", lat);
			query.setParameter("lng", lng);
			query.setParameter("hubType", HubType.HUB_MANUAL.name());
			query.setMaxResults(maxResult);

			@SuppressWarnings("unchecked")
			List<Object[]> results = query.getResultList();
			logger.info("nearbyZoneHub - #results {}", (results != null ? results.size() : 0));
			return results.stream().map(record -> new HubLocationWrapper(record)).collect(Collectors.toList());
		} catch (Exception e) {
			logger.error("Failed to find nearby ZONE hub", e);
		}

		return null;
	}

	public List<HubLocationWrapper> nearbySorting(String level1, Double lat, Double lng, Integer maxResult) {
		logger.info("nearbySortingHub - level1 {} - lat {} - lng {} - maxResult {}", 
				level1, lat, lng, maxResult);

		if (StringUtils.isEmpty(level1)) {
			return null;
		}
		String queryStr = "SELECT t.name, t.code, t.locationId, t.lat, t.lng, t.distance" + " FROM ("
				+ " SELECT s.name, s.code, l.id as locationId, l.lat, l.lng, (((acos(sin((:lat*pi()/180)) * sin((l.lat*pi()/180)) + cos((:lat*pi()/180)) * cos((l.lat*pi()/180)) * cos(((:lng - l.lng)*pi()/180))))*180/pi())*60*1.1515*1.609344) as distance FROM sorting_hub s, location l WHERE s.active = TRUE AND s.location_id = l.id AND l.level1 = :level1) t"
				+ " ORDER BY t.distance ASC";
		//logger.info("nearbySortingHub - queryStr {}", queryStr);
		try {
			Query query = em.createNativeQuery(queryStr);
			query.setParameter("lat", lat);
			query.setParameter("lng", lng);
			query.setParameter("level1", level1.trim());
			query.setMaxResults(maxResult);

			@SuppressWarnings("unchecked")
			List<Object[]> results = query.getResultList();

			logger.info("nearbySorting - #results {}", (results != null ? results.size() : 0));
			return results.stream().map(record -> new HubLocationWrapper(record)).collect(Collectors.toList());
		} catch (Exception e) {
			logger.error("Failed to find nearby sorting", e);
		}

		return null;
	}

	public List<HubDetailWrapper> availableAndNearbyHub(
			HubType hubType, 
			Double lat, Double lng, 
			Double maxDistance) {
		logger.info("nearbyAndAvailableHub - hubType {} - lat {} - lng {} - maxDistance {}", 
				hubType, lat, lng, maxDistance);
		List<HubType> hubTypes = new ArrayList<HubType>();
		if (hubType == null) {
			hubTypes.add(HubType.HUB_AUTO);
			hubTypes.add(HubType.HUB_MANUAL);
		} else {
			hubTypes.add(hubType);
		}
		List<Hub> result = hubRepo.findAvailableAndNearbyHubWithinDistance(hubTypes, lat, lng, maxDistance);
		return result.stream().map(hub -> new HubDetailWrapper(hub, this.liveMinutes, false)).collect(Collectors.toList());
	}
	
	public List<HubDetailWrapper> activeAndNearbyHub(
			HubType hubType, 
			Double lat, Double lng, 
			Double maxDistance,
			Boolean isBoxBooking) {
		logger.info("activeAndNearbyHub - hubType {} - lat {} - lng {} - maxDistance {} - isBoxBooking {}", 
				hubType, lat, lng, maxDistance, isBoxBooking);
		List<HubType> hubTypes = new ArrayList<HubType>();
		if (hubType == null) {
			hubTypes.add(HubType.HUB_AUTO);
			hubTypes.add(HubType.HUB_MANUAL);
		} else {
			hubTypes.add(hubType);
		}
		List<Hub> result = hubRepo.findActiveAndNearbyHubWithinDistance(hubTypes, lat, lng, maxDistance);
		if (isBoxBooking != null) {
			return result.stream()
					.filter(hub -> (hub.isBoxBooking() == isBoxBooking))
					.map(h -> new HubDetailWrapper(h, this.liveMinutes, false)).collect(Collectors.toList());
		} else {
			return result.stream().map(h -> new HubDetailWrapper(h, this.liveMinutes, false)).collect(Collectors.toList());
		}
	}
	
	public BaseHubWrapper nearestHub(
			HubType hubType, 
			Double lat, Double lng){
		logger.info("nearestHub: lat {} - lng {} - hubType {}", 
				lat, lng, hubType);
		String cdHubType = "";
		if (hubType != null) {
			cdHubType = " AND h.hub_type = '" + hubType.name() + "'";
		}	
		
		String queryStr = "SELECT t.code, t.hubType, t.name, t.distance"
				+ " FROM ( SELECT h.code, h.hub_type as hubType, h.name, (((acos(sin((:lat*pi()/180)) * sin((l.lat*pi()/180)) + cos((:lat*pi()/180)) * cos((l.lat*pi()/180)) * cos(((:lng - l.lng)*pi()/180))))*180/pi())*60*1.1515*1.609344) as distance"
				+          " FROM hub h, location l" 
				+          " WHERE h.is_active = TRUE " + cdHubType  + " AND h.location_id = l.id) t"
				+ " ORDER BY t.distance ASC";
		logger.info("nearestHub - queryStr {}", queryStr);
		try {
			Query query = em.createNativeQuery(queryStr);
			query.setParameter("lat", lat);
			query.setParameter("lng", lng);

			@SuppressWarnings("unchecked")
			List<Object[]> results = query.getResultList();
			// For debugging
			for (Object[] ret : results){
				logger.info("nearestHub: {} {} {} - distance {}",
						ret[0], ret[1], ret[2], ret[3]);
			}
			return results.size() > 0 ? new BaseHubWrapper(results.get(0)) : null;
		} catch (Exception e) {
			logger.error("Failed to find nearest hub", e);
		}

		return null;
	}
	
	public List<HubDetailWrapper> nearbyHub(
			HubType hubType, 
			Double lat, Double lng, 
			String province, String keyword,
			Double maxDistance,
			Boolean isBoxBooking,
			int maxResult) {
		logger.info("nearbyHub - province {} - keyword {} - lat {} - lng {} - hubType {} - maxDistance {} - isBoxBooking {} - maxResult {}", 
				province, keyword, lat, lng, hubType, maxDistance, isBoxBooking, maxResult);
		String cdDistance = "";
		if (maxDistance > 0) {
			cdDistance = " WHERE t.distance <= " + maxDistance;
		}
		
		String cdBoxBooking = "";
		if ((isBoxBooking != null) && (isBoxBooking)) {
			cdBoxBooking = " AND h.is_box_booking = TRUE";
		}		
		String cdHubType = "";
		if (hubType != null) {
			cdHubType = " AND h.hub_type = '" + hubType.name() + "'";
		}		
		String cdProvince = "";
		if (!StringUtils.isEmpty(province)){
			cdProvince = " AND UPPER(l.level1) = UPPER('" + province + "')";
		}
		String cdKeyword = "";
		if (!StringUtils.isEmpty(keyword)){
			String lKeyword = "%" + keyword.trim() +"%";
			cdKeyword = " AND (h.code like '" + lKeyword + "'" 
								+ " OR h.name like '" + lKeyword + "'" 
								+ " OR l.address like '" + lKeyword + "'"
								+ " OR l.place_name like '" + lKeyword + "')";
		}

		String queryStr = "SELECT t.name, t.code, t.hubType, t.lat, t.lng, t.placeName, t.address, t.level1, t.level2, t.startTime, t.endTime, t.distance, t.liveUpdated"
				+ " FROM ( SELECT h.name, h.code, l.lat, l.lng, l.level1, l.level2, l.place_name as placeName, h.live_updated as liveUpdated, (((acos(sin((:lat*pi()/180)) * sin((l.lat*pi()/180)) + cos((:lat*pi()/180)) * cos((l.lat*pi()/180)) * cos(((:lng - l.lng)*pi()/180))))*180/pi())*60*1.1515*1.609344) as distance, h.hub_type as hubType, l.address, h.start_working_hour as startTime, h.end_working_hour as endTime"
				+ " FROM hub h, location l" 
				+          " WHERE (h.partner_hub = FALSE or h.partner_hub is NULL) AND h.is_active = TRUE " + cdHubType + cdBoxBooking
				+          " AND h.location_id = l.id " + cdProvince + cdKeyword + ") t"
				+ cdDistance + " ORDER BY t.distance ASC";
		logger.info("nearbyHub - queryStr {}", queryStr);
		try {
			Query query = em.createNativeQuery(queryStr);
			query.setParameter("lat", lat);
			query.setParameter("lng", lng);
			if (maxResult > 0) {
				query.setMaxResults(maxResult);
			}

			@SuppressWarnings("unchecked")
			List<Object[]> results = query.getResultList();
			logger.info("nearbyHub - #results {}", (results != null ? results.size() : 0));
			return results.stream().map(record -> new HubDetailWrapper(record, this.liveMinutes)).collect(Collectors.toList());
		} catch (Exception e) {
			logger.error("Failed to find nearby hub", e);
		}

		return null;
	}

	/**
	 * Orders that are reserved/dropped-off to boxes
	 * @param hubId
	 * @return
	 */
	public List<BoxWrapper> getOrderListByHubId(final Long hubId) {
		List<Box> lst = hubRepo.getAssociatedBoxesByHubId(hubId);
		return lst.stream().map(box -> new BoxWrapper(box)).collect(Collectors.toList());
	}

	public Hub getHubByBoxId(long boxId) {
		Hub hub = hubRepo.getHubByBoxId(boxId);
		return hub;
	}

	public Map<HubOperation, HubOrderWrapper> getOrdersByDriverCodeOrStaffCode(
			String hubCode, String assigneeCode, Role role){
		Map<HubOperation, HubOrderWrapper> orderMap = new HashMap<HubOperation, HubOrderWrapper>();
		// Look up staff
		Account acct = accountService.findAccountByStaffCode(assigneeCode);
		if (acct == null) {
			// Look up driver
			acct = driverService.getAccountByDriverCode(assigneeCode);
		}
		if (acct != null) {
			Hub hub = hubRepo.findHubByHubCode(hubCode);
			if (hub != null) { //Hub
				// Hub Outbound
				getHubOrders(orderMap, HubOperation.HUB_OUTBOUND, hubCode, assigneeCode, acct.getUsername(), role);
				// Hub Inbound
				getHubOrders(orderMap, HubOperation.HUB_INBOUND, hubCode, assigneeCode, acct.getUsername(), role);
			} else { //Sorting
				getSortingHubOrders(orderMap, HubOperation.HUB_OUTBOUND, hubCode, assigneeCode, acct.getUsername(), role);
				getSortingHubOrders(orderMap, HubOperation.HUB_INBOUND, hubCode, assigneeCode, acct.getUsername(), role);
			}
		}
		return orderMap;
	}

	private Map<HubOperation, HubOrderWrapper> getHubOrders(Map<HubOperation, HubOrderWrapper> orderMap,
			HubOperation operation, String hubCode, 
			String driverCode, String driverUsername, Role driverRole) {
		List<OrderDetailWrapper> ordList = orderBookingService.getHubOrder(operation, hubCode, 
				driverUsername, driverRole);
		if (ordList != null) {
			orderMap.put(operation, new HubOrderWrapper(hubCode, driverCode, ordList));
			//logger.info(
			//		"getHubOrders - Hub operation {} - hubCode '{}' - driverCode '{}' - driverUsername '{}' - #orders: {}",
			//		operation, hubCode, driverCode, driverUsername, ordList.size());
		}

		return orderMap;
	}

	private Map<HubOperation, HubOrderWrapper> getSortingHubOrders(Map<HubOperation, HubOrderWrapper> orderMap,
			HubOperation operation, String hubCode, 
			String driverCode, String driverUsername, Role driverRole) {
		List<OrderDetailWrapper> ordList = orderBookingService.getSortingHubOrder(operation, hubCode, driverUsername, driverRole);
		if (ordList != null) {
			orderMap.put(operation, new HubOrderWrapper(hubCode, driverCode, ordList));
			//logger.info(
			//		"getSortingHubOrders - Hub operation {} - sortingCode '{}' - driverCode '{}' - driverUsername '{}' - #orders: {}",
			//		operation, hubCode, driverCode, driverUsername, ordList.size());
		}
		return orderMap;
	}

	public HubDetailWrapper getHubInfoByUsername(String username) throws UsernameNotFoundException {
		Account account = accountService.findAccountByUsername(username);
		if (account == null)
			throw new UsernameNotFoundException(username);
		return new HubDetailWrapper(hubAccountRepo.getHubByUserId(account.getId()), this.liveMinutes, false);
	}

	public HubDetailWrapper updateHubCapacity(long hubId, long smallSizeCapacity, long mediumSizeCapacity,
			long largeSizeCapacity) {
		Hub hub = hubRepo.findOne(hubId);
		if (hub == null)
			throw new EntityNotFoundException("Not entity found with id:" + hubId);

		Map<BoxSize, Long> capacity = new HashMap<BoxSize, Long>();
		capacity.put(BoxSize.B_SMALL, smallSizeCapacity);
		capacity.put(BoxSize.B_MEDIUM, mediumSizeCapacity);
		capacity.put(BoxSize.B_LARGE, largeSizeCapacity);

		hub.setCapacity(capacity);
		return new HubDetailWrapper(hubRepo.save(hub), this.liveMinutes, false);
	}

	public OrderBooking changeOrderStatus(String hubCode, String orderCode, OrderStatus newStatus, 
			String note, boolean collectFee, boolean collectCod, PaymentType paymentType, 
			Double lat, Double lng, 
			boolean notifySseEvent) throws OrderException {
		// Hubber can scan both of Order Code or Stamp ID
		// Looking for associated stamp
		orderCode = stampService.retrieveOrderCode(orderCode);
		String userName = SecurityUtil.getCurrentUserName();
        ExternalApiKey apiKey = exOrderBookingService.retrieveApiKey(orderCode);
        boolean notifySms = (apiKey != null) ? apiKey.isSms() : true;
        boolean notifyEmail = (apiKey != null) ? apiKey.isEmail() : true;
		OrderBooking ord = orderBookingService.changeOrderStatus(orderCode, newStatus, "", null, 
				userName, note, collectFee, collectCod, paymentType, lat, lng, 
				notifySseEvent, notifySms, notifyEmail);		
		return ord;
	}
	
	
	public Map<Boolean,List<OrderInfoWrapper>> changeOrderStatusList(List<OrderInfoWrapper> ordList,
			String hubCode, Double lat, Double lng) {
		if (ordList == null) {
			return null;
		}		
		Map<Boolean,List<OrderInfoWrapper>> retList = new HashMap<Boolean,List<OrderInfoWrapper>>();
		List<OrderInfoWrapper> errorList = new ArrayList<OrderInfoWrapper>();
		List<OrderInfoWrapper> successList = new ArrayList<OrderInfoWrapper>();
		OrderInfoWrapper errorOrd = null;
		OrderInfoWrapper successOrd = null;
		for (OrderInfoWrapper ordInfo : ordList) {
			if (StringUtils.isEmpty(ordInfo.getOrderCode())) {
				errorOrd = new OrderInfoWrapper(ordInfo.getOrderCode(), 
						ordInfo.getOrderStatus(), AuthConstant.ERR_ORDER_NOT_FOUND);
				errorList.add(errorOrd);
			} else if (ordInfo.getOrderStatus() == null) {
				errorOrd = new OrderInfoWrapper(ordInfo.getOrderCode(), 
						ordInfo.getOrderStatus(), AuthConstant.ERR_ORDER_INVALID_STATUS);
				errorList.add(errorOrd);
			} else if (!orderBookingService.canMakeChange(ordInfo.getOrderStatus(), Role.ROLE_HUB_STAFF)) {
				errorOrd = new OrderInfoWrapper(ordInfo.getOrderCode(), 
						ordInfo.getOrderStatus(), AuthConstant.ERR_NOPERMISSION);
				errorList.add(errorOrd);
			} else {
				try {			        
					OrderBooking ord = this.changeOrderStatus(hubCode,
							ordInfo.getOrderCode(), ordInfo.getOrderStatus(), "", 
							false, false, null, lat, lng, true);
					successOrd = new OrderInfoWrapper(ord.getOrderCode(), 
							ord.getOrderStatus(), "");
					successList.add(successOrd);
				} catch (OrderException oex) {
					String errCode = oex.getErrorCode();
					errorOrd = new OrderInfoWrapper(ordInfo.getOrderCode(), 
							ordInfo.getOrderStatus(), errCode);
					errorList.add(errorOrd);
				} catch (UndeclaredThrowableException e) {
					String errCode = e.getUndeclaredThrowable().getMessage();
					logger.error("UndeclaredThrowableException - message {}", errCode);
					errorOrd = new OrderInfoWrapper(ordInfo.getOrderCode(), 
							ordInfo.getOrderStatus(), errCode);
					errorList.add(errorOrd);
				}		
			}
		}		
		retList.put(true, successList);
		retList.put(false, errorList);		
		return retList;
	}
	
	/**
	 * Manage homeless orders of Service Point
	 * @param hubCode
	 * @param orderCode
	 * @return
	 */
	public void addHomelessOrder(String hubCode, String orderCode, OrderStatus newStatus) {
		// Order is at Hub
		if ((!StringUtils.isEmpty(hubCode))
				&& (lstHubStatus.contains(newStatus) || lstHubCollectStatus.contains(newStatus))) {
			Hub hub = hubRepo.findHubByHubCode(hubCode);
			if (HubType.HUB_MANUAL.equals(hub.getHubType())) {
				hub.addHomelessOrder(orderCode);
				logger.info("Hub {} - Add Homeless order {} - #Homeless {} ",
						hubCode, orderCode, hub.getHomelessOrder().size());
			}
		}
	}
	
	public Hub removeHomelessOrder(String hubCode, String orderCode) {
		 Hub hub = hubRepo.findHubByHubCode(hubCode);
		 if (HubType.HUB_MANUAL.equals(hub.getHubType())) {
			 hub.removeHomelessOrder(orderCode);
		     logger.info("Hub {} - Remove Homeless order {} - #Homeless {} ", 
		    		 hubCode, orderCode, hub.getHomelessOrder().size());
		 }
		 return hubRepo.save(hub);
	}


	public List<HubDetailWrapper> getSortingList() {
		List<SortingHub> result = sortingHubRepo.getSortingHubList();
		return result.stream().map(sortingHub -> new HubDetailWrapper(sortingHub)).collect(Collectors.toList());
	}

	public Map<SortingOperation, List<OrderWrapper>> getOrderListBySortingCode(
			String sortingCode, SortingOperation type,
			String orderCode,
			Integer page, Integer size) {
		List<OrderStatus> orderStatuses = Arrays.asList(
				OrderStatus.SO_WITH_SORTING,
				OrderStatus.EO_WITH_SORTING);

		final CriteriaBuilder cb = em.getCriteriaBuilder();
		final CriteriaQuery<OrderBooking> query = cb.createQuery(OrderBooking.class);
		final Root<OrderBooking> root = query.from(OrderBooking.class);
		final Join<OrderBooking, MileInfo> mileInfo = root.join("mileInfo", JoinType.INNER);

		List<Predicate> conditions = new ArrayList<Predicate>();
		// Only current mile
		conditions.add(cb.equal(mileInfo.get("mileStatus"), MileStatus.INPROCESS));		
		conditions.add(cb.equal(cb.upper(mileInfo.get("pickupHubCode")), sortingCode.toUpperCase()));
		conditions.add(root.get("orderStatus").in(orderStatuses));		
		if (!StringUtils.isEmpty(orderCode)) {
			conditions.add(cb.like(root.get("orderCode"), 
					"%" + orderCode.trim() + "%"));
		}
		
		if (type != null) {
			final Join<OrderBooking, Location> dropOffLoc = root.join("dropOffLocation", JoinType.INNER);
			final Join<MileInfo, Location> sortingLoc = mileInfo.join("pickupLocation", JoinType.INNER);
			switch (type) {
			case SORTING_INNER_CITY:
				// Same city
				conditions.add(
					cb.equal(cb.upper(sortingLoc.get("level1")), 
						     cb.upper(dropOffLoc.get("level1"))));
				break;
			case SORTING_INTER_CITY:
				// Different city
				conditions.add(
					cb.notEqual(cb.upper(sortingLoc.get("level1")), 
						        cb.upper(dropOffLoc.get("level1"))));
				break;
			default:
				break;			
			}
		}
		
		query.where(cb.and(conditions.toArray(new Predicate[0])));

		List<OrderBooking> ordList = null;
		if ((page != null) && (size != null) && (size.intValue() > 0)) {
			ordList = em.createQuery(query).setFirstResult((page) * size)
					.setMaxResults(size).getResultList();
		} else { // Get all
			ordList = em.createQuery(query).getResultList();
		}
		
		List<OrderWrapper> interList = new ArrayList<OrderWrapper>();
		List<OrderWrapper> innerList = new ArrayList<OrderWrapper>();
		for (OrderBooking o : ordList) {			
			MileInfo mf = o.getCurrentMileInfo();
			String sortingCity = mf.getPickupLocation().getLevel1();
			OrderWrapper wrp = new OrderWrapper(o, mf);
			// Same city
			if (sortingCity.equalsIgnoreCase(o.getDropOffLocation().getLevel1())) {
				innerList.add(wrp);
			} else { // Different city
				interList.add(wrp);
			}
		}
		logger.info("Sorting {} - #orders {} - #inner-city orders {} - #inter-city orders {}", 
				sortingCode, ordList.size(), innerList.size(), interList.size());
		Map<SortingOperation, List<OrderWrapper>> ret = new HashMap<SortingOperation, List<OrderWrapper>>();
		ret.put(SortingOperation.SORTING_INNER_CITY, innerList);
		ret.put(SortingOperation.SORTING_INTER_CITY, interList);
		return ret;	
	}
	
	public Hub updateWorkingZone(String hubCode, List<String> workingZone){
		Hub hub = hubRepo.findHubByHubCode(hubCode);
		if (hub == null) {
			return null;
		}
		hub.setWorkingZone(workingZone);
		return hubRepo.save(hub);
	}
	
	public LocationType getLocationType(String hubCode) {
		if (StringUtils.isEmpty(hubCode)) {
			return LocationType.SHOPPING_MALL;
		}
		Hub hub = hubRepo.findHubByHubCode(hubCode);
		if (hub == null) {
			return LocationType.SHOPPING_MALL;
		}
		return hub.getLocationType();
	}
	
	public int countOvertimeOrders(String hubCode) {
		List<OvertimeWrapper> overtimeList = this.overtimeOrders(hubCode);
		return overtimeList.size();
	}
	
	public List<OvertimeWrapper> overtimeOrders(String hubCode){	
		// Get all PICKUP token included activated & deactivated ones
		// Receiver may cancel collecting order after using token
		List<BoxToken> btl = boxTokenRepo.getBoxTokenByHubCode(BoxActionType.PICKUP, hubCode);
		List<OvertimeWrapper> otl = new ArrayList<OvertimeWrapper>();
		if (btl == null) {
			return otl;
		}		
		for (BoxToken bt : btl) {
			OrderBooking ord = bt.getOrder();
			Long maxBoxUsageMinutes = null;
			String serviceName = "";
			boolean reserveLater = false;
			// Partner's API key - Box usage time
			if (OrderType.isExternalOrderType(ord.getOrderType())) {
				ExternalApiKey apiKey = apiKeyService.findByServiceId(ord.getCreatedBy());
				if (apiKey != null) {
					maxBoxUsageMinutes = apiKey.getBoxUsageTimeInHours() * 60;
					serviceName = apiKey.getServiceInfo() != null ? apiKey.getServiceInfo().getName()
							: apiKey.getServiceName();
					reserveLater = apiKey.reserveLater();
				}
			}			
			
			Date start = null;
			Long estimatedHour = ord.getEstimatedHour();
			if (lstHubCollectStatus.contains(ord.getOrderStatus())
				|| lstDeliveryFailStatus.contains(ord.getOrderStatus())) {
				start = reportService.getPutDropoffBoxTime(ord.getOrderCode());				
				//start = start != null ? start : ord.getUpdated() ;
			} else if (OrderStatus.BOX_BOOKING_AT_HUB_FOR_COLLECTION.equals(ord.getOrderStatus())
					|| OrderStatus.BOX_BOOKING_DELIVERY_FAIL.equals(ord.getOrderStatus())){
				start = reserveLater ? reportService.getPutDropoffBoxTime(ord.getOrderCode()) : ord.getCreated();
			}
			
			if (start != null) {
				long usedMinutes = DateUtil.getDifferenceMinutes(start, new Date());
				long overtimeMinutes = usedMinutes - estimatedHour * 60;
				// Return process
				boolean returned = false;
				if ((maxBoxUsageMinutes != null) && (usedMinutes >= maxBoxUsageMinutes)) {
					//logger.info("Order {} is over max box usage {} minutes - usedMinutes {}",
					//		ord.getOrderCode(), maxBoxUsageMinutes, usedMinutes);
					returned = true;
				} else if (overtimeMinutes >= this.maxOvertimeMinutes) {
					//logger.info("Order {} is over max overtime {} minutes - overtimeMinutes {}",
					//		ord.getOrderCode(), this.maxOvertimeMinutes, overtimeMinutes);
					returned = true;
				}
				
				if (returned) {
					long overtimeHours = DateUtil.getDifferenceHours(start, new Date(), 0);
					otl.add(new OvertimeWrapper(serviceName, ord.getOrderCode(), overtimeHours));
				}
			}
		}
		Collections.sort(otl);
		return otl;
	}
	
	public List<BoxWrapper> cleanUpLocker(String hubCode){	
		List<Box> bl = hubRepo.getUnusedBoxes(hubCode);
		return bl.stream().map(b -> new BoxWrapper(b.getCode())).collect(Collectors.toList());	
	}
	
	public List<OvertimeWrapper> generateReturnedToken(String hubCode){	
		List<OvertimeWrapper> otl = this.overtimeOrders(hubCode);
		for (OvertimeWrapper ot: otl) {
			try {
				BoxTokenWrapper tokenWrp = boxTokenService.generateReturnedToken(hubCode, ot.getOrderCode());
				ot.setBoxToken(tokenWrp);
			} catch (BoxException bex){
				logger.warn("Generate RETURNED token - order {} - error code {}",
						ot.getOrderCode(), bex.getErrorCode());
			}
		}
		return otl;
	}	
	
	public Hub getLocker(String hubcode) {
		Hub locker = null;
		if (!StringUtils.isEmpty(hubcode)) {
			Hub hub = hubRepo.findHubByHubCode(hubcode);
			locker = (hub != null) && HubType.HUB_AUTO.equals(hub.getHubType()) ? hub : null;
		}
		return locker;
	}
	
	public List<HubDetailWrapper> monitorActiveLockers(){
		Sort cri = new Sort(Sort.Direction.ASC, "code");
		List<Hub> result = hubRepo.findHub(HubType.HUB_AUTO, cri);
		return result.stream().map(hub -> { 
			List<Box> boxes = boxRepo.findBoxWithoutAssociatedOrdersByHubCode(
					hub.getCode(), BoxGoodsStatus.RESERVED);
			List<BoxWrapper> wrpBoxes =  boxes.stream().map(b -> new BoxWrapper(b.getCode(), b.getUpdated())).collect(Collectors.toList());
			logger.info("monitorActiveLockers {} - #boxes {}", hub.getCode(), boxes.size());
			return new HubDetailWrapper(hub, wrpBoxes, this.liveMinutes, true); 
			}).collect(Collectors.toList());		
	}
	
	public List<Location> lostFoundAddresses(String keyword){
		logger.info("lostFoundAddresses: keyword {}", keyword);
		final CriteriaBuilder cb = em.getCriteriaBuilder();
		final CriteriaQuery<Location> query = cb.createQuery(Location.class);
		final Root<Hub> root = query.from(Hub.class);
		final Join<Hub, Location> loc = root.join("lostFoundLocation");

		List<Predicate> conditions = new ArrayList<Predicate>();
		if (!StringUtils.isEmpty(keyword)) {
			keyword = keyword.trim();
			String unaccentText = "%" + StringUtil.unAccent(keyword) + "%";
			String dText = "%" + StringUtil.dAccent(keyword) + "%";
			conditions.add(cb.or(
					cb.like(loc.get("address"), unaccentText),
					cb.like(loc.get("level1"), unaccentText),
					cb.like(loc.get("level2"), unaccentText),
					cb.like(loc.get("street"), unaccentText),
					cb.like(loc.get("address"), dText),
					cb.like(loc.get("level1"), dText),
					cb.like(loc.get("level2"), dText),
					cb.like(loc.get("street"), dText)));
		}		
		
		query.select(loc).distinct(true).where(cb.and(conditions.toArray(new Predicate[0]))).orderBy(cb.asc(loc.get("address")));
		return em.createQuery(query).getResultList();
	}
	
	public LockerAction doAction(Long hubId, LockerAction action){
		Hub hub = hubRepo.findOne(hubId);
		if (hub == null) {
			return null;
		}
		hub.setLockerAction(action);
		hub = hubRepo.save(hub);
		logger.info("Set locker {} action {}", hub.getCode(), hub.getLockerAction());
		return hub.getLockerAction();
	}
	
	public ResponseWrapper addOrUpdateLockerMonitorProfile(LockerMonitorProfile lockerMonitorProfile) {
		String errorCode = null;
		LockerMonitorProfile ret = null;
		try {
			logger.warn("addOrUpdateLockerMonitorProfile:: lockerMonitorProfile {}", this.gs.toJson(lockerMonitorProfile));
			Long id = lockerMonitorProfile.getId();
			if(id == null) {
				ret = this.lockerMonitorProfileRepo.save(lockerMonitorProfile);
			} else {
				LockerMonitorProfile lockerMonitorProfileDb = this.lockerMonitorProfileRepo.findOne(id);
				if(lockerMonitorProfileDb != null) {
					String name = lockerMonitorProfile.getName();
					if(!StringUtils.isEmpty(name)) {
						lockerMonitorProfileDb.setName(name);
					}
					
					LockerMonitorType monitorType = lockerMonitorProfile.getMonitorType();
					if(monitorType != null) {
						lockerMonitorProfileDb.setMonitorType(monitorType);
					}
					
					List<String> emails = lockerMonitorProfile.getEmails();
					if(emails != null) {
						lockerMonitorProfileDb.getEmails().clear();
						lockerMonitorProfileDb.getEmails().addAll(emails);
					}
					
					List<String> hubCodes = lockerMonitorProfile.getHubCodes();
					if(hubCodes != null) {
						lockerMonitorProfileDb.getHubCodes().clear();
						lockerMonitorProfileDb.getHubCodes().addAll(hubCodes);
					}
					
					List<String> ccList = lockerMonitorProfile.getCcList();
					if(ccList != null) {
						lockerMonitorProfileDb.getCcList().clear();
						lockerMonitorProfileDb.getCcList().addAll(ccList);
					}
					
					List<String> bccList = lockerMonitorProfile.getBccList();
					if(bccList != null) {
						lockerMonitorProfileDb.getBccList().clear();
						lockerMonitorProfileDb.getBccList().addAll(bccList);
					}
					
					String serviceId = lockerMonitorProfile.getServiceId();
					if(!StringUtils.isEmpty(serviceId)) {
						lockerMonitorProfileDb.setServiceId(serviceId);
					}
					
					Boolean active = lockerMonitorProfile.getActive();
					if(active != null) {
						lockerMonitorProfileDb.setActive(active);
					}
					String description = lockerMonitorProfile.getDescription();
					if(description != null) {
						lockerMonitorProfileDb.setDescription(description);
					}
					Long startTime = lockerMonitorProfile.getStartTime();
					if(startTime != null) {
						lockerMonitorProfileDb.setStartTime(startTime);
					}
					Long endTime = lockerMonitorProfile.getEndTime();
					if(endTime != null) {
						lockerMonitorProfileDb.setEndTime(endTime);
					}
					ret = this.lockerMonitorProfileRepo.save(lockerMonitorProfileDb); 
				} else {
					errorCode = AuthConstant.ERR_LOCKER_MONITOR_PROFILE_NOT_FOUND;
					logger.warn("addOrUpdateLockerMonitorProfile:: not found profile - {}", id);
				}
			}
		} catch(Exception ex) {
			errorCode = AuthConstant.ERR_UNKNOWN;
			logger.error("addOrUpdateLockerMonitorProfile:: {}", ex.getMessage());
		}
		
		ResponseWrapper resp = null;
		if(errorCode == null && ret != null) {
			resp = new ResponseWrapper(true);
			resp.setData(ret);
		} else {
			resp = new ResponseWrapper(errorCode);
		}
		return resp;
	}
	
	public Map<String, HubDetailWrapper> findOfflineLockers() {
		Map<String, HubDetailWrapper> offlineLockers = new HashMap<>();
		Sort cri = new Sort(Sort.Direction.ASC, "code");
		List<Hub> result = hubRepo.findHub(HubType.HUB_AUTO, cri);
		AppInfo info = appInfoRepo.findByAppName("SYSTEM");
		Integer monitorHubMaxCount = info.getMonitorHubMaxCount();
		if(monitorHubMaxCount == null) {
			monitorHubMaxCount = 5;
		}
		for(Hub hub : result) {
			Boolean monitor = hub.getMonitor();
			if(monitor != null && monitor) {
				HubDetailWrapper hubDetailWrapper = new HubDetailWrapper(hub, this.liveMinutes, true);
				if(!hubDetailWrapper.isLive()) {
					Integer hubMonitorCount = hub.getMonitorCount();
					if(hubMonitorCount == null) {
						hubMonitorCount = 0;
					}
					if (hubMonitorCount < monitorHubMaxCount) {
						offlineLockers.put(hub.getCode(), hubDetailWrapper);
					}
				}
			}
		}
		return offlineLockers;
	}
	
	
	public ExternalPartnerResourceProfile findResourceProfile(String hubCode) {
		ExternalPartnerResourceProfile ret = null;
		Hub hub = this.hubRepo.findHubByHubCode(hubCode);
		if(hub != null) {
			String resourceProfileId = hub.getResourceProfileId();
			if(resourceProfileId != null) {
				ret = this.externalPartnerResourceProfileRepo
						.findOne(Long.parseLong(resourceProfileId));
			}
		}
		return ret;
	}
	
	public static void main(String[] args) {
		for(int i=4899;i<5500;i++) {
			System.out.println(i);
		}
	}
}
