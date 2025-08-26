package com.ilogic.microservices.auth.model.wrapper;

import java.text.SimpleDateFormat;
import java.util.Date;

import com.ilogic.microservices.auth.model.Contact;
import com.ilogic.microservices.auth.model.order.OrderBooking;
import com.ilogic.microservices.auth.model.payment.PaymentType;
import com.ilogic.microservices.auth.model.route.Location;
import com.ilogic.microservices.auth.util.DateUtil;
import com.ilogic.microservices.model.order.OrderStatus;
import com.ilogic.microservices.model.order.OrderType;

public class OrderExportWrapper {
	private String createdDate;
	private String deliveredDate;
	private String orderCode;
	private OrderType orderType;
	private OrderStatus orderStatus;
	
	private Contact pickupInfo;
	private Location pickupLocation;
	private Contact dropOffInfo;
	private Location dropOffLocation;
	
	private PaymentType paymentType;
	private Long totalFee;
	private Long discount;
	
	private String hubCode;
	private String hubName;
	
	private Long bookedHour;
	private Long usedHour;
	private Long overtimeHour;
	
	private Long id;
	private String offerCode;
	private String route;
	private Date updated;
	private Date preferredPickupTime;
	private String shipper;
	private String placeName;
	private Date created;
	
	public OrderExportWrapper(OrderBooking ord, String hubCode, String hubName){
		SimpleDateFormat dtFormat = new SimpleDateFormat("dd-MM-yyyy HH:mm:ss");
		this.setCreatedDate(dtFormat.format(ord.getCreated()));
		if (ord.getDelivered() != null) {
			this.setDeliveredDate(dtFormat.format(ord.getDelivered()));
		}
		this.setOrderCode(ord.getOrderCode());
		this.setOrderType(ord.getOrderType());
		this.setOrderStatus(ord.getOrderStatus());
		this.setPickupInfo(ord.getPickupInfo());
		this.setPickupLocation(ord.getPickupLocation());
		this.setDropOffInfo(ord.getDropOffInfo());
		this.setDropOffLocation(ord.getDropOffLocation());
		this.setPaymentType(ord.getPaymentType());
		this.setDiscount(ord.getDiscount());
		this.setTotalFee(ord.getTotalFee());
		
		this.setId(ord.getId());
		this.setOfferCode(ord.getOfferCode());
		this.setRoute(ord.getRoute());
		this.setUpdated(ord.getUpdated());
		this.setPreferredPickupTime(ord.getPreferredPickupTime());
		this.setShipper(ord.getShipper());		
		if (OrderType.isBookingType(ord.getOrderType())) {
			long usedHour = DateUtil.getDifferenceHours(ord.getCreated(), new Date(), 0);
			long bookedHour = ord.getEstimatedHour();
			long overtimeHour = usedHour - bookedHour;
			this.setBookedHour(bookedHour);
			this.setUsedHour(usedHour);
			this.setOvertimeHour(overtimeHour);
			
			this.setHubCode(hubCode);
			this.setHubName(hubName);
		}
	}
	public OrderExportWrapper(OrderBooking ord, String hubCode, String hubName, String placeName){
		this.setOrderCode(ord.getOrderCode());
		this.setOrderType(ord.getOrderType());
		this.setOrderStatus(ord.getOrderStatus());
		this.setPickupInfo(ord.getPickupInfo());
		this.setPickupLocation(ord.getPickupLocation());
		this.setDropOffInfo(ord.getDropOffInfo());
		this.setDropOffLocation(ord.getDropOffLocation());
		this.setPaymentType(ord.getPaymentType());
		this.setDiscount(ord.getDiscount());
		this.setTotalFee(ord.getTotalFee());
		this.setCreated(ord.getCreated());
		this.setPlaceName(placeName);
		this.setId(ord.getId());
		this.setOfferCode(ord.getOfferCode());
		this.setRoute(ord.getRoute());
		this.setUpdated(ord.getUpdated());
		this.setPreferredPickupTime(ord.getPreferredPickupTime());
		this.setShipper(ord.getShipper());		
		if (OrderType.isBookingType(ord.getOrderType())) {
			long usedHour = DateUtil.getDifferenceHours(ord.getCreated(), new Date(), 0);
			long bookedHour = ord.getEstimatedHour();
			long overtimeHour = usedHour - bookedHour;
			this.setBookedHour(bookedHour);
			this.setUsedHour(usedHour);
			this.setOvertimeHour(overtimeHour);
			
			this.setHubCode(hubCode);
			this.setHubName(hubName);
		}
	}

	public String getOrderCode() {
		return orderCode;
	}

	public void setOrderCode(String orderCode) {
		this.orderCode = orderCode;
	}

	public String getDeliveredDate() {
		return deliveredDate;
	}

	public void setDeliveredDate(String deliveredDate) {
		this.deliveredDate = deliveredDate;
	}

	public Contact getPickupInfo() {
		return pickupInfo;
	}

	public void setPickupInfo(Contact pickupInfo) {
		this.pickupInfo = pickupInfo;
	}

	public Contact getDropOffInfo() {
		return dropOffInfo;
	}

	public void setDropOffInfo(Contact dropOffInfo) {
		this.dropOffInfo = dropOffInfo;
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

	public String getCreatedDate() {
		return createdDate;
	}

	public void setCreatedDate(String createdDate) {
		this.createdDate = createdDate;
	}

	public Location getPickupLocation() {
		return pickupLocation;
	}

	public void setPickupLocation(Location pickupLocation) {
		this.pickupLocation = pickupLocation;
	}

	public Location getDropOffLocation() {
		return dropOffLocation;
	}

	public void setDropOffLocation(Location dropOffLocation) {
		this.dropOffLocation = dropOffLocation;
	}

	public Long getOvertimeHour() {
		return overtimeHour;
	}

	public void setOvertimeHour(Long overtimeHour) {
		this.overtimeHour = overtimeHour;
	}

	public Long getBookedHour() {
		return bookedHour;
	}

	public void setBookedHour(Long bookedHour) {
		this.bookedHour = bookedHour;
	}

	public Long getUsedHour() {
		return usedHour;
	}

	public void setUsedHour(Long usedHour) {
		this.usedHour = usedHour;
	}

	public String getHubCode() {
		return hubCode;
	}

	public void setHubCode(String hubCode) {
		this.hubCode = hubCode;
	}

	public String getHubName() {
		return hubName;
	}

	public void setHubName(String hubName) {
		this.hubName = hubName;
	}

	public Long getTotalFee() {
		return totalFee;
	}

	public void setTotalFee(Long totalFee) {
		this.totalFee = totalFee;
	}

	public Long getDiscount() {
		return discount;
	}

	public void setDiscount(Long discount) {
		this.discount = discount;
	}

	public PaymentType getPaymentType() {
		return paymentType;
	}

	public void setPaymentType(PaymentType paymentType) {
		this.paymentType = paymentType;
	}

	public String getOfferCode() {
		return offerCode;
	}

	public void setOfferCode(String offerCode) {
		this.offerCode = offerCode;
	}

	public String getRoute() {
		return route;
	}

	public void setRoute(String route) {
		this.route = route;
	}

	public Date getUpdated() {
		return updated;
	}

	public void setUpdated(Date updated) {
		this.updated = updated;
	}

	public Date getPreferredPickupTime() {
		return preferredPickupTime;
	}

	public void setPreferredPickupTime(Date preferredPickupTime) {
		this.preferredPickupTime = preferredPickupTime;
	}

	public String getShipper() {
		return shipper;
	}

	public void setShipper(String shipper) {
		this.shipper = shipper;
	}

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}
	public String getPlaceName() {
		return placeName;
	}
	public void setPlaceName(String placeName) {
		this.placeName = placeName;
	}
	public Date getCreated() {
		return created;
	}
	public void setCreated(Date created) {
		this.created = created;
	}
}
