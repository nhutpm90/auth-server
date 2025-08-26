package com.ilogic.microservices.auth.util;

import java.util.ArrayList;
import java.util.List;

import com.ilogic.microservices.auth.model.Box;
import com.ilogic.microservices.auth.model.BoxGoodsStatus;
import com.ilogic.microservices.auth.model.BoxSize;
import com.ilogic.microservices.auth.model.HubType;
import com.ilogic.microservices.auth.model.SubBox;
import com.ilogic.microservices.auth.model.order.OrderBooking;
import com.ilogic.microservices.auth.model.order.Parcel;
import com.ilogic.microservices.auth.model.order.ParcelDimension;

public class BoxUtil {
	public static Box reserveSubBoxForOrder(Box box, ParcelDimension parcelSize, String orderCode) {
		if (box == null) {
			return null;
		}
		SubBox subBox = new SubBox(orderCode, parcelSize, BoxGoodsStatus.RESERVED);
		box.getSubBoxes().add(subBox);
		return box;
	}
	
	public static Box reserveSubBoxForOrder(Box box, String orderCode) {
		if (box == null) {
			return null;
		}
		SubBox subBox = new SubBox(orderCode, BoxGoodsStatus.RESERVED);
		box.getSubBoxes().add(subBox);
		return box;
	}
	
	public static List<Box> chooseBox(List<Box> chosenBoxes, List<Box> availableBoxes, 
			String orderCode, ParcelDimension dimension){
		for (Box box : availableBoxes) {
			// this box is already choosen for previous parcel
			if (chosenBoxes.stream().anyMatch(b -> b.getId() == box.getId())) {
				continue;
			}
			if (ConditionUtil.checkBoxSizeWithOrderSize(box.getBoxType(), box.getBoxSize(), dimension)) {
				SubBox subBox = new SubBox(orderCode, dimension, BoxGoodsStatus.RESERVED);
				box.getSubBoxes().add(subBox);
				// Each cell of Sweet-box only contains unique parcel
				if (box.getBoxType() == HubType.HUB_AUTO) {
					box.setBoxGoodsStatus(BoxGoodsStatus.RESERVED);
				}
				chosenBoxes.add(box);
				break;
			}
		}
		
		return chosenBoxes;
	}
	
	public static List<Box> filterBoxByParcels(List<Box> availableBoxes, 
			List<Parcel> parcels, String orderCode, String boxMode) {
		List<Box> boxes = new ArrayList<>();
		ParcelDimension dimension = ParcelDimension.SMALL_SIZED;
		switch (boxMode) {
		case AuthConstant.SINGLE_BOX:
			dimension = parcels.get(0).getSize();
			boxes = BoxUtil.chooseBox(boxes, availableBoxes,
					orderCode, dimension);	
			break;
		default: // Multiple boxes for different parcels
			for (Parcel parcel : parcels) {
				dimension = parcel.getSize();
				boxes = BoxUtil.chooseBox(boxes, availableBoxes,
						orderCode, dimension);				
			}
			break;
		}		
		return boxes;
	}
	/**
	 * Return a subBox object if there 's an order code in box equals to a given order code, otherwise null
	 * 
	 * @param box
	 * @param orderCode
	 * @return
	 */
	public static SubBox searchOrderInBox(Box box, String orderCode) {
		SubBox result = box.getSubBoxes().stream().filter(sb -> sb.getOrderCode().equalsIgnoreCase(orderCode)).findAny().orElse(null);
		return result;
	}
	
	public static BoxSize upBoxSize(BoxSize boxSize) {
		BoxSize upSize = null;
		switch (boxSize) {
		case B_SMALL:
			upSize = BoxSize.B_MEDIUM;
			break;
		case B_MEDIUM:
			upSize = BoxSize.B_LARGE;
			break;
		default:
			break;
		}
		return upSize;
	}
	
	public static BoxSize convertBoxSize(ParcelDimension parcelSize) {
		BoxSize boxSize = BoxSize.B_SMALL;
		switch (parcelSize) {
		case SMALL_SIZED:
			boxSize = BoxSize.B_SMALL;
			break;
		case MEDIUM_SIZED:
			boxSize = BoxSize.B_MEDIUM;
			break;
		case LARGE_SIZED:
			boxSize = BoxSize.B_LARGE;
			break;
		default:
			break;
		}
		return boxSize;
	}
	
	public static ParcelDimension convertParcelSize(BoxSize boxSize) {
		ParcelDimension parcelSize = ParcelDimension.SMALL_SIZED;
		switch (boxSize) {
		case B_SMALL:
			parcelSize = ParcelDimension.SMALL_SIZED;
			break;
		case B_MEDIUM:
			parcelSize = ParcelDimension.MEDIUM_SIZED;
			break;
		case B_LARGE:
			parcelSize = ParcelDimension.LARGE_SIZED;
			break;
		default:
			break;
		}
		return parcelSize;
	}

}
