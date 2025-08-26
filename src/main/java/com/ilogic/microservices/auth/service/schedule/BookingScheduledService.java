package com.ilogic.microservices.auth.service.schedule;

import java.math.BigInteger;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.context.config.annotation.RefreshScope;
import org.springframework.stereotype.Service;

import com.ilogic.microservices.auth.model.app.AppInfo;
import com.ilogic.microservices.auth.repo.app.AppInfoRepo;
import com.ilogic.microservices.auth.repo.secure.SecretKeyRepo;
import com.ilogic.microservices.auth.service.BoxService;
import com.ilogic.microservices.auth.service.booking.BookingService;
import com.ilogic.microservices.auth.service.externalorder.ExternalPartnerApiService;
import com.ilogic.microservices.auth.util.AuthConstant;
import com.ilogic.microservices.auth.util.RestUtil;
import com.ilogic.microservices.model.order.OrderStatus;
import com.ilogic.microservices.model.order.OrderType;


@RefreshScope
@Service
public class BookingScheduledService {
	// The logger
	private static Logger logger = LoggerFactory
			.getLogger(BookingScheduledService.class);
	
	@Autowired
	private BookingService bookingService;
	
	@Autowired
	private BoxService boxService;
	
	@Autowired
	private SecretKeyRepo secretKeyRepo;
	
	@Autowired
	private RestUtil restUtil;
			
	@Value("${bb.remain.minutes}")
    private int remainMinutes;	
	
	@Value("${bb.schedule.minutes}")
    private int scheduleMinutes;	

	@Value("${bb.max.orders}")
    private int maxBookingOrders;
	
	@Autowired
	private ExternalPartnerApiService externalPartnerApiService;
	
	@Autowired
	AppInfoRepo appInfoRepo;
	
	public int getScheduleMinutes(){
		return scheduleMinutes;
	}
	
	public void process() {
		if(!AuthConstant.SCHEDULING_BOOKING_SERVICE) {
			logger.info("DEBUG::Performance Checking::BookingScheduledService:: skip...");
			return;
		}
		logger.info("DEBUG::Performance Checking::BookingScheduledService:: triggered... every 5 minutes");
		// FCM remind for extending time
		long start = System.currentTimeMillis();
		this.nearOvertime();
		long end = System.currentTimeMillis();
		logger.info("DEBUG::Performance Checking::BookingScheduledService:: triggered:: nearOvertime {} - {}", (end-start)/1000, end-start);
		
		start = System.currentTimeMillis();
		this.notUsed();
		end = System.currentTimeMillis();
		logger.info("DEBUG::Performance Checking::BookingScheduledService:: triggered:: notUsed {} - {}", (end-start)/1000, end-start);
		
		// re-trigger failed api begin
		AppInfo info = appInfoRepo.findByAppName("SYSTEM");
		start = System.currentTimeMillis();
		Boolean autoRetriggerApi = info.getAutoRetriggerApi();
		Integer retryFailedApiMaxCount = info.getRetryFailedApiMaxCount();
		if(autoRetriggerApi != null && autoRetriggerApi) {
			if(retryFailedApiMaxCount == null) {
				retryFailedApiMaxCount = 5;
			}
			Map<String, Object> retriggerApiResults = externalPartnerApiService.retriggerFailedApis("1", retryFailedApiMaxCount);
		}
		end = System.currentTimeMillis();
		logger.info("DEBUG::Performance Checking::BookingScheduledService:: triggered:: retriggerFailedApis {} - {} - autoRetriggerApi {} - retryFailedApiMaxCount {}", 
				(end-start)/1000, end-start, autoRetriggerApi, retryFailedApiMaxCount);
		// re-trigger failed api end
	}
	
	private void notUsed() {
		logger.info("DEBUG::Performance Checking::BookingScheduledService:: notUsed");
		// Over booked time but not used
		OrderStatus[] sList = { 
        		OrderStatus.BOX_BOOKING_SUBMITTED};
		List<Object[]> notUsedList = bookingService.findBooking(
	        		Arrays.asList(sList), OrderType.BOX_BOOKING, 0, 0, maxBookingOrders);
		if ((notUsedList == null) || (notUsedList.size() == 0)) {
        	return;
        }
        // For debugging
    	String ordTxt = notUsedList.stream().map(i -> (String)i[1]).collect(Collectors.joining(","));
        logger.info("Booking Scheduled : Over {} minutes - #not-used booking {} - {}",
				scheduleMinutes, notUsedList.size(), ordTxt);
        for (Object[] booking : notUsedList){
        	logger.info("Not used booking - created {} - order code {} - estimated hour {} - created by {}", 
        			booking[0], booking[1], booking[2], booking[3]);  
        	String orderCode = (String)booking[1];
        	bookingService.changeBookingStatus(orderCode, 
        			OrderStatus.BOX_BOOKING_NOT_USED, AuthConstant.ILOGIC_SYSTEM, true);
			// Clean up secret key
			secretKeyRepo.removeSecretKeyByOrderCode(orderCode);
        	// Release box
        	boxService.notUsedOrder(orderCode);
        }
	}
	
	private void nearOvertime() {
		logger.info("DEBUG::Performance Checking::BookingScheduledService:: nearOvertime");
		OrderStatus[] dList = { 
	        		OrderStatus.BOX_BOOKING_SUBMITTED,
	        		OrderStatus.BOX_BOOKING_AT_HUB_FOR_COLLECTION};
        // retryCount: # FCM sent. Will set to ZERO if extending time
        List<Object[]> bookingList = bookingService.findBooking(
        		Arrays.asList(dList), OrderType.BOX_BOOKING, remainMinutes, 1, maxBookingOrders);
        if ((bookingList == null) || (bookingList.size() == 0)) {
        	return;
        }
        // For debugging
    	String ordTxt = bookingList.stream().map(i -> (String)i[1]).collect(Collectors.joining(","));
        logger.info("Booking Scheduled : Over {} minutes - #booking {} has remaining time <= {} minutes and not yet send notification - {}",
				scheduleMinutes, bookingList.size(), remainMinutes, ordTxt);
        for (Object[] booking : bookingList){
        	//logger.info("nearOvertime - created {} - order code {} - estimated hour {} - created by {}", 
        	//		booking[0], booking[1], booking[2], booking[3]);
        	
        	Object id = (Object)booking[4];
        	
        	restUtil.nearOvertime(id, (String)booking[1], ((BigInteger)booking[2]).longValue(), (String)booking[3]);
        	bookingService.informedOvertime((String)booking[1], false);
        }
	}
}