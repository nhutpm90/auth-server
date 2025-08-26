package com.ilogic.microservices.auth.api;

import java.util.Date;
import java.util.List;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

import com.ilogic.microservices.ResponseWrapper;
import com.ilogic.microservices.auth.model.OperatorType;
import com.ilogic.microservices.auth.model.marketing.MarketingNotification;
import com.ilogic.microservices.auth.model.offer.Offer;
import com.ilogic.microservices.auth.model.offer.OfferAccountDetailWrapper;
import com.ilogic.microservices.auth.model.offer.OfferDetailStatus;
import com.ilogic.microservices.auth.model.offer.OfferWrapper;
import com.ilogic.microservices.auth.model.offer.UserReward;
import com.ilogic.microservices.auth.model.payment.PaymentType;
import com.ilogic.microservices.auth.model.wrapper.BoxPricingWrapper;
import com.ilogic.microservices.auth.model.wrapper.PricingWrapper;
import com.ilogic.microservices.auth.repo.marketing.MarketingNotificationRepo;
import com.ilogic.microservices.auth.repo.offer.OfferAccountDetailRepo;
import com.ilogic.microservices.auth.repo.offer.OfferAccountRepo;
import com.ilogic.microservices.auth.repo.offer.OfferRepo;
import com.ilogic.microservices.auth.service.offer.OfferService;
import com.ilogic.microservices.auth.util.AuthConstant;
import com.ilogic.microservices.model.order.OrderType;

@RestController
public class OfferApi {

	private static Logger logger = LoggerFactory.getLogger(OfferApi.class);
	
	@Autowired
	private OfferService offerService;
	
	@PreAuthorize("isFullyAuthenticated()")
	@PostMapping("/offers/calculate-discount")
	public @ResponseBody ResponseWrapper calculateDiscount(@RequestParam String offerCode,
			@RequestParam(required = false) PaymentType paymentType,
			@RequestParam(required = false) List<String> hubCodes,
			@RequestBody Map<OrderType, List<PricingWrapper>> pricingList) {
		ResponseWrapper resp = new ResponseWrapper(true);
		//Check Offer is valid
		boolean isValid = offerService.isValidOffer(offerCode);
		if(!isValid) {
			resp.setSuccess(isValid);
			resp.setError(AuthConstant.ERR_OFFER_TYPE_EXPIRED_OR_NOT_APPLICABLE);
			return resp;
		}
		OfferWrapper offerWrapper = this.offerService.getFoSoOfferDiscount(offerCode, hubCodes, paymentType, pricingList);
		boolean result = AuthConstant.APPLY_OFFER_SUCCESS.equals(offerWrapper.getErrorCode());
		resp.setSuccess(result);
		if(result) {
			resp.setData(pricingList);
		} else {
			resp.setData(offerWrapper);
		}
		return resp;
	}
	
	@PreAuthorize("isFullyAuthenticated()")
	@PostMapping("/offers/box-booking/calculate-discount")
	public @ResponseBody ResponseWrapper calculateDiscount(@RequestParam String offerCode,
			@RequestParam(required = false) PaymentType paymentType,
			@RequestParam(required = false) String hubCode,
			@RequestBody List<BoxPricingWrapper> pricingList) {
		ResponseWrapper resp = new ResponseWrapper(true);
		//Check Offer is valid
		boolean isValid = offerService.isValidOffer(offerCode);
		if(!isValid) {
			resp.setSuccess(isValid);
			resp.setError(AuthConstant.ERR_OFFER_TYPE_EXPIRED_OR_NOT_APPLICABLE);
			return resp;
		}
		OfferWrapper offerWrapper = this.offerService.getBoxBookingOfferDiscount(offerCode, hubCode, null, paymentType, pricingList);
		boolean result = AuthConstant.APPLY_OFFER_SUCCESS.equals(offerWrapper.getErrorCode());
		resp.setSuccess(result);
		if(result) {
			resp.setData(pricingList);
		} else {
			resp.setData(offerWrapper);
		}
		return resp;
	}
	
	@PreAuthorize("isFullyAuthenticated()")
	@GetMapping("/offers/{offerCode}")
	public @ResponseBody ResponseWrapper getOffer(@PathVariable String offerCode) {
		ResponseWrapper resp = new ResponseWrapper(true);
		resp.setData(this.offerService.getOfferByOfferCode(offerCode));
		return resp;
	}
	
	@PreAuthorize("isFullyAuthenticated()")
	@GetMapping("/offers/filter")
	public @ResponseBody ResponseWrapper filterOffers(
			@RequestParam(required = false) String offerCode,
			@RequestParam(required = false) OperatorType offerType,
			@RequestParam(required = false) Long budgetFrom,
			@RequestParam(required = false) Long budgetTo,
			@RequestParam(required = false) @DateTimeFormat(pattern = "dd-MM-yyyy") Date from,
			@RequestParam(required = false) @DateTimeFormat(pattern = "dd-MM-yyyy") Date to,
			@RequestParam(defaultValue = "0") int page, 
			@RequestParam(defaultValue = "50") int size) {
		ResponseWrapper resp = new ResponseWrapper(true);
		List<Offer> offers = this.offerService.filterOffers(offerCode, offerType, budgetFrom, budgetTo,
				from, to, page, size);
		resp.setData(offers);
		return resp;
	}
	
	@PreAuthorize("isFullyAuthenticated()")
	@GetMapping("/offer-accounts/{offerCode}/filter")
	public @ResponseBody ResponseWrapper filterOfferAccounts(@PathVariable String offerCode,
			@RequestParam(required = false) String username,
			@RequestParam(required = false) OfferDetailStatus status,
			@RequestParam(required = false) @DateTimeFormat(pattern = "dd-MM-yyyy") Date from,
			@RequestParam(required = false) @DateTimeFormat(pattern = "dd-MM-yyyy") Date to,
			@RequestParam(defaultValue = "0") int page, 
			@RequestParam(defaultValue = "50") int size) {
		ResponseWrapper resp = new ResponseWrapper(true);
		List<OfferAccountDetailWrapper> offers = this.offerService.filterOfferAccounts(offerCode, username, status, from, to, page, size);
		resp.setData(offers);
		return resp;
	}
	
//	@PreAuthorize("hasRole('ADMIN') or hasRole('LOG_MANAGER') or hasRole('OPERATION_MANAGER') or hasRole('OPERATION_STAFF') or hasRole('CS_MANAGER') or hasRole('CS_STAFF')")
	@PostMapping("/offers")
	public @ResponseBody ResponseWrapper addOrUpdateOffer(@RequestBody Offer offer) {
		return this.offerService.addOrUpdateOffer(offer);
	}
	
	@PreAuthorize("isFullyAuthenticated()")
	@GetMapping("/offers/user/{id}")
	public @ResponseBody ResponseWrapper getOfferOfUser(@PathVariable Long id) {
		logger.info("filterOffersOfUser - id {}", id);
		ResponseWrapper resp = new ResponseWrapper(true);
		UserReward userReward = this.offerService.getUserReward(id);
		resp.setData(userReward);
		return resp;
	}
	
	@PreAuthorize("isFullyAuthenticated()")
	@GetMapping("/offers/user/filter")
	public @ResponseBody ResponseWrapper filterOffersOfUser(
			@RequestParam(required = false) String offerCode,
			@RequestParam(required = false) List<OrderType> orderTypes) {
		ResponseWrapper resp = new ResponseWrapper(true);
		resp.setData(this.offerService.filterOffersOfUser(offerCode, orderTypes));
		return resp;
	}
	
	
	// debug begin
	@Autowired
	private OfferRepo offerDAO;
	
	@Autowired
	private OfferAccountRepo offerAccountRepo;
	
	@Autowired
	private OfferAccountDetailRepo offerAccountDetailRepo;
	
	@PostMapping("/offers/remove-all")
	public @ResponseBody void removeAllOffer() {
		logger.info("removeAllOffer");
		this.offerAccountDetailRepo.deleteAll();
		this.offerAccountRepo.deleteAll();
		this.offerDAO.deleteAll();
	}
	
	@Autowired
	private MarketingNotificationRepo marketingNotificationRepo;
	
	@PostMapping("/marketings/remove-all")
	public @ResponseBody void removeAllMarketing() {
		logger.info("removeAllMarketing");
		this.marketingNotificationRepo.deleteAll();
	}
	
	@PostMapping("/offers/all")
	public @ResponseBody List<Offer> getAllOffer() {
		logger.info("getAllOffer");
		return this.offerDAO.findAll();
	}
	
	@PostMapping("/marketings/all")
	public @ResponseBody List<MarketingNotification> getAllMarketing() {
		logger.info("getAllMarketing");
		return this.marketingNotificationRepo.findAll();
	}
	// debug end
	
//	@PreAuthorize("isFullyAuthenticated()")
//	@PostMapping("/offers/apply")
//	public @ResponseBody ResponseWrapper applyOffer(
//			@RequestParam(required = false) OrderType orderType,
//			@RequestParam String offerCode,
//			@RequestParam(required = false) PaymentType paymentType,
//			@RequestParam Long orderValue) {
//		ResponseWrapper resp = new ResponseWrapper(true);
//		//Check Offer is valid
//		boolean isValid = offerService.isValidOffer(offerCode);
//		if(!isValid) {
//			resp.setSuccess(isValid);
//			resp.setError(AuthConstant.ERR_OFFER_TYPE_EXPIRED_OR_NOT_APPLICABLE);
//			return resp;
//		}
//		OfferEntity offerEntity = this.offerService.applyOffer(orderType, offerCode, paymentType, orderValue);
//		boolean result = AuthConstant.APPLY_OFFER_SUCCESS.equals(offerEntity.getErrorCode());
//		resp.setSuccess(result);
//		resp.setData(offerEntity);
//		return resp;
//	}
}