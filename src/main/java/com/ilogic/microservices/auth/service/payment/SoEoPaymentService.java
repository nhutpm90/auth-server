package com.ilogic.microservices.auth.service.payment;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.ilogic.microservices.auth.model.order.MileInfo;
import com.ilogic.microservices.auth.model.order.OrderBooking;
import com.ilogic.microservices.auth.model.payment.PaymentType;
import com.ilogic.microservices.auth.model.pricing.MileType;

@Service
public class SoEoPaymentService implements IPaymentService{
	// The logger
	private static Logger logger = LoggerFactory.getLogger(SoEoPaymentService.class);	
	
	@Autowired
	private CashSoEoExecutionService cashExeService;
	@Autowired
	private PaymentGatewaySoEoExecutionService pgExeService;
	@Autowired
	private CommonPaymentService commonService;
	
	@Transactional
	@Override
	public void executePayment(OrderBooking ord, 
			boolean collectFee, boolean collectCod, PaymentType paymentType) {
		ISoEoExecutionService exeService = this.getExeService(ord.getPaymentType());
		if (exeService == null) {
			logger.warn("Not support account statement of {} - {}",
					ord.getOrderType(), ord.getPaymentType());
			return;
		}
		MileInfo mi = ord.getCurrentMileInfo();
		if (mi == null) {
			logger.warn("Order {} - current mile is NULL", ord.getOrderCode());
			return;
		}
		switch (ord.getOrderStatus()) {	
			case SO_SUBMITTED:
			case EO_SUBMITTED:
				exeService.submitted(ord, mi);
				break;
			case SO_WITH_PICKUP:
			case EO_WITH_PICKUP:
				commonService.paidBySender(ord, collectFee);
				exeService.withPickup(ord, mi);
				break;
			case SO_AT_HUB:
			case EO_AT_HUB:
				if (MileType.FIRST_MILE.equals(mi.getMileType())){
					commonService.paidBySender(ord, collectFee);
				}
				exeService.atHub(ord, mi);
				break;
			case SO_WITH_SORTING:
			case EO_WITH_SORTING:
				exeService.atSorting(ord, mi);
				break;
			case SO_WITH_DRIVER:
			case EO_WITH_DRIVER:
				if (MileType.FIRST_MILE.equals(mi.getMileType())){
					commonService.paidBySender(ord, collectFee);
				}
				exeService.withDriver(ord, mi);
				break;
			case SO_AT_HUB_WAITING_FOR_COLLECT:
			case EO_AT_HUB_WAITING_FOR_COLLECT:
				exeService.atHubForCollection(ord, mi);
				break;
			case SO_DELIVERED:
			case EO_DELIVERED:
				commonService.paidByReceiver(ord, collectFee, collectCod);
				exeService.delivered(ord, mi, paymentType);
				break;
			case SO_DELIVERED_BY_ILOGIC:
			case EO_DELIVERED_BY_ILOGIC:
				commonService.paidByReceiver(ord, collectFee, collectCod);
				exeService.deliveredByiLogic(ord, mi, paymentType);
				break;
			case SO_RETURNED_TO_ILOGIC:
			case SO_RETURNED_TO_HUB:
			case EO_RETURNED_TO_ILOGIC:
			case EO_RETURNED_TO_HUB:
				exeService.returnHubOriLogic(ord, mi);
				break;
			case SO_RETURNED_TO_SENDER:
				exeService.returned(ord, mi, collectFee, paymentType);
				commonService.paidBySender(ord, collectFee);
				break;
			default:
				break;
		}	
		
	}	
	
	private ISoEoExecutionService getExeService(PaymentType pType) {
		ISoEoExecutionService ret = cashExeService;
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
			default: // Wallet					
				break;
		}
		
		return ret;
	}

}
