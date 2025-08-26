package com.ilogic.microservices.auth.model.pricing;

import javax.persistence.Entity;
import javax.persistence.EnumType;
import javax.persistence.Enumerated;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;

import com.ilogic.microservices.auth.model.order.ParcelDimension;
import com.ilogic.microservices.model.location.WardLevel;

/**
 * Sieu tiet kiem (SEO) pricing rule
 */
@Entity
public class SeoPricingRule {
	/**
	 * MySQL doesn't support sequences.
	 */
	@Id
	@GeneratedValue(strategy = GenerationType.AUTO)
	private Long id;
	
	private String source;
	private String destination;
	
	@Enumerated(EnumType.STRING)
	private MileType mileType;
	@Enumerated(EnumType.STRING)
	private WardLevel wardLevel;
	@Enumerated(EnumType.STRING)
	private ParcelDimension parcelSize;
	
	private Long basePrice = new Long(0);
	private Long pricePerKg = new Long(0);
	private Double factor = new Double(1);	
	
	private String templateName;

	public String getSource() {
		return source;
	}

	public void setSource(String source) {
		this.source = source;
	}

	public String getDestination() {
		return destination;
	}

	public void setDestination(String destination) {
		this.destination = destination;
	}

	public MileType getMileType() {
		return mileType;
	}

	public void setMileType(MileType mileType) {
		this.mileType = mileType;
	}

	public ParcelDimension getParcelSize() {
		return parcelSize;
	}

	public void setParcelSize(ParcelDimension parcelSize) {
		this.parcelSize = parcelSize;
	}

	public Long getBasePrice() {
		return basePrice;
	}

	public void setBasePrice(Long basePrice) {
		this.basePrice = basePrice;
	}

	public Double getFactor() {
		return factor;
	}

	public void setFactor(Double factor) {
		this.factor = factor;
	}

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}	
	
	public WardLevel getWardLevel() {
		return wardLevel;
	}

	public void setWardLevel(WardLevel wardLevel) {
		this.wardLevel = wardLevel;
	}		

	public Long getPricePerKg() {
		return pricePerKg;
	}

	public void setPricePerKg(Long pricePerKg) {
		this.pricePerKg = pricePerKg;
	}

	public String getTemplateName() {
		return templateName;
	}

	public void setTemplateName(String templateName) {
		this.templateName = templateName;
	}
}
