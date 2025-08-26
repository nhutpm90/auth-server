package com.ilogic.microservices.auth.api;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

import com.ilogic.microservices.ResponseWrapper;
import com.ilogic.microservices.auth.service.rating.RatingService;

@RestController
@RequestMapping("/rating")
public class RatingApi {
	
	@Autowired
	private RatingService ratingService;
	
	/**
	 * Get average rating of an account (as reviewee)
	 * @return avgRating 2 digit precision
	 */
	@PreAuthorize("isFullyAuthenticated()")
	@GetMapping("/average")
	public @ResponseBody ResponseWrapper getAverageRating(){
		ResponseWrapper resp = new ResponseWrapper(true);		
		String avgRating = this.ratingService.getAverageRating();
		resp.setData(avgRating);
		return resp;
	}
	/**
	 * Submit rating
	 * @param orderCode
	 * @param reviewee
	 * @param ratingPoint
	 * @param ratingComment
	 * @return
	 */
	@PreAuthorize("isFullyAuthenticated()")
	@PostMapping
	public @ResponseBody ResponseWrapper submitRating(
			@RequestParam String orderCode,
			@RequestParam String reviewee,
			@RequestParam(defaultValue = "3") Integer ratingPoint,
			@RequestParam String ratingComment){
		ResponseWrapper resp = new ResponseWrapper(true);		
		String err = this.ratingService.submitRating(
				orderCode, reviewee, ratingPoint, ratingComment);
		if (!StringUtils.isEmpty(err)) {
			resp.setError(err);
		}
		return resp;
	}
	
	/**
	 * Submit rating
	 * @param orderCode
	 * @param reviewee
	 * @param ratingPoint
	 * @param ratingComment
	 * @return
	 */
	@PostMapping("/order")
	public @ResponseBody ResponseWrapper ratingOrder(
			@RequestParam String orderCode,
			@RequestParam String reviewer,
			@RequestParam(defaultValue = "3") Integer ratingPoint){
		ResponseWrapper resp = new ResponseWrapper(true);		
		String err = this.ratingService.ratingOrder(orderCode, reviewer, ratingPoint);
		if (!StringUtils.isEmpty(err)) {
			resp.setError(err);
		}
		return resp;
	}
}
