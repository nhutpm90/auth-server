package com.ilogic.microservices.auth.model.selling;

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
public class HubSelling {

	@Id
	@GeneratedValue(strategy = GenerationType.AUTO)
	private Long id;

	private String hubCode;

	@OneToMany(cascade = CascadeType.ALL, fetch = FetchType.LAZY, mappedBy = "hubSelling")
	private List<BoxSelling> boxSellings = new ArrayList<BoxSelling>();

	private Boolean isActive;

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public String getHubCode() {
		return hubCode;
	}

	public void setHubCode(String hubCode) {
		this.hubCode = hubCode;
	}

	public List<BoxSelling> getBoxSellings() {
		return boxSellings;
	}

	public void setBoxSellings(List<BoxSelling> boxSellings) {
		this.boxSellings = boxSellings;
	}

	public Boolean getIsActive() {
		return isActive;
	}

	public void setIsActive(Boolean isActive) {
		this.isActive = isActive;
	}

}