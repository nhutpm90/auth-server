package com.ilogic.microservices.auth.model.wrapper;

import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.Map.Entry;

import com.ilogic.microservices.auth.model.operation.OrderLinehaulReport;
import com.ilogic.microservices.auth.model.operation.OrderReport;
import com.ilogic.microservices.auth.model.order.MileInfo;
import com.ilogic.microservices.auth.model.order.OrderBooking;
import com.ilogic.microservices.model.order.OrderType;

public class OrderReportWrapper {
	// Make reserve & put parcel to box
	private Long reservedPickupBoxMs;
	// Put parcel to & collect from box
	private Long usedPickupBoxMs;
	// Total of Reserved & Used time (ms)
	private Long occupiedPickupBoxMs;
	
	private Long reservedDropoffBoxMs;
	private Long usedDropoffBoxMs;	
	private Long occupiedDropoffBoxMs;
	
	// Linehaul transportation <Mile route, linehaul ms>
	private Map<String, Long> linehaulMs;
	// Collected from Sender & delivered to Receiver/returned to Sender
	private Long operationMs;
	// Created & delivered to Receiver/returned to Sender
	private Long totalMs;
	
	public OrderReportWrapper(OrderReport report, OrderBooking ord, boolean boxDataOnly) {
		Date now = new Date();
		Long msCollectedTime = null;
		if (report != null) {
			msCollectedTime = report.getCollectTime() != null ? 
					report.getCollectTime().getTime() : null;
			Long msCreatedTime = ord.getCreated() != null ? 
					ord.getCreated().getTime() : null;
			Long msDeliveredTime = ord.getDelivered() != null ? 
					ord.getDelivered().getTime() : null;
			// Total time
			if ((msCreatedTime != null) && (msDeliveredTime != null)) {
				this.setTotalMs(msDeliveredTime - msCreatedTime);
			}
					
			if (!OrderType.isBookingType(ord.getOrderType())) {
				// Pickup Box
				Long msReservedPickupTime = report.getReservedPickupBoxTime() != null ? 
						report.getReservedPickupBoxTime().getTime() : null;
				Long msPutPickupTime = report.getPutPickupBoxTime() != null ? 
						report.getPutPickupBoxTime().getTime() : null;
				Long msCollectPickupTime = report.getCollectPickupBoxTime() != null ? 
						report.getCollectPickupBoxTime().getTime() : null;
		
				if ((msReservedPickupTime != null) && (msPutPickupTime != null)) {
					this.setReservedPickupBoxMs(msPutPickupTime - msReservedPickupTime);
				}
				if (msPutPickupTime != null) {
					if (msCollectPickupTime != null) {
						this.setUsedPickupBoxMs(msCollectPickupTime - msPutPickupTime);
					} else {
						this.setUsedPickupBoxMs(now.getTime() - msPutPickupTime);
					}
				}
				if ((msReservedPickupTime != null) && (msCollectPickupTime != null)) {
					this.setOccupiedPickupBoxMs(msCollectPickupTime - msReservedPickupTime);
				}
				// Linehaul time
				if ((!boxDataOnly) && (report.getLinehaulTime() != null)) {
					linehaulMs = new HashMap<String, Long>();
					for (Entry<Long, OrderLinehaulReport> linehaul: report.getLinehaulTime().entrySet()) {
						MileInfo mi = ord.getMileInfo(linehaul.getKey());
						if (mi != null) {
							String route = mi.getRoute();
							OrderLinehaulReport linehaulTime = linehaul.getValue();
							if ((linehaulTime != null) 
								&& (linehaulTime.getSendToLinehaulTime() != null) 
								&& (linehaulTime.getCollectFromLinehaulTime() != null)) {
								linehaulMs.put(route, 
										linehaulTime.getCollectFromLinehaulTime().getTime() - linehaulTime.getSendToLinehaulTime().getTime());
							} 
						}
					}
				}
			}
			
			// Dropoff Box
			Long msReservedDropoffTime = report.getReservedDropoffBoxTime() != null ? 
					report.getReservedDropoffBoxTime().getTime() : null;
			Long msPutDropoffTime = report.getPutDropoffBoxTime() != null ? 
					report.getPutDropoffBoxTime().getTime() : null;
			Long msCollectDropoffTime = report.getCollectDropoffBoxTime() != null ? 
					report.getCollectDropoffBoxTime().getTime() : null;
	
			if ((msReservedDropoffTime != null) && (msPutDropoffTime != null)) {
				this.setReservedDropoffBoxMs(msPutDropoffTime - msReservedDropoffTime);
			}
			if (msPutDropoffTime != null) {
				if (msCollectDropoffTime != null) {
					this.setUsedDropoffBoxMs(msCollectDropoffTime - msPutDropoffTime);
				} else { // Current used time
					this.setUsedDropoffBoxMs(now.getTime() - msPutDropoffTime);
				}
			}
			if ((msReservedDropoffTime != null) && (msCollectDropoffTime != null)) {
				this.setOccupiedDropoffBoxMs(msCollectDropoffTime - msReservedDropoffTime);
			}

			// Operation time
			if ((msCollectedTime != null) && (msDeliveredTime != null)) {
				this.setOperationMs(msDeliveredTime - msCollectedTime);
			}
		}		
	}

	public Long getReservedPickupBoxMs() {
		return reservedPickupBoxMs;
	}
	public void setReservedPickupBoxMs(Long reservedPickupBoxMs) {
		this.reservedPickupBoxMs = reservedPickupBoxMs;
	}
	public Long getUsedPickupBoxMs() {
		return usedPickupBoxMs;
	}
	public void setUsedPickupBoxMs(Long usedPickupBoxMs) {
		this.usedPickupBoxMs = usedPickupBoxMs;
	}
	public Long getOccupiedPickupBoxMs() {
		return occupiedPickupBoxMs;
	}
	public void setOccupiedPickupBoxMs(Long occupiedPickupBoxMs) {
		this.occupiedPickupBoxMs = occupiedPickupBoxMs;
	}
	public Long getReservedDropoffBoxMs() {
		return reservedDropoffBoxMs;
	}
	public void setReservedDropoffBoxMs(Long reservedDropoffBoxMs) {
		this.reservedDropoffBoxMs = reservedDropoffBoxMs;
	}
	public Long getUsedDropoffBoxMs() {
		return usedDropoffBoxMs;
	}
	public void setUsedDropoffBoxMs(Long usedDropoffBoxMs) {
		this.usedDropoffBoxMs = usedDropoffBoxMs;
	}
	public Long getOccupiedDropoffBoxMs() {
		return occupiedDropoffBoxMs;
	}
	public void setOccupiedDropoffBoxMs(Long occupiedDropoffBoxMs) {
		this.occupiedDropoffBoxMs = occupiedDropoffBoxMs;
	}
	public Long getTotalMs() {
		return totalMs;
	}
	public void setTotalMs(Long totalMs) {
		this.totalMs = totalMs;
	}
	public Long getOperationMs() {
		return operationMs;
	}
	public void setOperationMs(Long operationMs) {
		this.operationMs = operationMs;
	}
	public Map<String, Long> getLinehaulMs() {
		return linehaulMs;
	}
	public void setLinehaulMs(Map<String, Long> linehaulMs) {
		this.linehaulMs = linehaulMs;
	}

}
