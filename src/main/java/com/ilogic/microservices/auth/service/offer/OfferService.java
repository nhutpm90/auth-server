 package com.ilogic.microservices.auth.service.offer;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.GregorianCalendar;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import javax.persistence.Query;
import javax.persistence.criteria.CriteriaBuilder;
import javax.persistence.criteria.CriteriaQuery;
import javax.persistence.criteria.Join;
import javax.persistence.criteria.Predicate;
import javax.persistence.criteria.Root;

import org.apache.commons.lang.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import com.google.gson.Gson;
import com.ilogic.microservices.ResponseWrapper;
import com.ilogic.microservices.auth.model.Account;
import com.ilogic.microservices.auth.model.OperatorType;
import com.ilogic.microservices.auth.model.marketing.MarketingNotification;
import com.ilogic.microservices.auth.model.offer.BoxApplyType;
import com.ilogic.microservices.auth.model.offer.Offer;
import com.ilogic.microservices.auth.model.offer.OfferAccount;
import com.ilogic.microservices.auth.model.offer.OfferAccountApplyType;
import com.ilogic.microservices.auth.model.offer.OfferAccountDetail;
import com.ilogic.microservices.auth.model.offer.OfferAccountDetailWrapper;
import com.ilogic.microservices.auth.model.offer.OfferApplyRange;
import com.ilogic.microservices.auth.model.offer.OfferApplyRangeType;
import com.ilogic.microservices.auth.model.offer.OfferDetailStatus;
import com.ilogic.microservices.auth.model.offer.OfferEntity;
import com.ilogic.microservices.auth.model.offer.OfferPartner;
import com.ilogic.microservices.auth.model.offer.OfferPartnerApplyType;
import com.ilogic.microservices.auth.model.offer.OfferPartnerDetail;
import com.ilogic.microservices.auth.model.offer.OfferWrapper;
import com.ilogic.microservices.auth.model.offer.PricingAdapter;
import com.ilogic.microservices.auth.model.offer.UserReward;
import com.ilogic.microservices.auth.model.order.OrderBooking;
import com.ilogic.microservices.auth.model.payment.PaymentMethod;
import com.ilogic.microservices.auth.model.payment.PaymentType;
import com.ilogic.microservices.auth.model.wrapper.BoxPricingWrapper;
import com.ilogic.microservices.auth.model.wrapper.PricingWrapper;
import com.ilogic.microservices.auth.repo.marketing.MarketingNotificationRepo;
import com.ilogic.microservices.auth.repo.offer.OfferAccountDetailRepo;
import com.ilogic.microservices.auth.repo.offer.OfferAccountRepo;
import com.ilogic.microservices.auth.repo.offer.OfferApplyRangeRepo;
import com.ilogic.microservices.auth.repo.offer.OfferPartnerRepo;
import com.ilogic.microservices.auth.repo.offer.OfferRepo;
import com.ilogic.microservices.auth.repo.order.OrderBookingRepo;
import com.ilogic.microservices.auth.repo.order.PaymentMethodRepo;
import com.ilogic.microservices.auth.service.AccountService;
import com.ilogic.microservices.auth.util.AuthConstant;
import com.ilogic.microservices.auth.util.DateUtil;
import com.ilogic.microservices.auth.util.MathUtil;
import com.ilogic.microservices.model.order.OrderType;

@Service
public class OfferService {
	
	private static Logger logger = LoggerFactory.getLogger(OfferService.class);
	
	@PersistenceContext
	private EntityManager em;
	
	@Autowired
	private OfferRepo offerDAO;
	
	@Autowired
	private OfferAccountRepo offerAccountDAO;
	
	@Autowired
	private OfferPartnerRepo offerPartnerDAO;
	
	@Autowired
	private OfferAccountDetailRepo offerAccountDetailRepo;
	
	@Autowired
	private OfferApplyRangeRepo offerApplyRangeDAO;
	
	@Autowired
	private AccountService accountService;
	
	@Autowired
	private PaymentMethodRepo paymentMethodRepo;

	@Autowired
	private MarketingNotificationRepo marketingNotificationRepo;
	
	@Autowired
	private OrderBookingRepo orderBookingRepo;
	
	@Autowired
	private Gson gs;
	
	public Offer getOfferById(Long id) {
		return this.offerDAO.findOne(id);
	}
	
	public OfferAccountDetail getOfferAccountDetailById(Long id) {
		return this.offerAccountDetailRepo.findOne(id);
	}
	
	public Offer getOfferByOfferCode(String offerCode) {
		return this.offerDAO.findByOfferCode(offerCode);
	}
	
	public PaymentMethod getPaymentMethod(Long paymentMethodId) {
		PaymentMethod paymentMethod = null;
		if(paymentMethodId != null) {
			paymentMethod = this.paymentMethodRepo.findOne(paymentMethodId);
		}
		return paymentMethod;
	}
	
	public ResponseWrapper addOrUpdateOffer(Offer offer) {
		String errorCode = null;
		Offer ret = null;
		try {
			logger.warn("addOrUpdateOffer offer {}", this.gs.toJson(offer));
			Long id = offer.getId();
			offer.setOfferCode(offer.getOfferCode().toUpperCase());
			if(id == null) {
				String offerCode = offer.getOfferCode();
				Offer offerDb = this.getOfferByOfferCode(offerCode);
				if(offerDb == null) {
					// add offer
					List<OfferApplyRange> applyRanges = offer.getApplyRanges();
					for(OfferApplyRange applyRange : applyRanges) {
						applyRange.setOffer(offer);
					}
					offer.setIsActive(false);
					ret = this.offerDAO.save(offer); 
				} else {
					errorCode = AuthConstant.ERR_OFFER_CODE_EXISTED;
					logger.warn("addOrUpdateOffer offer code {} is existed, please choose another one", offerCode);
				}
			} else {
				Offer offerDb = this.getOfferById(id);
				if(offerDb != null) {
					Boolean isActive = offerDb.getIsActive();
					if(isActive == null || !isActive) {
						offerDb.setOfferType(offer.getOfferType());
						offerDb.setBudgetLimit(offer.getBudgetLimit());
						offerDb.setOfferValue(offer.getOfferValue());
						offerDb.setMaxOfferValue(offer.getMaxOfferValue());
						offerDb.setMinOrderTotalFee(offer.getMinOrderTotalFee());
						offerDb.setRedemptionLimit(offer.getRedemptionLimit());
						offerDb.setAccRedemptionLimit(offer.getAccRedemptionLimit());
						offerDb.setAccRedemptionLimitInDay(offer.getAccRedemptionLimitInDay());
						offerDb.setAccRedemptionLimitInWeek(offer.getAccRedemptionLimitInWeek());
						offerDb.setAccRedemptionLimitInMonth(offer.getAccRedemptionLimitInMonth());
						offerDb.setAccountApplyType(offer.getAccountApplyType());
						offerDb.setValidAccounts(offer.getValidAccounts());
						offerDb.setPartnerApplyType(offer.getPartnerApplyType());
						offerDb.setValidPartners(offer.getValidPartners());
						ret = this.offerDAO.save(offerDb); 
					} else {
						errorCode = AuthConstant.ERR_OFFER_IS_ACTIVATED;
						logger.warn("addOrUpdateOffer offer {} should be deactivated before update", id);
					}
				} else {
					errorCode = AuthConstant.ERR_OFFER_NOT_FOUND;
					logger.warn("addOrUpdateOffer not found offer - {}", id);
				}
			}
		} catch(Exception ex) {
			errorCode = AuthConstant.ERR_UNKNOWN;
			logger.error("addOrUpdateOffer:: {}", ex.getMessage());
		}
		
		ResponseWrapper resp = null;
		if(errorCode == null && ret != null) {
			resp = new ResponseWrapper(true);
			resp.setData(ret);
		} else {
			resp = new ResponseWrapper(errorCode);
		}
		return resp;
	}
	
	public List<Offer> getOffers() {
		return this.offerDAO.findAll();
	}
	
	public boolean isDateBetween(Date date, Date fromDate, Date toDate) {
		return date.compareTo(fromDate) >= 0 && date.compareTo(toDate) <= 0;
	}
	
	public OfferAccount getOfferAccount(Long accountId, Long offerId) {
		List<OfferAccount> offerAccounts = this.offerAccountDAO.findByAccountIdAndOfferId(accountId, offerId);
		if(offerAccounts != null && !offerAccounts.isEmpty()) {
			return offerAccounts.get(0);
		}
		return null;
	}

	public OfferPartner getOfferPartner(String serviceId, Long offerId) {
		List<OfferPartner> offerPartners = this.offerPartnerDAO.findByServiceIdAndOfferId(serviceId, offerId);
		if(offerPartners != null && !offerPartners.isEmpty()) {
			return offerPartners.get(0);
		}
		return null;
	}
	
	public OfferWrapper getBoxBookingOfferDiscount(String offerCode, String hubCode, String serviceId, 
			PaymentType paymentType, List<BoxPricingWrapper> pricingList) {
		List<PricingAdapter> pricingAdapterList = new ArrayList<PricingAdapter>();
		for(BoxPricingWrapper wrapper : pricingList) {
			pricingAdapterList.add(this.convertToPricingAdapter(wrapper, paymentType));
		}
		Map<OrderType, List<PricingAdapter>> pricingAdapterMap = new HashMap<OrderType, List<PricingAdapter>>();
		pricingAdapterMap.put(OrderType.BOX_BOOKING, pricingAdapterList);
		
		List<String> hubCodes = new ArrayList<String>();
		hubCodes.add(hubCode);
		return this.getOfferDiscount(offerCode, hubCodes, serviceId, pricingAdapterMap);
	}
	
	public OfferWrapper getFoSoOfferDiscount(String offerCode, List<String> hubCodes, PaymentType paymentType, Map<OrderType, List<PricingWrapper>> pricingMap) {
		Map<OrderType, List<PricingAdapter>> pricingAdapterMap = new HashMap<OrderType, List<PricingAdapter>>();
		for(Map.Entry<OrderType, List<PricingWrapper>> pricingEntry : pricingMap.entrySet()) {
			OrderType orderType = pricingEntry.getKey();
			List<PricingWrapper> pricingList = pricingEntry.getValue();
			
			List<PricingAdapter> pricingAdapterList = new ArrayList<PricingAdapter>();
			pricingAdapterMap.put(orderType, pricingAdapterList);
			
			for(PricingWrapper pricing : pricingList) {
				pricingAdapterList.add(this.convertToPricingAdapter(pricing, paymentType));
			}
		}
		return this.getOfferDiscount(offerCode, hubCodes, pricingAdapterMap);
	}
	
	private void convertToPricingWrapper(PricingAdapter pricingAdapter) {
		Object data = pricingAdapter.getData();
		if(data instanceof PricingWrapper) {
			PricingWrapper pricing = (PricingWrapper)data;
			pricing.setOfferCode(pricingAdapter.getOfferCode());
			pricing.setPreTotalFee(pricingAdapter.getPreTotalFee());
//			pricing.setTotalFee(pricingAdapter.getTotalFee());
			pricing.setTotalFee(pricingAdapter.getRoundedTotalFee());
			pricing.setDiscount(pricingAdapter.getDiscount());
		} else if(data instanceof BoxPricingWrapper) {
			BoxPricingWrapper pricing = (BoxPricingWrapper)data;
			pricing.setOfferCode(pricingAdapter.getOfferCode());
			pricing.setPreTotalFee(pricingAdapter.getPreTotalFee());
//			pricing.setTotalFee(pricingAdapter.getTotalFee());
			pricing.setTotalFee(pricingAdapter.getRoundedTotalFee());
			pricing.setDiscount(pricingAdapter.getDiscount());
		}
	}
	
	private PricingAdapter convertToPricingAdapter(Object data, PaymentType paymentType) {
		PricingAdapter adapter = new PricingAdapter();
		if(data instanceof PricingWrapper) {
			PricingWrapper pricing = (PricingWrapper)data;
			adapter.setData(data);
			adapter.setTotalFee(pricing.getTotalFee());
			adapter.setPaymentType(paymentType);
		} else if(data instanceof BoxPricingWrapper) {
			BoxPricingWrapper pricing = (BoxPricingWrapper)data;
			adapter.setData(data);
			adapter.setTotalFee(pricing.getTotalFee());
			adapter.setPaymentType(paymentType);
		}
		return adapter;
	}
	
	private Long roundDiscount(Long discountValue) {
		Long result = null;
		if(discountValue != null) {
			result = MathUtil.roundUp(discountValue, 1000l);
		}
		return result;
	}
	
	// B2CPD-2023: BEGIN
	private OfferWrapper getOfferDiscount(String offerCode, List<String> hubCodes, 
			Map<OrderType, List<PricingAdapter>> pricingMap) {
		return this.getOfferDiscount(offerCode, hubCodes, null, pricingMap);
	}
	// B2CPD-2023: END
	
	private boolean isPartnerApplicable(Offer offer) {
		boolean result = false;
		try {
			OfferPartnerApplyType partnerApplyType = offer.getPartnerApplyType();
			result = partnerApplyType == OfferPartnerApplyType.GROUP_OF_PARTNERS;
		} catch(Exception ex) {
			logger.error("Error isPartnerApplicable: message: {}", ex.getMessage());
		}
		return result;
	}
	
	private OfferWrapper getOfferDiscount(String offerCode, List<String> hubCodes, String serviceId, 
			Map<OrderType, List<PricingAdapter>> pricingMap) {
		OfferWrapper offerWrapper = new OfferWrapper();
		try {
			logger.info("getOfferDiscount: offerCode: {} - hubCodes {} - pricingMap: size {}", offerCode, hubCodes, pricingMap.size());
			Offer offer = this.offerDAO.findByOfferCode(offerCode);
			
			// check whether offer is applicable or not
			// check offer is existed
			// check offer date valid
			// check offer redemption valid
			// check offer apply time valid
			// check hub code valid
			// check parter valid
			// B2CPD-2023: BEGIN
			String isOfferApplicable = this.isOfferApplicable(offer, hubCodes, serviceId);
			// B2CPD-2023: END
			offerWrapper.setErrorCode(isOfferApplicable);
			if(!AuthConstant.APPLY_OFFER_SUCCESS.equals(isOfferApplicable)) {
				return offerWrapper;
			}
			
			// B2CPD-2023: BEGIN
			boolean isPartnerApplicable = this.isPartnerApplicable(offer);
			if(!isPartnerApplicable) {
				Account account = this.accountService.findMe();
				if (account != null) {
					String isAccountApplicable = this.isAccountApplicable(account, offer);
					// check account applicable
					// check offer account limit
					// check offer account limit in day
					// check offer account limit in week
					// check offer account limit in month
					offerWrapper.setErrorCode(isAccountApplicable);
					if (!AuthConstant.APPLY_OFFER_SUCCESS.equals(isAccountApplicable)) {
						return offerWrapper;
					}
				}
			}
			// B2CPD-2023: END
			
			boolean isAtLeastApplicable = false;
			List<String> errorCodes = new ArrayList<String>();
			for (Map.Entry<OrderType, List<PricingAdapter>> order : pricingMap.entrySet()) {
				OrderType orderType = order.getKey();
				
				// check order applicable
				String orderApplicableErrCode = this.isOrderTypeApplicable(orderType, offer);
				boolean isOrderApplicable = AuthConstant.APPLY_OFFER_SUCCESS.equals(orderApplicableErrCode);
				if(!isOrderApplicable) {
					errorCodes.add(orderApplicableErrCode);
				}
				
				List<PricingAdapter> pricingList = order.getValue();
				for (PricingAdapter pricing : pricingList) {
					Long preTotalFee = pricing.getTotalFee();
					Long totalFee = preTotalFee;
					Long discount = 0l;
					Long roundedTotalFee = totalFee; 
					if(isOrderApplicable) {
						// check order type
						// check offer min order value valid
						// check total budget
						OfferEntity offerEntity = this.getOfferDiscount(offer, pricing.getPaymentType(), preTotalFee);
						String errorCode = offerEntity.getErrorCode();
						if (AuthConstant.APPLY_OFFER_SUCCESS.equals(errorCode)) {
							isAtLeastApplicable = true;
							totalFee = offerEntity.getRemainingValue();
							roundedTotalFee = offerEntity.getRoundedRemainingValue();
							discount = offerEntity.getDiscount();
							pricing.setOfferCode(offerCode);
						} else {
							errorCodes.add(errorCode);
						}
					}
					pricing.setPreTotalFee(preTotalFee);
					pricing.setTotalFee(totalFee);
					pricing.setRoundedTotalFee(roundedTotalFee);
					pricing.setDiscount(discount);
					// convert back to pricing wrapper
					this.convertToPricingWrapper(pricing);
				}
			}
			
			if(isAtLeastApplicable) {
				offerWrapper.setErrorCode(AuthConstant.APPLY_OFFER_SUCCESS);
				offerWrapper.setPricingAdapterMap(pricingMap);
			} else {
				if(!errorCodes.isEmpty()) {
					offerWrapper.setErrorCode(errorCodes.get(0));
				}
			}
		} catch(UsernameNotFoundException unnf) {
			logger.info("getOfferDiscount: unnf: {}", unnf.getMessage());
			offerWrapper.setErrorCode(AuthConstant.ERR_OFFER_INVALID);
		} catch(Exception ex) {
			logger.error("Error getOfferDiscount: message: {}", ex.getMessage());
			return null;
		}
		return offerWrapper;
	}
	
	private OfferEntity getOfferDiscount(Offer offer, PaymentType paymentType, Long orderValue) {
		OfferEntity ret = new OfferEntity();
		try {
			String isOfferApplicable = this.isOrderValueApplicable(offer, orderValue);
			ret.setErrorCode(isOfferApplicable);
			if(AuthConstant.APPLY_OFFER_SUCCESS.equals(isOfferApplicable)) {
				// calculate the total discount of this offer
				Long discountValue = this.calculateOfferDiscount(offer, orderValue);
				ret.setOfferId(offer.getId());
				ret.setDiscount(discountValue);
				Long remainingValue = orderValue - discountValue;
				Long roundedRemainingValue = remainingValue;
				if(paymentType != null) {
					ret.setPaymentType(paymentType);
					switch (paymentType) {
						case CASH:
							// only round value in case payment method is CASH
							roundedRemainingValue = this.roundDiscount(remainingValue);
							break;
						case MOMO:
							// MOMO only accepts minimum payment of 1000 VND 
							if(remainingValue < 1000) {
								roundedRemainingValue = this.roundDiscount(remainingValue);
							}
						default:
							break;
					}
				}
				ret.setRemainingValue(remainingValue);
				ret.setRoundedRemainingValue(roundedRemainingValue);
			}
		} catch(Exception ex) {
			ret.setErrorCode(AuthConstant.ERR_UNKNOWN);
			logger.error("Error getOfferDiscount: message: {}", orderValue, ex.getMessage());
		}
		return ret;
	}
	
	private Long calculateOfferDiscount(Offer offer, Long orderValue) {
		Long discount = null;
		try {
			// calculate the total discount of this offer
			OperatorType offerType = offer.getOfferType();
			Long offerValue = offer.getOfferValue();
			logger.info("Calculate offer discount offerType: {} - offerValue: {} - orderValue: {}", 
					offerType, offerValue, orderValue);
			switch (offerType) {
				case PERCENTAGE:
					discount = orderValue * offerValue / 100;
					// ex: if orderOffer is 200.000, discount 15% 
					// -> discount = 200000 * 15 / 100 = 30.000
					break;
				case FIXED_AMOUNT:
					discount = orderValue - offerValue;
					if(discount < 0) {
						discount = orderValue;
					}
					// ex: if orderOffer is 50.000, fixed amount 5.000
					// -> discount = 50000 - 5000 = 45.000
					break;
				case DISCOUNT_AMOUNT:
					discount = offerValue;
					if(orderValue < offerValue) {
						discount = orderValue;
					}
					break;
				default:
					break;
			}
			if(discount != null) {
				Long maxOfferValue = offer.getMaxOfferValue();
				if(maxOfferValue != null && maxOfferValue < discount) {
					discount = maxOfferValue;
				}
			}
		} catch(Exception ex) {
			logger.error("Error calculateOfferDiscount {}", ex.getMessage());
		}
		return discount;
	}
	
	public String isAccountApplicable(Account account, Offer offer) {
		String result = AuthConstant.APPLY_OFFER_SUCCESS;
		try {
			// check account applicable
			Long accountId = account.getId();
			String username = account.getUsername();
			if(offer.getAccountApplyType() == OfferAccountApplyType.GROUP_OF_ACCOUNTS) {
				List<String> validAccounts = offer.getValidAccounts();
				if(validAccounts == null || !validAccounts.contains(username)) {
					logger.info("Offer is not applied for account['"+username+"']");
					return AuthConstant.ERR_ACC_IS_NOT_APPLIED;
				}
			}
			
			OfferAccount offerAccount = this.getOfferAccount(accountId, offer.getId());
			if(offerAccount != null) {
				// check offer account limit
				Integer offerRedemptionLimit = offer.getAccRedemptionLimit();
				Integer offerAccRedemptionCount = offerAccount.getRedemptionCount();
				if(offerRedemptionLimit != null && offerAccRedemptionCount != null
						&& offerAccRedemptionCount >= offerRedemptionLimit) {
					logger.info("Account redemption is exceeded current['"+offerAccRedemptionCount+"'], limit['"+offerRedemptionLimit+"']");
					return AuthConstant.ERR_ACC_REDEMPTION_IS_EXCEEDED;
				}
				
				// check offer account limit in day
				Integer offerRedemptionLimitInDay = offer.getAccRedemptionLimitInDay();
				Integer offerAccRedemptionCountInDay = offerAccount.getRedemptionCountInDay();
				if(offerRedemptionLimitInDay != null && offerAccRedemptionCountInDay != null
						&& offerAccRedemptionCountInDay >= offerRedemptionLimitInDay) {
					logger.info("Account daily redemption is exceeded current['"+offerAccRedemptionCountInDay+"'], limit['"+offerRedemptionLimitInDay+"']");
					return AuthConstant.ERR_ACC_DAILY_REDEMPTION_IS_EXCEEDED;
				}
				
				// check offer account limit in week
				Integer offerRedemptionLimitInWeek = offer.getAccRedemptionLimitInWeek();
				Integer offerAccRedemptionCountInWeek = offerAccount.getRedemptionCountInWeek();
				if(offerRedemptionLimitInWeek != null && offerAccRedemptionCountInWeek != null
						&& offerAccRedemptionCountInWeek >= offerRedemptionLimitInWeek) {
					logger.info("Account weekly redemption is exceeded current['"+offerAccRedemptionCountInWeek+"'], limit['"+offerRedemptionLimitInWeek+"']");
					return AuthConstant.ERR_ACC_WEEKLY_REDEMPTION_IS_EXCEEDED;
				}
				
				// check offer account limit in month
				Integer offerRedemptionLimitInMonth = offer.getAccRedemptionLimitInMonth();
				Integer offerAccRedemptionCountInMonth = offerAccount.getRedemptionCountInMonth();
				if(offerRedemptionLimitInMonth != null && offerAccRedemptionCountInMonth != null
						&& offerAccRedemptionCountInMonth >= offerRedemptionLimitInMonth) {
					logger.info("Account monthly redemption is exceeded current['"+offerAccRedemptionCountInMonth+"'], limit['"+offerRedemptionLimitInMonth+"']");
					return AuthConstant.ERR_ACC_MONTHLY_REDEMPTION_IS_EXCEEDED;
				}
			}
		} catch(Exception ex) {
			logger.error("Error isAccountApplicable {}", ex.getMessage());
			result = AuthConstant.ERR_UNKNOWN;
		}
		return result;
	}
	
	public String isOfferApplicable(Offer offer, List<String> hubCodes, String serviceId) {
		String result = AuthConstant.APPLY_OFFER_SUCCESS;
		try {
			// check offer is existed
			if(offer == null) {
				return AuthConstant.ERR_OFFER_CODE_IS_NOT_EXISTED;
			}
			
			// check offer date valid
			Date currentDate = new Date();
			if(!isDateBetween(currentDate, offer.getValidFrom(), offer.getValidTo())) {
				logger.info("offer is only valid between ['"+offer.getValidFrom()+"'] and ['"+offer.getValidTo()+"']");
				return AuthConstant.ERR_OFFER_TYPE_EXPIRED_OR_NOT_APPLICABLE;
			}
			
			// check offer redemption valid
			if(offer.getRedemptionCount() != null && offer.getRedemptionLimit() != null
					&& offer.getRedemptionCount() >= offer.getRedemptionLimit()) {
				logger.info("offer redemption is exceeded");
				return AuthConstant.ERR_OFFER_REDEMPTION_IS_EXCEEDED;
			}
			
			// check offer apply time valid
			if(offer.getApplyRangeType() == OfferApplyRangeType.SPECIFIC_TIME_RANGES) {
				Long offerId = offer.getId();
				List<OfferApplyRange> applyRanges = this.offerApplyRangeDAO.findByOfferId(offerId);
				boolean isApplyRangeValid = false;
				if(applyRanges != null && !applyRanges.isEmpty()) {
					Calendar c = GregorianCalendar.getInstance();
					c.setTime(currentDate);
					int currentHour = c.get(Calendar.HOUR_OF_DAY);
					int currentMinute = c.get(Calendar.MINUTE);
					for(OfferApplyRange applyRange : applyRanges) {
						if(currentHour >= applyRange.getStartHour() && currentHour <= applyRange.getEndHour()
								&& currentMinute >= applyRange.getStartMinute() && currentMinute <= applyRange.getEndMinute()) {
							isApplyRangeValid = true;
							break;
						}
					}
				}
				if(!isApplyRangeValid) {
					logger.info("Offer apply range is not valid");
					return AuthConstant.ERR_OFFER_APPLY_RANGE_IS_NOT_APPLICABLE;
				}
			}
			
			// check hub code valid
			if(offer.getBoxApplyType() == BoxApplyType.GROUP_OF_BOXES) {
				if(hubCodes == null) {
					hubCodes = new ArrayList<String>();
				}
				List<String> validHubCodes = offer.getValidHubCodes();
				if(validHubCodes == null || !this.isHubCodeValid(validHubCodes, hubCodes)) {
					logger.info("Offer is not applied for hubCode {}", hubCodes);
					return AuthConstant.ERR_HUB_CODE_IS_NOT_APPLIED;
				}
			}
			
			// B2CPD-2023: BEGIN
			// check partner valid
			if(offer.getPartnerApplyType() == OfferPartnerApplyType.GROUP_OF_PARTNERS) {
				if(serviceId == null) {
					// change error code later for specific message
					// for ex: promo code only be applied for partner "xyz"
					logger.info("Offer is not applied for partner {}", serviceId);
					return AuthConstant.ERR_PARTNER_IS_NOT_APPLIED;
				} else {
					List<String> validPartners = offer.getValidPartners();
					if(validPartners == null || !validPartners.contains(serviceId)) {
						logger.info("Offer is not applied for partner {}", serviceId);
						return AuthConstant.ERR_PARTNER_IS_NOT_APPLIED;
					}
				}
			}
			// B2CPD-2023: END
		} catch(Exception ex) {
			logger.error("Error isOfferApplicable {}", ex.getMessage());
			result = AuthConstant.ERR_UNKNOWN;
		}
		return result;
	}
	
	public boolean isHubCodeValid(List<String> validHubCodes, List<String> hubCodes) {
		logger.info("isHubCodeValid:: validHubCodes {} - hubCodes {}", validHubCodes, hubCodes);
		boolean isHubCodeValid = false;
		try {
			for(String hubCode : hubCodes) {
				if(validHubCodes.contains(hubCode)) {
					isHubCodeValid = true;
					break;
				}
			}
		} catch(Exception ex) {
			logger.error("isHubCodeValid:: validHubCodes {} - hubCodes {}", validHubCodes, hubCodes);
		}
		return isHubCodeValid;
	}
	
	public String isOrderTypeApplicable(OrderType orderType, Offer offer) {
		String result = AuthConstant.APPLY_OFFER_SUCCESS;
		try {
			// check order type
			List<OrderType> orderTypes = offer.getOrderTypes();
			if(orderTypes != null && !orderTypes.isEmpty() && !orderTypes.contains(orderType)) {
				logger.info("Order type['"+orderType+"'] is not applicable");
				return AuthConstant.ERR_ORDER_TYPE_NOT_APPLICABLE;
			}
		} catch(Exception ex) {
			logger.error("Error isOrderApplicable {}", ex.getMessage());
			result = AuthConstant.ERR_UNKNOWN;
		}
		return result;
	}
	
	public String isOrderValueApplicable(Offer offer, Long orderValue) {
		String result = AuthConstant.APPLY_OFFER_SUCCESS;
		try {
			// check offer min order value valid
			if(offer.getMinOrderTotalFee() != null && orderValue < offer.getMinOrderTotalFee()) {
				logger.info("offer is only applied for order with minimum order value ['"+offer.getMinOrderTotalFee()+"'], current value is ['"+orderValue+"']");
				return AuthConstant.ERR_ORDER_VALUE_IS_INVALID;
			}
			
			// check total budget
			Long budgetLimit = offer.getBudgetLimit();
			if(budgetLimit != null) {
				boolean isTotalBudgetValid = false;
				Long discount = calculateOfferDiscount(offer, orderValue);
				if(discount != null) {
					Long budgetCount = offer.getBudgetCount() != null ? offer.getBudgetCount() : 0;
					if(budgetCount + discount <= budgetLimit) {
						isTotalBudgetValid = true;
					} else {
						logger.info("Total budget is exceeded limit['"+budgetLimit+"'] [budgetCount + discount]="+(budgetCount + discount));
					}
				}
				if(!isTotalBudgetValid) {
					return AuthConstant.ERR_TOTAL_BUDGET_IS_EXCEEDED;
				}
			}
		} catch(Exception ex) {
			logger.error("Error isOrderValueApplicable {}", ex.getMessage());
			result = AuthConstant.ERR_UNKNOWN;
		}
		return result;
	}
	
    // B2CPD-2023: BEGIN
	public OfferEntity applyOffer(OrderType orderType, String offerCode, List<String> hubCodes, String serviceId, 
			Long paymentMethodId, Long orderValue) {
		PaymentMethod paymentMethod = this.getPaymentMethod(paymentMethodId);
		return this.applyOffer(orderType, offerCode, hubCodes, serviceId, paymentMethod.getType(), orderValue);
	}
	// B2CPD-2023: END
	
	private OfferEntity applyOffer(OrderType orderType, String offerCode, List<String> hubCodes, String serviceId,
			PaymentType paymentType, Long orderValue) {
		OfferEntity ret = new OfferEntity();
		try {
			logger.info("applyOffer: orderType: {} - offerCode: {} - hubCodes: {} - orderValue: {}", orderType, offerCode, hubCodes, orderValue);
			Offer offer = this.offerDAO.findByOfferCode(offerCode);
			
			// check offer applicable
			String errorCode = this.isOfferApplicable(offer, hubCodes, serviceId);
			ret.setErrorCode(errorCode);
			if(!AuthConstant.APPLY_OFFER_SUCCESS.equals(errorCode)) {
				return ret;
			}
			
			// B2CPD-2023: BEGIN
			Account account = null;
			boolean isPartnerApplicable = this.isPartnerApplicable(offer);
			if(!isPartnerApplicable) {
				account = this.accountService.findMe();
				if (account != null) {
					// check account applicable
					errorCode = this.isAccountApplicable(account, offer);
					ret.setErrorCode(errorCode);
					if(!AuthConstant.APPLY_OFFER_SUCCESS.equals(errorCode)) {
						return ret;
					}
				}
			}
			// B2CPD-2023: END
						
			// check order type applicable
			errorCode = this.isOrderTypeApplicable(orderType, offer);
			ret.setErrorCode(errorCode);
			if(!AuthConstant.APPLY_OFFER_SUCCESS.equals(errorCode)) {
				return ret;
			}
			
			ret = this.getOfferDiscount(offer, paymentType, orderValue);
			if (AuthConstant.APPLY_OFFER_SUCCESS.equals(ret.getErrorCode())) {
				Long offerId = offer.getId();
				Long discountValue = ret.getDiscount();
				if(!isPartnerApplicable) {
					// apply for iLogic account
					ret.setAccount(account);
					OfferAccount offerAccount = this.getOfferAccount(account.getId(), offerId);
					if (offerAccount == null) {
						offerAccount = new OfferAccount();
						offerAccount.setAccount(account);
						offerAccount.setOffer(offer);
					}
					
					offerAccount.addOfferAccountDetail(orderValue, orderType, discountValue, 
							ret.getRemainingValue(), ret.getRoundedRemainingValue(), ret.getPaymentType());
					this.offerDAO.save(offer);
					offerAccount = this.offerAccountDAO.save(offerAccount);
					List<OfferAccountDetail> offerAccountDetails = offerAccount.getOfferAccountDetails();
					Long offerTransId = null;
					try {
						offerTransId = offerAccountDetails.get(offerAccountDetails.size() - 1).getId();
						logger.info("offerTransId: {}", offerTransId);
					} catch(Exception ex) {
						logger.error("Error applyOffer: error: {}", ex.getMessage());
					}
					ret.setOfferTransId(offerTransId);
				} else {
					// apply for partner
					OfferPartner offerPartner = this.getOfferPartner(serviceId, offerId);
					if(offerPartner == null) {
						offerPartner = new OfferPartner();
						offerPartner.setOffer(offer);
						offerPartner.setServiceId(serviceId);
					}
					offerPartner.addOfferPartnerDetail(orderValue, orderType, discountValue, 
							ret.getRemainingValue(), ret.getRoundedRemainingValue(), ret.getPaymentType());
					this.offerDAO.save(offer);
					offerPartner = this.offerPartnerDAO.save(offerPartner);
					List<OfferPartnerDetail> offerPartnerDetails = offerPartner.getOfferPartnerDetails();
					Long offerTransId = null;
					try {
						offerTransId = offerPartnerDetails.get(offerPartnerDetails.size() - 1).getId();
						logger.info("offerTransId: {}", offerTransId);
					} catch(Exception ex) {
						logger.error("Error applyOffer: error: {}", ex.getMessage());
					}
					ret.setOfferTransId(offerTransId);
				}
			}
		} catch (Exception ex) {
			ret.setErrorCode(AuthConstant.ERR_UNKNOWN);
			logger.error("Error applyOffer: orderType: {} - offerValue: {} - orderValue: {} - error: {}", orderType,
					offerCode, orderValue, ex.getMessage());
		}
		return ret;
	}
	
	public boolean reverseOffer(Long id) {
		boolean result = false;
		try {
			logger.info("reverseOffer: id: {}", id);
			OfferAccountDetail offerAccountDetail = this.getOfferAccountDetailById(id);
			offerAccountDetail.setStatus(OfferDetailStatus.REVERSED);
			this.offerAccountDetailRepo.save(offerAccountDetail);
			
			OfferAccount offerAccount = offerAccountDetail.getOfferAccount();
			offerAccount.setBudgetCount(offerAccount.getBudgetCount() - offerAccountDetail.getDiscountValue());
			offerAccount.setRedemptionCount(offerAccount.getRedemptionCount() -1);
			this.offerAccountDAO.save(offerAccount);
			
			Offer offer = offerAccount.getOffer();
			offer.setBudgetCount(offer.getBudgetCount() - offerAccountDetail.getDiscountValue());
			offer.setRedemptionCount(offer.getRedemptionCount() - 1);
			this.offerDAO.save(offer);
			
			result = true;
		} catch(Exception ex) {
			logger.error("Error reverseOffer: error: {}", ex.getMessage());
		}
		return result;
	}
	
	public List<Offer> filterOffers(String offerCode, OperatorType offerType, 
			Long budgetFrom, Long budgetTo, Date fromDate, Date toDate, int page, int size) {
		logger.info("filterOffers - offerCode {} - offerType {} - budgetFrom {} - budgetTo {}"
				+ " - fromDate {} - toDate {} - page {} - size {}", 
				offerCode, offerType, budgetFrom, budgetTo, fromDate, toDate, page, size);
		
		CriteriaBuilder cb = em.getCriteriaBuilder();
		CriteriaQuery<Offer> query = cb.createQuery(Offer.class);
		Root<Offer> root = query.from(Offer.class);
		
		List<Predicate> conditions = new ArrayList<Predicate>();
 		if (!StringUtils.isEmpty(offerCode)) {
			conditions.add(cb.equal(root.get("offerCode"), offerCode.toUpperCase()));
		}
		if (offerType != null) {
			conditions.add(cb.equal(root.get("offerType"), offerType));
		}
		if (budgetFrom != null) {
			conditions.add(cb.greaterThanOrEqualTo(root.get("budgetLimit"), budgetFrom));
		}
		if (budgetTo != null) {
			conditions.add(cb.lessThanOrEqualTo(root.get("budgetLimit"), budgetTo));
		}
		if (fromDate != null) {
			conditions.add(cb.greaterThanOrEqualTo(root.<Date>get("created"), DateUtil.beginOfDay(fromDate)));
		}
		if(toDate != null) {
			conditions.add(cb.lessThanOrEqualTo(root.<Date>get("created"), DateUtil.endOfDay(toDate)));
		}
		
		query.where(cb.and(conditions.toArray(new Predicate[0]))).orderBy(cb.asc(root.get("id")));
		List<Offer> result = em.createQuery(query).setFirstResult((page) * size).setMaxResults(size)
				.getResultList();
		return result;
	}
	
	public List<OfferAccountDetailWrapper> filterOfferAccounts(String offerCode, String username, OfferDetailStatus status,
			Date fromDate, Date toDate, int page, int size) {
		logger.info("filterOfferAccounts - username {} - offerCode {} - from {} - to {} - page {} - size {}", 
				username, offerCode, fromDate, toDate, page, size);
		
		Offer offer = this.getOfferByOfferCode(offerCode.toUpperCase());
//		Long offerId = offer.getId();
		
		CriteriaBuilder cb = em.getCriteriaBuilder();
		CriteriaQuery<OfferAccountDetail> query = cb.createQuery(OfferAccountDetail.class);
		
		Root<OfferAccountDetail> root = query.from(OfferAccountDetail.class);
		
		final Join<OfferAccountDetail, OfferAccount> offerAccount = root.join("offerAccount");
		
		List<Predicate> conditions = new ArrayList<Predicate>();
		conditions.add(cb.equal(offerAccount.get("offer"), offer));
		
		if(username != null && !username.isEmpty()) {
			Account account = null;
			try {
				account = this.accountService.findAccountByUsername(username);
				conditions.add(cb.equal(offerAccount.get("account"), account));
			} catch(Exception ex) {
				return new ArrayList<OfferAccountDetailWrapper>();
			}
		}
		
		if(status != null) {
			conditions.add(cb.equal(root.get("status"), status));
		}
		
		if (fromDate != null) {
			conditions.add(cb.greaterThanOrEqualTo(root.<Date>get("applyTime"), DateUtil.beginOfDay(fromDate)));
		}
		if(toDate != null) {
			conditions.add(cb.lessThanOrEqualTo(root.<Date>get("applyTime"), DateUtil.endOfDay(toDate)));
		}
		
		query.where(cb.and(conditions.toArray(new Predicate[0]))).orderBy(cb.desc(root.get("id")));
		List<OfferAccountDetail> result = em.createQuery(query).setFirstResult((page) * size).setMaxResults(size)
				.getResultList();
		return this.toOfferAccountDetailWrapper(result);
	}
	
	private List<OfferAccountDetailWrapper> toOfferAccountDetailWrapper(List<OfferAccountDetail> result) {
		List<OfferAccountDetailWrapper> ret = new ArrayList<OfferAccountDetailWrapper>();
		for(OfferAccountDetail detail : result) {
			OfferAccountDetailWrapper wrapper = new OfferAccountDetailWrapper();
			long id = detail.getId();
			wrapper.setId(detail.getId());
			wrapper.setOrderType(detail.getOrderType());
			wrapper.setPaymentType(detail.getPaymentType());
			wrapper.setOrderValue(detail.getOrderValue());
			wrapper.setDiscountValue(detail.getDiscountValue());
			wrapper.setRemainingOrderValue(detail.getRemainingOrderValue());
			wrapper.setRoundedRemainingOrderValue(detail.getRoundedRemainingOrderValue());
			wrapper.setApplyTime(detail.getApplyTime());
			wrapper.setStatus(detail.getStatus());
			
			Account account = detail.getOfferAccount().getAccount();
			if(account != null) {
				String accountName = account.getFullName();
				wrapper.setAccountName(accountName);
				String phoneNumber = account.getPhoneNumber();
				wrapper.setPhoneNumber(phoneNumber);
			}
			
			OrderBooking orderBooking = orderBookingRepo.findByOfferTransId(id);
			if(orderBooking != null) {
				String orderCode = orderBooking.getOrderCode();
				wrapper.setOrderCode(orderCode);
				String dropOffHubCode = orderBooking.getDropOffHubCode();
				wrapper.setDropOffHubCode(dropOffHubCode);
			}
			ret.add(wrapper);
		}
		return ret;
	}
	
	public boolean isValidOffer(String offerCode) {
		Offer offer = offerDAO.findByOfferCode(offerCode);
		if(offer != null && offer.getIsActive() != null && offer.getIsActive()) {
			return true;
		}
		return false;
	}
	
//	public UserRewardWrapper convertToUserRewardWrapper(List<UserReward> userRewards) {
//		UserRewardWrapper result = new UserRewardWrapper();
//		List<UserReward> deliveryServices = new ArrayList<UserReward>();
//		List<UserReward> boxServices = new ArrayList<UserReward>();
//		result.setDeliveryServices(deliveryServices);
//		result.setBoxServices(boxServices);
//		for(UserReward userReward : userRewards) {
//			try {
//				List<OrderType> orderTypes = userReward.getOrderTypes();
//				if(orderTypes != null && !orderTypes.isEmpty()) {
//					if(orderTypes.contains(OrderType.BOX_BOOKING)) {
//						boxServices.add(userReward);
//					} else {
//						deliveryServices.add(userReward);
//					}
//				}
//			} catch(Exception ex) {
//				logger.warn("convertToUserRewardWrapper:: {}", ex.getMessage());
//			}
//		}
//		return result;
//	}
	
	public List<UserReward> filterOffersOfUser(String offerCode, List<OrderType> orderTypes) {
		Account account = this.accountService.findMe();
		String username = account.getUsername();
		logger.info("filterOffersOfUser - username {} - offerCode {} - orderTypes {}", username, offerCode, orderTypes);
		List<UserReward> rewards = new ArrayList<UserReward>();
		try {
			final String nativeQuery = 
					"select o.* from offer o" 
					+ " where " 
					+ " o.is_active = true "		
					+ " and "
					+ " o.shown_in_rewards = true "		
					+ " and "
					+ "	o.valid_to >= :currentDate" 
					+ " and "
					+ " (not exists (select oot.offer_id from offer_order_types oot where oot.offer_id=o.id) " 
					+ " or exists (select oot.offer_id from offer_order_types oot where oot.offer_id=o.id and oot.order_types in :orderTypes)"
					+ "	) " 
					+ " and " 
					+ " (not exists (select ova.offer_id from offer_valid_accounts ova where ova.offer_id=o.id) " 
					+ " or " 
					+ " exists (select ova.offer_id from offer_valid_accounts ova where ova.offer_id=o.id and ova.valid_accounts in :validAccounts)) " 
					+ " ; ";
			List<Integer> orderTypesSearch = new ArrayList<Integer>();
			if(orderTypes == null || orderTypes.isEmpty()) {
				OrderType[] values = OrderType.values();
				for(int i=0; i<values.length; i++) {
					orderTypesSearch.add(values[i].ordinal());
				}
			} else {
				for(OrderType orderType : orderTypes) {
					orderTypesSearch.add(orderType.ordinal());
				}
			}

			List<String> validAccounts = new ArrayList<String>();
			validAccounts.add(username);
			
			Query query = em.createNativeQuery(nativeQuery, Offer.class)
					.setParameter("currentDate", DateUtil.beginOfDay(new Date()))
					.setParameter("orderTypes", orderTypesSearch)
					.setParameter("validAccounts", validAccounts);
			
			@SuppressWarnings("unchecked")
			List<Offer> results = query.getResultList();
			logger.info("filterOffersOfUser - #results {}", (results != null ? results.size() : 0));
			
			for(Offer offer : results) {
				MarketingNotification marketing = marketingNotificationRepo.findByOffer(offer);
				UserReward userReward = this.convertToUserReward(marketing, offer);
				Integer remainingCount = this.getOfferUsageInfo(offer, account, userReward);
				if(remainingCount != null && remainingCount > 0) {
					rewards.add(userReward);
				}
			}
		} catch(Exception ex) {
			logger.error("filterOffersOfUser:: {}", ex.getMessage());
		}
		return rewards;
	}
	
	public UserReward getUserReward(Long offerId) {
		UserReward userReward = null;
		try {
			Offer offer = this.getOfferById(offerId);
			MarketingNotification marketing = marketingNotificationRepo.findByOffer(offer);
			if(offer != null) {
				userReward = this.convertToUserReward(marketing, offer);
			}
		} catch(Exception ex) {
			logger.error("getUserReward:: {}", ex.getMessage());
		}
		return userReward;
	}
	
	private Integer getOfferUsageInfo(Offer offer, Account account, UserReward userReward) {
		Integer totalApply = offer.getAccRedemptionLimit() != null? offer.getAccRedemptionLimit() : 0;
		Integer totalUsedCount = 0;
		
		Long accountId = account.getId();
		Long offerId = offer.getId();
		List<OfferAccount> offerAccounts = this.offerAccountDAO.findByAccountIdAndOfferId(accountId, offerId);
		if(offerAccounts != null && !offerAccounts.isEmpty()) {
			OfferAccount offerAccount = offerAccounts.get(0);
			totalUsedCount = offerAccount.getRedemptionCount();
			logger.info("filterOffersOfUser - totalApply {} - totalUsedCount - {}", totalApply, totalUsedCount);
		} else {
			logger.info("filterOffersOfUser - not found OfferAccount - accountId {} - offerId {}", accountId, offerId);
		}
		
		Integer remainingApplyCount = totalApply - totalUsedCount;
		userReward.setTotalApplyCount(offer.getAccRedemptionLimit());
		userReward.setRemainingApplyCount(remainingApplyCount);
		return remainingApplyCount;
	}
	
	private UserReward convertToUserReward(MarketingNotification marketing, Offer offer) {
		UserReward userReward = new UserReward();
		// marketing information
		if(marketing != null) {
//			userReward.setTitle(marketing.getTitle());
//			userReward.setBody(marketing.getBody());
			userReward.setUrl(marketing.getUrl());
		}
		
		// offer information
		userReward.setId(offer.getId());
		userReward.setOfferCode(offer.getOfferCode());
		userReward.setOfferType(offer.getOfferType());
		userReward.setOfferValue(offer.getOfferValue());
		userReward.setMaxOfferValue(offer.getMaxOfferValue());
		userReward.setMinOrderTotalFee(offer.getMinOrderTotalFee());
		userReward.setOrderTypes(offer.getOrderTypes());
		userReward.setValidFrom(offer.getValidFrom());
		userReward.setValidTo(offer.getValidTo());
		
		userReward.setTitle(offer.getTitle());
		userReward.setBody(offer.getBody());
		return userReward;
	}
	
	public boolean addValidAccounts(Long marketingId, String username) {
		boolean result = true;
		try {
			logger.info("autoReward:: addValidAccounts:: marketingId {} - username {}", marketingId, username);
			MarketingNotification marketingNotification = this.marketingNotificationRepo.findOne(marketingId);
			if(marketingNotification != null) {
				Offer offer = marketingNotification.getOffer();
				offer.setAccountApplyType(OfferAccountApplyType.GROUP_OF_ACCOUNTS);
				List<String> validAccounts = offer.getValidAccounts();
				if(validAccounts == null) {
					validAccounts = new ArrayList<String>();
					offer.setValidAccounts(validAccounts);
				}
				if(!validAccounts.contains(username)) {
					logger.info("autoReward:: addValidAccounts:: username {} - valid account size - {}", 
							username, validAccounts.size());
					validAccounts.add(username);
					this.offerDAO.save(offer);
				} else {
					logger.info("autoReward:: addValidAccounts:: username {} is existed - valid accounts {}", 
							username, this.gs.toJson(validAccounts));
				}
				result = true;
			} else {
				logger.warn("autoReward:: addValidAccounts:: marketing not found - marketing {}", marketingId);
				result = false;
			}
		} catch(Exception ex) {
			result = false;
			logger.error("autoReward:: addValidAccounts:: error {}", ex.getMessage());
		}
		return result;
	}
	
//	public List<Offer> filterOffersOfUser(String offerCode, OrderType orderType, int page, int size) {
//		logger.info("filterOffersOfUser - offerCode {} - orderType {}", offerCode, orderType);
//		List<Offer> result = null;
//		try {
//			
//			CriteriaBuilder cb = em.getCriteriaBuilder();
//			CriteriaQuery<Offer> query = cb.createQuery(Offer.class);
//			Root<Offer> root = query.from(Offer.class);
//			
//			List<Predicate> orConditions = new ArrayList<Predicate>();
//			
//			List<Predicate> andConditions = new ArrayList<Predicate>();
//			if (!StringUtils.isEmpty(offerCode)) {
//				offerCode = offerCode.toUpperCase();
//				andConditions.add(cb.equal(root.get("offerCode"), offerCode));
//			}
//			if (orderType != null) {
//				andConditions.add(root.join("orderTypes", JoinType.LEFT).isNull());
//				andConditions.add(root.join("orderTypes", JoinType.LEFT).in(orderType));
//			}
//			
//			String accountId = SecurityUtil.getCurrentUserName();
//			orConditions.add(root.join("validAccounts", JoinType.LEFT).isNull());
//			orConditions.add(root.join("validAccounts", JoinType.LEFT).in(accountId));
//			
//			Date now = new Date();
//			andConditions.add(cb.greaterThanOrEqualTo(root.get("validTo"), DateUtil.beginOfDay(now)));
//			
//			query.where(cb.and(cb.or(orConditions.toArray(new Predicate[0])), cb.and(andConditions.toArray(new Predicate[0])))).orderBy(cb.asc(root.get("id")));
//			result = em.createQuery(query).setFirstResult((page) * size).setMaxResults(size)
//					.getResultList();
//		} catch(Exception ex) {
//			logger.error("filterOffersOfUser:: {}", ex.getMessage());
//		}
//		return result;
//	}
	
	public List<UserReward> filterOffersOfService(String serviceId, List<OrderType> orderTypes) {
		logger.info("filterOffersOfUser - serviceId {} - orderTypes {}", serviceId, orderTypes);
		List<UserReward> rewards = new ArrayList<UserReward>();
		try {
			final String nativeQuery = 
					"select o.* from offer o" 
					+ " where " 
					+ " o.is_active = true "		
					+ " and "
					+ " o.shown_in_rewards = true "		
					+ " and "
					+ "	o.valid_to >= :currentDate" 
					+ " and "
					+ " (not exists (select oot.offer_id from offer_order_types oot where oot.offer_id=o.id) " 
					+ " or exists (select oot.offer_id from offer_order_types oot where oot.offer_id=o.id and oot.order_types in :orderTypes)"
					+ "	) " 
					+ " and " 
					+ " ( " 
					+ " exists (select ovp.offer_id from offer_valid_partners ovp where ovp.offer_id=o.id and ovp.valid_partners in :validPartners)) " 
					+ " ; ";
			List<Integer> orderTypesSearch = new ArrayList<Integer>();
			if(orderTypes == null || orderTypes.isEmpty()) {
				OrderType[] values = OrderType.values();
				for(int i=0; i<values.length; i++) {
					orderTypesSearch.add(values[i].ordinal());
				}
			} else {
				for(OrderType orderType : orderTypes) {
					orderTypesSearch.add(orderType.ordinal());
				}
			}

			List<String> validPartners = new ArrayList<String>();
			validPartners.add(serviceId);
			
			logger.info("filterOffersOfUser - nativeQuery {} - orderTypesSearch {} - validPartners {}", 
					nativeQuery, this.gs.toJson(orderTypesSearch), this.gs.toJson(validPartners));
			
			Query query = em.createNativeQuery(nativeQuery, Offer.class)
					.setParameter("currentDate", DateUtil.beginOfDay(new Date()))
					.setParameter("orderTypes", orderTypesSearch)
					.setParameter("validPartners", validPartners);
			
			@SuppressWarnings("unchecked")
			List<Offer> results = query.getResultList();
			logger.info("filterOffersOfService - #results {}", (results != null ? results.size() : 0));
			
			for(Offer offer : results) {
				MarketingNotification marketing = marketingNotificationRepo.findByOffer(offer);
				UserReward userReward = this.convertToUserReward(marketing, offer);
//				Integer remainingCount = this.getOfferUsageInfo(offer, account, userReward);
//				if(remainingCount != null && remainingCount > 0) {
//					rewards.add(userReward);
//				}
				rewards.add(userReward);
			}
		} catch(Exception ex) {
			logger.error("filterOffersOfService:: {}", ex.getMessage());
		}
		return rewards;
	}
}