package com.ilogic.microservices.auth.model;

public enum BoxGoodsStatus {
	NOTHING(0),
	SOMETHING(1),
	RESERVED(2),
	UNKNOWN(9);
	
	private int value;
	private BoxGoodsStatus(int value) {
		this.value = value;
	}
	public int getValue() {
		return value;
	}
	
}
