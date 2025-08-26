//package com.ilogic.microservices.auth.model.selling;
//
//import java.util.ArrayList;
//import java.util.Date;
//import java.util.List;
//
//import javax.persistence.CascadeType;
//import javax.persistence.Entity;
//import javax.persistence.FetchType;
//import javax.persistence.GeneratedValue;
//import javax.persistence.GenerationType;
//import javax.persistence.Id;
//import javax.persistence.OneToMany;
//
//@Entity
//public class Cart {
//
//	@Id
//	@GeneratedValue(strategy = GenerationType.AUTO)
//	private Long id;
//
//	private Long totalFee;
//
//	private List<Long> paymentIds;
//
//	private Long boxSellingId;
//
//	@OneToMany(cascade = CascadeType.ALL, fetch = FetchType.LAZY, mappedBy = "sellingOrder")
//	private List<SellingOrderDetail> sellingOrderDetails = new ArrayList<SellingOrderDetail>();
//
//	private String createdBy;
//	private String updatedBy;
//
//	private Date created;
//	private Date updated;
//	private Date delivered;
//
//	
//	public Long getId() {
//		return id;
//	}
//
//	public void setId(Long id) {
//		this.id = id;
//	}
//
//	public Long getTotalFee() {
//		return totalFee;
//	}
//
//	public void setTotalFee(Long totalFee) {
//		this.totalFee = totalFee;
//	}
//
//	public List<String> getPaymentIds() {
//		return paymentIds;
//	}
//
//	public void setPaymentIds(List<String> paymentIds) {
//		this.paymentIds = paymentIds;
//	}
//
//	public Long getBoxSellingId() {
//		return boxSellingId;
//	}
//
//	public void setBoxSellingId(Long boxSellingId) {
//		this.boxSellingId = boxSellingId;
//	}
//
//	public List<SellingOrderDetail> getSellingOrderDetails() {
//		return sellingOrderDetails;
//	}
//
//	public void setSellingOrderDetails(List<SellingOrderDetail> sellingOrderDetails) {
//		this.sellingOrderDetails = sellingOrderDetails;
//	}
//
//	public String getCreatedBy() {
//		return createdBy;
//	}
//
//	public void setCreatedBy(String createdBy) {
//		this.createdBy = createdBy;
//	}
//
//	public String getUpdatedBy() {
//		return updatedBy;
//	}
//
//	public void setUpdatedBy(String updatedBy) {
//		this.updatedBy = updatedBy;
//	}
//
//	public Date getCreated() {
//		return created;
//	}
//
//	public void setCreated(Date created) {
//		this.created = created;
//	}
//
//	public Date getUpdated() {
//		return updated;
//	}
//
//	public void setUpdated(Date updated) {
//		this.updated = updated;
//	}
//
//	public Date getDelivered() {
//		return delivered;
//	}
//
//	public void setDelivered(Date delivered) {
//		this.delivered = delivered;
//	}
//
//}