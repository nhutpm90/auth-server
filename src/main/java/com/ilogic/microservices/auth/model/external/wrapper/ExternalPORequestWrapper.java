package com.ilogic.microservices.auth.model.external.wrapper;

import java.util.List;

public class ExternalPORequestWrapper {

	private String waybillNo;
	private String consigneeName;
	private String consigneePhone;
	private String dropOffAddress;
	private String hubCode;
	private Long codAmount;
	private List<ExternalOrderPartialWrapper> parcels;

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

	public Long getCodAmount() {
		return codAmount;
	}

	public void setCodAmount(Long codAmount) {
		this.codAmount = codAmount;
	}

	public List<ExternalOrderPartialWrapper> getParcels() {
		return parcels;
	}

	public void setParcels(List<ExternalOrderPartialWrapper> parcels) {
		this.parcels = parcels;
	}

}
