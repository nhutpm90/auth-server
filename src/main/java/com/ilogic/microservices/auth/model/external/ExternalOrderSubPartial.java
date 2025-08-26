package com.ilogic.microservices.auth.model.external;

import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;

import com.fasterxml.jackson.annotation.JsonIgnore;

@Entity
public class ExternalOrderSubPartial {

	@Id
	@GeneratedValue(strategy = GenerationType.AUTO)
	private Long id;

	private String name;
	private Long quantity;

	@ManyToOne
	@JoinColumn(name = "external_order_partial_id", nullable = false)
	@JsonIgnore
	private ExternalOrderPartial externalOrderPartial;

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public Long getQuantity() {
		return quantity;
	}

	public void setQuantity(Long quantity) {
		this.quantity = quantity;
	}

	public ExternalOrderPartial getExternalOrderPartial() {
		return externalOrderPartial;
	}

	public void setExternalOrderPartial(ExternalOrderPartial externalOrderPartial) {
		this.externalOrderPartial = externalOrderPartial;
	}

}
