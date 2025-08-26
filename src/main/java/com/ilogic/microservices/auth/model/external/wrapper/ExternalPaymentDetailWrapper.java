package com.ilogic.microservices.auth.model.external.wrapper;

public class ExternalPaymentDetailWrapper {

	private Long id;
	private String orderId;
	private String bankCode;
	private String amount;
	private String orderInfo;
	private String extraData;
	private String orderMethod;
	private String orderAction;
	private String reqSignature;
	private String reqPayload;
	private String reqStatusCode;
	private String reqMessage;
	private String resData;
	private String resStatusCode;
	private String resMessage;
	private Boolean resSignatureValid;
	public String appData;
	private String notifyResData;
	private String phoneNumber;
	private String payType;
	private String transId;
	private String paymentCode;
	private String storeId;
	private String paymentStatus;
	private String syncTransactionData;

	private String paymentProvider;

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public String getOrderId() {
		return orderId;
	}

	public void setOrderId(String orderId) {
		this.orderId = orderId;
	}

	public String getBankCode() {
		return bankCode;
	}

	public void setBankCode(String bankCode) {
		this.bankCode = bankCode;
	}

	public String getAmount() {
		return amount;
	}

	public void setAmount(String amount) {
		this.amount = amount;
	}

	public String getOrderInfo() {
		return orderInfo;
	}

	public void setOrderInfo(String orderInfo) {
		this.orderInfo = orderInfo;
	}

	public String getExtraData() {
		return extraData;
	}

	public void setExtraData(String extraData) {
		this.extraData = extraData;
	}

	public String getOrderMethod() {
		return orderMethod;
	}

	public void setOrderMethod(String orderMethod) {
		this.orderMethod = orderMethod;
	}

	public String getOrderAction() {
		return orderAction;
	}

	public void setOrderAction(String orderAction) {
		this.orderAction = orderAction;
	}

	public String getReqSignature() {
		return reqSignature;
	}

	public void setReqSignature(String reqSignature) {
		this.reqSignature = reqSignature;
	}

	public String getReqPayload() {
		return reqPayload;
	}

	public void setReqPayload(String reqPayload) {
		this.reqPayload = reqPayload;
	}

	public String getReqStatusCode() {
		return reqStatusCode;
	}

	public void setReqStatusCode(String reqStatusCode) {
		this.reqStatusCode = reqStatusCode;
	}

	public String getReqMessage() {
		return reqMessage;
	}

	public void setReqMessage(String reqMessage) {
		this.reqMessage = reqMessage;
	}

	public String getResData() {
		return resData;
	}

	public void setResData(String resData) {
		this.resData = resData;
	}

	public String getResStatusCode() {
		return resStatusCode;
	}

	public void setResStatusCode(String resStatusCode) {
		this.resStatusCode = resStatusCode;
	}

	public String getResMessage() {
		return resMessage;
	}

	public void setResMessage(String resMessage) {
		this.resMessage = resMessage;
	}

	public Boolean getResSignatureValid() {
		return resSignatureValid;
	}

	public void setResSignatureValid(Boolean resSignatureValid) {
		this.resSignatureValid = resSignatureValid;
	}

	public String getAppData() {
		return appData;
	}

	public void setAppData(String appData) {
		this.appData = appData;
	}

	public String getNotifyResData() {
		return notifyResData;
	}

	public void setNotifyResData(String notifyResData) {
		this.notifyResData = notifyResData;
	}

	public String getPhoneNumber() {
		return phoneNumber;
	}

	public void setPhoneNumber(String phoneNumber) {
		this.phoneNumber = phoneNumber;
	}

	public String getPayType() {
		return payType;
	}

	public void setPayType(String payType) {
		this.payType = payType;
	}

	public String getTransId() {
		return transId;
	}

	public void setTransId(String transId) {
		this.transId = transId;
	}

	public String getPaymentCode() {
		return paymentCode;
	}

	public void setPaymentCode(String paymentCode) {
		this.paymentCode = paymentCode;
	}

	public String getStoreId() {
		return storeId;
	}

	public void setStoreId(String storeId) {
		this.storeId = storeId;
	}

	public String getPaymentStatus() {
		return paymentStatus;
	}

	public void setPaymentStatus(String paymentStatus) {
		this.paymentStatus = paymentStatus;
	}

	public String getSyncTransactionData() {
		return syncTransactionData;
	}

	public void setSyncTransactionData(String syncTransactionData) {
		this.syncTransactionData = syncTransactionData;
	}

	public String getPaymentProvider() {
		return paymentProvider;
	}

	public void setPaymentProvider(String paymentProvider) {
		this.paymentProvider = paymentProvider;
	}

}
