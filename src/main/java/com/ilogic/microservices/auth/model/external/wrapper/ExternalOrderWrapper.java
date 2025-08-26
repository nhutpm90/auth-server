package com.ilogic.microservices.auth.model.external.wrapper;

import java.util.Date;
import java.util.List;

import com.ilogic.microservices.auth.model.BoxSize;
import com.ilogic.microservices.auth.model.audit.OrderTracking;
import com.ilogic.microservices.auth.model.order.GoodsCategory;
import com.ilogic.microservices.auth.model.order.OrderBooking;
import com.ilogic.microservices.auth.model.order.ParcelDimension;
import com.ilogic.microservices.model.order.OrderType;
import com.ilogic.microservices.model.order.wrapper.BaseOrderWrapper;

public class ExternalOrderWrapper extends BaseOrderWrapper {
    private ParcelDimension parcelSize;
    private BoxSize boxSize;
    private Long estimatedHours;
	private String remark;
	private List<String> signatures;
	private String lostReason;
	private GoodsCategory category;
	private Long codAmount;
	private Long overdueFee;
	private String secretKey;

	private Date created;
	private Date updated;
	private Date delivered;
	
	private String shipper;
	
	private String phoneNumber;

	private String note;
	
	private String customerName;
	private String pickupName;
	private String transferPlace;
	private String branchSend;
	private String branchReceive;
	
	private Long transactionId;
	private String paymentType;
	
	private List<OrderTracking> trackings;
	
	private String extraParams;
	
	public ExternalOrderWrapper() {
		
	}
	
	public ExternalOrderWrapper(OrderBooking ord, ParcelDimension parcelSize) {
		super(ord.getOrderCode(), ord.getOrderStatus(), 
				ord.getPartnerWaybill(), ord.getCreatedBy());
		this.setParcelSize(parcelSize);
		this.setWaybillNo(ord.getPartnerWaybill());
		this.setRemark(ord.getRemark());
	}
	
	public ExternalOrderWrapper(OrderBooking ord, 
			ParcelDimension parcelSize, BoxSize boxSize) {
		super(ord.getOrderCode(), ord.getOrderStatus(), 
				ord.getPartnerWaybill(), ord.getCreatedBy());
		if (OrderType.isBookingType(ord.getOrderType())){
			this.setEstimatedHours(ord.getEstimatedHour());
		}		
		this.setParcelSize(parcelSize);
		this.setBoxSize(boxSize);
		this.setWaybillNo(ord.getPartnerWaybill());
		this.setRemark(ord.getRemark());
		this.setSignatures(ord.getSignatureImages());
		this.setCodAmount(ord.getCodAmount());
		this.setOverdueFee(ord.getOverdueFee());
		
		this.setCreated(ord.getCreated());
		this.setUpdated(ord.getUpdated());
		this.setDelivered(ord.getDelivered());
		
		this.setShipper(ord.getShipper());
	}
	
	public ExternalOrderWrapper(OrderBooking ord, 
			ParcelDimension parcelSize, BoxSize boxSize, GoodsCategory category) {
		this(ord, parcelSize, boxSize);
		this.setCategory(category);
	}
	
	public ParcelDimension getParcelSize() {
		return parcelSize;
	}
	public void setParcelSize(ParcelDimension parcelSize) {
		this.parcelSize = parcelSize;
	}

	public String getRemark() {
		return remark;
	}
	public void setRemark(String remark) {
		this.remark = remark;
	}

	public List<String> getSignatures() {
		return signatures;
	}

	public void setSignatures(List<String> signatures) {
		this.signatures = signatures;
	}

	public BoxSize getBoxSize() {
		return boxSize;
	}

	public void setBoxSize(BoxSize boxSize) {
		this.boxSize = boxSize;
	}

	public Long getEstimatedHours() {
		return estimatedHours;
	}

	public void setEstimatedHours(Long estimatedHours) {
		this.estimatedHours = estimatedHours;
	}

	public String getLostReason() {
		return lostReason;
	}

	public void setLostReason(String lostReason) {
		this.lostReason = lostReason;
	}

	public GoodsCategory getCategory() {
		return category;
	}

	public void setCategory(GoodsCategory category) {
		this.category = category;
	}

	public String getSecretKey() {
		return secretKey;
	}

	public void setSecretKey(String secretKey) {
		this.secretKey = secretKey;
	}

	public Long getCodAmount() {
		return codAmount;
	}

	public void setCodAmount(Long codAmount) {
		this.codAmount = codAmount;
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

	public Date getDelivered() {
		return delivered;
	}

	public void setDelivered(Date delivered) {
		this.delivered = delivered;
	}

	public String getShipper() {
		return shipper;
	}

	public void setShipper(String shipper) {
		this.shipper = shipper;
	}

	public String getNote() {
		return note;
	}

	public void setNote(String note) {
		this.note = note;
	}

	public String getCustomerName() {
		return customerName;
	}

	public void setCustomerName(String customerName) {
		this.customerName = customerName;
	}

	public String getPickupName() {
		return pickupName;
	}

	public void setPickupName(String pickupName) {
		this.pickupName = pickupName;
	}

	public String getTransferPlace() {
		return transferPlace;
	}

	public void setTransferPlace(String transferPlace) {
		this.transferPlace = transferPlace;
	}

	public String getBranchSend() {
		return branchSend;
	}

	public void setBranchSend(String branchSend) {
		this.branchSend = branchSend;
	}

	public String getBranchReceive() {
		return branchReceive;
	}

	public void setBranchReceive(String branchReceive) {
		this.branchReceive = branchReceive;
	}

	public Long getTransactionId() {
		return transactionId;
	}

	public void setTransactionId(Long transactionId) {
		this.transactionId = transactionId;
	}

	public String getPaymentType() {
		return paymentType;
	}

	public void setPaymentType(String paymentType) {
		this.paymentType = paymentType;
	}

	public List<OrderTracking> getTrackings() {
		return trackings;
	}

	public void setTrackings(List<OrderTracking> trackings) {
		this.trackings = trackings;
	}
	
	public Long getOverdueFee() {
		return overdueFee;
	}

	public void setOverdueFee(Long overdueFee) {
		this.overdueFee = overdueFee;
	}
	
	public String getPhoneNumber() {
		return phoneNumber;
	}

	public void setPhoneNumber(String phoneNumber) {
		this.phoneNumber = phoneNumber;
	}

	public String getExtraParams() {
		return extraParams;
	}

	public void setExtraParams(String extraParams) {
		this.extraParams = extraParams;
	}
}
