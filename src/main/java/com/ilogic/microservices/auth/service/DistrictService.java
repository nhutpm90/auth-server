package com.ilogic.microservices.auth.service;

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
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import com.ilogic.microservices.auth.model.District;
import com.ilogic.microservices.auth.repo.DistrictRepo;
import com.ilogic.microservices.model.location.WardLevel;

@Service
public class DistrictService {
	private static Logger logger = 
		LoggerFactory.getLogger(DistrictService.class);
	
	@PersistenceContext
	private EntityManager em;

	@Autowired
	private DistrictRepo districtRepo;
	
	public District retrieveMatchingDistrict(String province, String district){
		if (StringUtils.isEmpty(province) || StringUtils.isEmpty(district)) {
			logger.warn("Invalid district {} or province {}", district, province);
			return null;
		}
		List<District> lst = districtRepo.findActiveDistrictByProvinceAndDistrict(province.trim(), district.trim());
		if ((lst == null) || (lst.size() == 0)) {
			logger.warn("No matching district {} at province {}", district, province);
			return null;
		}
		if (lst.size() > 1) {
			logger.warn("Found #{} matching district {} at province {}", lst.size(), district, province);
		}
		return lst.get(0);
	}
	
	public WardLevel getWardLevel(String province, String district){
		District w = this.retrieveMatchingDistrict(province, district);
		if (w == null){
			return WardLevel.SUBURB_1;
		}
		logger.info("Ward level of {}-{} is {}", district, province, w.getWardLevel());
		return w.getWardLevel();
	}
	
	public String getBagCode(String srcProvince, String srcDistrict, 
			String desProvince, String desDistrict) {
		logger.info("Get bag code from {}-{} to {}-{}",
				srcProvince, srcDistrict, desProvince, desDistrict);
		District src = this.retrieveMatchingDistrict(srcProvince, srcDistrict);
		District des = this.retrieveMatchingDistrict(desProvince, desDistrict);
        if ((src != null) && (des != null)) {
			String bagCode = src.getZoneCode() + "/" + des.getZoneCode();
			logger.info("Bag code {}", bagCode);
			return bagCode;
		}
		return "";
	}
	
	public List<District> getActiveDistrict(String keyword){
		logger.info("Get active district by keyword {}", keyword);
		Sort cri = new Sort(Sort.Direction.ASC, "district");
		return districtRepo.findActiveDistrictByProvince(keyword, cri);
	}
	
	public List<District> filterDistrict(String keyword, String province,
			int page, int size) {
		logger.info("Filter district by province {} - keyword {} - page {} - size {}", 
				province, keyword, page, size);
		final CriteriaBuilder cb = em.getCriteriaBuilder();
		final CriteriaQuery<District> query = cb.createQuery(District.class);
		final Root<District> root = query.from(District.class);
		List<Predicate> conditions = new ArrayList<Predicate>();
		if (!StringUtils.isEmpty(province)) {
			String cProvince = "%" + province.trim() + "%";
			conditions.add(cb.like(root.get("province"), cProvince));
		}
		if (!StringUtils.isEmpty(keyword)) {
			String cKeyword = "%" + keyword.trim() + "%";
			conditions.add(
				cb.or(cb.like(root.get("district"), cKeyword), 
					  cb.like(root.get("unaccentDistrict"), cKeyword)));
		}
		query.where(cb.and(conditions.toArray(new Predicate[0]))).orderBy(
				cb.asc(root.get("district")));
		List<District> retList = null;
		if (size == 0) { // Get all
			retList = em.createQuery(query).getResultList();
		} else {
			retList = em.createQuery(query)
				.setFirstResult((page) * size).setMaxResults(size)
				.getResultList();
		}
		return retList;
	}
	
	public District saveDistrict(Long districtId, String district, String unaccentDistrict,
			WardLevel wardLevel, String zoneCode, String hubCode){
		District d = districtRepo.findOne(districtId);
		if (d == null) {
			return d;
		}
		d.setDistrict(district);
		d.setUnaccentDistrict(unaccentDistrict);
		if (wardLevel != null) {
			d.setWardLevel(wardLevel);
		}
		if (!StringUtils.isEmpty(zoneCode)) {
			d.setZoneCode(zoneCode);
		}
		if (!StringUtils.isEmpty(hubCode)) {
			d.setHubCode(hubCode);
		}
		return districtRepo.save(d);
	}
}
