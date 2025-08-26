package com.ilogic.microservices.auth.repo;

import java.util.List;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;
import org.springframework.data.repository.query.Param;

import com.ilogic.microservices.auth.model.Contact;

public interface ContactRepo extends Repository<Contact, Long> {
	Contact findOne(Long id);
	Contact save(Contact contact);
	
    @Query("SELECT t FROM Contact t WHERE t.phoneNumber = :phoneNumber AND t.name = :name AND t.email = :email AND t.code = :code")
    List<Contact> findContact(
    		@Param("name") String name, 
    		@Param("phoneNumber") String phoneNumber,
    		@Param("email") String email, 
    		@Param("code") String code);   
}
