package com.ilogic.microservices.auth.repo.route;

import java.util.List;

import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;
import org.springframework.data.repository.query.Param;

import com.ilogic.microservices.auth.model.route.Location;

public interface LocationRepo extends Repository<Location, Long> {
	Location findOne(Long id);
	Location save(Location location);
	
    @Query("SELECT t FROM Location t WHERE t.lat = :lat AND t.lng = :lng")
    List<Location> findByLatLng(@Param("lat") Double lat, 
    		@Param("lng") Double lng);  
	
    @Query("SELECT t FROM Location t WHERE t.address = :address")
    List<Location> findByAddress(@Param("address") String address); 
    
    @Query("SELECT t FROM Location t")
    List<Location> findAll(Pageable page); 
    
    @Query(value = "SELECT * from location l, favorite_location f where f.account_id = :accountId AND l.id = f.location_id AND " 
    		+ "(l.address like %:keyword% OR l.place_name like %:keyword%)", nativeQuery = true)
    List<Location> filterFavoriteLocation(@Param("accountId") Long accountId,
    		@Param("keyword") String keyword);
}
