package com.ilogic.microservices.auth.model.payment;

import java.util.Date;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.EnumType;
import javax.persistence.Enumerated;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.ManyToOne;
import javax.persistence.PrePersist;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.ilogic.microservices.auth.util.StringUtil;

@Entity
public class PaymentTransaction {
	@Id
	@GeneratedValue(strategy = GenerationType.AUTO)
	@JsonIgnore	
	private Long id;
	
	private Long linkedId; // ie Order ID, Hub ID
	private String linkedType; // ie Order, Hub
	private String linkedCode;

	private String type;
	
	private Date tradeDate;
	private Date dueDate;
	
	private String payer; 
	private String payee; 
	
	@Column(nullable = false)
	@Enumerated(EnumType.STRING)
    private PaymentType paymentType; 
		
	@ManyToOne
	private PaymentCode paymentCode;	
    
	@Column(nullable = false)
	@Enumerated(EnumType.STRING)
	private PaymentStatus status;
	
	private String remark;
	
	private String updatedBy; // CS/Operation account
	private Long amount;
	
	// Credit card number  
	private String cardNumber;
	
	private String transactionNo;
	private Integer sequenceNo;
	
	private Long parentTransaction;
	
	@PrePersist
	protected void onCreate() { 
		if (this.getTradeDate() == null) {
			this.setTradeDate(new Date());
		}
	}

	public Date getTradeDate() {
		return tradeDate;
	}

	public void setTradeDate(Date tradeDate) {
		this.tradeDate = tradeDate;
	}
	
	public PaymentCode getPaymentCode() {
		return paymentCode;
	}

	public void setPaymentCode(PaymentCode paymentCode) {
		this.paymentCode = paymentCode;
	}

	public String getRemark() {
		return remark;
	}

	public void setRemark(String remark) {
		this.remark = StringUtil.shortenText(remark);
	}

	public PaymentType getPaymentType() {
		return paymentType;
	}

	public void setPaymentType(PaymentType paymentType) {
		this.paymentType = paymentType;
	}

	public PaymentStatus getStatus() {
		return status;
	}

	public void setStatus(PaymentStatus status) {
		this.status = status;
	}

	public Long getAmount() {
		return amount;
	}

	public void setAmount(Long amount) {
		this.amount = amount;
	}

	public Long getLinkedId() {
		return linkedId;
	}

	public void setLinkedId(Long linkedId) {
		this.linkedId = linkedId;
	}

	public String getCardNumber() {
		return cardNumber;
	}

	public void setCardNumber(String cardNumber) {
		this.cardNumber = cardNumber;
	}

	public String getLinkedType() {
		return linkedType;
	}

	public void setLinkedType(String linkedType) {
		this.linkedType = linkedType;
	}

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public String getUpdatedBy() {
		return updatedBy;
	}

	public void setUpdatedBy(String updatedBy) {
		this.updatedBy = updatedBy;
	}

	public Date getDueDate() {
		return dueDate;
	}

	public void setDueDate(Date dueDate) {
		this.dueDate = dueDate;
	}

	public String getPayer() {
		return payer;
	}

	public void setPayer(String payer) {
		this.payer = payer;
	}

	public String getLinkedCode() {
		return linkedCode;
	}

	public void setLinkedCode(String linkedCode) {
		this.linkedCode = linkedCode;
	}

	public String getPayee() {
		return payee;
	}

	public void setPayee(String payee) {
		this.payee = payee;
	}

	public Long getParentTransaction() {
		return parentTransaction;
	}

	public void setParentTransaction(Long parentTransaction) {
		this.parentTransaction = parentTransaction;
	}

	public String getType() {
		return type;
	}

	public void setType(String type) {
		this.type = type;
	}

	public String getTransactionNo() {
		return transactionNo;
	}

	public void setTransactionNo(String transactionNo) {
		this.transactionNo = transactionNo;
	}

	public Integer getSequenceNo() {
		return sequenceNo;
	}

	public void setSequenceNo(Integer sequenceNo) {
		this.sequenceNo = sequenceNo;
	}

}
