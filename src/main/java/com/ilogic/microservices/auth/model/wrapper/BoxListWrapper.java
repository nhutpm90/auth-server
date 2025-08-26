package com.ilogic.microservices.auth.model.wrapper;

import java.util.List;

public class BoxListWrapper {
	private String hubCode;	
	private String driverBoard;
	private List<BoxInfoWrapper> boxes;

	public String getHubCode() {
		return hubCode;
	}

	public void setHubCode(String hubCode) {
		this.hubCode = hubCode;
	}

	public String getDriverBoard() {
		return driverBoard;
	}

	public void setDriverBoard(String driverBoard) {
		this.driverBoard = driverBoard;
	}

	public List<BoxInfoWrapper> getBoxes() {
		return boxes;
	}

	public void setBoxes(List<BoxInfoWrapper> boxes) {
		this.boxes = boxes;
	}
	
}
