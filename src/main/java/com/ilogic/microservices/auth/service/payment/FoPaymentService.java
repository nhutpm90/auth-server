package com.ilogic.microservices.auth.service.payment;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.ilogic.microservices.auth.model.order.OrderBooking;
import com.ilogic.microservices.auth.model.payment.PaymentType;

@Service
public class FoPaymentService implements IPaymentService{
	// The logger
	private static Logger logger = LoggerFactory.getLogger(FoPaymentService.class);	

	@Autowired
	private CashFoExecutionService cashExeService;
	@Autowired
	private PaymentGatewayFoExecutionService pgExeService;	
	@Autowired
	private CommonPaymentService commonService;
	
	@Override
	public void executePayment(OrderBooking ord, 
			boolean collectFee, boolean collectCod, PaymentType paymentType) {
		IFoExecutionService exeService = this.getExeService(ord.getPaymentType());
		if (exeService == null) {
			logger.warn("Not support account statement of {} - {}",
					ord.getOrderType(), ord.getPaymentType());
			return;
		}
		switch (ord.getOrderStatus()) {
			case FO_SUBMITTED:
				exeService.submitted(ord);
				break;
			case FO_AT_HUB:
				commonService.paidBySender(ord, collectFee);
				exeService.atHub(ord);
				break;
			case FO_WITH_RIDER:
				commonService.paidBySender(ord, collectFee);
				exeService.withRider(ord);
				break;
			case FO_AT_HUB_FOR_COLLECTION:
				exeService.atHubForCollection(ord);
				break;
			case FO_DELIVERED:
				commonService.paidByReceiver(ord, collectFee, collectCod);
				exeService.delivered(ord, paymentType);
				break;
			case FO_DELIVERED_BY_ILOGIC:
				commonService.paidByReceiver(ord, collectFee, collectCod);
				exeService.deliveredByiLogic(ord, paymentType);
				break;			
			case FO_RETURNED_TO_ILOGIC:
			case FO_AT_HUB_FOR_RETURN:
				exeService.returnHubOriLogic(ord);
				break;
			case FO_RETURNED_TO_SENDER:
				exeService.returned(ord, collectFee);
				commonService.paidBySender(ord, collectFee);
				break;
			default:
				break;
		}	
	}	
	
	private IFoExecutionService getExeService(PaymentType pType) {
		IFoExecutionService ret = cashExeService;
		switch (pType) {
			case CASH:
				ret = cashExeService;
				break;
			case CARD: 
			case BANK: 
			case MOMO: 
			case VNPAY:
			case WALLET:
				ret = pgExeService;
				break;			
			default: // B2B				
				break;
		}		
		return ret;
	}
	

}
