package com.ilogic.microservices.auth.model.order;

import java.util.Date;

import javax.persistence.Entity;
import javax.persistence.EnumType;
import javax.persistence.Enumerated;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.ManyToOne;
import javax.persistence.PreUpdate;

import com.ilogic.microservices.auth.model.Contact;
import com.ilogic.microservices.auth.model.Role;
import com.ilogic.microservices.auth.model.pricing.MileType;
import com.ilogic.microservices.auth.model.route.Location;

@Entity
public class MileInfo {
	@Id
	@GeneratedValue(strategy = GenerationType.AUTO)
	private Long id;
	
	@Enumerated(EnumType.STRING)
	private MileType mileType;
	@Enumerated(EnumType.STRING)
	private MileStatus mileStatus;
	
	private String route;
	private String pickupHubCode;
	private String dropoffHubCode;
	
	private String bagSrcProvince;
	private String bagDesProvince;
	private String bagCode;
	@ManyToOne
	private Location pickupLocation;
	@ManyToOne
	private Contact pickupInfo;
	@ManyToOne
	private Location dropoffLocation;
	@ManyToOne
	private Contact dropoffInfo;
	private Boolean busDropoff = false;
	
	private String assignee;
	private Role assigneeRole;
	// Only applied for shared-economy driver
	private Long shipperEarning = new Long(0); 
	private Double distance = new Double(0);
	
	private String partner;
	private Long routeId;
	
	private String remark;
	
	private Date updated;
	private String updatedBy;	

	@PreUpdate
	protected void onUpdate() {
		this.setUpdated(new Date());
	}

	public MileType getMileType() {
		return mileType;
	}

	public void setMileType(MileType mileType) {
		this.mileType = mileType;
	}

	public Location getPickupLocation() {
		return pickupLocation;
	}
	
	public void setPickupLocation(Location pickupLocation) {
		this.pickupLocation = pickupLocation;
	}

	public Location getDropoffLocation() {
		return dropoffLocation;
	}

	public void setDropoffLocation(Location dropoffLocation) {
		this.dropoffLocation = dropoffLocation;
	}

	public String getAssignee() {
		return assignee;
	}

	public void setAssignee(String assignee) {
		this.assignee = assignee;
	}

	public Long getShipperEarning() {
		return shipperEarning;
	}

	public void setShipperEarning(Long shipperEarning) {
		this.shipperEarning = shipperEarning;
	}

	public Double getDistance() {
		return distance;
	}

	public void setDistance(Double distance) {
		this.distance = distance;
	}

	public String getDropoffHubCode() {
		return dropoffHubCode;
	}

	public void setDropoffHubCode(String dropoffHubCode) {
		this.dropoffHubCode = dropoffHubCode;
	}

	public String getPickupHubCode() {
		return pickupHubCode;
	}

	public void setPickupHubCode(String pickupHubCode) {
		this.pickupHubCode = pickupHubCode;
	}

	public String getRoute() {
		return route;
	}

	public void setRoute(String route) {
		this.route = route;
	}

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public Contact getPickupInfo() {
		return pickupInfo;
	}

	public void setPickupInfo(Contact pickupInfo) {
		this.pickupInfo = pickupInfo;
	}

	public Contact getDropoffInfo() {
		return dropoffInfo;
	}

	public void setDropoffInfo(Contact dropoffInfo) {
		this.dropoffInfo = dropoffInfo;
	}

	public String getRemark() {
		return remark;
	}

	public void setRemark(String remark) {
		this.remark = remark;
	}

	public MileStatus getMileStatus() {
		return mileStatus;
	}

	public void setMileStatus(MileStatus mileStatus) {
		this.mileStatus = mileStatus;
	}

	public Date getUpdated() {
		return updated;
	}

	public void setUpdated(Date updated) {
		this.updated = updated;
	}

	public String getUpdatedBy() {
		return updatedBy;
	}

	public void setUpdatedBy(String updatedBy) {
		this.updatedBy = updatedBy;
	}

	public Role getAssigneeRole() {
		return assigneeRole;
	}

	public void setAssigneeRole(Role assigneeRole) {
		this.assigneeRole = assigneeRole;
	}

	public Boolean getBusDropoff() {
		return busDropoff;
	}

	public void setBusDropoff(Boolean busDropoff) {
		this.busDropoff = busDropoff;
	}

	public String getPartner() {
		return partner;
	}

	public void setPartner(String partner) {
		this.partner = partner;
	}

	public Long getRouteId() {
		return routeId;
	}

	public void setRouteId(Long routeId) {
		this.routeId = routeId;
	}

	public String getBagCode() {
		return bagCode;
	}

	public void setBagCode(String bagCode) {
		this.bagCode = bagCode;
	}

	public String getBagSrcProvince() {
		return bagSrcProvince;
	}

	public void setBagSrcProvince(String bagSrcProvince) {
		this.bagSrcProvince = bagSrcProvince;
	}

	public String getBagDesProvince() {
		return bagDesProvince;
	}

	public void setBagDesProvince(String bagDesProvince) {
		this.bagDesProvince = bagDesProvince;
	}
}
