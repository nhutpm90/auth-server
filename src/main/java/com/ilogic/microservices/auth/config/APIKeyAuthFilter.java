package com.ilogic.microservices.auth.config;

import javax.servlet.http.HttpServletRequest;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.web.authentication.preauth.AbstractPreAuthenticatedProcessingFilter;

import com.ilogic.microservices.auth.service.externalapikey.ExternalApiKeyService;

public class APIKeyAuthFilter extends AbstractPreAuthenticatedProcessingFilter {

	private static Logger logger = LoggerFactory.getLogger(APIKeyAuthFilter.class);
	
	private String principalRequestHeader;
	
	public APIKeyAuthFilter(String principalRequestHeader) {
	    this.principalRequestHeader = principalRequestHeader;
	}
	
	@Override
	protected Object getPreAuthenticatedPrincipal(HttpServletRequest request) {
//		logger.info("APIKeyAuthFilter:: getPreAuthenticatedPrincipal");
//		logger.info("APIKeyAuthFilter:: getPreAuthenticatedPrincipal:: principalRequestHeader {} - data {}", 
//				principalRequestHeader, request.getHeader(principalRequestHeader));
//		
//		logger.info("APIKeyAuthFilter:: getPreAuthenticatedPrincipal:: custom {} - data {}", 
//				"Authorization", request.getHeader("Authorization"));
//		
		// ilogic-api-key
		String headerKey = principalRequestHeader;
		
	    String value = request.getHeader(headerKey);
	    
	    if(value == null) {
	    	headerKey = "Authorization";
	    	value = request.getHeader(headerKey);
	    	if(value != null) {
	    		value = ExternalApiKeyService.getBearerApiKey(value);
	    	}
	    }
		logger.info("APIKeyAuthFilter:: getPreAuthenticatedPrincipal:: header {} - value {}", headerKey, value);
	    return value;
	}
	
	@Override
	
	protected Object getPreAuthenticatedCredentials(HttpServletRequest request) {
	    return "N/A";
	}

}