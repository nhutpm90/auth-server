package com.ilogic.microservices.auth.service.schedule;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.ilogic.microservices.auth.service.file.FtpService;
import com.ilogic.microservices.auth.service.operation.ExternalOrderReportService;
import com.ilogic.microservices.auth.util.AuthConstant;

@Service
public class PartnerScheduledService {
	
	private static Logger logger = LoggerFactory
			.getLogger(PartnerScheduledService.class);
	
	@Value("${partner.schedule.minutes}")
    private int scheduledMinutes;		
	
	@Autowired
	private FtpService ftpService;
	
	@Autowired
	ExternalOrderReportService reportService;
	
	public int getScheduleMinutes(){
		return scheduledMinutes;
	}
	
	public void process() {
		if(!AuthConstant.SCHEDULING_PARTNER_SERVICE) {
			logger.info("DEBUG::Performance Checking::PartnerScheduledService:: skip...");
			return;
		}
		// Only applicable for external services
//		ftpService.processFiles();
		logger.info("DEBUG::Performance Checking::PartnerScheduledService:: triggered... every 60 minutes");
		long start = System.currentTimeMillis();
		reportService.shipmentInDropoffLocker();	
		long end = System.currentTimeMillis();
		logger.info("DEBUG::Performance Checking::PartnerScheduledService:: triggered:: shipmentInDropoffLocker {} - {}", (end-start)/1000, end - start);
    }  
}