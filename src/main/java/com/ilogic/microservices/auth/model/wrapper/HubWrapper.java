package com.ilogic.microservices.auth.model.wrapper;

import java.util.Date;

import com.ilogic.microservices.auth.model.Box;
import com.ilogic.microservices.auth.model.Hub;
import com.ilogic.microservices.auth.model.HubType;
import com.ilogic.microservices.auth.util.DateUtil;

public class HubWrapper extends BaseHubWrapper {
	private BoxInfoWrapper boxInfo;		
		
	
	public HubWrapper(Hub hub) {		
		super(hub);
	}
	
	public HubWrapper(Hub hub, Box box) {	
		this(hub);
		if (box != null) {
			BoxInfoWrapper boxWrapper = new BoxInfoWrapper(box.getCode(), 
					box.getBoxSize(), box.getBoxGoodsStatus());		
			this.setBoxInfo(boxWrapper);
		}
	}
	
	public HubWrapper(Hub hub, int liveMinutes, Box box) {	
		this(hub, box);
		this.liveCheck(hub.getHubType(), hub.getLiveUpdated(), liveMinutes); 
	}
	
	private void liveCheck(HubType type, Date liveUpdated, int liveMinutes){
		// Live or lost connection
		if (HubType.HUB_AUTO.equals(type)) {
			Long diff = DateUtil.getDifferenceMinutes(liveUpdated, new Date());
			this.setLive((diff <= liveMinutes));
		}
	}

	public BoxInfoWrapper getBoxInfo() {
		return boxInfo;
	}

	public void setBoxInfo(BoxInfoWrapper boxInfo) {
		this.boxInfo = boxInfo;
	}

}
