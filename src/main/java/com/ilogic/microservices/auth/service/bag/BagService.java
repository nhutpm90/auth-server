package com.ilogic.microservices.auth.service.bag;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.stream.Collectors;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import javax.persistence.criteria.CriteriaBuilder;
import javax.persistence.criteria.CriteriaQuery;
import javax.persistence.criteria.Join;
import javax.persistence.criteria.Predicate;
import javax.persistence.criteria.Root;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import com.google.gson.Gson;
import com.ilogic.microservices.auth.model.bag.Bag;
import com.ilogic.microservices.auth.model.order.MileInfo;
import com.ilogic.microservices.auth.model.order.MileStatus;
import com.ilogic.microservices.auth.model.order.OrderBooking;
import com.ilogic.microservices.auth.model.order.Parcel;
import com.ilogic.microservices.auth.model.order.ParcelDimension;
import com.ilogic.microservices.auth.model.wrapper.GhtkResponseWrapper;
import com.ilogic.microservices.auth.model.wrapper.OrderBagWrapper;
import com.ilogic.microservices.auth.model.wrapper.SpeedLinkResponseWrapper;
import com.ilogic.microservices.auth.model.wrapper.VietstarOrderResponseWrapper;
import com.ilogic.microservices.auth.repo.order.BagRepo;
import com.ilogic.microservices.auth.repo.order.OrderBookingRepo;
import com.ilogic.microservices.auth.util.AuthConstant;
import com.ilogic.microservices.auth.util.RestUtil;
import com.ilogic.microservices.auth.util.SecurityUtil;

@Service
public class BagService {
	// The logger
	private static Logger logger = LoggerFactory.getLogger(BagService.class);	
	
	@PersistenceContext
	private EntityManager em;
	
	@Autowired
	BagRepo bagRepo;
	
	@Autowired
	OrderBookingRepo orderRepo;
	
	@Autowired
	RestUtil restUtil;
	
	@Autowired
	Gson gs;
	
	public Bag addOrUpdateBag(String bagCode, 
			String source,
			String destination,
			List<String> orders,
			String note, String serviceId) {
		logger.info("addOrUpdateBag - bagCode {}", bagCode);
		Bag bag = bagRepo.findByCode(bagCode);
		if (bag == null) {
			bag = new Bag();
			bag.setBagCode(bagCode);
			bag.setServiceId(serviceId);//Set service for create 3PL order
		}
		if (!StringUtils.isEmpty(source)) {
			bag.setSource(source);
		}
		if (!StringUtils.isEmpty(destination)) {
			bag.setDestination(destination);
		}
		Double weight = 0D;
		if (orders != null) {
			List<String> uniqueOrders = new ArrayList<>(new HashSet<>(orders));
			bag.setOrders(uniqueOrders);
			
			// Update bag code of current mile as packaged format
			for (String orderCode : uniqueOrders){
				OrderBooking ord = orderRepo.findByOrderCode(orderCode);
				if (ord != null){
					MileInfo mi = ord.getCurrentMileInfo();
					if (mi != null){
						mi.setBagCode(bagCode);
						logger.info("set bag code {} to current mile of order {}",
								bagCode, orderCode);
					}
					ord = orderRepo.save(ord);					
					weight = this.addWeight(weight, ord.getParcels());
				}
			}
		}
		if (StringUtils.isEmpty(note)){
			bag.setNote(note);
		}
		bag.setUpdatedBy(SecurityUtil.getCurrentUserName());
		bag.setWeight(weight);
		return bagRepo.save(bag);		
	}
	
	private Double addWeight(Double weight, List<Parcel> parcels) {
		for (Parcel p : parcels) {
			ParcelDimension pSize = p.getSize();
			switch (pSize) {
			case SMALL_SIZED:
			case MEDIUM_SIZED:
			case LARGE_SIZED:
				weight += pSize.weight();
				break;
			default: // BULKY
				weight += p.getDSize() * p.getRSize() * p.getCSize() / 6000;
				break;
			}			
		}
		return weight;
	}
	
	public Bag getBagInfo(String bagCode){
		return bagRepo.findByCode(bagCode);
	}
	
	public List<Bag> filterBag(String text, int page, int size) {
		logger.info("filterBag - text {} - page {} - size {}", 
				text, page, size);
		final CriteriaBuilder cb = em.getCriteriaBuilder();
		final CriteriaQuery<Bag> query = cb.createQuery(Bag.class);
		final Root<Bag> root = query.from(Bag.class);
		final Join<Bag, String> orders = root.join("orders");

		List<Predicate> conditions = new ArrayList<Predicate>();
		if (!StringUtils.isEmpty(text)) {
			String cText = "%" + text.trim() + "%";
			conditions.add(cb.or(
					cb.like(root.get("bagCode"), cText),
					cb.like(root.get("source"), cText),
					cb.like(root.get("destination"), cText),
					cb.like(root.get("note"), cText),
					cb.like(orders, cText)));
		}
		query.select(root).distinct(true)
			 .where(cb.and(conditions.toArray(new Predicate[0]))).orderBy(
				cb.desc(root.get("updated")),
				cb.asc(root.get("bagCode")));
		final List<Bag> result = em.createQuery(query)
				.setFirstResult((page) * size)
				.setMaxResults(size)
				.getResultList();
		return result;	
	}
	
	public List<String> getDistinctBagCode() {
		logger.info("getDistinctBagCode ... ");
		final CriteriaBuilder cb = em.getCriteriaBuilder();
		final CriteriaQuery<String> query = cb.createQuery(String.class);
		final Root<MileInfo> root = query.from(MileInfo.class);
		
		// Filter in-process mile that has not packaged
		List<Predicate> conditions = new ArrayList<Predicate>();
		conditions.add(cb.equal(root.get("mileStatus"), MileStatus.INPROCESS));
		conditions.add(cb.isNotNull(root.get("bagCode")));
		conditions.add(cb.notLike(root.get("bagCode"), "%/%/%"));
		
		query.select(root.get("bagCode")).distinct(true);
		query.where(cb.and(conditions.toArray(new Predicate[0]))).orderBy(cb.asc(root.get("bagCode")));
		final List<String> bagList = em.createQuery(query).getResultList();		
		logger.info("#distinct bag code {}", bagList.size());
		return bagList;
	}
	
	public List<OrderBagWrapper> filterOrders(String bagCode, String srcProvinceCode, String desProvinceCode, String partner,
			int page, int size){
		logger.info("filterOrderBag - bag code {} - source province code {} - destination {} - partner {} - page {} - size {}", 
				bagCode, srcProvinceCode, desProvinceCode, partner, page, size);
		final CriteriaBuilder cb = em.getCriteriaBuilder();
		final CriteriaQuery<OrderBooking> query = cb.createQuery(OrderBooking.class);
		final Root<OrderBooking> root = query.from(OrderBooking.class);
		final Join<OrderBooking, MileInfo> mileInfo = root.join("mileInfo");
		
		// Filter in-process mile that has same source & destination province
		List<Predicate> conditions = new ArrayList<Predicate>();
		conditions.add(cb.isNotNull(root.get("shipmentCode")));
		conditions.add(cb.equal(mileInfo.get("mileStatus"), MileStatus.INPROCESS));
		conditions.add(cb.isNotNull(mileInfo.get("bagCode")));
		conditions.add(cb.notLike(mileInfo.get("bagCode"), "%/%/%"));
		
		if(!StringUtils.isEmpty(partner)) {
			logger.info("Equal partner {}", partner);
			conditions.add(cb.equal(mileInfo.get("partner"), partner));
		}
		
		if (!StringUtils.isEmpty(bagCode)) {
			String cBagCode = "%" + bagCode.trim() + "%";
			logger.info("Like condition {}", cBagCode);
			conditions.add(cb.like(mileInfo.get("bagCode"), cBagCode));
		} else if (!StringUtils.isEmpty(srcProvinceCode) && !StringUtils.isEmpty(desProvinceCode)) {
			String cBagCode = "%" + srcProvinceCode + "%/%" + desProvinceCode + "%";
			logger.info("Like condition {}", cBagCode);
			conditions.add(cb.like(mileInfo.get("bagCode"), cBagCode));
		} else if (!StringUtils.isEmpty(srcProvinceCode)) {
			String cBagCode = "%" + srcProvinceCode + "%" ;
			logger.info("Like condition {}", cBagCode);
			conditions.add(cb.like(mileInfo.get("bagCode"), cBagCode));
		} else if (!StringUtils.isEmpty(desProvinceCode)) {
			String cBagCode = "%" + desProvinceCode + "%";
			logger.info("Like condition {}", cBagCode);
			conditions.add(cb.like(mileInfo.get("bagCode"), cBagCode));
		}
		
		query.where(cb.and(conditions.toArray(new Predicate[0]))).orderBy(
				cb.asc(root.get("shipmentCode")), cb.asc(mileInfo.get("bagCode")));
		final List<OrderBooking> ordList = em.createQuery(query)
				.setFirstResult((page) * size).setMaxResults(size)
				.getResultList();		
		List<OrderBagWrapper> retList = ordList.stream().map(o -> new OrderBagWrapper(o)).collect(Collectors.toList());
		logger.info("#order {} - #result {}", ordList.size(), retList.size());
		return retList;
	}
	
	public Bag create3PLOrder(String bagCode) {
		try {
			Object _3plResponse = null;
			logger.info("#Create 3PL Order : bagCode {}", bagCode);
			Bag bag = bagRepo.findByCode(bagCode);
			if(bag != null) {
				//Create 3PL order : SpeedLink/GHTK/VietStar
				String serviceId = bag.getServiceId();
				if (!StringUtils.isEmpty(serviceId)) {
					switch (serviceId) {
					case AuthConstant.SPEEDLINK_PARTNER:
						SpeedLinkResponseWrapper response = restUtil.createSpeedLinkBagOrder(bag);
						if (response != null && response.getError_code() == 1) {
							bag.setPartnerWayBill(response.getBooking_no());
						}
						_3plResponse = response;
						break;
					case AuthConstant.GHTK_PARTNER:
						GhtkResponseWrapper responseSaving = restUtil.createGhtkBagOrder(bag);
						if (responseSaving != null && responseSaving.getSuccess()) {
							bag.setPartnerWayBill(responseSaving.getPartnerWaybill());
						}
						_3plResponse = responseSaving;
						break;
					case AuthConstant.VIETSTAR_PARTNER:
						VietstarOrderResponseWrapper vietstarResponse = restUtil.createVietstarBagOrder(bag);
						if (vietstarResponse != null && vietstarResponse.getIsSuccess() == 1) {
							bag.setPartnerWayBill(vietstarResponse.getData().getShipmentNumber());
						}
						_3plResponse = vietstarResponse;
						break;
					}
				}
			}
			logger.info("#Create 3PL Order : response {}", this.gs.toJson(_3plResponse));
			return bagRepo.save(bag);
		} catch (Exception e) {
			logger.info("Create 3PL Order : Can not save bag - bagCode {}", bagCode);
			return null;
		}
		
	}
	
}
