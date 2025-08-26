package com.ilogic.microservices.auth.model.payment;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;

import com.fasterxml.jackson.annotation.JsonIgnore;

@Entity
public class VisaInfo {
	
	@Id
	@GeneratedValue(strategy = GenerationType.AUTO)
	@JsonIgnore
	private Long id;
	
	// Usually 16-digit number
	@Column(nullable = false)
	private String cardNumber;
	
	@Column(nullable = false)
	private String expired;
	
	// Card Verification Value
	// 3-4 digit number
	@Column(nullable = false)
	private Long cvv; 
	
	// TODO: Will consider about Country and Zip Code

	public String getCardNumber() {
		return cardNumber;
	}

	public void setCardNumber(String cardNumber) {
		this.cardNumber = cardNumber;
	}

	public String getExpired() {
		return expired;
	}

	public void setExpired(String expired) {
		this.expired = expired;
	}

	public Long getCvv() {
		return cvv;
	}

	public void setCvv(Long cvv) {
		this.cvv = cvv;
	}

}
