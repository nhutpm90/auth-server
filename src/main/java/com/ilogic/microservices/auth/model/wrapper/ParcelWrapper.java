package com.ilogic.microservices.auth.model.wrapper;

import com.ilogic.microservices.auth.model.order.GoodsCategory;
import com.ilogic.microservices.auth.model.order.Parcel;
import com.ilogic.microservices.auth.model.order.ParcelDimension;

public class ParcelWrapper {
	private Long id;
	private GoodsCategory category;	
	private ParcelDimension size;
	// Unit is cm
	private Long dSize;
	private Long rSize;
	private Long cSize;	
	// Unit is kg
	private Double weight;
	
	// Unit is cm
	private Long dRealSize;
	private Long rRealSize;
	private Long cRealSize;	
	// Unit is kg
	private Double realWeight;
	
	// Default constructor for deserialization
	public ParcelWrapper(){}
	
	public ParcelWrapper(GoodsCategory category, ParcelDimension size) {
		this.setCategory(category);
		this.setSize(size);
	}
	public ParcelWrapper(GoodsCategory category, ParcelDimension size,
		Long dSize, Long rSize, Long cSize, Double weight) {
		this(category, size);
		this.setdSize(dSize);
		this.setrSize(rSize);
		this.setcSize(cSize);
		this.setWeight(weight);
	}
	
	public ParcelWrapper(Parcel p) {
		this(p.getCategory(), p.getSize(), p.getDSize(), p.getRSize(), p.getCSize(), p.getWeight());
		this.setId(p.getId());
		this.setdRealSize(p.getdRealSize());
		this.setrRealSize(p.getrRealSize());
		this.setcRealSize(p.getcRealSize());
		this.setRealWeight(p.getRealWeight());
	}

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

	public Long getdSize() {
		return dSize;
	}

	public void setdSize(Long dSize) {
		this.dSize = dSize;
	}

	public Long getrSize() {
		return rSize;
	}

	public void setrSize(Long rSize) {
		this.rSize = rSize;
	}

	public Long getcSize() {
		return cSize;
	}

	public void setcSize(Long cSize) {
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
}
