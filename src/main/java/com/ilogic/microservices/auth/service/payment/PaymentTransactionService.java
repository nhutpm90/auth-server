package com.ilogic.microservices.auth.service.payment;

import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import javax.persistence.criteria.CriteriaBuilder;
import javax.persistence.criteria.CriteriaQuery;
import javax.persistence.criteria.Join;
import javax.persistence.criteria.Predicate;
import javax.persistence.criteria.Root;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import com.ilogic.microservices.auth.model.Account;
import com.ilogic.microservices.auth.model.order.MileInfo;
import com.ilogic.microservices.auth.model.order.OrderBooking;
import com.ilogic.microservices.auth.model.payment.PaymentCode;
import com.ilogic.microservices.auth.model.payment.PaymentStatus;
import com.ilogic.microservices.auth.model.payment.PaymentTransaction;
import com.ilogic.microservices.auth.model.payment.PaymentType;
import com.ilogic.microservices.auth.model.wrapper.FinanceTransactionWrapper;
import com.ilogic.microservices.auth.repo.AccountRepo;
import com.ilogic.microservices.auth.repo.DriverRepo;
import com.ilogic.microservices.auth.repo.order.OrderBookingRepo;
import com.ilogic.microservices.auth.repo.order.PaymentCodeRepo;
import com.ilogic.microservices.auth.repo.order.PaymentTransactionRepo;
import com.ilogic.microservices.auth.service.AccountService;
import com.ilogic.microservices.auth.service.KeyService;
import com.ilogic.microservices.auth.service.pricing.PricingRuleService;
import com.ilogic.microservices.auth.util.AuthConstant;
import com.ilogic.microservices.auth.util.DateUtil;
import com.ilogic.microservices.auth.util.SecurityUtil;
import com.ilogic.microservices.auth.util.StringUtil;
import com.ilogic.microservices.locale.service.LocaleMessageService;
import com.ilogic.microservices.model.order.OrderStatus;

@Service
public class PaymentTransactionService {
	// The logger
	private static Logger logger = LoggerFactory
			.getLogger(PaymentTransactionService.class);	

	@Autowired
	private PaymentTransactionRepo paymentTransactionRepo;	
	
	@Autowired
	private PricingRuleService pricingRuleService;
	
	@PersistenceContext
	private EntityManager em;	
	
	@Value("${transaction.code.length}")
	protected int codeLength;	
	
	@Autowired
	private OrderBookingRepo orderBookingRepo;	
	
	@Autowired
	private PaymentCodeRepo paymentCodeRepo;	
	
	@Autowired
	private AccountService accountService;
	
	@Autowired
	private AccountRepo accountRepo;
	
	@Autowired
	private DriverRepo driverRepo;
	
	@Autowired
	private KeyService keyService;	
	
	@Autowired
	private LocaleMessageService msgService;
	
	public List<PaymentType> getActivePaymentTypes() {
		List<PaymentType> paymentTypeList = new ArrayList<PaymentType>();		
		paymentTypeList.add(PaymentType.CASH);
		paymentTypeList.add(PaymentType.MOMO);
		paymentTypeList.add(PaymentType.VNPAY);
		return paymentTypeList;
	}
	
	public List<String> getPaymentCodes(){
		List<String> pcList = new ArrayList<String>();		
		pcList.add(AuthConstant.CODE_DRIVER_COLLECT_COD);
		pcList.add(AuthConstant.CODE_ILOGIC_COLLECT_CCOD_CUSTOMER);
		pcList.add(AuthConstant.CODE_ILOGIC_COLLECT_ECOD_CUSTOMER);
		pcList.add(AuthConstant.CODE_CUSTOMER_CANCEL_FEE);
		pcList.add(AuthConstant.CODE_HUBBER_COLLECT_COD);
		pcList.add(AuthConstant.CODE_COMPENSATION);	
		pcList.add(AuthConstant.CODE_COUPON);
		pcList.add(AuthConstant.CODE_DRIVER_COMMISSION);
		pcList.add(AuthConstant.CODE_DEPOSIT);		
		pcList.add(AuthConstant.CODE_ILOGIC_COLLECT_FEE);
		pcList.add(AuthConstant.CODE_ILOGIC_COLLECT_VAT);
		pcList.add(AuthConstant.CODE_BONUS);
		pcList.add(AuthConstant.CODE_DRIVER_PARTNER_FEE);
		pcList.add(AuthConstant.CODE_DRIVER_PARTNER_VAT);
		pcList.add(AuthConstant.CODE_DREFUND);	
		pcList.add(AuthConstant.CODE_ICC_COLLECT_COD);
		pcList.add(AuthConstant.CODE_ICC_COLLECT_FEE);
		pcList.add(AuthConstant.CODE_ICC_COLLECT_VAT);
		pcList.add(AuthConstant.CODE_FEE);	
		pcList.add(AuthConstant.CODE_HUBBER_BONUS);
		pcList.add(AuthConstant.CODE_ILOGIC_COLLECT_COD);
		pcList.add(AuthConstant.CODE_CUSTOMER_FEE);
		pcList.add(AuthConstant.CODE_CUSTOMER_VAT);
		pcList.add(AuthConstant.CODE_ILOGIC_COMMISSION);
		pcList.add(AuthConstant.CODE_DRIVER_REFUND);
		pcList.add(AuthConstant.CODE_DRIVER_CASH_ADVANCED);
		pcList.add(AuthConstant.CODE_PARTNER_FEE);
		pcList.add(AuthConstant.CODE_PARTNER_VAT);
		pcList.add(AuthConstant.CODE_SWEETBOX_FEE);
		pcList.add(AuthConstant.CODE_SP_FEE);
		pcList.add(AuthConstant.CODE_SP_VAT);
		pcList.add(AuthConstant.CODE_SWEETBOX_VAT);
		pcList.add(AuthConstant.CODE_VAT );
		pcList.add(AuthConstant.CODE_WITHDRAW);
		pcList.add(AuthConstant.CODE_WITHDRAW_COD);		
		return pcList;
	}
	public PaymentTransaction saveOrderTransaction(OrderBooking ord, MileInfo mi, String transCode,
			String payer, String payerType, String payee, 
			Long amount, PaymentType paymentType, PaymentStatus pStatus){
		PaymentCode pc = this.findPaymentCode(transCode, payerType.toUpperCase());
		if (pc == null) {
			return null;
		}
		try {
            if (amount == null) {
				switch (transCode) {
					case AuthConstant.CODE_CUSTOMER_FEE:
					case AuthConstant.CODE_FEE:
					case AuthConstant.CODE_ILOGIC_COLLECT_FEE:
						amount = ord.getTotalFee() - ord.getVat();			
						break;
					case AuthConstant.CODE_CUSTOMER_VAT:
					case AuthConstant.CODE_VAT:
					case AuthConstant.CODE_ILOGIC_COLLECT_VAT:
						amount = ord.getVat();					
						break;
					case AuthConstant.CODE_DRIVER_COMMISSION:
						if (mi != null) {
							amount = mi.getShipperEarning();
						} else {
							amount = ord.getDriverEarning();
						}
						break;
					case AuthConstant.CODE_ILOGIC_COMMISSION:
						amount = ord.getiLogicEarning();					
						break;
					case AuthConstant.CODE_ILOGIC_COLLECT_COD:
					case AuthConstant.CODE_DRIVER_COLLECT_COD:
					case AuthConstant.CODE_HUBBER_COLLECT_COD:
					case AuthConstant.CODE_ILOGIC_COLLECT_ECOD_CUSTOMER:
					case AuthConstant.CODE_WITHDRAW_COD:
						amount = ord.getCodAmount();					
						break;
					case AuthConstant.CODE_COUPON:
						amount = ord.getDiscount();
						break;
					case AuthConstant.CODE_DREFUND:
						if (ord.getOrderStatus() == OrderStatus.FO_RETURNED_TO_SENDER){
							amount = pricingRuleService.applySpecialRule(ord.getShippingFee(), 
									AuthConstant.DRIVER_RETURNED_SENDER_EARNING);
						} else if (ord.getOrderStatus() == OrderStatus.FO_AT_HUB_FOR_RETURN){
							amount = pricingRuleService.applySpecialRule(ord.getShippingFee(), 
									AuthConstant.DRIVER_RETURNED_HUB_EARNING);
						} else {
							amount = pricingRuleService.applySpecialRule(ord.getShippingFee(), 
									AuthConstant.DRIVER_RETURNED_ILOGIC_EARNING);
						} 
						break;
					default:
						break;
				}
            }
				
			if (amount != null) {	
				logger.info("Cash flow - order {} via {} - code {} - payer {} - payerType {} - payee {} - paymentType {} - amount {}", 
						ord.getOrderCode(), paymentType, 
						transCode, payer, payerType, payee, paymentType, amount);
				String remark = StringUtil.getRemark(pc, payer, payee, 
						ord.getOrderCode(), amount, "");				
				return this.createPaymentTransaction(
						AuthConstant.ORDER.toUpperCase(), ord.getId(), ord.getOrderCode(),
						payer, payee,
						paymentType, pStatus, pc, 
						amount, remark, SecurityUtil.getCurrentUserName());
			}
		} catch (Exception ex) {
			logger.error("Failed to save order transaction ", ex);
		}
		return null;
	}
	
	public PaymentTransaction saveOrderTransaction(OrderBooking ord, MileInfo mi, String transCode,
			String payer, String payerType, String payee, 
			PaymentType paymentType, PaymentStatus pStatus){
		return this.saveOrderTransaction(ord, mi, transCode, payer, payerType, payee, 
				null, paymentType, pStatus);
	}
	
	public List<PaymentTransaction> payVendor(String partner, 
			Long amountIncludedVat, String orderInfo){
		String driver = SecurityUtil.getCurrentUserName();
		logger.info("payVendor - username {} - partner {} - amount {} - orderInfo {}...", 
				driver, partner, amountIncludedVat, orderInfo);
		if (StringUtils.isEmpty(orderInfo)) {
			return null;
		}
		PaymentCode vatCode = this.findPaymentCode(AuthConstant.CODE_DRIVER_PARTNER_VAT, 
				AuthConstant.DRIVER.toUpperCase());
		PaymentCode feeCode = this.findPaymentCode(AuthConstant.CODE_DRIVER_PARTNER_FEE, 
				AuthConstant.DRIVER.toUpperCase());
		if ((feeCode == null) || (vatCode == null)) {
			return null;
		}	
		// Parent transactions
		Long vatAmount = pricingRuleService.getVatAmount(amountIncludedVat, AuthConstant.VAT);
		Long feeAmount = amountIncludedVat - vatAmount;
		logger.info("Pay vendor - Amount included VAT {} - Fee {} - VAT {}",  
				amountIncludedVat, feeAmount, vatAmount);
		String vatRemark = StringUtil.getRemark(vatCode, 
				driver, partner,
				"", vatAmount, orderInfo);
		String feeRemark = StringUtil.getRemark(feeCode, 
				driver, partner,
				"", feeAmount, orderInfo);
		List<PaymentTransaction> lst = new ArrayList<PaymentTransaction>();
		PaymentTransaction pVat = this.createPaymentTransaction(
				AuthConstant.ORDER.toUpperCase(), null , orderInfo,
				driver, partner,
				PaymentType.CASH, PaymentStatus.COMPLETED, vatCode, 
				vatAmount, vatRemark, driver);
		lst.add(pVat);
		PaymentTransaction pFee = this.createPaymentTransaction(
				AuthConstant.ORDER.toUpperCase(), null , orderInfo,
				driver, partner,
				PaymentType.CASH, PaymentStatus.COMPLETED, feeCode, 
				feeAmount, feeRemark, driver);
		lst.add(pFee);
		this.generateTransactionNo(lst, null);
		// Child transactions
		List<PaymentTransaction> lstChild = this.payVendorForEachOrder(
				driver, partner, orderInfo, 
				pVat.getId(), vatAmount, vatCode, 
				pFee.getId(), feeAmount, feeCode);
		lst.addAll(lstChild);		
		return lst;
	}
	
	private List<PaymentTransaction> payVendorForEachOrder(
			String driver, String partner, String orderInfo, 
			Long pVatId, Long vatAmount, PaymentCode vatCode, 
			Long pFeeId, Long feeAmount, PaymentCode feeCode) {
		List<PaymentTransaction> lst = new ArrayList<PaymentTransaction>();
		String[] orders = orderInfo.split(", ");
		if ((orders != null) && (orders.length > 0)) {			
			Long avgVatAmount = vatAmount / orders.length;
			Long avgFeeAmount = feeAmount / orders.length;			
			for (String orderCode : orders) {
				// Each order
				String avgVatRemark = StringUtil.getRemark(vatCode, 
						driver, partner,
						orderCode, avgVatAmount, orderCode);
				String avgFeeRemark = StringUtil.getRemark(feeCode, 
						driver, partner,
						orderCode, avgFeeAmount, orderCode);
				OrderBooking o = orderBookingRepo.findByOrderCode(orderCode);
				Long id = (o != null) ? o.getId() : null;
				List<PaymentTransaction> subList = new ArrayList<PaymentTransaction>();
				subList.add(this.createPaymentTransaction(
						AuthConstant.ORDER.toUpperCase(), id , orderCode,
						driver, partner,
						PaymentType.CASH, PaymentStatus.COMPLETED, vatCode, 
						avgVatAmount, avgVatRemark, driver,
						pVatId));
				subList.add(this.createPaymentTransaction(
						AuthConstant.ORDER.toUpperCase(), id , orderCode,
						driver, partner,
						PaymentType.CASH, PaymentStatus.COMPLETED, feeCode, 
						avgFeeAmount, avgFeeRemark, driver,
						pFeeId));
				this.generateTransactionNo(subList, o.getId());
				// All orders
				lst.addAll(subList);
			}
		}
		return lst;
	}
	
	public PaymentTransaction createTransaction(
			Date tradeDate,
			String account,
			String accountType,
			Long amount,
			String orderCode,
			String icc,
			PaymentType paymentType,
			String paymentCode){
		String updatedBy = SecurityUtil.getCurrentUserName();
		accountType = accountType.toUpperCase();		
		try {
			String payer = account;
			String payee =  StringUtils.isEmpty(icc) ? AuthConstant.ILOGIC_ACCOUNT : icc;
			switch (paymentCode){
				case AuthConstant.CODE_DRIVER_CASH_ADVANCED: 
					payee = account;
					payer = AuthConstant.ILOGIC_ACCOUNT;
					break;
				default:
					break;			
			}
			//logger.info("createTransaction - updatedBy {} - payer {} - payee {} - amount {} - paymentType {} - paymentCode {}", 
			//		updatedBy, payer, payee, amount, paymentType, paymentCode);
			PaymentCode code = this.findPaymentCode(paymentCode, accountType);
			String remark = StringUtil.getRemark(code, 
					payer, payee,
					orderCode, amount, "");			
			// Linked order
			String linkedType = "";
			Long linkedId = null;
			String linkedCode = "";
			if (!StringUtils.isEmpty(orderCode)) {	
				OrderBooking ord = orderBookingRepo.findByOrderCode(orderCode);
				linkedId = (ord != null) ? ord.getId() : null;
				linkedType = AuthConstant.ORDER.toUpperCase();
				linkedCode = orderCode;
			} 
			if (tradeDate != null) {
				return this.createPaymentTransaction(
						tradeDate,
						linkedType, linkedId , linkedCode,
						payer, payee,
						PaymentType.CASH, PaymentStatus.COMPLETED, code, 
						amount, remark, updatedBy);		
			} else {
				return this.createPaymentTransaction(
						linkedType, linkedId , linkedCode,
						payer, payee,
						PaymentType.CASH, PaymentStatus.COMPLETED, code, 
						amount, remark, updatedBy);		
			}
		} catch (UsernameNotFoundException ex) {
			return null;
		}
	}
	
	public void generateTransactionNo(List<PaymentTransaction> trans, Long orderId){
		List<PaymentTransaction> retList = this.getOrderTransactions(orderId);
		String randomNo = "";
		Integer seqNo = new Integer(0);
		if ((retList != null) && (retList.size() > 0)) {
			PaymentTransaction fi = retList.get(0);
			randomNo = fi.getTransactionNo();
			seqNo = fi.getSequenceNo();
		}		
		if (StringUtils.isEmpty(randomNo)){
			randomNo = keyService.generateRandomKey(codeLength);
			seqNo = new Integer(1);
		} else {
			seqNo = (seqNo == null) ? new Integer(1) : seqNo + 1;
		}
		logger.info("GenerateTransactionNo - Order {} - random no {} - seq no {}", 
				orderId, randomNo, seqNo);
		
		for (PaymentTransaction item : trans) {
			item.setTransactionNo(randomNo);
			item.setSequenceNo(seqNo);
			paymentTransactionRepo.save(item);
		}
	}
	
	private PaymentTransaction newTransaction(
			String linkedType, Long linkedId, String linkedCode,
			String payer, String payee,
			PaymentType paymentType, PaymentStatus status, PaymentCode paymentCode, 
			Long amount, String remark, String updatedBy){
		PaymentTransaction trans = new PaymentTransaction();
		trans.setLinkedType(linkedType);
		trans.setLinkedId(linkedId);
		trans.setLinkedCode(linkedCode);
		trans.setPayer(payer);
		trans.setPayee(payee);
		trans.setPaymentType(paymentType);
		trans.setPaymentCode(paymentCode);
		trans.setStatus(status);
		trans.setAmount(amount);
		trans.setRemark(remark);
		trans.setUpdatedBy(updatedBy);
		return trans;
	}
	
	public PaymentTransaction createPaymentTransaction( 
			String linkedType, Long linkedId, String linkedCode,
			String payer, String payee,
			PaymentType paymentType, PaymentStatus status, PaymentCode paymentCode, 
			Long amount, String remark, String updatedBy, Long pTransId) {
		PaymentTransaction trans = this.newTransaction(linkedType, linkedId, linkedCode, 
				payer, payee, paymentType, status, paymentCode, amount, remark, updatedBy);
		trans.setParentTransaction(pTransId);		
		return this.paymentTransactionRepo.save(trans);
	}
	
	public PaymentTransaction createPaymentTransaction( 
			String linkedType, Long linkedId, String linkedCode,
			String payer, String payee,
			PaymentType paymentType, PaymentStatus status, PaymentCode paymentCode, 
			Long amount, String remark, String updatedBy) {
		PaymentTransaction trans = this.newTransaction(linkedType, linkedId, linkedCode, 
				payer, payee, paymentType, status, paymentCode, amount, remark, updatedBy);		
		return this.paymentTransactionRepo.save(trans);
	}
	
	public PaymentTransaction createPaymentTransaction( 
			Date tradeDate,
			String linkedType, Long linkedId, String linkedCode,
			String payer, String payee,
			PaymentType paymentType, PaymentStatus status, PaymentCode paymentCode, 
			Long amount, String remark, String updatedBy) {
		PaymentTransaction trans = this.newTransaction(linkedType, linkedId, linkedCode, 
				payer, payee, paymentType, status, paymentCode, amount, remark, updatedBy);		
		trans.setTradeDate(tradeDate);		
		return this.paymentTransactionRepo.save(trans);
	}
	
	public PaymentTransaction updatePaymentTransaction(PaymentTransaction trans,  
			PaymentType paymentType, PaymentStatus status, 
			PaymentCode paymentCode, 
			Long amount,
			String remark) {
		trans = this.updateTransaction(trans, 
				status, amount, remark);
		trans.setPaymentType(paymentType);
		trans.setPaymentCode(paymentCode);
		trans = paymentTransactionRepo.save(trans);
		return trans;
	}
	
	private PaymentTransaction updateTransaction(PaymentTransaction trans, 
			PaymentStatus status, 
			Long amount,
			String remark){
		trans.setStatus(status);
		trans.setAmount(amount);
    	trans.setRemark(remark);
		
		return trans;
	}
	
	public PaymentTransaction saveTransaction(PaymentTransaction trans, 
			PaymentStatus status, 
			Long amount,
			String remark) {
		trans = this.updateTransaction(trans, 
				status, amount, remark);
		trans = paymentTransactionRepo.save(trans);
		return trans;
	}
	
	public List<PaymentTransaction> getOrderTransactions(Long orderId){
		Sort cri = new Sort(Sort.Direction.DESC, "tradeDate");
		if (orderId != null) {		
			return this.paymentTransactionRepo.findByOrderId(orderId, AuthConstant.ORDER.toUpperCase(), cri);
		}
		
		return this.paymentTransactionRepo.findWithoutLinkId(cri);
	}
	
	public List<PaymentTransaction> getTransactionsByStatus(
		PaymentStatus status,
		Date from, 
		Date to,
		int page, int size) {
		PageRequest pageRequest = new PageRequest(page, size, 
				Sort.Direction.DESC, "tradeDate");
		//logger.info("Get transactions by status - status {} - from {} - to {} - page {} - size {}", 
		//		status, from, to, page, size);
		return this.paymentTransactionRepo.findByStatusAndTradeDate(
				status, DateUtil.beginOfDay(from), DateUtil.endOfDay(to), pageRequest);
	}
	
	private List<String> retrievePaymentCodeList(String type) {
		type = type.toLowerCase();
		List<String> retList = new ArrayList<String>();
		switch (type) {
		case AuthConstant.CUSTOMER:
			retList.add(AuthConstant.CODE_DEPOSIT);
			retList.add(AuthConstant.CODE_WITHDRAW);			
			retList.add(AuthConstant.CODE_FEE);
			retList.add(AuthConstant.CODE_VAT);			
			retList.add(AuthConstant.CODE_WITHDRAW_COD);
			retList.add(AuthConstant.CODE_CUSTOMER_FEE);
			retList.add(AuthConstant.CODE_CUSTOMER_VAT);			
			retList.add(AuthConstant.CODE_DRIVER_COLLECT_COD);
			retList.add(AuthConstant.CODE_ILOGIC_COLLECT_ECOD_CUSTOMER);
			retList.add(AuthConstant.CODE_ILOGIC_COLLECT_CCOD_CUSTOMER);
			retList.add(AuthConstant.CODE_HUBBER_COLLECT_COD);
			
			retList.add(AuthConstant.CODE_SWEETBOX_FEE);
			retList.add(AuthConstant.CODE_SWEETBOX_VAT);
			retList.add(AuthConstant.CODE_SP_FEE);
			retList.add(AuthConstant.CODE_SP_VAT);
			retList.add(AuthConstant.CODE_CUSTOMER_CANCEL_FEE);
			retList.add(AuthConstant.CODE_COMPENSATION);
			retList.add(AuthConstant.CODE_COUPON);
			retList.add(AuthConstant.CODE_BONUS);
			break;
		case AuthConstant.DRIVER:
			retList.add(AuthConstant.CODE_DEPOSIT);
			retList.add(AuthConstant.CODE_WITHDRAW);			
			retList.add(AuthConstant.CODE_DRIVER_COMMISSION);	
			retList.add(AuthConstant.CODE_ILOGIC_COLLECT_FEE);
			retList.add(AuthConstant.CODE_ILOGIC_COLLECT_VAT);
			retList.add(AuthConstant.CODE_ILOGIC_COLLECT_COD);
			retList.add(AuthConstant.CODE_ICC_COLLECT_FEE);
			retList.add(AuthConstant.CODE_ICC_COLLECT_VAT);
			retList.add(AuthConstant.CODE_ICC_COLLECT_COD);
			retList.add(AuthConstant.CODE_DRIVER_REFUND);
			retList.add(AuthConstant.CODE_DRIVER_PARTNER_FEE);
			retList.add(AuthConstant.CODE_DRIVER_PARTNER_VAT);
			
			retList.add(AuthConstant.CODE_ILOGIC_COMMISSION);
			retList.add(AuthConstant.CODE_VAT);
			retList.add(AuthConstant.CODE_DREFUND);
			retList.add(AuthConstant.CODE_BONUS);
			break;
		case AuthConstant.HUBBER:
			retList.add(AuthConstant.CODE_DEPOSIT);
			retList.add(AuthConstant.CODE_WITHDRAW);			
			retList.add(AuthConstant.CODE_ILOGIC_COLLECT_FEE);
			retList.add(AuthConstant.CODE_ILOGIC_COLLECT_VAT);
			retList.add(AuthConstant.CODE_ILOGIC_COLLECT_COD);
			
			retList.add(AuthConstant.CODE_ICC_COLLECT_COD);
			retList.add(AuthConstant.CODE_HUBBER_BONUS);
			break;
		case AuthConstant.ICC: 
			retList.add(AuthConstant.CODE_DEPOSIT);
			retList.add(AuthConstant.CODE_WITHDRAW);
			retList.add(AuthConstant.CODE_ILOGIC_COLLECT_FEE);
			retList.add(AuthConstant.CODE_ILOGIC_COLLECT_VAT);
			retList.add(AuthConstant.CODE_ILOGIC_COLLECT_COD);			
			break;
		default:
			break;
		}
		
		return retList;
	}
	
	public List<FinanceTransactionWrapper> filterTransactionPerDate(
			String type, List<String> paymentCodeList,
			Date from, Date to){
		String username = SecurityUtil.getCurrentUserName();
		logger.info("Transactions per date - username {} - type {} - paymentCodeList {} - from {} - to {}", 
					username, type,
					(paymentCodeList != null ? paymentCodeList.size() : "All payment codes"), from, to);	
		
		final CriteriaBuilder cb = em.getCriteriaBuilder();
		final CriteriaQuery<PaymentTransaction> query = cb.createQuery(PaymentTransaction.class);
		
		final Root<PaymentTransaction> root = query.from(PaymentTransaction.class);
		final Join<PaymentTransaction, PaymentCode> pcInfo = root.join("paymentCode");
		
		List<Predicate> conditions = new ArrayList<Predicate>();
		conditions.add(cb.or(cb.equal(cb.upper(root.get("payer")), username.toUpperCase()),
				             cb.equal(cb.upper(root.get("payee")), username.toUpperCase())));

		if (from != null) {
			conditions.add(cb.greaterThanOrEqualTo(root.<Date>get("tradeDate"), DateUtil.beginOfDay(from)));
		}
		if (to != null) {
			conditions.add(cb.lessThanOrEqualTo(root.<Date>get("tradeDate"), DateUtil.endOfDay(to)));
		}
		
		if (!StringUtils.isEmpty(type)) {
			paymentCodeList = this.retrievePaymentCodeList(type);
		} 
		
		if ((paymentCodeList != null) && paymentCodeList.size() > 0) {			
			conditions.add(pcInfo.get("paymentCode").in(paymentCodeList));
		}		
		
		query.where(cb.and(conditions.toArray(new Predicate[0]))).orderBy(cb.desc(root.get("tradeDate")));
		List<PaymentTransaction> lst = em.createQuery(query).getResultList();
		lst = lst.stream().map(pt -> { 
			if (AuthConstant.ORDER.equalsIgnoreCase(pt.getLinkedType())
					&& (pt.getLinkedId() != null)){
				OrderBooking ord = orderBookingRepo.findOne(pt.getLinkedId());
				pt.setType(ord != null? ord.getOrderType().toString() : "");
			}
			return pt;
		}).collect(Collectors.toList());

		return FinanceTransactionWrapper.wrapData(lst);
	}
	
	public List<PaymentTransaction> filterMyTransactions(
			String linkedType,
			Long linkedId,
			List<PaymentType> typeList, 
			List<PaymentStatus> statusList,
			int page, int size){
		String username = SecurityUtil.getCurrentUserName();
		return filterTransactions(username, 
				linkedType, linkedId, null, null,
				typeList, statusList,
				null, null,
				page, size);
	}	
	
	public List<PaymentTransaction> filterTransactions(
			String username,
			String linkedType,
			Long linkedId,
			String linkedCode,
			List<String> paymentCodeList,
			List<PaymentType> typeList, 
			List<PaymentStatus> statusList,
			Date from, Date to,
			int page, int size){
		//logger.info("filterTransactions - username {} - linkedType {} - linkedId {} - linkedCode {} - page {} - size {}",
		//		username, linkedType, linkedId, linkedCode, page, size);
		
		final CriteriaBuilder cb = em.getCriteriaBuilder();
		final CriteriaQuery<PaymentTransaction> query = cb.createQuery(PaymentTransaction.class);
		final Root<PaymentTransaction> root = query.from(PaymentTransaction.class);
		final Join<PaymentTransaction, PaymentCode> codeInfo = root.join("paymentCode");

		List<Predicate> conditions = new ArrayList<Predicate>();
		if (!StringUtils.isEmpty(username)) {
			String cUsername = "%" + username.trim() + "%";
			conditions.add(
				cb.or(cb.or(cb.like(root.get("payer"), cUsername),
					        cb.like(root.get("payee"), cUsername)),
					  cb.like(root.get("remark"), cUsername)));
		}
		if (!StringUtils.isEmpty(linkedType)) {
			String cLinkedType = linkedType.toUpperCase();
			conditions.add(cb.equal(root.get("linkedType"), cLinkedType));
		}
		if (linkedId != null) {
			conditions.add(cb.equal(root.get("linkedId"), linkedId));
		}
		if (!StringUtils.isEmpty(linkedCode)) {
			String cLinkedCode = "%" + linkedCode + "%";
			conditions.add(cb.or(cb.like(root.get("linkedCode"), cLinkedCode),
					cb.like(root.get("remark"), cLinkedCode)));
		}
		if ((paymentCodeList != null) && (paymentCodeList.size() > 0)) {
			conditions.add(codeInfo.get("paymentCode").in(paymentCodeList));
		}
		if ((typeList != null) && (typeList.size() > 0)) {
			conditions.add(root.get("paymentType").in(typeList));
		}
		if ((statusList != null) && (statusList.size() > 0)) {
			conditions.add(root.get("status").in(statusList));
		}
		if (from != null) {
			conditions.add(cb.greaterThanOrEqualTo(root.<Date>get("tradeDate"), DateUtil.beginOfDay(from)));
		}
		if (to != null) {
			conditions.add(cb.lessThanOrEqualTo(root.<Date>get("tradeDate"), DateUtil.endOfDay(to)));
		}

		query.where(cb.and(conditions.toArray(new Predicate[0]))).orderBy(cb.desc(root.get("tradeDate")));
		final List<PaymentTransaction> transList = em.createQuery(query)
				.setFirstResult((page) * size).setMaxResults(size).getResultList();

		return transList;		
	}
		
	public Map<String, Object> updateiLogicWallet(
			String account,
			String orderCode,
	        String paymentCode,
	        Long amount,
	        String remark,
	        boolean isAdded) {
		String username = SecurityUtil.getCurrentUserName();
		Account acct = accountService.findAccountByUsername(account);
		if (acct != null) {
			if (isAdded) {
				acct.addPoints(amount);
				//logger.info("User {} - Account {} add points to iLogic wallet {} - wallet {}", 
				//		username, account, amount, acct.getiLogicWallet());
			} else {
				acct.deductPoints(amount);
				//logger.info("User {} - Account {} deduct points to iLogic wallet {} - wallet {}", 
				//		username, account, amount, acct.getiLogicWallet());
			}
			accountService.save(acct);	
			// Track transaction
			String acctType = this.getAccountType(acct);
			PaymentCode pCode = this.findPaymentCode(paymentCode, acctType);
			OrderBooking ord = null;
			if (!StringUtils.isEmpty(orderCode)) {
				ord = orderBookingRepo.findByOrderCode(orderCode);
			} else {
				orderCode = "";
			}
			// Generate remark
			if (StringUtils.isEmpty(remark)){
				remark = StringUtil.getRemark(pCode, 
						acct.getUsername(), AuthConstant.ILOGIC_ACCOUNT,
						orderCode, amount, "");
			}
			// Save transaction
			PaymentTransaction trans = null;
			if (ord == null) {
				trans = this.createPaymentTransaction(
						AuthConstant.ACCOUNT.toUpperCase(), acct.getId(), acct.getUsername(),
						acct.getUsername(), AuthConstant.ILOGIC_ACCOUNT,
						PaymentType.WALLET, PaymentStatus.COMPLETED, pCode, 
						amount, remark, username);
			} else {
				trans = this.createPaymentTransaction(
						AuthConstant.ORDER.toUpperCase(), ord.getId(), ord.getOrderCode(),
						acct.getUsername(), AuthConstant.ILOGIC_ACCOUNT,
						PaymentType.WALLET, PaymentStatus.COMPLETED, pCode, 
						amount, remark, username);
			}			
			return wrapTransactionInfo(acct, trans);
	    }
		return null;
	}
	
	public Map<String, Object> topup(
			String account,
			Long amount,
			PaymentType paymentType) {
		String username = SecurityUtil.getCurrentUserName();
		Account acct = accountService.findAccountByUsername(account);
		if (acct != null) {
			paymentType = PaymentType.retrieveDefaultType(paymentType);
			acct.addBalance(amount);
			accountService.save(acct);
			logger.info("User {} - Account {} TOPUP '{}' amount {} - balance {} via {}", 
				username, account, AuthConstant.CODE_DEPOSIT, amount, acct.getBalance(), paymentType);
			// Track transaction
			PaymentCode pCode = this.findPaymentCode(AuthConstant.CODE_DEPOSIT, getAccountType(acct));
			String remark = StringUtil.getRemark(pCode, 
					acct.getUsername(), AuthConstant.ILOGIC_ACCOUNT,
					"", amount, "");
			PaymentTransaction trans = this.createPaymentTransaction(
					AuthConstant.ACCOUNT.toUpperCase(), acct.getId(), acct.getUsername(),
					acct.getUsername(), AuthConstant.ILOGIC_ACCOUNT,
					paymentType, PaymentStatus.COMPLETED, pCode, 
					amount, remark, username);
			return wrapTransactionInfo(acct, trans);
		} 
		
		return null;
	}
	
	public Map<String, Object> withdraw(
			String account,
			Long amount,
			PaymentType paymentType) {
		String username = SecurityUtil.getCurrentUserName();
		Account acct = accountService.findAccountByUsername(account);
		if (acct != null) {
			paymentType = PaymentType.retrieveDefaultType(paymentType);
			acct.deductBalance(amount);			
			logger.info("User {} - Account {} WITHDRAW '{}' amount {} - balance {} via {}", 
				username, account, AuthConstant.CODE_WITHDRAW, amount, acct.getBalance(), paymentType);
			accountService.save(acct);			
			
			// Track transaction
			PaymentCode pCode = this.findPaymentCode(AuthConstant.CODE_WITHDRAW, getAccountType(acct));
			String remark = StringUtil.getRemark(pCode, 
					AuthConstant.ILOGIC_ACCOUNT, acct.getUsername(), 
					"", amount, "");
			PaymentTransaction trans = this.createPaymentTransaction(
					AuthConstant.ACCOUNT.toUpperCase(), acct.getId(), acct.getUsername(),
					AuthConstant.ILOGIC_ACCOUNT, acct.getUsername(), 
					paymentType, PaymentStatus.COMPLETED, 
					pCode, amount, remark, username);
			return wrapTransactionInfo(acct, trans);
		} 
		
		return null;
	}
	
	private String getAccountType(Account acct){
		String acctType = AuthConstant.CUSTOMER;
		if (acct.isDriver()) {
			acctType = AuthConstant.DRIVER;
		} else if (acct.isHubber()) {
			acctType = AuthConstant.HUBBER;
		}
		
		return acctType.toUpperCase();
	}
		
	private Map<String, Object> wrapTransactionInfo(Account account, PaymentTransaction trans){
		Map<String, Object> ret = new HashMap<String, Object>();
		ret.put(AuthConstant.ACCOUNT, account);
		if (trans != null) {
			ret.put(AuthConstant.TRANSACTION, trans);
		}
		
		return ret;
	}
	
	public PaymentCode findPaymentCode(String paymentCode, String accountType) {
		List<PaymentCode> lst = paymentCodeRepo.findByPaymentCodeAndAccountType(paymentCode, accountType);
		
		if ((lst != null) && (lst.size() > 0)) {
			if (lst.size() > 1) {		
				logger.warn("Found multiple records that have same payment code and account type");
			}
			return lst.get(0);
		} 
		logger.warn("Not found payment code {} of account type {}", paymentCode, accountType);
		return null;
	}	
	
}
