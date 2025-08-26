package com.ilogic.microservices.auth.model.wrapper;

import com.ilogic.microservices.auth.model.BoxGoodsStatus;
import com.ilogic.microservices.auth.model.SubBox;
import com.ilogic.microservices.auth.model.order.ParcelDimension;
import com.ilogic.microservices.model.order.OrderStatus;

public class SubBoxWrapper {
	private String orderCode;
	private ParcelDimension parcelDimension;
	private BoxGoodsStatus boxGoodStatus;
	private OrderStatus orderStatus;
	private String token;	
	
	private String waybill;
	
	public SubBoxWrapper(SubBox subBox) {
		this.orderCode = subBox.getOrderCode();
		this.setParcelDimension(subBox.getParcelDimension());
		this.boxGoodStatus = subBox.getBoxGoodsStatus();
		if(subBox.getOrderStatus()!=null) {
			this.setOrderStatus(subBox.getOrderStatus());
		}
		
	}
	public String getOrderCode() {
		return orderCode;
	}
	public void setOrderCode(String orderCode) {
		this.orderCode = orderCode;
	}
	
	public BoxGoodsStatus getBoxGoodStatus() {
		return boxGoodStatus;
	}
	public void setBoxGoodStatus(BoxGoodsStatus boxGoodStatus) {
		this.boxGoodStatus = boxGoodStatus;
	}
	public OrderStatus getOrderStatus() {
		return orderStatus;
	}
	public void setOrderStatus(OrderStatus orderStatus) {
		this.orderStatus = orderStatus;
	}
	public ParcelDimension getParcelDimension() {
		return parcelDimension;
	}
	public void setParcelDimension(ParcelDimension parcelDimension) {
		this.parcelDimension = parcelDimension;
	}
	public String getToken() {
		return token;
	}
	public void setToken(String token) {
		this.token = token;
	}
	public String getWaybill() {
		return waybill;
	}
	public void setWaybill(String waybill) {
		this.waybill = waybill;
	}
}
