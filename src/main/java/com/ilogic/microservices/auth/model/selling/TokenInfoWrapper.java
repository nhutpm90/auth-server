package com.ilogic.microservices.auth.model.selling;

public class TokenInfoWrapper {

	private PickupTokenWrapper pickup;
	private DropOffTokenWrapper dropOff;

	public PickupTokenWrapper getPickup() {
		return pickup;
	}

	public void setPickup(PickupTokenWrapper pickup) {
		this.pickup = pickup;
	}

	public DropOffTokenWrapper getDropOff() {
		return dropOff;
	}

	public void setDropOff(DropOffTokenWrapper dropOff) {
		this.dropOff = dropOff;
	}

}