package com.ilogic.microservices.auth.model.external.wrapper;

import com.ilogic.microservices.auth.model.order.ParcelDimension;
import com.ilogic.microservices.model.order.OrderType;

public class ExternalInstantBoxBookingWrapper {
	
	private String orderCode;
	private Long boxId;
	private String boxCode;

	private String consigneePhone;
	private String consigneeEmail;

	private OrderType orderType;
	private ParcelDimension orderSize;
	
	private Long totalFee;
	
	private String secretKey;
	
	public String getOrderCode() {
		return orderCode;
	}
	public void setOrderCode(String orderCode) {
		this.orderCode = orderCode;
	}
	public Long getBoxId() {
		return boxId;
	}
	public void setBoxId(Long boxId) {
		this.boxId = boxId;
	}
	public String getBoxCode() {
		return boxCode;
	}
	public void setBoxCode(String boxCode) {
		this.boxCode = boxCode;
	}
	public String getConsigneePhone() {
		return consigneePhone;
	}
	public void setConsigneePhone(String consigneePhone) {
		this.consigneePhone = consigneePhone;
	}
	public String getConsigneeEmail() {
		return consigneeEmail;
	}
	public void setConsigneeEmail(String consigneeEmail) {
		this.consigneeEmail = consigneeEmail;
	}
	public OrderType getOrderType() {
		return orderType;
	}
	public void setOrderType(OrderType orderType) {
		this.orderType = orderType;
	}
	public ParcelDimension getOrderSize() {
		return orderSize;
	}
	public void setOrderSize(ParcelDimension orderSize) {
		this.orderSize = orderSize;
	}
	public Long getTotalFee() {
		return totalFee;
	}
	public void setTotalFee(Long totalFee) {
		this.totalFee = totalFee;
	}
	public String getSecretKey() {
		return secretKey;
	}
	public void setSecretKey(String secretKey) {
		this.secretKey = secretKey;
	}
	
}
