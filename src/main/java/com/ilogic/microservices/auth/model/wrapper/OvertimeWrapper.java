package com.ilogic.microservices.auth.model.wrapper;

import java.util.List;

import com.ilogic.microservices.model.order.OrderType;

public class OvertimeWrapper implements Comparable<OvertimeWrapper> {
	private String serviceName;

	private Long hours;
	private Long fee;
	private Long multiply;

	private Long overtimeHours;
	private Long overtimeFee;
	private String orderCode;
	private String partnerWaybill;
	private BoxTokenWrapper boxToken;

	private OrderType orderType;

	private List<OvertimeWrapperPartial> partials;

	@Override
	public int compareTo(OvertimeWrapper o) {
		return this.getServiceName().compareTo(o.getServiceName());
	}

	public OvertimeWrapper(String orderCode, Long overtimeHours) {
		this.setOrderCode(orderCode);
		this.setOvertimeHours(overtimeHours);
	}

	public OvertimeWrapper(String serviceName, String orderCode, Long overtimeHours) {
		this(orderCode, overtimeHours);
		this.setServiceName(serviceName);
	}

	public OvertimeWrapper(String serviceName, String orderCode, OrderType orderType, String partnerWaybill) {
		this.setServiceName(serviceName);
		this.setOrderCode(orderCode);
		this.setOrderType(orderType);
		this.setPartnerWaybill(partnerWaybill);
	}

	public OvertimeWrapper(Long hours, Long fee, Long multiply) {
		this.setHours(hours);
		this.setFee(fee);
		this.setMultiply(multiply);

		this.setOvertimeHours(hours * multiply);
		this.setOvertimeFee(fee * multiply);
	}

	public OvertimeWrapper(Long hours, Long fee) {
		this.setHours(hours);
		this.setFee(fee);
	}

	public Long getHours() {
		return hours;
	}

	public void setHours(Long hours) {
		this.hours = hours;
	}

	public Long getMultiply() {
		return multiply;
	}

	public void setMultiply(Long multiply) {
		this.multiply = multiply;
	}

	public Long getOvertimeHours() {
		return overtimeHours;
	}

	public void setOvertimeHours(Long overtimeHours) {
		this.overtimeHours = overtimeHours;
	}

	public Long getOvertimeFee() {
		return overtimeFee;
	}

	public void setOvertimeFee(Long overtimeFee) {
		this.overtimeFee = overtimeFee;
	}

	public Long getFee() {
		return fee;
	}

	public void setFee(Long fee) {
		this.fee = fee;
	}

	public String getOrderCode() {
		return orderCode;
	}

	public void setOrderCode(String orderCode) {
		this.orderCode = orderCode;
	}

	public BoxTokenWrapper getBoxToken() {
		return boxToken;
	}

	public void setBoxToken(BoxTokenWrapper boxToken) {
		this.boxToken = boxToken;
	}

	public String getServiceName() {
		return serviceName;
	}

	public void setServiceName(String serviceName) {
		this.serviceName = serviceName;
	}

	public String getPartnerWaybill() {
		return partnerWaybill;
	}

	public void setPartnerWaybill(String partnerWaybill) {
		this.partnerWaybill = partnerWaybill;
	}

	public OrderType getOrderType() {
		return orderType;
	}

	public void setOrderType(OrderType orderType) {
		this.orderType = orderType;
	}

	public List<OvertimeWrapperPartial> getPartials() {
		return partials;
	}

	public void setPartials(List<OvertimeWrapperPartial> partials) {
		this.partials = partials;
	}

}