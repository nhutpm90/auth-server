package com.ilogic.microservices.auth.model.offer;

import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;

import com.fasterxml.jackson.annotation.JsonIgnore;

@Entity
public class OfferApplyRange {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private long id;

	private Integer startHour;
	private Integer startMinute;
	
	private Integer endHour;
	private Integer endMinute;

	@ManyToOne
	@JoinColumn(name = "offer_id", nullable = false)
	@JsonIgnore
	private Offer offer;
	
	public long getId() {
		return id;
	}

	public Offer getOffer() {
		return offer;
	}

	public void setOffer(Offer offer) {
		this.offer = offer;
	}

	public Integer getStartHour() {
		return startHour;
	}

	public Integer getStartMinute() {
		return startMinute;
	}

	public Integer getEndHour() {
		return endHour;
	}

	public Integer getEndMinute() {
		return endMinute;
	}

	public void setId(long id) {
		this.id = id;
	}

	public void setStartHour(Integer startHour) {
		this.startHour = startHour;
	}

	public void setStartMinute(Integer startMinute) {
		this.startMinute = startMinute;
	}

	public void setEndHour(Integer endHour) {
		this.endHour = endHour;
	}

	public void setEndMinute(Integer endMinute) {
		this.endMinute = endMinute;
	}
}