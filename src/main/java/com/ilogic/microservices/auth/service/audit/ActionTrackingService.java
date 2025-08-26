package com.ilogic.microservices.auth.service.audit;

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

import com.ilogic.microservices.auth.model.audit.ActionTracking;
import com.ilogic.microservices.model.audit.ActionType;
import com.ilogic.microservices.auth.repo.audit.ActionTrackingRepo;
import com.ilogic.microservices.auth.util.StringUtil;

@Service
public class ActionTrackingService {
	// The logger
	private static Logger logger = LoggerFactory.getLogger(ActionTrackingService.class);	
	
	@PersistenceContext
	EntityManager em;
	
	@Autowired
	ActionTrackingRepo actionTrackingRepo;
	
	public ActionTracking saveAction(ActionType actionType, 
			String phoneNumber, String content, String result,
			String actedBy) {
		ActionTracking actionTracking = new ActionTracking();
		actionTracking.setActionType(actionType);
		actionTracking.setPhoneNumber(phoneNumber);
		actionTracking.setContent(content);
		actionTracking.setResult(result);
		actionTracking.setActedBy(actedBy);
		logger.info("Audit action {} - phone {} - content {} - result {} - actedBy {}",
				actionType, phoneNumber, content, result, actedBy);
		return actionTrackingRepo.save(actionTracking);
	}
	
	public List<ActionTracking>	filterActionTracking(ActionType actionType, String actedBy, 
			String keyword, String result,
			int page, int size) {
		logger.info("filterActionTracking: actionType {} - actedBy {} - page {} - size {}",
				actionType, actedBy, page, size);
		final CriteriaBuilder cb = em.getCriteriaBuilder();
		final CriteriaQuery<ActionTracking> query = cb.createQuery(ActionTracking.class);
		final Root<ActionTracking> root = query.from(ActionTracking.class);
		List<Predicate> conditions = new ArrayList<Predicate>();
		if (!StringUtils.isEmpty(actedBy)) {
			conditions.add(cb.equal(root.get("actedBy"), actedBy));
		}
		if (!StringUtils.isEmpty(keyword)) {
			keyword = keyword.trim();
			String unaccentText = "%" + StringUtil.unAccent(keyword) + "%";
			String dText = "%" + StringUtil.dAccent(keyword) + "%";	
			conditions.add(cb.or(
					cb.like(root.get("content"), unaccentText),
					cb.like(root.get("phoneNumber"), unaccentText),
					cb.like(root.get("actedBy"), unaccentText),
					cb.like(root.get("content"), dText),
					cb.like(root.get("phoneNumber"), dText),
					cb.like(root.get("actedBy"), dText)));
		}		
		if (actionType != null) {
			conditions.add(cb.equal(root.get("actionType"), actionType));
		}
		if (!StringUtils.isEmpty(result)) {
			conditions.add(cb.equal(root.get("result"), result));
		}

		query.where(cb.and(conditions.toArray(new Predicate[0]))).orderBy(
				cb.desc(root.get("created")));
		if (page >= 0 && size > 0) {
			return em.createQuery(query)
					.setFirstResult((page) * size).setMaxResults(size)
					.getResultList();
		} else {
			return em.createQuery(query).getResultList();
		}
	}
	
	public List<ActionTracking> auditSms(String serviceId, String keyword, int page, int size){
		return this.filterActionTracking(ActionType.SEND_SMS, serviceId, keyword, null, page, size);
	}
	
	public int countSuccessSms(String serviceId, String orderCode){
		List<ActionTracking> retList = this.filterActionTracking(ActionType.SEND_SMS, serviceId, orderCode, "000", 0, 0);
		return retList.size();
	}
}
