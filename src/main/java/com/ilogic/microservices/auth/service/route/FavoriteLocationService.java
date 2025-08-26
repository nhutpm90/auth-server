package com.ilogic.microservices.auth.service.route;

import java.util.ArrayList;
import java.util.List;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import javax.persistence.criteria.CriteriaBuilder;
import javax.persistence.criteria.CriteriaQuery;
import javax.persistence.criteria.Join;
import javax.persistence.criteria.JoinType;
import javax.persistence.criteria.Predicate;
import javax.persistence.criteria.Root;

import org.apache.commons.lang.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.ilogic.microservices.auth.model.Contact;
import com.ilogic.microservices.auth.model.order.OrderBooking;
import com.ilogic.microservices.auth.model.route.FavoriteLocation;
import com.ilogic.microservices.auth.model.route.Location;
import com.ilogic.microservices.auth.repo.route.FavoriteLocationRepo;
import com.ilogic.microservices.auth.repo.route.LocationRepo;
import com.ilogic.microservices.auth.service.OrderBookingService;

@Service
public class FavoriteLocationService {
	// The logger
	private static Logger logger = LoggerFactory
			.getLogger(FavoriteLocationService.class);
		
	@Autowired
	private FavoriteLocationRepo favorLocRepo;
	
	@Autowired
	private LocationRepo locRepo;
	
	public FavoriteLocation like(Long accountId, Long locationId){
		if ((accountId == null) || (locationId == null)) {
			return null;
		}
		List<FavoriteLocation> lst = favorLocRepo.findByAccountAndLocation(accountId, locationId);
		if (lst == null) { // Save favorite location
			FavoriteLocation favor = new FavoriteLocation();
			favor.setAccountId(accountId);
			favor.setLocationId(locationId);
			return favorLocRepo.save(favor);
		}
		return lst.get(0);
	}
		
	public void dislike(Long accountId, Long locationId){
		favorLocRepo.removeFavoriteLocation(accountId, locationId);
	}
	
	public List<Location> filterFavoriteLocation(Long accountId, String keyword){
		logger.info("filterFavoriteLocation accountId: {} - keyword: {}", accountId, keyword);
		return locRepo.filterFavoriteLocation(accountId, keyword);
	}	
}
