package com.ilogic.microservices.auth.service.audit;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.ilogic.microservices.auth.model.Hub;
import com.ilogic.microservices.auth.model.audit.OrderTracking;
import com.ilogic.microservices.auth.model.order.GoodsCategory;
import com.ilogic.microservices.auth.model.order.OrderBooking;
import com.ilogic.microservices.auth.repo.AccountRepo;
import com.ilogic.microservices.auth.repo.audit.OrderTrackingRepo;
import com.ilogic.microservices.auth.service.HubService;
import com.ilogic.microservices.auth.util.AuthConstant;
import com.ilogic.microservices.auth.util.RestUtil;
import com.ilogic.microservices.auth.util.SecurityUtil;
import com.ilogic.microservices.locale.service.LocaleMessageService;

@Service
public class BookingTrackingExecution implements TrackingExecution{
	// The logger
	private static Logger logger = LoggerFactory.getLogger(BookingTrackingExecution.class);

	@Autowired
	OrderTrackingRepo ordTrackingRepo;
	
	@Autowired
	LocaleMessageService msgService;	
	
	@Autowired
	AccountRepo accountRepo;
	
	@Autowired
	RestUtil restUtil;	
	
	@Autowired
	HubService hubService;
	
	@Override
	public OrderTracking save(OrderTracking tracking, OrderBooking ord, 
			GoodsCategory category,
			Double lat, Double lng) {
		String currUsername = SecurityUtil.getCurrentUserName();
		logger.info("tracking-order::{} - {} - {}", ord.getOrderCode(), ord.getOrderType(), currUsername);
		String actedBy = currUsername;
		String des = "";
		String hubCode = ord.getDropOffHubCode();
		Hub hub = hubService.findByHubCode(hubCode);
		switch (ord.getOrderStatus()) {
			case BOX_BOOKING_SUBMITTED:
				des = msgService.getMessage("booking.SUBMITTED",
						new Object[] {hubCode}, restUtil.getPreferredLocale());
				break;
			case BOX_BOOKING_NOT_USED:
				des = msgService.getMessage("booking.NOT_USED",
						new Object[] {}, restUtil.getPreferredLocale());
				break;
			case BOX_BOOKING_CANCELLED:
				des = msgService.getMessage("booking.CANCELLED",
						new Object[] {}, restUtil.getPreferredLocale());
				break;
			case BOX_BOOKING_AT_HUB_FOR_COLLECTION:
				tracking.setLocation(hub.getLocation());
				des = msgService.getMessage("booking.AT_HUB_FOR_COLLECTION",
						new Object[] {}, restUtil.getPreferredLocale());
				break;
			case BOX_BOOKING_DELIVERED:
				tracking.setLocation(hub.getLocation());
				des = msgService.getMessage("booking.DELIVERED",
						new Object[] {}, restUtil.getPreferredLocale());
				break;
			case BOX_BOOKING_COLLECTED_BY_ILOGIC:
				tracking.setStaff(currUsername);
				des = msgService.getMessage("booking.COLLECTED_BY_ILOGIC",
						new Object[] {AuthConstant.ILOGIC_SYSTEM}, restUtil.getPreferredLocale());
				break;
			case BOX_BOOKING_RETURNED_TO_ILOGIC:
				tracking.setStaff(currUsername);
				tracking.setLocation(hub.getLostFoundLocation());
				des = msgService.getMessage("booking.RETURNED_TO_ILOGIC",
						new Object[] {AuthConstant.ILOGIC_SYSTEM}, restUtil.getPreferredLocale());
				break;
			case BOX_BOOKING_DELIVERED_BY_ILOGIC:
				tracking.setStaff(currUsername);
				tracking.setLocation(hub.getLostFoundLocation());
				des = msgService.getMessage("booking.DELIVERED_BY_ILOGIC",
						new Object[] {AuthConstant.ILOGIC_SYSTEM}, restUtil.getPreferredLocale());
				break;
			case BOX_BOOKING_RETURNED_TO_SENDER:
				tracking.setStaff(currUsername);
				tracking.setLocation(hub.getLostFoundLocation());
				des = msgService.getMessage("booking.RETURNED_TO_SENDER",
						new Object[] {}, restUtil.getPreferredLocale());
				break;
			case BOX_BOOKING_LOST_CONFIRMED:
				tracking.setStaff(currUsername);
				des = msgService.getMessage("booking.LOST_CONFIRMED",
						new Object[] {}, restUtil.getPreferredLocale());
				break;
			case BOX_BOOKING_FOUND:
				des = msgService.getMessage("booking.FOUND",
						new Object[] {}, restUtil.getPreferredLocale());
				break;
			case BOX_BOOKING_DISPOSED:
				des = msgService.getMessage("booking.DISPOSED",
						new Object[] {AuthConstant.ILOGIC_SYSTEM}, restUtil.getPreferredLocale());
				break;
			default:
				break;		
		}
		tracking.setDescription(des);
		tracking.setActedBy(actedBy);
		if (lat != null){
			tracking.setLat(lat);
		}
		if (lng != null){
			tracking.setLng(lng);
		}
		return tracking;
	}

}
