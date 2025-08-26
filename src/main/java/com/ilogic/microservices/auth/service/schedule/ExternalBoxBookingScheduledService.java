package com.ilogic.microservices.auth.service.schedule;

import java.util.Date;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.ilogic.microservices.auth.model.app.AppInfo;
import com.ilogic.microservices.auth.repo.app.AppInfoRepo;
import com.ilogic.microservices.auth.service.accounting.AccountingService;
import com.ilogic.microservices.auth.service.external.ExternalBoxBookingService;
import com.ilogic.microservices.auth.util.AuthConstant;
import com.ilogic.microservices.auth.util.DateUtil;

@Service
public class ExternalBoxBookingScheduledService {
	
	private static Logger logger = LoggerFactory
			.getLogger(ExternalBoxBookingScheduledService.class);
	
	@Autowired
	private ExternalBoxBookingService externalBoxBookingService;
	
	@Autowired
	private AccountingService accountingService;
	
	@Autowired
	private AppInfoRepo appInfoRepo;
	
	public void process() {
		if(!AuthConstant.SCHEDULING_EXTERNAL_BOX_BOOKING_SERVICE) {
			logger.info("DEBUG::Performance Checking::ExternalBoxBookingScheduledService:: skip...");
			return;
		}
		logger.info("DEBUG::Performance Checking::ExternalBoxBookingScheduledService:: triggered... every 1 minute");
		long start = System.currentTimeMillis();
		this.externalBoxBookingService.partnerBoxBookingCron();
		long end = System.currentTimeMillis();
		logger.info("DEBUG::Performance Checking::ExternalBoxBookingScheduledService:: triggered:: partnerBoxBookingCron {} - {}", (end-start)/1000, end - start);
    }
	
	public void everydayProcess() {
		logger.info("DEBUG::Performance Checking::everydayProcess:: triggered... at 23h everyday");
		long start = System.currentTimeMillis();
//		this.externalBoxBookingService.partnerBoxBookingCron();
		Date previousDate = DateUtil.addDays(-1);
		String previousDateStr = DateUtil.formatShortenDateNew(null, previousDate);
		logger.info("DEBUG::Performance Checking::everydayProcess:: previousDate {} - previousDateStr {}", previousDate, previousDateStr);
		try {
			AppInfo info = appInfoRepo.findByAppName("SYSTEM");
			List<String> serviceIds = info.getCachedReportPartners();
			
			if(serviceIds != null && !serviceIds.isEmpty()) {
				for(String serviceId : serviceIds) {
					logger.info("DEBUG::Performance Checking::everydayProcess:: rentalLockerReport:: serviceId {}", serviceId);
					accountingService.rentalLockerReport(serviceId, previousDate, previousDate, "0", "1", "1");
				}
			} else {
				logger.info("DEBUG::Performance Checking::everydayProcess:: not found serviceIds...");
			}
		} catch(Exception ex) {
			logger.info("DEBUG::Performance Checking::everydayProcess:: error::error {}", ex.getMessage());
		}
		long end = System.currentTimeMillis();
		logger.info("DEBUG::Performance Checking::everydayProcess:: triggered:: {} - {}", (end-start)/1000, end - start);
    }
}