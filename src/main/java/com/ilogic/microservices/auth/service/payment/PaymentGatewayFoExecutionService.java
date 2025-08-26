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
public class PaymentGatewayFoExecutionService implements IFoExecutionService{
	// The logger
	private static Logger logger = LoggerFactory
			.getLogger(PaymentGatewayFoExecutionService.class);	
	
	@Autowired
	private AccountService accountService;
	
	@Autowired
	private CommonPaymentService commonService;
		
	private void holdAmount(OrderBooking ord, Account drv) {
		if (StringUtils.isEmpty(ord.getDropOffHubCode()) 
				&& (drv != null) && (!drv.isiLogicDriver())) { //Shared-eco driver
			// Hold amount
			Long holdAmount = ord.getCodAmount();
			Long dHoldWallet = drv.addHoldAmount(holdAmount);
			accountService.save(drv);
			logger.info("Order {} - Shared-eco driver {} - HOLD amount {} - COD {} - total hold amount {}",
					ord.getOrderCode(), ord.getShipper(), holdAmount, ord.getCodAmount(), dHoldWallet);	
		}
	}
	
	private void releaseAmount(OrderBooking ord, Account drv) {
		if (StringUtils.isEmpty(ord.getDropOffHubCode()) && 
				(drv != null) && (!drv.isiLogicDriver())) { //Shared-eco driver
			// Release hold amount
			Long holdAmount = ord.getCodAmount();
			Long dHoldWallet = drv.deductHoldAmount(holdAmount);
			accountService.save(drv);
			logger.info("Order {} - Shared-eco driver {} - RELEASE amount {} - COD {} - total hold amount {}",
					ord.getOrderCode(), ord.getShipper(), holdAmount, ord.getCodAmount(), dHoldWallet);
		}
	}

	@Override
	public void submitted(OrderBooking ord) {
		// Maker paid total fee to iLogic
		commonService.payiLogicTotalFee(ord, null, 
				ord.getCreatedBy(), AuthConstant.ILOGIC_ACCOUNT, ord.getPaymentType());
	}	

	@Override
	public void atHub(OrderBooking ord) {
		// Customer already paid total fee when submitted order		
	}

	@Override
	public void withRider(OrderBooking ord) {
		// Customer already paid when submitted order
		// Hold COD amount if Driver delivers to Receiver
		Account drv = accountService.findAccountByUsername(ord.getShipper());
		this.holdAmount(ord, drv);
	}	
	
	@Override
	public void atHubForCollection(OrderBooking ord) {
		// Driver delivered to SP/Box for collection
		// Pay the driver earning
		Account drv = accountService.findAccountByUsername(ord.getShipper());
		this.deliveredByDriver(ord, drv, true);		
	}

	@Override
	public void delivered(OrderBooking ord, PaymentType paymentType) {		
		Account drv = accountService.findAccountByUsername(ord.getShipper());
		if (ord.getPaidCodByReceiver()){
			String receiver = ord.getDropOffInfo().getPhoneNumber();
			paymentType = PaymentType.retrieveDefaultType(paymentType);
			switch (paymentType) {
				case CASH:
					// Driver collects COD from Receiver
					if (StringUtils.isEmpty(ord.getDropOffHubCode())) {	
						commonService.driverCollectCod(ord, null, receiver, ord.getShipper());
						// iLogic collects COD from shared-eco driver
						if (!drv.isiLogicDriver()) { //Shared-eco driver
							// Deduct COD amount
							drv.deductAmount(ord.getCodAmount());
							accountService.save(drv);	
							logger.info("Order {} via {} - iLogic COLLECTs from Shared-eco driver {} - COD {}",
									ord.getOrderCode(), PaymentType.WALLET, AuthConstant.CODE_ILOGIC_COLLECT_COD,
									ord.getShipper(), ord.getDriverEarning());
							commonService.collectCod(ord, null, ord.getShipper(), AuthConstant.DRIVER, PaymentStatus.COMPLETED);
						} else { // iLogic will collect COD from iLogic driver later
							commonService.collectCod(ord, null, ord.getShipper(), AuthConstant.DRIVER, PaymentStatus.PENDING);
						}						
					} else { // Hubber collects COD from Receiver 
						String hubber = SecurityUtil.getCurrentUserName();
						commonService.hubberCollectCod(ord, null, receiver, hubber);
						// iLogic will collect COD from Hubber later
						commonService.collectCod(ord, null, hubber, AuthConstant.HUBBER, PaymentStatus.PENDING);
					}
					break;
				case CARD: 
				case BANK: 
				case MOMO: 
				case VNPAY:
				case WALLET:
					// iLogic collects COD from Receiver	
					commonService.payiLogicCod(ord, null, receiver, paymentType);
					break;
				default:
					break;
			}			

			// iLogic will pay COD to maker
			commonService.iLogicPayCod(ord, null, ord.getCreatedBy(), PaymentType.WALLET, PaymentStatus.PENDING);
		}		
		// Driver delivered to Receiver
		this.deliveredByDriver(ord, drv, true);
	}
	
	private void deliveredByDriver(OrderBooking ord, Account drv, boolean driverEarning) {
		if (drv == null) {
			return;
		}		
		// Release hold amount 
		this.releaseAmount(ord, drv);
		
		// Driver earning to balance
		if (!drv.isiLogicDriver() && (driverEarning)) {
			Long balance = drv.addBalance(ord.getDriverEarning());
			accountService.save(drv);	
			logger.info("Order {} via {} - iLogic PAYs shared-eco driver {} - driver earning {} - balance {}",
					ord.getOrderCode(), PaymentType.WALLET, AuthConstant.CODE_DRIVER_COMMISSION,
					ord.getShipper(), ord.getDriverEarning(), balance);
			commonService.driverEarning(ord, null, ord.getShipper());	
		}		
	}
	
	@Override
	public void returnHubOriLogic(OrderBooking ord) {
		// Driver delivered to Hub or iLogic for return
		// Not pay the driver earning
		Account drv = accountService.findAccountByUsername(ord.getShipper());
		this.deliveredByDriver(ord, drv, false);
		// Returning fee
		if ((drv != null) && !drv.isiLogicDriver()) { // Shared-eco driver
			commonService.driverReturnedFee(ord, null, ord.getShipper());
		}
	}
	
	@Override
	public void deliveredByiLogic(OrderBooking ord, PaymentType paymentType) {
		String receiver = ord.getDropOffInfo().getPhoneNumber();
		paymentType = PaymentType.retrieveDefaultType(paymentType);	
		if (ord.getPaidCodByReceiver()) {
			switch (paymentType) {
			case CASH:			
				String staff = SecurityUtil.getCurrentUserName();
				commonService.payiLogicStaffCod(ord, null, receiver, staff, paymentType);
				break;
			case MOMO:
			case VNPAY:
			case CARD:
			case BANK:
			case WALLET:
				commonService.payiLogicCod(ord, null, receiver, paymentType);
				break;
			default: //B2B
				break;
			}
			
			// iLogic will pay COD to maker later
			commonService.iLogicPayCod(ord, null, ord.getCreatedBy(), PaymentType.WALLET, PaymentStatus.PENDING);
		}		
	}

	@Override
	public void returned(OrderBooking ord, boolean collectFee) {
		// Driver returned to Sender
		Account drv = accountService.findAccountByUsername(ord.getShipper());
		this.deliveredByDriver(ord, drv, true);			
	}
}
