package com.ilogic.microservices.auth.model.wrapper;

import java.util.List;

import org.springframework.util.StringUtils;

import com.ilogic.microservices.auth.model.Contact;
import com.ilogic.microservices.auth.model.order.OrderBooking;
import com.ilogic.microservices.auth.util.AuthConstant;
import com.ilogic.microservices.model.order.OrderType;

public class OrderBoxWrapper {
	
	private Long orderId;
	
	private String orderCode;
	private String senderAddress;
	private Contact senderInfo;
	private Contact receiverInfo;
	
	private Long firstTransaction;
	private OrderType orderType;	
	
	private String option;
	private String remark;
	
	private String waybillNo;
	
	public OrderBoxWrapper(){		
	}
	public OrderBoxWrapper(OrderBooking ord){
		this.setOrderCode(ord.getOrderCode());
		this.setSenderInfo(ord.getPickupInfo());
		this.setReceiverInfo(ord.getDropOffInfo());
		
		if (!StringUtils.isEmpty(ord.getPickupLocation())) {
			this.setSenderAddress(ord.getPickupLocation().getAddress());
		}		
		
		List<Long> transList = ord.getTransactionList();
		if ((transList != null) && (transList.size() > 0)) {
			this.setFirstTransaction(transList.get(0));
		}
		
		this.setOrderType(ord.getOrderType());
		if (OrderType.isExternalOrderType(ord.getOrderType())){
			this.setOption(AuthConstant.LOST_PARCEL);
		}		
		this.setRemark(ord.getRemark());
		this.setWaybillNo(ord.getPartnerWaybill());
	}
	public String getOrderCode() {
		return orderCode;
	}
	public void setOrderCode(String orderCode) {
		this.orderCode = orderCode;
	}
	public Contact getSenderInfo() {
		return senderInfo;
	}
	public void setSenderInfo(Contact senderInfo) {
		this.senderInfo = senderInfo;
	}
	public String getSenderAddress() {
		return senderAddress;
	}
	public void setSenderAddress(String senderAddress) {
		this.senderAddress = senderAddress;
	}
	public Long getFirstTransaction() {
		return firstTransaction;
	}
	public void setFirstTransaction(Long firstTransaction) {
		this.firstTransaction = firstTransaction;
	}
	public OrderType getOrderType() {
		return orderType;
	}
	public void setOrderType(OrderType orderType) {
		this.orderType = orderType;
	}
	public String getOption() {
		return option;
	}
	public void setOption(String option) {
		this.option = option;
	}
	public String getRemark() {
		return remark;
	}
	public void setRemark(String remark) {
		this.remark = remark;
	}
	public Long getOrderId() {
		return orderId;
	}
	public void setOrderId(Long orderId) {
		this.orderId = orderId;
	}
	public Contact getReceiverInfo() {
		return receiverInfo;
	}
	public void setReceiverInfo(Contact receiverInfo) {
		this.receiverInfo = receiverInfo;
	}
	public String getWaybillNo() {
		return waybillNo;
	}
	public void setWaybillNo(String waybillNo) {
		this.waybillNo = waybillNo;
	}
}
