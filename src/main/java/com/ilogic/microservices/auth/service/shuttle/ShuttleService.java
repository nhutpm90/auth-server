package com.ilogic.microservices.auth.service.shuttle;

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
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import com.ilogic.microservices.auth.model.Vehicle;
import com.ilogic.microservices.auth.model.VehicleType;

@Service
public class ShuttleService {
	// The logger
	private static Logger logger = LoggerFactory.getLogger(ShuttleService.class);
	
	@PersistenceContext
	private EntityManager em;
	
	public List<Vehicle> filterShuttleList(String vehicleCode, 
			VehicleType vehicleType,
			String managedBy){
		//logger.info("filterShuttleList - vehicleCode {} - vehicleType {}", 
		//		vehicleCode, vehicleType);	
		final CriteriaBuilder cb = em.getCriteriaBuilder();
		final CriteriaQuery<Vehicle> query = cb.createQuery(Vehicle.class);
		final Root<Vehicle> root = query.from(Vehicle.class);
		
		List<Predicate> conditions = new ArrayList<Predicate>();
		conditions.add(cb.equal(root.get("ilogicProperty"), true));
		if (!StringUtils.isEmpty(vehicleCode)) {
			String cCode = "%" + vehicleCode.trim() + "%";
			conditions.add(cb.like(root.get("vehicleCode"), cCode));
		}		
		if (vehicleType != null) {
			conditions.add(cb.equal(root.get("vehicleType"), vehicleType));
		}	
		if (!StringUtils.isEmpty(managedBy)){
			conditions.add(cb.like(root.get("managedBy"), "%" + managedBy.trim() + "%" ));
		}		
		query.where(cb.and(conditions.toArray(new Predicate[0]))).orderBy(cb.asc(root.get("vehicleCode")));
		final List<Vehicle> lst = em.createQuery(query).getResultList();
	
		return lst;
	}
	
}
