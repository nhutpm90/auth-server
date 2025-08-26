package com.ilogic.microservices.auth.api;

import java.util.Date;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

import com.ilogic.microservices.ResponseWrapper;
import com.ilogic.microservices.auth.model.OfferCampaignStatus;
import com.ilogic.microservices.auth.model.OperatorType;
import com.ilogic.microservices.auth.model.offer.OfferCampaign;
import com.ilogic.microservices.auth.service.offer.OfferCampaignService;
import com.ilogic.microservices.auth.util.AuthConstant;

@RestController
@PreAuthorize("hasRole('ADMIN') or hasRole('LOG_MANAGER') or hasRole('OPERATION_MANAGER') or hasRole('OPERATION_STAFF') or hasRole('CS_MANAGER') or hasRole('CS_STAFF') or hasRole('MARKETING')")
@RequestMapping("/operation/campaign")
public class OperationOfferApi {
	
	@Autowired
	private OfferCampaignService campaignService;
	
	@PostMapping("/create")
	public @ResponseBody ResponseWrapper createOfferCampaign(
			@RequestParam(defaultValue= "DRAFT") OfferCampaignStatus status,
			@RequestParam String name, 
			@RequestParam(required = false, defaultValue= "") String des, 
			@RequestParam(required = false) Long totalBudget, 
			@RequestParam(required = false) @DateTimeFormat(pattern = "dd-MM-yyyy") Date startDate, 
			@RequestParam(required = false) @DateTimeFormat(pattern = "dd-MM-yyyy") Date endDate) {
		ResponseWrapper resp = new ResponseWrapper(true);
		OfferCampaign camp = this.campaignService.createOfferCampaign(status, name, des, totalBudget,
				startDate, endDate);
		resp.setData(camp);		
		return resp;
	}
	
	@PostMapping("/{campaignId}")
	public @ResponseBody ResponseWrapper offerCampaign(
			@PathVariable Long campaignId,
			@RequestParam(defaultValue= "DRAFT") OfferCampaignStatus status,
			@RequestParam String name, 
			@RequestParam(required = false, defaultValue= "") String des, 
			@RequestParam(required = false) Long totalBudget, 
			@RequestParam(required = false) @DateTimeFormat(pattern = "dd-MM-yyyy") Date startDate, 
			@RequestParam(required = false) @DateTimeFormat(pattern = "dd-MM-yyyy") Date endDate) {
		ResponseWrapper resp = new ResponseWrapper(true);
		OfferCampaign camp = this.campaignService.updateOfferCampaign(
				campaignId, name, des, 
				totalBudget, startDate, endDate);
		if (camp == null) {
			resp.setError(AuthConstant.ERR_CAMPAIGN_NOTFOUND);
		} else {
			resp.setData(camp);
		}
		return resp;
	}
	
	@GetMapping("/{campaignId}")
	public @ResponseBody ResponseWrapper getOfferCampaign(
			@PathVariable Long campaignId) {
		ResponseWrapper resp = new ResponseWrapper(true);
		OfferCampaign camp = this.campaignService.getOfferCampaign(campaignId);
		if (camp == null) {
			resp.setError(AuthConstant.ERR_CAMPAIGN_NOTFOUND);
		} else {
			resp.setData(camp);
		}
		return resp;
	}
	
	@GetMapping("/filter")
	public @ResponseBody ResponseWrapper filterCampaign(
			@RequestParam(defaultValue = "") String text,
			@RequestParam @DateTimeFormat(pattern = "dd-MM-yyyy") Date from,
			@RequestParam @DateTimeFormat(pattern = "dd-MM-yyyy") Date to,
			@RequestParam(defaultValue = "0") int page, 
			@RequestParam(defaultValue = "50") int size) {
		ResponseWrapper resp = new ResponseWrapper(true);
		List<OfferCampaign> lst = this.campaignService.filterCampaign(
				text, from, to,	page, size);
		resp.setData(lst);
		return resp;
	}
	
	@PostMapping("/offer/add")
	public @ResponseBody ResponseWrapper addOffer(
			@RequestParam Long campaignId,
			@RequestParam(required = false) Long offerId,
			@RequestParam String offerCode, 
			@RequestParam(defaultValue= "FIXED_AMOUNT") OperatorType offerType, 
			@RequestParam Long offerValue, 
			@RequestParam(required = false) Long maxOfferValue,
			@RequestParam(required = false) Long minOrderTotalFee,
			@RequestParam(required = false) Long redemptionLimit,
			@RequestParam(required = false) @DateTimeFormat(pattern = "dd-MM-yyyy") Date validFrom, 
			@RequestParam(required = false) @DateTimeFormat(pattern = "dd-MM-yyyy") Date validTo,
			@RequestParam(required = false) List<String> validAccounts) {
		ResponseWrapper resp = new ResponseWrapper(true);
		OfferCampaign camp = this.campaignService.saveOffer(campaignId, offerId,
           offerCode, offerType, offerValue,
           maxOfferValue, minOrderTotalFee, redemptionLimit,
           validFrom, validTo);
		if (camp == null) {
			resp.setError(AuthConstant.ERR_CAMPAIGN_NOTFOUND);
		} else {
			resp.setData(camp);
		}
		return resp;
	}
	
	@PostMapping("/offer/remove")
	public @ResponseBody ResponseWrapper removeOffer(
			@RequestParam Long campaignId,
			@RequestParam Long offerId) {
		ResponseWrapper resp = new ResponseWrapper(true);
		OfferCampaign camp = this.campaignService.removeOffer(campaignId, offerId);
		if (camp == null) {
			resp.setError(AuthConstant.ERR_CAMPAIGN_NOTFOUND);
		} else {
			resp.setData(camp);
		}
		return resp;
	}
	
	@GetMapping("/offers")
	public @ResponseBody ResponseWrapper pagingOffers(
			@RequestParam @DateTimeFormat(pattern = "dd-MM-yyyy") Date validFromDate,
			@RequestParam @DateTimeFormat(pattern = "dd-MM-yyyy") Date validToDate,
			@RequestParam(defaultValue = "0") int page, 
			@RequestParam(defaultValue = "50") int size) {
		ResponseWrapper resp = new ResponseWrapper(true);
		
		
		return resp;
	}
}
