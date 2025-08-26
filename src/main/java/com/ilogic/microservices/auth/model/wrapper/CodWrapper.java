package com.ilogic.microservices.auth.model.wrapper;

public class CodWrapper {

	private Boolean paid;
	private Long codAmount;

	public CodWrapper(Boolean paid, Long codAmount) {
		this.paid = paid;
		this.codAmount = codAmount;
	}

	public Boolean getPaid() {
		return paid;
	}

	public void setPaid(Boolean paid) {
		this.paid = paid;
	}

	public Long getCodAmount() {
		return codAmount;
	}

	public void setCodAmount(Long codAmount) {
		this.codAmount = codAmount;
	}
}
