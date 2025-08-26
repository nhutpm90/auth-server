package com.ilogic.microservices.auth.model.payment;

import java.util.Arrays;
import java.util.List;

public enum PaymentStatus {	
	COMPLETED, 	
	HOLD,
	FAILED,
	PENDING,
	VERIFIED,
	CANCELLED;
	
	public static List<PaymentStatus> getAll(){
		return Arrays.asList(PaymentStatus.values());
	}
}