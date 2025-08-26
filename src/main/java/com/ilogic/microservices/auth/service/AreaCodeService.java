package com.ilogic.microservices.auth.service;

import java.util.ArrayList;
import java.util.List;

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
import com.ilogic.microservices.auth.model.route.AreaCode;
import com.ilogic.microservices.auth.repo.location.AreaCodeRepo;

@Service
public class AreaCodeService {
	// The logger
	private static Logger logger = LoggerFactory.getLogger(AreaCodeService.class);
	
	@PersistenceContext
	private EntityManager em;
	
	@Autowired
	private AreaCodeRepo areaCodeRepo;
	
	public List<String> getZone(){
		return areaCodeRepo.getDistinctZone();
	}
	
	public List<String> getRegion(){
		return areaCodeRepo.getDistinctRegion();
	}
	
	/**
	 * Get list of areas sorted by name.
	 * @param page
	 * @param size
	 * @return
	 */
	public List<AreaCode> getArea(Boolean blocked) {
		Sort cri = new Sort(Sort.Direction.ASC, "areaName");
		if (blocked == null) {
			return areaCodeRepo.findAll(cri);
		} else {
			return areaCodeRepo.findByBlocked(blocked, cri);
		}
	}	
	
	public List<AreaCode> filterProvince(String keyword,
			int page, int size) {
		logger.info("Filter province by keyword {} - page {} - size {}", 
				keyword, page, size);
		final CriteriaBuilder cb = em.getCriteriaBuilder();
		final CriteriaQuery<AreaCode> query = cb.createQuery(AreaCode.class);
		final Root<AreaCode> root = query.from(AreaCode.class);
		List<Predicate> conditions = new ArrayList<Predicate>();
		if (!StringUtils.isEmpty(keyword)) {
			String cKeyword = "%" + keyword.trim() + "%";
			conditions.add(
				cb.or(cb.like(root.get("areaName"), cKeyword),
					  cb.like(root.get("unaccentAreaName"), cKeyword)));
		}
		query.where(cb.and(conditions.toArray(new Predicate[0]))).orderBy(
				cb.asc(root.get("areaName")));
		List<AreaCode> retList = null;
		if (size == 0) { // Get all
			retList = em.createQuery(query).getResultList();
		} else {
			retList = em.createQuery(query)
				.setFirstResult((page) * size).setMaxResults(size)
				.getResultList();
		}
		return retList;
	}
	
	public List<AreaCode> filterArea(String keyword, String areaCode, String stampCode, 
			String region, String zone, Boolean blocked,
			int page, int size){
		//logger.info("filterArea - name {} - area code {} - stamp code {} - region {] - zone {} - blocked {} - page {} - size {}", 
		//		name, areaCode, stampCode, 
		//		region, zone, blocked, page, size);	
		final CriteriaBuilder cb = em.getCriteriaBuilder();
		final CriteriaQuery<AreaCode> query = cb.createQuery(AreaCode.class);
		final Root<AreaCode> root = query.from(AreaCode.class);
		
		List<Predicate> conditions = new ArrayList<Predicate>();
		if (!StringUtils.isEmpty(keyword)) {
			String cName = "%" + keyword.trim() + "%";
			conditions.add(
					cb.or(cb.like(root.get("areaName"), cName),
						  cb.like(root.get("unaccentAreaName"), cName)));
		}	
		if (!StringUtils.isEmpty(areaCode)) {
			String cAreaCode = "%" + areaCode.trim() + "%";
			conditions.add(cb.like(root.get("areaCode"), cAreaCode));
		}	
		if (!StringUtils.isEmpty(stampCode)) {
			String cStampCode = "%" + stampCode.trim() + "%";
			conditions.add(cb.like(root.get("licensePlate"), cStampCode));
		}	
		if (!StringUtils.isEmpty(region)) {
			String cRegion = "%" + region.trim() + "%";
			conditions.add(cb.like(root.get("region"), cRegion));
		}	
		if (!StringUtils.isEmpty(zone)) {
			String cZone = "%" + zone.trim() + "%";
			conditions.add(cb.like(root.get("mainZone"), cZone));
		}	
		if (blocked != null) {
			conditions.add(cb.equal(root.get("blocked"), blocked));
		}	
		
		query.where(cb.and(conditions.toArray(new Predicate[0]))).orderBy(cb.asc(root.get("areaCode")));
		final List<AreaCode> result = em.createQuery(query)
				.setFirstResult((page) * size).setMaxResults(size)
				.getResultList();
		return result;
	}
	
	public AreaCode saveArea(String areaCode, String areaName, String unaccentAreaName,
			String licensePlate, String region, String zone,
			Boolean blocked) {
		AreaCode area = areaCodeRepo.findByAreaCode(areaCode);
		if (area == null) {
			area = new AreaCode();
			area.setAreaCode(areaCode);
		}
		area.setAreaName(areaName);	
		if (!StringUtils.isEmpty(unaccentAreaName)) {
			area.setUnaccentAreaName(unaccentAreaName);
		}
		area.setLicensePlate(licensePlate);
		area.setRegion(region);
		area.setMainZone(zone);
		area.setBlocked(blocked);
				
		return areaCodeRepo.save(area);
	}
	
	public AreaCode findMatchingProvince(String province) {
		List<AreaCode> lst = areaCodeRepo.findActiveAreaByName(province.trim());
		if ((lst != null) && (lst.size() > 0)) {
			logger.info("Found matching province {} - #result {}", province, lst.size());
			return lst.get(0);
		}
		return null;
	}
	
	public AreaCode findMatchingInterchange(String province) {
		AreaCode area = this.findMatchingProvince(province);
		if (area == null) {
			return null;
		}
		List<AreaCode> lst = areaCodeRepo.findActiveInterchangeAreaByMainZone(area.getMainZone());
		if ((lst != null) && (lst.size() > 0)) {
			logger.info("Found matching interchange {} - #result {}", province, lst.size());
			return lst.get(0);
		}
		return null;
	}
	
	public AreaCode saveProvince(String provinceCode, String province, String unaccentProvince) {
		AreaCode p = areaCodeRepo.findByProvinceCode(provinceCode);
		if (p == null) {
			return p;
		}
		p.setAreaName(province);
		p.setUnaccentAreaName(unaccentProvince);
		return areaCodeRepo.save(p);
	}
}
