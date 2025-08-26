package com.ilogic.microservices.auth.model.order;

public enum GoodsCategory {	
	MIXED,
	FASHION,
	ELECTRONIC,
	COSMETIC,
	//FMCG,
	FOOD,
	DOCUMENT,
	//TOY,
	GIFT,
	HOUSING,
	//BULKY,
	//OTHERS,
	HANDLE_WITH_CARE;
	
	public static GoodsCategory retrieveCategory(GoodsCategory cat) {
		if (cat == null) {
			return GoodsCategory.MIXED;
		}		
		return cat;
	}
}
