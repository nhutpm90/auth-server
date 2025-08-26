package com.ilogic.microservices.auth.service.seller;

import java.util.ArrayList;
import java.util.List;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import javax.persistence.criteria.CriteriaBuilder;
import javax.persistence.criteria.CriteriaQuery;
import javax.persistence.criteria.Join;
import javax.persistence.criteria.Predicate;
import javax.persistence.criteria.Root;

import org.apache.commons.lang.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.ilogic.microservices.auth.model.Contact;
import com.ilogic.microservices.auth.model.common.SortingOption;
import com.ilogic.microservices.auth.model.route.Location;
import com.ilogic.microservices.auth.model.seller.Customer;
import com.ilogic.microservices.auth.repo.seller.CustomerRepo;
import com.ilogic.microservices.auth.service.ContactService;
import com.ilogic.microservices.auth.service.LocationService;

@Service
public class CustomerService {
	// The logger
	private static Logger logger = LoggerFactory.getLogger(CustomerService.class);
	
	@PersistenceContext
	private EntityManager em;
	
	@Autowired
	CustomerRepo customerRepo;
	
	@Autowired
	ContactService contactService;
	
	@Autowired
	LocationService locationService;
	
	
		
	public List<Customer> filterCustomer(
			Long sellerId,
			String keyword,
			SortingOption sortingOption,
			int page,
			int size) {
		logger.info("filterCustomer - seller ID: {} - keyword: {} - sortingOption: {} - page: {} - size: {}", 
			sellerId, keyword, sortingOption, page, size);
		final CriteriaBuilder cb = em.getCriteriaBuilder();
		final CriteriaQuery<Customer> query = cb.createQuery(Customer.class);
		final Root<Customer> root = query.from(Customer.class);
		final Join<Customer, Contact> ctc = root.join("contact");
		final Join<Customer, Location> loc = root.join("location");

		List<Predicate> conditions = new ArrayList<Predicate>();
		
		if (sellerId != null) {
			conditions.add(cb.equal(root.get("sellerId"), sellerId));
		}
		if (!StringUtils.isEmpty(keyword)) {
			String cKeyword = "%" + keyword.trim() + "%";
			conditions.add(
				cb.or(
					cb.or(cb.like(ctc.get("phoneNumber"), cKeyword),
						  cb.like(ctc.get("name"), cKeyword)),
				    cb.like(loc.get("address"), cKeyword)));
		}	
		
		if (sortingOption != null) {
			switch (sortingOption) {
			case NAME_ASC:
				query.where(cb.and(conditions.toArray(new Predicate[0]))).orderBy(
						cb.asc(ctc.get("name")));
				break;
			case NAME_DESC:
				query.where(cb.and(conditions.toArray(new Predicate[0]))).orderBy(
						cb.desc(ctc.get("name")));
				break;
			case PHONE_ASC:
				query.where(cb.and(conditions.toArray(new Predicate[0]))).orderBy(
						cb.asc(ctc.get("phoneNumber")));
				break;
			case PHONE_DESC:
				query.where(cb.and(conditions.toArray(new Predicate[0]))).orderBy(
						cb.desc(ctc.get("phoneNumber")));
				break;
			default: // Recently customer
				query.where(cb.and(conditions.toArray(new Predicate[0]))).orderBy(
						cb.desc(root.get("id")));
				break;			
			}
		} else { // Recently customer
			query.where(cb.and(conditions.toArray(new Predicate[0]))).orderBy(
					cb.desc(root.get("id")));
		}

		if (size == 0){ // All
			return em.createQuery(query).getResultList();
		} else { //Paging
			return em.createQuery(query).setFirstResult((page) * size)
					.setMaxResults(size).getResultList();
		}
	}
	
	public Customer save(Long sellerId, String name, String phoneNumber, String address){
		logger.info("Save Customer - name: {} - phone: {} - address: {}",
				name, phoneNumber, address);
		List<Customer> cusList = customerRepo.findCustomer(sellerId, phoneNumber, name, address);
		if ((cusList != null) && (cusList.size() > 0)) {
			return cusList.get(0);
		}
		Customer cus = new Customer();
		cus.setSellerId(sellerId);
		Contact ct = contactService.saveContact(name, phoneNumber);
		cus.setContact(ct);
		Location loc = locationService.saveLocation(address);
		cus.setLocation(loc);
		return customerRepo.save(cus);
	}
	
	
}
