package com.ilogic.microservices.auth.model.wrapper;

public class OtpWrapper {
	private String otp;
	private String smsCode;
	
	public OtpWrapper() {
		this.setOtp(otp);
	}

	public String getOtp() {
		return otp;
	}

	public void setOtp(String otp) {
		this.otp = otp;
	}

	public String getSmsCode() {
		return smsCode;
	}

	public void setSmsCode(String smsCode) {
		this.smsCode = smsCode;
	}
}
