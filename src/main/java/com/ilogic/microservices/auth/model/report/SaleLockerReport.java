package com.ilogic.microservices.auth.model.report;

import com.ilogic.microservices.auth.model.Contact;
import com.ilogic.microservices.auth.model.operation.OrderReport;
import com.ilogic.microservices.auth.model.wrapper.BoxWrapper;

public class SaleLockerReport {
	private Contact serviceInfo;
	private Object order;
	private BoxWrapper box;
	private Contact rider;
	private OrderReport report;
	private Contact staff;
	private String lostFoundAddress;
	private String returnSenderAddress;
	private int usedDays;
	private int aging;
	private int countSms;
	private Long codAmount;
	private Long codFee;
	private Long transId;
	private String paymentType;
	private Long totalFee;
	private String invoiceNo;	

	private String orderCode;
	
	public BoxWrapper getBox() {
		return box;
	}

	public void setBox(BoxWrapper box) {
		this.box = box;
	}

	public Contact getServiceInfo() {
		return serviceInfo;
	}

	public void setServiceInfo(Contact serviceInfo) {
		this.serviceInfo = serviceInfo;
	}

	public Contact getRider() {
		return rider;
	}

	public void setRider(Contact rider) {
		this.rider = rider;
	}

	public OrderReport getReport() {
		return report;
	}

	public void setReport(OrderReport report) {
		this.report = report;
	}

	public Contact getStaff() {
		return staff;
	}

	public void setStaff(Contact staff) {
		this.staff = staff;
	}

	public int getCountSms() {
		return countSms;
	}

	public void setCountSms(int countSms) {
		this.countSms = countSms;
	}

	public Long getTotalFee() {
		return totalFee;
	}

	public void setTotalFee(Long totalFee) {
		this.totalFee = totalFee;
	}

	public String getInvoiceNo() {
		return invoiceNo;
	}

	public void setInvoiceNo(String invoiceNo) {
		this.invoiceNo = invoiceNo;
	}

	public Object getOrder() {
		return order;
	}

	public void setOrder(Object order) {
		this.order = order;
	}

	public String getReturnSenderAddress() {
		return returnSenderAddress;
	}

	public void setReturnSenderAddress(String returnSenderAddress) {
		this.returnSenderAddress = returnSenderAddress;
	}

	public String getLostFoundAddress() {
		return lostFoundAddress;
	}

	public void setLostFoundAddress(String lostFoundAddress) {
		this.lostFoundAddress = lostFoundAddress;
	}

	public int getUsedDays() {
		return usedDays;
	}

	public void setUsedDays(int usedDays) {
		this.usedDays = usedDays;
	}

	public int getAging() {
		return aging;
	}

	public void setAging(int aging) {
		this.aging = aging;
	}

	public Long getCodAmount() {
		return codAmount;
	}

	public void setCodAmount(Long codAmount) {
		this.codAmount = codAmount;
	}

	public Long getCodFee() {
		return codFee;
	}

	public void setCodFee(Long codFee) {
		this.codFee = codFee;
	}

	public String getPaymentType() {
		return paymentType;
	}

	public void setPaymentType(String paymentType) {
		this.paymentType = paymentType;
	}

	public String getOrderCode() {
		return orderCode;
	}

	public void setOrderCode(String orderCode) {
		this.orderCode = orderCode;
	}

	public Long getTransId() {
		return transId;
	}

	public void setTransId(Long transId) {
		this.transId = transId;
	}
}
