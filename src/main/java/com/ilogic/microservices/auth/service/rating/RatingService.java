package com.ilogic.microservices.auth.service.rating;

import java.text.DecimalFormat;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.ilogic.microservices.auth.model.Account;
import com.ilogic.microservices.auth.model.rating.Rating;
import com.ilogic.microservices.auth.repo.rating.RatingRepo;
import com.ilogic.microservices.auth.service.AccountService;
import com.ilogic.microservices.auth.util.AuthConstant;
import com.ilogic.microservices.auth.util.SecurityUtil;

@Service
public class RatingService {
	private static Logger logger = LoggerFactory.getLogger(RatingService.class);
	
	@Autowired
	private RatingRepo ratingRepo;
	
	@Autowired
	private AccountService accountService;
	
	private DecimalFormat df = new DecimalFormat("0.00");	

	public String getAverageRating(){
		String username = SecurityUtil.getCurrentUserName();
		// Avergae rating for this username (reviewee)
		Double avgPoint = ratingRepo.averageRating(username);
		if (avgPoint == null) {
			avgPoint = new Double(5);
		}			
		return df.format(avgPoint);
	}
	
	public String ratingOrder(String orderCode, String reviewer, 
			Integer ratingPoint){
		List<Rating> ratingList = ratingRepo.findByOrderCodeAndReviewer(orderCode, reviewer);
		if ((ratingList != null) && (ratingList.size() > 0)) {
			return AuthConstant.ERR_ORDER_RATED;
		}
		Rating rating = new Rating();
		rating.setOrderCode(orderCode);
		rating.setReviewer(reviewer);
		rating.setReviewee("");
		rating.setRatingPoint(ratingPoint);
		rating = ratingRepo.save(rating);
		return null;
	}
	public String submitRating(String orderCode, String reviewee, 
			Integer ratingPoint, String ratingComment) {
		String reviewer = SecurityUtil.getCurrentUserName();
		List<Rating> ratingList = ratingRepo.findByOrderCodeAndReviewerAndReviewee(
				orderCode, reviewer, reviewee);
		if ((ratingList != null) && (ratingList.size() > 0)) {
			return AuthConstant.ERR_ORDER_RATED;
		}
		Rating rating = new Rating();
		rating.setOrderCode(orderCode);
		rating.setReviewer(reviewer);
		rating.setReviewee(reviewee);
		rating.setRatingPoint(ratingPoint);
		rating.setRatingComment(ratingComment);
		rating = ratingRepo.save(rating);
		
		// Update rating score of reviewee		
		Account acct = this.updateRatingScore(reviewee, ratingPoint);		
		return null;
	}
	
	private Map<String, Object> wrapReview(Account acct, Rating rating){
		Map<String, Object> ret = new HashMap<String, Object>();
		if (acct != null) {
			ret.put(AuthConstant.ACCOUNT, acct);
		}
		if (rating != null) {
			ret.put(AuthConstant.REVIEW, rating);
		}
		
		return ret;
	}
	
	private Account updateRatingScore(String reviewee, Integer ratingPoint) {
		Account revieweeAcct = accountService.findAccountByUsername(reviewee);
		if (revieweeAcct == null) {
			return null;
		}
		Long count = revieweeAcct.getRatingCount();
		Double lastScore = revieweeAcct.getRatingPoint();
		Double ratingScore = ((lastScore * count) + ratingPoint)/(count + 1);
		logger.info("Account {} - Rating score {} - last score {} & rating {}",
				reviewee, ratingScore, lastScore, ratingPoint);
		
		revieweeAcct.setRatingCount(count + 1);
		revieweeAcct.setRatingPoint(ratingScore);
		return accountService.save(revieweeAcct);		
	}
}
