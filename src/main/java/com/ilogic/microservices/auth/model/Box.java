package com.ilogic.microservices.auth.model;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import javax.persistence.ElementCollection;
import javax.persistence.Entity;
import javax.persistence.EnumType;
import javax.persistence.Enumerated;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.PreUpdate;

import com.ilogic.microservices.auth.model.order.BoxCapacity;

@Entity
public class Box {
	
	@Id
	@GeneratedValue(strategy = GenerationType.AUTO)
	private Long id;

	private String code;

	@Enumerated(EnumType.STRING)
	private BoxSize boxSize;

	private String driverBoard;

	@Enumerated(EnumType.STRING)
	private BoxGoodsStatus boxGoodsStatus;
	
	// Only applicable for Sweet-Box
	@Enumerated(EnumType.STRING)
	private BoxOpenStatus boxOpenStatus;

	// Each cell (box) can contains 1 or more packages (orders)
	// So it may have multiple sub-boxes
	@ElementCollection
	List<SubBox> subBoxes = new ArrayList<SubBox>();;

	@Enumerated(EnumType.STRING)
	private HubType boxType = HubType.HUB_AUTO;

	private Integer boxCapacity;
	private Boolean active = true;
	private Date updated;
	
	private Boolean assignedBox;
	private Long userId;
	private String phoneNumber;
	private String email;
	private String token;
	private Boolean syncToken;
	private String updatedBy;
	
	@PreUpdate
	protected void onUpdate() {
		this.setUpdated(new Date());
	}

	public Box(String code, BoxSize boxSize, String driverBoard, HubType boxType) {
		this.code = code;
		this.boxSize = boxSize;
		this.driverBoard = driverBoard;
		this.boxGoodsStatus = BoxGoodsStatus.NOTHING;
		this.boxOpenStatus = BoxOpenStatus.CLOSE;
		this.boxType = boxType;
		if (boxType == HubType.HUB_AUTO) {
			this.setBoxCapacity(1);
		} else {
			this.setBoxCapacity(BoxCapacity.Capacity.get(this.boxSize));
		}
	}

	private Box() {
		super();
	}

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public String getCode() {
		return code;
	}

	public void setCode(String code) {
		this.code = code;
	}

	public BoxSize getBoxSize() {
		return boxSize;
	}

	public void setBoxSize(BoxSize boxSize) {
		this.boxSize = boxSize;
	}

	public BoxGoodsStatus getBoxGoodsStatus() {
		return boxGoodsStatus;
	}

	public void setBoxGoodsStatus(BoxGoodsStatus boxGoodsStatus) {
		this.boxGoodsStatus = boxGoodsStatus;
	}

	public BoxOpenStatus getBoxOpenStatus() {
		return boxOpenStatus;
	}

	public void setBoxOpenStatus(BoxOpenStatus boxOpenStatus) {
		this.boxOpenStatus = boxOpenStatus;
	}

	public String getDriverBoard() {
		return driverBoard;
	}

	public void setDriverBoard(String driverBoard) {
		this.driverBoard = driverBoard;
	}

	public HubType getBoxType() {
		return boxType;
	}

	public void setBoxType(HubType boxType) {
		this.boxType = boxType;
	}

	public Integer getBoxCapacity() {
		return boxCapacity;
	}

	public void setBoxCapacity(Integer boxCapacity) {
		this.boxCapacity = boxCapacity;
	}

	public List<SubBox> getSubBoxes() {
		return subBoxes;
	}

	public void setSubBoxes(List<SubBox> subBoxes) {
		this.subBoxes = subBoxes;
	}

	public Date getUpdated() {
		return updated;
	}

	public void setUpdated(Date updated) {
		this.updated = updated;
	}

	public Boolean getActive() {
		return active;
	}

	public void setActive(Boolean active) {
		this.active = active;
	}

	public Boolean getAssignedBox() {
		return assignedBox;
	}

	public void setAssignedBox(Boolean assignedBox) {
		this.assignedBox = assignedBox;
	}

	public String getPhoneNumber() {
		return phoneNumber;
	}

	public void setPhoneNumber(String phoneNumber) {
		this.phoneNumber = phoneNumber;
	}

	public String getEmail() {
		return email;
	}

	public void setEmail(String email) {
		this.email = email;
	}

	public String getToken() {
		return token;
	}

	public void setToken(String token) {
		this.token = token;
	}

	public Boolean getSyncToken() {
		return syncToken;
	}

	public void setSyncToken(Boolean syncToken) {
		this.syncToken = syncToken;
	}

	public String getUpdatedBy() {
		return updatedBy;
	}

	public void setUpdatedBy(String updatedBy) {
		this.updatedBy = updatedBy;
	}

	public Long getUserId() {
		return userId;
	}

	public void setUserId(Long userId) {
		this.userId = userId;
	}
}
