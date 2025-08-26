package com.ilogic.microservices.auth.repo.rating;

import java.util.List;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;
import org.springframework.data.repository.query.Param;

import com.ilogic.microservices.auth.model.rating.Rating;

public interface RatingRepo extends Repository<Rating, Long> {
    Rating findOne(Long id);
    Rating save(Rating rating);
    
    @Query("SELECT r FROM Rating r WHERE r.reviewer = :reviewer")
    List<Rating> findByReviewer(@Param("reviewer") String reviewer);  
    @Query("SELECT r FROM Rating r WHERE r.reviewee = :reviewee")
    List<Rating> findByReviewee(@Param("reviewee") String reviewee);
    
    @Query("SELECT r FROM Rating r WHERE r.orderCode = :orderCode AND r.reviewer = :reviewer")
    List<Rating> findByOrderCodeAndReviewer(
    		@Param("orderCode") String orderCode,
    		@Param("reviewer") String reviewer);    
    @Query("SELECT r FROM Rating r WHERE r.orderCode = :orderCode AND r.reviewer = :reviewer AND r.reviewee = :reviewee")
    List<Rating> findByOrderCodeAndReviewerAndReviewee(
    		@Param("orderCode") String orderCode,
    		@Param("reviewer") String reviewer,
    		@Param("reviewee") String reviewee);
    
    @Query("SELECT AVG(r.ratingPoint)FROM Rating r WHERE r.reviewee = :reviewee")
    Double averageRating(@Param("reviewee") String reviewee);
}
