package com.ilogic.microservices.auth.service;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.ilogic.microservices.auth.model.Contact;
import com.ilogic.microservices.auth.repo.ContactRepo;

@Service
public class ContactService {
	// The logger
	private static Logger logger = LoggerFactory
			.getLogger(ContactService.class);	

	@Autowired
	private ContactRepo contactRepo;
	
	public Contact saveContact(String name, String phoneNumber) {
	   return this.saveContact(name, phoneNumber, "", "");
	}
	
	public Contact saveContact(String name, String phoneNumber,
			String email, String code) {
		phoneNumber = (phoneNumber == null) ? "" : phoneNumber;
		email = (email == null) ? "" : email;
		code = (code == null) ? "" : code;		
	    List<Contact> contacts = contactRepo.findContact(name, phoneNumber, email , code);
	    Contact ret = null;
	    if(contacts == null || contacts.isEmpty()) {
	    	ret = new Contact();
	    	ret.setName(name);
	    	ret.setPhoneNumber(phoneNumber);
	    	ret.setEmail(email);
	    	ret.setCode(code);
	    	ret = contactRepo.save(ret);
	    	logger.info("Saved contact - name {} - phoneNumber {}", name, phoneNumber);
	    } else {
	    	ret = contacts.get(0);
	    }
		return ret;
	}
	
	public Contact updateConsigneeInfo(Long id, String phoneNumber, String name, String email) {
		logger.info("updateConsigneeInfo:: id {} - phoneNumber {} - name {} - email {}", 
				id, phoneNumber, name, email);
		Contact ret = null;
		Contact contact = this.contactRepo.findOne(id);
		if(contact != null) {
			if(phoneNumber != null && !phoneNumber.isEmpty()) {
				contact.setPhoneNumber(phoneNumber);
			}
			if(name != null && !name.isEmpty()) {
				contact.setName(name);
			}
			if(email != null && !email.isEmpty()) {
				contact.setEmail(email);
			}
			ret = this.contactRepo.save(contact);
		} else {
			logger.warn("updateConsigneeInfo:: contact not found {}", id);
		}
		return ret;
	}
}
