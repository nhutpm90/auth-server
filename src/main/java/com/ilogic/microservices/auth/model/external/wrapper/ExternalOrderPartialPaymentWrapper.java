package com.ilogic.microservices.auth.model.external.wrapper;

public class ExternalOrderPartialPaymentWrapper {

	private String paymentMethod;

	private String paymentProvider;
	private Double ilogicBaseFeeCharge;
	private Double ilogicPerCharge;

	private Double paymentGatewayBaseFeeCharge;
	private Double paymentGatewayPerCharge;

	public String getPaymentMethod() {
		return paymentMethod;
	}

	public void setPaymentMethod(String paymentMethod) {
		this.paymentMethod = paymentMethod;
	}

	public String getPaymentProvider() {
		return paymentProvider;
	}

	public void setPaymentProvider(String paymentProvider) {
		this.paymentProvider = paymentProvider;
	}

	public Double getIlogicBaseFeeCharge() {
		return ilogicBaseFeeCharge;
	}

	public void setIlogicBaseFeeCharge(Double ilogicBaseFeeCharge) {
		this.ilogicBaseFeeCharge = ilogicBaseFeeCharge;
	}

	public Double getIlogicPerCharge() {
		return ilogicPerCharge;
	}

	public void setIlogicPerCharge(Double ilogicPerCharge) {
		this.ilogicPerCharge = ilogicPerCharge;
	}

	public Double getPaymentGatewayBaseFeeCharge() {
		return paymentGatewayBaseFeeCharge;
	}

	public void setPaymentGatewayBaseFeeCharge(Double paymentGatewayBaseFeeCharge) {
		this.paymentGatewayBaseFeeCharge = paymentGatewayBaseFeeCharge;
	}

	public Double getPaymentGatewayPerCharge() {
		return paymentGatewayPerCharge;
	}

	public void setPaymentGatewayPerCharge(Double paymentGatewayPerCharge) {
		this.paymentGatewayPerCharge = paymentGatewayPerCharge;
	}

}
