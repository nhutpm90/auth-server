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
public class PaymentGatewaySoEoExecutionService implements ISoEoExecutionService{
	// The logger
	private static Logger logger = LoggerFactory
			.getLogger(PaymentGatewayFoExecutionService.class);	
	
	@Autowired
	private AccountService accountService;
	
	@Autowired
	private CommonPaymentService commonService;
	
	private void driverPayment(OrderBooking ord, MileInfo mi, Account drv){	
		switch (mi.getMileType()) {
			case LAST_MILE:
				this.releaseCodAmount(ord, drv);
				this.driverEarning(ord, mi, drv);
				break;
			default:
				break;
		}	
	}
	
	private void driverEarning(OrderBooking ord, MileInfo mi, Account drv) {
		if (!drv.isiLogicDriver()) { // Shared eco driver
			drv.addBalance(mi.getShipperEarning());
			accountService.save(drv);
			logger.info("Order {} via {} - iLogic PAYS shared-eco driver {} with earning {}",
					ord.getOrderCode(), PaymentType.WALLET,
					drv.getUsername(), mi.getShipperEarning());
			commonService.driverEarning(ord, mi, drv.getUsername());
		}
	}
	
		
	private void holdCodAmount(OrderBooking ord, Account drv) {
		if ((drv != null) && (!drv.isiLogicDriver())) { //Shared-eco driver
			// Hold amount
			Long holdAmount = ord.getCodAmount();
			Long dHoldWallet = drv.addHoldAmount(holdAmount);
			accountService.save(drv);
			logger.info("Order {} - Shared-eco driver {} - HOLD amount {} - COD {} - total hold amount {}",
					ord.getOrderCode(), ord.getShipper(), holdAmount, ord.getCodAmount(), dHoldWallet);	
		}
	}
	
	private void releaseCodAmount(OrderBooking ord, Account drv) {
		if ((drv != null) && (!drv.isiLogicDriver())) { //Shared-eco driver
			// Release hold amount
			Long holdAmount = ord.getCodAmount();
			Long dHoldWallet = drv.deductHoldAmount(holdAmount);
			accountService.save(drv);
			logger.info("Order {} - Shared-eco driver {} - RELEASE amount {} - COD {} - total hold amount {}",
					ord.getOrderCode(), ord.getShipper(), holdAmount, ord.getCodAmount(), dHoldWallet);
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

	@Override
	public void submitted(OrderBooking ord, MileInfo mi) {
		// Paid total fee
		commonService.payiLogicTotalFee(ord, mi, 
				ord.getCreatedBy(), AuthConstant.ILOGIC_ACCOUNT, ord.getPaymentType());
	}

	@Override
	public void withPickup(OrderBooking ord, MileInfo mi) {
		// Not hold any amount of FIRST MILE driver		
	}

	@Override
	public void atHub(OrderBooking ord, MileInfo mi) {
		// Do nothing
		
	}
	
	@Override
	public void atSorting(OrderBooking ord, MileInfo mi) {	
		if (MileType.FIRST_MILE.equals(mi.getMileType())) {
			Account drv = accountService.findAccountByUsername(mi.getAssignee());
			if (drv == null){
				return;
			}	
			// FIRST MILE driver earning 
            this.driverEarning(ord, mi, drv);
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
			boolean deliverByDriver = 
				(ord.getDeliveryLocation() == null) && StringUtils.isEmpty(ord.getDropOffHubCode());
			if (deliverByDriver) {
				this.holdCodAmount(ord, drv);
			}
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
		// LAST MILE driver earning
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
				if (ord.getPaidCodByReceiver()){	
					commonService.payiLogicCod(ord, mi, receiver, paymentType);
				}
				break;
			default: //B2B
				break;
			}
			
			this.driverPayment(ord, mi, drv);
		} else if (deliverByHubber) {
			String hubber = SecurityUtil.getCurrentUserName();
			switch (paymentType) {
				case CASH:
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
		
		if (ord.getPaidCodByReceiver()){	
			commonService.iLogicPayCod(ord, mi, 
					ord.getCreatedBy(), PaymentType.WALLET, PaymentStatus.PENDING);
		}
	}

	@Override
	public void deliveredByiLogic(OrderBooking ord, MileInfo mi, PaymentType paymentType) {
		if (ord.getPaidCodByReceiver()){	
			String staff = SecurityUtil.getCurrentUserName();
			String receiver = ord.getDropOffInfo().getPhoneNumber();
			paymentType = PaymentType.retrieveDefaultType(paymentType);		
			switch (paymentType) {
				case CASH:				
					commonService.payiLogicStaffCod(ord, mi, 
							receiver, staff, paymentType);
					break;
				case MOMO:
				case VNPAY:
				case CARD:
				case BANK:
				case WALLET:
					commonService.payiLogicCod(ord, mi, 
							receiver, paymentType);
					break;
				default: //B2B
					break;
			}		
			commonService.iLogicPayCod(ord, mi, ord.getCreatedBy(), PaymentType.WALLET, PaymentStatus.PENDING);
		}
	}	
	
	@Override
	public void returnHubOriLogic(OrderBooking ord, MileInfo mi){
		// Not pay DCOMM to driver
		Account drv = accountService.findAccountByUsername(ord.getShipper());
		if (drv == null) {
			return;
		}
		// LAST MILE -> Driver doesn't collect COD
		// Release hold amount
		this.releaseCodAmount(ord, drv);
	}

	@Override
	public void returned(OrderBooking ord, MileInfo mi, boolean collectFee, PaymentType paymentType) {
		// Do nothing		
	}
}
