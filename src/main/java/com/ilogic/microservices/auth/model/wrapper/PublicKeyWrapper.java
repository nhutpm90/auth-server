package com.ilogic.microservices.auth.model.wrapper;

public class PublicKeyWrapper {

	private String orderCode;

	private String publicKey;

	private CodWrapper cod;

	public String getOrderCode() {
		return orderCode;
	}

	public void setOrderCode(String orderCode) {
		this.orderCode = orderCode;
	}

	public String getPublicKey() {
		return publicKey;
	}

	public void setPublicKey(String publicKey) {
		this.publicKey = publicKey;
	}

	public CodWrapper getCod() {
		return cod;
	}

	public void setCod(CodWrapper cod) {
		this.cod = cod;
	}

}
