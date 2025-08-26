package com.ilogic.microservices.auth.service.offer;

import java.util.ArrayList;
import java.util.Date;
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
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import com.ilogic.microservices.auth.model.OfferCampaignStatus;
import com.ilogic.microservices.auth.model.OperatorType;
import com.ilogic.microservices.auth.model.offer.Offer;
import com.ilogic.microservices.auth.model.offer.OfferCampaign;
import com.ilogic.microservices.auth.repo.offer.OfferCampaignRepo;
import com.ilogic.microservices.auth.repo.offer.OfferRepo;
import com.ilogic.microservices.auth.util.DateUtil;
import com.ilogic.microservices.auth.util.SecurityUtil;

@Service
public class OfferCampaignService {
	// The logger
	private static Logger logger = LoggerFactory.getLogger(OfferCampaignService.class);
	
	@Autowired
	private OfferCampaignRepo offerCampaignRepo;
	
	@Autowired
	private OfferRepo offerRepo;
	
	@PersistenceContext
	private EntityManager em;
	
	public OfferCampaign removeOffer(Long campaignId, Long offerId) {
		OfferCampaign cmp = offerCampaignRepo.findOne(campaignId);
		if (cmp != null) {
			Offer offer = offerRepo.findOne(offerId);
			cmp.removeOffer(offer);
			offerCampaignRepo.save(cmp);
		}
		return null;
	}
	
	public OfferCampaign saveOffer(Long campaignId, Long offerId, 
	           String offerCode, OperatorType offerType, Long offerValue,
	           Long maxOfferValue, Long minOrderTotalFee, Long redemptionLimit,
	           Date validFrom, Date validTo) {
		OfferCampaign cmp = offerCampaignRepo.findOne(campaignId);
		if (cmp != null) {
			Offer offer = null;
			if (offerId != null) {
				offer = offerRepo.findOne(offerId);
			} else {
			    offer = new Offer();
			}
			offer.setOfferCode(offerCode);
			offer.setOfferType(offerType);
			offer.setOfferValue(offerValue);
			offer.setMaxOfferValue(maxOfferValue);
			offer.setMinOrderTotalFee(minOrderTotalFee);
			offer.setRedemptionLimit(redemptionLimit);
			if (validFrom != null) {
				offer.setValidFrom(validFrom);
			} else {
				offer.setValidFrom(cmp.getValidStartDate());
			}			
			if (validTo != null) {
				offer.setValidTo(validTo);
			} else {
				offer.setValidTo(cmp.getValidEndDate());
			}
			
			offer = offerRepo.save(offer);
			cmp.addOffer(offer);
			return offerCampaignRepo.save(cmp);
		}
		return null;
	}
	
	public OfferCampaign createOfferCampaign(
			OfferCampaignStatus status,
			String name,
			String des,
			Long totalBudget,
			Date start,
			Date end) {
		OfferCampaign cmp = new OfferCampaign();
		cmp = setCampaignInfo(cmp, name, des, totalBudget, start, end);
		cmp.setStatus(status);
		
		return offerCampaignRepo.save(cmp);
	}
	
	private OfferCampaign setCampaignInfo(OfferCampaign cmp, 
			String name,
			String des,
			Long totalBudget,
			Date start,
			Date end) {
		cmp.setName(name);
		if (des != null) {
			cmp.setDescription(des);
		}
		if (totalBudget != null) {
			cmp.setTotalBudget(totalBudget);
		}
		if (start != null) {
			cmp.setValidStartDate(start);
		}
		if (end != null) {
			cmp.setValidEndDate(end);
		}
		String updatedBy = SecurityUtil.getCurrentUserName();
		cmp.setUpdatedBy(updatedBy);
		
		return cmp;
	}
	
	/**
	 * Only enable to update campaign information if in DRAFT or WAITING_FOR_APPROVAL status
	 * @param id
	 * @param name
	 * @param des
	 * @param totalBudget
	 * @param start
	 * @param end
	 * @return
	 */
	public OfferCampaign updateOfferCampaign(
			Long id,
			String name,
			String des,
			Long totalBudget,
			Date start,
			Date end) {
		OfferCampaign cmp = offerCampaignRepo.findOne(id);
		if ((cmp != null) 
			&& (cmp.getStatus() == OfferCampaignStatus.DRAFT 
			    || cmp.getStatus() == OfferCampaignStatus.WAITING_FOR_APPROVAL)) {
			cmp = setCampaignInfo(cmp, name, des, totalBudget, start, end);
			return offerCampaignRepo.save(cmp);
		} 
		return null;
	}

	public List<OfferCampaign> pagingCampaign(
			int page, int size) {
		PageRequest pageRequest = new PageRequest(page, size,
				Sort.Direction.DESC, "created");
		return offerCampaignRepo.findAll(pageRequest);
	}
	
	public List<OfferCampaign> filterCampaign(
			String text,
			Date from, Date to,
			int page, int size){
		final CriteriaBuilder cb = em.getCriteriaBuilder();
		final CriteriaQuery<OfferCampaign> query = cb.createQuery(OfferCampaign.class);
		
		final Root<OfferCampaign> root = query.from(OfferCampaign.class);
		
		List<Predicate> conditions = new ArrayList<Predicate>();
		if (!StringUtils.isEmpty(text)) {
			String cName = "%"+  text.trim() + "%";
			conditions.add(cb.or(cb.like(root.get("name"), cName),
								 cb.like(root.get("description"), cName)));
		}

		// Get offer campaign that is valid in duration
		Predicate fromPre = null;
		Predicate toPre = null;
		if (from != null) {
			fromPre = cb.lessThanOrEqualTo(root.get("validStartDate"), DateUtil.beginOfDay(from));
		} 
		if (to != null) {
			toPre = cb.greaterThanOrEqualTo(root.get("validEndDate"), DateUtil.beginOfDay(to));
		}
		if ((fromPre != null) && (toPre != null)) {
			conditions.add(cb.or(fromPre, toPre));
		} else if (fromPre != null) {
			conditions.add(fromPre);
		} else if (toPre != null){ 
			conditions.add(toPre);
		}

		query.select(root).distinct(true);
		query.where(cb.and(conditions.toArray(new Predicate[0]))).orderBy(cb.desc(root.get("updated")));
		final List<OfferCampaign> ocList = em.createQuery(query).setFirstResult((page) * size).setMaxResults(size)
				.getResultList();
		return ocList;
	}
	
	public OfferCampaign getOfferCampaign(Long campaignId) {
		return offerCampaignRepo.findOne(campaignId);
	}
}
