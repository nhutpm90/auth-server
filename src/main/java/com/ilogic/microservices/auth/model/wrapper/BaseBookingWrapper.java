package com.ilogic.microservices.auth.model.wrapper;

import java.util.Date;

import com.ilogic.microservices.auth.model.Contact;
import com.ilogic.microservices.auth.util.DateUtil;
import com.ilogic.microservices.model.order.OrderStatus;
import com.ilogic.microservices.model.order.wrapper.BaseOrderWrapper;

public class BaseBookingWrapper extends BaseOrderWrapper{	
	private String hubCode;
	private int usedDays; // count days without time section
	private Date putBoxDate;
	private Date latestDate;
	private Contact contact;
	
	private Date putBoxDateWithTime;
	
	// Default constructor for deserialization
	public BaseBookingWrapper(){}
	
	public BaseBookingWrapper(String orderCode, OrderStatus orderStatus,
			String waybillNo, String serviceId) {
		super(orderCode, orderStatus, waybillNo, serviceId);
	}
	public BaseBookingWrapper(String orderCode, OrderStatus orderStatus,
			String waybillNo, Long usedHours, String serviceId) {
		this(orderCode, orderStatus, waybillNo, serviceId);
		this.setUsedHours(usedHours);
	}
	
	public BaseBookingWrapper(String hubCode, String orderCode, OrderStatus orderStatus,
			String waybillNo, Date putBoxTime, Date collectParcelTime, String serviceId,
			Contact contact) {
		this(orderCode, orderStatus, waybillNo, serviceId);		
		if (putBoxTime != null) {
			Date now = new Date();
			// Without time portion
			Date nowWithoutTime = DateUtil.beginOfDay(now);
			Date putBoxWithoutTime = DateUtil.beginOfDay(putBoxTime);	
			if (collectParcelTime != null) { 
				Date collectParcelWithoutTime = DateUtil.beginOfDay(collectParcelTime);	
				this.setUsedHours(DateUtil.getDifferenceHours(putBoxTime, collectParcelTime, 0));
				this.setUsedDays(DateUtil.countDifferenceDays(putBoxWithoutTime, collectParcelWithoutTime));
			} else { // Current used time
				this.setUsedHours(DateUtil.getDifferenceHours(putBoxTime, now, 0));
				this.setUsedDays(DateUtil.countDifferenceDays(putBoxWithoutTime, nowWithoutTime));
			}
			this.setPutBoxDate(putBoxWithoutTime);
			this.setPutBoxDateWithTime(putBoxTime);
		}
		this.setHubCode(hubCode);
		this.setContact(contact);
	}

	public int getUsedDays() {
		return usedDays;
	}

	public void setUsedDays(int usedDays) {
		this.usedDays = usedDays;
	}

	public String getHubCode() {
		return hubCode;
	}

	public void setHubCode(String hubCode) {
		this.hubCode = hubCode;
	}

	public Date getLatestDate() {
		return latestDate;
	}

	public void setLatestDate(Date latestDate) {
		this.latestDate = latestDate;
	}
	
	public Date getLatestDate(long maxDays) {
		this.latestDate = DateUtil.addDays(this.putBoxDate, maxDays);
		return latestDate;
	}

	public Date getLatestDateTime(long maxDays) {
		return DateUtil.addDays(this.putBoxDateWithTime, maxDays);
	}
	
	public Date getPutBoxDate() {
		return putBoxDate;
	}

	public void setPutBoxDate(Date putBoxDate) {
		this.putBoxDate = putBoxDate;
	}

	public Contact getContact() {
		return contact;
	}

	public void setContact(Contact contact) {
		this.contact = contact;
	}

	public Date getPutBoxDateWithTime() {
		return putBoxDateWithTime;
	}

	public void setPutBoxDateWithTime(Date putBoxDateWithTime) {
		this.putBoxDateWithTime = putBoxDateWithTime;
	}
}
