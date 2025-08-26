package com.ilogic.microservices.auth.model.wrapper;

public class OvertimeWrapperPartial {
	private String partnerWaybill;

	public OvertimeWrapperPartial(String partnerWaybill) {
		this.partnerWaybill = partnerWaybill;
	}

	public String getPartnerWaybill() {
		return partnerWaybill;
	}

	public void setPartnerWaybill(String partnerWaybill) {
		this.partnerWaybill = partnerWaybill;
	}

}