package com.ilogic.microservices.auth.model.order;

import java.util.Arrays;
import java.util.List;

public enum MileStatus {	
	INITIAL, 	
	INPROCESS,
	COMPLETED;
	
	public static List<MileStatus> getAll(){
		return Arrays.asList(MileStatus.values());
	}
}