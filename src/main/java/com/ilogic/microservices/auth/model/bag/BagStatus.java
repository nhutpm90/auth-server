package com.ilogic.microservices.auth.model.bag;

import java.util.Arrays;
import java.util.List;

public enum BagStatus {	
	NEW, 	
	PACKED,
	IN_DELIVERY,
	DELIVERED,
	DELIVERY_FAIL,
	RETURNED_TO_ILOGIC,
	LOST,
	LOST_CONFIRMED,
	FOUND;
	
	public static List<BagStatus> getAll(){
		return Arrays.asList(BagStatus.values());
	}
}