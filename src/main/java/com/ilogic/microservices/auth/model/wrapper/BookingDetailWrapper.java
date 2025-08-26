package com.ilogic.microservices.auth.model.wrapper;

import java.util.Date;
import java.util.List;

import com.ilogic.microservices.auth.model.BoxSize;
import com.ilogic.microservices.auth.model.Contact;
import com.ilogic.microservices.auth.model.Hub;
import com.ilogic.microservices.auth.model.external.ExternalApiKey;
import com.ilogic.microservices.auth.model.order.GoodsCategory;
import com.ilogic.microservices.auth.model.order.OrderBooking;
import com.ilogic.microservices.auth.model.payment.PaymentType;
import com.ilogic.microservices.model.order.OrderStatus;
import com.ilogic.microservices.model.order.OrderType;

public class BookingDetailWrapper {
	private Long id;
	private String waybillNo;
	private String orderCode;
	private OrderType orderType;
	private OrderStatus orderStatus;
	private GoodsCategory goodsCategory;

	private BoxSize boxSize;

	private PaymentType paymentType;
	private Long firstTransaction;
	private Long totalFee; // Total fee included VAT - discount
	private Long fee; // Not include VAT
	private Long vat;
	private Long discount;
	private Long codAmount;
	private String offerCode;
	private Long iLogicEarning;

	private Long amountPaidBySender;
	private Long amountPaidByReceiver;
	private Contact senderInfo;
	private Contact receiverInfo;

	private HubDetailWrapper hub;

	private String remark;
	private String internalNote;

	private Date createdDate;
	private Date deliveredDate;
	private Date updatedDate;
	private String updatedBy;

	private List<String> images;
	private List<String> evidenceImages;
	private List<String> lockerImages;
	private List<String> signatureImages;

	private Long estimatedHour;
	private Long actualHour;

	private String bookingId;
	private String secretKey;

	private String revertAddress;

	private String prefixTouchless01;

	private ServiceInfoWrapper serviceInfo;

	public BookingDetailWrapper(Long orderId, OrderType orderType, String orderCode, OrderStatus orderStatus,
			GoodsCategory goodsCategory, Contact senderInfo, Contact receiverInfo, Long hours, PaymentType paymentType,
			Long discount, String offerCode, Long fee, Long vat, Long totalFee, List<String> images,
			List<String> evidenceImages, List<String> lockerImages, List<String> signatureImages, Date createdDate,
			Date deliveredDate, Date updatedDate, String updatedBy) {
		this.setId(orderId);
		this.setOrderType(orderType);
		this.setOrderCode(orderCode);
		this.setOrderStatus(orderStatus);
		this.setGoodsCategory(goodsCategory);
		this.setSenderInfo(senderInfo);
		this.setReceiverInfo(receiverInfo);
		this.setEstimatedHour(hours);
		this.setPaymentType(paymentType);
		this.setOfferCode(offerCode);
		this.setDiscount(discount);
		this.setFee(fee);
		this.setVat(vat);
		this.setTotalFee(totalFee);
		this.setImages(images);
		this.setEvidenceImages(evidenceImages);
		this.setLockerImages(lockerImages);
		this.setSignatureImages(signatureImages);

		this.setCreatedDate(createdDate);
		this.setDeliveredDate(deliveredDate);
		this.setUpdatedDate(updatedDate);
		this.setUpdatedBy(updatedBy);
	}

	public BookingDetailWrapper(Long orderId, OrderType orderType, String orderCode, OrderStatus orderStatus,
			GoodsCategory goodsCategory, Hub hub, Contact senderInfo, Contact receiverInfo, Long hours,
			PaymentType paymentType, Long discount, String offerCode, Long fee, Long vat, Long totalFee,
			List<String> images, List<String> evidenceImages, List<String> lockerImages, List<String> signatureImages,
			String remark, String internalNote, Date createdDate, Date deliveredDate, Date updatedDate,
			String updatedBy) {
		this(orderId, orderType, orderCode, orderStatus, goodsCategory, senderInfo, receiverInfo, hours, paymentType,
				discount, offerCode, fee, vat, totalFee, images, evidenceImages, lockerImages, signatureImages,
				createdDate, deliveredDate, updatedDate, updatedBy);
		this.setHub(new HubDetailWrapper(hub.getId(), hub.getCode(), hub.getHubType(), hub.getName(), hub.getImage(),
				hub.getPhone(), hub.getDescription(), hub.getLocation(), hub.getStartWorkingHour(),
				hub.getEndWorkingHour()));
		this.setRemark(remark);
		this.setInternalNote(internalNote);
	}

	public BookingDetailWrapper(OrderBooking ord, GoodsCategory goodsCategory, String offerCode, Hub hub,
			String bookingId, int liveMinutes) {
		this(ord, goodsCategory, offerCode, hub, bookingId);
		this.setCodAmount(ord.getCodAmount());
		this.hub.liveCheck(hub.getHubType(), hub.getLiveUpdated(), liveMinutes);
	}

	public BookingDetailWrapper(OrderBooking ord, GoodsCategory goodsCategory, String offerCode, Hub hub,
			String bookingId) {
		this(ord.getId(), ord.getOrderType(), ord.getOrderCode(), ord.getOrderStatus(), goodsCategory, hub,
				ord.getPickupInfo(), ord.getDropOffInfo(), ord.getEstimatedHour(), ord.getPaymentType(),
				ord.getDiscount(), offerCode, ord.getShippingFee(), ord.getVat(), ord.getTotalFee(), ord.getImages(),
				ord.getEvidenceImages(), ord.getLockerImages(), ord.getSignatureImages(), ord.getRemark(),
				ord.getNote(), ord.getCreated(), ord.getDelivered(), ord.getUpdated(), ord.getUpdatedBy());
		this.setAmountPaidBySender(ord.getAmountPaidBySender());
		this.setAmountPaidByReceiver(ord.getAmountPaidByReceiver());
		this.setiLogicEarning(ord.getiLogicEarning());
		this.setBookingId(bookingId);

		if (OrderType.isExternalOrderType(ord.getOrderType())) {
			this.setWaybillNo(ord.getPartnerWaybill());
		}

		List<Long> transList = ord.getTransactionList();
		if ((transList != null) && (transList.size() > 0)) {
			this.setFirstTransaction(transList.get(0));
		}
	}
	
	

	public void wrapServiceInfo(ExternalApiKey externalApiKey) {
		if (externalApiKey != null) {
			this.serviceInfo = new ServiceInfoWrapper();
			this.serviceInfo.setName(externalApiKey.getServiceName());
		}
	}

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public String getOrderCode() {
		return orderCode;
	}

	public void setOrderCode(String orderCode) {
		this.orderCode = orderCode;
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

	public Long getFee() {
		return fee;
	}

	public void setFee(Long fee) {
		this.fee = fee;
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

	public Long getDiscount() {
		return discount;
	}

	public void setDiscount(Long discount) {
		this.discount = discount;
	}

	public Long getiLogicEarning() {
		return iLogicEarning;
	}

	public void setiLogicEarning(Long iLogicEarning) {
		this.iLogicEarning = iLogicEarning;
	}

	public Contact getSenderInfo() {
		return senderInfo;
	}

	public void setSenderInfo(Contact senderInfo) {
		this.senderInfo = senderInfo;
	}

	public Contact getReceiverInfo() {
		return receiverInfo;
	}

	public void setReceiverInfo(Contact receiverInfo) {
		this.receiverInfo = receiverInfo;
	}

	public String getInternalNote() {
		return internalNote;
	}

	public void setInternalNote(String internalNote) {
		this.internalNote = internalNote;
	}

	public String getRemark() {
		return remark;
	}

	public void setRemark(String remark) {
		this.remark = remark;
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

	public List<String> getEvidenceImages() {
		return evidenceImages;
	}

	public void setEvidenceImages(List<String> evidenceImages) {
		this.evidenceImages = evidenceImages;
	}

	public Long getEstimatedHour() {
		return estimatedHour;
	}

	public void setEstimatedHour(Long estimatedHour) {
		this.estimatedHour = estimatedHour;
	}

	public Long getActualHour() {
		return actualHour;
	}

	public void setActualHour(Long actualHour) {
		this.actualHour = actualHour;
	}

	public GoodsCategory getGoodsCategory() {
		return goodsCategory;
	}

	public void setGoodsCategory(GoodsCategory goodsCategory) {
		this.goodsCategory = goodsCategory;
	}

	public HubDetailWrapper getHub() {
		return hub;
	}

	public void setHub(HubDetailWrapper hub) {
		this.hub = hub;
	}

	public Long getAmountPaidBySender() {
		return amountPaidBySender;
	}

	public void setAmountPaidBySender(Long amountPaidBySender) {
		this.amountPaidBySender = amountPaidBySender;
	}

	public Long getAmountPaidByReceiver() {
		return amountPaidByReceiver;
	}

	public void setAmountPaidByReceiver(Long amountPaidByReceiver) {
		this.amountPaidByReceiver = amountPaidByReceiver;
	}

	public String getBookingId() {
		return bookingId;
	}

	public void setBookingId(String bookingId) {
		this.bookingId = bookingId;
	}

	public List<String> getLockerImages() {
		return lockerImages;
	}

	public void setLockerImages(List<String> lockerImages) {
		this.lockerImages = lockerImages;
	}

	public BoxSize getBoxSize() {
		return boxSize;
	}

	public void setBoxSize(BoxSize boxSize) {
		this.boxSize = boxSize;
	}

	public Long getFirstTransaction() {
		return firstTransaction;
	}

	public void setFirstTransaction(Long firstTransaction) {
		this.firstTransaction = firstTransaction;
	}

	public String getSecretKey() {
		return secretKey;
	}

	public void setSecretKey(String secretKey) {
		this.secretKey = secretKey;
	}

	public List<String> getSignatureImages() {
		return signatureImages;
	}

	public void setSignatureImages(List<String> signatureImages) {
		this.signatureImages = signatureImages;
	}

	public String getWaybillNo() {
		return waybillNo;
	}

	public void setWaybillNo(String waybillNo) {
		this.waybillNo = waybillNo;
	}

	public String getRevertAddress() {
		return revertAddress;
	}

	public void setRevertAddress(String revertAddress) {
		this.revertAddress = revertAddress;
	}

	public Long getCodAmount() {
		return codAmount;
	}

	public void setCodAmount(Long codAmount) {
		this.codAmount = codAmount;
	}

	public String getPrefixTouchless01() {
		return prefixTouchless01;
	}

	public void setPrefixTouchless01(String prefixTouchless01) {
		this.prefixTouchless01 = prefixTouchless01;
	}

	public ServiceInfoWrapper getServiceInfo() {
		return serviceInfo;
	}

	public void setServiceInfo(ServiceInfoWrapper serviceInfo) {
		this.serviceInfo = serviceInfo;
	}
}
