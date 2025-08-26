package com.ilogic.microservices.auth.model;

import java.util.ArrayList;
import java.util.List;

import javax.persistence.CascadeType;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.OneToMany;

@Entity
public class BoxConfig {

	@Id
	@GeneratedValue(strategy = GenerationType.AUTO)
	private Long id;

	private String description;

	@OneToMany(cascade = CascadeType.ALL, fetch = FetchType.LAZY, mappedBy = "boxConfig")
	private List<BoxConfigDetail> boxConfigDetails = new ArrayList<BoxConfigDetail>();

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public String getDescription() {
		return description;
	}

	public void setDescription(String description) {
		this.description = description;
	}

	public List<BoxConfigDetail> getBoxConfigDetails() {
		return boxConfigDetails;
	}

	public void setBoxConfigDetails(List<BoxConfigDetail> boxConfigDetails) {
		this.boxConfigDetails = boxConfigDetails;
	}

}
