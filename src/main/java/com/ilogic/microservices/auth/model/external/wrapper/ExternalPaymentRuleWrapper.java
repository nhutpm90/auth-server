package com.ilogic.microservices.auth.model.external.wrapper;

import java.util.List;

public class ExternalPaymentRuleWrapper {
	
	// MOMO, VNPAY
	private String paymentProvider;

	// VNPAY_GATEWAY, QR
	private String paymentMethod;

	// ilogic percentage charge
	private Double ilogicPerCharge;
	// ilogic base fee charge
	private Double ilogicBaseFeeCharge;
	
	// local card percentage charge
	private Double localCardPerCharge;
	// local card base fee charge
	private Double localCardBaseFeeCharge;
	
	// conditions for international cards
	private List<String> internationalCards;
	
	// international card percentage charge
	private Double iCardPerCharge;
	// international card base fee charge
	private Double iCardBaseFeeCharge;
	
	public String getPaymentProvider() {
		return paymentProvider;
	}
	public void setPaymentProvider(String paymentProvider) {
		this.paymentProvider = paymentProvider;
	}
	public String getPaymentMethod() {
		return paymentMethod;
	}
	public void setPaymentMethod(String paymentMethod) {
		this.paymentMethod = paymentMethod;
	}
	public Double getIlogicPerCharge() {
		return ilogicPerCharge;
	}
	public void setIlogicPerCharge(Double ilogicPerCharge) {
		this.ilogicPerCharge = ilogicPerCharge;
	}
	public Double getIlogicBaseFeeCharge() {
		return ilogicBaseFeeCharge;
	}
	public void setIlogicBaseFeeCharge(Double ilogicBaseFeeCharge) {
		this.ilogicBaseFeeCharge = ilogicBaseFeeCharge;
	}
	public Double getLocalCardPerCharge() {
		return localCardPerCharge;
	}
	public void setLocalCardPerCharge(Double localCardPerCharge) {
		this.localCardPerCharge = localCardPerCharge;
	}
	public Double getLocalCardBaseFeeCharge() {
		return localCardBaseFeeCharge;
	}
	public void setLocalCardBaseFeeCharge(Double localCardBaseFeeCharge) {
		this.localCardBaseFeeCharge = localCardBaseFeeCharge;
	}
	public List<String> getInternationalCards() {
		return internationalCards;
	}
	public void setInternationalCards(List<String> internationalCards) {
		this.internationalCards = internationalCards;
	}
	public Double getiCardPerCharge() {
		return iCardPerCharge;
	}
	public void setiCardPerCharge(Double iCardPerCharge) {
		this.iCardPerCharge = iCardPerCharge;
	}
	public Double getiCardBaseFeeCharge() {
		return iCardBaseFeeCharge;
	}
	public void setiCardBaseFeeCharge(Double iCardBaseFeeCharge) {
		this.iCardBaseFeeCharge = iCardBaseFeeCharge;
	}
}
