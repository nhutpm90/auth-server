package com.ilogic.microservices.auth.model.selling;

import java.util.Date;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.EnumType;
import javax.persistence.Enumerated;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.ilogic.microservices.auth.model.BoxGoodsStatus;

@Entity
public class BoxSelling {

	@Id
	@GeneratedValue(strategy = GenerationType.AUTO)
	private Long id;

	@Column(unique = true)
	private Long boxId;

	private Long productId;

	@Column(nullable = false)
	@Enumerated(EnumType.STRING)
	private BoxGoodsStatus boxGoodsStatus;

	private Date updated;

	private Boolean isActive;

	@ManyToOne
	@JoinColumn(name = "hub_selling_id", nullable = false)
	@JsonIgnore
	private HubSelling hubSelling;

	private String dropOffToken;
	private Date dropOffTokenCreated;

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

	public Boolean getIsActive() {
		return isActive;
	}

	public void setIsActive(Boolean isActive) {
		this.isActive = isActive;
	}

	public HubSelling getHubSelling() {
		return hubSelling;
	}

	public void setHubSelling(HubSelling hubSelling) {
		this.hubSelling = hubSelling;
	}

	public Date getUpdated() {
		return updated;
	}

	public void setUpdated(Date updated) {
		this.updated = updated;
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
}