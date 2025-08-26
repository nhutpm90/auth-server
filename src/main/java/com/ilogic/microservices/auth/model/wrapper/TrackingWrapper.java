package com.ilogic.microservices.auth.model.wrapper;

import java.util.Date;
import java.util.List;

import org.springframework.beans.factory.annotation.Value;

public class TrackingWrapper {
	
	private int pageNumber;
	
	private int totalCount;
	
	@Value("${otp.length}")
	//@Value("${default.max.pageSize}")
	private int limit;
	
	private String slug;
	
	private List<?> trackings;
	
	private Date createdAtMin; //Start date and time of trackings created
	
	private Date createdAtMax; //End date and time of trackings created base on max days of order that can be store at ilogic hub
	
	private String fields;
	
	private String returnToSender;
	
	public String getFields() {
		return fields;
	}

	public void setFields(String fields) {
		this.fields = fields;
	}

	public TrackingWrapper(final List<?> entities, final int pageNumber) {
	      this.trackings = entities;
	      this.totalCount = entities.size();
	      this.pageNumber = pageNumber;
	}

	public int getTotalCount() {
		return totalCount;
	}

	public void setTotalCount(int totalCount) {
		this.totalCount = totalCount;
	}
	
	public int getPageNumber() {
		return pageNumber;
	}

	public void setPageNumber(int pageNumber) {
		this.pageNumber = pageNumber;
	}

	public List<?> getTrackings() {
		return trackings;
	}

	public void setTrackings(List<?> trackings) {
		this.trackings = trackings;
	}

	public String getSlug() {
		return slug;
	}

	public void setSlug(String slug) {
		this.slug = slug;
	}

	public Date getCreatedAtMin() {
		return createdAtMin;
	}

	public void setCreatedAtMin(Date createdAtMin) {
		this.createdAtMin = createdAtMin;
	}

	public Date getCreatedAtMax() {
		return createdAtMax;
	}

	public void setCreatedAtMax(Date createdAtMax) {
		this.createdAtMax = createdAtMax;
	}

	public String getReturnToSender() {
		return returnToSender;
	}

	public void setReturnToSender(String returnToSender) {
		this.returnToSender = returnToSender;
	}
	
	
}
