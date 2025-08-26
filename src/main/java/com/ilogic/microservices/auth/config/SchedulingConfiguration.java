package com.ilogic.microservices.auth.config;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Date;
import java.util.TimeZone;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.Trigger;
import org.springframework.scheduling.TriggerContext;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.SchedulingConfigurer;
import org.springframework.scheduling.config.ScheduledTaskRegistrar;
import org.springframework.scheduling.support.CronTrigger;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import com.ilogic.microservices.auth.service.schedule.BookingScheduledService;
import com.ilogic.microservices.auth.service.schedule.ExternalBoxBookingScheduledService;
import com.ilogic.microservices.auth.service.schedule.ExternalFOScheduledService;
import com.ilogic.microservices.auth.service.schedule.ExternalSOEOScheduledService;
import com.ilogic.microservices.auth.service.schedule.FOScheduledService;
import com.ilogic.microservices.auth.service.schedule.LockerScheduledService;
import com.ilogic.microservices.auth.service.schedule.POScheduledService;
import com.ilogic.microservices.auth.service.schedule.PartnerScheduledService;
import com.ilogic.microservices.auth.service.schedule.SOEOScheduledService;

@Configuration
@EnableScheduling
public class SchedulingConfiguration implements SchedulingConfigurer {
	// The logger
	private static Logger logger = LoggerFactory
			.getLogger(SchedulingConfiguration.class);

	@Autowired
	FOScheduledService foService;

	@Autowired
	POScheduledService poService;
	
	@Autowired
	SOEOScheduledService soEOService;
	
	@Autowired
	ExternalFOScheduledService externalFoService;
	
	@Autowired
	ExternalSOEOScheduledService externalSoEoService;
	
	@Autowired
	BookingScheduledService bookingService;
	
	@Autowired
	LockerScheduledService lockerService;
	
	@Autowired
	PartnerScheduledService partnerService;
	
	@Autowired
	ExternalBoxBookingScheduledService externalBoxBookingService;
	
	@Value("${partner.cron}")
	private String cronExpression;
	
	@Value("${timezone}")
	private String timeZone;
	
	@Value("${fo.option}")
	private boolean foOption;
	
//	private String cleanBoxCronExpression = "*/10 * * * *"; 
	
	@Value("${partner.exteralBoxBookingCronExpression}")
	private String exteralBoxBookingCronExpression = "0 * * * * *";
	
	// 8, 9 and 10 o'clock of every day.
	// 0 0 8-10 * * * 
	private String everdayCronExpression = "0 30 23 * * *";
	
	@Override
	public void configureTasks(ScheduledTaskRegistrar taskRegistrar) {		
//		if (this.foOption) {		
//			taskRegistrar.addTriggerTask(()-> foService.dispatchOrders(),
//					triggerContext -> {
//				Instant nextTriggerTime = Instant.now().plus(foService.getDispatchingSeconds(),ChronoUnit.SECONDS);
//				return Date.from(nextTriggerTime);
//			});
//		}
		
//		taskRegistrar.addTriggerTask(()-> soEOService.dispatchOrders(),
//				triggerContext -> {
//			Instant nextTriggerTime = Instant.now().plus(soEOService.getDispatchingSeconds(),ChronoUnit.SECONDS);
//			return Date.from(nextTriggerTime);
//		});
		
//		taskRegistrar.addTriggerTask(()-> externalFoService.dispatchOrders(),
//				triggerContext -> {
//			Instant nextTriggerTime = Instant.now().plus(externalFoService.getDispatchingSeconds(),ChronoUnit.SECONDS);
//			return Date.from(nextTriggerTime);
//		});
		
//		taskRegistrar.addTriggerTask(()-> externalSoEoService.dispatchOrders(),
//				triggerContext -> {
//			Instant nextTriggerTime = Instant.now().plus(externalSoEoService.getDispatchingSeconds(),ChronoUnit.SECONDS);
//			return Date.from(nextTriggerTime);
//		});
		
		taskRegistrar.addTriggerTask(()-> bookingService.process(),
				triggerContext -> {
			Instant nextTriggerTime = Instant.now().plus(bookingService.getScheduleMinutes()* 60,ChronoUnit.SECONDS);
			return Date.from(nextTriggerTime);
		});
		
		taskRegistrar.addTriggerTask(()-> lockerService.process(),
				triggerContext -> {
			Instant nextTriggerTime = Instant.now().plus(lockerService.getScheduleMinutes()* 60,ChronoUnit.SECONDS);
//			Instant nextTriggerTime = Instant.now().plus(1* 60,ChronoUnit.SECONDS);
			return Date.from(nextTriggerTime);
		});

		TimeZone configTimeZone = TimeZone.getTimeZone(timeZone);
		taskRegistrar.addTriggerTask(()-> partnerService.process(),
			new Trigger() {
            @Override
            public Date nextExecutionTime(TriggerContext triggerContext) {
                CronTrigger trigger = new CronTrigger(cronExpression, configTimeZone);
                Date nextExec = trigger.nextExecutionTime(triggerContext);
                return nextExec;
            }
        });
		
		taskRegistrar.addTriggerTask(()-> externalBoxBookingService.process(),
			new Trigger() {
            @Override
            public Date nextExecutionTime(TriggerContext triggerContext) {
                CronTrigger trigger = new CronTrigger(exteralBoxBookingCronExpression, configTimeZone);
                Date nextExec = trigger.nextExecutionTime(triggerContext);
                return nextExec;
            }
        });
		
		taskRegistrar.addTriggerTask(()-> externalBoxBookingService.everydayProcess(),
			new Trigger() {
            @Override
            public Date nextExecutionTime(TriggerContext triggerContext) {
                CronTrigger trigger = new CronTrigger(everdayCronExpression, configTimeZone);
                Date nextExec = trigger.nextExecutionTime(triggerContext);
                return nextExec;
            }
        });
	}

}
