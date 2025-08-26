package com.ilogic.microservices.auth.model.selling;

import com.ilogic.microservices.auth.model.route.Location;

public class PickupInfoWrapper {

	private Long boxId;
	
	private Location location;
	private String hubCode;
	private String boxCode;

	public Long getBoxId() {
		return boxId;
	}

	public void setBoxId(Long boxId) {
		this.boxId = boxId;
	}

	public Location getLocation() {
		return location;
	}

	public void setLocation(Location location) {
		this.location = location;
	}

	public String getHubCode() {
		return hubCode;
	}

	public void setHubCode(String hubCode) {
		this.hubCode = hubCode;
	}

	public String getBoxCode() {
		return boxCode;
	}

	public void setBoxCode(String boxCode) {
		this.boxCode = boxCode;
	}

}