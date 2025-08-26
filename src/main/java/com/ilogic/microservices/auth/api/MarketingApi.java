package com.ilogic.microservices.auth.api;

import java.util.Date;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

import com.ilogic.microservices.ResponseWrapper;
import com.ilogic.microservices.auth.model.marketing.MarketingNotification;
import com.ilogic.microservices.auth.model.offer.Offer;
import com.ilogic.microservices.auth.service.offer.MarketingService;
import com.ilogic.microservices.auth.service.offer.OfferService;
import com.ilogic.microservices.auth.util.AuthConstant;
import com.ilogic.microservices.model.marketing.MarketingNotificationType;

@RestController
@RequestMapping("/marketing")
public class MarketingApi {

	@Autowired
	private MarketingService marketingService;
	
	@Autowired
	private OfferService offerService;
	
	@PostMapping("/")
	public @ResponseBody ResponseWrapper addMarketing(@RequestBody MarketingNotification marketing) {
		MarketingNotification ret = this.marketingService.addOrUpdateMarketing(marketing);
		ResponseWrapper resp = new ResponseWrapper(ret != null);
		resp.setData(ret);
		return resp;
	}
	
	@PreAuthorize("hasRole('ADMIN') or hasRole('LOG_MANAGER') or hasRole('OPERATION_MANAGER') or hasRole('OPERATION_STAFF') or hasRole('CS_MANAGER') or hasRole('CS_STAFF')")
	@PostMapping(value = "/create-new", produces = "application/json")
	public @ResponseBody ResponseWrapper createMarketingNew(@RequestBody MarketingNotification marketingNotification) {
		ResponseWrapper resp = new ResponseWrapper(true);
		MarketingNotification ret = this.marketingService.addOrUpdateMarketing(marketingNotification);
		if(ret != null) {
			resp.setData(ret);
		} else {
			resp.setSuccess(false);
		}
		return resp;
	}
	
	@PreAuthorize("hasRole('ADMIN') or hasRole('LOG_MANAGER') or hasRole('OPERATION_MANAGER') or hasRole('OPERATION_STAFF') or hasRole('CS_MANAGER') or hasRole('CS_STAFF')")
	@PostMapping(value = "/create", produces = "application/json")
	public @ResponseBody ResponseWrapper createMarketing(@RequestBody List<MarketingNotification> marketings) {
		ResponseWrapper resp = new ResponseWrapper(true);
		List<MarketingNotification> list = marketingService.createMarketings(marketings);
		if(list != null) {
			resp.setData(list);
		} else {
			resp.setSuccess(false);
		}
		return resp;
	}
	
	@PreAuthorize("hasRole('ADMIN') or hasRole('LOG_MANAGER') or hasRole('OPERATION_MANAGER') or hasRole('OPERATION_STAFF') or hasRole('CS_MANAGER') or hasRole('CS_STAFF')")
	@PostMapping(value = "/activate", produces = "application/json")
	public @ResponseBody ResponseWrapper activateOffer(@RequestParam(value = "marketingId") Long marketingId, @RequestParam(value = "isActive", required = false) Boolean isActive) {
		ResponseWrapper resp = new ResponseWrapper(true);
		MarketingNotification marketingActive = marketingService.setActiveMarketing(marketingId, isActive);
		if(marketingActive != null) {
			resp.setData(marketingActive.getMarketingCode());
		} else {
			resp.setSuccess(false);
			resp.setError(AuthConstant.ERR_MARKETING_NOT_APPLICABLE);
		}
		return resp;
	}
	
//	@PreAuthorize("hasRole('ADMIN') or hasRole('LOG_MANAGER') or hasRole('OPERATION_MANAGER') or hasRole('OPERATION_STAFF') or hasRole('CS_MANAGER') or hasRole('CS_STAFF')")
	@PostMapping(value = "/notification", produces = "application/json")
	public @ResponseBody ResponseWrapper sendNotificationMarketing(
			@RequestParam(value = "marketingId") Long marketingId,
			@RequestParam(required = false) boolean sendAll,
			@RequestParam(required = false) List<String> accounts) {
		boolean result = marketingService.sendMarketingNotification(marketingId, sendAll, accounts);
		return new ResponseWrapper(result);
	}
	
	@PreAuthorize("isFullyAuthenticated()")
	@GetMapping(value = "/promotion/url")
	public @ResponseBody ResponseWrapper get(@RequestParam(value = "offerCode") String offerCode) {
		ResponseWrapper resp = new ResponseWrapper(true);
		Offer offer = offerService.getOfferByOfferCode(offerCode);
		if(offer != null) {
			MarketingNotification marketingOffer = marketingService.findByOffer(offer);
			if(marketingOffer != null) {
				resp.setData(marketingOffer.getUrl());
			} else {
				resp.setSuccess(false);
				resp.setError(AuthConstant.ERR_MARKETING_NOT_APPLICABLE);
			}
		} else {
			resp.setSuccess(false);
			resp.setError(AuthConstant.ERR_MARKETING_NOT_APPLICABLE);
		}
		return resp;
	}
	
	@PreAuthorize("isFullyAuthenticated()")
	@GetMapping(value = "/marketing/url")
	public @ResponseBody ResponseWrapper get(@RequestParam(value = "marketingId") Long marketingId) {
		ResponseWrapper resp = new ResponseWrapper(true);
		MarketingNotification marketing = marketingService.findByMarketingId(marketingId);
		if(marketing != null) {
			resp.setData(marketing.getUrl());
		} else {
			resp.setSuccess(false);
			resp.setError(AuthConstant.ERR_MARKETING_NOT_APPLICABLE);
		}
		return resp;
	}
	
	@GetMapping(value = "/filter", produces = "application/json")
	public @ResponseBody ResponseWrapper filterMarketing(
			@RequestParam(required = false, defaultValue = "") String text,
			@RequestParam(required = false) @DateTimeFormat(pattern = "dd-MM-yyyy") Date from,
			@RequestParam(required = false) @DateTimeFormat(pattern = "dd-MM-yyyy") Date to,
			@RequestParam(defaultValue = "0") int page, 
			@RequestParam(defaultValue = "50") int size,
			@RequestParam(required = false) MarketingNotificationType type) {
		ResponseWrapper resp = new ResponseWrapper(true);
		List<MarketingNotification> lst = this.marketingService.filterMarketing(
				text, from, to,	page, size, type);
		resp.setData(lst);
		return resp;
	}
	
	@GetMapping(value = "/filter/user", produces = "application/json")
	public @ResponseBody ResponseWrapper filterMarketingUser(@RequestParam(required = false) Long marketingId) {
		ResponseWrapper resp = new ResponseWrapper(true);
		resp.setData(this.marketingService.filterMarketingUserNative(marketingId));
		return resp;
	}
	
	@GetMapping(value = "/{marketingId}", produces = "application/json")
	public @ResponseBody ResponseWrapper getMarketing(@PathVariable(value="marketingId") Long marketingId) {
		ResponseWrapper resp = new ResponseWrapper(true);
		MarketingNotification marketing = this.marketingService.findByMarketingId(marketingId);
		if(marketing != null) {
			resp.setData(marketing);
		} else {
			resp.setSuccess(false);
			resp.setError(AuthConstant.ERR_MARKETING_NOT_APPLICABLE);
		}
		return resp;
	}
}
