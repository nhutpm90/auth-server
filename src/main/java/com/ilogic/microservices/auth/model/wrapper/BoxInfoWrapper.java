package com.ilogic.microservices.auth.model.wrapper;

import com.ilogic.microservices.auth.model.BoxGoodsStatus;
import com.ilogic.microservices.auth.model.BoxSize;

public class BoxInfoWrapper {
	
	private String code;
	private BoxSize boxSize;
	private BoxGoodsStatus boxStatus;
		
	public BoxInfoWrapper(){		
	}
	
	public BoxInfoWrapper(String boxCode, BoxSize boxSize) {
		this.setCode(boxCode);
		this.setBoxSize(boxSize);		
	}	

	public BoxInfoWrapper(String boxCode, BoxSize boxSize, BoxGoodsStatus boxStatus) {
		this(boxCode, boxSize);
		this.setBoxStatus(boxStatus);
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

	public BoxGoodsStatus getBoxStatus() {
		return boxStatus;
	}

	public void setBoxStatus(BoxGoodsStatus boxStatus) {
		this.boxStatus = boxStatus;
	}
	
	
}
