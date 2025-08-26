package com.ilogic.microservices.auth.service;

import org.apache.commons.lang.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.ilogic.microservices.auth.model.Contact;
import com.ilogic.microservices.auth.model.Role;
import com.ilogic.microservices.auth.model.order.MileInfo;
import com.ilogic.microservices.auth.model.order.MileStatus;
import com.ilogic.microservices.auth.model.order.OrderBooking;
import com.ilogic.microservices.auth.model.order.ParcelDimension;
import com.ilogic.microservices.auth.model.pricing.MileType;
import com.ilogic.microservices.auth.model.route.Location;
import com.ilogic.microservices.auth.repo.MileInfoRepo;
import com.ilogic.microservices.auth.repo.SortingHubRepo;
import com.ilogic.microservices.auth.service.pricing.SOPricingService;
import com.ilogic.microservices.auth.service.route.RouteService;
import com.ilogic.microservices.auth.util.SecurityUtil;
import com.ilogic.microservices.model.order.OrderStatus;
import com.ilogic.microservices.model.order.OrderType;

@Service
public class MileInfoService {
	// The logger
	private static Logger logger = LoggerFactory
			.getLogger(MileInfoService.class);	
	
	@Autowired
	private MileInfoRepo mileInfoRepo;
	
	@Autowired
	private KeyService keyService;
	
	@Autowired
	private RouteService routeService;
	
	@Autowired
	private SOPricingService soPricingService;
	
	@Autowired
	private SortingHubRepo sortingRepo;
	
	public MileInfo generateMileInfo(
			String from, String to,
			MileType mileType, MileStatus mileStatus,
			String pickupHubCode, Contact pickupInfo, Location pickupLocation,
			String dropoffHubCode, Contact dropoffInfo, Location dropoffLocation,
			Double distance, Long shipperEarning, ParcelDimension parcelSize){
		logger.info("generateMileInfo - mileType {} - mileStatus {} - pickup location {} - dropoff location {} - distance {} - shipperEarning {}",
				mileType, mileStatus, pickupLocation.getAddress(), dropoffLocation.getAddress(), distance, shipperEarning);
		MileInfo mileInfo = new MileInfo();
		mileInfo.setMileType(mileType);
		mileInfo.setMileStatus(mileStatus);
		mileInfo.setPickupHubCode(pickupHubCode);
		mileInfo.setPickupInfo(pickupInfo);
		mileInfo.setPickupLocation(pickupLocation);
		mileInfo.setDropoffHubCode(dropoffHubCode);
		mileInfo.setDropoffInfo(dropoffInfo);
		mileInfo.setDropoffLocation(dropoffLocation);
		mileInfo.setRoute(keyService.generateRoute(pickupLocation,dropoffLocation));
		if ((distance == null) || (distance == 0)) {
			distance = routeService.calculateDistance(
					pickupLocation.getLat(), pickupLocation.getLng(), 
					dropoffLocation.getLat(), dropoffLocation.getLng());
			logger.info("Calculate distance {} - Pickup lat/lng [{}][{}] - Dropoff lat/lng [{}][{}]", 
					distance, pickupLocation.getLat(), pickupLocation.getLng(), dropoffLocation.getLat(), dropoffLocation.getLng());
		}
		boolean sameLoc =  (pickupHubCode != null) 
				&& (dropoffHubCode != null)
				&& (pickupHubCode.equals(dropoffHubCode));
		if (((shipperEarning == null) || (shipperEarning == 0))
		   && (!sameLoc)
		   && (!MileType.MIDDLE_MILE.equals(mileType))){
			shipperEarning = soPricingService.calculateDriverEarning(
					mileType, parcelSize, 
					from, to, distance);
			logger.info("Calculate shipper earning {} - pickup level 1 {} - dropoff level 1 {}", 
				shipperEarning, pickupLocation.getLevel1(), dropoffLocation.getLevel1());
		}
		mileInfo.setDistance(distance);
		mileInfo.setShipperEarning(shipperEarning);
		return mileInfoRepo.save(mileInfo);
	}
	
	public MileInfo save(MileInfo mileInfo) {
		return mileInfoRepo.save(mileInfo);
	}
	
	public MileInfo findOne(Long id){
		return mileInfoRepo.findOne(id);
	}
	
	public MileInfo setAssignee(OrderBooking ord, String assignee, Role assigneeRole){
		if (OrderType.getFOTypes().contains(ord.getOrderType())) {
			return null;
		}
		
		MileInfo mInfo = ord.getCurrentMileInfo();
		if (mInfo == null) {
			return null;
		}
		mInfo.setAssignee(assignee);
		mInfo.setAssigneeRole(assigneeRole);
		return mileInfoRepo.save(mInfo);
	}

	public OrderBooking nextMile(OrderStatus newStatus, OrderBooking ord){
		String updatedBy = SecurityUtil.getCurrentUserName();
		if (OrderStatus.SO_WITH_SORTING.equals(newStatus) ||
			OrderStatus.SO_WITH_LINEHAUL.equals(newStatus) ||
			OrderStatus.EO_WITH_SORTING.equals(newStatus) ||
			OrderStatus.EO_WITH_LINEHAUL.equals(newStatus)) {
			ord.nextMile(updatedBy);
		} else if (OrderStatus.SO_AT_HUB.equals(newStatus) || 
				   OrderStatus.EO_AT_HUB.equals(newStatus) ) {
			MileInfo mi = ord.getCurrentMileInfo();
			if (MileStatus.INITIAL.equals(mi.getMileStatus())) {
				mi.setMileStatus(MileStatus.INPROCESS);
				// Same pickup & drop-off hub code
				if ((!StringUtils.isEmpty(mi.getPickupHubCode()))
					&& (!StringUtils.isEmpty(mi.getDropoffHubCode()))
					&& (mi.getPickupHubCode().equals(mi.getDropoffHubCode()))) {
						ord.nextMile(updatedBy);
					}				
			} else {
				switch (mi.getMileType()) {
				case MIDDLE_MILE:
					ord.nextMile(updatedBy);
					MileInfo nmi = ord.getCurrentMileInfo();
					// Collect at Zone Hub
					if ((nmi != null) && (nmi.getPickupHubCode().equals(nmi.getDropoffHubCode()))){
						if (OrderType.isSOType(ord.getOrderType())) {
							ord.setOrderStatus(OrderStatus.SO_AT_HUB_WAITING_FOR_COLLECT);
						} else if (OrderType.isEOType(ord.getOrderType())) { // EO
							ord.setOrderStatus(OrderStatus.EO_AT_HUB_WAITING_FOR_COLLECT);
						}
					}
					break;
				default:
					ord.nextMile(updatedBy);
					break;
				}		
			}
		} else if (OrderStatus.SO_AT_HUB_WAITING_FOR_COLLECT.equals(newStatus) || 
				OrderStatus.EO_AT_HUB_WAITING_FOR_COLLECT.equals(newStatus)) {
			ord.nextMile(updatedBy);
		}		
		return ord;
	}
}
