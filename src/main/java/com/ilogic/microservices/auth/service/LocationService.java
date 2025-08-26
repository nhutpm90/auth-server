package com.ilogic.microservices.auth.service;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import javax.persistence.Query;
import javax.persistence.criteria.CriteriaBuilder;
import javax.persistence.criteria.CriteriaQuery;
import javax.persistence.criteria.Predicate;
import javax.persistence.criteria.Root;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import com.ilogic.microservices.auth.model.route.Location;
import com.ilogic.microservices.auth.model.wrapper.DetailLocationWrapper;
import com.ilogic.microservices.auth.repo.location.AreaCodeRepo;
import com.ilogic.microservices.auth.repo.route.LocationRepo;
import com.ilogic.microservices.auth.util.StringUtil;

@Service
public class LocationService {
	// The logger
	private static Logger logger = LoggerFactory
			.getLogger(LocationService.class);	
	
	@PersistenceContext
	private EntityManager em;

	@Autowired
	private LocationRepo locationRepo;
	
	@Autowired
	private KeyService keyService;	
	
	@Autowired
	private AreaCodeRepo areaCodeRepo;
	
	
	public Location saveLocation(String address){
		Location loc = this.getLocation(address);
		loc = keyService.correctLocation(loc);
	    
		logger.info("saveLocation - address {} - Lat {} - Lng {} ", 
				loc.getAddress(), loc.getLat(), loc.getLng());    
        return loc;
	}
	
	public Location saveLocation(String placeName, String address, Double lat, Double lng, 
			String street, String level1, String level2) {
		Location loc = this.getLocation(placeName, address, lat, lng);
		if (!StringUtils.isEmpty(street)) {
			loc.setStreet(street);
		}
		if (!StringUtils.isEmpty(level1)) {
			loc.setLevel1(level1);
		}
		if (!StringUtils.isEmpty(level2)) {
			loc.setLevel2(level2);			
		}

		//logger.info("Saved location - place name {} - address {} - Lat {} - Lng {} - street {] - level1 {} - level2 {}", 
		//		placeName, address, lat, lng, street, level1, level2);    
        return locationRepo.save(loc);
	}
	
	public Location saveLocation(String placeName, String address, Double lat, Double lng) {
		Location loc = this.getLocation(placeName, address, lat, lng);
	    loc = keyService.correctLocation(loc);
	    
		//logger.info("Saved location - place name {} - address {} - Lat {} - Lng {} ", 
		//		placeName, address, lat, lng);    
        return loc;
	}
	
	private Location getLocation(String address){
		address = address.trim();
		List<Location> retList = locationRepo.findByAddress(address);
		Location loc = null;
	    if ((retList == null) || (retList.size() == 0)){
	    	loc = new Location();
	    	loc.setAddress(address);
	    } else {
	    	loc = retList.get(0);
	    }
	    return loc;	    
	}
	
	private Location getLocation(String placeName, String address, Double lat, Double lng){
		Location loc = this.getLocation(address);
	    loc.setPlaceName(placeName);
	    loc.setLat(lat);
	    loc.setLng(lng);	    
		return loc;
	}
	
	public List<Location> findRelatedAddress(String addressKeyword) {
		return locationRepo.findByAddress(addressKeyword);
	}
	
	public List<Location> filterLocations(String text, 
			String level2, String level1, 
			int page, int size){
		final CriteriaBuilder cb = em.getCriteriaBuilder();
		final CriteriaQuery<Location> query = cb.createQuery(Location.class);
		final Root<Location> root = query.from(Location.class);

		List<Predicate> conditions = new ArrayList<Predicate>();
		if (!StringUtils.isEmpty(text)) {
			text = text.trim();
			String unaccentText = "%" + StringUtil.unAccent(text) + "%";
			String dText = "%" + StringUtil.dAccent(text) + "%";			
			conditions.add(cb.or(
					cb.like(root.get("placeName"), unaccentText),
					cb.like(root.get("address"), unaccentText),
					cb.like(root.get("placeName"), dText),
					cb.like(root.get("address"), dText)));
		}		
		if (!StringUtils.isEmpty(level2)) {	
			level2 = level2.trim();
			String unaccentLevel2 = "%" + StringUtil.unAccent(level2) + "%";
			String dLevel2 = "%" + StringUtil.dAccent(level2) + "%";
			conditions.add(cb.or(
					cb.like(root.get("level2"), unaccentLevel2),
					cb.like(root.get("level2"), dLevel2)));
		}
		if (!StringUtils.isEmpty(level1)) {			
			String cLevel1 = "%" + level1.trim() + "%";
			conditions.add(cb.like(root.get("level1"), cLevel1));
		}

		query.where(cb.and(conditions.toArray(new Predicate[0])));
		final List<Location> locList = em.createQuery(query)
				.setFirstResult((page) * size)
				.setMaxResults(size)
				.getResultList();
		return locList;
	}
	
	public List<DetailLocationWrapper> nearbyLocation(Double lat, Double lng, 
			Double nearByLat, Double nearByLng, Integer maxResult) {
		logger.info("nearbyLocation - lat {} nearByLat {} - lng {} nearByLng {} - maxResult {}", 
				lat, nearByLat, lng, nearByLng, maxResult);

		String queryStr = "SELECT l.lat, l.lng, l.street, l.level1, l.level2, l.address,"
				+ " (((acos(sin((:lat*pi()/180)) * sin((l.lat*pi()/180)) + cos((:lat*pi()/180)) * cos((l.lat*pi()/180)) * cos(((:lng - l.lng)*pi()/180))))*180/pi())*60*1.1515*1.609344) as distance FROM location l "
				+ " WHERE l.level1 IS NOT NULL AND l.level1 <> ''"
				+ "       AND ABS(l.lat - :lat) <= :nearByLat AND ABS(l.lng - :lng) <= :nearByLng"
				+ " ORDER BY distance ASC";
		try {
			Query query = em.createNativeQuery(queryStr);
			query.setParameter("lat", lat);
			query.setParameter("lng", lng);
			query.setParameter("nearByLat", nearByLat);
			query.setParameter("nearByLng", nearByLng);
			query.setMaxResults(maxResult);

			@SuppressWarnings("unchecked")
			List<Object[]> results = query.getResultList();
			logger.info("nearbyLocation - #results {}", (results != null ? results.size() : 0));
			return results.stream().map(record -> new DetailLocationWrapper(record)).collect(Collectors.toList());
		} catch (Exception e) {
			logger.error("Failed to find nearby location", e);
		}

		return null;
	}
	
	public Location findLocationByLatLng(Double lat, Double lng) {
		List<Location> retList = locationRepo.findByLatLng(lat, lng);
	    if ((retList != null) && (retList.size() > 0)){
	    	return retList.get(0);
	    }
		return null;
	}
}
