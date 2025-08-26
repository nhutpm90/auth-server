package com.ilogic.microservices.auth.model.external.lel.wrapper;

import java.util.List;

public class TpsToTplPackageCreationRequestWrapper {

	private String packageCode;
	private String trackingNumber;

	private TpsToTplShipperWrapper shipper;

	private TpsToTplOriginWrapper origin;
	private TpsToTplDestinationWrapper destination;
	private TpsToTplReturnInfoWrapper returnInfo;

	private TpsToTplLastMileStationWrapper lastMileStation;

	private List<TpsToTplItemWrapper> items;

	public String getPackageCode() {
		return packageCode;
	}

	public void setPackageCode(String packageCode) {
		this.packageCode = packageCode;
	}

	public String getTrackingNumber() {
		return trackingNumber;
	}

	public void setTrackingNumber(String trackingNumber) {
		this.trackingNumber = trackingNumber;
	}

	public TpsToTplDestinationWrapper getDestination() {
		return destination;
	}

	public void setDestination(TpsToTplDestinationWrapper destination) {
		this.destination = destination;
	}

	public TpsToTplLastMileStationWrapper getLastMileStation() {
		return lastMileStation;
	}

	public void setLastMileStation(TpsToTplLastMileStationWrapper lastMileStation) {
		this.lastMileStation = lastMileStation;
	}

	public TpsToTplOriginWrapper getOrigin() {
		return origin;
	}

	public void setOrigin(TpsToTplOriginWrapper origin) {
		this.origin = origin;
	}

	public TpsToTplShipperWrapper getShipper() {
		return shipper;
	}

	public void setShipper(TpsToTplShipperWrapper shipper) {
		this.shipper = shipper;
	}

	public List<TpsToTplItemWrapper> getItems() {
		return items;
	}

	public void setItems(List<TpsToTplItemWrapper> items) {
		this.items = items;
	}

	public TpsToTplReturnInfoWrapper getReturnInfo() {
		return returnInfo;
	}

	public void setReturnInfo(TpsToTplReturnInfoWrapper returnInfo) {
		this.returnInfo = returnInfo;
	}

}
