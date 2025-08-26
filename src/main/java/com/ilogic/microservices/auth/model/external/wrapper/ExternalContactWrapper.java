package com.ilogic.microservices.auth.model.external.wrapper;

import com.ilogic.microservices.auth.model.Contact;

public class ExternalContactWrapper {
	private String name;
	private String phoneNumber;
	private String email;
	private String code;
	
	public ExternalContactWrapper(String name, String phoneNumber) {
		this.setName(name);
		this.setPhoneNumber(phoneNumber);
	}
	
	public ExternalContactWrapper(String name, String phoneNumber,
			String email, String code) {
		this(name, phoneNumber);
		this.setEmail(email);
		this.setCode(code);
	}
	
	public ExternalContactWrapper(Contact contact) {
		this(contact.getName(), contact.getPhoneNumber(),
				contact.getEmail(), contact.getCode());
	}
	
	public String getName() {
		return name;
	}
	public void setName(String name) {
		this.name = name;
	}
	public String getPhoneNumber() {
		return phoneNumber;
	}
	public void setPhoneNumber(String phoneNumber) {
		this.phoneNumber = phoneNumber;
	}

	public String getEmail() {
		return email;
	}

	public void setEmail(String email) {
		this.email = email;
	}

	public String getCode() {
		return code;
	}

	public void setCode(String code) {
		this.code = code;
	}
}
