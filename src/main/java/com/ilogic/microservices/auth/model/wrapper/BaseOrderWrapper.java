package com.ilogic.microservices.auth.model.wrapper;

import java.util.Date;
import com.ilogic.microservices.auth.model.Contact;
import com.ilogic.microservices.auth.model.order.GoodsCategory;
import com.ilogic.microservices.auth.model.order.OrderBooking;
import com.ilogic.microservices.auth.model.payment.PaymentType;
import com.ilogic.microservices.auth.model.route.Location;
import com.ilogic.microservices.model.order.OrderStatus;
import com.ilogic.microservices.model.order.OrderType;

public class BaseOrderWrapper {	
	private Date created;
	private Date updated;
	private Long id;
	private String orderCode;
	private OrderStatus orderStatus;
	private OrderType orderType;
	private GoodsCategory goodsCategory;
	private PaymentType paymentType;
	
	private Long totalFee;
	private Long codAmount;
	private Long cashAdvancedAmount;
	private Long discount;
	private String offerCode;
	private Date preferredPickupTime;
	private String remark;
	
	private String route;
	private String pickupHubCode;
	private Location pickupLocation;
	private Contact pickupInfo;
	private String dropOffHubCode;
	private Location dropOffLocation;
	private Contact dropOffInfo;
	
	private String partnerWaybill;
	
	public BaseOrderWrapper(OrderBooking order) {		
		this.setCreated(order.getCreated());
		this.setUpdated(order.getUpdated());
		this.setId(order.getId());
		this.setOrderCode(order.getOrderCode());	
		this.setOrderStatus(order.getOrderStatus());
		this.setOrderType(order.getOrderType());
		this.setGoodsCategory(order.getParcels().get(0).getCategory());
		
		this.setPaymentType(order.getPaymentType());
		
		this.setTotalFee(order.getTotalFee());
		this.setCodAmount(order.getCodAmount());
		this.setCashAdvancedAmount(order.getCashAdvancedAmount());
		this.setDiscount(order.getDiscount());	
		this.setOfferCode(order.getOfferCode());
		this.setPreferredPickupTime(order.getPreferredPickupTime());
		this.setRemark(order.getRemark());		
		
		this.setRoute(order.getRoute());
		this.setPickupHubCode(order.getPickupHubCode());
		this.setPickupLocation(order.getPickupLocation());
		this.setPickupInfo(order.getPickupInfo());
		this.setDropOffHubCode(order.getDropOffHubCode());
		this.setDropOffInfo(order.getDropOffInfo());
		this.setDropOffLocation(order.getDropOffLocation());	
		
		this.setPartnerWaybill(order.getPartnerWaybill());
	}

	public String getRemark() {
		return remark;
	}

	public void setRemark(String remark) {
		this.remark = remark;
	}
	
	public String getOrderCode() {
		return orderCode;
	}
	public void setOrderCode(String orderCode) {
		this.orderCode = orderCode;
	}
	public String getRoute() {
		return route;
	}
	public void setRoute(String route) {
		this.route = route;
	}
	public PaymentType getPaymentType() {
		return paymentType;
	}
	public void setPaymentType(PaymentType paymentType) {
		this.paymentType = paymentType;
	}

	public Long getTotalFee() {
		return totalFee;
	}

	public void setTotalFee(Long totalFee) {
		this.totalFee = totalFee;
	}

	public Long getDiscount() {
		return discount;
	}

	public void setDiscount(Long discount) {
		this.discount = discount;
	}
	
	public Location getPickupLocation() {
		return pickupLocation;
	}

	public void setPickupLocation(Location pickupLocation) {
		this.pickupLocation = pickupLocation;
	}
	
	public Location getDropOffLocation() {
		return dropOffLocation;
	}

	public void setDropOffLocation(Location dropOffLocation) {
		this.dropOffLocation = dropOffLocation;
	}

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}
	
	public Contact getPickupInfo() {
		return pickupInfo;
	}

	public void setPickupInfo(Contact pickupInfo) {
		this.pickupInfo = pickupInfo;
	}

	public Contact getDropOffInfo() {
		return dropOffInfo;
	}

	public void setDropOffInfo(Contact dropOffInfo) {
		this.dropOffInfo = dropOffInfo;
	}

	public OrderStatus getOrderStatus() {
		return orderStatus;
	}

	public void setOrderStatus(OrderStatus orderStatus) {
		this.orderStatus = orderStatus;
	}

	public Long getCodAmount() {
		return codAmount;
	}

	public void setCodAmount(Long codAmount) {
		this.codAmount = codAmount;
	}


	public OrderType getOrderType() {
		return orderType;
	}

	public void setOrderType(OrderType orderType) {
		this.orderType = orderType;
	}
	public Long getCashAdvancedAmount() {
		return cashAdvancedAmount;
	}

	public void setCashAdvancedAmount(Long cashAdvancedAmount) {
		this.cashAdvancedAmount = cashAdvancedAmount;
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

	public String getPickupHubCode() {
		return pickupHubCode;
	}

	public void setPickupHubCode(String pickupHubCode) {
		this.pickupHubCode = pickupHubCode;
	}

	public String getDropOffHubCode() {
		return dropOffHubCode;
	}

	public void setDropOffHubCode(String dropOffHubCode) {
		this.dropOffHubCode = dropOffHubCode;
	}

	public GoodsCategory getGoodsCategory() {
		return goodsCategory;
	}

	public void setGoodsCategory(GoodsCategory goodsCategory) {
		this.goodsCategory = goodsCategory;
	}

	public Date getPreferredPickupTime() {
		return preferredPickupTime;
	}

	public void setPreferredPickupTime(Date preferredPickupTime) {
		this.preferredPickupTime = preferredPickupTime;
	}

	public String getOfferCode() {
		return offerCode;
	}

	public void setOfferCode(String offerCode) {
		this.offerCode = offerCode;
	}

	public String getPartnerWaybill() {
		return partnerWaybill;
	}

	public void setPartnerWaybill(String partnerWaybill) {
		this.partnerWaybill = partnerWaybill;
	}
}
