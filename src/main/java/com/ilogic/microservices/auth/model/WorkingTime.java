package com.ilogic.microservices.auth.model;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;

@Entity
public class WorkingTime {
	@Id
	@GeneratedValue(strategy = GenerationType.AUTO)
	private Long id;
	
	@Column(unique = true)
	private String name;
	
	private Long fromHour;
	private Long toHour;
	
	public Long getFromHour() {
		return fromHour;
	}
	public void setFromHour(Long fromHour) {
		this.fromHour = fromHour;
	}
	public Long getToHour() {
		return toHour;
	}
	public void setToHour(Long toHour) {
		this.toHour = toHour;
	}
	public String getName() {
		return name;
	}
	public void setName(String name) {
		this.name = name;
	}
	public Long getId() {
		return id;
	}
	public void setId(Long id) {
		this.id = id;
	}
}
