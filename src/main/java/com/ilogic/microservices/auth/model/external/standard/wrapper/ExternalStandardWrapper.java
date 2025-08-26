package com.ilogic.microservices.auth.model.external.standard.wrapper;

public class ExternalStandardWrapper {

	private ExternalStandardOrderWrapper order;
	private ExternalStandardHubWrapper hub;
	private ExternalStandardBoxWrapper box;
	private ExternalStandardDropOffWrapper dropOff;
	private ExternalStandardPickupWrapper pickup;
	private ExternalStandardConsigneeWrapper consigneeInfo;

	private String extraParams;

//	private String mabc;
	
	public ExternalStandardWrapper(ExternalStandardOrderWrapper order, ExternalStandardHubWrapper hub,
			ExternalStandardBoxWrapper box, ExternalStandardDropOffWrapper dropOff,
			ExternalStandardPickupWrapper pickup, ExternalStandardConsigneeWrapper consigneeInfo) {
		this.order = order;
		this.hub = hub;
		this.box = box;
		this.dropOff = dropOff;
		this.pickup = pickup;
		this.consigneeInfo = consigneeInfo;
	}
	
	public ExternalStandardWrapper(ExternalStandardOrderWrapper order) {
		this.order = order;
	}

	public ExternalStandardOrderWrapper getOrder() {
		return order;
	}

	public void setOrder(ExternalStandardOrderWrapper order) {
		this.order = order;
	}

	public ExternalStandardDropOffWrapper getDropOff() {
		return dropOff;
	}

	public void setDropOff(ExternalStandardDropOffWrapper dropOff) {
		this.dropOff = dropOff;
	}

	public ExternalStandardPickupWrapper getPickup() {
		return pickup;
	}

	public void setPickup(ExternalStandardPickupWrapper pickup) {
		this.pickup = pickup;
	}

	public ExternalStandardConsigneeWrapper getConsigneeInfo() {
		return consigneeInfo;
	}

	public void setConsigneeInfo(ExternalStandardConsigneeWrapper consigneeInfo) {
		this.consigneeInfo = consigneeInfo;
	}

	public String getExtraParams() {
		return extraParams;
	}

	public void setExtraParams(String extraParams) {
		this.extraParams = extraParams;
	}

	public ExternalStandardHubWrapper getHub() {
		return hub;
	}

	public void setHub(ExternalStandardHubWrapper hub) {
		this.hub = hub;
	}

	public ExternalStandardBoxWrapper getBox() {
		return box;
	}

	public void setBox(ExternalStandardBoxWrapper box) {
		this.box = box;
	}

//	public String getMabc() {
//		return mabc;
//	}
//
//	public void setMabc(String mabc) {
//		this.mabc = mabc;
//	}
}
