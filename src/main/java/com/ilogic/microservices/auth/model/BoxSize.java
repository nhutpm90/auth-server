package com.ilogic.microservices.auth.model;

import com.ilogic.microservices.auth.model.order.ParcelDimension;

public enum BoxSize {
	B_SMALL,
	B_MEDIUM,
	B_LARGE;
	
	public static BoxSize retrieveBoxSize(ParcelDimension parcelSize) {
		BoxSize matchingBoxSize = null;
		switch (parcelSize) {
		case SMALL_SIZED:
			matchingBoxSize = BoxSize.B_SMALL;
			break;
		case MEDIUM_SIZED:
			matchingBoxSize = BoxSize.B_MEDIUM;
			break;
		case LARGE_SIZED:
			matchingBoxSize = BoxSize.B_LARGE;
			break;
		default:
			break;
		}
		return matchingBoxSize;
	}
}
