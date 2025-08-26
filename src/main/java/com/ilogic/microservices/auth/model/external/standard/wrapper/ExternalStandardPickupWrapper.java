package com.ilogic.microservices.auth.model.external.standard.wrapper;

public class ExternalStandardPickupWrapper {

	private String offlineSecureCode;
	private String otp;

	public String getOfflineSecureCode() {
		return offlineSecureCode;
	}

	public void setOfflineSecureCode(String offlineSecureCode) {
		this.offlineSecureCode = offlineSecureCode;
	}

	public String getOtp() {
		return otp;
	}

	public void setOtp(String otp) {
		this.otp = otp;
	}

}
