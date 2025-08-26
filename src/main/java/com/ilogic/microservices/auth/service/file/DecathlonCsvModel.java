package com.ilogic.microservices.auth.service.file;

import com.ilogic.microservices.auth.model.order.ParcelDimension;

public class DecathlonCsvModel {

	private String waybillNo;
	private String consigneeName;
	private String consigneePhone;
	private String consigneeEmail;
	private String dropoffHubCode;
	private Long codAmount;

	private ParcelDimension parcelSize;
	private String employeeNo;
	
	public DecathlonCsvModel() {
	}

	public DecathlonCsvModel(String waybillNo, String consigneeName, String consigneePhone, String consigneeEmail,
			String dropoffHubCode) {
		this.waybillNo = waybillNo;
		this.consigneeName = consigneeName;
		this.consigneePhone = consigneePhone;
		this.consigneeEmail = consigneeEmail;
		this.dropoffHubCode = dropoffHubCode;
	}

	public String getWaybillNo() {
		return waybillNo;
	}

	public void setWaybillNo(String waybillNo) {
		this.waybillNo = waybillNo;
	}

	public String getConsigneePhone() {
		return consigneePhone;
	}

	public void setConsigneePhone(String consigneePhone) {
		this.consigneePhone = consigneePhone;
	}

	public String getConsigneeEmail() {
		return consigneeEmail;
	}

	public void setConsigneeEmail(String consigneeEmail) {
		this.consigneeEmail = consigneeEmail;
	}

	public String getDropoffHubCode() {
		return dropoffHubCode;
	}

	public void setDropoffHubCode(String dropoffHubCode) {
		this.dropoffHubCode = dropoffHubCode;
	}

	public Long getCodAmount() {
		return codAmount;
	}

	public void setCodAmount(Long codAmount) {
		this.codAmount = codAmount;
	}

	public String getConsigneeName() {
		return consigneeName;
	}

	public void setConsigneeName(String consigneeName) {
		this.consigneeName = consigneeName;
	}

	public ParcelDimension getParcelSize() {
		return parcelSize;
	}

	public void setParcelSize(ParcelDimension parcelSize) {
		this.parcelSize = parcelSize;
	}

	public String getEmployeeNo() {
		return employeeNo;
	}

	public void setEmployeeNo(String employeeNo) {
		this.employeeNo = employeeNo;
	}
}
