package com.ilogic.microservices.auth.model.wrapper;

import com.ilogic.microservices.auth.model.Account;
import com.ilogic.microservices.auth.model.Driver;
import com.ilogic.microservices.auth.model.Vehicle;
import com.ilogic.microservices.auth.model.VehicleType;

public class DriverWrapper {
	
	private String userName;
	private String fullName;
	private String phoneNumber;
	private String imgProfile;
	
	private VehicleType vehicleType;
	private String plateNumber;
	private Double ratingPoint;
	
	public String getUserName() {
		return userName;
	}
	public void setUserName(String userName) {
		this.userName = userName;
	}
	public String getFullName() {
		return fullName;
	}
	public void setFullName(String fullName) {
		this.fullName = fullName;
	}
	public String getPhoneNumber() {
		return phoneNumber;
	}
	public void setPhoneNumber(String phoneNumber) {
		this.phoneNumber = phoneNumber;
	}
	public VehicleType getVehicleType() {
		return vehicleType;
	}
	public void setVehicleType(VehicleType vehicleType) {
		this.vehicleType = vehicleType;
	}
	public String getPlateNumber() {
		return plateNumber;
	}
	public void setPlateNumber(String plateNumber) {
		this.plateNumber = plateNumber;
	}
	
	public static DriverWrapper wrapDriverInfo(Account acct, Driver drv, Vehicle vec) {
		DriverWrapper wrp = new DriverWrapper();
		if (acct != null){
			wrp.setUserName(acct.getUsername());
			wrp.setFullName(acct.getFullName());
			wrp.setPhoneNumber(acct.getPhoneNumber());
			wrp.setImgProfile(acct.getImgProfile());
		}
		
		if (vec != null) {
			wrp.setVehicleType(vec.getVehicleType());
			wrp.setPlateNumber(vec.getPlateNumber());
		}
		wrp.setRatingPoint(acct.getRatingPoint());
		return wrp;
	}
	public String getImgProfile() {
		return imgProfile;
	}
	public void setImgProfile(String imgProfile) {
		this.imgProfile = imgProfile;
	}
	public Double getRatingPoint() {
		return ratingPoint;
	}
	public void setRatingPoint(Double ratingPoint) {
		this.ratingPoint = ratingPoint;
	}
}
