package com.ilogic.microservices.auth.model.report;

import java.math.BigInteger;
import java.sql.Timestamp;

public class OrderPaymentReport {
	private Long created;
	private Long updated;
	private String orderCode;
	private String orderType;
	private String orderStatus;
	private String paymentType;
	private String shipper;
	private String route;
	private String offerCode;
	private Long discount;
	private Long vat;
	private Long fee;
	private Long totalFee;
	private Long paymentOrderId;
	private String transId;
	private String reqPayload;
	
	public OrderPaymentReport(Timestamp created, Timestamp updated, String orderCode, String orderType, String orderStatus,
			String paymentType, String shipper, String route, 
			String offerCode, Long discount, Long vat, Long fee, Long totalFee){
		this.setCreated(created.getTime());
		this.setUpdated(updated.getTime());
		this.setOrderCode(orderCode);
		this.setOrderType(orderType);
		this.setOrderStatus(orderStatus);
		this.setPaymentType(paymentType);
		this.setShipper(shipper);
		this.setRoute(route);
		this.setOfferCode(offerCode);
		this.setDiscount(discount);
		this.setVat(vat);
		this.setFee(totalFee);
		this.setTotalFee(totalFee);
	}
	
	public OrderPaymentReport(Object[] record){
		this((Timestamp)record[0], 
			 (Timestamp)record[1],
			 (String)record[2], 
			 (String)record[3], 
			 (String)record[4],
			 (String)record[5], 
			 (String)record[6], 
			 (String)record[7],
			 (String)record[8],
			 ((BigInteger)record[9]).longValue(), 
			 ((BigInteger)record[10]).longValue(),
			 ((BigInteger)record[11]).longValue(), 
			 ((BigInteger)record[12]).longValue());
		
		if (record.length >= 16){
			this.setPaymentOrderId(((BigInteger)record[13]).longValue());
			this.setTransId((String)record[14]);
			this.setReqPayload((String)record[15]);
		}
	}
	
	public Long getCreated() {
		return created;
	}
	public void setCreated(Long created) {
		this.created = created;
	}
	public Long getUpdated() {
		return updated;
	}
	public void setUpdated(Long updated) {
		this.updated = updated;
	}
	public String getOrderCode() {
		return orderCode;
	}
	public void setOrderCode(String orderCode) {
		this.orderCode = orderCode;
	}
	public String getOrderType() {
		return orderType;
	}
	public void setOrderType(String orderType) {
		this.orderType = orderType;
	}
	public String getOrderStatus() {
		return orderStatus;
	}
	public void setOrderStatus(String orderStatus) {
		this.orderStatus = orderStatus;
	}
	public String getPaymentType() {
		return paymentType;
	}
	public void setPaymentType(String paymentType) {
		this.paymentType = paymentType;
	}
	public String getShipper() {
		return shipper;
	}
	public void setShipper(String shipper) {
		this.shipper = shipper;
	}
	public String getRoute() {
		return route;
	}
	public void setRoute(String route) {
		this.route = route;
	}
	public String getOfferCode() {
		return offerCode;
	}
	public void setOfferCode(String offerCode) {
		this.offerCode = offerCode;
	}
	public Long getDiscount() {
		return discount;
	}
	public void setDiscount(Long discount) {
		this.discount = discount;
	}
	public Long getVat() {
		return vat;
	}
	public void setVat(Long vat) {
		this.vat = vat;
	}
	public Long getFee() {
		return fee;
	}
	public void setFee(Long fee) {
		this.fee = fee;
	}
	public Long getTotalFee() {
		return totalFee;
	}
	public void setTotalFee(Long totalFee) {
		this.totalFee = totalFee;
	}
	public Long getPaymentOrderId() {
		return paymentOrderId;
	}
	public void setPaymentOrderId(Long paymentOrderId) {
		this.paymentOrderId = paymentOrderId;
	}
	public String getTransId() {
		return transId;
	}
	public void setTransId(String transId) {
		this.transId = transId;
	}
	public String getReqPayload() {
		return reqPayload;
	}
	public void setReqPayload(String reqPayload) {
		this.reqPayload = reqPayload;
	}
}
