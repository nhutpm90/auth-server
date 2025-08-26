package com.ilogic.microservices.auth.api;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * This is the rest for google cloud health check
 */

@RestController
public class CloudHealthChecker {
	
	@GetMapping	("/_ah/health")
	public String sendMessage() throws Exception {
		return "Healthy ok";
	}

}
