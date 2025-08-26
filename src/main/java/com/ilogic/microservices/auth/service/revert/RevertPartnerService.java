package com.ilogic.microservices.auth.service.revert;

import java.util.ArrayList;
import java.util.List;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import javax.persistence.criteria.CriteriaBuilder;
import javax.persistence.criteria.CriteriaQuery;
import javax.persistence.criteria.Predicate;
import javax.persistence.criteria.Root;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import com.ilogic.microservices.auth.model.Hub;
import com.ilogic.microservices.auth.model.revert.RevertPartner;
import com.ilogic.microservices.auth.model.route.Location;
import com.ilogic.microservices.auth.repo.HubRepo;
import com.ilogic.microservices.auth.repo.revert.RevertPartnerRepo;
import com.ilogic.microservices.auth.repo.route.LocationRepo;

@Service
public class RevertPartnerService {
	private static Logger logger = LoggerFactory.getLogger(RevertPartnerService.class);
	
	@PersistenceContext
	private EntityManager em;
	
	@Autowired
	private RevertPartnerRepo revertPartnerRepo;
	
	@Autowired
	private HubRepo hubRepo;
	
	@Autowired
	private LocationRepo locationRepo;	
	
	public RevertPartner save(String serviceId, Long locationId, String revertAddress){
		logger.info("Save RevertPartner: serviceId {} - locationId {} - revertAddress {}",
				serviceId, locationId, revertAddress);
		RevertPartner rp = this.retrieveRevertAddress(serviceId, locationId);
		if (rp == null){
			rp = new RevertPartner();
			Location loc = locationRepo.findOne(locationId);
			rp.setLocation(loc);
			rp.setServiceId(serviceId);
		}
		rp.setRevertAddress(revertAddress);
		return revertPartnerRepo.save(rp);
	}
	
	public List<RevertPartner> filterRevertAddresses(String serviceId, int page, int size){
		final CriteriaBuilder cb = em.getCriteriaBuilder();
		final CriteriaQuery<RevertPartner> query = cb.createQuery(RevertPartner.class);
		final Root<RevertPartner> root = query.from(RevertPartner.class);
		
		List<Predicate> conditions = new ArrayList<Predicate>();
		if (!StringUtils.isEmpty(serviceId)) {
			conditions.add(cb.equal(root.get("serviceId"), serviceId));
		}		
		query.where(cb.and(conditions.toArray(new Predicate[0]))).orderBy(
				cb.asc(root.get("serviceId")));
		return em.createQuery(query)
				.setFirstResult((page) * size).setMaxResults(size)
				.getResultList();
	}
	
	public RevertPartner retrieveRevertAddress(String serviceId, Long locationId){
		return revertPartnerRepo.findRevertLocation(serviceId, locationId);
	}
	
	public String retrieveRevertAddress(String serviceId, String hubCode){
		if (StringUtils.isEmpty(hubCode)) {
			return "";
		}
		Hub hub = hubRepo.findHubByHubCode(hubCode);
		if (hub.getLostFoundLocation() == null){
			return "";
		}
		RevertPartner revertPartner = this.retrieveRevertAddress(
				serviceId, hub.getLostFoundLocation().getId());
		if (revertPartner == null) {
			return "";
		}
		return revertPartner.getRevertAddress();
	}
}
