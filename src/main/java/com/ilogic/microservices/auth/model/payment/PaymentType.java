package com.ilogic.microservices.auth.model.payment;

import java.util.Arrays;
import java.util.List;

public enum PaymentType {	
	CASH, 
	BANK, // Internet banking
	CARD, // Visa/ Master
	MOMO, // MoMo E-wallet
	VNPAY,
	WALLET, // iLogic wallet
	B2B; //Pay later 
	
	public static List<PaymentType> getAll(){
		return Arrays.asList(PaymentType.values());
	}
	
	public static PaymentType retrieveDefaultType(PaymentType paymentType){
		return paymentType == null ? PaymentType.CASH : paymentType;
	}
}