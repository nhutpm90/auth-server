package com.ilogic.microservices.auth.model.wrapper;

public class SpeedLinkResponseWrapper {
	private String description;
	private Integer error_code;
	private String booking_no;
	
	public String getBooking_no() {
		return booking_no;
	}
	public void setBooking_no(String booking_no) {
		this.booking_no = booking_no;
	}
	public String getDescription() {
		return description;
	}
	public void setDescription(String description) {
		this.description = description;
	}
	public Integer getError_code() {
		return error_code;
	}
	public void setError_code(Integer error_code) {
		this.error_code = error_code;
	}
	
}
