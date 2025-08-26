package com.ilogic.microservices.auth.service;

import java.math.BigInteger;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Calendar;
import java.util.Comparator;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.apache.commons.lang.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import com.ilogic.microservices.auth.api.LockerApi;
import com.ilogic.microservices.auth.model.Hub;
import com.ilogic.microservices.auth.model.HubType;
import com.ilogic.microservices.auth.model.external.ExternalApiKey;
import com.ilogic.microservices.auth.model.external.wrapper.ExternalHubProfileWrapper;
import com.ilogic.microservices.auth.model.wrapper.StatisticWrapper;
import com.ilogic.microservices.auth.repo.HubRepo;
import com.ilogic.microservices.auth.repo.order.PaymentTransactionRepo;
import com.ilogic.microservices.auth.repo.statistic.CustomerStatisticRepo;
import com.ilogic.microservices.auth.repo.statistic.DriverStatisticRepo;
import com.ilogic.microservices.auth.repo.statistic.OrderStatisticRepo;
import com.ilogic.microservices.auth.service.external.ExternalHubService;
import com.ilogic.microservices.auth.service.externalapikey.ExternalApiKeyService;
import com.ilogic.microservices.auth.util.DateUtil;
import com.ilogic.microservices.model.order.OrderStatus;
import com.ilogic.microservices.model.order.OrderType;

@Service
public class StatisticService {
	
	private static Logger logger = LoggerFactory.getLogger(StatisticService.class);
	
	@Autowired
	private OrderStatisticRepo ordStatisRepo;

	@Autowired
	private DriverStatisticRepo drStatisRepo;

	@Autowired
	private CustomerStatisticRepo cusRep;
	
	@Autowired
	private PaymentTransactionRepo transRep;
	
	@Autowired
	private HubRepo hubRepo;

	@Autowired
	private ExternalApiKeyService apiKeyService;
	
	@Autowired
	private ExternalHubService externalHubService;
	
	public List<StatisticWrapper> countOrderByOrderStatus(Date fromDate, Date toDate, 
			OrderType orderType,
			int deliveryPeriod, int pendingPeriod) {
		List<StatisticWrapper> resultList = ordStatisRepo.countOrderByOrderStatus(
				DateUtil.beginOfDay(fromDate),
				DateUtil.endOfDay(toDate),
				orderType);
		List<StatisticWrapper> result = resultList.stream()
				.sorted(Comparator.comparing(StatisticWrapper::getOrderStatus)).collect(Collectors.toList());
		// get pending order in delivery
		Calendar cal = Calendar.getInstance();
		cal.add(Calendar.HOUR, -pendingPeriod);
		
		result.addAll(ordStatisRepo.countPendingOrderInDelivery(cal.getTime(),
				DateUtil.beginOfDay(fromDate),DateUtil.endOfDay(toDate), 
				this.getPendingStatus(orderType), orderType));
		// get delivery successfully within 2 hours
		List<Object[]> deliverdList = ordStatisRepo.countDeliveryOrderWithinHour(deliveryPeriod,
				DateUtil.beginOfDay(fromDate),DateUtil.endOfDay(toDate), 
				this.getDeliveredStatus(orderType), orderType);
		result.addAll(deliverdList.stream().map(t -> {
			String title = (String) t[0];
			BigInteger count = (BigInteger) t[1];
			return new StatisticWrapper(title, count.longValue());
		}).collect(Collectors.toList()));

		return result;
	}

	public List<StatisticWrapper> countDriverByDriverStatus(Date fromDate, Date toDate) {
		List<StatisticWrapper> result = drStatisRepo.countDriverByStatus(DateUtil.beginOfDay(fromDate),
				DateUtil.endOfDay(toDate));
		result.addAll(drStatisRepo.countDriverByLockStatus(DateUtil.beginOfDay(fromDate), DateUtil.endOfDay(toDate)));
		return result;
	}

	public List<StatisticWrapper> countCustomer(Date fromDate, Date toDate) {
		
		List<StatisticWrapper> result = cusRep.countCustomer(DateUtil.beginOfDay(fromDate), DateUtil.endOfDay(toDate));
		if(result!=null && result.get(0).getCount()==0) {
			return new ArrayList<StatisticWrapper>();
		}
			
		return result;
	}
	
	public List<StatisticWrapper> countTransactions(Date fromDate, Date toDate) {		
		List<StatisticWrapper> result = transRep.countByStatus(DateUtil.beginOfDay(fromDate), DateUtil.endOfDay(toDate));
		return result;
	}
	
	private List<OrderStatus> getPendingStatus(OrderType orderType){
		List<OrderStatus> pendingList = null;
		switch (orderType) {
			case FO:
			case EXTERNAL_FO:
				OrderStatus[] foPending = {
						OrderStatus.FO_DISPATCHED,
						OrderStatus.FO_DISPATCHED_FAIL,					
						OrderStatus.FO_ACCEPTED, 
						OrderStatus.FO_WITH_RIDER,
						OrderStatus.FO_IN_DELIVERY,
						OrderStatus.FO_DELIVERY_FAIL,
						OrderStatus.FO_AT_HUB, 
						OrderStatus.FO_AT_HUB_FOR_COLLECTION, 
						OrderStatus.FO_RETURNED_TO_ILOGIC,
						OrderStatus.FO_LOST,
						OrderStatus.FO_FOUND};
				pendingList = Arrays.asList(foPending);
				break;
			case SO:
			case EXTERNAL_SO:
				OrderStatus[] soPending = {
						OrderStatus.SO_PICKUP_DISPATCHED,
						OrderStatus.SO_PICKUP_DISPATCHED_FAIL,					
						OrderStatus.SO_DISPATCHED, 
						OrderStatus.SO_DISPATCHED_FAIL,
						OrderStatus.SO_PICKUP_ACCEPTED,
						OrderStatus.SO_WITH_PICKUP, 
						OrderStatus.SO_AT_HUB, 
						OrderStatus.SO_AT_HUB_WAITING_FOR_COLLECT,
						OrderStatus.SO_WITH_HUB_FOR_SHUTTLE,
						OrderStatus.SO_WITH_SHUTTLE,
						OrderStatus.SO_WITH_SORTING,
						OrderStatus.SO_WITH_LINEHAUL,
						OrderStatus.SO_ACCEPTED,
						OrderStatus.SO_WITH_DRIVER,
						OrderStatus.SO_IN_DELIVERY,
						OrderStatus.SO_DELIVERY_FAIL,
						OrderStatus.SO_RETURNED_TO_HUB,
						OrderStatus.SO_RETURNED_TO_ILOGIC,
						OrderStatus.SO_LOST_DRIVER,
						OrderStatus.SO_LOST_HUB,						
						OrderStatus.SO_LOST_ILOGIC,
						OrderStatus.SO_LOST_LINEHAUL,
						OrderStatus.SO_LOST_PICKUP,
						OrderStatus.SO_LOST_SHUTTLE,
						OrderStatus.SO_LOST_SORTING,
						OrderStatus.SO_FOUND};
				pendingList = Arrays.asList(soPending);
				break;
			case EO:
			case EXTERNAL_EO:
				OrderStatus[] eoPending = {
						OrderStatus.EO_PICKUP_DISPATCHED,
						OrderStatus.EO_PICKUP_DISPATCHED_FAIL,					
						OrderStatus.EO_DISPATCHED, 
						OrderStatus.EO_DISPATCHED_FAIL,
						OrderStatus.EO_PICKUP_ACCEPTED,
						OrderStatus.EO_WITH_PICKUP, 
						OrderStatus.EO_AT_HUB, 
						OrderStatus.EO_AT_HUB_WAITING_FOR_COLLECT,
						OrderStatus.EO_WITH_HUB_FOR_SHUTTLE,
						OrderStatus.EO_WITH_SHUTTLE,
						OrderStatus.EO_WITH_SORTING,
						OrderStatus.EO_WITH_LINEHAUL,
						OrderStatus.EO_ACCEPTED,
						OrderStatus.EO_WITH_DRIVER,
						OrderStatus.EO_IN_DELIVERY,
						OrderStatus.EO_DELIVERY_FAIL,
						OrderStatus.EO_RETURNED_TO_HUB,
						OrderStatus.EO_RETURNED_TO_ILOGIC,
						OrderStatus.EO_LOST_DRIVER,
						OrderStatus.EO_LOST_HUB,						
						OrderStatus.EO_LOST_ILOGIC,
						OrderStatus.EO_LOST_LINEHAUL,
						OrderStatus.EO_LOST_PICKUP,
						OrderStatus.EO_LOST_SHUTTLE,
						OrderStatus.EO_LOST_SORTING,
						OrderStatus.EO_FOUND};
				pendingList = Arrays.asList(eoPending);
				break;
			case BOX_BOOKING:
			case EXTERNAL_LEL:
				OrderStatus[] bbPending = {
						OrderStatus.BOX_BOOKING_AT_HUB_FOR_COLLECTION,
						OrderStatus.BOX_BOOKING_RETURNED_TO_ILOGIC,					
						OrderStatus.BOX_BOOKING_LOST, 
						OrderStatus.BOX_BOOKING_FOUND};
				pendingList = Arrays.asList(bbPending);
				break;
			default:
				pendingList = new ArrayList<OrderStatus>();
				break;
		}
		return pendingList;
	}
	
	private List<OrderStatus> getDeliveredStatus(OrderType orderType){
		List<OrderStatus> deliveredList = null;
		switch (orderType) {
			case FO:
			case EXTERNAL_FO:
				OrderStatus[] foDelivered = {
						OrderStatus.FO_DELIVERED,
						OrderStatus.FO_DELIVERED_BY_ILOGIC};
				deliveredList = Arrays.asList(foDelivered);
				break;
			case SO:
			case EXTERNAL_SO:
				OrderStatus[] soDelivered = {
						OrderStatus.SO_DELIVERED,
						OrderStatus.SO_DELIVERED_BY_ILOGIC};
				deliveredList = Arrays.asList(soDelivered);
				break;
			case EO:
			case EXTERNAL_EO:
				OrderStatus[] eoDelivered = {
						OrderStatus.EO_DELIVERED,
						OrderStatus.EO_DELIVERED_BY_ILOGIC};
				deliveredList = Arrays.asList(eoDelivered);
				break;
			case BOX_BOOKING:
			case EXTERNAL_LEL:
				OrderStatus[] bbDelivered = {
						OrderStatus.BOX_BOOKING_DELIVERED,
						OrderStatus.BOX_BOOKING_DELIVERED_BY_ILOGIC};
				deliveredList = Arrays.asList(bbDelivered);
				break;
			default:
				deliveredList = new ArrayList<OrderStatus>();
				break;
		}
		return deliveredList;
	}
	
	
	public Map<String, List<StatisticWrapper>> reportLockers(String serviceId, String keyword,
			Date fromDate, Date toDate) {
		Sort cri = new Sort(Sort.Direction.ASC, "code");
		List<Hub> lockers = hubRepo.findActiveHub(HubType.HUB_AUTO, cri);
		
		// filter partner hub
		ExternalApiKey externalApiKey = this.apiKeyService.findByServiceId(serviceId);
		if(externalApiKey != null) {
			List<String> autoHubCodes = externalApiKey.getAutoHubCodes();
			Boolean connectPartnerHub = externalApiKey.getConnectPartnerHub();
			if(connectPartnerHub != null && connectPartnerHub) {
				ExternalHubProfileWrapper hubProfileWrapper = this.externalHubService.hubProfileData(externalApiKey);
				autoHubCodes.clear();
				autoHubCodes.addAll(hubProfileWrapper.getAllHubs());
			}
			logger.info("reportLockers: serviceId {} - connectPartnerHub {} - autoHubCodes {}", 
					serviceId, connectPartnerHub, autoHubCodes);
			if(autoHubCodes != null && !autoHubCodes.isEmpty()) {
				lockers = lockers.stream().filter(l -> autoHubCodes.contains(l.getCode()))
							.collect(Collectors.toList());
			}
		}
		
		if (!StringUtils.isEmpty(keyword)) {
			final String kw = keyword.trim();
			lockers = lockers.stream().filter(l -> l.getCode().contains(kw) 
					                             || l.getLocation().getAddress().contains(kw)
					                             || l.getLocation().getLevel1().contains(kw))
					         .collect(Collectors.toList());
		}
		
		Map<String, List<StatisticWrapper>> retList = new HashMap<String, List<StatisticWrapper>>();
		for (Hub fl : lockers) {
			List<StatisticWrapper> rpt = ordStatisRepo.countOrderByDropoffHub(
					serviceId, fromDate, toDate, fl.getCode());
			retList.put(fl.getCode(), rpt);
		}
		
		return retList;
	}
	
}
