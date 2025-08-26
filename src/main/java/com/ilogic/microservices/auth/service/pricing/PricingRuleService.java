package com.ilogic.microservices.auth.service.pricing;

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

import com.ilogic.microservices.auth.model.ConditionType;
import com.ilogic.microservices.auth.model.OperatorType;
import com.ilogic.microservices.auth.model.VehicleType;
import com.ilogic.microservices.auth.model.order.ParcelDimension;
import com.ilogic.microservices.auth.model.pricing.EoPricingRule;
import com.ilogic.microservices.auth.model.pricing.MileType;
import com.ilogic.microservices.auth.model.pricing.PricingRule;
import com.ilogic.microservices.auth.model.pricing.SeoPricingRule;
import com.ilogic.microservices.auth.model.pricing.SoPricingRule;
import com.ilogic.microservices.auth.model.pricing.SpecialPricingRule;
import com.ilogic.microservices.auth.model.route.Route;
import com.ilogic.microservices.auth.repo.pricing.EoPricingRuleRepo;
import com.ilogic.microservices.auth.repo.pricing.PricingRuleRepo;
import com.ilogic.microservices.auth.repo.pricing.SeoPricingRuleRepo;
import com.ilogic.microservices.auth.repo.pricing.SoPricingRuleRepo;
import com.ilogic.microservices.auth.repo.pricing.SpecialPricingRuleRepo;
import com.ilogic.microservices.auth.util.ConditionUtil;
import com.ilogic.microservices.auth.util.StringUtil;
import com.ilogic.microservices.model.location.WardLevel;
import com.ilogic.microservices.model.order.OrderType;

@Service
public class PricingRuleService {
	// The logger
	private static Logger logger = LoggerFactory
			.getLogger(PricingRuleService.class);

	@Autowired
	private PricingRuleRepo pricingRuleRepo;
	
	@Autowired
	private SoPricingRuleRepo soPricingRuleRepo;
	
	@Autowired
	private EoPricingRuleRepo eoPricingRuleRepo;
	
	@Autowired
	private SeoPricingRuleRepo seoPricingRuleRepo;

	@Autowired
	private SpecialPricingRuleRepo specialPricingRuleRepo;	
	
	@PersistenceContext
	private EntityManager em;	
	
	public List<PricingRule> filterFOPricingRules(
			ParcelDimension size,
			String vehicles){		
		logger.info("filterFOPricingRules - size {} - vehicles {}", 
				size, vehicles);	
		
		final CriteriaBuilder cb = em.getCriteriaBuilder();
		final CriteriaQuery<PricingRule> query = cb.createQuery(PricingRule.class);
		
		final Root<PricingRule> root = query.from(PricingRule.class);
		
		List<Predicate> conditions = new ArrayList<Predicate>();
		if (size != null) {
			conditions.add(cb.equal(root.get("parcelSize"), size));
		}
		if (!StringUtils.isEmpty(vehicles)) {
			String cVehicles = "%" + vehicles + "%";
			conditions.add(cb.like(root.get("vehicles"), cVehicles));
		}

		query.select(root).where(cb.and(conditions.toArray(new Predicate[0])))
			.orderBy(cb.asc(root.get("parcelSize")), cb.asc(root.get("vehicles")), cb.asc(root.get("ruleChainNo")));
		final List<PricingRule> lst = em.createQuery(query).getResultList();

		return lst;
	}
	
	public List<SoPricingRule> filterSOPricingRules(
			String source,
			String destination,
			MileType mileType,
			int page, int size){		
		//logger.info("filterSOPricingRules - source {} - destination {} - page {} - size {}", 
		//		source, destination, page, size);	
		
		final CriteriaBuilder cb = em.getCriteriaBuilder();
		final CriteriaQuery<SoPricingRule> query = cb.createQuery(SoPricingRule.class);
		
		final Root<SoPricingRule> root = query.from(SoPricingRule.class);
		
		List<Predicate> conditions = new ArrayList<Predicate>();
		if (!StringUtils.isEmpty(source)) {
			String cSource = "%" + source.trim() +"%";
			conditions.add(cb.like(root.get("source"), cSource));
		}
		if (!StringUtils.isEmpty(destination)) {
			String cDes = "%" + destination.trim() + "%";
			conditions.add(cb.like(root.get("destination"), cDes));
		}
		if (mileType != null) {
			conditions.add(cb.equal(cb.upper(root.get("mileType")), mileType));
		}
		
		query.select(root).where(cb.and(conditions.toArray(new Predicate[0])))
			.orderBy(cb.asc(root.get("source")), cb.asc(root.get("destination")), cb.asc(root.get("parcelSize")));
		final List<SoPricingRule> lst = em.createQuery(query).setFirstResult((page) * size).setMaxResults(size)
				.getResultList();

		return lst;
	}
	
	public List<EoPricingRule> filterEOPricingRules(
			String source,
			String destination,
			WardLevel wardLevel,
			MileType mileType,
			int page, int size){		
		logger.info("filterEOPricingRules - source {} - destination {} - ward level {} - mile type {} - page {} - size {}", 
			source, destination, wardLevel, mileType, page, size);	
		
		final CriteriaBuilder cb = em.getCriteriaBuilder();
		final CriteriaQuery<EoPricingRule> query = cb.createQuery(EoPricingRule.class);
		
		final Root<EoPricingRule> root = query.from(EoPricingRule.class);
		
		List<Predicate> conditions = new ArrayList<Predicate>();
		if (!StringUtils.isEmpty(source)) {
			String cSource = "%" + source.trim() +"%";
			conditions.add(cb.like(root.get("source"), cSource));
		}
		if (!StringUtils.isEmpty(destination)) {
			String cDes = "%" + destination.trim() + "%";
			conditions.add(cb.like(root.get("destination"), cDes));
		}		
		if (wardLevel != null) {
			conditions.add(cb.equal(root.get("wardLevel"), wardLevel));
		}		
		if (mileType != null) {
			conditions.add(cb.equal(root.get("mileType"), mileType));
		}
		
		query.select(root).where(cb.and(conditions.toArray(new Predicate[0])))
			.orderBy(cb.asc(root.get("source")), cb.asc(root.get("destination")), cb.asc(root.get("parcelSize")));
		final List<EoPricingRule> lst = em.createQuery(query).setFirstResult((page) * size).setMaxResults(size)
				.getResultList();

		return lst;
	}
	
	public List<SeoPricingRule> filterSEOPricingRules(
			String source,
			String destination,
			WardLevel wardLevel,
			MileType mileType,
			int page, int size){		
		logger.info("filterSEOPricingRules - source {} - destination {} - ward level {} - mile type {} - page {} - size {}", 
			source, destination, wardLevel, mileType, page, size);	
		
		final CriteriaBuilder cb = em.getCriteriaBuilder();
		final CriteriaQuery<SeoPricingRule> query = cb.createQuery(SeoPricingRule.class);
		
		final Root<SeoPricingRule> root = query.from(SeoPricingRule.class);
		
		List<Predicate> conditions = new ArrayList<Predicate>();
		if (!StringUtils.isEmpty(source)) {
			String cSource = "%" + source.trim() +"%";
			conditions.add(cb.like(root.get("source"), cSource));
		}
		if (!StringUtils.isEmpty(destination)) {
			String cDes = "%" + destination.trim() + "%";
			conditions.add(cb.like(root.get("destination"), cDes));
		}		
		if (wardLevel != null) {
			conditions.add(cb.equal(root.get("wardLevel"), wardLevel));
		}		
		if (mileType != null) {
			conditions.add(cb.equal(root.get("mileType"), mileType));
		}
		
		query.select(root).where(cb.and(conditions.toArray(new Predicate[0])))
			.orderBy(cb.asc(root.get("source")), cb.asc(root.get("destination")), cb.asc(root.get("parcelSize")));
		final List<SeoPricingRule> lst = em.createQuery(query).setFirstResult((page) * size).setMaxResults(size)
				.getResultList();

		return lst;
	}
	
	
	public List<Route> filterRoutes(
			String source,
			String destination,
			String provider,
			int page, int size){		
		//logger.info("filterRoutes - source {} - destination {} - provider {} - page {} - size {}", 
		//		source, destination, provider, page, size);	
		
		final CriteriaBuilder cb = em.getCriteriaBuilder();
		final CriteriaQuery<Route> query = cb.createQuery(Route.class);
		
		final Root<Route> root = query.from(Route.class);
		
		List<Predicate> conditions = new ArrayList<Predicate>();
		if (!StringUtils.isEmpty(source)) {
			String cSource = "%" + source.trim() +"%";
			conditions.add(cb.like(root.get("source"), cSource));
		}
		if (!StringUtils.isEmpty(destination)) {
			String cDes = "%" + destination.trim() + "%";
			conditions.add(cb.like(root.get("destination"), cDes));
		}
		if (!StringUtils.isEmpty(provider)) {
			String cProvider = "%" + provider.trim() + "%";
			conditions.add(cb.like(root.get("provider"), cProvider));
		}
		
		query.select(root).where(cb.and(conditions.toArray(new Predicate[0]))).orderBy(cb.asc(root.get("id")));
		final List<Route> lst = em.createQuery(query).setFirstResult((page) * size).setMaxResults(size)
				.getResultList();

		return lst;
	}
	
	public List<SpecialPricingRule> getSpecialRules(String ruleName) {
		Sort cri = new Sort(Sort.Direction.ASC, "ruleNo");
		List<SpecialPricingRule> ruleList = this.specialPricingRuleRepo.findByRuleName(ruleName, cri);
		return ruleList;
	}

	public List<SpecialPricingRule> findSpecialPricingRules() {
		Sort cri = new Sort(Sort.Direction.ASC, "ruleName", "ruleNo");
		List<SpecialPricingRule> ruleList = specialPricingRuleRepo.findAll(cri);
		return ruleList;
	}
	
	public List<PricingRule> findPricingRules(String templateName, OrderType orderType) {
		Sort cri = new Sort(Sort.Direction.ASC, "parcelSize", "vehicles", "ruleChainNo");
		templateName = StringUtil.pricingTemplate(templateName);
		List<PricingRule> ruleList = pricingRuleRepo.findByOrderType(templateName, orderType, cri);
		return ruleList;
	}

	public List<PricingRule> findPricingRules(String templateName, OrderType orderType,
			VehicleType vehicleType,
			ParcelDimension size) {
		Sort cri = new Sort(Sort.Direction.ASC, "ruleChainNo");
		templateName = StringUtil.pricingTemplate(templateName);
		List<PricingRule> ruleList = pricingRuleRepo.findByOrderTypeAndVehicleTypeAndSize(
				templateName, orderType, vehicleType, size, cri);
		return ruleList;
	}
	
	public List<SoPricingRule> findSOPricingRules(String templateName, String source, String destination, 
			ParcelDimension size) {
		templateName = StringUtil.pricingTemplate(templateName);
		List<SoPricingRule> ruleList = soPricingRuleRepo.findSoPricingRules(
				templateName,
				source, destination, 
				size);
		return ruleList;
	}
	
	public List<EoPricingRule> findEOPricingRules(String templateName, String source, String destination, 
			ParcelDimension size) {
		templateName = StringUtil.pricingTemplate(templateName);
		List<EoPricingRule> ruleList = eoPricingRuleRepo.findEoPricingRules(
				templateName,
				source, destination, 
				size);
		return ruleList;
	}
	
	public List<SeoPricingRule> findSEOPricingRules(String templateName, ParcelDimension size) {
		templateName = StringUtil.pricingTemplate(templateName);
		List<SeoPricingRule> ruleList = seoPricingRuleRepo.findSeoPricingRules(templateName, size);
		return ruleList;
	}

	public PricingRule saveFOPricingRule(
			Long id, String vehicles,
			ConditionType conditionType, Long baseDistance, Long distanceLimit, 
			Long basePrice, Long pricePerKm, Double factor, Integer ruleChainNo) {
		PricingRule rule = pricingRuleRepo.findOne(id);
		if (rule == null) {
			return null;
		}
		if (vehicles != null) {
			rule.setVehicles(vehicles);
		}
		if (conditionType != null) {
			rule.setCondition(conditionType);
		}
		rule.setBaseDistance(baseDistance);
		rule.setDistanceLimit(distanceLimit);
		rule.setBasePrice(basePrice);
		rule.setPricePerKm(pricePerKm);		
		rule.setFactor(factor);
		if (ruleChainNo != null) {
			rule.setRuleChainNo(ruleChainNo);
		}
		return pricingRuleRepo.save(rule);

	}
	
	public SoPricingRule newSOPricingRule(
			String templateName,
			String source, String destination,
			MileType mileType, ParcelDimension size,
			Long basePrice, Long pricePerKm, Double factor){
		templateName = StringUtil.pricingTemplate(templateName);
		List<SoPricingRule> ml = soPricingRuleRepo.findMatchingRule(templateName, 
				source, destination, mileType, size);
		if ((ml != null) && ml.size() > 0) {
			return null;
		}
		
		SoPricingRule rule = new SoPricingRule();
		rule.setSource(source);
		rule.setDestination(destination);
		rule.setMileType(mileType);
		rule.setParcelSize(size);
		rule.setBasePrice(basePrice);	
		rule.setPricePerKm(pricePerKm);
		rule.setFactor(factor);	
		return soPricingRuleRepo.save(rule);
	}
	
	public SoPricingRule updateSOPricingRule(
			Long id, String source, String destination, MileType mileType,
			Long basePrice, Long pricePerKm, Double factor){
		SoPricingRule rule = soPricingRuleRepo.findOne(id);
		if (rule == null) {
			return null;
		}
		if (!StringUtils.isEmpty(source)) {
			rule.setSource(source);
		}
		if (!StringUtils.isEmpty(destination)) {
			rule.setDestination(destination);
		}
		if (mileType != null) {
			rule.setMileType(mileType);
		}
		rule.setBasePrice(basePrice);
		rule.setPricePerKm(pricePerKm);
		rule.setFactor(factor);
		return soPricingRuleRepo.save(rule);
	}
	
	public EoPricingRule newEOPricingRule(
			String templateName,
			String source, String destination, WardLevel wardLevel,
			MileType mileType, ParcelDimension size,
			Long basePrice, Long pricePerKg, Double factor){
		List<EoPricingRule> ml = null;
		templateName = StringUtil.pricingTemplate(templateName);
		if (wardLevel != null) {
			ml = eoPricingRuleRepo.findMatchingWardLevel(templateName, 
					source, destination, mileType, size, wardLevel);
		} else {
			ml = eoPricingRuleRepo.findMatchingRule(templateName,
					source, destination, mileType, size);
		}
		if ((ml != null) && ml.size() > 0) {
			return null;
		}
		
		EoPricingRule rule = new EoPricingRule();
		rule.setSource(source);
		rule.setDestination(destination);
		if (wardLevel != null) {
			rule.setWardLevel(wardLevel);
		}
		rule.setMileType(mileType);
		rule.setParcelSize(size);
		rule.setBasePrice(basePrice);	
		rule.setPricePerKg(pricePerKg);
		rule.setFactor(factor);	
		return eoPricingRuleRepo.save(rule);
	}
	
	public EoPricingRule updateEOPricingRule(
			Long id, String source, String destination, WardLevel wardLevel, MileType mileType,
			Long basePrice, Long pricePerKg, Double factor){
		EoPricingRule rule = eoPricingRuleRepo.findOne(id);
		if (rule == null) {
			return null;
		}
		if (!StringUtils.isEmpty(source)) {
			rule.setSource(source);
		}
		if (!StringUtils.isEmpty(destination)) {
			rule.setDestination(destination);
		}
		if (wardLevel != null) {
			rule.setWardLevel(wardLevel);
		}
		if (mileType != null) {
			rule.setMileType(mileType);
		}
		rule.setBasePrice(basePrice);
		rule.setPricePerKg(pricePerKg);
		rule.setFactor(factor);
		return eoPricingRuleRepo.save(rule);
	}
	
	public SeoPricingRule newSEOPricingRule(
			String templateName,
			String source, String destination, WardLevel wardLevel,
			MileType mileType, ParcelDimension size,
			Long basePrice, Long pricePerKg, Double factor){
		List<SeoPricingRule> ml = null;
		templateName = StringUtil.pricingTemplate(templateName);
		if (wardLevel != null) {
			ml = seoPricingRuleRepo.findMatchingWardLevel(templateName, mileType, size, wardLevel);
		} else {
			ml = seoPricingRuleRepo.findMatchingRule(templateName, source, destination, mileType, size);
		}
		if ((ml != null) && ml.size() > 0) {
			return null;
		}
		
		SeoPricingRule rule = new SeoPricingRule();
		rule.setSource(source);
		rule.setDestination(destination);
		if (wardLevel != null) {
			rule.setWardLevel(wardLevel);
		}
		rule.setMileType(mileType);
		rule.setParcelSize(size);
		rule.setBasePrice(basePrice);	
		rule.setPricePerKg(pricePerKg);
		rule.setFactor(factor);	
		return seoPricingRuleRepo.save(rule);
	}
	
	public SeoPricingRule updateSEOPricingRule(
			Long id, String source, String destination, WardLevel wardLevel, MileType mileType,
			Long basePrice, Long pricePerKg, Double factor){
		SeoPricingRule rule = seoPricingRuleRepo.findOne(id);
		if (rule == null) {
			return null;
		}
		if (!StringUtils.isEmpty(source)) {
			rule.setSource(source);
		}
		if (!StringUtils.isEmpty(destination)) {
			rule.setDestination(destination);
		}
		if (wardLevel != null) {
			rule.setWardLevel(wardLevel);
		}
		if (mileType != null) {
			rule.setMileType(mileType);
		}
		rule.setBasePrice(basePrice);
		rule.setPricePerKg(pricePerKg);
		rule.setFactor(factor);
		return seoPricingRuleRepo.save(rule);
	}
	
	
	public PricingRule newFOPricingRule(
			String templateName,
			ConditionType condition, ParcelDimension size, String vehicles, 
			Long distanceLimit, Long pricePerKm,
			Long baseDistance, Long basePrice, Double factor,
			Integer ruleChainNo){
		templateName = StringUtil.pricingTemplate(templateName);
		List<PricingRule> ml = pricingRuleRepo.findMatchingRule(templateName, OrderType.FO, size, vehicles, condition);
		if ((ml != null) && ml.size() > 0) {
			return null;
		}
		
		PricingRule rule = new PricingRule();
		rule.setOrderType(OrderType.FO);
		rule.setCondition(condition);
		rule.setSize(size);
		rule.setVehicles(vehicles);
		rule.setDistanceLimit(distanceLimit);
		rule.setPricePerKm(pricePerKm);
		rule.setBaseDistance(baseDistance);
		rule.setBasePrice(basePrice);		
		rule.setFactor(factor);		
		rule.setRuleChainNo(ruleChainNo);
		return pricingRuleRepo.save(rule);
	}

	public SpecialPricingRule saveSpecialRule(String ruleName,
			OperatorType operator, Long ruleValue) {
		SpecialPricingRule sRule = new SpecialPricingRule(ruleName, operator, ruleValue);
		sRule = specialPricingRuleRepo.save(sRule);
		return sRule;
	}
	
	private long calculateSpecialFee(SpecialPricingRule rl, Long amount) {
		double ret = 0;
		switch (rl.getOperator()) {
			case PERCENTAGE:
				ret = amount * rl.getRuleValue() / 100;
				break;
			case FIXED_AMOUNT:
				ret = rl.getRuleValue();
				break;
			default:
				break;
		}
		return Math.round(ret);
	}
	
	public Long getVatAmount(Long amountIncludedVat, String ruleName) {
		List<SpecialPricingRule> ruleList = this.getSpecialRules(ruleName);		
		if (ruleList != null) {
			for (SpecialPricingRule rl : ruleList) {
				//logger.info("getVatAmount - amountIncludedVat {} - ruleName {}", 
				//		amountIncludedVat, ruleName);
				double ret = 0;
				switch (rl.getOperator()) {
					case PERCENTAGE:
						ret = amountIncludedVat * rl.getRuleValue() / (rl.getRuleValue() + 100);
						break;
					case FIXED_AMOUNT:
						ret = rl.getRuleValue();
						break;
					default:
						break;
				}
				return Math.round(ret);			
			}
			// No matching rule
			return new Long(0);
		}
		// No rules
		return new Long(0);
	}
	
	public Long applySpecialRule(Long amount, String ruleName) {
		List<SpecialPricingRule> ruleList = this.getSpecialRules(ruleName);		
		if (ruleList != null) {
			for (SpecialPricingRule rl : ruleList) {
                // Simple rule
				if (rl.getConditionType() == null) {	
					logger.info("applySpecialRule - amount {} - ruleName {}", 
							amount, ruleName);
					return calculateSpecialFee(rl, amount);
				} else {
					//logger.info("Working on amount {} - ruleName {} - ConditionType {} - ConditionValue {} - Operator {} - RuleValue {} - RuleNo {}", 
					//		amount,
					//		rl.getRuleName(), rl.getConditionType(), rl.getConditionValue(), 
					//		rl.getOperator(), rl.getRuleValue(), rl.getRuleNo());
					
					boolean isMatch = ConditionUtil.isMatch(rl.getConditionType(), amount, rl.getConditionValue());
					if (isMatch) {
						return calculateSpecialFee(rl, amount);
					}
				}
			}
			// No matching rule
			return new Long(0);
		}
		// No rules
		return new Long(0);
	}
	
}