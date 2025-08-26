package com.ilogic.microservices.auth.model.wrapper;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import com.ilogic.microservices.auth.model.Role;
import com.ilogic.microservices.auth.model.external.wrapper.ExternalOrderPartialWrapper;
import com.ilogic.microservices.auth.model.order.MileInfo;
import com.ilogic.microservices.auth.model.order.OrderBooking;

public class OrderWrapper extends BaseOrderWrapper{	

	private Long mileInfoId;
	private Date mileUpdatedDate;	
	
	private String assignee;
	private Role assigneeRole;
	private Long driverEarning;
	
	private String provider;
	
	public OrderWrapper(OrderBooking order, MileInfo mileInfo) {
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
			
			this.setProvider(mileInfo.getPartner());
		} 
	}

	public OrderWrapper(OrderBooking order) {
		super(order);
		this.setAssignee(order.getShipper());
		this.setAssigneeRole(order.getShipperRole());
		this.setDriverEarning(order.getDriverEarning());
		this.setProvider(order.getPartner());
	}
	
	public static List<OrderWrapper> wrapOrderList(List<OrderBooking> ordList) {
		List<OrderWrapper> lst = new ArrayList<OrderWrapper>();
		if ((ordList != null) && ordList.size() > 0) {
			for (OrderBooking ord : ordList) {
				OrderWrapper wrp = new OrderWrapper(ord);
				lst.add(wrp);
			}
		}

		return lst;
	}

	public String getAssignee() {
		return assignee;
	}
	public void setAssignee(String assignee) {
		this.assignee = assignee;
	}

	public Long getDriverEarning() {
		return driverEarning;
	}
	public void setDriverEarning(Long driverEarning) {
		this.driverEarning = driverEarning;
	}

	public Long getMileInfoId() {
		return mileInfoId;
	}
	public void setMileInfoId(Long mileInfoId) {
		this.mileInfoId = mileInfoId;
	}

	public Role getAssigneeRole() {
		return assigneeRole;
	}
	public void setAssigneeRole(Role assigneeRole) {
		this.assigneeRole = assigneeRole;
	}

	public Date getMileUpdatedDate() {
		return mileUpdatedDate;
	}
	public void setMileUpdatedDate(Date mileUpdatedDate) {
		this.mileUpdatedDate = mileUpdatedDate;
	}

	public String getProvider() {
		return provider;
	}

	public void setProvider(String provider) {
		this.provider = provider;
	}
}
