package com.ilogic.microservices.auth.model.selling;

import java.util.Date;

import com.ilogic.microservices.auth.model.BoxGoodsStatus;

public class BoxSellingWrapper {

	private Long id;

	private Long boxId;
	private String boxCode;

	private Long productId;

	private BoxGoodsStatus boxGoodsStatus;

	private Date updated;

	private Boolean isActive;

	private String dropOffToken;
	private Date dropOffTokenCreated;

	private SellingOrderWrapper sellingOrder;

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public Long getBoxId() {
		return boxId;
	}

	public void setBoxId(Long boxId) {
		this.boxId = boxId;
	}

	public Long getProductId() {
		return productId;
	}

	public void setProductId(Long productId) {
		this.productId = productId;
	}

	public BoxGoodsStatus getBoxGoodsStatus() {
		return boxGoodsStatus;
	}

	public void setBoxGoodsStatus(BoxGoodsStatus boxGoodsStatus) {
		this.boxGoodsStatus = boxGoodsStatus;
	}

	public Date getUpdated() {
		return updated;
	}

	public void setUpdated(Date updated) {
		this.updated = updated;
	}

	public Boolean getIsActive() {
		return isActive;
	}

	public void setIsActive(Boolean isActive) {
		this.isActive = isActive;
	}

	public String getDropOffToken() {
		return dropOffToken;
	}

	public void setDropOffToken(String dropOffToken) {
		this.dropOffToken = dropOffToken;
	}

	public Date getDropOffTokenCreated() {
		return dropOffTokenCreated;
	}

	public void setDropOffTokenCreated(Date dropOffTokenCreated) {
		this.dropOffTokenCreated = dropOffTokenCreated;
	}

	public SellingOrderWrapper getSellingOrder() {
		return sellingOrder;
	}

	public void setSellingOrder(SellingOrderWrapper sellingOrder) {
		this.sellingOrder = sellingOrder;
	}

	public String getBoxCode() {
		return boxCode;
	}

	public void setBoxCode(String boxCode) {
		this.boxCode = boxCode;
	}

}