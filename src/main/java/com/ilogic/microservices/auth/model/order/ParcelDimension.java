package com.ilogic.microservices.auth.model.order;

import java.util.HashMap;
import java.util.Map;

public enum ParcelDimension {	
	SMALL_SIZED(new Long(50), new Long(40), new Long(12), new Double(1)), 
	MEDIUM_SIZED(new Long(50), new Long(40), new Long(22), new Double(3)),
	LARGE_SIZED(new Long(50), new Long(40), new Long(38), new Double(5)), 
	BULKY();
	
	private Double weight; // kg
	private String description; 
	private Long maxEdge; 
	private Long mediumEdge; 
	private Long minEdge; 
	
	ParcelDimension(){		
	}
	
	ParcelDimension(Long maxEdge, Long mediumEdge, Long minEdge, Double weight) {
		this.maxEdge = maxEdge;
		this.mediumEdge = mediumEdge;
		this.minEdge = minEdge;
		this.weight = weight;
		this.description = this.maxEdge + "x" + mediumEdge + "x" + minEdge + " cm";
	}

	public Double weight() {
		return weight;
	}
	
	public String description() {
		return description;
	}
	
	public Long maxEdge() {
		return maxEdge;
	}
	
	public Long mediumEdge() {
		return mediumEdge;
	}
	
	public Long minEdge() {
		return minEdge;
	}
	
	
	public static Map<ParcelDimension, String> getSizeDescription() {
		Map<ParcelDimension, String> mapDes = new HashMap<ParcelDimension, String>();
		mapDes.put(ParcelDimension.SMALL_SIZED, ParcelDimension.SMALL_SIZED.description());
		mapDes.put(ParcelDimension.MEDIUM_SIZED, ParcelDimension.MEDIUM_SIZED.description());
		mapDes.put(ParcelDimension.LARGE_SIZED, ParcelDimension.LARGE_SIZED.description());
		return mapDes;
	}
	
	public static ParcelDimension suggestSize(Long extraMediumEdge, Long length, Long width, Long height){
		ParcelDimension parcelSize = null;
		if ((length != null) && (length > 0)
				&& (width != null) && (width > 0)
				&& (height != null) && (height > 0)) {
			Long maxVal = length > width ? length : width;
			maxVal = maxVal > height ? maxVal : height;
	
			Long minVal = length < width ? length: width;
			minVal = minVal < height ? minVal: height;
			
			Long medVal = length; 
			if (maxVal >= width && width >= minVal) {
				medVal = width;
			} else if (maxVal >= height && height >= minVal) {
				medVal = height;
			}			

			if ((maxVal < ParcelDimension.SMALL_SIZED.maxEdge()) 
				&& (medVal + extraMediumEdge < ParcelDimension.SMALL_SIZED.mediumEdge())
				&& (minVal < ParcelDimension.SMALL_SIZED.minEdge())){
				parcelSize = ParcelDimension.SMALL_SIZED;
			} else if ((maxVal < ParcelDimension.MEDIUM_SIZED.maxEdge()) 
				&& (medVal + extraMediumEdge < ParcelDimension.MEDIUM_SIZED.mediumEdge())
				&& (minVal < ParcelDimension.MEDIUM_SIZED.minEdge())){
				parcelSize = ParcelDimension.MEDIUM_SIZED;
			} else if ((maxVal < ParcelDimension.LARGE_SIZED.maxEdge()) 
				&& (medVal + extraMediumEdge < ParcelDimension.LARGE_SIZED.mediumEdge())
				&& (minVal < ParcelDimension.LARGE_SIZED.minEdge())){
				parcelSize = ParcelDimension.LARGE_SIZED;
			}			
		}
		return parcelSize;
	}
}
