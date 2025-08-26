package com.ilogic.microservices.auth.model;

public enum BoxOpenStatus {
	CLOSE(0),
	OPEN(1),
	UNKNOWN(9);
	
	private int value;
	private BoxOpenStatus(int value) {
		this.value = value;
	}
	public int getValue() {
		return value;
	}
	
}
