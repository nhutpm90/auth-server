package com.ilogic.microservices.auth.service.audit;

import java.util.Optional;

import org.apache.commons.lang.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.ilogic.microservices.Constant;
import com.ilogic.microservices.auth.model.Account;
import com.ilogic.microservices.auth.model.HubOperation;
import com.ilogic.microservices.auth.model.audit.OrderTracking;
import com.ilogic.microservices.auth.model.order.GoodsCategory;
import com.ilogic.microservices.auth.model.order.MileInfo;
import com.ilogic.microservices.auth.model.order.MileStatus;
import com.ilogic.microservices.auth.model.order.OrderBooking;
import com.ilogic.microservices.auth.model.route.Location;
import com.ilogic.microservices.auth.repo.AccountRepo;
import com.ilogic.microservices.auth.repo.audit.OrderTrackingRepo;
import com.ilogic.microservices.auth.service.DriverService;
import com.ilogic.microservices.auth.service.OrderBookingService;
import com.ilogic.microservices.auth.util.RestUtil;
import com.ilogic.microservices.auth.util.SecurityUtil;
import com.ilogic.microservices.locale.service.LocaleMessageService;
import com.ilogic.microservices.model.order.OrderType;

@Service
public class OrderTrackingExecution implements TrackingExecution{
	// The logger
	private static Logger logger = LoggerFactory.getLogger(OrderBookingService.class);
	
	@Autowired
	OrderTrackingRepo ordTrackingRepo;
	
	@Autowired
	LocaleMessageService msgService;	
	
	@Autowired
	DriverService driverService;
	
	@Autowired
	AccountRepo accountRepo;
	
	@Autowired
	RestUtil restUtil;

	@Override
	public OrderTracking save(OrderTracking tracking, OrderBooking ord, 
			GoodsCategory category,
			Double lat, Double lng) {
		String currUsername = SecurityUtil.getCurrentUserName();
		logger.info("InternalOrderTrackingExecution - currUsername {}", currUsername);
		Optional<Account> acctOpt = accountRepo.findByUsername(currUsername);
		String staff = "";
		String actedBy = currUsername;
		Account acct = null;
		if (acctOpt.isPresent()) {
			acct = acctOpt.get();
		}
		String des = "";
		Location nextDes = null;
		Location pHubLoc = null;
		Location cHubLoc = null;
		MileInfo currMi = null;
		String hubCode = "";
		String assignee = "";
		String receiver = "";
		switch (ord.getOrderStatus()) {
			case FO_SUBMITTED:
				// Collect parcel from Customer
				if (StringUtils.isEmpty(ord.getPickupHubCode())) { 
					tracking.setLocation(ord.getPickupLocation());
				} else {
					nextDes = ord.getPickupLocation();
				}
				des = msgService.getMessage("tracking.SUBMITTED",
						new Object[] {}, restUtil.getPreferredLocale());
				break;
			case SO_SUBMITTED:
			case EO_SUBMITTED:
				// Collect parcel from Customer
				currMi = ord.getCurrentMileInfo();
				if (StringUtils.isEmpty(ord.getPickupHubCode())) { 
					nextDes = currMi.getDropoffLocation();
					tracking.setLocation(ord.getPickupLocation());
				} else { 
					nextDes = currMi.getPickupLocation();
				}
				des = msgService.getMessage("tracking.SUBMITTED",
						new Object[] {}, restUtil.getPreferredLocale());
				break;
			case FO_AT_HUB:
				actedBy = StringUtils.isEmpty(ord.getShipper()) ? ord
						.getPickupInfo().getPhoneNumber() : ord.getShipper();
				staff = this.isLogisticsStaff(acct) ? acct.getUsername() : "";
				tracking.setStaff(staff);
				tracking.setAction(HubOperation.HUB_INBOUND);
				hubCode = ord.getPickupHubCode();
				pHubLoc = ord.getPickupLocation();
				tracking.setLocation(pHubLoc);
				nextDes = ord.getDropOffLocation();
				des = msgService.getMessage("tracking.AT_HUB",
						new Object[] {hubCode}, restUtil.getPreferredLocale());
				break;
			case SO_AT_HUB:
			case EO_AT_HUB:
				currMi = ord.getCurrentMileInfo();
				assignee = currMi.getAssignee();
				actedBy = StringUtils.isEmpty(assignee) ? currMi.getPickupInfo().getPhoneNumber() : assignee;
				staff =  this.isLogisticsStaff(acct) ? acct.getUsername() : "";
				tracking.setStaff(staff);
				tracking.setAction(HubOperation.HUB_INBOUND);
				if ((currMi != null) && (MileStatus.INITIAL.equals(currMi.getMileStatus()))) {
					nextDes = (currMi != null) ? currMi.getDropoffLocation() : null;
					hubCode = currMi.getPickupHubCode();
					pHubLoc = currMi.getPickupLocation();						
				} else {
					MileInfo nextMi = ord.getNextMileInfo();
					nextDes = (nextMi != null) ? nextMi.getDropoffLocation() : null;
					hubCode = currMi.getDropoffHubCode();
					pHubLoc = currMi.getDropoffLocation();
				}	
				tracking.setLocation(pHubLoc);
				des = msgService.getMessage("tracking.AT_HUB",
						new Object[] {hubCode}, restUtil.getPreferredLocale());
				break;
			case FO_REJECTED_BY_SYSTEM:
			case SO_REJECTED_BY_SYSTEM:
			case EO_REJECTED_BY_SYSTEM:
				des = msgService.getMessage("tracking.REJECTED_BY_SYSTEM",
						new Object[] {}, restUtil.getPreferredLocale());
				break;
			case FO_CANCELLED:	
			case SO_CANCELLED:	
			case EO_CANCELLED:	
				des = msgService.getMessage("tracking.CANCELLED",
						new Object[] {}, restUtil.getPreferredLocale());
				break;
			case FO_ACCEPTED:
				currMi = ord.getCurrentMileInfo();
				assignee = ord.getShipper();
				tracking.setStaff(assignee);
				des = msgService.getMessage("tracking.ACCEPTED",
						new Object[] {}, restUtil.getPreferredLocale());
				break;
			case SO_PICKUP_ACCEPTED:
			case SO_ACCEPTED:
			case EO_PICKUP_ACCEPTED:
			case EO_ACCEPTED:	
				currMi = ord.getCurrentMileInfo();
				assignee = currMi.getAssignee();
				tracking.setStaff(assignee);
				des = msgService.getMessage("tracking.ACCEPTED",
						new Object[] {}, restUtil.getPreferredLocale());
				break;
			case FO_WITH_RIDER:
				currMi = ord.getCurrentMileInfo();
				assignee = ord.getShipper();
				tracking.setStaff(assignee);
				tracking = this.setOutBound(tracking, ord);
				des = msgService.getMessage("tracking.WITH_RIDER",
						new Object[] {actedBy}, restUtil.getPreferredLocale());
				break;
			case SO_WITH_PICKUP:
			case SO_WITH_DRIVER:
			case SO_WITH_SHUTTLE:
				currMi = ord.getCurrentMileInfo();
				assignee = currMi.getAssignee();
				tracking.setStaff(assignee);
				tracking = this.setOutBound(tracking, ord);
				des = msgService.getMessage("tracking.WITH_RIDER",
						new Object[] {actedBy}, restUtil.getPreferredLocale());
				break;
			case FO_IN_DELIVERY:
				currMi = ord.getCurrentMileInfo();
				assignee = ord.getShipper();
				tracking.setStaff(assignee);
				des = msgService.getMessage("tracking.IN_DELIVERY",
						new Object[] {}, restUtil.getPreferredLocale());
				break;
			case SO_IN_DELIVERY:
			case EO_IN_DELIVERY:
				currMi = ord.getCurrentMileInfo();
				assignee = currMi.getAssignee();
				tracking.setStaff(assignee);
				des = msgService.getMessage("tracking.IN_DELIVERY",
						new Object[] {}, restUtil.getPreferredLocale());
				break;
			case FO_AT_HUB_FOR_COLLECTION:
				actedBy = StringUtils.isEmpty(ord.getShipper()) ? currUsername : ord.getShipper();
				staff = this.isLogisticsStaff(acct) ? acct.getUsername() : "";				
				tracking.setStaff(staff);
				tracking.setAction(HubOperation.HUB_INBOUND);
				hubCode = ord.getDropOffHubCode();
				cHubLoc = ord.getDropOffLocation();
				tracking.setLocation(cHubLoc);
				des = msgService.getMessage("tracking.AT_HUB_FOR_COLLECTION",
						new Object[] {hubCode}, restUtil.getPreferredLocale());
				break;
			case SO_AT_HUB_WAITING_FOR_COLLECT:
			case EO_AT_HUB_WAITING_FOR_COLLECT:
				currMi = ord.getCurrentMileInfo();
				assignee = currMi.getAssignee();
				actedBy = StringUtils.isEmpty(assignee) ? currUsername : assignee;
				staff =  this.isLogisticsStaff(acct) ? acct.getUsername() : "";
				tracking.setStaff(staff);
				tracking.setAction(HubOperation.HUB_INBOUND);
                 // Already moved to last mile
				currMi = ord.getCurrentMileInfo();
				hubCode = currMi.getPickupHubCode();
				cHubLoc = currMi.getPickupLocation();				
				tracking.setLocation(cHubLoc);
				des = msgService.getMessage("tracking.AT_HUB_FOR_COLLECTION",
						new Object[] {hubCode}, restUtil.getPreferredLocale());
				break;
			case FO_DELIVERED:
			case SO_DELIVERED:
			case EO_DELIVERED:
				staff = this.isLogisticsStaff(acct) ? acct.getUsername() : "";
				tracking.setStaff(staff);
				tracking = this.setOutBound(tracking, ord);				
				receiver = ord.getDropOffInfo().getName();
				receiver = StringUtils.isEmpty(receiver) ? ord.getDropOffInfo().getPhoneNumber() : receiver;
				des = msgService.getMessage("tracking.DELIVERED",
						new Object[] {receiver}, restUtil.getPreferredLocale());
				break;
			case FO_DELIVERY_FAIL:
			case SO_DELIVERY_FAIL:
			case EO_DELIVERY_FAIL:
				des = msgService.getMessage("tracking.DELIVERY_FAIL",
						new Object[] {}, restUtil.getPreferredLocale());
				break;
			case FO_AT_HUB_FOR_RETURN:
				tracking.setAction(HubOperation.HUB_INBOUND);
				// TODO hubCode
				des = msgService.getMessage("tracking.AT_HUB_FOR_RETURN",
						new Object[] {}, restUtil.getPreferredLocale());
				break;
			case FO_LOST_CONFIRMED:
			case SO_LOST_CONFIRMED:
			case EO_LOST_CONFIRMED:
				des = msgService.getMessage("tracking.LOST_CONFIRMED",
						new Object[] {}, restUtil.getPreferredLocale());
				break;
			case FO_FOUND:
			case SO_FOUND:
			case EO_FOUND:
				des = msgService.getMessage("tracking.FOUND",
						new Object[] {}, restUtil.getPreferredLocale());
				break;
			case FO_RETURNED_TO_SENDER:
			case SO_RETURNED_TO_SENDER:
			case EO_RETURNED_TO_SENDER:
				des = msgService.getMessage("tracking.RETURNED_TO_SENDER",
						new Object[] {}, restUtil.getPreferredLocale());
				break;			
			case FO_RETURNED_TO_ILOGIC:
			case SO_RETURNED_TO_ILOGIC:
			case EO_RETURNED_TO_ILOGIC:
				des = msgService.getMessage("tracking.RETURNED_TO_ILOGIC",
						new Object[] {Constant.PRODUCT_NAME}, restUtil.getPreferredLocale());
				break;				
			case FO_DELIVERED_BY_ILOGIC:
			case SO_DELIVERED_BY_ILOGIC:
			case EO_DELIVERED_BY_ILOGIC:
				receiver = ord.getDropOffInfo().getName();
				receiver = StringUtils.isEmpty(receiver) ? ord.getDropOffInfo().getPhoneNumber() : receiver;
				des = msgService.getMessage("tracking.DELIVERED_BY_ILOGIC",
						new Object[] {actedBy, receiver}, restUtil.getPreferredLocale());
				break;
			case FO_DISPOSED:
			case SO_DISPOSED:
			case EO_DISPOSED:
				des = msgService.getMessage("tracking.DISPOSED",
						new Object[] {Constant.PRODUCT_NAME}, restUtil.getPreferredLocale());
				break;
			case SO_WITH_SORTING:
			case EO_WITH_SORTING:
				tracking.setAction(HubOperation.HUB_INBOUND);
				MileInfo nextMi = ord.getNextMileInfo();
				nextDes = (nextMi != null) ? nextMi.getDropoffLocation() : null;
				tracking.setStaff(staff);				
				currMi = ord.getCurrentMileInfo();		
				tracking.setLocation(currMi.getDropoffLocation());
				des = msgService.getMessage("tracking.WITH_SORTING",
						new Object[] {currMi.getDropoffHubCode()}, restUtil.getPreferredLocale());
				break;
			case SO_WITH_LINEHAUL:
			case EO_WITH_LINEHAUL:
				nextMi = ord.getNextMileInfo();
				nextDes = (nextMi != null) ? nextMi.getDropoffLocation() : null;
				des = msgService.getMessage("tracking.WITH_LINEHAUL",
						new Object[] {}, restUtil.getPreferredLocale());
				break;
			default:
				currMi = ord.getCurrentMileInfo();
				nextDes = (currMi != null) ? currMi.getDropoffLocation() : null;
				break;		
		}
		tracking.setHubCode(hubCode);
		tracking.setDescription(des);
		if (nextDes != null) {
			tracking.setNextDestination(nextDes);
		}
		if (lat != null){
			tracking.setLat(lat);
		}
		if (lng != null){
			tracking.setLng(lng);
		}
		return tracking;
	}
	
	private OrderTracking setOutBound(OrderTracking tracking, OrderBooking ord){
		boolean outbound = 
	      ((OrderType.getFOTypes().contains(ord.getOrderType())) && (!StringUtils.isEmpty(ord.getPickupHubCode())))
		  || ((OrderType.getSOEOTypes().contains(ord.getOrderType())) && (!StringUtils.isEmpty(ord.getCurrentMileInfo().getPickupHubCode())));
	
		if (outbound) {
			tracking.setAction(HubOperation.HUB_OUTBOUND);
		}

		return tracking;
	}
	
	private boolean isLogisticsStaff(Account acct){
		return (acct != null) && (acct.isHubber() 
									|| acct.isSortingStaff()
									|| acct.isStationStaff());
	}
}
