package com.ilogic.microservices.auth.service;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import javax.persistence.criteria.CriteriaBuilder;
import javax.persistence.criteria.CriteriaQuery;
import javax.persistence.criteria.Predicate;
import javax.persistence.criteria.Root;

import org.apache.commons.lang.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import com.ilogic.microservices.auth.model.District;
import com.ilogic.microservices.auth.model.Ward;
import com.ilogic.microservices.auth.model.wrapper.WardWrapper;
import com.ilogic.microservices.auth.repo.DistrictRepo;
import com.ilogic.microservices.auth.repo.WardRepo;

@Service
public class WardService {
	private static Logger logger = 
		LoggerFactory.getLogger(WardService.class);

	@PersistenceContext
	private EntityManager em;
	
	@Autowired
	private WardRepo wardRepo;
	
	@Autowired
	private DistrictRepo districtRepo;
	
	public List<WardWrapper> getActiveWard(Long districtId){
		logger.info("Get active ward at district ID {}", districtId);
		Sort cri = new Sort(Sort.Direction.ASC, "ward");
		List<Ward> retList = wardRepo.findActiveWardByDistrict(districtId, cri);	
		return retList.stream().map(w -> {			
			District d = districtRepo.findOne(w.getDistrictId());
			return new WardWrapper(d, w);		
		}).collect(Collectors.toList());
	}
	
	public List<WardWrapper> filterWard(Long districtId, String keyword, 
			int page, int size){
		logger.info("Filter ward by district ID {} - keyword {} - page {} - size {}", 
				districtId, keyword, page, size);
		final CriteriaBuilder cb = em.getCriteriaBuilder();
		final CriteriaQuery<Ward> query = cb.createQuery(Ward.class);
		final Root<Ward> root = query.from(Ward.class);
		List<Predicate> conditions = new ArrayList<Predicate>();
		if (districtId != null) {
			conditions.add(cb.equal(root.get("districtId"), districtId));
		}
		if (!StringUtils.isEmpty(keyword)) {
			String cKeyword = "%" + keyword.trim() + "%";
			conditions.add(
				cb.or(cb.like(root.get("ward"), cKeyword), 
					  cb.like(root.get("unaccentWard"), cKeyword)));
		}
		query.where(cb.and(conditions.toArray(new Predicate[0]))).orderBy(
				cb.asc(root.get("ward")));
		List<Ward> retList = null;
		if (size == 0) { // Get all
			retList = em.createQuery(query).getResultList();
		} else {
			retList = em.createQuery(query)
				.setFirstResult((page) * size).setMaxResults(size)
				.getResultList();
		}
		
		return retList.stream().map(w -> {			
			District d = districtRepo.findOne(w.getDistrictId());
			if (d == null) {
				logger.warn("Ward {} {} - invalid district ID {}", 
						w.getId(), w.getWard(), w.getDistrictId());
			}
			return new WardWrapper(d, w);		
		}).collect(Collectors.toList());
	}
	
	public Ward saveWard(Long wardId, String ward, String unaccentWard){
		Ward w = wardRepo.findOne(wardId);
		if (w == null) {
			return w;
		}
		w.setWard(ward);
		w.setUnaccentWard(unaccentWard);
		return wardRepo.save(w);
	}
}
