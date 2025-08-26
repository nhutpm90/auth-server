package com.ilogic.microservices.auth.repo.externalapikey;

import java.util.List;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;
import org.springframework.data.repository.query.Param;

import com.ilogic.microservices.auth.model.external.ExternalUsers;

public interface ExternalUsersRepo extends Repository<ExternalUsers ,Long> {

	@Query("SELECT t FROM ExternalUsers t WHERE t.serviceId = :serviceId")
	List<ExternalUsers> findByServiceId(
			@Param("serviceId") String serviceId);
	
	@Query("SELECT t FROM ExternalUsers t WHERE t.phoneNumber = :phoneNumber")
	List<ExternalUsers> findByPhoneNumber(
			@Param("phoneNumber") String phoneNumber);
	
	@Query("SELECT t FROM ExternalUsers t WHERE t.serviceId = :serviceId AND t.phoneNumber LIKE %:phoneNumber%")
	List<ExternalUsers> findByServiceIdAndPhoneNumber(
			@Param("serviceId") String serviceId,
			@Param("phoneNumber") String phoneNumber);
	
	ExternalUsers findOne(Long id);

	ExternalUsers save(ExternalUsers externalUsers);

	void delete(Long id);
}
