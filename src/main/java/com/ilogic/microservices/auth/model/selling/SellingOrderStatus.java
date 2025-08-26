package com.ilogic.microservices.auth.model.selling;

public enum SellingOrderStatus {	
	SUBMITTED,
	WAITING_FOR_PAYMENT,
	WAITING_FOR_DROP_OFF,
	WAITING_FOR_COLLECTION,
	COMPLETED,
	CANCELED
}
