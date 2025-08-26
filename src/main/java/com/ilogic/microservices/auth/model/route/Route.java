package com.ilogic.microservices.auth.model.route;


import java.util.List;

import javax.persistence.Entity;
import javax.persistence.EnumType;
import javax.persistence.Enumerated;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.ManyToOne;
import javax.persistence.OneToMany;

import com.ilogic.microservices.auth.model.VehicleType;

@Entity
public class Route {
	@Id
	@GeneratedValue(strategy = GenerationType.AUTO)
	private Long id;
	
	private String code;
	
	private String source;
	private String destination;
	@ManyToOne
	private Location srcLocation;
	@ManyToOne
	private Location desLocation;
	
	private Long pricing;
	// Unit is km
	private Double deliverToHomeBoundary = new Double(0);
	private Long deliverToHomeFee = new Long(0);
	// 24-hours format HH:mm
	private String cutoffTime;
	
	// Route
	@OneToMany
	private List<RoutePoint> stopPoints;
	
	// Unit is km
	private Long distance;
	private String provider;
	
	private Boolean active = false;
	@Enumerated(EnumType.STRING)
	private VehicleType vehicleType = VehicleType.V_TRUCK;
	
	private Boolean is3PL = false;
	
	public String getSource() {
		return source;
	}
	public void setSource(String source) {
		this.source = source;
	}
	public String getDestination() {
		return destination;
	}
	public void setDestination(String destination) {
		this.destination = destination;
	}
	public Long getId() {
		return id;
	}
	public void setId(Long id) {
		this.id = id;
	}
	public Long getDistance() {
		return distance;
	}
	public void setDistance(Long distance) {
		this.distance = distance;
	}
	public String getProvider() {
		return provider;
	}
	public void setProvider(String provider) {
		this.provider = provider;
	}
	public List<RoutePoint> getStopPoints() {
		return stopPoints;
	}
	public void setStopPoints(List<RoutePoint> stopPoints) {
		this.stopPoints = stopPoints;
	}
	public Boolean getActive() {
		return active;
	}
	public void setActive(Boolean active) {
		this.active = active;
	}
	public VehicleType getVehicleType() {
		return vehicleType;
	}
	public void setVehicleType(VehicleType vehicleType) {
		this.vehicleType = vehicleType;
	}
	public Location getSrcLocation() {
		return srcLocation;
	}
	public void setSrcLocation(Location srcLocation) {
		this.srcLocation = srcLocation;
	}
	public Location getDesLocation() {
		return desLocation;
	}
	public void setDesLocation(Location desLocation) {
		this.desLocation = desLocation;
	}
	public Long getPricing() {
		return pricing;
	}
	public void setPricing(Long pricing) {
		this.pricing = pricing;
	}
	public String getCutoffTime() {
		return cutoffTime;
	}
	public void setCutoffTime(String cutoffTime) {
		this.cutoffTime = cutoffTime;
	}
	public Long getDeliverToHomeFee() {
		return deliverToHomeFee;
	}
	public void setDeliverToHomeFee(Long deliverToHomeFee) {
		this.deliverToHomeFee = deliverToHomeFee;
	}
	public Double getDeliverToHomeBoundary() {
		return deliverToHomeBoundary;
	}
	public void setDeliverToHomeBoundary(Double deliverToHomeBoundary) {
		this.deliverToHomeBoundary = deliverToHomeBoundary;
	}
	public String getCode() {
		return code;
	}
	public void setCode(String code) {
		this.code = code;
	}
	public Boolean is3PL() {
		return is3PL;
	}
	public void setIs3PL(Boolean is3pl) {
		is3PL = is3pl;
	}
}
