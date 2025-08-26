package com.ilogic.microservices.auth.api;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

import com.ilogic.microservices.ResponseWrapper;
import com.ilogic.microservices.auth.service.route.FavoriteLocationService;

@RestController
@PreAuthorize("isFullyAuthenticated()")
@RequestMapping("/favor")
public class FavoriteApi {
	@Autowired
	private FavoriteLocationService favorLocService;
		
	@PostMapping("/account/{accountId}/location/{locationId}")
	public @ResponseBody ResponseWrapper favorLocation(
		@PathVariable(name = "accountId") Long accountId,
		@PathVariable(name = "locationId") Long locationId,
		@RequestParam(required = false) Boolean favor) {
		ResponseWrapper resp = new ResponseWrapper(true);
		if (favor) {
			favorLocService.like(accountId, locationId);
		} else {
			favorLocService.dislike(accountId, locationId);
		}
		return resp;
	}
	
	@GetMapping("/account/{accountId}/filter/location")
	public @ResponseBody ResponseWrapper filterFavoriteLocation(
		@PathVariable(name = "accountId") Long accountId,
		@RequestParam(required = false) String keyword) {
		ResponseWrapper resp = new ResponseWrapper(true);		
		resp.setData(favorLocService.filterFavoriteLocation(accountId, keyword));
		return resp;
	}
}