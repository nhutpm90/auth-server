package com.ilogic.microservices.auth.api;


import java.util.Date;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

import com.ilogic.microservices.ResponseWrapper;
import com.ilogic.microservices.auth.model.payment.PaymentType;
import com.ilogic.microservices.auth.service.accounting.AccountingService;
import com.ilogic.microservices.auth.service.operation.OrderReportService;
import com.ilogic.microservices.auth.service.report.InvoiceService;

@RestController
@PreAuthorize("hasRole('ADMIN') or hasRole('ACCOUNTING')")
@RequestMapping("/accounting")
public class AccountingApi {
	@Autowired
	private AccountingService accountingService;
	
	@Autowired
	private InvoiceService invoiceService;
	
	@Autowired
	private OrderReportService orderReportService;
	
	@GetMapping("/locker/agingReport")
	public @ResponseBody ResponseWrapper agingLockerReport(
			@RequestParam(required = false) String serviceId,
			@RequestParam @DateTimeFormat(pattern = "dd-MM-yyyy") Date fromDate,
			@RequestParam @DateTimeFormat(pattern = "dd-MM-yyyy") Date toDate) {
		ResponseWrapper resp = new ResponseWrapper(true);
		resp.setData(accountingService.agingLockerReport(serviceId, fromDate, toDate));
		return resp;	
	}	

	@GetMapping("/locker/rentalReport")
	public @ResponseBody ResponseWrapper rentalLockerReport(
			@RequestParam(required = false) String serviceId,
			@RequestParam @DateTimeFormat(pattern = "dd-MM-yyyy") Date fromDate,
			@RequestParam @DateTimeFormat(pattern = "dd-MM-yyyy") Date toDate,
			@RequestParam(required = false, defaultValue = "0") String cachedData,
			@RequestParam(required = false, defaultValue = "0") String useCached,
			@RequestParam(required = false, defaultValue = "0") String cacheOnSelect) {
		ResponseWrapper resp = new ResponseWrapper(true);
		resp.setData(accountingService.rentalLockerReport(serviceId, fromDate, toDate, cachedData, useCached, cacheOnSelect));
		return resp;	
	}
	
	@GetMapping("/locker/cached-rentalReport/{orderCode}")
	public @ResponseBody ResponseWrapper rentalLockerReport(@PathVariable String orderCode) {
		ResponseWrapper resp = new ResponseWrapper(true);
		resp.setData(accountingService.getCachedRentalReport(orderCode));
		return resp;	
	}
	
	@GetMapping("/locker/lostReport")
	public @ResponseBody ResponseWrapper lostLockerReport(
			@RequestParam(required = false) String serviceId,
			@RequestParam @DateTimeFormat(pattern = "dd-MM-yyyy") Date fromDate,
			@RequestParam @DateTimeFormat(pattern = "dd-MM-yyyy") Date toDate) {
		ResponseWrapper resp = new ResponseWrapper(true);
		resp.setData(accountingService.lostLockerReport(serviceId, fromDate, toDate));
		return resp;	
	}
	
	@GetMapping("/service")
	public @ResponseBody ResponseWrapper serviceReport(
			@RequestParam(required = false) String serviceType,
			@RequestParam @DateTimeFormat(pattern = "dd-MM-yyyy") Date fromDate,
			@RequestParam @DateTimeFormat(pattern = "dd-MM-yyyy") Date toDate) {
		ResponseWrapper resp = new ResponseWrapper(true);
		resp.setData(accountingService.generateServiceReport(serviceType, fromDate, toDate));
		return resp;	
	}
	
	@GetMapping("/locker/returnReport")
	public @ResponseBody ResponseWrapper returnLockerReport(
			@RequestParam(required = false) String serviceId,
			@RequestParam @DateTimeFormat(pattern = "dd-MM-yyyy") Date fromDate,
			@RequestParam @DateTimeFormat(pattern = "dd-MM-yyyy") Date toDate,
			@RequestParam(required = false, defaultValue = "0") String cachedData,
			@RequestParam(required = false, defaultValue = "0") String useCached,
			@RequestParam(required = false, defaultValue = "0") String cacheOnSelect) {
		ResponseWrapper resp = new ResponseWrapper(true);
		resp.setData(accountingService.returnLockerReport(serviceId, fromDate, toDate, cachedData, useCached, cacheOnSelect));
		return resp;	
	}

	@PostMapping("/invoice")
	public @ResponseBody ResponseWrapper saveInvoice(
			@RequestParam List<String> orders,
			@RequestParam String invoiceNo){
		ResponseWrapper resp = new ResponseWrapper(true);
		resp.setData(invoiceService.save(orders, invoiceNo));
		return resp;
	}
	
	@GetMapping("/payment")
	public @ResponseBody ResponseWrapper paymentReport(
			@RequestParam(defaultValue = "MOMO") PaymentType paymentType,
			@RequestParam String month,
			@RequestParam String year) {
		ResponseWrapper resp = new ResponseWrapper(true);
		resp.setData(orderReportService.paymentReport(paymentType, month, year));
		return resp;	
	}	
}