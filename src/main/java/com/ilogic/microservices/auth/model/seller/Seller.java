package com.ilogic.microservices.auth.model.seller;

import java.util.ArrayList;
import java.util.List;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.EnumType;
import javax.persistence.Enumerated;
import javax.persistence.FetchType;
import javax.persistence.Id;
import javax.persistence.OneToMany;

/**
 * Seller information - extension of Account entity
 */
@Entity
public class Seller {	
	@Id
	@Column(unique = true)
	private Long id; // Mapping to Account ID
	@Column(unique = true)
	private String code;
	
	@OneToMany(fetch = FetchType.LAZY)
	private List<Warehouse> warehouse = new ArrayList<Warehouse>();
	
	@Enumerated(EnumType.STRING)
	private ControlScheduleType controlSchedule;
	
	@Enumerated(EnumType.STRING)
	private ReturnScheduleType innerCityReturnSchedule;
	@Enumerated(EnumType.STRING)
	private ReturnScheduleType innerZoneReturnSchedule;
	@Enumerated(EnumType.STRING)
	private ReturnScheduleType interZoneReturnSchedule;
	
	public String getCode() {
		return code;
	}
	public void setCode(String code) {
		this.code = code;
	}
	public ReturnScheduleType getInnerCityReturnSchedule() {
		return innerCityReturnSchedule;
	}
	public void setInnerCityReturnSchedule(ReturnScheduleType innerCityReturnSchedule) {
		this.innerCityReturnSchedule = innerCityReturnSchedule;
	}
	public ReturnScheduleType getInnerZoneReturnSchedule() {
		return innerZoneReturnSchedule;
	}
	public void setInnerZoneReturnSchedule(ReturnScheduleType innerZoneReturnSchedule) {
		this.innerZoneReturnSchedule = innerZoneReturnSchedule;
	}
	public ReturnScheduleType getInterZoneReturnSchedule() {
		return interZoneReturnSchedule;
	}
	public void setInterZoneReturnSchedule(ReturnScheduleType interZoneReturnSchedule) {
		this.interZoneReturnSchedule = interZoneReturnSchedule;
	}
	public ControlScheduleType getControlSchedule() {
		return controlSchedule;
	}
	public void setControlSchedule(ControlScheduleType controlSchedule) {
		this.controlSchedule = controlSchedule;
	}
	public Long getId() {
		return id;
	}
	public void setId(Long id) {
		this.id = id;
	}
	public List<Warehouse> getWarehouse() {
		return warehouse;
	}
	public void setWarehouse(List<Warehouse> warehouse) {
		this.warehouse = warehouse;
	}
	
	public List<Warehouse> addWarehouse(Warehouse warehouse) {
		this.warehouse.add(warehouse);
		return this.warehouse;
	}
	
	public List<Warehouse> removeWarehouse(Warehouse warehouse) {
		this.warehouse.remove(warehouse);
		return this.warehouse;
	}

}
