package com.ilogic.microservices.auth.service.payment;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.ilogic.microservices.auth.model.order.OrderBooking;
import com.ilogic.microservices.auth.model.payment.PaymentType;

@Service
public class PaymentExecutionService {
	@Autowired
	private FoPaymentService foPaymentService;
	@Autowired
	private SoEoPaymentService soEoPaymentService;

	public void executePayment(OrderBooking ord, 
			boolean collectFee, boolean collectCod, PaymentType paymentType){	
		switch (ord.getOrderType()) {
			case FO:
				foPaymentService.executePayment(ord, collectFee, collectCod, paymentType);
				break;
			case SO:
			case EO:
				soEoPaymentService.executePayment(ord, collectFee, collectCod, paymentType);
				break;
			default:
				break;
	    }
	}
}
