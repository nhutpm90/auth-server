package com.ilogic.microservices.auth.service.payment;

import com.ilogic.microservices.auth.model.order.OrderBooking;
import com.ilogic.microservices.auth.model.payment.PaymentType;

public interface IPaymentService {
	void executePayment(OrderBooking ord, 
		boolean collectFee, boolean collectCod, PaymentType paymentType);
}
