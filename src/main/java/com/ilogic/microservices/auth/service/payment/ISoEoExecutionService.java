package com.ilogic.microservices.auth.service.payment;

import com.ilogic.microservices.auth.model.order.MileInfo;
import com.ilogic.microservices.auth.model.order.OrderBooking;
import com.ilogic.microservices.auth.model.payment.PaymentType;

public interface ISoEoExecutionService {
	void submitted(OrderBooking ord, MileInfo mi);
	void withPickup(OrderBooking ord, MileInfo mi);
	void atHub(OrderBooking ord, MileInfo mi);
	void atSorting(OrderBooking ord, MileInfo mi);
	void withDriver(OrderBooking ord, MileInfo mi);
	void atHubForCollection(OrderBooking ord, MileInfo mi);
	void delivered(OrderBooking ord, MileInfo mi, PaymentType paymentType);
	void deliveredByiLogic(OrderBooking ord, MileInfo mi, PaymentType paymentType);
	void returnHubOriLogic(OrderBooking ord, MileInfo mi);
	void returned(OrderBooking ord, MileInfo mi, boolean collectFee, PaymentType paymentType);
}
