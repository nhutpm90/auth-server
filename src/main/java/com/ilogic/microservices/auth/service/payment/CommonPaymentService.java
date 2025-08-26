package com.ilogic.microservices.auth.service.payment;

import java.util.ArrayList;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.ilogic.microservices.auth.model.Account;
import com.ilogic.microservices.auth.model.order.MileInfo;
import com.ilogic.microservices.auth.model.order.OrderBooking;
import com.ilogic.microservices.auth.model.payment.PaymentStatus;
import com.ilogic.microservices.auth.model.payment.PaymentTransaction;
import com.ilogic.microservices.auth.model.payment.PaymentType;
import com.ilogic.microservices.auth.repo.order.OrderBookingRepo;
import com.ilogic.microservices.auth.util.AuthConstant;

@Service
public class CommonPaymentService{
	// The logger
	private static Logger logger = LoggerFactory.getLogger(CommonPaymentService.class);	
	
	@Autowired
	private OrderBookingRepo orderBookingRepo;
	
	@Autowired
	private PaymentTransactionService payTransService;	
		
	public void paidBySender(OrderBooking ord, boolean collectFee) {
		if (collectFee) {
			ord.setPaidBySender(true);				
		}
		ord = orderBookingRepo.save(ord);
	}
	
	public void paidByReceiver(OrderBooking ord, boolean collectFee, boolean collectCod){
		if (collectFee) {
			ord.setPaidByReceiver(true);					
		}
		if (collectCod) {
			ord.setPaidCodByReceiver(true);
		}
		ord = orderBookingRepo.save(ord);
	}	
	
	public void payTotalFee(OrderBooking ord, MileInfo mi, 
			String payer, String payee) {
		logger.info("Order{} - {} PAYs {} total fee {} via {}", 
				ord.getOrderCode(), payer, payee, ord.getTotalFee(), PaymentType.CASH);
		List<PaymentTransaction> trans = new ArrayList<PaymentTransaction>();
		trans.add(
			payTransService.saveOrderTransaction(ord, mi, AuthConstant.CODE_CUSTOMER_FEE, 
				payer, AuthConstant.CUSTOMER, payee,
				PaymentType.CASH, PaymentStatus.COMPLETED));
		trans.add(
			payTransService.saveOrderTransaction(ord, mi, AuthConstant.CODE_CUSTOMER_VAT, 
				payer, AuthConstant.CUSTOMER, payee, 
				PaymentType.CASH, PaymentStatus.COMPLETED));
		payTransService.generateTransactionNo(trans, ord.getId());
	}
	
	public void payiLogicTotalFee(OrderBooking ord, MileInfo mi, 
			String payer, String payee, PaymentType paymentType) {
		logger.info("Order{} - {} PAYs {} total fee {} via {}", 
				ord.getOrderCode(), payer, payee, ord.getTotalFee(), paymentType);
		List<PaymentTransaction> trans = new ArrayList<PaymentTransaction>();
		trans.add(
			payTransService.saveOrderTransaction(ord, mi, AuthConstant.CODE_FEE, 
				payer, AuthConstant.CUSTOMER, payee,
				paymentType, PaymentStatus.COMPLETED));
		trans.add(
			payTransService.saveOrderTransaction(ord, mi, AuthConstant.CODE_VAT, 
				payer, AuthConstant.CUSTOMER, payee,
				paymentType, PaymentStatus.COMPLETED));
		payTransService.generateTransactionNo(trans, ord.getId());
	}
	
	public void payiLogicTotalFee(OrderBooking ord, MileInfo mi, 
			String payer, String payee, Long fee, Long vat, PaymentType paymentType) {
		logger.info("Order{} - {} PAYs {} fee {} vat {} via {}", 
				ord.getOrderCode(), payer, payee, fee, vat, paymentType);
		List<PaymentTransaction> trans = new ArrayList<PaymentTransaction>();
		trans.add(
			payTransService.saveOrderTransaction(ord, mi, AuthConstant.CODE_FEE, 
				payer, AuthConstant.CUSTOMER, payee,
				fee, paymentType, PaymentStatus.COMPLETED));
		trans.add(
			payTransService.saveOrderTransaction(ord, mi, AuthConstant.CODE_VAT, 
				payer, AuthConstant.CUSTOMER, payee,
				vat, paymentType, PaymentStatus.COMPLETED));
		payTransService.generateTransactionNo(trans, ord.getId());
	}
	
	public void payiLogicCod(OrderBooking ord, MileInfo mi, 
			String payer, PaymentType paymentType){
		logger.info("Order{} - {} PAYs {} COD {} via {}", 
				ord.getOrderCode(), payer, AuthConstant.ILOGIC_ACCOUNT, ord.getCodAmount(), paymentType);
		List<PaymentTransaction> trans = new ArrayList<PaymentTransaction>();
		trans.add(
			payTransService.saveOrderTransaction(ord, mi, AuthConstant.CODE_ILOGIC_COLLECT_ECOD_CUSTOMER, 
				payer, AuthConstant.CUSTOMER, AuthConstant.ILOGIC_ACCOUNT,
				paymentType, PaymentStatus.COMPLETED));
		payTransService.generateTransactionNo(trans, ord.getId());
	}
	
	public void payiLogicStaffCod(OrderBooking ord, MileInfo mi, 
			String payer, String payee, PaymentType paymentType){
		logger.info("Order{} - {} PAYs {} COD {} via {}", 
				ord.getOrderCode(), payer, payee, ord.getCodAmount(), paymentType);
		List<PaymentTransaction> trans = new ArrayList<PaymentTransaction>();
		trans.add(
			payTransService.saveOrderTransaction(ord, mi, AuthConstant.CODE_ILOGIC_COLLECT_CCOD_CUSTOMER, 
				payer, AuthConstant.CUSTOMER, payee,
				paymentType, PaymentStatus.COMPLETED));
		payTransService.generateTransactionNo(trans, ord.getId());
	}
	
	public void collectCod(OrderBooking ord, MileInfo mi, 
			String payer, String payerType, PaymentStatus paymentStatus){
		logger.info("Order{} - iLogic COLLECTs {} {} COD {} via Wallet {}", 
				ord.getOrderCode(), payer, payerType, ord.getCodAmount(), paymentStatus);
		List<PaymentTransaction> trans = new ArrayList<PaymentTransaction>();
		trans.add(
			payTransService.saveOrderTransaction(ord, mi, AuthConstant.CODE_ILOGIC_COLLECT_COD, 
				payer, payerType, AuthConstant.ILOGIC_ACCOUNT,
				PaymentType.WALLET, paymentStatus));
		payTransService.generateTransactionNo(trans, ord.getId());
	}
	
	public void driverCollectCod(OrderBooking ord, MileInfo mi, 
			String payer, String payee){
		logger.info("Order{} - Driver {} COLLECTs {} COD {} via CASH", 
				ord.getOrderCode(), payee, payer, ord.getCodAmount());
		List<PaymentTransaction> trans = new ArrayList<PaymentTransaction>();
		trans.add(
			payTransService.saveOrderTransaction(ord, mi, AuthConstant.CODE_DRIVER_COLLECT_COD, 
				payer, AuthConstant.CUSTOMER, payee,
				PaymentType.CASH, PaymentStatus.COMPLETED));
		payTransService.generateTransactionNo(trans, ord.getId());
	}
	
	public void iLogicPayCod(OrderBooking ord, MileInfo mi, 
			String payee, PaymentType paymentType, PaymentStatus paymentStatus){
		logger.info("Order{} - iLogic REFUNDs {} COD {} via {} {}", 
				ord.getOrderCode(), payee, ord.getCodAmount(), paymentType, paymentStatus);
		List<PaymentTransaction> trans = new ArrayList<PaymentTransaction>();
		trans.add(
			payTransService.saveOrderTransaction(ord, mi, AuthConstant.CODE_WITHDRAW_COD, 
				AuthConstant.ILOGIC_ACCOUNT, AuthConstant.CUSTOMER, payee,
				paymentType, paymentStatus));
		payTransService.generateTransactionNo(trans, ord.getId());
	}
	
	public void hubberCollectCod(OrderBooking ord, MileInfo mi, 
			String payer, String payee) {
		logger.info("Order{} - Hubber {} COLLECTs {} COD {} via CASH", 
				ord.getOrderCode(), payee, payer, ord.getCodAmount());
		List<PaymentTransaction> trans = new ArrayList<PaymentTransaction>();
		trans.add(
				payTransService.saveOrderTransaction(ord, mi, AuthConstant.CODE_HUBBER_COLLECT_COD, 
				payer, AuthConstant.CUSTOMER, payee,
				PaymentType.CASH, PaymentStatus.COMPLETED));
		payTransService.generateTransactionNo(trans, ord.getId());
	}
	
	public void collectTotalFee(OrderBooking ord, MileInfo mi, 
			String payer, String payerType, PaymentStatus paymentStatus) {
		logger.info("Order{} - iLogic COLLECTs {} {} total fee {} via Wallet {}", 
				ord.getOrderCode(), payer, payerType, ord.getTotalFee(), paymentStatus);
		List<PaymentTransaction> trans = new ArrayList<PaymentTransaction>();
		trans.add(
			payTransService.saveOrderTransaction(ord, mi, AuthConstant.CODE_ILOGIC_COLLECT_FEE, 
				payer, payerType, AuthConstant.ILOGIC_ACCOUNT,
				PaymentType.WALLET, paymentStatus));
		trans.add(
			payTransService.saveOrderTransaction(ord, mi, AuthConstant.CODE_ILOGIC_COLLECT_VAT, 
				payer, payerType, AuthConstant.ILOGIC_ACCOUNT,
				PaymentType.WALLET, paymentStatus));
		payTransService.generateTransactionNo(trans, ord.getId());
	}
	
	public void driverEarning(OrderBooking ord, MileInfo mi, String payee) {
		logger.info("Order{} - iLogic PAYs driver {} commission via Wallet", 
				ord.getOrderCode(), payee);
		List<PaymentTransaction> trans = new ArrayList<PaymentTransaction>();
		trans.add(
			payTransService.saveOrderTransaction(ord, mi, AuthConstant.CODE_DRIVER_COMMISSION, 						
				AuthConstant.ILOGIC_ACCOUNT, AuthConstant.DRIVER, payee,
				PaymentType.WALLET, PaymentStatus.COMPLETED));
		payTransService.generateTransactionNo(trans, ord.getId());
	}
	
	public void driverReturnedFee(OrderBooking ord, MileInfo mi, 
			String payee){
		List<PaymentTransaction> trans = new ArrayList<PaymentTransaction>();
		trans.add(
			payTransService.saveOrderTransaction(ord, mi, AuthConstant.CODE_DREFUND, 
				AuthConstant.ILOGIC_ACCOUNT, AuthConstant.DRIVER, payee,
				PaymentType.WALLET, PaymentStatus.PENDING));
		payTransService.generateTransactionNo(trans, ord.getId());
	}
}
