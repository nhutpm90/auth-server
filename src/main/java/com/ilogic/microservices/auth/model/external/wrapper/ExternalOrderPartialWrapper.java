package com.ilogic.microservices.auth.model.external.wrapper;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import com.ilogic.microservices.auth.model.external.ExternalOrderPartial;
import com.ilogic.microservices.auth.model.external.ExternalOrderSubPartial;
import com.ilogic.microservices.model.order.OrderStatus;
import com.ilogic.microservices.model.order.OrderType;

public class ExternalOrderPartialWrapper {

	private String hubCode;
	private String waybill;

	private OrderType orderType;

	private String consigneePhone;
	private String consigneeEmail;

	private OrderStatus orderStatus;

	private Date created;
	private Date updated;

	private String serviceId;

	private ExternalOrderWrapper externalOrderWrapper;

	// used for po orders
	private Long id;
	private String name;
	private Long quantity;
	private Long baseQuantity;
	private String placeName;

	private Long codAmount;
	
	private Long overdueFee;

	// used for report
	private String totalAmount;
	private String bankCode;
	private String paymentProvider;
	private String paymentMethod;
	private ExternalOrderPartialPaymentWrapper paymentReport;
	
	private List<ExternalOrderSubPartialWrapper> items;

	public ExternalOrderPartialWrapper() {
	}

	public ExternalOrderPartialWrapper(ExternalOrderPartial externalOrderPartial) {
		this.setHubCode(externalOrderPartial.getHubCode());
		this.setWaybill(externalOrderPartial.getWaybill());
		this.setOrderType(externalOrderPartial.getOrderType());
		this.setConsigneePhone(externalOrderPartial.getConsigneePhone());
		this.setConsigneeEmail(externalOrderPartial.getConsigneeEmail());
		this.setOrderStatus(externalOrderPartial.getOrderStatus());

		this.setCreated(externalOrderPartial.getCreated());
		this.setUpdated(externalOrderPartial.getUpdated());
		this.setServiceId(externalOrderPartial.getServiceId());

		this.setCodAmount(externalOrderPartial.getCodAmount());
	}

	public ExternalOrderPartialWrapper(Long id, String name, Long quantity, Long baseQuantity) {
		this.setId(id);
		this.setName(name);
		this.setQuantity(quantity);
		this.setBaseQuantity(baseQuantity);
	}

	public ExternalOrderPartialWrapper(Long id, OrderType orderType, OrderStatus orderStatus, Long codAmount,
			String waybill, List<ExternalOrderSubPartial> subPartials) {
		this.setId(id);
		this.setOrderType(orderType);
		this.setOrderStatus(orderStatus);
		this.setCodAmount(codAmount);
		this.setWaybill(waybill);
		List<ExternalOrderSubPartialWrapper> items = new ArrayList<ExternalOrderSubPartialWrapper>();

		for (ExternalOrderSubPartial subPartial : subPartials) {
			ExternalOrderSubPartialWrapper item = new ExternalOrderSubPartialWrapper();
			item.setId(subPartial.getId());
			item.setName(subPartial.getName());
			item.setQuantity(subPartial.getQuantity());
			items.add(item);
		}
		this.setItems(items);
	}

	public String getHubCode() {
		return hubCode;
	}

	public void setHubCode(String hubCode) {
		this.hubCode = hubCode;
	}

	public String getWaybill() {
		return waybill;
	}

	public void setWaybill(String waybill) {
		this.waybill = waybill;
	}

	public OrderType getOrderType() {
		return orderType;
	}

	public void setOrderType(OrderType orderType) {
		this.orderType = orderType;
	}

	public String getConsigneePhone() {
		return consigneePhone;
	}

	public void setConsigneePhone(String consigneePhone) {
		this.consigneePhone = consigneePhone;
	}

	public String getConsigneeEmail() {
		return consigneeEmail;
	}

	public void setConsigneeEmail(String consigneeEmail) {
		this.consigneeEmail = consigneeEmail;
	}

	public OrderStatus getOrderStatus() {
		return orderStatus;
	}

	public void setOrderStatus(OrderStatus orderStatus) {
		this.orderStatus = orderStatus;
	}

	public Date getCreated() {
		return created;
	}

	public void setCreated(Date created) {
		this.created = created;
	}

	public Date getUpdated() {
		return updated;
	}

	public void setUpdated(Date updated) {
		this.updated = updated;
	}

	public String getServiceId() {
		return serviceId;
	}

	public void setServiceId(String serviceId) {
		this.serviceId = serviceId;
	}

	public ExternalOrderWrapper getExternalOrderWrapper() {
		return externalOrderWrapper;
	}

	public void setExternalOrderWrapper(ExternalOrderWrapper externalOrderWrapper) {
		this.externalOrderWrapper = externalOrderWrapper;
	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public Long getQuantity() {
		return quantity;
	}

	public void setQuantity(Long quantity) {
		this.quantity = quantity;
	}

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public Long getCodAmount() {
		return codAmount;
	}

	public void setCodAmount(Long codAmount) {
		this.codAmount = codAmount;
	}

	public List<ExternalOrderSubPartialWrapper> getItems() {
		return items;
	}

	public void setItems(List<ExternalOrderSubPartialWrapper> items) {
		this.items = items;
	}

	public Long getBaseQuantity() {
		return baseQuantity;
	}

	public void setBaseQuantity(Long baseQuantity) {
		this.baseQuantity = baseQuantity;
	}

	public String getTotalAmount() {
		return totalAmount;
	}

	public void setTotalAmount(String totalAmount) {
		this.totalAmount = totalAmount;
	}

	public String getBankCode() {
		return bankCode;
	}

	public void setBankCode(String bankCode) {
		this.bankCode = bankCode;
	}

	public String getPaymentProvider() {
		return paymentProvider;
	}

	public void setPaymentProvider(String paymentProvider) {
		this.paymentProvider = paymentProvider;
	}

	public String getPaymentMethod() {
		return paymentMethod;
	}

	public void setPaymentMethod(String paymentMethod) {
		this.paymentMethod = paymentMethod;
	}

	public ExternalOrderPartialPaymentWrapper getPaymentReport() {
		return paymentReport;
	}

	public void setPaymentReport(ExternalOrderPartialPaymentWrapper paymentReport) {
		this.paymentReport = paymentReport;
	}
	
	public String getPlaceName() {
		return placeName;
	}

	public void setPlaceName(String placeName) {
		this.placeName = placeName;
	}
	public Long getOverdueFee() {
		return overdueFee;
	}

	public void setOverdueFee(Long overdueFee) {
		this.overdueFee = overdueFee;
	}
}
