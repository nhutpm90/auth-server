package com.ilogic.microservices.auth.model.external;

import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;

@Entity
public class ExternalEventRule {
	@Id
	@GeneratedValue(strategy = GenerationType.AUTO)
	private Long id;
	
	private String serviceId;		
	private boolean sms;
	private boolean email;
	private boolean zalo;
	private String smsContent; 
	private String emailTemplate; 
	private String zaloTemplate;
	
	// First day: 0 - drop-off parcel day
	// Second day: 1 (Next day), ...
	private int day;
	private String triggerHour; // HH ie 15 -> 3hPM
	private boolean isActive;

	private String returnSmsContent; 
	private String returnEmailTemplate;
	
	public String getServiceId() {
		return serviceId;
	}

	public void setServiceId(String serviceId) {
		this.serviceId = serviceId;
	}

	public boolean isActive() {
		return isActive;
	}

	public void setActive(boolean isActive) {
		this.isActive = isActive;
	}

	public int getDay() {
		return day;
	}

	public void setDay(int day) {
		this.day = day;
	}

	public boolean isSms() {
		return sms;
	}

	public void setSms(boolean sms) {
		this.sms = sms;
	}

	public boolean isEmail() {
		return email;
	}

	public void setEmail(boolean email) {
		this.email = email;
	}

	public String getSmsContent() {
		return smsContent;
	}

	public void setSmsContent(String smsContent) {
		this.smsContent = smsContent;
	}

	public String getEmailTemplate() {
		return emailTemplate;
	}

	public void setEmailTemplate(String emailTemplate) {
		this.emailTemplate = emailTemplate;
	}

	public String getTriggerHour() {
		return triggerHour;
	}

	public void setTriggerHour(String triggerHour) {
		this.triggerHour = triggerHour;
	}

	public String getReturnSmsContent() {
		return returnSmsContent;
	}

	public void setReturnSmsContent(String returnSmsContent) {
		this.returnSmsContent = returnSmsContent;
	}

	public String getReturnEmailTemplate() {
		return returnEmailTemplate;
	}

	public void setReturnEmailTemplate(String returnEmailTemplate) {
		this.returnEmailTemplate = returnEmailTemplate;
	}

	public boolean isZalo() {
		return zalo;
	}

	public void setZalo(boolean zalo) {
		this.zalo = zalo;
	}

	public String getZaloTemplate() {
		return zaloTemplate;
	}

	public void setZaloTemplate(String zaloTemplate) {
		this.zaloTemplate = zaloTemplate;
	}
}
