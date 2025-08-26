package com.ilogic.microservices.auth.service.payment;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import com.ilogic.microservices.auth.model.Account;
import com.ilogic.microservices.auth.model.order.MileInfo;
import com.ilogic.microservices.auth.model.order.OrderBooking;
import com.ilogic.microservices.auth.model.payment.PaymentStatus;
import com.ilogic.microservices.auth.model.payment.PaymentType;
import com.ilogic.microservices.auth.model.pricing.MileType;
import com.ilogic.microservices.auth.service.AccountService;
import com.ilogic.microservices.auth.util.AuthConstant;
import com.ilogic.microservices.auth.util.SecurityUtil;

@Service
public class CashSoEoExecutionService implements ISoEoExecutionService{
	// The logger
	private static Logger logger = LoggerFactory
			.getLogger(CashSoEoExecutionService.class);	
		
	@Autowired
	private AccountService accountService;
	
	@Autowired
	private CommonPaymentService commonService;
	
	private void holdAmount(OrderBooking ord, Account drv, Long holdAmount) {
		if ((drv != null) && (holdAmount > 0) && (!drv.isiLogicDriver())) { //Shared-eco driver
			// Hold amount
			Long totalHold = drv.addHoldAmount(holdAmount);
			accountService.save(drv);
			logger.info("Order {} - Shared-eco driver {} - HOLD amount {} - total fee {} - COD {} - total hold amount {}",
					ord.getOrderCode(), ord.getShipper(), holdAmount, ord.getTotalFee(), ord.getCodAmount(), totalHold);
		}
	}
	
	private void releaseAmount(OrderBooking ord, Account drv, Long holdAmount) {
		if ((drv != null) && (holdAmount > 0) && (!drv.isiLogicDriver())) { //Shared-eco driver
			// Hold amount
			Long totalHold = drv.deductHoldAmount(holdAmount);
			accountService.save(drv);
			logger.info("Order {} - Shared-eco driver {} - HOLD amount {} - total fee {} - COD {} - total hold amount {}",
					ord.getOrderCode(), ord.getShipper(), holdAmount, ord.getTotalFee(), ord.getCodAmount(), totalHold);
		}
	}
	
	private Long getHoldAmount(OrderBooking ord) {
		Long holdAmount = new Long(0);
		boolean deliverToReceiver = 
			(ord.getDeliveryLocation() == null) && StringUtils.isEmpty(ord.getDropOffHubCode());
		if (deliverToReceiver) { // Deliver to Receiver
			holdAmount = ord.getCodAmount();
		}
		// Driver may collect total fee from Sender/Receiver
		if (!ord.getPaidBySender()) {
			holdAmount = holdAmount + ord.getTotalFee();
		}
		return holdAmount;
	}	
	
	private void collectTotalFee(OrderBooking ord, MileInfo mi, Account drv) {
		if (!drv.isiLogicDriver()) {
			drv.deductAmount(ord.getTotalFee());	
			accountService.save(drv);
			logger.info("Order {} via {} - iLogic COLLECTS shared-eco driver {} total fee {}",
					ord.getOrderCode(), PaymentType.WALLET, ord.getShipper(), ord.getTotalFee());
			commonService.collectTotalFee(ord, mi, 
					drv.getUsername(), AuthConstant.DRIVER, PaymentStatus.COMPLETED);
		} else { // iLogic driver
			commonService.collectTotalFee(ord, mi, 
					drv.getUsername(), AuthConstant.DRIVER, PaymentStatus.PENDING);
		}
	}
	private void collectCod(OrderBooking ord, MileInfo mi, Account drv){
		if (!drv.isiLogicDriver()) {
			// Deduct COD amount
			drv.deductAmount(ord.getCodAmount());
			accountService.save(drv);	
			logger.info("Order {} via {} - iLogic collects from Shared-eco driver {} - COD {}",
					ord.getOrderCode(), PaymentType.WALLET, AuthConstant.CODE_ILOGIC_COLLECT_COD,
					ord.getShipper(), ord.getDriverEarning());
			commonService.collectCod(ord, mi, 
					drv.getUsername(), AuthConstant.DRIVER, PaymentStatus.COMPLETED);
		} else {
			commonService.collectCod(ord, mi, 
					drv.getUsername(), AuthConstant.DRIVER, PaymentStatus.PENDING);
		}
	}
	private void driverEarning(OrderBooking ord, MileInfo mi, Account drv) {
		if (!drv.isiLogicDriver()) { // Shared eco driver
			drv.addBalance(mi.getShipperEarning());
			accountService.save(drv);
			logger.info("Order {} via {} - iLogic PAYS shared-eco driver {} with earning {}",
					ord.getOrderCode(), PaymentType.WALLET,
					drv.getUsername(), mi.getShipperEarning());
			commonService.driverEarning(ord, mi, 
					drv.getUsername());
		}
	}
	
	private void driverPayment(OrderBooking ord, MileInfo mi, Account drv, boolean collectedFee){	
		switch (mi.getMileType()) {
			case FIRST_MILE:
				if (collectedFee) {
					this.releaseAmount(ord, drv, ord.getTotalFee());
					this.collectTotalFee(ord, mi, drv);
				}
				this.driverEarning(ord, mi, drv);
				break;
			case LAST_MILE:
				this.releaseAmount(ord, drv, this.getHoldAmount(ord));
				if (collectedFee) {
					this.collectTotalFee(ord, mi, drv);
				}
				this.driverEarning(ord, mi, drv);
				break;
			default:
				break;
		}	
	}
	
	@Override
	public void submitted(OrderBooking ord, MileInfo mi) {
		// Customer will pay CASH when interacts with Driver/Hub staff		
	}
		
	@Override
	public void withPickup(OrderBooking ord, MileInfo mi) {
		Account drv = accountService.findAccountByUsername(mi.getAssignee());
		if (drv == null){
			return;
		}	
		
		// Driver collects total fee from Sender
		boolean collectTotalFee = ord.getPaidBySender() && StringUtils.isEmpty(mi.getPickupHubCode());
		if (collectTotalFee) {
			this.holdAmount(ord, drv, ord.getTotalFee());
			String sender = ord.getPickupInfo().getPhoneNumber();	
			commonService.payTotalFee(ord, mi, sender, mi.getAssignee());
		}
	}	

	@Override
	public void atHub(OrderBooking ord, MileInfo mi) {	
		switch (mi.getMileType()) {
		case FIRST_MILE:
			// Hubber collects total fee from Sender
			boolean collectTotalFee = ord.getPaidBySender() && !StringUtils.isEmpty(mi.getPickupHubCode());
			if (collectTotalFee) {
				String sender = ord.getPickupInfo().getPhoneNumber();	
				String hubber = SecurityUtil.getCurrentUserName();
				commonService.payTotalFee(ord, mi, sender, hubber);
				commonService.collectTotalFee(ord, mi, 
						hubber, AuthConstant.HUBBER, PaymentStatus.PENDING);
			}
			break;
		default:
			break;
		}		
	}
	
	@Override
	public void atSorting(OrderBooking ord, MileInfo mi) {		
		if (MileType.FIRST_MILE.equals(mi.getMileType())) {
			Account drv = accountService.findAccountByUsername(mi.getAssignee());
			if (drv == null){
				return;
			}		
			
			// Driver collect fee
			boolean collectedFee = ord.getPaidBySender() && StringUtils.isEmpty(mi.getPickupHubCode());
			this.driverPayment(ord, mi, drv, collectedFee);
		}
	}

	@Override
	public void withDriver(OrderBooking ord, MileInfo mi) {
		Account drv = accountService.findAccountByUsername(mi.getAssignee());
		if (drv == null){
			return;
		}
		
		switch (mi.getMileType()) {
		case FIRST_MILE:
			this.withPickup(ord, mi);
			break;
		case LAST_MILE:
			Long holdAmount = this.getHoldAmount(ord); 
			this.holdAmount(ord, drv, holdAmount);
			break;
		default:
			break;
		}
	}
	
	@Override
	public void atHubForCollection(OrderBooking ord, MileInfo mi) {
		Account drv = accountService.findAccountByUsername(mi.getAssignee());
		if (drv == null){
			return;
		}
		this.driverEarning(ord, mi, drv);	
	}

	@Override
	public void delivered(OrderBooking ord, MileInfo mi, PaymentType paymentType) {
		paymentType = PaymentType.retrieveDefaultType(paymentType);
		boolean deliverByDriver = 
				(ord.getDeliveryLocation() == null) && StringUtils.isEmpty(ord.getDropOffHubCode());
		boolean deliverByHubber =
				(!StringUtils.isEmpty(ord.getDeliveryHubCode()) || 
					(ord.getDeliveryLocation() == null) && !StringUtils.isEmpty(ord.getDropOffHubCode()));	
		String receiver = ord.getDropOffInfo().getPhoneNumber();
		if (deliverByDriver) {
			Account drv = accountService.findAccountByUsername(ord.getShipper());
			if (drv == null) {
				return;
			}	
			switch (paymentType) {			
			case CASH:
				// Driver collects total fee from Receiver				
				if (ord.getPaidByReceiver()) {
					commonService.payTotalFee(ord, mi, receiver, mi.getAssignee());
				}				
				if (ord.getPaidCodByReceiver()){	
					commonService.driverCollectCod(ord, mi, receiver, mi.getAssignee());
					this.collectCod(ord, mi, drv);
				}
				break;
			case MOMO:
			case VNPAY:
			case CARD:
			case BANK:
			case WALLET:
				if (ord.getPaidByReceiver()) {
					commonService.payiLogicTotalFee(ord, mi, receiver, AuthConstant.ILOGIC_ACCOUNT, paymentType);
				}
				if (ord.getPaidCodByReceiver()){	
					commonService.payiLogicCod(ord, mi, receiver, paymentType);
				}
				break;
			default: //B2B
				break;
			}
			
			this.driverPayment(ord, mi, drv, ord.getPaidByReceiver());
		} else if (deliverByHubber) {
			String hubber = SecurityUtil.getCurrentUserName();
			switch (paymentType) {
				case CASH:
					if (ord.getPaidByReceiver()){
						commonService.payTotalFee(ord, mi, receiver, hubber);
						commonService.collectTotalFee(ord, mi, hubber, AuthConstant.HUBBER, PaymentStatus.PENDING);					
					}	
					if (ord.getPaidCodByReceiver()){	
						commonService.hubberCollectCod(ord, mi, receiver, hubber);
						commonService.collectCod(ord, mi, hubber, AuthConstant.HUBBER, PaymentStatus.PENDING);					
					}		
					break;
				case MOMO:
				case VNPAY:
				case CARD:
				case BANK:
				case WALLET: 
					if (ord.getPaidByReceiver()){
						commonService.payiLogicTotalFee(ord, mi, 
								receiver, AuthConstant.ILOGIC_ACCOUNT, paymentType);					
					}	
					if (ord.getPaidCodByReceiver()){	
						commonService.payiLogicCod(ord, mi, receiver, paymentType);
					}		
					break;
				default: //B2B
					break;
			}	
		} else { // Delivered by bus
			// Do nothing
		}
	}


	@Override
	public void deliveredByiLogic(OrderBooking ord, MileInfo mi, PaymentType paymentType) {
		String staff = SecurityUtil.getCurrentUserName();
		String receiver = ord.getDropOffInfo().getPhoneNumber();
		paymentType = PaymentType.retrieveDefaultType(paymentType);			
		switch (paymentType) {
			case CASH:				
				if (ord.getPaidByReceiver()) {	
					commonService.payiLogicTotalFee(ord, mi, receiver, staff, paymentType);
				}	
				if (ord.getPaidCodByReceiver()) {
					commonService.payiLogicStaffCod(ord, mi, receiver, staff, paymentType);
				}
				break;
			case MOMO:
			case VNPAY:
			case CARD:
			case BANK:
			case WALLET:
				if (ord.getPaidByReceiver()) {	
					commonService.payiLogicTotalFee(ord, mi, receiver, AuthConstant.ILOGIC_ACCOUNT, paymentType);
				}	
				if (ord.getPaidCodByReceiver()) {
					commonService.payiLogicCod(ord, mi, receiver, paymentType);
				}
				break;
			default: //B2B
				break;
		}
	}
		
	@Override
	public void returnHubOriLogic(OrderBooking ord, MileInfo mi){
		// Not pay DCOMM to driver
		Account drv = accountService.findAccountByUsername(ord.getShipper());
		if (drv == null) {
			return;
		}
		// LAST MILE -> Driver doesn't collect fee & COD
		// Release hold amount
		this.releaseAmount(ord, drv, this.getHoldAmount(ord));
	}
	
	@Override
	public void returned(OrderBooking ord, MileInfo mi, boolean collectFee, PaymentType paymentType){
		String staff = SecurityUtil.getCurrentUserName();
		String sender = ord.getPickupInfo().getPhoneNumber();	
		// iLogic returns to Sender
		boolean collectTotalFee = (!ord.getPaidBySender()) && collectFee;
		if (collectTotalFee) {
			paymentType = PaymentType.retrieveDefaultType(paymentType);			
			switch (paymentType) {
				case CASH:	
					commonService.payiLogicTotalFee(ord, mi, sender, staff, paymentType);					
					break;
				case MOMO:
				case VNPAY:
				case CARD:
				case BANK:
				case WALLET:
					commonService.payiLogicTotalFee(ord, mi, sender, AuthConstant.ILOGIC_ACCOUNT, paymentType);
					break;
				default: //B2B
					break;
			}
		}		
	}
}
