package com.ilogic.microservices.auth.model.wrapper;

import com.ilogic.microservices.auth.model.order.GoodsCategory;
import com.ilogic.microservices.auth.model.order.GoodsGroup;

public class GoodsWrapper {
	private GoodsGroup group;
	private GoodsCategory category;
	private String icon; // URL of icon asset
	
	public GoodsWrapper(){		
	}
	
	public GoodsCategory getCategory() {
		return category;
	}
	public void setCategory(GoodsCategory category) {
		this.category = category;
	}
	public String getIcon() {
		return icon;
	}
	public void setIcon(String icon) {
		this.icon = icon;
	}
	
}
