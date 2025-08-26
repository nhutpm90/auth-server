package com.ilogic.microservices.auth.model;

import javax.persistence.Embeddable;
import javax.persistence.EnumType;
import javax.persistence.Enumerated;
import javax.persistence.Transient;

import com.ilogic.microservices.auth.model.order.ParcelDimension;
import com.ilogic.microservices.model.order.OrderStatus;

@Embeddable
public class SubBox {
	@Enumerated(EnumType.STRING)
	private ParcelDimension parcelDimension;

	private String orderCode;
	
	@Enumerated(EnumType.STRING)
	private BoxGoodsStatus boxGoodsStatus;
	
	@Transient
	@Enumerated(EnumType.STRING)
	private OrderStatus orderStatus;

	private SubBox() {
		super();
	}
	
	public SubBox(String orderCode, BoxGoodsStatus boxGoodsStatus) {
		this.setOrderCode(orderCode);
		this.setBoxGoodsStatus(boxGoodsStatus);
	}
	public SubBox(String orderCode, ParcelDimension parcelDimension, BoxGoodsStatus boxGoodsStatus) {
		this(orderCode, boxGoodsStatus);
		this.setParcelDimension(parcelDimension);
	}
	
	public SubBox(String orderCode, ParcelDimension parcelDimension, BoxGoodsStatus boxGoodsStatus, OrderStatus orderStatus) {
		this(orderCode, parcelDimension, boxGoodsStatus);
		this.setOrderStatus(orderStatus);
	}

	public ParcelDimension getParcelDimension() {
		return parcelDimension;
	}

	public void setParcelDimension(ParcelDimension parcelDimension) {
		this.parcelDimension = parcelDimension;
	}

	public String getOrderCode() {
		return orderCode;
	}

	public void setOrderCode(String orderCode) {
		this.orderCode = orderCode;
	}

	public BoxGoodsStatus getBoxGoodsStatus() {
		return boxGoodsStatus;
	}

	public void setBoxGoodsStatus(BoxGoodsStatus boxGoodsStatus) {
		this.boxGoodsStatus = boxGoodsStatus;
	}

	public OrderStatus getOrderStatus() {
		return orderStatus;
	}

	public void setOrderStatus(OrderStatus orderStatus) {
		this.orderStatus = orderStatus;
	}
}
