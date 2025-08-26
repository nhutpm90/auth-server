package com.ilogic.microservices.auth.service.stamp;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import javax.persistence.criteria.CriteriaBuilder;
import javax.persistence.criteria.CriteriaQuery;
import javax.persistence.criteria.Join;
import javax.persistence.criteria.Predicate;
import javax.persistence.criteria.Root;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import com.ilogic.microservices.auth.model.Contact;
import com.ilogic.microservices.auth.model.order.OrderBooking;
import com.ilogic.microservices.auth.model.route.Location;
import com.ilogic.microservices.auth.model.stamp.Stamp;
import com.ilogic.microservices.auth.repo.stamp.StampRepo;
import com.ilogic.microservices.auth.service.exception.StampException;
import com.ilogic.microservices.auth.util.AuthConstant;
import com.ilogic.microservices.auth.util.DateUtil;
import com.ilogic.microservices.auth.util.SecurityUtil;

@Service
public class StampService {
	@PersistenceContext
	private EntityManager em;
	
	@Autowired
	StampRepo stampRepo;
	
	public Stamp associateOrder(String stampId, String orderCode) throws StampException {
		Stamp stp = this.getStampByOrderCode(orderCode);
		if (stp != null) {
			throw new StampException(AuthConstant.ERR_STAMP_ORDER_EXISTED, "Order is already associated with stamp " 
					+ stp.getStampId());
		}
		stp = stampRepo.findByStampId(stampId);
		if (stp == null) { // Not found stamp in system
			throw new StampException(AuthConstant.ERR_STAMP_NOTFOUND, "This stamp " + stampId + " isn't provided by iLogic ");
		}		
		if(!StringUtils.isEmpty(stp.getOrderCode())) {
			throw new StampException(AuthConstant.ERR_STAMP_IN_USED, "Stamp is already associated with order " + stp.getOrderCode());
		}
		
		stp.setOrderCode(orderCode);
		stp = stampRepo.save(stp);
		return stp;
	}

	public String retrieveOrderCode(String userInputStr) {
		if (StringUtils.isEmpty(userInputStr)) {
			return userInputStr;
		}
		
		userInputStr = userInputStr.trim();
		if (userInputStr.startsWith("ILG")) {
			return userInputStr;
		}		

		String oc = this.getOrderCode(userInputStr);
		if (!StringUtils.isEmpty(oc)) {
			return oc;
		}
		// User inputs order code without ILG
		return "ILG" + userInputStr;
	}

	public String getOrderCode(String stampId) {
		Stamp stp = stampRepo.findByStampId(stampId);
		if (stp == null) { // Not found the matching stamp ID
			return null;
		}
		return stp.getOrderCode(); 
	}

	public Stamp getStampByOrderCode(String orderCode) {
		List<Stamp> list = stampRepo.getStampByOrderCode(orderCode);
		if (list.isEmpty()) { // Not found the matching stamp ID
			return null;
		}
		return list.get(0);
	}

	public Stamp generateStamp(String stampId) {
		try {
			String username = SecurityUtil.getCurrentUserName();
			Stamp stp = new Stamp();
			stp.setStampId(stampId);
			stp.setCreatedBy(username);
			return stampRepo.save(stp);
		} catch (Exception ex) {
			return null;
		}
	}
	
	public List<Stamp> filterStamp(String keyword, Boolean available,
			int page, int size){
		final CriteriaBuilder cb = em.getCriteriaBuilder();
		final CriteriaQuery<Stamp> query = cb.createQuery(Stamp.class);

		final Root<Stamp> root = query.from(Stamp.class);
		List<Predicate> conditions = new ArrayList<Predicate>();
		if (!StringUtils.isEmpty(keyword)) {
			String cKeyword = "%" + keyword.trim() + "%";
			conditions.add(cb.or(
					cb.like(root.get("stampId"), cKeyword),
					cb.like(root.get("orderCode"), cKeyword)));
		}
		
		if (available != null) {
			if (available) {
				conditions.add(cb.isNull(root.get("orderCode")));
			} else { // Associated
				conditions.add(cb.isNotNull(root.get("orderCode")));
			}
		}

		query.where(cb.and(conditions.toArray(new Predicate[0]))).orderBy(
				cb.desc(root.get("created")));
		final List<Stamp> stampList = em.createQuery(query)
				.setFirstResult((page) * size).setMaxResults(size)
				.getResultList();
		return stampList;
	}
}
