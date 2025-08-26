package com.ilogic.microservices.auth.service.report;

import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.ilogic.microservices.auth.model.report.Invoice;
import com.ilogic.microservices.auth.repo.report.InvoiceRepo;

@Service
public class InvoiceService {
	
	@Autowired
	private InvoiceRepo invoiceRepo;	
	
	public List<Invoice> save(List<String> orders, String invoiceNo){
		List<Invoice> invoices = new ArrayList<Invoice>();
		for (String orderCode : orders){
			invoices.add(this.save(orderCode, invoiceNo));
		}		
		return invoices;
	}
	
	public Invoice save(String orderCode, String invoiceNo){
		Invoice invoice = this.retrieveInvoice(orderCode);
		if (invoice == null){
			invoice = new Invoice();
			invoice.setOrderCode(orderCode);
			invoice.setInvoiceNo(invoiceNo);
			return invoiceRepo.save(invoice);
		}
		return invoice;
	}
	
	public Invoice retrieveInvoice(String orderCode){
		return invoiceRepo.findByOrderCode(orderCode);
	}
}