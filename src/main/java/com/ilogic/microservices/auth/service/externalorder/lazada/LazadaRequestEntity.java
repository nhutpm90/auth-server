package com.ilogic.microservices.auth.service.externalorder.lazada;

public class LazadaRequestEntity {

//	'tracking_number'    => 'required|string',
//	'status'             => 'required|string',
//	'reason_code'        => 'string',
//	'datetime'           => 'required|date_format_UNIX',
//	'location'           => 'string',
//	'longitude'          => 'numeric',
//	'latitude'           => 'numeric',
//	'driver_name'        => 'string',
//	'driver_contact'     => 'string',
//	'receiver_name'      => 'string',
//	'receiver_signature' => 'string',

	private String tracking_number;
	private String status;
	private Long datetime;
	private String receiver_signature;
	private String reason_code;

	public String getTracking_number() {
		return tracking_number;
	}

	public void setTracking_number(String tracking_number) {
		this.tracking_number = tracking_number;
	}

	public String getStatus() {
		return status;
	}

	public void setStatus(String status) {
		this.status = status;
	}

	public Long getDatetime() {
		return datetime;
	}

	public void setDatetime(Long datetime) {
		this.datetime = datetime;
	}

	public String getReceiver_signature() {
		return receiver_signature;
	}

	public void setReceiver_signature(String receiver_signature) {
		this.receiver_signature = receiver_signature;
	}

	public String getReason_code() {
		return reason_code;
	}

	public void setReason_code(String reason_code) {
		this.reason_code = reason_code;
	}

}
