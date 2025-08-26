package com.ilogic.microservices.auth.model.external.wrapper;

import java.sql.Time;
import java.text.SimpleDateFormat;
import java.util.Date;

import com.ilogic.microservices.auth.model.Hub;
import com.ilogic.microservices.auth.model.HubType;
import com.ilogic.microservices.auth.model.PositionType;
import com.ilogic.microservices.auth.model.route.Location;
import com.ilogic.microservices.auth.util.DateUtil;

public class ExternalHubInfoWrapper extends ExternalHubWrapper{
	private String positionType;
	private String type;
	private Double lat;
	private Double lng;
	private boolean active = true;
	
	private String matinh;
	
	public ExternalHubInfoWrapper(Object[] record, int liveMinutes) {
//		this((String)record[0], (String)record[1], (String)record[2], (String)record[3],
//				(String)record[4], (String)record[5], (String)record[11], (Double)record[6], (Double)record[7],
//				(Time)record[8], (Time)record[9], (Date) record[10], liveMinutes);
		this((String)record[0], (String)record[1], (String)record[2], (String)record[12],
				(String)record[4], (String)record[5], (String)record[11], (Double)record[6], (Double)record[7],
				(Time)record[8], (Time)record[9], (Date) record[10], liveMinutes);
	}

	public ExternalHubInfoWrapper(Hub hub){
		super(hub);
		// Not set <-> INDOOR
		this.setPositionType(hub.getPositionType());
		this.setType(hub.getHubType().name());
		Location loc = hub.getLocation();
		if (loc != null) {
			this.setLevel1(loc.getLevel1());
			this.setLat(loc.getLat());
			this.setLng(loc.getLng());
		}
	}
	
	public ExternalHubInfoWrapper(
			String positionType,
			String hubType, String hubCode, String hubName,
			String address, String level1, String level2, Double lat, Double lng,
			Time startTime, Time endTime, Date liveUpdated, int liveMinutes) {
		super(hubCode, hubName, address);
		this.setPositionType(positionType);
		this.setType(hubType);
		this.setLevel1(level1);
		this.setLevel2(level2);
		this.setLat(lat);
		this.setLng(lng);
		
		SimpleDateFormat sdf = new SimpleDateFormat("HH:mm");
		if (startTime != null) {
			this.setStartWorkingHour(sdf.format(startTime));
		}
		if (endTime != null) {
			this.setEndWorkingHour(sdf.format(endTime));
		}
		this.setActive(true);
		this.liveCheck(HubType.valueOf(hubType), liveUpdated, liveMinutes); 
	}

	public void liveCheck(HubType type, Date liveUpdated, int liveMinutes){
		// Live or lost connection
		if (HubType.HUB_AUTO.equals(type)) {
			Long diff = DateUtil.getDifferenceMinutes(liveUpdated, new Date());
			this.setLive(diff <= liveMinutes);
		}
	}
	
	public String getType() {
		return type;
	}

	public void setType(String type) {
		this.type = type;
	}

	public Double getLat() {
		return lat;
	}

	public void setLat(Double lat) {
		this.lat = lat;
	}

	public Double getLng() {
		return lng;
	}

	public void setLng(Double lng) {
		this.lng = lng;
	}

	public String getPositionType() {
		return positionType;
	}

	public void setPositionType(String positionType) {
		this.positionType =  positionType != null ? 
				positionType : PositionType.INDOOR.name();
	}
	
	public void setPositionType(PositionType positionType) {
		this.positionType = positionType != null ? 
				positionType.name() : PositionType.INDOOR.name();
	}

	public boolean isActive() {
		return active;
	}

	public void setActive(boolean active) {
		this.active = active;
	}

	public String getMatinh() {
		return matinh;
	}

	public void setMatinh(String matinh) {
		this.matinh = matinh;
	}
}
