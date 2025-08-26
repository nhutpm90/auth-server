package com.ilogic.microservices.auth.model.selling;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import javax.persistence.CascadeType;
import javax.persistence.Column;
import javax.persistence.ElementCollection;
import javax.persistence.Entity;
import javax.persistence.EnumType;
import javax.persistence.Enumerated;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.ManyToOne;
import javax.persistence.OneToMany;

import com.ilogic.microservices.auth.model.Contact;
import com.ilogic.microservices.auth.model.payment.PaymentType;
import com.ilogic.microservices.model.order.OrderType;

@Entity
public class SellingOrder {

	@Id
	@GeneratedValue(strategy = GenerationType.AUTO)
	private Long id;

	@Column(unique = true)
	private String orderCode;

	private Long totalFee;

	@Column(nullable = false)
	@Enumerated(EnumType.STRING)
	private PaymentType paymentType;

	@ElementCollection(targetClass = String.class)
	private List<String> paymentIds;

	private Long boxSellingId;

	@OneToMany(cascade = CascadeType.ALL, fetch = FetchType.LAZY, mappedBy = "sellingOrder")
	private List<SellingOrderDetail> sellingOrderDetails = new ArrayList<SellingOrderDetail>();

	@ManyToOne
	private Contact receiverInfo;

	private String createdBy;
	private String updatedBy;

	private Date created;
	private Date updated;
	private Date delivered;

	@Column(nullable = false)
	@Enumerated(EnumType.STRING)
	private SellingOrderStatus orderStatus;

	@Column(nullable = false)
	@Enumerated(EnumType.STRING)
	private OrderType orderType;

	private String note;
	
	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public Long getTotalFee() {
		return totalFee;
	}

	public void setTotalFee(Long totalFee) {
		this.totalFee = totalFee;
	}

	public List<String> getPaymentIds() {
		return paymentIds;
	}

	public void setPaymentIds(List<String> paymentIds) {
		this.paymentIds = paymentIds;
	}

	public Long getBoxSellingId() {
		return boxSellingId;
	}

	public void setBoxSellingId(Long boxSellingId) {
		this.boxSellingId = boxSellingId;
	}

	public List<SellingOrderDetail> getSellingOrderDetails() {
		return sellingOrderDetails;
	}

	public void setSellingOrderDetails(List<SellingOrderDetail> sellingOrderDetails) {
		this.sellingOrderDetails = sellingOrderDetails;
	}

	public String getCreatedBy() {
		return createdBy;
	}

	public void setCreatedBy(String createdBy) {
		this.createdBy = createdBy;
	}

	public String getUpdatedBy() {
		return updatedBy;
	}

	public void setUpdatedBy(String updatedBy) {
		this.updatedBy = updatedBy;
	}

	public Date getCreated() {
		return created;
	}

	public void setCreated(Date created) {
		this.created = created;
	}

	public Date getUpdated() {
		return updated;
	}

	public void setUpdated(Date updated) {
		this.updated = updated;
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

	public String getOrderCode() {
		return orderCode;
	}

	public void setOrderCode(String orderCode) {
		this.orderCode = orderCode;
	}

	public PaymentType getPaymentType() {
		return paymentType;
	}

	public void setPaymentType(PaymentType paymentType) {
		this.paymentType = paymentType;
	}

	public OrderType getOrderType() {
		return orderType;
	}

	public void setOrderType(OrderType orderType) {
		this.orderType = orderType;
	}

	public Contact getReceiverInfo() {
		return receiverInfo;
	}

	public void setReceiverInfo(Contact receiverInfo) {
		this.receiverInfo = receiverInfo;
	}

	public String getNote() {
		return note;
	}

	public void setNote(String note) {
		this.note = note;
	}
}