package com.ilogic.microservices.auth.model.selling;

import java.util.Date;
import java.util.List;

public class OrderDetailWrapper {

	private Long id;

	private String orderCode;

	private Long totalFee;

	private SellingOrderStatus status;

	private Date created;

	private List<ProductWrapper> products;

	private PickupInfoWrapper pickupInfo;

	private PickupTokenWrapper pickupToken;

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public Long getTotalFee() {
		return totalFee;
	}

	public void setTotalFee(Long totalFee) {
		this.totalFee = totalFee;
	}

	public SellingOrderStatus getStatus() {
		return status;
	}

	public void setStatus(SellingOrderStatus status) {
		this.status = status;
	}

	public Date getCreated() {
		return created;
	}

	public void setCreated(Date created) {
		this.created = created;
	}

	public List<ProductWrapper> getProducts() {
		return products;
	}

	public void setProducts(List<ProductWrapper> products) {
		this.products = products;
	}

	public PickupInfoWrapper getPickupInfo() {
		return pickupInfo;
	}

	public void setPickupInfo(PickupInfoWrapper pickupInfo) {
		this.pickupInfo = pickupInfo;
	}

	public PickupTokenWrapper getPickupToken() {
		return pickupToken;
	}

	public void setPickupToken(PickupTokenWrapper pickupToken) {
		this.pickupToken = pickupToken;
	}

	public String getOrderCode() {
		return orderCode;
	}

	public void setOrderCode(String orderCode) {
		this.orderCode = orderCode;
	}

}