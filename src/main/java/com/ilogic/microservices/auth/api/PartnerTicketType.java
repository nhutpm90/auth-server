package com.ilogic.microservices.auth.api;

public enum PartnerTicketType {
	ORDER_ISSUE("OI");

	private String shortenName;

	PartnerTicketType(String shortenName) {
		this.shortenName = shortenName;
	}

	public String shortenName() {
		return shortenName;
	}
}
