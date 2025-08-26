package com.ilogic.microservices.auth.service.payment;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.ilogic.microservices.auth.model.order.OrderBooking;
import com.ilogic.microservices.auth.model.payment.PaymentType;
import com.ilogic.microservices.auth.util.AuthConstant;
import com.ilogic.microservices.auth.util.SecurityUtil;

@Service
public class BbExecutionService{
	@Autowired
	private CommonPaymentService commonService;
		
	public void payBoxFee(OrderBooking booking, PaymentType paymentType,
			Long fee, Long vat) {
		paymentType = PaymentType.retrieveDefaultType(paymentType);
		
		String sender = booking.getPickupInfo().getPhoneNumber();
		String receiver = booking.getDropOffInfo().getPhoneNumber();
		switch (booking.getOrderStatus()) {
			case BOX_BOOKING_SUBMITTED: // Rent box				
				commonService.payiLogicTotalFee(booking, null, sender, 
						AuthConstant.ILOGIC_ACCOUNT, fee, vat, paymentType);
				break;
			case BOX_BOOKING_AT_HUB_FOR_COLLECTION:	// Extend time			
				String customer = SecurityUtil.getCurrentUserName();
				commonService.payiLogicTotalFee(booking, null, customer, 
						AuthConstant.ILOGIC_ACCOUNT, fee, vat, paymentType);
				break;
			case BOX_BOOKING_DELIVERED:	// Overtime charge			
				commonService.payiLogicTotalFee(booking, null, receiver, 
						AuthConstant.ILOGIC_ACCOUNT, fee, vat, paymentType);
				break;
			case BOX_BOOKING_DELIVERED_BY_ILOGIC: // Overtime charge			
				String staff = SecurityUtil.getCurrentUserName();			
				if (PaymentType.CASH.equals(paymentType)) {
					commonService.payiLogicTotalFee(booking, null, receiver, 
							staff, fee, vat, PaymentType.CASH);
				} else {
					commonService.payiLogicTotalFee(booking, null, receiver, 
							AuthConstant.ILOGIC_ACCOUNT, fee, vat, paymentType);
				}
				break;
			default:
				break;
		}
		
	}

}
