package com.ilogic.microservices.auth.service;

import java.util.ArrayList;
import java.util.List;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import javax.persistence.criteria.CriteriaBuilder;
import javax.persistence.criteria.CriteriaQuery;
import javax.persistence.criteria.Join;
import javax.persistence.criteria.Predicate;
import javax.persistence.criteria.Root;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import com.ilogic.microservices.auth.model.SortingHub;
import com.ilogic.microservices.auth.model.route.Location;
import com.ilogic.microservices.auth.repo.SortingHubRepo;
import com.ilogic.microservices.auth.repo.route.LocationRepo;

@Service
public class SortingHubService {
	// The logger
	private static Logger logger = LoggerFactory.getLogger(SortingHubService.class);

	@PersistenceContext
	EntityManager em;
	
	@Autowired
	SortingHubRepo sortingRepo;
	
	@Autowired
	KeyService keyService;
	
	@Autowired
	LocationRepo locationRepo;
	
	@Autowired
	LocationService locationService;
	
	public List<SortingHub> filterSorting(String code, String name, 
			String address, Boolean active, 
			int page, int size) {
		//logger.info("filterSorting - code {} - name {} - address {} -  active {} - page {} - size {}", 
		//		code, name, address, active, page, size);	
		final CriteriaBuilder cb = em.getCriteriaBuilder();
		final CriteriaQuery<SortingHub> query = cb.createQuery(SortingHub.class);
		final Root<SortingHub> root = query.from(SortingHub.class);		
		
		List<Predicate> conditions = new ArrayList<Predicate>();
		if (!StringUtils.isEmpty(code)) {
			String cCode = "%" + code.trim() + "%";
			conditions.add(cb.like(root.get("code"), cCode));
		}	
		if (!StringUtils.isEmpty(name)) {
			String cName = "%" + name.trim() + "%";
			conditions.add(cb.like(root.get("name"), cName));
		}	
		if (!StringUtils.isEmpty(address)) {
			String cAddress = "%" + address.trim() + "%";
			final Join<SortingHub, Location> hubLoc = root.join("location");
			conditions.add(cb.or(
					cb.like(root.get("name"), cAddress),
					cb.like(hubLoc.get("address"), cAddress)));
		}	
		if (active != null) {
			conditions.add(cb.equal(root.get("active"), active));
		}
		
		query.where(cb.and(conditions.toArray(new Predicate[0]))).orderBy(cb.asc(root.get("code")));
		final List<SortingHub> result = em.createQuery(query)
				.setFirstResult((page) * size).setMaxResults(size)
				.getResultList();
		return result;	
	}	
	
	public SortingHub saveSortingHub(String code, String name, 
			String address, String areaCode, Boolean active){
		SortingHub sorting;
		if (StringUtils.isEmpty(code)) {
			sorting = new SortingHub();
			// Generate code
			Long no = sortingRepo.countByAreaCode(areaCode);
			sorting.setCode(keyService.generateCode(areaCode, no));
		} else {
			sorting = sortingRepo.findByCode(code);
			if (sorting == null) {
				sorting = new SortingHub();
			} 
		}
		
		Location loc = locationService.saveLocation(address);
		sorting.setLocation(loc);
		sorting.setName(name);
		sorting.setActive(active);
		return sortingRepo.save(sorting);
	}
}
