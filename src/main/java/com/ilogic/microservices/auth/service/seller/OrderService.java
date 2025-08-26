package com.ilogic.microservices.auth.service.seller;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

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
import com.ilogic.microservices.auth.model.common.SortingOption;
import com.ilogic.microservices.auth.model.order.GoodsCategory;
import com.ilogic.microservices.auth.model.order.OrderBooking;
import com.ilogic.microservices.auth.model.order.ParcelDimension;
import com.ilogic.microservices.auth.model.route.Location;
import com.ilogic.microservices.auth.model.wrapper.ParcelWrapper;
import com.ilogic.microservices.auth.model.wrapper.SellerOrderWrapper;
import com.ilogic.microservices.auth.service.OrderBookingService;
import com.ilogic.microservices.auth.service.exception.BoxException;
import com.ilogic.microservices.auth.service.exception.OrderException;
import com.ilogic.microservices.auth.util.StringUtil;
import com.ilogic.microservices.model.order.OrderStatus;
import com.ilogic.microservices.model.order.OrderType;

@Service
public class OrderService {
	// The logger
	private static Logger logger = LoggerFactory.getLogger(OrderService.class);
	
	@PersistenceContext
	private EntityManager em;

	@Autowired
	OrderBookingService orderBookingService;
	
	public List<SellerOrderWrapper> filterOrder(
			String username,
			OrderType orderType,
			String keyword,
			String statusKeyword,
			SortingOption sortingOption,
			int page,
			int size) {
		logger.info("filterOrder - Seller: {} - orderType: {} - keyword: {} - statusKeyword: {} - sortingOption: {} - page: {] - size: {}", 
				username, orderType,
				keyword, statusKeyword, sortingOption,
				page, size);
		final CriteriaBuilder cb = em.getCriteriaBuilder();
		final CriteriaQuery<OrderBooking> query = cb.createQuery(OrderBooking.class);
		final Root<OrderBooking> root = query.from(OrderBooking.class);
		final Join<OrderBooking, Contact> ctcSender = root.join("pickupInfo");
		final Join<OrderBooking, Location> locSender = root.join("pickupLocation", JoinType.LEFT);
		final Join<OrderBooking, Contact> ctcRecipient = root.join("dropOffInfo");
		final Join<OrderBooking, Location> locRecipient = root.join("dropOffLocation", JoinType.LEFT);

		List<Predicate> conditions = new ArrayList<Predicate>();		
		if (!StringUtils.isEmpty(username)) {
			conditions.add(cb.equal(root.get("createdBy"), username));
		}
		if (orderType != null) {
			conditions.add(cb.equal(root.get("orderType"), orderType));
		}
		if (!StringUtils.isEmpty(keyword)) {
			keyword = keyword.trim();
			String unaccentText = "%" + StringUtil.unAccent(keyword) + "%";
			String dText = "%" + StringUtil.dAccent(keyword) + "%";
			conditions.add(
				cb.or(cb.like(root.get("orderCode"), unaccentText),
					  cb.like(root.get("pickupHubCode"), unaccentText),
					  cb.like(root.get("dropOffHubCode"), unaccentText),
					  cb.like(ctcSender.get("phoneNumber"), unaccentText),
					  cb.like(ctcRecipient.get("phoneNumber"), unaccentText),
					  cb.like(ctcSender.get("name"), unaccentText),
					  cb.like(ctcRecipient.get("name"), unaccentText),
					  cb.like(locSender.get("address"), unaccentText),
					  cb.like(locRecipient.get("address"), unaccentText),
					  cb.like(ctcSender.get("name"), dText),
					  cb.like(ctcRecipient.get("name"), dText),
					  cb.like(locSender.get("address"), dText),
					  cb.like(locRecipient.get("address"), dText)));
		}
		if (!StringUtils.isEmpty(statusKeyword)) {
			List<OrderStatus> cStatusList = orderBookingService.getMatchingStatus(statusKeyword.trim());
			if (cStatusList.size() > 0) {
				conditions.add(root.get("orderStatus").in(cStatusList));
			}
		}
		
		if (sortingOption != null) {
			switch (sortingOption) {
			case ORDER_DESC:
				query.where(cb.and(conditions.toArray(new Predicate[0]))).orderBy(
						cb.desc(root.get("orderCode")));
				break;
			case DELIVERY_TIME_DESC:
				query.where(cb.and(conditions.toArray(new Predicate[0]))).orderBy(
						cb.desc(root.get("delivered")));
				break;
			default: // Recently updated orders
				query.where(cb.and(conditions.toArray(new Predicate[0]))).orderBy(
						cb.desc(root.get("updated")));
				break;			
			}
		} else { // Recently updated orders
			query.where(cb.and(conditions.toArray(new Predicate[0]))).orderBy(
					cb.desc(root.get("updated")));
		}

		List<OrderBooking> retList;
		if (size == 0){ // All
			retList = em.createQuery(query).getResultList();
		} else { //Paging
			retList = em.createQuery(query).setFirstResult((page) * size)
					.setMaxResults(size).getResultList();
		}		
		return retList.stream().map(o -> new SellerOrderWrapper(o))
				.collect(Collectors.toList());
	}
	
	/**
	 * Submit multiple orders at same time
	 * @param username Seller's username
	 * @param orderList List of order info
	 * @return
	 */
	public List<SellerOrderWrapper> submitOrders(String username, List<SellerOrderWrapper> orderList) {	
		List<SellerOrderWrapper> failedOrders = new ArrayList<SellerOrderWrapper>();
		for (SellerOrderWrapper so : orderList) {
			ParcelWrapper parcel = null;
			if ((so.getParcels() != null) && (so.getParcels().size() > 0)) {
				parcel = so.getParcels().get(0);
			}
			ParcelDimension parcelSize = ParcelDimension.SMALL_SIZED;
			GoodsCategory category = GoodsCategory.FASHION;
			Long dSize = 0L;
			Long rSize = 0L;
			Long cSize = 0L;	
			// Unit is kg
			Double weight = 0D;
			if (parcel != null) {
				parcelSize = parcel.getSize();
				category = parcel.getCategory();
				dSize = parcel.getdSize();
				rSize = parcel.getrSize();
				cSize = parcel.getcSize();
				weight = parcel.getWeight();
			}
			
			Contact pickupInfo = so.getPickupInfo();
			Location pickupLoc = so.getPickupLocation();
			Contact dropoffInfo = so.getDropOffInfo();
			Location dropoffLoc = so.getDropOffLocation();
			
			Long distance = 0L;
			Long pickupBoxId = null;
			String pickupHubCode = null;
			String dropOffHubCode = null;
			Long transactionId = null;
			
			Boolean handleWithCare = false;
			Boolean highValue = false;
			Boolean dangerous = false;
			Boolean smelling = false;
			Long handleWithCareFee = 0L;
			Long highValueFee = 0L;
			Long dangerousFee = 0L;
			Long smellingFee = 0L;
			
			Long routeId = null;
			Long deliveryLocationId = null;
			String deliveryHubCode= null;
			try {
				orderBookingService.submitOrder(
					so.getOrderType(), so.getVehicleType(), 
					parcelSize, dSize, rSize, cSize, weight,
					category, distance, 
					pickupBoxId, pickupHubCode, pickupLoc.getPlaceName(), pickupLoc.getAddress(), pickupLoc.getLat(), pickupLoc.getLng(), 
					pickupInfo.getName(), pickupInfo.getPhoneNumber(), 
					dropOffHubCode, dropoffLoc.getPlaceName(), dropoffLoc.getAddress(), dropoffLoc.getLat(), dropoffLoc.getLng(), 
					dropoffInfo.getName(), dropoffInfo.getPhoneNumber(), 
					so.getPreferredPickupTime(), so.getCodAmount(), so.getCashAdvancedAmount(), 
					so.getOfferCode(), so.getDiscount(), 
					so.getPaymentMethodId(), transactionId, 
					so.getShippingFee(), so.getCodFee(), so.getCashAdvancedFee(), so.getDoorToDoorFee(), 
					handleWithCareFee, highValueFee, dangerousFee, smellingFee,  
					so.getPickupAtBoxFee(), so.getDeliverToBoxFee(), 
					so.getPreTotalFee(), so.getTotalFee(), so.getVat(), 
					so.getRemark(), so.getDoorToDoor(), 
					handleWithCare, highValue, dangerous, smelling, 
					so.getImages(), 
					routeId, deliveryLocationId, deliveryHubCode);
			} catch (BoxException boex) {
				so.setErrorCode(boex.getErrorCode());
				failedOrders.add(so);
			} catch (OrderException oex) {
				so.setErrorCode(oex.getErrorCode());
				failedOrders.add(so);
			} catch (Exception e) {
				so.setErrorCode(e.getMessage());
				failedOrders.add(so);
			}
		}
		
		return failedOrders;
	}
	
}
