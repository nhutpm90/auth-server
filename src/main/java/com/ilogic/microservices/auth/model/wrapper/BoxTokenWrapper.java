package com.ilogic.microservices.auth.model.wrapper;

import java.util.Date;

import com.ilogic.microservices.auth.model.Box;
import com.ilogic.microservices.auth.model.BoxActionType;
import com.ilogic.microservices.auth.model.BoxToken;
import com.ilogic.microservices.auth.model.order.OrderBooking;
import com.ilogic.microservices.auth.model.order.ParcelDimension;
import com.ilogic.microservices.model.order.OrderStatus;
import com.ilogic.microservices.model.order.OrderType;

public class BoxTokenWrapper {

	private String token;

	private String orderCode;
	private OrderType orderType;

	private String hubCode;

	boolean isActive;
	private Long boxId;
	private String boxCode;
	private String driverBoard;

	private Date createDate;
	private Date usedDate;
	private String usedBy;
	private Long orderId;
	private OrderStatus orderStatus;

	private ParcelDimension parcelSize;
	private String phoneNumber;

	private String waybill;
	private String consigneePhone;
	private String consigneeEmail;

	private BoxActionType tokenType;
	
	private String orderMode;
	
	public BoxTokenWrapper() {

	}

	public BoxTokenWrapper(Long boxId, String driverBoard, String boxCode, String orderCode, ParcelDimension parcelSize,
			String phoneNo) {
		this.setBoxId(boxId);
		this.setDriverBoard(driverBoard);
		this.setBoxCode(boxCode);
		this.setOrderCode(orderCode);
		this.setParcelSize(parcelSize);
		this.setPhoneNumber(phoneNo);
	}

	public BoxTokenWrapper(Long boxId, String driverBoard, String boxCode, String orderCode, OrderType orderType,
			ParcelDimension parcelSize, String phoneNo) {
		this(boxId, driverBoard, boxCode, orderCode, parcelSize, phoneNo);
		this.setOrderType(orderType);
	}

	public BoxTokenWrapper(BoxToken boxToken) {
		this.token = boxToken.getToken();
		this.isActive = boxToken.isActive();
		this.createDate = boxToken.getCreateDate();
		this.usedDate = boxToken.getUsedDate();
		this.usedBy = boxToken.getUsedBy();
		this.hubCode = boxToken.getHub().getCode();
		Box b = boxToken.getBox();
		if (b != null) {
			this.boxId = b.getId();
			this.boxCode = b.getCode();
			this.driverBoard = b.getDriverBoard();
		}
		OrderBooking ord = boxToken.getOrder();
		this.orderCode = ord.getOrderCode();
		this.orderId = ord.getId();
		this.parcelSize = boxToken.getParcelDimension();
	}

	public BoxTokenWrapper(BoxToken boxToken, OrderBooking orderBooking) {
		this(boxToken);
		this.setOrderStatus(orderBooking.getOrderStatus());
	}
	
	public String getToken() {
		return token;
	}

	public void setToken(String token) {
		this.token = token;
	}

	public boolean isActive() {
		return isActive;
	}

	public void setActive(boolean isActive) {
		this.isActive = isActive;
	}

	public Date getCreateDate() {
		return createDate;
	}

	public void setCreateDate(Date createDate) {
		this.createDate = createDate;
	}

	public Date getUsedDate() {
		return usedDate;
	}

	public void setUsedDate(Date usedDate) {
		this.usedDate = usedDate;
	}

	public String getUsedBy() {
		return usedBy;
	}

	public void setUsedBy(String usedBy) {
		this.usedBy = usedBy;
	}

	public String getOrderCode() {
		return orderCode;
	}

	public void setOrderCode(String orderCode) {
		this.orderCode = orderCode;
	}

	public String getHubCode() {
		return hubCode;
	}

	public void setHubCode(String hubCode) {
		this.hubCode = hubCode;
	}

	public Long getOrderId() {
		return orderId;
	}

	public void setOrderId(Long orderId) {
		this.orderId = orderId;
	}

	public Long getBoxId() {
		return boxId;
	}

	public void setBoxId(Long boxId) {
		this.boxId = boxId;
	}

	public OrderStatus getOrderStatus() {
		return orderStatus;
	}

	public void setOrderStatus(OrderStatus orderStatus) {
		this.orderStatus = orderStatus;
	}

	public String getPhoneNumber() {
		return phoneNumber;
	}

	public void setPhoneNumber(String phoneNumber) {
		this.phoneNumber = phoneNumber;
	}

	public ParcelDimension getParcelSize() {
		return parcelSize;
	}

	public void setParcelSize(ParcelDimension parcelSize) {
		this.parcelSize = parcelSize;
	}

	public String getBoxCode() {
		return boxCode;
	}

	public void setBoxCode(String boxCode) {
		this.boxCode = boxCode;
	}

	public String getDriverBoard() {
		return driverBoard;
	}

	public void setDriverBoard(String driverBoard) {
		this.driverBoard = driverBoard;
	}

	public OrderType getOrderType() {
		return orderType;
	}

	public void setOrderType(OrderType orderType) {
		this.orderType = orderType;
	}

	public String getWaybill() {
		return waybill;
	}

	public void setWaybill(String waybill) {
		this.waybill = waybill;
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

	public BoxActionType getTokenType() {
		return tokenType;
	}

	public void setTokenType(BoxActionType tokenType) {
		this.tokenType = tokenType;
	}

	public String getOrderMode() {
		return orderMode;
	}

	public void setOrderMode(String orderMode) {
		this.orderMode = orderMode;
	}
}
