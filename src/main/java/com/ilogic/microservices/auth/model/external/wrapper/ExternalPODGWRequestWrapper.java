package com.ilogic.microservices.auth.model.external.wrapper;

import java.util.List;

public class ExternalPODGWRequestWrapper {

	private String waybillNo;
	private String consigneeName;
	private String consigneePhone;
	private String dropOffAddress;
	private String hubCode;
	private String doNumber;
	private String dgwWaybillNumber;
	private String customerName;
	private Long codAmount;
	private String districtName;
	private String pickupName;
	private String branchSend;
	private String transferPlace;
	private String branchReceive;
	private String mobileDriver;

	private List<ExternalDGWOrderPartialWrapper> parcels;

	public String getWaybillNo() {
		return waybillNo;
	}

	public void setWaybillNo(String waybillNo) {
		this.waybillNo = waybillNo;
	}

	public String getConsigneeName() {
		return consigneeName;
	}

	public void setConsigneeName(String consigneeName) {
		this.consigneeName = consigneeName;
	}

	public String getConsigneePhone() {
		return consigneePhone;
	}

	public void setConsigneePhone(String consigneePhone) {
		this.consigneePhone = consigneePhone;
	}

	public String getDropOffAddress() {
		return dropOffAddress;
	}

	public void setDropOffAddress(String dropOffAddress) {
		this.dropOffAddress = dropOffAddress;
	}

	public String getHubCode() {
		return hubCode;
	}

	public void setHubCode(String hubCode) {
		this.hubCode = hubCode;
	}

	public String getDgwWaybillNumber() {
		return dgwWaybillNumber;
	}

	public void setDgwWaybillNumber(String dgwWaybillNumber) {
		this.dgwWaybillNumber = dgwWaybillNumber;
	}

	public String getCustomerName() {
		return customerName;
	}

	public String getDoNumber() {
		return doNumber;
	}

	public void setDoNumber(String doNumber) {
		this.doNumber = doNumber;
	}

	public void setCustomerName(String customerName) {
		this.customerName = customerName;
	}

	public Long getCodAmount() {
		return codAmount;
	}

	public void setCodAmount(Long codAmount) {
		this.codAmount = codAmount;
	}

	public String getDistrictName() {
		return districtName;
	}

	public void setDistrictName(String districtName) {
		this.districtName = districtName;
	}

	public String getPickupName() {
		return pickupName;
	}

	public void setPickupName(String pickupName) {
		this.pickupName = pickupName;
	}

	public String getBranchSend() {
		return branchSend;
	}

	public void setBranchSend(String branchSend) {
		this.branchSend = branchSend;
	}

	public String getTransferPlace() {
		return transferPlace;
	}

	public void setTransferPlace(String transferPlace) {
		this.transferPlace = transferPlace;
	}

	public String getBranchReceive() {
		return branchReceive;
	}

	public void setBranchReceive(String branchReceive) {
		this.branchReceive = branchReceive;
	}

	public String getMobileDriver() {
		return mobileDriver;
	}

	public void setMobileDriver(String mobileDriver) {
		this.mobileDriver = mobileDriver;
	}

	public List<ExternalDGWOrderPartialWrapper> getParcels() {
		return parcels;
	}

	public void setParcels(List<ExternalDGWOrderPartialWrapper> parcels) {
		this.parcels = parcels;
	}

}
