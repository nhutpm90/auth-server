package com.ilogic.microservices.auth.model.wrapper;

import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

import com.ilogic.microservices.auth.model.Contact;
import com.ilogic.microservices.auth.model.VehicleType;
import com.ilogic.microservices.auth.model.order.OrderBooking;
import com.ilogic.microservices.auth.model.payment.PaymentType;
import com.ilogic.microservices.auth.model.route.Location;
import com.ilogic.microservices.model.order.OrderStatus;
import com.ilogic.microservices.model.order.OrderType;

public class SellerOrderWrapper {	
	private String orderCode;
	private List<ParcelWrapper> parcels;
	private List<String> images;
	private OrderStatus orderStatus;
	private OrderType orderType;
	private PaymentType paymentType;
	private Long paymentMethodId;
	
	private Long preTotalFee; // Original total fee
	private Long totalFee; // Applied discount
	private Long discount;
	private String offerCode;
	private Long shippingFee;
	private Long pickupAtBoxFee;
	private Long deliverToBoxFee;
	private Long vat;
	private Long codAmount;
	private Long codFee;
	private Long cashAdvancedAmount;
	private Long cashAdvancedFee;
	private Long doorToDoorFee;
	
	private Boolean doorToDoor;
	
	private String route;
	private Location pickupLocation;
	private Contact pickupInfo;	
	private Location dropOffLocation;
	private Contact dropOffInfo;
	
	private String driver;
	private String plateNumber;
	private VehicleType vehicleType;
	
	private String remark;	
	private Date created;
	private Date preferredPickupTime;	
	
	private String errorCode;
	
	// Default constructor for deserialization
	public SellerOrderWrapper(){}

	public SellerOrderWrapper(OrderBooking order) {
		this.setOrderCode(order.getOrderCode());
		List<ParcelWrapper> parcels = order.getParcels().stream()
				.map(p -> new ParcelWrapper(p.getCategory(), p.getSize()))
				.collect(Collectors.toList());
		this.setImages(order.getImages());
		this.setParcels(parcels);
		this.setOrderStatus(order.getOrderStatus());
		this.setOrderType(order.getOrderType());
		this.setPaymentType(order.getPaymentType());		
		this.setTotalFee(order.getTotalFee());
		this.setDiscount(order.getDiscount());
		this.setOfferCode(order.getOfferCode());
		this.setShippingFee(order.getShippingFee());
		this.setPickupAtBoxFee(order.getPickupAtBoxFee());
		this.setDeliverToBoxFee(order.getDeliverToBoxFee());
		this.setVat(order.getVat());
		this.setCodAmount(order.getCodAmount());
		this.setCodFee(order.getCodFee());
		this.setCashAdvancedAmount(order.getCashAdvancedAmount());
		this.setCashAdvancedFee(order.getCashAdvancedFee());	
		this.setDoorToDoorFee(order.getDoorToDoorFee());
		
		this.setRoute(order.getRoute());
		this.setPickupInfo(order.getPickupInfo());
		this.setPickupLocation(order.getPickupLocation());
		this.setDropOffInfo(order.getDropOffInfo());
		this.setDropOffLocation(order.getDropOffLocation());
		
		this.setDriver(order.getShipper());
		
		this.setRemark(order.getRemark());
		this.setCreated(order.getCreated());
		this.setPreferredPickupTime(order.getPreferredPickupTime());
	}
	
	public String getRemark() {
		return remark;
	}

	public void setRemark(String remark) {
		this.remark = remark;
	}

	public String getOrderCode() {
		return orderCode;
	}
	public void setOrderCode(String orderCode) {
		this.orderCode = orderCode;
	}
	public String getRoute() {
		return route;
	}
	public void setRoute(String route) {
		this.route = route;
	}
	public PaymentType getPaymentType() {
		return paymentType;
	}
	public void setPaymentType(PaymentType paymentType) {
		this.paymentType = paymentType;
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

	public OrderStatus getOrderStatus() {
		return orderStatus;
	}

	public void setOrderStatus(OrderStatus orderStatus) {
		this.orderStatus = orderStatus;
	}

	public Long getCodAmount() {
		return codAmount;
	}

	public void setCodAmount(Long codAmount) {
		this.codAmount = codAmount;
	}


	public OrderType getOrderType() {
		return orderType;
	}

	public void setOrderType(OrderType orderType) {
		this.orderType = orderType;
	}
	public Long getCashAdvancedAmount() {
		return cashAdvancedAmount;
	}

	public void setCashAdvancedAmount(Long cashAdvancedAmount) {
		this.cashAdvancedAmount = cashAdvancedAmount;
	}

	public Date getCreated() {
		return created;
	}

	public void setCreated(Date created) {
		this.created = created;
	}

	public Date getPreferredPickupTime() {
		return preferredPickupTime;
	}

	public void setPreferredPickupTime(Date preferredPickupTime) {
		this.preferredPickupTime = preferredPickupTime;
	}

	public String getDriver() {
		return driver;
	}

	public void setDriver(String driver) {
		this.driver = driver;
	}

	public String getPlateNumber() {
		return plateNumber;
	}

	public void setPlateNumber(String plateNumber) {
		this.plateNumber = plateNumber;
	}

	public VehicleType getVehicleType() {
		return vehicleType;
	}

	public void setVehicleType(VehicleType vehicleType) {
		this.vehicleType = vehicleType;
	}

	public Long getCodFee() {
		return codFee;
	}

	public void setCodFee(Long codFee) {
		this.codFee = codFee;
	}

	public Long getCashAdvancedFee() {
		return cashAdvancedFee;
	}

	public void setCashAdvancedFee(Long cashAdvancedFee) {
		this.cashAdvancedFee = cashAdvancedFee;
	}

	public Long getDoorToDoorFee() {
		return doorToDoorFee;
	}

	public void setDoorToDoorFee(Long doorToDoorFee) {
		this.doorToDoorFee = doorToDoorFee;
	}

	public Long getShippingFee() {
		return shippingFee;
	}

	public void setShippingFee(Long shippingFee) {
		this.shippingFee = shippingFee;
	}

	public Long getVat() {
		return vat;
	}

	public void setVat(Long vat) {
		this.vat = vat;
	}

	public String getOfferCode() {
		return offerCode;
	}

	public void setOfferCode(String offerCode) {
		this.offerCode = offerCode;
	}

	public Long getPickupAtBoxFee() {
		return pickupAtBoxFee;
	}

	public void setPickupAtBoxFee(Long pickupAtBoxFee) {
		this.pickupAtBoxFee = pickupAtBoxFee;
	}

	public Long getDeliverToBoxFee() {
		return deliverToBoxFee;
	}

	public void setDeliverToBoxFee(Long deliverToBoxFee) {
		this.deliverToBoxFee = deliverToBoxFee;
	}

	public List<ParcelWrapper> getParcels() {
		return parcels;
	}

	public void setParcels(List<ParcelWrapper> parcels) {
		this.parcels = parcels;
	}

	public List<String> getImages() {
		return images;
	}

	public void setImages(List<String> images) {
		this.images = images;
	}

	public Boolean getDoorToDoor() {
		return doorToDoor;
	}

	public void setDoorToDoor(Boolean doorToDoor) {
		this.doorToDoor = doorToDoor;
	}

	public Long getPreTotalFee() {
		return preTotalFee;
	}

	public void setPreTotalFee(Long preTotalFee) {
		this.preTotalFee = preTotalFee;
	}

	public Long getPaymentMethodId() {
		return paymentMethodId;
	}

	public void setPaymentMethodId(Long paymentMethodId) {
		this.paymentMethodId = paymentMethodId;
	}

	public String getErrorCode() {
		return errorCode;
	}

	public void setErrorCode(String errorCode) {
		this.errorCode = errorCode;
	}
}
