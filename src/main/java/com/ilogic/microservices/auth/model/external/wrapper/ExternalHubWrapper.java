package com.ilogic.microservices.auth.model.external.wrapper;


import java.text.SimpleDateFormat;
import java.util.Date;

import com.ilogic.microservices.auth.model.Hub;
import com.ilogic.microservices.auth.model.route.Location;

public class ExternalHubWrapper {	

	private String code;
	private String name;
	private String placeName;
	private String address;
	private String level1;
	private String level2;	
	
	private String startWorkingHour;
	private String endWorkingHour;	
	private boolean live = true;
	
	public ExternalHubWrapper(String code, String name, String address){
		this.setCode(code);
		this.setName(name);
		this.setAddress(address);
	}

	public ExternalHubWrapper(Hub hub){
		if (hub == null) {
			return;
		}
		this.setCode(hub.getCode());
		this.setName(hub.getName());
		Location loc = hub.getLocation();
		if (loc != null) {
			this.setAddress(loc.getAddress());
			this.setLevel1(loc.getLevel1());
			this.setLevel2(loc.getLevel2());
		}
		
		try {
			SimpleDateFormat sdf = new SimpleDateFormat("HH:mm");
			Date startTime = hub.getStartWorkingHour();
			Date endTime = hub.getEndWorkingHour();
			if (startTime != null) {
				this.setStartWorkingHour(sdf.format(startTime));
			}
			if (endTime != null) {
				this.setEndWorkingHour(sdf.format(endTime));
			}
		} catch(Exception ex) {
			
		}
	}	
	
	public String getCode() {
		return code;
	}

	public void setCode(String code) {
		this.code = code;
	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public String getAddress() {
		return address;
	}

	public void setAddress(String address) {
		this.address = address;
	}

	public String getLevel1() {
		return level1;
	}

	public void setLevel1(String level1) {
		this.level1 = level1;
	}

	public String getLevel2() {
		return level2;
	}

	public void setLevel2(String level2) {
		this.level2 = level2;
	}

	public String getStartWorkingHour() {
		return startWorkingHour;
	}

	public void setStartWorkingHour(String startWorkingHour) {
		this.startWorkingHour = startWorkingHour;
	}

	public String getEndWorkingHour() {
		return endWorkingHour;
	}

	public void setEndWorkingHour(String endWorkingHour) {
		this.endWorkingHour = endWorkingHour;
	}

	public boolean isLive() {
		return live;
	}

	public void setLive(boolean live) {
		this.live = live;
	}

	public String getPlaceName() {
		return placeName;
	}

	public void setPlaceName(String placeName) {
		this.placeName = placeName;
	}
}
