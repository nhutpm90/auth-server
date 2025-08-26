package com.ilogic.microservices.auth.model.order;

import javax.persistence.Entity;
import javax.persistence.EnumType;
import javax.persistence.Enumerated;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;

@Entity
public class Parcel {
	@Id
	@GeneratedValue(strategy = GenerationType.AUTO)
	private Long id;
	
	private String parcelId;
		
	@Enumerated(EnumType.STRING)
	private GoodsCategory category;
	
	@Enumerated(EnumType.STRING)
	private ParcelDimension size;
	
	// Unit is cm
	private Long dSize;
	private Long rSize;
	private Long cSize;	
	// Unit is kg
	private Double weight;
	
	private Long dRealSize;
	private Long rRealSize;
	private Long cRealSize;	
	private Double realWeight;
	
	private Boolean highValue = false;
	private Boolean handleWithCare = false;
	private Boolean dangerous = false;
	private Boolean smelling = false;
		
	public GoodsCategory getCategory() {
		return category;
	}

	public void setCategory(GoodsCategory category) {
		this.category = category;
	}
	
	public ParcelDimension getSize() {
		return size;
	}

	public void setSize(ParcelDimension size) {
		this.size = size;
	}

	public Boolean getHighValue() {
		return highValue;
	}

	public void setHighValue(Boolean highValue) {
		this.highValue = highValue;
	}

	public Boolean getHandleWithCare() {
		return handleWithCare;
	}

	public void setHandleWithCare(Boolean handleWithCare) {
		this.handleWithCare = handleWithCare;
	}

	public Boolean getDangerous() {
		return dangerous;
	}

	public void setDangerous(Boolean dangerous) {
		this.dangerous = dangerous;
	}

	public Boolean getSmelling() {
		return smelling;
	}

	public void setSmelling(Boolean smelling) {
		this.smelling = smelling;
	}

	public Long getDSize() {
		return dSize;
	}

	public void setDSize(Long dSize) {
		this.dSize = dSize;
	}

	public Long getRSize() {
		return rSize;
	}

	public void setRSize(Long rSize) {
		this.rSize = rSize;
	}

	public Long getCSize() {
		return cSize;
	}

	public void setCSize(Long cSize) {
		this.cSize = cSize;
	}

	public Double getWeight() {
		return weight;
	}

	public void setWeight(Double weight) {
		this.weight = weight;
	}

	public Long getdRealSize() {
		return dRealSize;
	}

	public void setdRealSize(Long dRealSize) {
		this.dRealSize = dRealSize;
	}

	public Long getrRealSize() {
		return rRealSize;
	}

	public void setrRealSize(Long rRealSize) {
		this.rRealSize = rRealSize;
	}

	public Long getcRealSize() {
		return cRealSize;
	}

	public void setcRealSize(Long cRealSize) {
		this.cRealSize = cRealSize;
	}

	public Double getRealWeight() {
		return realWeight;
	}

	public void setRealWeight(Double realWeight) {
		this.realWeight = realWeight;
	}

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public String getParcelId() {
		return parcelId;
	}

	public void setParcelId(String parcelId) {
		this.parcelId = parcelId;
	}
}
