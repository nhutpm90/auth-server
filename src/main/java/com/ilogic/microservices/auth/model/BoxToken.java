package com.ilogic.microservices.auth.model;

import java.util.Date;

import javax.persistence.Entity;
import javax.persistence.EnumType;
import javax.persistence.Enumerated;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.OneToOne;

import com.ilogic.microservices.auth.model.order.OrderBooking;
import com.ilogic.microservices.auth.model.order.ParcelDimension;

/**
 * 
 * @author ilogic
 *
 */
@Entity
public class BoxToken {

	@Id
	@GeneratedValue(strategy = GenerationType.AUTO)
	private Long id;
	
	private String token;
	@OneToOne
	private Box box;
	@OneToOne
	private OrderBooking order;
	@OneToOne
	private Hub hub;
	
	@Enumerated(EnumType.STRING)
	private ParcelDimension parcelDimenstion; //this field is used to save the dimension of one package within an order
	private boolean isActive;
	
	@Enumerated(EnumType.STRING)
	private BoxActionType boxTokenType; 
	
	private Date createDate;
	private Date usedDate;
	private String usedBy;
	
	private String smsCodeResult;
	private String phoneNumber;
	
	// used for manual open box
	private Boolean oneTimeUse;
	
	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public String getToken() {
		return token;
	}

	public void setToken(String token) {
		this.token = token;
	}

	public Box getBox() {
		return box;
	}

	public void setBox(Box box) {
		this.box = box;
	}

	public OrderBooking getOrder() {
		return order;
	}

	public void setOrder(OrderBooking order) {
		this.order = order;
	}

	public Hub getHub() {
		return hub;
	}

	public void setHub(Hub hub) {
		this.hub = hub;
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

	public boolean isActive() {
		return isActive;
	}

	public void setActive(boolean isActive) {
		this.isActive = isActive;
	}

	public ParcelDimension getParcelDimension() {
		return parcelDimenstion;
	}

	public void setParcelDimension(ParcelDimension parcelDimenstion) {
		this.parcelDimenstion = parcelDimenstion;
	}

	public BoxActionType getBoxTokenType() {
		return boxTokenType;
	}

	public void setBoxTokenType(BoxActionType boxActionType) {
		this.boxTokenType = boxActionType;
	}

	public String getSmsCodeResult() {
		return smsCodeResult;
	}

	public void setSmsCodeResult(String smsCodeResult) {
		this.smsCodeResult = smsCodeResult;
	}

	/**
	 * @return the phoneNumber
	 */
	public String getPhoneNumber() {
		return phoneNumber;
	}

	/**
	 * @param phoneNumber the phoneNumber to set
	 */
	public void setPhoneNumber(String phoneNumber) {
		this.phoneNumber = phoneNumber;
	}

	public Boolean getOneTimeUse() {
		return oneTimeUse;
	}

	public void setOneTimeUse(Boolean oneTimeUse) {
		this.oneTimeUse = oneTimeUse;
	}
}
