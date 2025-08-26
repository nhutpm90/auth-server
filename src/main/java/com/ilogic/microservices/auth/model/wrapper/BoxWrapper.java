package com.ilogic.microservices.auth.model.wrapper;

import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

import com.ilogic.microservices.auth.model.Box;
import com.ilogic.microservices.auth.model.BoxGoodsStatus;
import com.ilogic.microservices.auth.model.BoxOpenStatus;
import com.ilogic.microservices.auth.model.BoxSize;
import com.ilogic.microservices.auth.model.SubBox;
import com.ilogic.microservices.auth.model.selling.BoxSellingWrapper;
import com.ilogic.microservices.auth.model.selling.ProductWrapper;
import com.ilogic.microservices.model.order.OrderStatus;

public class BoxWrapper {
	private Long id;
	private String code;
	private BoxSize boxSize;
	private List<SubBoxWrapper> orderCodes;
	private BoxGoodsStatus boxGoodsStatus;
	private BoxOpenStatus boxOpenStatus;
	private String driverBooard;
	private Date updated;
	private Boolean active;

	// selling begin
	private BoxSellingWrapper boxSelling;
	private ProductWrapper productWrapper;
	// selling end

	private String waybillNo;
	private OrderStatus orderStatus;
	
	private Boolean assignedBox;
	private Long userId;
	private String phoneNumber;
	private String email;
	
	private String token;
	
	public BoxWrapper() {

	}

	public BoxWrapper(String code) {
		this.setCode(code);
	}

	public BoxWrapper(String code, BoxOpenStatus boxOpenStatus) {
		this(code);
		this.setBoxOpenStatus(boxOpenStatus);
	}

	public BoxWrapper(String boxCode, Date updated) {
		this.setCode(boxCode);
		this.setUpdated(updated);
	}

	public BoxWrapper(String boxCode, BoxSize boxSize) {
		this.setCode(boxCode);
		this.setBoxSize(boxSize);
		this.setBoxGoodsStatus(BoxGoodsStatus.NOTHING);
		this.setBoxOpenStatus(BoxOpenStatus.CLOSE);
	}

	public BoxWrapper(String driverBoard, String boxCode, BoxSize boxSize) {
		this(boxCode, boxSize);
		this.setDriverBooard(driverBoard);
	}

	public BoxWrapper(String driverBoard, Long boxId, String boxCode, BoxSize boxSize, BoxGoodsStatus goodsStatus,
			BoxOpenStatus openStatus) {
		this.setId(boxId);
		this.setBoxSize(boxSize);
		this.setCode(boxCode);
		this.setBoxGoodsStatus(goodsStatus);
		this.setBoxOpenStatus(openStatus);
		this.setDriverBooard(driverBoard);
	}

	public BoxWrapper(Box box) {
		this(box.getDriverBoard(), box.getId(), box.getCode(), box.getBoxSize(), box.getBoxGoodsStatus(),
				box.getBoxOpenStatus());
		this.setOrderCodes(box.getSubBoxes().stream().map(sb -> new SubBoxWrapper(sb)).collect(Collectors.toList()));
		this.setUpdated(box.getUpdated());
		this.setActive(box.getActive());
		this.setAssignedBox(box.getAssignedBox());
		this.setUserId(box.getUserId());
		this.setPhoneNumber(box.getPhoneNumber());
		this.setEmail(box.getEmail());
	}

	public BoxWrapper(Box box, boolean orderInfo) {
		this(box.getDriverBoard(), box.getId(), box.getCode(), box.getBoxSize(), box.getBoxGoodsStatus(),
				box.getBoxOpenStatus());
		this.setUpdated(box.getUpdated());
		if (orderInfo) {
			this.setOrderCodes(
					box.getSubBoxes().stream().map(sb -> new SubBoxWrapper(sb)).collect(Collectors.toList()));
		}
	}

	public BoxWrapper(Box box, List<SubBox> subBoxes) {
		this(box.getDriverBoard(), box.getId(), box.getCode(), box.getBoxSize(), box.getBoxGoodsStatus(),
				box.getBoxOpenStatus());
		this.setOrderCodes(subBoxes.stream().map(sb -> new SubBoxWrapper(sb)).collect(Collectors.toList()));
	}

	public BoxWrapper(String boxCode, Boolean assignedBox, String phoneNumber, String email, String token) {
		super();
		this.code = boxCode;
		this.assignedBox = assignedBox;
		this.phoneNumber = phoneNumber;
		this.email = email;
		this.token = token;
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

	public String getDriverBooard() {
		return driverBooard;
	}

	public void setDriverBooard(String driverBooard) {
		this.driverBooard = driverBooard;
	}

	public List<SubBoxWrapper> getOrderCodes() {
		return orderCodes;
	}

	public void setOrderCodes(List<SubBoxWrapper> orderCodes) {
		this.orderCodes = orderCodes;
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

	public BoxSellingWrapper getBoxSelling() {
		return boxSelling;
	}

	public void setBoxSelling(BoxSellingWrapper boxSelling) {
		this.boxSelling = boxSelling;
	}

	public ProductWrapper getProductWrapper() {
		return productWrapper;
	}

	public void setProductWrapper(ProductWrapper productWrapper) {
		this.productWrapper = productWrapper;
	}

	public OrderStatus getOrderStatus() {
		return orderStatus;
	}

	public void setOrderStatus(OrderStatus orderStatus) {
		this.orderStatus = orderStatus;
	}

	public String getWaybillNo() {
		return waybillNo;
	}

	public void setWaybillNo(String waybillNo) {
		this.waybillNo = waybillNo;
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

	public Long getUserId() {
		return userId;
	}

	public void setUserId(Long userId) {
		this.userId = userId;
	}
}
