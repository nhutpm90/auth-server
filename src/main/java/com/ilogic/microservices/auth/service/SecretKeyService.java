package com.ilogic.microservices.auth.service;

import java.util.Arrays;
import java.util.List;

import org.apache.commons.lang.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.ilogic.microservices.auth.model.order.OrderBooking;
import com.ilogic.microservices.auth.model.report.PaymentDetailReport;
import com.ilogic.microservices.auth.model.secure.SecretKey;
import com.ilogic.microservices.auth.model.wrapper.CodWrapper;
import com.ilogic.microservices.auth.model.wrapper.PublicKeyWrapper;
import com.ilogic.microservices.auth.repo.order.OrderBookingRepo;
import com.ilogic.microservices.auth.repo.secure.SecretKeyRepo;
import com.ilogic.microservices.auth.util.RestUtil;
import com.ilogic.microservices.model.order.OrderStatus;

@Service
public class SecretKeyService {
	// The logger
	private static Logger logger = LoggerFactory
			.getLogger(SecretKeyService.class);
	
	@Autowired
	private SecretKeyRepo secretKeyRepo;	

	private List<OrderStatus> closedStatuses;
	
	@Autowired
	private OrderBookingRepo orderBookingRepo;
	
	@Autowired
	private RestUtil restUtil;
	
	public SecretKeyService(){
		this.closedStatuses = Arrays.asList(OrderStatus.FO_CANCELLED, OrderStatus.SO_CANCELLED, OrderStatus.EO_CANCELLED, 
				OrderStatus.FO_REJECTED_BY_SYSTEM, OrderStatus.SO_REJECTED_BY_SYSTEM, OrderStatus.EO_REJECTED_BY_SYSTEM, 
				OrderStatus.FO_DELIVERED, OrderStatus.FO_DELIVERED_BY_ILOGIC, 
				OrderStatus.SO_DELIVERED, OrderStatus.SO_DELIVERED_BY_ILOGIC, 
				OrderStatus.EO_DELIVERED, OrderStatus.EO_DELIVERED_BY_ILOGIC,
				OrderStatus.FO_RETURNED_TO_SENDER, OrderStatus.SO_RETURNED_TO_SENDER, OrderStatus.EO_RETURNED_TO_SENDER,
				OrderStatus.FO_LOST_CONFIRMED, OrderStatus.SO_LOST_CONFIRMED, OrderStatus.EO_LOST_CONFIRMED,
				OrderStatus.FO_DISPOSED, OrderStatus.SO_DISPOSED, OrderStatus.EO_DISPOSED,
				OrderStatus.BOX_BOOKING_DELIVERED, OrderStatus.BOX_BOOKING_DELIVERED_BY_ILOGIC, 
				OrderStatus.BOX_BOOKING_DISPOSED, OrderStatus.BOX_BOOKING_LOST_CONFIRMED);
	}
	
	public SecretKey findBySecretKey(String secretKey){
		return secretKeyRepo.findBySecretKey(secretKey);
	}
	
	public SecretKey findByOrderCode(String orderCode) {
		return secretKeyRepo.findByOrderCode(orderCode);
	}
	
	public String getSecretKey(String orderCode){
		SecretKey sk = secretKeyRepo.findByOrderCode(orderCode);
		return sk != null ? sk.getSecretKey() : "";
	}
	
	public void cleanupSecretKey(OrderBooking ord) {
		if (this.closedStatuses.contains(ord.getOrderStatus())) {
			// Clean up secret key
			secretKeyRepo.removeSecretKeyByOrderCode(ord.getOrderCode());
			logger.info("Cleaned upSecretKey {} ", ord.getOrderCode());
		}
	}
	
	public String getPublicKey(String orderCode) {
		SecretKey sk = secretKeyRepo.findByOrderCode(orderCode);
		return sk != null ? sk.getPublicKey() : "";
	}
	
	public PublicKeyWrapper getPublicKeyDetail(String orderCode) {
		logger.info("getPublicKeyDetail:: orderCode {}", orderCode);
		
		PublicKeyWrapper pkWrapper = new PublicKeyWrapper();
		pkWrapper.setOrderCode(orderCode);
		
		CodWrapper codWrapper = new CodWrapper(false, 0L);
		pkWrapper.setCod(codWrapper);
		
		OrderBooking orderBooking = this.orderBookingRepo.findByOrderCode(orderCode);
		SecretKey sk = secretKeyRepo.findByOrderCode(orderCode);
		
		if(orderBooking != null && sk != null) {
			boolean paid = false;
			String publicKey = null;
			Long codAmount = orderBooking.getCodAmount();
			if(codAmount != null && codAmount > 0) {
				// check payment
				List<Long> transactionList = orderBooking.getTransactionList();
				
				PaymentDetailReport paymentDetail = this.restUtil.getPaymentType(transactionList);
				if(paymentDetail != null && paymentDetail.getCodAmount() != null) {
					if(codAmount.longValue() == paymentDetail.getCodAmount().longValue()) {
						publicKey = sk.getPublicKey();
						paid = true;
					}
				}
			} else {
				// no cod
				publicKey = sk.getPublicKey();
				paid = true;
			}
			pkWrapper.setPublicKey(publicKey);
			
			codWrapper.setPaid(paid);
			codWrapper.setCodAmount(codAmount);
		} else {
			logger.warn("getPublicKeyDetail:: not found publicKey:: orderCode {}", orderCode);
			pkWrapper = null;
		}
		return pkWrapper;
	}
	
	public SecretKey setPublicKey(String orderCode, String publicKey){
		logger.info("Order code {} - Public key {}", orderCode, publicKey);
		if (StringUtils.isEmpty(publicKey)) {
			logger.warn("Invalid public key {} of order {}",
					publicKey, orderCode);
			return null;
		}
		SecretKey sk = secretKeyRepo.findByOrderCode(orderCode);
		if (sk == null) {
			logger.warn("Failed to save public key {} of order {}",
					publicKey, orderCode);
			return null;
		}
		sk.setPublicKey(publicKey);
		return secretKeyRepo.save(sk);
	}
}
