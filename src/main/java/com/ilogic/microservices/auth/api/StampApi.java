package com.ilogic.microservices.auth.api;

import java.util.Arrays;


import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

import com.ilogic.microservices.ResponseWrapper;
import com.ilogic.microservices.auth.model.stamp.Stamp;
import com.ilogic.microservices.auth.service.exception.StampException;
import com.ilogic.microservices.auth.service.stamp.StampService;

@RestController
@RequestMapping("/stamp")
public class StampApi {
	private static Logger logger = LoggerFactory
			.getLogger(StampApi.class); 
	@Autowired
	StampService stampService;

	@PreAuthorize("isFullyAuthenticated()")
	@PostMapping("/{stampId}")
	public @ResponseBody ResponseWrapper associateOrder(@PathVariable String stampId, @RequestParam String orderCode) {
		ResponseWrapper resp = new ResponseWrapper(true);
		Stamp stp;
		try {
			stp = stampService.associateOrder(stampId, orderCode);
			resp.setData(stp);
			return resp;
		} catch (StampException e) {
			logger.error(e.getMessage(), e);
			resp.setError(e.getErrorCode(), Arrays.asList(e.getMessage()));
			return resp;
		}

	}
}
