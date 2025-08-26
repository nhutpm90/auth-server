package com.ilogic.microservices.auth.model.external.wrapper;

import java.util.HashMap;
import java.util.Map;

import com.ilogic.microservices.auth.model.BoxSize;
import com.ilogic.microservices.auth.model.Hub;
import com.ilogic.microservices.auth.model.order.ParcelDimension;

public class ExternalHubDetailWrapper extends ExternalHubInfoWrapper{
	
	private Map<ParcelDimension, Long> boxCapacity;
	private Map<ParcelDimension, String> boxDescription;

	public ExternalHubDetailWrapper(Hub hub){
		super(hub);
		this.setBoxCapacity(this.sizeMapping(hub.getCapacity()));
		this.setBoxDescription(ParcelDimension.getSizeDescription());
	}

	public Map<ParcelDimension, Long> getBoxCapacity() {
		return boxCapacity;
	}

	public void setBoxCapacity(Map<ParcelDimension, Long> boxCapacity) {
		this.boxCapacity = boxCapacity;
	}
	
	private Map<ParcelDimension, Long> sizeMapping(Map<BoxSize, Long> capacity) {
		Map<ParcelDimension, Long> ret = new HashMap<ParcelDimension, Long>();
		if (capacity.containsKey(BoxSize.B_SMALL)) {
			ret.put(ParcelDimension.SMALL_SIZED, capacity.get(BoxSize.B_SMALL));
		}
		if (capacity.containsKey(BoxSize.B_MEDIUM)) {
			ret.put(ParcelDimension.MEDIUM_SIZED, capacity.get(BoxSize.B_MEDIUM));
		}
		if (capacity.containsKey(BoxSize.B_LARGE)) {
			ret.put(ParcelDimension.LARGE_SIZED, capacity.get(BoxSize.B_LARGE));
		}		
		return ret;
	}

	public Map<ParcelDimension, String> getBoxDescription() {
		return boxDescription;
	}

	public void setBoxDescription(Map<ParcelDimension, String> boxDescription) {
		this.boxDescription = boxDescription;
	}
}
