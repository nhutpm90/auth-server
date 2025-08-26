package com.ilogic.microservices.auth.api;

import java.util.Date;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

import com.ilogic.microservices.ResponseWrapper;
import com.ilogic.microservices.auth.model.payment.PaymentStatus;
import com.ilogic.microservices.auth.model.payment.PaymentTransaction;
import com.ilogic.microservices.auth.model.payment.PaymentType;
import com.ilogic.microservices.auth.model.wrapper.FinanceTransactionWrapper;
import com.ilogic.microservices.auth.service.payment.PaymentTransactionService;
import com.ilogic.microservices.auth.util.AuthConstant;
import com.ilogic.microservices.auth.util.SecurityUtil;

@RestController
@RequestMapping("/payment")
public class PaymentApi {

	@Autowired
	private PaymentTransactionService paymentTransactionService;
	
	/**
	 * Add points to the account's iLogic wallet
	 */
	@PreAuthorize("hasRole('ADMIN') or hasRole('OPERATION_MANAGER') or hasRole('OPERATION_STAFF') or hasRole('CS_MANAGER') or hasRole('CS_STAFF')")
	@PostMapping("/wallet/topup")
	public @ResponseBody ResponseWrapper topupPoint(
			@RequestParam String accountUserName,
			@RequestParam(required = false) String orderCode,
			@RequestParam String paymentCode,
			@RequestParam Long amount,
			@RequestParam(required = false) String remark) {
		ResponseWrapper resp = new ResponseWrapper(true);		
		Map<String, Object> data = this.paymentTransactionService.updateiLogicWallet(
				accountUserName, orderCode, 
				paymentCode, amount, 
				remark, true);
		if (data == null) {
			resp.setError(AuthConstant.ERR_ACCOUNT_NOTFOUND);
		} else {
			resp.setData(data);
		}
		return resp;
	}
	

	/**
	 * Deduct points to the account's iLogic wallet
	 */
	@PreAuthorize("hasRole('ADMIN') or hasRole('OPERATION_MANAGER') or hasRole('OPERATION_STAFF') or hasRole('CS_MANAGER') or hasRole('CS_STAFF')")
	@PostMapping("/wallet/deduct")
	public @ResponseBody ResponseWrapper deductPoint(
			@RequestParam String accountUserName,
			@RequestParam(required = false) String orderCode,
			@RequestParam String paymentCode,
			@RequestParam Long amount,
			@RequestParam(required = false) String remark) {
		ResponseWrapper resp = new ResponseWrapper(true);		
		Map<String, Object> data = this.paymentTransactionService.updateiLogicWallet(
				accountUserName, orderCode, 
				paymentCode, amount, 
				remark, false);
		if (data == null) {
			resp.setError(AuthConstant.ERR_ACCOUNT_NOTFOUND);
		} else {
			resp.setData(data);
		}
		return resp;
	}
	
	@PreAuthorize("hasRole('ADMIN') or hasRole('OPERATION_MANAGER') or hasRole('OPERATION_STAFF') or hasRole('CS_MANAGER') or hasRole('CS_STAFF')")
	@PostMapping("/create")
	public @ResponseBody ResponseWrapper createTransaction(
			@RequestParam(required = false) @DateTimeFormat(pattern="dd-MM-yyyy") Date tradeDate,
			@RequestParam String account,
			@RequestParam String accountType,
			@RequestParam Long amount,
			@RequestParam(required = false, defaultValue="") String orderCode,
			@RequestParam(required = false, defaultValue="") String icc,
			@RequestParam PaymentType paymentType,
			@RequestParam String paymentCode) {
		ResponseWrapper resp = new ResponseWrapper(true);		
		PaymentTransaction data = this.paymentTransactionService.createTransaction(tradeDate,
				account, accountType, amount, orderCode, icc, paymentType, paymentCode);
		if (data == null) {
			resp.setError(AuthConstant.ERR_ACCOUNT_NOTFOUND);
		} else {
			resp.setData(data);
		}
		return resp;
	}
	
	/**
	 * Deposit to the account's balance
	 */
	@PreAuthorize("hasRole('ADMIN') or hasRole('OPERATION_MANAGER') or hasRole('OPERATION_STAFF') or hasRole('CS_MANAGER') or hasRole('CS_STAFF')")
	@PostMapping("/deposit")
	public @ResponseBody ResponseWrapper topup(
			@RequestParam String accountUserName,
			@RequestParam Long amount,
			@RequestParam PaymentType paymentType) {
		ResponseWrapper resp = new ResponseWrapper(true);		
		Map<String, Object> data = this.paymentTransactionService.topup(
				accountUserName, amount, paymentType);
		if (data == null) {
			resp.setError(AuthConstant.ERR_ACCOUNT_NOTFOUND);
		} else {
			resp.setData(data);
		}
		return resp;
	}
	
	/**
	 * Withdraw from the account's balance.
	 */
	@PreAuthorize("hasRole('ADMIN') or hasRole('OPERATION_MANAGER') or hasRole('OPERATION_STAFF') or hasRole('CS_MANAGER') or hasRole('CS_STAFF')")
	@PostMapping("/withdraw")
	public @ResponseBody ResponseWrapper withdraw(
			@RequestParam String accountUserName,
			@RequestParam Long amount,
			@RequestParam PaymentType paymentType) {
		ResponseWrapper resp = new ResponseWrapper(true);		
		Map<String, Object> data = this.paymentTransactionService.withdraw(
				accountUserName, amount, paymentType);
		if (data == null) {
			resp.setError(AuthConstant.ERR_ACCOUNT_NOTFOUND);
		} else {
			resp.setData(data);
		}
		return resp;
	}
	
	@PreAuthorize("isFullyAuthenticated()")
	@GetMapping("/transactions/me")
	public @ResponseBody ResponseWrapper filterMyTransactions(
			@RequestParam String linkedType,
			@RequestParam Long linkedId,
			@RequestParam(required = false) List<PaymentType> typeList,
			@RequestParam(required = false) List<PaymentStatus> statusList,
			@RequestParam(defaultValue = "0") int page, 
			@RequestParam(defaultValue = "50") int size) {
		ResponseWrapper resp = new ResponseWrapper(true);
		List<PaymentTransaction> lst = 
				this.paymentTransactionService.filterMyTransactions(
						linkedType, linkedId, typeList, statusList, page, size);
		resp.setData(lst);
		return resp;
	}
	
	@PreAuthorize("isFullyAuthenticated()")
	@GetMapping("/transactionsPerDate")
	public @ResponseBody ResponseWrapper filterTransactionPerDate(
			@RequestParam(required = false) String type,
			@RequestParam(required = false) List<String> paymentCodeList,
			@RequestParam(required = false) @DateTimeFormat(pattern="dd-MM-yyyy") Date from,
			@RequestParam(required = false) @DateTimeFormat(pattern="dd-MM-yyyy") Date to) {
		ResponseWrapper resp = new ResponseWrapper(true);	
		List<FinanceTransactionWrapper> transWrpLst = 
				paymentTransactionService.filterTransactionPerDate(type, paymentCodeList, from, to);
		resp.setData(transWrpLst);
		return resp;
	}
}