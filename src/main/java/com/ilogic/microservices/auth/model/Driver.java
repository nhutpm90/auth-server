package com.ilogic.microservices.auth.model;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import javax.persistence.Column;
import javax.persistence.ElementCollection;
import javax.persistence.Entity;
import javax.persistence.EnumType;
import javax.persistence.Enumerated;
import javax.persistence.Id;
import javax.persistence.OneToMany;

import com.fasterxml.jackson.annotation.JsonIgnore;

/**
 * Rider information - extension of Account entity
 */
@Entity
public class Driver {	
	@Id
	@Column(unique = true)
	@JsonIgnore
	private Long id; // Mapping to Account ID
	@Column(unique = true)
	private String driverCode;

	private Date dateOfBirth;
	
	@Enumerated(EnumType.STRING)
	private JobType jobType;
	
	// Personal Identification Number
	private String pin;
	
	private String imgFrontPin;
	private String imgBackPin;
	private String imgFrontDrivingLicence;
	private String imgBackDrivingLicence;
	
	private String imgTttb;
	
	private Long vehicleId;
	
	private String emergencyName;
	private String emergencyPhone;
	@Enumerated(EnumType.STRING)
	private RelationshipType emergencyRelationship;	
	
	public Date getDateOfBirth() {
		return dateOfBirth;
	}

	public void setDateOfBirth(Date dateOfBirth) {
		this.dateOfBirth = dateOfBirth;
	}

	public String getPin() {
		return pin;
	}

	public void setPin(String pin) {
		this.pin = pin;
	}
	
	public JobType getJobType() {
		return jobType;
	}

	public void setJobType(JobType jobType) {
		this.jobType = jobType;
	}

	public String getImgFrontPin() {
		return imgFrontPin;
	}

	public void setImgFrontPin(String imgFrontPin) {
		this.imgFrontPin = imgFrontPin;
	}

	public String getImgBackPin() {
		return imgBackPin;
	}

	public void setImgBackPin(String imgBackPin) {
		this.imgBackPin = imgBackPin;
	}

	public String getImgFrontDrivingLicence() {
		return imgFrontDrivingLicence;
	}

	public void setImgFrontDrivingLicence(String imgFrontDrivingLicence) {
		this.imgFrontDrivingLicence = imgFrontDrivingLicence;
	}

	public String getImgBackDrivingLicence() {
		return imgBackDrivingLicence;
	}

	public void setImgBackDrivingLicence(String imgBackDrivingLicence) {
		this.imgBackDrivingLicence = imgBackDrivingLicence;
	}

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public Long getVehicleId() {
		return vehicleId;
	}

	public void setVehicleId(Long vehicleId) {
		this.vehicleId = vehicleId;
	}

	public String getDriverCode() {
		return driverCode;
	}

	public void setDriverCode(String driverCode) {
		this.driverCode = driverCode;
	}

	public String getEmergencyName() {
		return emergencyName;
	}

	public void setEmergencyName(String emergencyName) {
		this.emergencyName = emergencyName;
	}

	public String getEmergencyPhone() {
		return emergencyPhone;
	}

	public void setEmergencyPhone(String emergencyPhone) {
		this.emergencyPhone = emergencyPhone;
	}

	public RelationshipType getEmergencyRelationship() {
		return emergencyRelationship;
	}

	public void setEmergencyRelationship(RelationshipType emergencyRelationship) {
		this.emergencyRelationship = emergencyRelationship;
	}

	public String getImgTttb() {
		return imgTttb;
	}

	public void setImgTttb(String imgTttb) {
		this.imgTttb = imgTttb;
	}
}
