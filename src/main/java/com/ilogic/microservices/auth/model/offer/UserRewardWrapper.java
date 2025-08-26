package com.ilogic.microservices.auth.model.offer;

import java.util.List;

public class UserRewardWrapper {

	private List<UserReward> deliveryServices;
	private List<UserReward> boxServices;

	public List<UserReward> getDeliveryServices() {
		return deliveryServices;
	}

	public void setDeliveryServices(List<UserReward> deliveryServices) {
		this.deliveryServices = deliveryServices;
	}

	public List<UserReward> getBoxServices() {
		return boxServices;
	}

	public void setBoxServices(List<UserReward> boxServices) {
		this.boxServices = boxServices;
	}

}