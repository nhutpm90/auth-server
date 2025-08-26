package com.ilogic.microservices.auth.model.wrapper;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonInclude.Include;
import com.ilogic.microservices.auth.model.VehicleType;
import com.ilogic.microservices.auth.model.route.Location;
import com.ilogic.microservices.auth.util.MathUtil;
import com.ilogic.microservices.model.order.OrderType;

@JsonInclude(Include.NON_NULL)
public class PricingWrapper {

	private Long distance;
	private Long shippingFee;
	private Long pickupAtBoxFee;
	private Long deliverToBoxFee;
	private Long codFee;
	private Long cashAdvancedFee;
	private Long doorToDoorFee;
	private Long handleWithCareFee;
	private Long highValueFee;
	private Long dangerousFee;
	private Long smellingFee;	
	private Long vat;
	private Long orderFee; // without vat
	
	private Long preTotalFee; // included vat without discount
	private Long totalFee; // included vat & discount
	private Long discount; // Discount amount
	private OrderType type; // Order type
	private VehicleType vehicleType; // Vehicle type
	private String offerCode;
	
	private Long collectedFromCustomer;		
	// Same day, Next day
	private String provider;
	private Location deliveryLocation;
	private String deliverySPName;
	private String deliverySPCode;
	private Long routeId;
	private Boolean busDelivery = false;
	
	private Boolean cashAdvanced = false;
	private Boolean cod = false;
	private Boolean doorToDoor = false;
	
	public PricingWrapper() {	
	}
	
	public PricingWrapper(OrderType orderType, Long distance) {	
		this.setType(orderType);
		this.setDistance(distance);
	}

	public Long getShippingFee() {
		return shippingFee;
	}

	public void setShippingFee(Long shippingFee) {
		this.shippingFee = shippingFee;
	}
	
	public Long getCodFee() {
		return codFee;
	}

	public void setCodFee(Long codFee) {
		this.codFee = codFee;
	}

	public Long getCashAdvancedFee() {
		return cashAdvancedFee;
	}

	public void setCashAdvancedFee(Long cashAdvancedFee) {
		this.cashAdvancedFee = cashAdvancedFee;
	}

	public Long getHandleWithCareFee() {
		return handleWithCareFee;
	}
	
	public void setHandleWithCareFee(Long handleWithCareFee) {
		this.handleWithCareFee = handleWithCareFee;
	}

	public Long getHighValueFee() {
		return highValueFee;
	}

	public void setHighValueFee(Long highValueFee) {
		this.highValueFee = highValueFee;
	}

	public Long getTotalFee() {
		return totalFee;
	}

	public void setTotalFee(Long totalFee) {
		this.totalFee = totalFee;
	}		

	public Long getDangerousFee() {
		return dangerousFee;
	}

	public void setDangerousFee(Long dangerousFee) {
		this.dangerousFee = dangerousFee;
	}

	public Long getSmellingFee() {
		return smellingFee;
	}

	public void setSmellingFee(Long smellingFee) {
		this.smellingFee = smellingFee;
	}


	public Long getDiscount() {
		return discount;
	}

	public void setDiscount(Long discount) {
		this.discount = discount;
	}	
	
	public Long roundUpTotalFee(Long totalFee, Long roundUpVal){
		// Discussed on 20 Mar. Round up total fee
		Long f = MathUtil.roundUp(totalFee, (long)roundUpVal);
		this.setTotalFee(f);
		return f;
	}

	public VehicleType getVehicleType() {
		return vehicleType;
	}

	public void setVehicleType(VehicleType vehicleType) {
		this.vehicleType = vehicleType;
	}

	public Long getDoorToDoorFee() {
		return doorToDoorFee;
	}

	public void setDoorToDoorFee(Long doorToDoorFee) {
		this.doorToDoorFee = doorToDoorFee;
	}

	public Long getVat() {
		return vat;
	}

	public void setVat(Long vat) {
		this.vat = vat;
	}
	
	public Long calculateTotalFee() {
		long f = 0;
		if (this.getShippingFee() != null) {
			f += this.getShippingFee().longValue();
		}
		if (this.getCodFee() != null) {
			f += this.getCodFee().longValue();
		}
		if (this.getCashAdvancedFee() != null) {
			f += this.getCashAdvancedFee().longValue();
		}
		if (this.getDoorToDoorFee() != null) {
			f += this.getDoorToDoorFee().longValue();
		}
		
		if (this.getHighValueFee() != null) {
			f += this.getHighValueFee().longValue();
		}
		if (this.getHandleWithCareFee() != null) {
			f += this.getHandleWithCareFee().longValue();
		}
		if (this.getDangerousFee() != null) {
			f += this.getDangerousFee().longValue();
		}
		if (this.getSmellingFee() != null) {
			f += this.getSmellingFee().longValue();
		}
		if (this.getPickupAtBoxFee() != null) {
			f += this.getPickupAtBoxFee().longValue();
		}
		if (this.getDeliverToBoxFee() != null) {
			f += this.getDeliverToBoxFee().longValue();
		}
		return f;
	}
	
	public Long getOrderFee(){
		return this.orderFee;				
	}

	public void setOrderFee(Long orderFee) {
		this.orderFee = orderFee;
	}

	public Long getCollectedFromCustomer() {
		return collectedFromCustomer;
	}

	public void setCollectedFromCustomer(Long collectedFromCustomer) {
		this.collectedFromCustomer = collectedFromCustomer;
	}

	public Long calculateCollectedFromCustomer(){
		Long cAmount = this.getTotalFee();
		if (this.getDiscount() != null) {
			cAmount	-= this.getDiscount();
		}
		this.setCollectedFromCustomer(cAmount);
		return cAmount;
	}

	public String getProvider() {
		return provider;
	}

	public void setProvider(String provider) {
		this.provider = provider;
	}

	public OrderType getType() {
		return type;
	}

	public void setType(OrderType type) {
		this.type = type;
	}

	public Long getRouteId() {
		return routeId;
	}

	public void setRouteId(Long routeId) {
		this.routeId = routeId;
	}

	public Location getDeliveryLocation() {
		return deliveryLocation;
	}

	public void setDeliveryLocation(Location deliveryLocation) {
		this.deliveryLocation = deliveryLocation;
	}

	public Boolean getBusDelivery() {
		return busDelivery;
	}

	public void setBusDelivery(Boolean busDelivery) {
		this.busDelivery = busDelivery;
	}

	public Long getPreTotalFee() {
		return preTotalFee;
	}

	public void setPreTotalFee(Long preTotalFee) {
		this.preTotalFee = preTotalFee;
	}

	public String getOfferCode() {
		return offerCode;
	}

	public void setOfferCode(String offerCode) {
		this.offerCode = offerCode;
	}

	public String getDeliverySPName() {
		return deliverySPName;
	}

	public void setDeliverySPName(String deliverySPName) {
		this.deliverySPName = deliverySPName;
	}

	public Long getPickupAtBoxFee() {
		return pickupAtBoxFee;
	}

	public void setPickupAtBoxFee(Long pickupAtBoxFee) {
		this.pickupAtBoxFee = pickupAtBoxFee;
	}

	public Long getDeliverToBoxFee() {
		return deliverToBoxFee;
	}

	public void setDeliverToBoxFee(Long deliverToBoxFee) {
		this.deliverToBoxFee = deliverToBoxFee;
	}

	public String getDeliverySPCode() {
		return deliverySPCode;
	}

	public void setDeliverySPCode(String deliverySPCode) {
		this.deliverySPCode = deliverySPCode;
	}

	public Long getDistance() {
		return distance;
	}

	public void setDistance(Long distance) {
		this.distance = distance;
	}

	public Boolean getCashAdvanced() {
		return cashAdvanced;
	}

	public void setCashAdvanced(Boolean cashAdvanced) {
		this.cashAdvanced = cashAdvanced;
	}

	public Boolean getCod() {
		return cod;
	}

	public void setCod(Boolean cod) {
		this.cod = cod;
	}

	public Boolean getDoorToDoor() {
		return doorToDoor;
	}

	public void setDoorToDoor(Boolean doorToDoor) {
		this.doorToDoor = doorToDoor;
	}
}
