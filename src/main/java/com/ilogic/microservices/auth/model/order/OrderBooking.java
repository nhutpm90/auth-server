package com.ilogic.microservices.auth.model.order;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import javax.persistence.Column;
import javax.persistence.ElementCollection;
import javax.persistence.Entity;
import javax.persistence.EnumType;
import javax.persistence.Enumerated;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.ManyToOne;
import javax.persistence.OneToMany;
import javax.persistence.PrePersist;
import javax.persistence.PreUpdate;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.ilogic.microservices.auth.model.Contact;
import com.ilogic.microservices.auth.model.Role;
import com.ilogic.microservices.auth.model.VehicleType;
import com.ilogic.microservices.auth.model.payment.PaymentType;
import com.ilogic.microservices.auth.model.route.Location;
import com.ilogic.microservices.auth.util.StringUtil;
import com.ilogic.microservices.model.order.OrderStatus;
import com.ilogic.microservices.model.order.OrderType;

@Entity
public class OrderBooking {
	@Id
	@GeneratedValue(strategy = GenerationType.AUTO)
	private Long id;
	
	@Column(unique = true)
	private String orderCode;
	private String shipmentCode;
	private String readableTag;
	private String route;
	
	@Enumerated(EnumType.STRING)
	private VehicleType vehicleType;
	
	@Column(nullable = false)
	@Enumerated(EnumType.STRING)
	private OrderType orderType;
	@Column(nullable = false)
	@Enumerated(EnumType.STRING)
	private OrderStatus orderStatus;
	
	@JsonIgnore
	@OneToMany
	private List<Parcel> parcels; 
	
	@ElementCollection(targetClass=String.class)
	private List<String> images;
	
	@ElementCollection(targetClass=String.class)
	private List<String> evidenceImages;
	
	@ElementCollection(targetClass=String.class)
	private List<String> lockerImages;
	
	@ElementCollection(targetClass=String.class)
	private List<String> signatureImages;
	
	private String qrcodeKey;
	private String barcodeKey;
	
	// Only authenticated user can create order in iLogic system
	// Used for audit	
	private String createdBy; // username
	private String updatedBy; // username
	
	private Date created;
	private Date updated;
	private Date delivered;
	private Date preferredPickupTime;
	private Date estimatedPickupTime;
	private Date minPromisedDate;
	private Date maxPromisedDate;
	
	// Unit is meter
	private Long estimatedDistance = 0L;
	// Unit is second
	private Long estimatedDuration = 0L;
	private Long estimatedHour = 0L;
	
	// Unit is VND
	// Shipping or booking fee
	@Column(nullable = false)
	private Long shippingFee = 0L;
	
	private Long codAmount = 0L;
	private Long codFee = 0L;
	
	private Long doorToDoorFee = 0L;

	private Long cashAdvancedAmount = 0L;	
	private Long cashAdvancedFee = 0L;
	
	private Long handleWithCareFee = 0L;
	private Long highValueFee = 0L;
	private Long dangerousFee = 0L;
	private Long smellingFee = 0L;
	
	private Boolean pickupAtBox = false;
	private Long pickupAtBoxFee = 0L;
	private Long deliverToBoxFee = 0L;
	
	private Long vat = 0L;	
	
	@Column(nullable = false)
	private Long totalFee = 0L; 
	private Long iLogicEarning = 0L; 
	
	private Long driverEarning = 0L;
	private Long refundToCustomer = 0L;
	private Long refundToDriver = 0L;
	private Long collectedFromCustomer = 0L;
	
	// Used offer
	private Long offerId;
	private Long offerTransId;
	private Long discount = 0L;
	private String offerCode;
	
	private Integer retryCount = 0;
	
	private String pickupHubCode;	
	@ManyToOne
	private Location pickupLocation;
	@ManyToOne
	private Contact pickupInfo;
	
	private String dropOffHubCode;		
	@ManyToOne
	private Location dropOffLocation;
	@ManyToOne
	private Contact dropOffInfo;
	@ManyToOne
	private Location deliveryLocation;
	private String deliveryHubCode;
	
	@Column(nullable = false)
	@Enumerated(EnumType.STRING)
	private PaymentType paymentType;
	
	@ElementCollection(targetClass=Long.class)
	private List<Long> transactionList = new ArrayList<Long>();	
	
	private String shipper = "";
	private Role shipperRole;
	private String customerService = "";
	private String blackList; // Rejected or no-action assignees
	
	// Remark of customer
	private String remark;
	
	// iLogic internal note
	private String note;
	
	private Boolean paidBySender = false; // Paid fee by Sender
	private Boolean paidByReceiver = false; // Paid fee by Receiver
	private Long amountPaidBySender = 0L; 
	private Long amountPaidByReceiver = 0L; 
	private Boolean paidCodByReceiver = false;
	private Boolean busDelivery = false;
	
	@JsonIgnore
	@OneToMany
	private List<MileInfo> mileInfo;
	// Index of active mile info in list
	@JsonIgnore
	private Integer currentMileInfo = 0;
	
	// Partner info
	private String partner;
	private String partnerWaybill;
	
	private Long overdueFee = 0L;
		
	private String receiverPhone;
	
	@PrePersist
	protected void onCreate() { 
		Date now = new Date();
		this.setCreated(now);
		this.setUpdated(now);
	}

	@PreUpdate
	protected void onUpdate() {
		this.setUpdated(new Date());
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

	public String getCreatedBy() {
		return createdBy;
	}

	public void setCreatedBy(String createdBy) {
		this.createdBy = createdBy;
	}

	public Date getEstimatedPickupTime() {
		return estimatedPickupTime;
	}

	public void setEstimatedPickupTime(Date estimatedPickupTime) {
		this.estimatedPickupTime = estimatedPickupTime;
	}

	public Long getEstimatedDistance() {
		return estimatedDistance;
	}

	public void setEstimatedDistance(Long estimatedDistance) {
		this.estimatedDistance = estimatedDistance;
	}

	public Long getEstimatedDuration() {
		return estimatedDuration;
	}

	public void setEstimatedDuration(Long estimatedDuration) {
		this.estimatedDuration = estimatedDuration;
	}

	public Long getShippingFee() {
		if (shippingFee == null) {
			return 0L;
		}
		return shippingFee;
	}
	public void setShippingFee(Long shippingFee) {
		this.shippingFee = shippingFee;
	}
	public void addShippingFee(Long shippingFee) {
		if (this.shippingFee == null) {
			this.shippingFee = shippingFee;
		} else {
			this.shippingFee += shippingFee;
		}
	}

	public Long getCodFee() {
		if (codFee == null) {
			return 0L;
		}
		return codFee;
	}

	public void setCodFee(Long codFee) {
		this.codFee = codFee;
	}

	public Long getCashAdvancedFee() {
		if (cashAdvancedFee == null) {
			return 0L;
		}
		return cashAdvancedFee;
	}

	public void setCashAdvancedFee(Long cashAdvancedFee) {
		this.cashAdvancedFee = cashAdvancedFee;
	}

	public Long getHandleWithCareFee() {
		if (handleWithCareFee == null) {
			return 0L;
		}
		return handleWithCareFee;
	}

	public void setHandleWithCareFee(Long handleWithCareFee) {
		this.handleWithCareFee = handleWithCareFee;
	}

	public Long getHighValueFee() {
		if (highValueFee == null) {
			return 0L;
		}
		return highValueFee;
	}

	public void setHighValueFee(Long highValueFee) {		
		this.highValueFee = highValueFee;
	}

	public Long getTotalFee() {
		if (totalFee == null) {
			return 0L;
		}
		return totalFee;
	}
	public void setTotalFee(Long totalFee) {
		this.totalFee = totalFee;
	}
	public void addTotalFee(Long totalFee) {
		if (this.totalFee == null) {
			this.totalFee = totalFee;
		} else {
			this.totalFee += totalFee;
		}
	}

	public Long getiLogicEarning() {
		return iLogicEarning;
	}

	public void setiLogicEarning(Long iLogicEarning) {
		this.iLogicEarning = iLogicEarning;
	}

	public Long getOfferId() {
		return offerId;
	}

	public void setOfferId(Long offerId) {
		this.offerId = offerId;
	}

	public Location getPickupLocation() {
		return pickupLocation;
	}

	public void setPickupLocation(Location pickupLocation) {
		this.pickupLocation = pickupLocation;
	}

	public Contact getPickupInfo() {
		return pickupInfo;
	}

	public void setPickupInfo(Contact pickupInfo) {
		this.pickupInfo = pickupInfo;
	}

	public Location getDropOffLocation() {
		return dropOffLocation;
	}

	public void setDropOffLocation(Location dropOffLocation) {
		this.dropOffLocation = dropOffLocation;
	}

	public Contact getDropOffInfo() {
		return dropOffInfo;
	}

	public void setDropOffInfo(Contact dropOffInfo) {
		this.dropOffInfo = dropOffInfo;
	}

	public Date getPreferredPickupTime() {
		return preferredPickupTime;
	}

	public void setPreferredPickupTime(Date preferredPickupTime) {
		this.preferredPickupTime = preferredPickupTime;
	}

	public Long getCodAmount() {
		return codAmount;
	}

	public void setCodAmount(Long codAmount) {
		this.codAmount = codAmount;
	}

	public Long getCashAdvancedAmount() {
		return cashAdvancedAmount;
	}

	public void setCashAdvancedAmount(Long cashAdvancedAmount) {
		this.cashAdvancedAmount = cashAdvancedAmount;
	}
	
	public List<Parcel> getParcels() {
		return parcels;
	}

	public void setParcels(List<Parcel> parcels) {
		this.parcels = parcels;
	}

	public Long getDangerousFee() {
		if (dangerousFee == null) {
			return 0L;
		}
		return dangerousFee;
	}

	public void setDangerousFee(Long dangerousFee) {
		this.dangerousFee = dangerousFee;
	}

	public Long getSmellingFee() {
		if (smellingFee == null) {
			return 0L;
		}
		return smellingFee;
	}

	public void setSmellingFee(Long smellingFee) {
		this.smellingFee = smellingFee;
	}

	public String getOrderCode() {
		return orderCode;
	}

	public void setOrderCode(String orderCode) {
		this.orderCode = orderCode;
	}

	public Long getDiscount() {
		return discount;
	}

	public void setDiscount(Long discount) {
		this.discount = discount;
	}

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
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

	public String getReadableTag() {
		return readableTag;
	}

	public void setReadableTag(String readableTag) {
		this.readableTag = readableTag;
	}

	public String getShipper() {
		return shipper;
	}

	public void setShipper(String shipper) {
		this.shipper = shipper;
	}

	public String getRemark() {
		return remark;
	}

	public void setRemark(String remark) {		
		this.remark = StringUtil.shortenText(remark);
	}	

	public String getNote() {
		return note;
	}

	public void setNote(String note) {
		this.note = note;
	}

	public String getUpdatedBy() {
		return updatedBy;
	}

	public void setUpdatedBy(String updatedBy) {
		this.updatedBy = updatedBy;
	}

	public String getBlackList() {
		return blackList;
	}

	public void setBlackList(String blackList) {
		this.blackList = blackList;
	}

	public Integer getRetryCount() {
		return retryCount;
	}

	public void setRetryCount(Integer retryCount) {
		this.retryCount = retryCount;
	}
	
	public void increaseRetryCount() {
		this.retryCount++;
	}

	public Long getDriverEarning() {
		return driverEarning;
	}

	public void setDriverEarning(Long driverEarning) {
		this.driverEarning = driverEarning;
	}

	public String getBarcodeKey() {
		return barcodeKey;
	}

	public void setBarcodeKey(String barcodeKey) {
		this.barcodeKey = barcodeKey;
	}

	public String getQrcodeKey() {
		return qrcodeKey;
	}

	public void setQrcodeKey(String qrcodeKey) {
		this.qrcodeKey = qrcodeKey;
	}

	public Date getDelivered() {
		return delivered;
	}

	public void setDelivered(Date delivered) {
		this.delivered = delivered;
	}

	public Boolean getPaidBySender() {
		return paidBySender;
	}

	public void setPaidBySender(Boolean paidBySender) {
		this.paidBySender = paidBySender;
	}

	public Boolean getPaidByReceiver() {
		return paidByReceiver;
	}

	public void setPaidByReceiver(Boolean paidByReceiver) {
		this.paidByReceiver = paidByReceiver;
	}

	public String getCustomerService() {
		return customerService;
	}

	public void setCustomerService(String customerService) {
		this.customerService = customerService;
	}

	public Long getDoorToDoorFee() {
		if (doorToDoorFee == null) {
			return 0L;
		}
		return doorToDoorFee;
	}

	public void setDoorToDoorFee(Long doorToDoorFee) {
		this.doorToDoorFee = doorToDoorFee;
	}

	public Long getVat() {		
		return vat;
	}
	public void setVat(Long vat) {
		this.vat = vat;
	}
	public void addVat(Long vat) {
		if (this.vat == null) {
			this.vat = vat;
		} else {
			this.vat += vat;
		}
	}

	public Long getCollectedFromCustomer() {
		return collectedFromCustomer;
	}

	public void setCollectedFromCustomer(Long collectedFromCustomer) {
		this.collectedFromCustomer = collectedFromCustomer;
	}

	public Long getRefundToCustomer() {
		return refundToCustomer;
	}

	public void setRefundToCustomer(Long refundToCustomer) {
		this.refundToCustomer = refundToCustomer;
	}

	public Long getRefundToDriver() {
		return refundToDriver;
	}

	public void setRefundToDriver(Long refundToDriver) {
		this.refundToDriver = refundToDriver;
	}

	public Long getOrderFee() {
		return this.getShippingFee() + this.getAddonFee();
	}

	public VehicleType getVehicleType() {
		return vehicleType;
	}

	public void setVehicleType(VehicleType vehicleType) {
		this.vehicleType = vehicleType;
	}

	public List<String> getImages() {
		return images;
	}

	public void setImages(List<String> images) {
		this.images = images;
	}

	public String getPickupHubCode() {
		return pickupHubCode;
	}

	public void setPickupHubCode(String pickupHubCode) {
		this.pickupHubCode = pickupHubCode;
	}

	public String getDropOffHubCode() {
		return dropOffHubCode;
	}

	public void setDropOffHubCode(String dropOffHubCode) {
		this.dropOffHubCode = dropOffHubCode;
	}

	public List<MileInfo> getMileInfo() {
		return mileInfo;
	}

	public void setMileInfo(List<MileInfo> mileInfo) {
		this.mileInfo = mileInfo;
	}
	
	public MileInfo getMileInfo(Long mileId) {
		if (this.mileInfo != null) {
			for (MileInfo mi : this.mileInfo) {
				if (mi.getId().equals(mileId)) {
					return mi;
				}
			}
		}
		return null;
	}

	public MileInfo getCurrentMileInfo() {
		if ((this.mileInfo != null) 
				&& (this.currentMileInfo < this.mileInfo.size())) {
			return mileInfo.get(this.currentMileInfo);
		}
		return null;
	}
	
	public MileInfo getNextMileInfo() {
		if ((this.mileInfo != null) 
				&& ((this.currentMileInfo + 1) < this.mileInfo.size())) {
			return mileInfo.get(this.currentMileInfo + 1);
		}
		return null;
	}

	public void nextMile(String updatedBy) {		
		if (this.mileInfo != null) {
			MileInfo currentMile = this.mileInfo.get(this.currentMileInfo);
			currentMile.setMileStatus(MileStatus.COMPLETED);			
			currentMile.setUpdatedBy(updatedBy);
		    if (this.currentMileInfo < (this.mileInfo.size() - 1)) {			
				this.currentMileInfo++;
				this.mileInfo.get(this.currentMileInfo).setMileStatus(MileStatus.INPROCESS);
				// Reset retry count
				this.retryCount = 0;
		    }
		}
	}

	public Location getDeliveryLocation() {
		return deliveryLocation;
	}

	public void setDeliveryLocation(Location deliveryLocation) {
		this.deliveryLocation = deliveryLocation;
	}

	public Boolean getBusDelivery() {
		return busDelivery;
	}

	public void setBusDelivery(Boolean busDelivery) {
		this.busDelivery = busDelivery;
	}

	public Boolean getPaidCodByReceiver() {
		return paidCodByReceiver;
	}

	public void setPaidCodByReceiver(Boolean paidCodByReceiver) {
		this.paidCodByReceiver = paidCodByReceiver;
	}

	public String getPartnerWaybill() {
		return partnerWaybill;
	}

	public void setPartnerWaybill(String partnerWaybill) {
		this.partnerWaybill = partnerWaybill;
	}

	public String getPartner() {
		return partner;
	}

	public void setPartner(String partner) {
		this.partner = partner;
	}

	public Role getShipperRole() {
		return shipperRole;
	}

	public void setShipperRole(Role shipperRole) {
		this.shipperRole = shipperRole;
	}

	public List<String> getEvidenceImages() {
		return evidenceImages;
	}

	public void setEvidenceImages(List<String> evidenceImages) {
		this.evidenceImages = evidenceImages;
	}
	
	public void addEvidenceImages(List<String> evidenceImages) {
		if (this.evidenceImages == null) {
			this.evidenceImages = new ArrayList<String>();
		}
		this.evidenceImages.addAll(evidenceImages);
	}
	
	public void addLockerImages(List<String> lockerImages) {
		if (this.lockerImages == null) {
			this.lockerImages = new ArrayList<String>();
		}
		this.lockerImages.addAll(lockerImages);
	}

	public Long getEstimatedHour() {
		return estimatedHour;
	}
	public void setEstimatedHour(Long estimatedHour) {
		this.estimatedHour = estimatedHour;
	}
	public void addEstimatedHour(Long hours) {
		if (this.estimatedHour == null) {
			this.estimatedHour = hours;
		} else {
			this.estimatedHour += hours;
		}
	}

	public Long getAmountPaidBySender() {
		return amountPaidBySender;
	}

	public void setAmountPaidBySender(Long amountPaidBySender) {
		this.amountPaidBySender = amountPaidBySender;
	}
	
	public void addAmountPaidBySender(Long amountPaidBySender) {
		this.amountPaidBySender += amountPaidBySender;
	}

	public Long getAmountPaidByReceiver() {
		return amountPaidByReceiver;
	}

	public void setAmountPaidByReceiver(Long amountPaidByReceiver) {
		this.amountPaidByReceiver = amountPaidByReceiver;
	}
	
	public void addAmountPaidByReceiver(Long amountPaidByReceiver) {
		this.amountPaidByReceiver += amountPaidByReceiver;
	}

	public List<Long> getTransactionList() {
		return transactionList;
	}

	public void setTransactionList(List<Long> transactionList) {
		this.transactionList = transactionList;
	}
	
	public void addTransaction(Long transactionId) {
		if (!transactionList.contains(transactionId)) {
			transactionList.add(transactionId);
		}
	}

	public List<String> getLockerImages() {
		return lockerImages;
	}

	public void setLockerImages(List<String> lockerImages) {
		this.lockerImages = lockerImages;
	}
	
	public Long getAddonFee(){
		return this.getDoorToDoorFee() 
				+ this.getCashAdvancedFee() 
				+ this.getCodFee()
				+ this.getHandleWithCareFee() 
				+ this.getSmellingFee() 
				+ this.getHighValueFee() 
				+ this.getDangerousFee()
				+ this.getDeliverToBoxFee()
				+ this.getPickupAtBoxFee();
	}

	public String getOfferCode() {
		return offerCode;
	}

	public void setOfferCode(String offerCode) {
		this.offerCode = offerCode;
	}

	public Long getOfferTransId() {
		return offerTransId;
	}

	public void setOfferTransId(Long offerTransId) {
		this.offerTransId = offerTransId;
	}

	public String getShipmentCode() {
		return shipmentCode;
	}

	public void setShipmentCode(String shipmentCode) {
		this.shipmentCode = shipmentCode;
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

	public Boolean getPickupAtBox() {
		return pickupAtBox;
	}

	public void setPickupAtBox(Boolean pickupAtBox) {
		this.pickupAtBox = pickupAtBox;
	}

	public String getDeliveryHubCode() {
		return deliveryHubCode;
	}

	public void setDeliveryHubCode(String deliveryHubCode) {
		this.deliveryHubCode = deliveryHubCode;
	}
	
	public GoodsCategory getCategory(){
		if ((this.parcels != null) && (this.parcels.size() > 0)) {
			return this.parcels.get(0).getCategory();
		}
		return null;
	}
	
	public ParcelDimension getParcelSize(){
		if ((this.parcels != null) && (this.parcels.size() > 0)) {
			return this.parcels.get(0).getSize();
		}
		return null;
	}

	public List<String> getSignatureImages() {
		return signatureImages;
	}

	public void setSignatureImages(List<String> signatureImages) {
		this.signatureImages = signatureImages;
	}
	
	public void addSignatureImage(String signature) {
		if (this.signatureImages == null) {
			this.signatureImages = new ArrayList<String>();
		}
		this.signatureImages.add(signature);
	}

	public Date getMinPromisedDate() {
		return minPromisedDate;
	}

	public void setMinPromisedDate(Date minPromisedDate) {
		this.minPromisedDate = minPromisedDate;
	}

	public Date getMaxPromisedDate() {
		return maxPromisedDate;
	}

	public void setMaxPromisedDate(Date maxPromisedDate) {
		this.maxPromisedDate = maxPromisedDate;
	}

	public Long getOverdueFee() {
		return overdueFee;
	}

	public void setOverdueFee(Long overdueFee) {
		this.overdueFee = overdueFee;
	}

	public String getReceiverPhone() {
		return receiverPhone;
	}

	public void setReceiverPhone(String receiverPhone) {
		this.receiverPhone = receiverPhone;
	}
	
}
