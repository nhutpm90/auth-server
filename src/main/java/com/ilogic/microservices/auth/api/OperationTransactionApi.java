package com.ilogic.microservices.auth.api;

import java.util.Date;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

import com.ilogic.microservices.ResponseWrapper;
import com.ilogic.microservices.auth.model.payment.PaymentStatus;
import com.ilogic.microservices.auth.model.payment.PaymentTransaction;
import com.ilogic.microservices.auth.model.payment.PaymentType;
import com.ilogic.microservices.auth.model.wrapper.FinanceTransactionWrapper;
import com.ilogic.microservices.auth.service.AccountService;
import com.ilogic.microservices.auth.service.payment.PaymentTransactionService;

@RestController
@PreAuthorize("hasRole('ADMIN') or hasRole('LOG_MANAGER') or hasRole('OPERATION_MANAGER') or hasRole('OPERATION_STAFF') or hasRole('CS_MANAGER') or hasRole('CS_STAFF')")
@RequestMapping("/operation/transactions")
public class OperationTransactionApi {
	@Autowired
	private PaymentTransactionService paymentTransactionService;
	
	@Autowired
	private AccountService accountService;
	
	@GetMapping("/{status}")
	public @ResponseBody ResponseWrapper getTransactionsByStatus(
			@PathVariable PaymentStatus status,
			@RequestParam @DateTimeFormat(pattern = "dd-MM-yyyy") Date fromDate,
			@RequestParam @DateTimeFormat(pattern = "dd-MM-yyyy") Date toDate,
			@RequestParam(defaultValue = "0") int page, 
			@RequestParam(defaultValue = "50") int size) {
		ResponseWrapper resp = new ResponseWrapper(true);
		List<PaymentTransaction> lst = 
				this.paymentTransactionService.getTransactionsByStatus(
						status, fromDate, toDate, page, size);
		resp.setData(lst);
		return resp;
	}
	
	@GetMapping("/filter")
	public @ResponseBody ResponseWrapper filterTransactions(
			@RequestParam(required = false) String username,
			@RequestParam(required = false) String linkedType,
			@RequestParam(required = false) Long linkedId,
			@RequestParam(required = false) String linkedCode,
			@RequestParam(required = false) List<String> paymentCodeList,
			@RequestParam(required = false) List<PaymentType> typeList,
			@RequestParam(required = false) List<PaymentStatus> statusList,
			@RequestParam(required = false) @DateTimeFormat(pattern="dd-MM-yyyy") Date from,
			@RequestParam(required = false) @DateTimeFormat(pattern="dd-MM-yyyy") Date to,
			@RequestParam(defaultValue = "0") int page, 
			@RequestParam(defaultValue = "50") int size) {
		ResponseWrapper resp = new ResponseWrapper(true);
		List<PaymentTransaction> lst = 
				this.paymentTransactionService.filterTransactions(username,
						linkedType, linkedId, linkedCode, paymentCodeList, typeList, statusList, 
						from, to, page, size);
		resp.setData(lst);
		return resp;
	}
	
	@GetMapping("/order/{orderId}")
	public @ResponseBody ResponseWrapper getOrderTransactions(
			@PathVariable Long orderId) {
		ResponseWrapper resp = new ResponseWrapper(true);
		List<PaymentTransaction> lst = this.paymentTransactionService.getOrderTransactions(orderId);
		resp.setData(lst);
		return resp;
	}
	
	@GetMapping("/perDate/{username}")
	public @ResponseBody ResponseWrapper filterTransactionPerDate(
			@PathVariable String username,
			@RequestParam(required = false) List<String> paymentCodeList,
			@RequestParam(required = false) @DateTimeFormat(pattern="dd-MM-yyyy") Date from,
			@RequestParam(required = false) @DateTimeFormat(pattern="dd-MM-yyyy") Date to) {
		ResponseWrapper resp = new ResponseWrapper(true);	
		List<FinanceTransactionWrapper> transWrpLst = 
				paymentTransactionService.filterTransactionPerDate(username, paymentCodeList, from, to);
		resp.setData(transWrpLst);
		return resp;
	}
}
