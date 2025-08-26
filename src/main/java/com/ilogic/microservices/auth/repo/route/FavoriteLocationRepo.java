package com.ilogic.microservices.auth.repo.route;

import java.util.List;

import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

import com.ilogic.microservices.auth.model.route.FavoriteLocation;

public interface FavoriteLocationRepo extends Repository<FavoriteLocation, Long> {
	FavoriteLocation save(FavoriteLocation favoriteLocation);
	
    @Query("SELECT f FROM FavoriteLocation f WHERE f.accountId = :accountId AND f.locationId = :locationId")
    List<FavoriteLocation> findByAccountAndLocation(@Param("accountId") Long accountId, 
    		@Param("locationId") Long locationId);  
       
	@Modifying
    @Transactional
    @Query("DELETE FROM FavoriteLocation f WHERE f.accountId = :accountId AND f.locationId = :locationId")
    int removeFavoriteLocation(@Param("accountId") Long accountId, 
    		@Param("locationId") Long locationId);
}
