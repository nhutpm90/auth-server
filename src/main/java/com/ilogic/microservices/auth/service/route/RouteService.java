package com.ilogic.microservices.auth.service.route;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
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
import org.springframework.stereotype.Service;

import com.ilogic.microservices.auth.model.VehicleType;
import com.ilogic.microservices.auth.model.route.AreaCode;
import com.ilogic.microservices.auth.model.route.Route;
import com.ilogic.microservices.auth.model.route.RoutePoint;
import com.ilogic.microservices.auth.repo.route.LocationRepo;
import com.ilogic.microservices.auth.repo.route.RoutePointRepo;
import com.ilogic.microservices.auth.repo.route.RouteRepo;
import com.ilogic.microservices.auth.service.AreaCodeService;

@Service
public class RouteService {
	// The logger
	private static Logger logger = LoggerFactory.getLogger(RouteService.class);

	@PersistenceContext
	private EntityManager em;
	
	@Autowired
	private RouteRepo routeRepo;
	
	@Autowired
	private RoutePointRepo routePointRepo;
	
	@Autowired
	private LocationRepo locationRepo;
	
	@Autowired
	private AreaCodeService areaService;
	
	/**
	 * SO/EO - List of operating provinces 
	 * @param pickup or dropoff
	 * @return
	 */
	public List<String> getOperatingProvince(boolean pickup){
        if (pickup) {
			return routeRepo.findOperatingSource();
		} else {
			// Merge source & destination
			List<String> pSource = routeRepo.findOperatingSource();
			List<String> pDes = routeRepo.findOperatingDestination();	
			pSource.addAll(pDes.stream().filter(t -> pSource.stream().noneMatch(u -> t.equalsIgnoreCase(u)))
			   .collect(Collectors.toList()));
			return pSource;
		}		
	}
		
	public Route findBus(String source, String destination, 
			Double dropoffLat, Double dropoffLng){
		Route rt = this.findSameDayBus(source, destination, dropoffLat, dropoffLng);
		if (rt == null) {
			rt = this.findNextDayBus(source, destination, dropoffLat, dropoffLng);
		}
		return rt;
	}
	
	private List<Route> findRoute(String source, String destination, String orderTime) {
		final CriteriaBuilder cb = em.getCriteriaBuilder();
		final CriteriaQuery<Route> query = cb.createQuery(Route.class);
		final Root<Route> root = query.from(Route.class);

		List<Predicate> conditions = new ArrayList<Predicate>();
		conditions.add(cb.equal(root.get("active"), true));
		if (!StringUtils.isEmpty(source)) {
			conditions.add(cb.like(root.get("source"), 
					"%" + source.trim() + "%" ));
		} 			
		if (!StringUtils.isEmpty(destination)) {
			conditions.add(cb.like(root.get("destination"), 
					"%" + destination.trim() + "%" ));
		}
		if (!StringUtils.isEmpty(orderTime)) {
			conditions.add(cb.greaterThanOrEqualTo(root.get("cutoffTime"), orderTime));
		}
		logger.info("Finding route - source {} - destination {} - orderTime {}", 
				source, destination, orderTime);
		query.where(cb.and(conditions.toArray(new Predicate[0]))).orderBy(cb.asc(root.get("pricing")), cb.asc(root.get("cutoffTime")));
		final List<Route> routeList = em.createQuery(query).getResultList();
		return routeList;
	}
	
	/**
	 * Find SAME_DAY bus that matches below conditions
	 * 1. Same day (Order time <= Cutoff Time)
	 * 2. Cheapest pricing
	 * 3. Destination is nearby the drop-off location of order
	 * @param source
	 * @param destination
	 * @return
	 */
	public Route findSameDayBus(String source, String destination, 
			Double dropoffLat, Double dropoffLng){
		String orderTime = new SimpleDateFormat("HH:mm").format(new Date());
		logger.info("findSameDayBus - order time {} - source {} - destination {} - dropoff Lat {} - dropoff Lng {}", 
				orderTime, source, destination, dropoffLat, dropoffLng);
        List<Route> rtl = this.findRoute(source, destination, orderTime);
		Double minDistance = Double.MAX_VALUE;
		Route ret = null;
		if ((rtl != null) && (rtl.size() > 0)) {
			//logger.info("findSameDayBus - #found route {}", rtl.size());
			for (Route rt : rtl) {
				// Nearby destination
				if (rt.getDesLocation() != null) {
					Double distance = this.calculateDistance(
							rt.getDesLocation().getLat(), rt.getDesLocation().getLng(), 
							dropoffLat, dropoffLng);
					if ((distance != null) && (minDistance > distance)) {
						minDistance = distance;
						ret = rt;
					}
				}
			}
			if (ret == null){ // Use first route
				ret = rtl.get(0);
				//logger.info("Found SameDayBus - provider {} - source {} - destination {} - from {} - to {}", 
				//		ret.getProvider(), ret.getSource(), ret.getDestination(),
				//		ret.getSrcLocation().getPlaceName(), ret.getDesLocation().getPlaceName());
			}
		}
		
		return ret;
	}
	
	/**
	 * Find NEXT_DAY bus that matches below conditions
	 * 1. Reach the destination earliest
	 * 2. Cheapest pricing
	 * 3. Destination is nearby the drop-off location of order
	 * @param source
	 * @param destination
	 * @return
	 */
	public Route findNextDayBus(String source, String destination, 
			Double dropoffLat, Double dropoffLng){
		logger.info("findNextDayBus - source {} - destination {} - dropoff Lat {} - dropoff Lng {}", 
				source, destination, dropoffLat, dropoffLng);
		List<Route> rtl = this.findRoute(source, destination, null);
		Double minDistance = Double.MAX_VALUE;
		Route ret = null;
		if ((rtl != null) && (rtl.size() > 0)) {
			//logger.info("findNextDayBus - #found route {}", rtl.size());
			for (Route rt : rtl) {
				// Nearby destination
				if (rt.getDesLocation() != null) {
					Double distance = this.calculateDistance(
							rt.getDesLocation().getLat(), rt.getDesLocation().getLng(), 
							dropoffLat, dropoffLng);
					if ((distance != null) && (minDistance > distance)) {
						minDistance = distance;
						ret = rt;
					}
				}
			}
			if (ret == null){ // Use first route
				ret = rtl.get(0);
				//logger.info("Found NextDayBus - provider {} - source {} - destination {} - from {} - to {}", 
				//		ret.getProvider(), ret.getSource(), ret.getDestination(),
				//		ret.getSrcLocation().getPlaceName(), ret.getDesLocation().getPlaceName());
			}
		}
		
		return ret;
	}
	
	/**
	 * 
	 * @param lat1
	 * @param lng1
	 * @param lat2
	 * @param lng2
	 * @return Distance in km
	 */
	public Double calculateDistance(Double lat1, Double lng1, 
			Double lat2, Double lng2){
		if ((lat1 == lat2) && (lng1 == lng2)){
			return new Double(0);
		}
		
		Double pi = Math.PI;	
		double distance = (((Math.acos(Math.sin((lat1*pi/180)) * Math.sin((lat2*pi/180)) 
				+ Math.cos((lat1*pi/180)) * Math.cos((lat2*pi/180)) * Math.cos(((lng1 - lng2)*pi/180))))*180/pi)*60*1.1515*1.609344);
		if (Double.isNaN(distance)){
			return new Double(0);
		}		
		return distance;
	}
	
	
	
	public List<Route> filterRoutes(String source, String destination, String provider, Boolean active,
			int page, int size) {
		//logger.info("filterRoutes - source {} - destination {} - provider {} - active {} - page {] - size {}",
		//		source, destination, provider, active, page, size);
		final CriteriaBuilder cb = em.getCriteriaBuilder();
		final CriteriaQuery<Route> query = cb.createQuery(Route.class);
		final Root<Route> root = query.from(Route.class);

		List<Predicate> conditions = new ArrayList<Predicate>();
		if (!StringUtils.isEmpty(source)) {
			conditions.add(cb.like(root.get("source"), 
					("%" + source.trim() + "%")));
		} 			
		if (!StringUtils.isEmpty(destination)) {
			conditions.add(cb.like(root.get("destination"), 
					("%" + destination.trim() + "%")));
		}
		if (!StringUtils.isEmpty(provider)) {
			conditions.add(cb.like(root.get("provider"), 
					("%" + provider.trim() + "%")));
		}
		if (active != null){
			conditions.add(cb.equal(root.get("active"), active));
		}		

		query.where(cb.and(conditions.toArray(new Predicate[0]))).orderBy(cb.asc(root.get("source")), cb.asc(root.get("destination")));
		final List<Route> routeList = em.createQuery(query).setFirstResult((page) * size)
				.setMaxResults(size).getResultList();
		return routeList;
	}
	
	public Route saveRoute(Long id, String source, String destination,
			List<Long> stopPoints, 
			Long pricing, Long deliverToHomeFee,
			String cutoffTime,
			Long srcLocationId, Long desLocationId,
			Long distance, String provider,
			VehicleType vehicleType, Boolean active){
		Route rt = null;
		if (id != null) {
			rt = routeRepo.findOne(id);
		} 		
		if (rt == null) {
			rt = new Route();
		}
		rt.setSource(source);
		rt.setDestination(destination);
		rt.setProvider(provider);
		rt.setActive(active);
		if (pricing != null){
			rt.setPricing(pricing);
		}
		if (deliverToHomeFee != null){
			rt.setDeliverToHomeFee(deliverToHomeFee);
		}
		if (!StringUtils.isEmpty(cutoffTime)) {
			rt.setCutoffTime(cutoffTime);
		}
		if (srcLocationId != null) {
			rt.setSrcLocation(locationRepo.findOne(srcLocationId));
		}
		if (desLocationId != null) {
			rt.setDesLocation(locationRepo.findOne(desLocationId));
		}
		if (distance != null) {
			rt.setDistance(distance);
		}
		if (vehicleType != null) {
			rt.setVehicleType(vehicleType);
		}	
		if (stopPoints != null) {
			rt.setStopPoints(this.getStopPoints(stopPoints));
			
		}
		return routeRepo.save(rt);
	}
	
	private List<RoutePoint> getStopPoints(List<Long> pl) {
		List<RoutePoint> rpl = new ArrayList<RoutePoint>();
		for (Long id: pl) {
			rpl.add(routePointRepo.findOne(id));
		}
		return rpl;
	}
	
	public List<RoutePoint> filterRouteStop(String stopName,
			int page, int size) {
		//logger.info("filterRouteStop - stopName {} - page {] - size {}",
		//		stopName, page, size);
		final CriteriaBuilder cb = em.getCriteriaBuilder();
		final CriteriaQuery<RoutePoint> query = cb.createQuery(RoutePoint.class);
		final Root<RoutePoint> root = query.from(RoutePoint.class);

		List<Predicate> conditions = new ArrayList<Predicate>();
		if (!StringUtils.isEmpty(stopName)) {
			conditions.add(cb.like(root.get("location"), 
					("%" + stopName.trim() + "%")));
		} 					

		query.where(cb.and(conditions.toArray(new Predicate[0]))).orderBy(cb.asc(root.get("location")));
		final List<RoutePoint> rpList = em.createQuery(query).setFirstResult((page) * size)
				.setMaxResults(size).getResultList();
		return rpList;
	}
	
	private List<Route> findAndAddRoute(List<Route> rl, String src, String des) {
		Route chosenRoute = this.findSingleRoute(src, des);
		if (chosenRoute != null) {
			logger.info("Found route from province {} to {} - route ID {}", src, 
					des, chosenRoute.getId());			
			rl.add(chosenRoute);
		}
		
		return rl;
	}
	
	public List<Route> findEORoute(String srcProvince, String desProvince){
		List<Route> rl = new ArrayList<Route>();
		// Direct route
		rl = findAndAddRoute(rl, srcProvince, desProvince);
		if (rl.size() == 0) {
			// Via interchange
		    logger.info("Finding interchange route - source {} - destination {} ", srcProvince, desProvince);
			AreaCode srcInterchange = areaService.findMatchingInterchange(srcProvince);
			AreaCode desInterchange = areaService.findMatchingInterchange(desProvince);
			if ((srcInterchange != null) && (desInterchange != null)) {
				if (!srcProvince.equalsIgnoreCase(srcInterchange.getAreaName())) {
					rl = findAndAddRoute(rl, srcProvince, srcInterchange.getAreaName());
				}
				if (!srcInterchange.getAreaName().equalsIgnoreCase(desInterchange.getAreaName())) {
					rl = findAndAddRoute(rl, srcInterchange.getAreaName(), desInterchange.getAreaName());
				}
				if (!desInterchange.getAreaName().equalsIgnoreCase(desProvince)) {
					rl = findAndAddRoute(rl, desInterchange.getAreaName(), desProvince);
				}
			}
		}
		return rl;
	}
	
	private Route findSingleRoute(String source, String destination) {
		logger.info("Finding route - source {} - destination {}", source, destination);
		final CriteriaBuilder cb = em.getCriteriaBuilder();
		final CriteriaQuery<Route> query = cb.createQuery(Route.class);
		final Root<Route> root = query.from(Route.class);

		List<Predicate> conditions = new ArrayList<Predicate>();
		conditions.add(cb.equal(root.get("active"), true));
		if (!StringUtils.isEmpty(source)) {
			conditions.add(cb.like(root.get("source"), 
					"%" + source.trim() + "%" ));
		} 	
		if (!StringUtils.isEmpty(destination)) {
			conditions.add(cb.like(root.get("destination"),
					"%" + destination.trim() +  "%"));
		}
		// Looking for Bus -> 3 PL -> Cheap pricing
		query.where(cb.and(conditions.toArray(new Predicate[0]))).orderBy(cb.asc(root.get("is3PL")), cb.asc(root.get("pricing")));
		final List<Route> rl = em.createQuery(query).getResultList();
		if ((rl == null) || (rl.size() == 0)) {
			return null;
		}
		return rl.get(0);
	}	
}
