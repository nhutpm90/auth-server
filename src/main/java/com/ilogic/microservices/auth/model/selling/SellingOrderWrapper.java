package com.ilogic.microservices.auth.model.selling;

import java.util.Date;
import java.util.List;

import com.ilogic.microservices.auth.model.payment.PaymentType;
import com.ilogic.microservices.model.order.OrderType;
import com.ilogic.microservices.model.trans.wrapper.PaymentOrderWrapper;

public class SellingOrderWrapper {

	private Long id;
	private String orderCode;

	private Long totalFee;

	private PaymentType paymentType;

	private Date created;
	private Date delivered;

	private SellingOrderStatus orderStatus;

	private OrderType orderType;

	private List<ProductWrapper> products;

	private String paymentTransId;
	private PaymentOrderWrapper paymentDetail;

	private ContactWrapper sender;
	private ContactWrapper receiver;

	private PickupInfoWrapper pickupInfo;

	private PickupTokenWrapper pickupToken;
	private DropOffTokenWrapper dropOffToken;

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public String getOrderCode() {
		return orderCode;
	}

	public void setOrderCode(String orderCode) {
		this.orderCode = orderCode;
	}

	public Long getTotalFee() {
		return totalFee;
	}

	public void setTotalFee(Long totalFee) {
		this.totalFee = totalFee;
	}

	public PaymentType getPaymentType() {
		return paymentType;
	}

	public void setPaymentType(PaymentType paymentType) {
		this.paymentType = paymentType;
	}

	public Date getCreated() {
		return created;
	}

	public void setCreated(Date created) {
		this.created = created;
	}

	public Date getDelivered() {
		return delivered;
	}

	public void setDelivered(Date delivered) {
		this.delivered = delivered;
	}

	public SellingOrderStatus getOrderStatus() {
		return orderStatus;
	}

	public void setOrderStatus(SellingOrderStatus orderStatus) {
		this.orderStatus = orderStatus;
	}

	public OrderType getOrderType() {
		return orderType;
	}

	public void setOrderType(OrderType orderType) {
		this.orderType = orderType;
	}

	public List<ProductWrapper> getProducts() {
		return products;
	}

	public void setProducts(List<ProductWrapper> products) {
		this.products = products;
	}

	public PaymentOrderWrapper getPaymentDetail() {
		return paymentDetail;
	}

	public void setPaymentDetail(PaymentOrderWrapper paymentDetail) {
		this.paymentDetail = paymentDetail;
	}

	public String getPaymentTransId() {
		return paymentTransId;
	}

	public void setPaymentTransId(String paymentTransId) {
		this.paymentTransId = paymentTransId;
	}

	public ContactWrapper getSender() {
		return sender;
	}

	public void setSender(ContactWrapper sender) {
		this.sender = sender;
	}

	public ContactWrapper getReceiver() {
		return receiver;
	}

	public void setReceiver(ContactWrapper receiver) {
		this.receiver = receiver;
	}

	public PickupInfoWrapper getPickupInfo() {
		return pickupInfo;
	}

	public void setPickupInfo(PickupInfoWrapper pickupInfo) {
		this.pickupInfo = pickupInfo;
	}

	public PickupTokenWrapper getPickupToken() {
		return pickupToken;
	}

	public void setPickupToken(PickupTokenWrapper pickupToken) {
		this.pickupToken = pickupToken;
	}

	public DropOffTokenWrapper getDropOffToken() {
		return dropOffToken;
	}

	public void setDropOffToken(DropOffTokenWrapper dropOffToken) {
		this.dropOffToken = dropOffToken;
	}

}