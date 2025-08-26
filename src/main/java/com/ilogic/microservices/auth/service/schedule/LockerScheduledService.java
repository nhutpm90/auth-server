package com.ilogic.microservices.auth.service.schedule;

import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.context.config.annotation.RefreshScope;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import com.google.gson.Gson;
import com.ilogic.microservices.auth.model.Hub;
import com.ilogic.microservices.auth.model.order.LockerMonitorProfile;
import com.ilogic.microservices.auth.model.order.LockerMonitorType;
import com.ilogic.microservices.auth.model.wrapper.BoxWrapper;
import com.ilogic.microservices.auth.model.wrapper.HubDetailWrapper;
import com.ilogic.microservices.auth.model.wrapper.LockerMonitorProfileWrapper;
import com.ilogic.microservices.auth.repo.HubRepo;
import com.ilogic.microservices.auth.repo.order.LockerMonitorProfileRepo;
import com.ilogic.microservices.auth.service.BoxService;
import com.ilogic.microservices.auth.service.HubService;
import com.ilogic.microservices.auth.service.file.FtpService;
import com.ilogic.microservices.auth.service.operation.ExternalOrderReportService;
import com.ilogic.microservices.auth.util.AuthConstant;
import com.ilogic.microservices.auth.util.DateUtil;
import com.ilogic.microservices.auth.util.RestUtil;

@RefreshScope
@Service
public class LockerScheduledService {
	// The logger
	private static Logger logger = LoggerFactory.getLogger(LockerScheduledService.class);

	@Autowired
	private ExternalOrderReportService reportService;
	
	@Autowired
	private LockerMonitorProfileRepo lockerMonitorProfileRepo;
	
	@Autowired
	private HubService hubService;
	
	@Autowired
	private BoxService boxService;
		
	@Autowired
	private RestUtil restUtil;
	
	@Autowired
	private Gson gs;
	
	@Autowired
	private HubRepo hubRepo;
	
	@Value("${locker.schedule.minutes}")
    private int scheduledMinutes;	
	
	@Value("${locker.mailGroup}")
    private String mailGroup;		

	@Value("${website.domain}")
	private String websiteDomain;
	
	public int getScheduleMinutes(){
		return scheduledMinutes;
	}
	
	public void process() {
		if(!AuthConstant.SCHEDULING_LOCKER_SERVICE) {
			logger.info("DEBUG::Performance Checking::LockerScheduledService:: skip...");
			return;
		}
		logger.info("DEBUG::Performance Checking::LockerScheduledService:: triggered... every 30 minutes");
//		List<HubDetailWrapper> lstLocker = this.monitorLockers();
		long start = System.currentTimeMillis();
		this.monitorOfflineLockers();
		long end = System.currentTimeMillis();
		logger.info("DEBUG::Performance Checking::LockerScheduledService:: triggered:: monitorOfflineLockers {} - {}", (end-start)/1000, end - start);
		
//		this.releaseUnusedReservedBox(lstLocker);
		
		// Overdue parcel
		start = System.currentTimeMillis();
		reportService.overdue();
		end = System.currentTimeMillis();
		logger.info("DEBUG::Performance Checking::LockerScheduledService:: triggered:: overdue {} - {}", (end-start)/1000, end - start);
    }  
	
	private void releaseUnusedReservedBox(List<HubDetailWrapper> lstLocker){
		for (HubDetailWrapper locker : lstLocker) {
			List<BoxWrapper> unusedBoxes = 
				locker.getBoxes().stream()
					.filter(b -> 
					   (DateUtil.getDifferenceMinutes(b.getUpdated(), new Date()) >= this.scheduledMinutes) // over scheduled minutes 
					).collect(Collectors.toList());
			logger.info("Locker {} - Releasing #un-used RESERVED boxes {}", 
					locker.getCode(), unusedBoxes.size());
			boxService.releaseUnusedReservedBox(unusedBoxes);
		}
	}
	
	public List<HubDetailWrapper> monitorLockers() {
		List<HubDetailWrapper> lstLocker = hubService.monitorActiveLockers();
		StringBuffer sb = new StringBuffer();
		for (HubDetailWrapper locker : lstLocker) {
			//logger.info("monitorLockers {} {} {} - live {}", 
			//		locker.getCode(), locker.getLocation().getAddress(), locker.getName(), locker.isLive());
			Hub hub = locker.getHub();
			Boolean monitor = hub.getMonitor();
			if(monitor == null || monitor) {
				if (!locker.isLive()) {
					String address = locker.getLocation() != null ? locker.getLocation().getAddress() : "";
					sb.append(locker.getCode() + " " + locker.getName() + ": " + address);
					sb.append("<br>");
				}
			}
		}
		
		String content = sb.toString();
		//logger.info("monitorLockers - email content {}", content);
		if (!StringUtils.isEmpty(content)) {
			logger.info("DEBUG::MONITOR:: {}", content);
			restUtil.sendLockerAlarm(content, mailGroup, websiteDomain, "");
		}
		
		return lstLocker;
	}
	
	private void emailContent(StringBuffer sb, HubDetailWrapper locker) {
		String address = locker.getLocation() != null ? locker.getLocation().getAddress() : "";
		sb.append(locker.getCode() + " " + locker.getName() + ": " + address);
		sb.append("<br>");
	}
	
	@Transactional
	public List<LockerMonitorProfileWrapper> monitorOfflineLockers() {
		List<LockerMonitorProfileWrapper> result = new ArrayList<>();
		
		Map<String, HubDetailWrapper> offlineLockers = this.hubService.findOfflineLockers();
		logger.info("LockerScheduledService:: monitorOfflineLockers:: offlineLockers.size {}", offlineLockers.size());
		if(!offlineLockers.isEmpty()) {
			List<LockerMonitorProfile> monitorProfiles = this.lockerMonitorProfileRepo.findAll();
			Long currentHour = Long.parseLong(DateUtil.currentHour(new Date()));
			logger.info("LockerScheduledService:: monitorOfflineLockers:: monitorProfiles.size {} - currentHour {}", 
					monitorProfiles.size(), currentHour);
			for(LockerMonitorProfile profile : monitorProfiles) {
				try {
					Long id = profile.getId();
					Boolean active = profile.getActive();
					if(active != null && active) {
						Long startTime = profile.getStartTime();
						Long endTime = profile.getEndTime();
						if((startTime == null && endTime == null) 
								|| (startTime <=  currentHour && currentHour <= endTime)) {
							List<String> offlineHubCodes = new ArrayList<>();
							LockerMonitorType monitorType = profile.getMonitorType();
							StringBuffer sb = new StringBuffer();
							if(monitorType == LockerMonitorType.ALL) {
								for(Map.Entry<String, HubDetailWrapper> entry : offlineLockers.entrySet()) {
									HubDetailWrapper locker = entry.getValue();
									this.emailContent(sb, locker);
									offlineHubCodes.add(locker.getCode());
								}
							} else if(monitorType == LockerMonitorType.CUSTOM) {
//								List<String> hubCodes = profile.getHubCodes();
								List<String> hubCodes = this.lockerMonitorProfileRepo.findByIdWithHubCodes(id).getHubCodes();
								for(String hubCode : hubCodes) {
									if(offlineLockers.containsKey(hubCode)) {
//								HubDetailWrapper locker = offlineLockers.get(hubCode);
//								String address = locker.getLocation() != null ? locker.getLocation().getAddress() : "";
//								sb.append(locker.getCode() + " " + locker.getName() + ": " + address);
//								sb.append("<br>");
										HubDetailWrapper locker = offlineLockers.get(hubCode);
										this.emailContent(sb, locker);
										offlineHubCodes.add(locker.getCode());
									}
								}
							}
							
							String content = sb.toString();
							if(!StringUtils.isEmpty(content)) {
//								List<String> emails = profile.getEmails();
								List<String> emails = this.lockerMonitorProfileRepo.findByIdWithEmails(id).getEmails();
								if(emails != null && !emails.isEmpty()) {
									String emailsString = String.join(",", emails);
									LockerMonitorProfileWrapper profileWrapper = new LockerMonitorProfileWrapper(
											profile, emailsString, content, offlineHubCodes);
									result.add(profileWrapper);
								}
							}
						}else {
							logger.info("LockerScheduledService:: configTime:: skip profile {} - startTime {} - endTime {} ", 
									profile.getName(), profile.getStartTime(), profile.getEndTime());
						}
					} else {
						logger.info("LockerScheduledService:: monitorOfflineLockers:: skip profile {} - active {}", 
								profile.getName(), profile.getActive());
					}
				} catch(Exception ex) {
					logger.error("monitorOfflineLockers:: err:: {}", ex.getMessage());
				}
			}
			
			// increase monitorCount
				for(Map.Entry<String, HubDetailWrapper> entry : offlineLockers.entrySet()) {
					try {
						Hub hub = entry.getValue().getHub();
						Integer monitorCount = hub.getMonitorCount() == null? 1: hub.getMonitorCount()+1;
						hub.setMonitorCount(monitorCount);
						this.hubRepo.save(hub);
					} catch(Exception ex) {
						logger.error("monitorOfflineLockers:: increase monitorCount:: err:: {}", ex.getMessage());
					}
				}
		}
		
		for(LockerMonitorProfileWrapper data : result) {
			try {
				String subject = data.getLockerMonitorProfile().getDescription();
				String emails = data.getEmails();
				String content = data.getOfflineEmailContent();
				logger.info("LockerScheduledService:: monitorOfflineLockers:: emails {} - contents {}", 
						emails, content);
				restUtil.sendLockerAlarm(content, emails, content, subject);
			} catch(Exception ex) {
				logger.error("monitorOfflineLockers:: send email err:: {}", ex.getMessage());
			}
		}
		return result;
	}
}