package com.ilogic.microservices.auth.model.wrapper;

import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

import com.ilogic.microservices.auth.model.Contact;
import com.ilogic.microservices.auth.model.external.ExternalOrderPartial;
import com.ilogic.microservices.auth.model.external.wrapper.ExternalOrderPartialWrapper;
import com.ilogic.microservices.auth.model.order.MileInfo;
import com.ilogic.microservices.auth.model.order.OrderBooking;
import com.ilogic.microservices.auth.model.order.Parcel;
import com.ilogic.microservices.auth.model.pricing.MileType;
import com.ilogic.microservices.auth.model.route.Location;

public class OrderDetailWrapper extends OrderWrapper{

	private String secretKey;
	private String shipmentCode;

	private Long orderFee;
	private Long shippingFee;
	private Long pickupAtBoxFee;
	private Long deliverToBoxFee;
	private Long codFee;	
	private Long doorToDoorFee;	
	private Long cashAdvancedFee;	
	private Long handleWithCareFee;
	private Long highValueFee;
	private Long dangerousFee;
	private Long smellingFee;
	private Long vat;	
	
    private Long iLogicEarning;
	private Long refundToCustomer;
	private Long refundToDriver;
	private Long collectedFromCustomer;	
	
	private Boolean paidBySender;
	private Boolean paidByReceiver;
	private Boolean paidCodByReceiver;
	private Boolean busDelivery;
	
	// Mile info
	private HubWrapper pickupHub;	
	private HubWrapper dropOffHub;
	
	// Order info
	private String senderHubCode;
	private Location senderLocation;
	private Contact senderInfo;
	private HubWrapper senderHub;
	private String receiverHubCode;
	private Location receiverLocation;
	private Contact receiverInfo;
	private HubWrapper receiverHub;
	
	private Location deliveryLocation;
	private HubWrapper deliveryHub;
	
	private String blackList;	
	private String customerService;	
	private List<Parcel> parcels;
	private String internalNote;
	
	private Date createdDate;
	private Date updatedDate;
	private String updatedBy;
	private Date deliveredDate;
	
	private List<String> images;
	private List<String> evidenceImages;
	private List<String> lockerImages;
	private List<String> signatureImages;
	
	private String stampId;	
	private Long estimatedDistance;
	
	private MileType mileType;
	
	private String partner;
	private String partnerWaybill;

	private List<BoxWrapper> boxes;
	
	private String revertAddress;
	
	private List<ExternalOrderPartialWrapper> externalPartials;
	
	public OrderDetailWrapper(OrderBooking order){	
		super(order);
		
		this.setCreatedDate(order.getCreated());
		this.setUpdatedDate(order.getUpdated());
		this.setDeliveredDate(order.getDelivered());
		
		this.setShipmentCode(order.getShipmentCode());		
		this.setPaidByReceiver(order.getPaidByReceiver());
		this.setPaidBySender(order.getPaidBySender());	
		this.setPaidCodByReceiver(order.getPaidCodByReceiver());		

		this.setBlackList(order.getBlackList());		
		this.setCustomerService(order.getCustomerService());	
		this.setEstimatedDistance(order.getEstimatedDistance());		

		// Images
		this.setImages(order.getImages());
		this.setEvidenceImages(order.getEvidenceImages());
		this.setLockerImages(order.getLockerImages());
		this.setSignatureImages(order.getSignatureImages());
		
		// Parcels info		
		this.setParcels(order.getParcels());	
		
		// Bus delivery
		this.setBusDelivery(order.getBusDelivery());		
		this.setSenderHubCode(order.getPickupHubCode());
		this.setSenderInfo(order.getPickupInfo());
		this.setSenderLocation(order.getPickupLocation());
		this.setReceiverHubCode(order.getDropOffHubCode());
		this.setReceiverInfo(order.getDropOffInfo());
		this.setReceiverLocation(order.getDropOffLocation());
		this.setDeliveryLocation(order.getDeliveryLocation());
		// Partner info
		this.setPartner(order.getPartner());
		this.setPartnerWaybill(order.getPartnerWaybill());	

		this.setOrderFee(order.getOrderFee());
		this.setShippingFee(order.getShippingFee());
		this.setDoorToDoorFee(order.getDoorToDoorFee());		
		this.setCashAdvancedFee(order.getCashAdvancedFee());
		this.setCodFee(order.getCodFee());
		this.setPickupAtBoxFee(order.getPickupAtBoxFee());
		this.setDeliverToBoxFee(order.getDeliverToBoxFee());
		this.setVat(order.getVat());

		this.setCollectedFromCustomer(order.getCollectedFromCustomer());		
		this.setiLogicEarning(order.getiLogicEarning());				
		this.setCustomerService(order.getCustomerService());
		this.setInternalNote(order.getNote());
		this.setUpdatedBy(order.getUpdatedBy());
							
		// Mile type
		MileInfo mi = order.getCurrentMileInfo();
		if (mi != null){
			this.setMileType(mi.getMileType());
		}
	}

	public static List<OrderDetailWrapper> wrapOrderDetailList(List<OrderBooking> ordList) {
		return ordList.stream()
				.map(ord -> new OrderDetailWrapper(ord))
				.collect(Collectors.toList());
	}
	
	public OrderDetailWrapper(OrderBooking order, MileInfo mileInfo) {
		this(order);		
		if (mileInfo != null) {			
			this.setMileInfoId(mileInfo.getId());
			this.setMileUpdatedDate(mileInfo.getUpdated());			
			
			this.setRoute(mileInfo.getRoute());
			this.setPickupHubCode(mileInfo.getPickupHubCode());		
			this.setPickupInfo(mileInfo.getPickupInfo());
			this.setPickupLocation(mileInfo.getPickupLocation());
			this.setDropOffHubCode(mileInfo.getDropoffHubCode());
			this.setDropOffInfo(mileInfo.getDropoffInfo());
			this.setDropOffLocation(mileInfo.getDropoffLocation());	
			
			this.setAssignee(mileInfo.getAssignee());
			this.setAssigneeRole(mileInfo.getAssigneeRole());
			this.setDriverEarning(mileInfo.getShipperEarning());
			
			this.setPartner(mileInfo.getPartner());
			this.setMileType(mileInfo.getMileType());
		}
	}
	
	public OrderDetailWrapper(OrderBooking order, String secretKey) {
		this(order);
		this.setSecretKey(secretKey);
	}

	public List<Parcel> getParcels() {
		return parcels;
	}

	public void setParcels(List<Parcel> parcels) {
		this.parcels = parcels;
	}


	public Date getCreatedDate() {
		return createdDate;
	}

	public void setCreatedDate(Date createdDate) {
		this.createdDate = createdDate;
	}

	public Date getDeliveredDate() {
		return deliveredDate;
	}

	public void setDeliveredDate(Date deliveredDate) {
		this.deliveredDate = deliveredDate;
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

	public Boolean getPaidBySender() {
		return paidBySender;
	}

	public void setPaidBySender(Boolean paidBySender) {
		this.paidBySender = paidBySender;
	}

	public String getBlackList() {
		return blackList;
	}

	public void setBlackList(String blackList) {
		this.blackList = blackList;
	}

	public Long getShippingFee() {
		return shippingFee;
	}

	public void setShippingFee(Long shippingFee) {
		this.shippingFee = shippingFee;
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

	public Long getHandleWithCareFee() {
		return handleWithCareFee;
	}

	public void setHandleWithCareFee(Long handleWithCareFee) {
		this.handleWithCareFee = handleWithCareFee;
	}

	public Long getHighValueFee() {
		return highValueFee;
	}

	public void setHighValueFee(Long highValueFee) {
		this.highValueFee = highValueFee;
	}

	public Long getSmellingFee() {
		return smellingFee;
	}

	public void setSmellingFee(Long smellingFee) {
		this.smellingFee = smellingFee;
	}

	public Long getDangerousFee() {
		return dangerousFee;
	}

	public void setDangerousFee(Long dangerousFee) {
		this.dangerousFee = dangerousFee;
	}

	public Long getiLogicEarning() {
		return iLogicEarning;
	}

	public void setiLogicEarning(Long iLogicEarning) {
		this.iLogicEarning = iLogicEarning;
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

	public Long getCollectedFromCustomer() {
		return collectedFromCustomer;
	}

	public void setCollectedFromCustomer(Long collectedFromCustomer) {
		this.collectedFromCustomer = collectedFromCustomer;
	}

	public Long getVat() {
		return vat;
	}

	public void setVat(Long vat) {
		this.vat = vat;
	}

	public String getInternalNote() {
		return internalNote;
	}

	public void setInternalNote(String internalNote) {
		this.internalNote = internalNote;
	}

	public Date getUpdatedDate() {
		return updatedDate;
	}

	public void setUpdatedDate(Date updatedDate) {
		this.updatedDate = updatedDate;
	}

	public String getUpdatedBy() {
		return updatedBy;
	}

	public void setUpdatedBy(String updatedBy) {
		this.updatedBy = updatedBy;
	}

	public List<String> getImages() {
		return images;
	}

	public void setImages(List<String> images) {
		this.images = images;
	}

	public HubWrapper getDropOffHub() {
		return dropOffHub;
	}
	public void setDropOffHub(HubWrapper dropOffHub) {
		this.dropOffHub = dropOffHub;
	}
	public HubWrapper getPickupHub() {
		return pickupHub;
	}
	public void setPickupHub(HubWrapper pickupHub) {
		this.pickupHub = pickupHub;
	}

	public String getStampId() {
		return stampId;
	}

	public void setStampId(String stampId) {
		this.stampId = stampId;
	}

	public Location getDeliveryLocation() {
		return deliveryLocation;
	}

	public void setDeliveryLocation(Location deliveryLocation) {
		this.deliveryLocation = deliveryLocation;
	}

	public Long getEstimatedDistance() {
		return estimatedDistance;
	}

	public void setEstimatedDistance(Long estimatedDistance) {
		this.estimatedDistance = estimatedDistance;
	}

	public Boolean getBusDelivery() {
		return busDelivery;
	}

	public void setBusDelivery(Boolean busDelivery) {
		this.busDelivery = busDelivery;
	}

	public Location getSenderLocation() {
		return senderLocation;
	}

	public void setSenderLocation(Location senderLocation) {
		this.senderLocation = senderLocation;
	}

	public Contact getSenderInfo() {
		return senderInfo;
	}

	public void setSenderInfo(Contact senderInfo) {
		this.senderInfo = senderInfo;
	}

	public Location getReceiverLocation() {
		return receiverLocation;
	}

	public void setReceiverLocation(Location receiverLocation) {
		this.receiverLocation = receiverLocation;
	}

	public Contact getReceiverInfo() {
		return receiverInfo;
	}

	public void setReceiverInfo(Contact receiverInfo) {
		this.receiverInfo = receiverInfo;
	}

	public MileType getMileType() {
		return mileType;
	}

	public void setMileType(MileType mileType) {
		this.mileType = mileType;
	}

	public Boolean getPaidCodByReceiver() {
		return paidCodByReceiver;
	}

	public void setPaidCodByReceiver(Boolean paidCodByReceiver) {
		this.paidCodByReceiver = paidCodByReceiver;
	}

	public String getPartner() {
		return partner;
	}

	public void setPartner(String partner) {
		this.partner = partner;
	}
	
	public String getPartnerWaybill() {
		return partnerWaybill;
	}

	public void setPartnerWaybill(String partnerWaybill) {
		this.partnerWaybill = partnerWaybill;
	}

	public HubWrapper getSenderHub() {
		return senderHub;
	}
	public void setSenderHub(HubWrapper senderHub) {
		this.senderHub = senderHub;
	}
	public HubWrapper getReceiverHub() {
		return receiverHub;
	}
	public void setReceiverHub(HubWrapper receiverHub) {
		this.receiverHub = receiverHub;
	}

	public Long getOrderFee() {
		return orderFee;
	}

	public void setOrderFee(Long orderFee) {
		this.orderFee = orderFee;
	}

	public String getSenderHubCode() {
		return senderHubCode;
	}

	public void setSenderHubCode(String senderHubCode) {
		this.senderHubCode = senderHubCode;
	}

	public String getReceiverHubCode() {
		return receiverHubCode;
	}

	public void setReceiverHubCode(String receiverHubCode) {
		this.receiverHubCode = receiverHubCode;
	}

	public List<String> getEvidenceImages() {
		return evidenceImages;
	}

	public void setEvidenceImages(List<String> evidenceImages) {
		this.evidenceImages = evidenceImages;
	}

	public List<String> getLockerImages() {
		return lockerImages;
	}

	public void setLockerImages(List<String> lockerImages) {
		this.lockerImages = lockerImages;
	}
	
	public List<String> getSignatureImages() {
		return signatureImages;
	}

	public void setSignatureImages(List<String> signatureImages) {
		this.signatureImages = signatureImages;
	}

	public String getShipmentCode() {
		return shipmentCode;
	}

	public void setShipmentCode(String shipmentCode) {
		this.shipmentCode = shipmentCode;
	}

	public List<BoxWrapper> getBoxes() {
		return boxes;
	}

	public void setBoxes(List<BoxWrapper> boxes) {
		this.boxes = boxes;
	}

	public String getSecretKey() {
		return secretKey;
	}

	public void setSecretKey(String secretKey) {
		this.secretKey = secretKey;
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

	public HubWrapper getDeliveryHub() {
		return deliveryHub;
	}

	public void setDeliveryHub(HubWrapper deliveryHub) {
		this.deliveryHub = deliveryHub;
	}

	public String getRevertAddress() {
		return revertAddress;
	}

	public void setRevertAddress(String revertAddress) {
		this.revertAddress = revertAddress;
	}

	public List<ExternalOrderPartialWrapper> getExternalPartials() {
		return externalPartials;
	}

	public void setExternalPartials(List<ExternalOrderPartialWrapper> externalPartials) {
		this.externalPartials = externalPartials;
	}
}
