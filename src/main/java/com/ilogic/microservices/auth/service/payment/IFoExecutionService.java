package com.ilogic.microservices.auth.service.payment;

import com.ilogic.microservices.auth.model.order.OrderBooking;
import com.ilogic.microservices.auth.model.payment.PaymentType;

public interface IFoExecutionService {
	void submitted(OrderBooking ord);
	void atHub(OrderBooking ord);
	void withRider(OrderBooking ord);
	void atHubForCollection(OrderBooking ord);
	void delivered(OrderBooking ord, PaymentType paymentType);
	void returnHubOriLogic(OrderBooking ord);
	void deliveredByiLogic(OrderBooking ord, PaymentType paymentType);
	void returned(OrderBooking ord, boolean collectFee);
}
