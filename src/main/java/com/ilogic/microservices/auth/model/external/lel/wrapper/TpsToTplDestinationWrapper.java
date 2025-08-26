package com.ilogic.microservices.auth.model.external.lel.wrapper;

public class TpsToTplDestinationWrapper {

	private String name;
	private String phone;
	private String email;

	private TpsToTplAddressWrapper address;

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public String getPhone() {
		return phone;
	}

	public void setPhone(String phone) {
		this.phone = phone;
	}

	public String getEmail() {
		return email;
	}

	public void setEmail(String email) {
		this.email = email;
	}

	public TpsToTplAddressWrapper getAddress() {
		return address;
	}

	public void setAddress(TpsToTplAddressWrapper address) {
		this.address = address;
	}

}
