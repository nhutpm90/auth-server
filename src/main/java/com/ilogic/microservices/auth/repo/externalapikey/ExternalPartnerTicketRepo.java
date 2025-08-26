package com.ilogic.microservices.auth.repo.externalapikey;

import java.util.List;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;
import org.springframework.data.repository.query.Param;

import com.ilogic.microservices.auth.api.PartnerTicket;

public interface ExternalPartnerTicketRepo extends Repository<PartnerTicket, Long> {
	PartnerTicket findOne(Long id);

	PartnerTicket save(PartnerTicket ticket);

	@Query("SELECT t FROM PartnerTicket t WHERE t.serviceId = :serviceId")
	List<PartnerTicket> findByServiceId(@Param("serviceId") String serviceId);
}
