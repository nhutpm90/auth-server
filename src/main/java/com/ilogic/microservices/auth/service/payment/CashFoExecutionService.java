package com.ilogic.microservices.auth.service.payment;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import com.ilogic.microservices.auth.model.Account;
import com.ilogic.microservices.auth.model.order.OrderBooking;
import com.ilogic.microservices.auth.model.payment.PaymentStatus;
import com.ilogic.microservices.auth.model.payment.PaymentType;
import com.ilogic.microservices.auth.service.AccountService;
import com.ilogic.microservices.auth.util.AuthConstant;
import com.ilogic.microservices.auth.util.SecurityUtil;

@Service
public class CashFoExecutionService implements IFoExecutionService{
	// The logger
	private static Logger logger = LoggerFactory
			.getLogger(CashFoExecutionService.class);	
		
	@Autowired
	private AccountService accountService;
	
	@Autowired
	private CommonPaymentService commonService;
	
	private void collectCod(OrderBooking ord, Account drv){
		if (!drv.isiLogicDriver()) {
			// Deduct COD amount
			drv.deductAmount(ord.getCodAmount());
			accountService.save(drv);	
			logger.info("Order {} via {} - iLogic collects from Shared-eco driver {} - COD {}",
					ord.getOrderCode(), PaymentType.WALLET, AuthConstant.CODE_ILOGIC_COLLECT_COD,
					ord.getShipper(), ord.getDriverEarning());
			commonService.collectCod(ord, null, 
					ord.getShipper(), AuthConstant.DRIVER, PaymentStatus.COMPLETED);
		} else {
			commonService.collectCod(ord, null, 
					ord.getShipper(), AuthConstant.DRIVER, PaymentStatus.PENDING);
		}
	}
	
	private void collectTotalFee(OrderBooking ord, Account drv) {
		if (!drv.isiLogicDriver()) {
			drv.deductAmount(ord.getTotalFee());	
			accountService.save(drv);
			logger.info("Order {} via {} - iLogic COLLECTS shared-eco driver {} total fee {}",
					ord.getOrderCode(), PaymentType.WALLET, ord.getShipper(), ord.getTotalFee());
			commonService.collectTotalFee(ord, null, 
					drv.getUsername(), AuthConstant.DRIVER, PaymentStatus.COMPLETED);
		}
	}
	
	private void driverEarning(OrderBooking ord, Account drv) {
		drv.addBalance(ord.getDriverEarning());
		accountService.save(drv);
		logger.info("Order {} via {} - iLogic PAYS shared-eco driver {} with earning {}",
				ord.getOrderCode(), PaymentType.WALLET,
				ord.getShipper(), ord.getDriverEarning());
		commonService.driverEarning(ord, null, 
				ord.getShipper());
	}
	
	private Long getHoldAmount(OrderBooking ord) {
		Long holdAmount = new Long(0);
		if (StringUtils.isEmpty(ord.getDropOffHubCode())) { // Deliver to Receiver
			holdAmount = ord.getCodAmount();
		}
		// Driver may collect total fee from Sender/Receiver
		if (StringUtils.isEmpty(ord.getPickupHubCode())
				|| StringUtils.isEmpty(ord.getDropOffHubCode())){
			holdAmount = holdAmount + ord.getTotalFee();
		}
		return holdAmount;
	}	
	
	private void holdAmount(OrderBooking ord, Account drv) {
		if ((drv != null) && (!drv.isiLogicDriver())) { //Shared-eco driver
			// Hold amount
			Long holdAmount = this.getHoldAmount(ord);
			if (holdAmount == 0) {
				return;
			}
			Long totalHold = drv.addHoldAmount(holdAmount);
			accountService.save(drv);
			logger.info("Order {} - Shared-eco driver {} - HOLD amount {} - total fee {} - COD {} - total hold amount {}",
					ord.getOrderCode(), ord.getShipper(), holdAmount, ord.getTotalFee(), ord.getCodAmount(), totalHold);
		}
	}
	
	private void releaseAmount(OrderBooking ord, Account drv) {
		if ((drv != null) && (!drv.isiLogicDriver())) { //Shared-eco driver
			// Release hold amount
			Long holdAmount = this.getHoldAmount(ord);
			if (holdAmount == 0) {
				return;
			}
			Long totalHold = drv.deductHoldAmount(holdAmount);
			accountService.save(drv);
			logger.info("Order {} - Shared-eco driver {} - RELEASE amount {} - COD {} - total hold amount {}",
					ord.getOrderCode(), ord.getShipper(), holdAmount, ord.getCodAmount(), totalHold);
		}
	}

	@Override
	public void submitted(OrderBooking ord) {
		// Customer will pay CASH when interacts with Driver/Hub staff		
	}
	
	@Override
	public void atHub(OrderBooking ord) {
		if (ord.getPaidBySender()){ // Customer paid CASH to Hub staff
			String sender = ord.getPickupInfo().getPhoneNumber();
			String hubber = SecurityUtil.getCurrentUserName();
			commonService.payTotalFee(ord, null, 
					sender, hubber);
			commonService.collectTotalFee(ord, null, 
					hubber, AuthConstant.HUBBER, PaymentStatus.PENDING);
		}
	}

	@Override
	public void withRider(OrderBooking ord) {		
		Account drv = accountService.findAccountByUsername(ord.getShipper());		
		this.holdAmount(ord, drv);			
		// Driver collects total fee from Sender
		if (ord.getPaidBySender() && StringUtils.isEmpty(ord.getPickupHubCode())){			
			String sender = ord.getPickupInfo().getPhoneNumber();	
			commonService.payTotalFee(ord, null, 
					sender, ord.getShipper());
		}		
	}
	
	@Override
	public void atHubForCollection(OrderBooking ord) {
		Account drv = accountService.findAccountByUsername(ord.getShipper());
		if (drv == null) {
			return;
		}		
			
		boolean paidTotalFee = ord.getPaidBySender() && StringUtils.isEmpty(ord.getPickupHubCode());
		if (!drv.isiLogicDriver()) { // Shared-eco driver
			// Release hold amount
			this.releaseAmount(ord, drv);	
			// Driver collects total fee from Sender
            if (paidTotalFee) {
				this.collectTotalFee(ord, drv);
			} 	
			// Driver-earning
			this.driverEarning(ord, drv);
		} else if (paidTotalFee) { // iLogic driver
			commonService.collectTotalFee(ord, null, 
					ord.getShipper(), AuthConstant.DRIVER, PaymentStatus.PENDING);
		}
	}

	@Override
	public void delivered(OrderBooking ord, PaymentType paymentType) {
		paymentType = PaymentType.retrieveDefaultType(paymentType);		
		String receiver = ord.getDropOffInfo().getPhoneNumber();
		if (StringUtils.isEmpty(ord.getDropOffHubCode())) { // Delivered by Driver	
			Account drv = accountService.findAccountByUsername(ord.getShipper());
			if (drv == null) {
				return;
			}		

			switch (paymentType) {
				case CASH:
					// Driver collects total fee from Receiver
					if (ord.getPaidByReceiver()) {
						commonService.payTotalFee(ord, null, 
								receiver, ord.getShipper());
					}
					if (ord.getPaidCodByReceiver()){	
						commonService.driverCollectCod(ord, null, 
								receiver, ord.getShipper());
						this.collectCod(ord, drv);
					}
					break;
				case MOMO:
				case VNPAY:
				case CARD:
				case BANK:
				case WALLET:
					if (ord.getPaidByReceiver()) {
						commonService.payiLogicTotalFee(ord, null, 
								receiver, AuthConstant.ILOGIC_ACCOUNT, paymentType);
					}
					if (ord.getPaidCodByReceiver()){	
						commonService.payiLogicCod(ord, null, 
								receiver, paymentType);
					}
					break;
				default: //B2B
					break;
			}	
			
			boolean collectedTotalFee = (ord.getPaidByReceiver() && PaymentType.CASH.equals(paymentType)) 
					|| (ord.getPaidBySender() && StringUtils.isEmpty(ord.getPickupHubCode()));
			if (!drv.isiLogicDriver()) { // Shared-eco driver
				// Release hold amount
				this.releaseAmount(ord, drv);				
				// Collected total fee from Sender/Receiver via CASH
				if (collectedTotalFee) { // iLogic collects total fee from shared-eco driver
					this.collectTotalFee(ord, drv);
				}
				// Driver-earning
				this.driverEarning(ord, drv);
			} else if (collectedTotalFee) { // iLogic driver
				commonService.collectTotalFee(ord, null, ord.getShipper(), AuthConstant.DRIVER, PaymentStatus.PENDING);
			}
		} else { // Delivered by hubber or Delivered at Locker
			String hubber = SecurityUtil.getCurrentUserName();
			switch (paymentType) {
				case CASH:
					if (ord.getPaidByReceiver()){
						commonService.payTotalFee(ord, null, 
								receiver, hubber);
						commonService.collectTotalFee(ord, null, 
								hubber, AuthConstant.HUBBER, PaymentStatus.PENDING);					
					}	
					if (ord.getPaidCodByReceiver()){	
						commonService.hubberCollectCod(ord, null, 
								receiver, hubber);
						commonService.collectCod(ord, null, 
								hubber, AuthConstant.HUBBER, PaymentStatus.PENDING);					
					}		
					break;
				case MOMO:
				case VNPAY:
				case CARD:
				case BANK:
				case WALLET: 
					if (ord.getPaidByReceiver()){
						commonService.payiLogicTotalFee(ord, null, 
								receiver, AuthConstant.ILOGIC_ACCOUNT, paymentType);					
					}	
					if (ord.getPaidCodByReceiver()){	
						commonService.payiLogicCod(ord, null, 
								receiver, paymentType);
					}		
					break;
				default: //B2B
					break;
			}	
		}		
		
		if (ord.getPaidCodByReceiver()){	
			// iLogic will pay COD to maker
			commonService.iLogicPayCod(ord, null, 
					ord.getCreatedBy(), PaymentType.WALLET, PaymentStatus.PENDING);
		}
	}
	
	@Override
	public void returnHubOriLogic(OrderBooking ord) {
		// Not pay DCOMM to driver
		Account drv = accountService.findAccountByUsername(ord.getShipper());
		if (drv == null) {
			return;
		}
		boolean collectedTotalFee = ord.getPaidBySender() &&  StringUtils.isEmpty(ord.getPickupHubCode());
		if (collectedTotalFee) {
			if (!drv.isiLogicDriver()) { 
				this.collectTotalFee(ord, drv);
			} else { // iLogic driver
				commonService.collectTotalFee(ord, null, 
						ord.getShipper(), AuthConstant.DRIVER, PaymentStatus.PENDING);
			}
		}
	}
	
	@Override
	public void deliveredByiLogic(OrderBooking ord, PaymentType paymentType) {
		String staff = SecurityUtil.getCurrentUserName();
		String receiver = ord.getDropOffInfo().getPhoneNumber();
		paymentType = PaymentType.retrieveDefaultType(paymentType);
			
		switch (paymentType) {
			case CASH:				
				if (ord.getPaidByReceiver()) {	
					commonService.payiLogicTotalFee(ord, null, 
							receiver, staff, paymentType);
				}	
				if (ord.getPaidCodByReceiver()) {
					commonService.payiLogicStaffCod(ord, null, 
							receiver, staff, paymentType);
				}
				break;
			case MOMO:
			case VNPAY:
			case CARD:
			case BANK:
			case WALLET:
				if (ord.getPaidByReceiver()) {	
					commonService.payiLogicTotalFee(ord, null, 
							receiver, AuthConstant.ILOGIC_ACCOUNT, paymentType);
				}	
				if (ord.getPaidCodByReceiver()) {
					commonService.payiLogicCod(ord, null, 
							receiver, paymentType);
				}
				break;
			default: //B2B
				break;
		}
		
		if (ord.getPaidCodByReceiver()){	
			// iLogic will pay COD to maker
			commonService.iLogicPayCod(ord, null, 
					ord.getCreatedBy(), PaymentType.WALLET, PaymentStatus.PENDING);
		}
	}

	@Override
	public void returned(OrderBooking ord, boolean collectFee) {	
		String sender = ord.getPickupInfo().getPhoneNumber();		
		if (StringUtils.isEmpty(ord.getDropOffHubCode())) { // Returned by driver
			// Driver account
			Account drv = accountService.findAccountByUsername(ord.getShipper());
			if (drv == null) {
				return;
			}
			// Driver collects total fee from Sender
			boolean collectTotalFee = (!ord.getPaidBySender()) && collectFee;
			if (collectTotalFee) {
				commonService.payTotalFee(ord, null, 
						sender, ord.getShipper());
			}
		
			if (!drv.isiLogicDriver()) { // Shared-eco driver
				// Release hold amount
				this.releaseAmount(ord, drv);				
				// Collected total fee from Sender/Receiver via CASH
				if (collectTotalFee) { // iLogic collects total fee from shared-eco driver
					this.collectTotalFee(ord, drv);
					// Driver-earning
					this.driverEarning(ord, drv);
				}				
				// Returning fee
				commonService.driverReturnedFee(ord, null, 
						ord.getShipper());
			} else if (collectTotalFee) { // iLogic driver
				commonService.collectTotalFee(ord, null, 
						ord.getShipper(), AuthConstant.DRIVER, PaymentStatus.PENDING);
			}
		}
	}
}
