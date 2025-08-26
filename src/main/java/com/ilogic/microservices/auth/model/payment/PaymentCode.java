package com.ilogic.microservices.auth.model.payment;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;

import com.ilogic.microservices.auth.util.StringUtil;

@Entity
public class PaymentCode {	
	/**
	 * MySQL doesn't support sequences.
	 */
	@Id
	@GeneratedValue(strategy = GenerationType.AUTO)
	private Long id;
	
	private String paymentCode;	
	private String description;
	private String remark;
	private String accountType;
	
	// Increase/decrease on Customer account
	@Column(length=1)
	private String customerSign = "";
	// Increase/decrease on iLogic account
	@Column(length=1)
	private String ilogicSign = "";
	// Increase/decrease on Hubber account
	@Column(length=1)
	private String hubberSign = "";
	// Increase/decrease on Driver account
	@Column(length=1)
	private String driverSign = "";
	// Increase/decrease on ICC account
	@Column(length=1)
	private String iccSign = "";
	// Increase/decrease on Partner account
	@Column(length=1)
	private String partnerSign = "";

	public String getPaymentCode() {
		return paymentCode;
	}

	public void setPaymentCode(String paymentCode) {
		this.paymentCode = paymentCode;
	}

	public String getDescription() {
		return description;
	}

	public void setDescription(String description) {
		this.description = description;
	}

	public String getRemark() {
		return remark;
	}

	public void setRemark(String remark) {
		this.remark = StringUtil.shortenText(remark);
	}

	public String getAccountType() {
		return accountType;
	}

	public void setAccountType(String accountType) {
		this.accountType = accountType;
	}

	public String getiLogicSign() {
		return ilogicSign;
	}

	public void setiLogicSign(String iLogicSign) {
		this.ilogicSign = iLogicSign;
	}

	public String getHubberSign() {
		return hubberSign;
	}

	public void setHubberSign(String hubberSign) {
		this.hubberSign = hubberSign;
	}

	public String getDriverSign() {
		return driverSign;
	}

	public void setDriverSign(String driverSign) {
		this.driverSign = driverSign;
	}

	public String getCustomerSign() {
		return customerSign;
	}

	public void setCustomerSign(String customerSign) {
		this.customerSign = customerSign;
	}

	public String getIccSign() {
		return iccSign;
	}

	public void setIccSign(String iccSign) {
		this.iccSign = iccSign;
	}

	public String getPartnerSign() {
		return partnerSign;
	}

	public void setPartnerSign(String partnerSign) {
		this.partnerSign = partnerSign;
	}
}
