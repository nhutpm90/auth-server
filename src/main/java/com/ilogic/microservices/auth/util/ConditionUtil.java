package com.ilogic.microservices.auth.util;

import java.util.ArrayList;
import java.util.List;

import com.ilogic.microservices.auth.model.BoxSize;
import com.ilogic.microservices.auth.model.ConditionType;
import com.ilogic.microservices.auth.model.HubType;
import com.ilogic.microservices.auth.model.order.ParcelDimension;

public class ConditionUtil {
	/**
	 * 
	 * @param cond
	 * @param value 
	 * @param conditionValue 
	 * @return
	 */
	public static boolean isMatch(ConditionType cond, Long value,
			Long conditionValue) {
		boolean ret = false;
		switch (cond) {
			case LESS:
				if (value < conditionValue) {
					ret = true;
				}
				break;
			case LESS_OR_EQUAL:
				if (value <= conditionValue) {
					ret = true;
				}
				break;
			case GREATER:
				if (value > conditionValue) {
					ret = true;
				}
				break;
			case GREATER_OR_EQUAL:
				if (value >= conditionValue) {
					ret = true;
				}
				break;
			case NOT_EQUAL:
				if (value != conditionValue) {
					ret = true;
				}
				break;
			case EQUAL:
				if (value == conditionValue) {
					ret = true;
				}
				break;
			default:
				break;
		}
	
		return ret;
	}
	
	public static boolean checkBoxSizeWithOrderSize(HubType hubType, BoxSize boxSize, ParcelDimension orderSize) {
		List<ParcelDimension> orderAvailableSize = new ArrayList<ParcelDimension>();

		switch (boxSize) {
		case B_SMALL:
			orderAvailableSize.add(ParcelDimension.SMALL_SIZED);
			break;
		case B_MEDIUM:
			orderAvailableSize.add(ParcelDimension.SMALL_SIZED);
			orderAvailableSize.add(ParcelDimension.MEDIUM_SIZED);
			if (HubType.HUB_MANUAL.equals(hubType)) {
				orderAvailableSize.add(ParcelDimension.LARGE_SIZED);
			}			
			break;
		case B_LARGE:
			orderAvailableSize.add(ParcelDimension.SMALL_SIZED);
			orderAvailableSize.add(ParcelDimension.MEDIUM_SIZED);
			orderAvailableSize.add(ParcelDimension.LARGE_SIZED);
			if (HubType.HUB_MANUAL.equals(hubType)) {
				orderAvailableSize.add(ParcelDimension.BULKY);
			}	
			break;
		}

		return orderAvailableSize.stream().anyMatch(s -> orderSize == s);
	}
	
}
