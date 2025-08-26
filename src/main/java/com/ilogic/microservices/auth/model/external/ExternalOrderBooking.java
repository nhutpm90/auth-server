package com.ilogic.microservices.auth.model.external;

import java.util.List;

import javax.persistence.CascadeType;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.OneToMany;
import javax.persistence.OneToOne;

import com.ilogic.microservices.auth.model.order.OrderBooking;

@Entity
public class ExternalOrderBooking {

	@Id
	@GeneratedValue(strategy = GenerationType.AUTO)
	private Long id;

	private String trackingCode;

//	@OneToMany(cascade = { CascadeType.ALL}, fetch = FetchType.LAZY)
	@OneToMany(cascade = CascadeType.ALL, fetch = FetchType.LAZY, mappedBy = "externalOrderBooking")
	private List<ExternalOrderPartial> partials;

	@OneToOne
	private OrderBooking orderBooking;

	private String serviceId;

	private Long codAmount;
	private String partnerHubCode;

	private String extraParams;

	private Boolean skipPayment;
	private String note;

	// dgw
	private String partnerWaybill;
	private String customerName;
	private String pickupName;
	private String transferPlace;
	private String branchSend;
	private String branchReceive;

	// vnpost
	private Long transactionId;
	private String paymentType;

	public ExternalOrderBooking() {
	}

	public ExternalOrderBooking(String serviceId, String trackingCode, OrderBooking ord) {
		this.setServiceId(serviceId);
		this.setTrackingCode(trackingCode);
		this.setOrderBooking(ord);
	}

	public String getTrackingCode() {
		return trackingCode;
	}

	public void setTrackingCode(String trackingOrderCode) {
		this.trackingCode = trackingOrderCode;
	}

	public OrderBooking getOrderBooking() {
		return orderBooking;
	}

	public void setOrderBooking(OrderBooking orderBooking) {
		this.orderBooking = orderBooking;
	}

	public String getServiceId() {
		return serviceId;
	}

	public void setServiceId(String serviceId) {
		this.serviceId = serviceId;
	}

	public List<ExternalOrderPartial> getPartials() {
		return partials;
	}

	public void setPartials(List<ExternalOrderPartial> partials) {
		this.partials = partials;
	}

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public String getPartnerHubCode() {
		return partnerHubCode;
	}

	public void setPartnerHubCode(String partnerHubCode) {
		this.partnerHubCode = partnerHubCode;
	}

	public Long getCodAmount() {
		return codAmount;
	}

	public void setCodAmount(Long codAmount) {
		this.codAmount = codAmount;
	}

	public String getExtraParams() {
		return extraParams;
	}

	public void setExtraParams(String extraParams) {
		this.extraParams = extraParams;
	}

	public String getNote() {
		return note;
	}

	public void setNote(String note) {
		this.note = note;
	}

	public Boolean getSkipPayment() {
		return skipPayment;
	}

	public void setSkipPayment(Boolean skipPayment) {
		this.skipPayment = skipPayment;
	}

	public String getCustomerName() {
		return customerName;
	}

	public void setCustomerName(String customerName) {
		this.customerName = customerName;
	}

	public String getPickupName() {
		return pickupName;
	}

	public void setPickupName(String pickupName) {
		this.pickupName = pickupName;
	}

	public String getTransferPlace() {
		return transferPlace;
	}

	public void setTransferPlace(String transferPlace) {
		this.transferPlace = transferPlace;
	}

	public String getBranchSend() {
		return branchSend;
	}

	public void setBranchSend(String branchSend) {
		this.branchSend = branchSend;
	}

	public String getBranchReceive() {
		return branchReceive;
	}

	public void setBranchReceive(String branchReceive) {
		this.branchReceive = branchReceive;
	}

	public String getPartnerWaybill() {
		return partnerWaybill;
	}

	public void setPartnerWaybill(String partnerWaybill) {
		this.partnerWaybill = partnerWaybill;
	}

	public Long getTransactionId() {
		return transactionId;
	}

	public void setTransactionId(Long transactionId) {
		this.transactionId = transactionId;
	}

	public String getPaymentType() {
		return paymentType;
	}

	public void setPaymentType(String paymentType) {
		this.paymentType = paymentType;
	}
}
