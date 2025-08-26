package com.ilogic.microservices.auth.model.offer;

import java.util.Collection;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

import javax.persistence.CascadeType;
import javax.persistence.Entity;
import javax.persistence.EnumType;
import javax.persistence.Enumerated;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.ManyToMany;
import javax.persistence.PrePersist;
import javax.persistence.PreUpdate;

import com.ilogic.microservices.auth.model.OfferCampaignStatus;

@Entity
public class OfferCampaign {
	@Id
	@GeneratedValue(strategy = GenerationType.AUTO)
	private Long id;
	
	private String name;
	private String description;
	
	private Long totalBudget;
	private Long usedBudget;
	
	private Date validStartDate;
	private Date validEndDate;
	
	private Date created;
	private Date updated;
	private String updatedBy;
	
	@Enumerated(EnumType.STRING)
	private OfferCampaignStatus status;
	
	@ManyToMany(cascade = CascadeType.ALL)
	private Map<String,Offer> offerMap = new HashMap<String, Offer>();
	
	@PrePersist
	protected void onCreate() {
		this.setCreated(new Date());
		this.setUpdated(new Date());
	}

	@PreUpdate
	protected void onUpdate() {
		this.setUpdated(new Date());
	}

	public Long getTotalBudget() {
		return totalBudget;
	}

	public void setTotalBudget(Long totalBudget) {
		this.totalBudget = totalBudget;
	}

	public Long getUsedBudget() {
		return usedBudget;
	}

	public void setUsedBudget(Long usedBudget) {
		this.usedBudget = usedBudget;
	}
	
	public Offer addOffer(Offer offer) {
		return offerMap.put(offer.getOfferCode(), offer);
	}
	
	public boolean removeOffer(Offer offer) {
		return offerMap.remove(offer.getOfferCode(), offer);
	}
	
	public Collection<Offer> getOffers(){
		return offerMap.values();
	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public String getDescription() {
		return description;
	}

	public void setDescription(String description) {
		this.description = description;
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

	public String getUpdatedBy() {
		return updatedBy;
	}

	public void setUpdatedBy(String updatedBy) {
		this.updatedBy = updatedBy;
	}

	public OfferCampaignStatus getStatus() {
		return status;
	}

	public void setStatus(OfferCampaignStatus status) {
		this.status = status;
	}

	public Date getValidStartDate() {
		return validStartDate;
	}

	public void setValidStartDate(Date validStartDate) {
		this.validStartDate = validStartDate;
	}

	public Date getValidEndDate() {
		return validEndDate;
	}

	public void setValidEndDate(Date validEndDate) {
		this.validEndDate = validEndDate;
	}

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}
}
