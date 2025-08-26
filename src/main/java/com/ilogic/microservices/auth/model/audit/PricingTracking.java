//package com.ilogic.microservices.auth.model.audit;
//
//import java.util.Date;
//
//import javax.persistence.Column;
//import javax.persistence.Entity;
//import javax.persistence.EnumType;
//import javax.persistence.Enumerated;
//import javax.persistence.GeneratedValue;
//import javax.persistence.GenerationType;
//import javax.persistence.Id;
//import javax.persistence.ManyToOne;
//import javax.persistence.PrePersist;
//
//import com.ilogic.microservices.auth.model.HubOperation;
//import com.ilogic.microservices.auth.model.order.GoodsCategory;
//import com.ilogic.microservices.auth.model.route.Location;
//import com.ilogic.microservices.model.order.OrderStatus;
//
//@Entity
//public class PricingTracking {
//	@Id
//	@GeneratedValue(strategy = GenerationType.AUTO)
//	private Long id;
//	
//	@Column(nullable = false)
//	private String orderCode;
//	
//	@Enumerated(EnumType.STRING)
//	private GoodsCategory kindProduct;
//	
//	@ManyToOne
//	private Location location;
//	@ManyToOne
//	private Location nextDestination;	
//	
//	@Enumerated(EnumType.STRING)
//	private OrderStatus orderStatus;
//	
//	@Enumerated(EnumType.STRING)
//	private HubOperation action; // Inbound/Outbound
//	private String hubCode;
//	
//	private String actedBy; // Username
//	private String staff; 
//	private Date created;
//	
//	private String description;
//	
//	// Tracking location
//	private Double lat;
//	private Double lng;
//	
//	@PrePersist
//	protected void onCreate() { 
//		this.setCreated(new Date());
//	}
//
//	public Long getId() {
//		return id;
//	}
//
//	public void setId(Long id) {
//		this.id = id;
//	}
//
//	public String getActedBy() {
//		return actedBy;
//	}
//
//	public void setActedBy(String actedBy) {
//		this.actedBy = actedBy;
//	}
//
//	public String getStaff() {
//		return staff;
//	}
//
//	public void setStaff(String staff) {
//		this.staff = staff;
//	}
//
//	public Date getCreated() {
//		return created;
//	}
//
//	public void setCreated(Date created) {
//		this.created = created;
//	}
//
//	public Location getLocation() {
//		return location;
//	}
//
//	public void setLocation(Location location) {
//		this.location = location;
//	}
//
//	public Location getNextDestination() {
//		return nextDestination;
//	}
//
//	public void setNextDestination(Location nextDestination) {
//		this.nextDestination = nextDestination;
//	}
//
//	public String getOrderCode() {
//		return orderCode;
//	}
//
//	public void setOrderCode(String orderCode) {
//		this.orderCode = orderCode;
//	}
//
//	public GoodsCategory getKindProduct() {
//		return kindProduct;
//	}
//
//	public void setKindProduct(GoodsCategory kindProduct) {
//		this.kindProduct = kindProduct;
//	}
//
//	public String getDescription() {
//		return description;
//	}
//
//	public void setDescription(String description) {
//		this.description = description;
//	}
//
//	public OrderStatus getOrderStatus() {
//		return orderStatus;
//	}
//
//	public void setOrderStatus(OrderStatus orderStatus) {
//		this.orderStatus = orderStatus;
//	}
//
//	public HubOperation getAction() {
//		return action;
//	}
//
//	public void setAction(HubOperation action) {
//		this.action = action;
//	}
//
//	public Double getLat() {
//		return lat;
//	}
//
//	public void setLat(Double lat) {
//		this.lat = lat;
//	}
//
//	public Double getLng() {
//		return lng;
//	}
//
//	public void setLng(Double lng) {
//		this.lng = lng;
//	}
//
//	public String getHubCode() {
//		return hubCode;
//	}
//
//	public void setHubCode(String hubCode) {
//		this.hubCode = hubCode;
//	}
//}
