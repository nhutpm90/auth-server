package com.ilogic.microservices.auth.service.external;

import java.util.Date;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.google.gson.Gson;
import com.ilogic.microservices.auth.model.external.ExternalEventRule;
import com.ilogic.microservices.auth.repo.externalapikey.ExternalEventRuleRepo;
import com.ilogic.microservices.auth.util.AuthConstant;

@Service
public class ExternalEventRuleService {
	// The logger
	private static Logger logger = LoggerFactory.getLogger(ExternalEventRuleService.class);
	
	@Autowired
	ExternalEventRuleRepo eventRuleRepo;
	
	public String getTemplate(String serviceId, int day, String type) {
		logger.warn("getTemplate:: serviceId:: {} - {} - {}", 
				serviceId, day, type);
		String template = "";
		ExternalEventRule er = this.getActiveEventRule(serviceId, day);
		if (er == null) {
			logger.warn("getTemplate:: not found external event rule:: {} - {} - {}", 
					serviceId, day, type);
			return template;
		}
		
		logger.info("Get template: serviceId {} - er:: {}", new Gson().toJson(er));
		switch (type) {
		case AuthConstant.SMS:
			template = er.isSms() ? er.getSmsContent() : "";
			break;
		case AuthConstant.EMAIL:
			template = er.isEmail() ? er.getEmailTemplate() : "";
			break;
		case AuthConstant.RETURN_SMS:
			template = er.isSms() ? er.getReturnSmsContent() : "";
			break;
		case AuthConstant.RETURN_EMAIL:
			template = er.isEmail() ? er.getReturnEmailTemplate() : "";
			break;
		case AuthConstant.ZALO:
			template = er.isZalo() ? er.getZaloTemplate() : "";
			break;
		default:
			break;
		}
		logger.info("Get template: serviceId {} - day {} - type {} - template {}", 
				serviceId, day, type, template);
		return template;
	}

	public List<ExternalEventRule> getEventRules(String serviceId){
		logger.info("Get event rules: serviceId {}", serviceId);
		return eventRuleRepo.findByServiceId(serviceId);
	}
	
	public List<ExternalEventRule> getActiveEventRules(String serviceId){
		logger.info("Get active event rules: serviceId {}", serviceId);
		return eventRuleRepo.findActiveByServiceId(serviceId);
	}	
	
	public ExternalEventRule getEventRule(String serviceId, int day) {
		logger.info("Get event rule: serviceId {} - day {}", serviceId, day);
		return eventRuleRepo.findByServiceIdAndDay(serviceId, day);
	}
	
	public ExternalEventRule getActiveEventRule(String serviceId, int day) {
		logger.info("Get active event rule: serviceId {} - day {}", serviceId, day);
		return eventRuleRepo.findActiveByServiceIdAndDay(serviceId, day);
	}

	public ExternalEventRule save(ExternalEventRule eventRule) {
		return this.save(eventRule.getServiceId(),
				eventRule.getDay(),
				eventRule.getTriggerHour(),
				eventRule.isSms(), eventRule.getSmsContent(),
				eventRule.isEmail(), eventRule.getEmailTemplate(),
				eventRule.isZalo(), eventRule.getZaloTemplate(),
				eventRule.isActive());				
	}
	
	public ExternalEventRule save(String serviceId, int day, String triggerHour,
		boolean sms, String smsContent, 
		boolean email, String emailTemplate,
		boolean zalo, String zaloTemplate,
		boolean isActive) {
		logger.info("Save event rule: serviceId {} - day {} - trigger hour {}",
				serviceId, day, triggerHour);
		ExternalEventRule er = this.getEventRule(serviceId, day);
		if (er == null) {
			er = new ExternalEventRule();
			er.setServiceId(serviceId);
			er.setDay(day);
		}
		er.setTriggerHour(triggerHour);
		er.setSms(sms);
		er.setSmsContent(smsContent);
		er.setEmail(email);
		er.setEmailTemplate(emailTemplate);
		er.setZalo(zalo);
		er.setZaloTemplate(zaloTemplate);
		er.setActive(isActive);
		
		return eventRuleRepo.save(er);
	}
}
