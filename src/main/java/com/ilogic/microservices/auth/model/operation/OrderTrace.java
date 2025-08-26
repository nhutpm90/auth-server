package com.ilogic.microservices.auth.model.operation;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import javax.persistence.CascadeType;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.OneToMany;
import javax.persistence.OneToOne;
import javax.persistence.PostPersist;
import javax.validation.constraints.NotNull;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.ilogic.microservices.auth.model.order.OrderBooking;

@Entity
public class OrderTrace {

	@Id
	@GeneratedValue(strategy = GenerationType.AUTO)
	private Long id;

	@OneToOne(fetch=FetchType.LAZY)
	@NotNull
	private OrderBooking order;

	@OneToMany(fetch=FetchType.LAZY, cascade=CascadeType.ALL)
	private List<OrderTraceDetail> orderTraceDetails;

	@Column(unique=true)
	private String traceCode;
	
	@JsonIgnore
	private OrderTraceReason reason;
	
	@JsonIgnore
	private String comment;
	
	private boolean isClosed;
	@JsonIgnore
	private String updatedBy;
	@JsonIgnore
	private String createdBy;
	@JsonIgnore
	private Date created;
	@JsonIgnore
	private Date updated;

	public OrderTrace() {
		this.isClosed = false;
		this.created = new Date();
		this.orderTraceDetails = new ArrayList<OrderTraceDetail>();
	}

	@PostPersist
	public void updateTracingNumber() {
		this.traceCode = order.getOrderType().toString() + String.valueOf(this.id);
	}
	
	
	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public OrderBooking getOrder() {
		return order;
	}

	public void setOrder(OrderBooking order) {
		this.order = order;
	}

	public String getTraceCode() {
		return traceCode;
	}

	public void setTraceCode(String traceCode) {
		this.traceCode = traceCode;
	}

	public String getUpdatedBy() {
		return updatedBy;
	}

	public void setUpdatedBy(String updatedBy) {
		this.updatedBy = updatedBy;
	}

	public OrderTraceReason getReason() {
		return reason;
	}

	public void setReason(OrderTraceReason reason) {
		this.reason = reason;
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

	public boolean isClosed() {
		return isClosed;
	}

	public void setClosed(boolean isClosed) {
		this.isClosed = isClosed;
	}

	public String getCreatedBy() {
		return createdBy;
	}

	public void setCreatedBy(String createdBy) {
		this.createdBy = createdBy;
	}

	public List<OrderTraceDetail> getOrderTraceDetails() {
		return orderTraceDetails;
	}

	public void setOrderTraceDetails(List<OrderTraceDetail> orderTraceDetails) {
		this.orderTraceDetails = orderTraceDetails;
	}

	public String getComment() {
		return comment;
	}

	public void setComment(String comment) {
		this.comment = comment;
	}

}
