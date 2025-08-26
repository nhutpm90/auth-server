package com.ilogic.microservices.auth.model;

import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;

import com.fasterxml.jackson.annotation.JsonIgnore;

@Entity
public class BoxConfigDetail {

	@Id
	@GeneratedValue(strategy = GenerationType.AUTO)
	private Long id;

	private String adderName;

	private Long quantity;

	private Long priority;

	@ManyToOne
	@JoinColumn(name = "box_config_id", nullable = false)
	@JsonIgnore
	private BoxConfig boxConfig;

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public String getAdderName() {
		return adderName;
	}

	public void setAdderName(String adderName) {
		this.adderName = adderName;
	}

	public Long getQuantity() {
		return quantity;
	}

	public void setQuantity(Long quantity) {
		this.quantity = quantity;
	}

	public Long getPriority() {
		return priority;
	}

	public void setPriority(Long priority) {
		this.priority = priority;
	}

	public BoxConfig getBoxConfig() {
		return boxConfig;
	}

	public void setBoxConfig(BoxConfig boxConfig) {
		this.boxConfig = boxConfig;
	}

}
