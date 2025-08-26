package com.ilogic.microservices.auth.model.external;

import java.util.Date;
import java.util.List;

import javax.persistence.CascadeType;
import javax.persistence.Entity;
import javax.persistence.EnumType;
import javax.persistence.Enumerated;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.OneToMany;
import javax.persistence.PrePersist;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.ilogic.microservices.model.order.OrderStatus;
import com.ilogic.microservices.model.order.OrderType;

@Entity
public class ExternalOrderPartial {

	@Id
	@GeneratedValue(strategy = GenerationType.AUTO)
	private Long id;

	private String hubCode;
	private String waybill;
	
	@Enumerated(EnumType.STRING)
	private OrderType orderType;

	// consignee info
	private String consigneePhone;
	private String consigneeEmail;
	
	// parcel info
	
	@Enumerated(EnumType.STRING)
	private OrderStatus orderStatus;

	@ManyToOne
	@JoinColumn(name = "external_order_booking_id", nullable = true)
	@JsonIgnore
	private ExternalOrderBooking externalOrderBooking;

	private Date created;
	private Date updated;
	
	private String serviceId;
	
	private String name;
	private Long baseQuantity;
	private Long quantity;
	
	private Long codAmount;
	
	// digiworld integration
//	private String doNumber;
//	@OneToMany(cascade = CascadeType.ALL, fetch = FetchType.LAZY, mappedBy = "externalOrderPartial")
//	private List<ExternalOrderSubPartial> subPartials;
	
	@PrePersist
	protected void onCreate() { 
		Date now = new Date();
		this.setCreated(now);
		this.setUpdated(now);
	}
	
	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public String getWaybill() {
		return waybill;
	}

	public void setWaybill(String waybill) {
		this.waybill = waybill;
	}

	public OrderType getOrderType() {
		return orderType;
	}

	public void setOrderType(OrderType orderType) {
		this.orderType = orderType;
	}

	public OrderStatus getOrderStatus() {
		return orderStatus;
	}

	public void setOrderStatus(OrderStatus orderStatus) {
		this.orderStatus = orderStatus;
	}

	public ExternalOrderBooking getExternalOrderBooking() {
		return externalOrderBooking;
	}

	public void setExternalOrderBooking(ExternalOrderBooking externalOrderBooking) {
		this.externalOrderBooking = externalOrderBooking;
	}

	public String getServiceId() {
		return serviceId;
	}

	public void setServiceId(String serviceId) {
		this.serviceId = serviceId;
	}

	public String getHubCode() {
		return hubCode;
	}

	public void setHubCode(String hubCode) {
		this.hubCode = hubCode;
	}

	public String getConsigneePhone() {
		return consigneePhone;
	}

	public void setConsigneePhone(String consigneePhone) {
		this.consigneePhone = consigneePhone;
	}

	public String getConsigneeEmail() {
		return consigneeEmail;
	}

	public void setConsigneeEmail(String consigneeEmail) {
		this.consigneeEmail = consigneeEmail;
	}

	public Date getCreated() {
		return created;
	}

	public void setCreated(Date created) {
		this.created = created;
	}

	public Date getUpdated() {
		return updated;
	}

	public void setUpdated(Date updated) {
		this.updated = updated;
	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public Long getQuantity() {
		return quantity;
	}

	public void setQuantity(Long quantity) {
		this.quantity = quantity;
	}

	public Long getCodAmount() {
		return codAmount;
	}

	public void setCodAmount(Long codAmount) {
		this.codAmount = codAmount;
	}

	public Long getBaseQuantity() {
		return baseQuantity;
	}

	public void setBaseQuantity(Long baseQuantity) {
		this.baseQuantity = baseQuantity;
	}

//	public String getDoNumber() {
//		return doNumber;
//	}
//
//	public void setDoNumber(String doNumber) {
//		this.doNumber = doNumber;
//	}
//
//	public List<ExternalOrderSubPartial> getSubPartials() {
//		return subPartials;
//	}
//
//	public void setSubPartials(List<ExternalOrderSubPartial> subPartials) {
//		this.subPartials = subPartials;
//	}
}
