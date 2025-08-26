package com.ilogic.microservices.auth.model;

import javax.persistence.Entity;
import javax.persistence.EnumType;
import javax.persistence.Enumerated;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;

import com.fasterxml.jackson.annotation.JsonIgnore;

@Entity
public class Vehicle {
	@Id
	@GeneratedValue(strategy = GenerationType.AUTO)
	@JsonIgnore
	private Long id;
	
	private String vehicleCode;
	
	@Enumerated(EnumType.STRING)
	private VehicleType vehicleType;
	@Enumerated(EnumType.STRING)
	private Capacity capacity;	
	
	private String plateNumber;	
	
	private String imgFrontRegistrationCard;
	private String imgBackRegistrationCard;
	private String imgPlateNumber;
	private String imgVehicle;
	
	private Boolean ilogicProperty = false;
	private String managedBy; // iLogic hub/office code	

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}
	
	public VehicleType getVehicleType() {
		return vehicleType;
	}

	public void setVehicleType(VehicleType vehicleType) {
		this.vehicleType = vehicleType;
	}

	public Capacity getCapacity() {
		return capacity;
	}

	public void setCapacity(Capacity capacity) {
		this.capacity = capacity;
	}

	public String getImgFrontRegistrationCard() {
		return imgFrontRegistrationCard;
	}

	public void setImgFrontRegistrationCard(String imgFrontRegistrationCard) {
		this.imgFrontRegistrationCard = imgFrontRegistrationCard;
	}

	public String getImgPlateNumber() {
		return imgPlateNumber;
	}

	public void setImgPlateNumber(String imgPlateNumber) {
		this.imgPlateNumber = imgPlateNumber;
	}

	public String getImgBackRegistrationCard() {
		return imgBackRegistrationCard;
	}

	public void setImgBackRegistrationCard(String imgBackRegistrationCard) {
		this.imgBackRegistrationCard = imgBackRegistrationCard;
	}

	public String getImgVehicle() {
		return imgVehicle;
	}

	public void setImgVehicle(String imgVehicle) {
		this.imgVehicle = imgVehicle;
	}

	public String getPlateNumber() {
		return plateNumber;
	}

	public void setPlateNumber(String plateNumber) {
		this.plateNumber = plateNumber;
	}

	public Boolean getIlogicProperty() {
		return ilogicProperty;
	}

	public void setIlogicProperty(Boolean ilogicProperty) {
		this.ilogicProperty = ilogicProperty;
	}

	public String getVehicleCode() {
		return vehicleCode;
	}

	public void setVehicleCode(String vehicleCode) {
		this.vehicleCode = vehicleCode;
	}

	public String getManagedBy() {
		return managedBy;
	}

	public void setManagedBy(String managedBy) {
		this.managedBy = managedBy;
	}
}
