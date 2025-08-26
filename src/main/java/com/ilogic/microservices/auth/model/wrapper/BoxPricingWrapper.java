package com.ilogic.microservices.auth.model.wrapper;

import java.util.Date;
import java.util.List;

import com.ilogic.microservices.auth.model.BoxSize;

public class BoxPricingWrapper {
	private BoxSize boxSize;
	private Long hours;
	
	private Long codAmount;
	private Long codFee;
	private Long vat;	
	private Long fee; // included vat
	private Long orderFee; // without vat
	private Long discount;	
	private Long totalFee; // included vat & discount	
	private Long preTotalFee; // included vat without discount
	
	private String offerCode;	
	
	private Date created;
	private Long overtimeHours;
	private Boolean enabled;
	private List<OvertimeWrapper> overtimeDetail;
	
	private Boolean makePayment = false;
	
	private PublicKeyWrapper publicKeyWrapper;
	
	public Long usedMinutes;
	
//	private Long vnpayFee;
//	private Long vnpayTotalFee;
//	private Long momoFee;
//	private Double momoTotalFee;
	
	public BoxPricingWrapper() {}
	
	public BoxPricingWrapper(Long hours, 
			Long vat, Long orderFee, Long totalFee) {
		this.setHours(hours);
		this.setVat(vat);
		this.setOrderFee(orderFee);
		this.setFee(totalFee);
		this.setTotalFee(totalFee);
	}
	
	public BoxPricingWrapper(Long hours, Long overtimeHours, 
			Long codAmount,
			Long vat, Long orderFee, Long totalFee) {
		this(hours, vat, orderFee, totalFee);
		this.setOvertimeHours(overtimeHours);
		this.setCodAmount(codAmount);
	}
	
	public BoxPricingWrapper(Date created, Long hours, Long overtimeHours,
			Long codAmount,
			Long vat, Long orderFee, Long totalFee) {
		this(hours, vat, orderFee, totalFee);
		this.setCodAmount(codAmount);
		this.setOvertimeHours(overtimeHours);
		this.setCreated(created);
	}
	
	public BoxPricingWrapper(BoxSize boxSize, Long hours, 
			Long vat, Long orderFee, Long totalFee) {
		this(hours, vat, orderFee, totalFee);
		this.setBoxSize(boxSize);
	}
	
	public BoxPricingWrapper(BoxSize boxSize, Long hours, 
			Long vat, Long orderFee, Long totalFee, Long overtimeHours, Boolean enabled) {
		this(hours, vat, orderFee, totalFee);
		this.setBoxSize(boxSize);
		this.setOvertimeHours(overtimeHours);
		this.setEnabled(enabled);
	}
	
	public BoxPricingWrapper(BoxSize boxSize, Long hours, 
			Long vat, Long orderFee, Long totalFee,
			Long discount, String offerCode) {	
		this(boxSize, hours, vat, orderFee, totalFee);
		this.setDiscount(discount);
		this.setOfferCode(offerCode);
	}

	public BoxSize getBoxSize() {
		return boxSize;
	}

	public void setBoxSize(BoxSize boxSize) {
		this.boxSize = boxSize;
	}

	public Long getHours() {
		return hours;
	}

	public void setHours(Long hours) {
		this.hours = hours;
	}

	public Long getVat() {
		return vat;
	}

	public void setVat(Long vat) {
		this.vat = vat;
	}

	public Long getDiscount() {
		return discount;
	}

	public void setDiscount(Long discount) {
		this.discount = discount;
	}

	public Long getTotalFee() {
		return totalFee;
	}

	public void setTotalFee(Long totalFee) {
		this.totalFee = totalFee;
	}

	public Long getFee() {
		return fee;
	}

	public void setFee(Long fee) {
		this.fee = fee;
	}

	public String getOfferCode() {
		return offerCode;
	}

	public void setOfferCode(String offerCode) {
		this.offerCode = offerCode;
	}

	public Long getPreTotalFee() {
		return preTotalFee;
	}

	public void setPreTotalFee(Long preTotalFee) {
		this.preTotalFee = preTotalFee;
	}

	public Long getOrderFee() {
		return orderFee;
	}

	public void setOrderFee(Long orderFee) {
		this.orderFee = orderFee;
	}
	
	public Long getOvertimeHours() {
		return overtimeHours;
	}

	public void setOvertimeHours(Long overtimeHours) {
		this.overtimeHours = overtimeHours;
	}
	
	public Boolean getEnabled() {
		return enabled;
	}

	public void setEnabled(Boolean enabled) {
		this.enabled = enabled;
	}

	public Date getCreated() {
		return created;
	}

	public void setCreated(Date created) {
		this.created = created;
	}

	public List<OvertimeWrapper> getOvertimeDetail() {
		return overtimeDetail;
	}

	public void setOvertimeDetail(List<OvertimeWrapper> overtimeDetail) {
		this.overtimeDetail = overtimeDetail;
	}

	public Boolean getMakePayment() {
		return makePayment;
	}

	public void setMakePayment(Boolean makePayment) {
		this.makePayment = makePayment;
	}

	public Long getCodAmount() {
		return codAmount;
	}

	public void setCodAmount(Long codAmount) {
		this.codAmount = codAmount;
	}

	public Long getCodFee() {
		return codFee;
	}

	public void setCodFee(Long codFee) {
		this.codFee = codFee;
	}

	public PublicKeyWrapper getPublicKeyWrapper() {
		return publicKeyWrapper;
	}

	public void setPublicKeyWrapper(PublicKeyWrapper publicKeyWrapper) {
		this.publicKeyWrapper = publicKeyWrapper;
	}

	public Long getUsedMinutes() {
		return usedMinutes;
	}

	public void setUsedMinutes(Long usedMinutes) {
		this.usedMinutes = usedMinutes;
	}
}
