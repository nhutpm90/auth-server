package com.ilogic.microservices.auth.model.report;

import java.util.Date;
import java.util.List;

import com.ilogic.microservices.auth.model.BoxSize;
import com.ilogic.microservices.auth.model.operation.OrderReport;
import com.ilogic.microservices.auth.model.order.OrderBooking;
import com.ilogic.microservices.auth.model.order.Parcel;
import com.ilogic.microservices.auth.model.payment.PaymentType;
import com.ilogic.microservices.model.order.OrderStatus;
import com.ilogic.microservices.model.order.OrderType;

public class LockerReport {
	private String orderCode;
	private Date createdDate;
	private OrderReport report; 
	private OrderType orderType;
	private String pickupHubCode;
	private String dropoffHubCode;
	private OrderStatus orderStatus;
	private PaymentType paymentType;
	private Long discount;
	private Long totalFee;	
	
	private Parcel parcel;
	private BoxSize boxSize;
	
	public LockerReport(OrderBooking ord, OrderReport rpt, List<Parcel> parcels, BoxSize boxSize){
		this.setReport(rpt);
		this.setOrderCode(ord.getOrderCode());
		this.setCreatedDate(ord.getCreated());
		this.setOrderType(ord.getOrderType());
		this.setPickupHubCode(ord.getPickupHubCode());
		this.setDropoffHubCode(ord.getDropOffHubCode());
		this.setOrderStatus(ord.getOrderStatus());
		this.setPaymentType(ord.getPaymentType());
		this.setDiscount(ord.getDiscount());
		this.setTotalFee(ord.getTotalFee());
		if (boxSize != null) {
			this.setBoxSize(boxSize);
		}
		if (parcels != null && parcels.size() > 0) {
			this.setParcel(parcels.get(0));
		}
	}
	
	public String getOrderCode() {
		return orderCode;
	}
	public void setOrderCode(String orderCode) {
		this.orderCode = orderCode;
	}
	public Date getCreatedDate() {
		return createdDate;
	}
	public void setCreatedDate(Date createdDate) {
		this.createdDate = createdDate;
	}
	
	public OrderReport getReport() {
		return report;
	}
	public void setReport(OrderReport report) {
		this.report = report;
	}
	public OrderType getOrderType() {
		return orderType;
	}
	public void setOrderType(OrderType orderType) {
		this.orderType = orderType;
	}
	public OrderStatus getOrderStatus() {
		return orderStatus;
	}
	public void setOrderStatus(OrderStatus orderStatus) {
		this.orderStatus = orderStatus;
	}
	public PaymentType getPaymentType() {
		return paymentType;
	}
	public void setPaymentType(PaymentType paymentType) {
		this.paymentType = paymentType;
	}
	public Long getDiscount() {
		return discount;
	}
	public void setDiscount(Long discount) {
		this.discount = discount;
	}
	public Long getTotalFee() {
		return totalFee;
	}
	public void setTotalFee(Long totalFee) {
		this.totalFee = totalFee;
	}

	public String getPickupHubCode() {
		return pickupHubCode;
	}

	public void setPickupHubCode(String pickupHubCode) {
		this.pickupHubCode = pickupHubCode;
	}

	public String getDropoffHubCode() {
		return dropoffHubCode;
	}

	public void setDropoffHubCode(String dropoffHubCode) {
		this.dropoffHubCode = dropoffHubCode;
	}

	public Parcel getParcel() {
		return parcel;
	}

	public void setParcel(Parcel parcel) {
		this.parcel = parcel;
	}

	public BoxSize getBoxSize() {
		return boxSize;
	}

	public void setBoxSize(BoxSize boxSize) {
		this.boxSize = boxSize;
	}
}
