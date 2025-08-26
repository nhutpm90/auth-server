package com.ilogic.microservices.auth.model.wrapper;

import java.util.Date;
import java.util.List;

import com.ilogic.microservices.auth.model.operation.OrderTrace;
import com.ilogic.microservices.auth.model.operation.OrderTraceDetail;
import com.ilogic.microservices.auth.model.operation.OrderTraceReason;

public class OrderTraceWrapper {
	
	
	private Long id;
		
	private List<OrderTraceDetail> traceDetails;
	
	private String traceCode;

	private OrderTraceReason reason;
	
	private boolean isClosed;
	
	private String updatedBy;
	
	private String createdBy;
	
	private Date created;
	
	private Date updated;
		
	private String comment;
	
	private OrderWrapper order;
	
	
	public static OrderTraceWrapper wrapOrderTrace(OrderTrace orderTrace) {
		OrderTraceWrapper wrapper = new OrderTraceWrapper();
		wrapper.setId(orderTrace.getId());
		wrapper.setTraceDetails(orderTrace.getOrderTraceDetails());
		wrapper.setTraceCode(orderTrace.getTraceCode());
		wrapper.setComment(orderTrace.getComment());
		wrapper.setReason(orderTrace.getReason());
		wrapper.setClosed(orderTrace.isClosed());
		wrapper.setUpdatedBy(orderTrace.getUpdatedBy());
		wrapper.setCreatedBy(orderTrace.getCreatedBy());
		wrapper.setCreated(orderTrace.getCreated());
		wrapper.setUpdated(orderTrace.getUpdated());
		return wrapper;
	}
	
	public static OrderTraceWrapper wrapOrderTrace(OrderTrace orderTrace, OrderWrapper orderWrapper) {
		OrderTraceWrapper wrapper = wrapOrderTrace(orderTrace);
		wrapper.setOrder(orderWrapper);
		return wrapper;
	}
	
	public OrderTraceWrapper() {
			
	}

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	
	public String getTraceCode() {
		return traceCode;
	}

	public void setTraceCode(String tracingNumber) {
		this.traceCode = tracingNumber;
	}
	public OrderTraceReason getReason() {
		return reason;
	}

	public void setReason(OrderTraceReason reason) {
		this.reason = reason;
	}

	public boolean isClosed() {
		return isClosed;
	}

	public void setClosed(boolean isClosed) {
		this.isClosed = isClosed;
	}

	public String getUpdatedBy() {
		return updatedBy;
	}

	public void setUpdatedBy(String updatedBy) {
		this.updatedBy = updatedBy;
	}

	public String getCreatedBy() {
		return createdBy;
	}

	public void setCreatedBy(String createdBy) {
		this.createdBy = createdBy;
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

	
	public List<OrderTraceDetail> getTraceDetails() {
		return traceDetails;
	}

	public void setTraceDetails(List<OrderTraceDetail> traceDetails) {
		this.traceDetails = traceDetails;
	}

	public String getComment() {
		return comment;
	}

	public void setComment(String comment) {
		this.comment = comment;
	}

	public OrderWrapper getOrder() {
		return order;
	}

	public void setOrder(OrderWrapper orderWrapper) {
		this.order = orderWrapper;
	}

	
}
