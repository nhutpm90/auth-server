package com.ilogic.microservices.auth.util;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;

public class CloudRestUtil extends RestUtil {
	
	private static Logger logger = LoggerFactory.getLogger(CloudRestUtil.class);
	
	@Override
	public String getURI(String appName) {
		if(getProjectId()==null)
			return null;
		//to internally communicate between services in app engine, we should use domain appspot.com instead of custom domain 
		// to get the shortest route.
		//Refer https://cloud.google.com/appengine/docs/standard/java/microservice-performance
		String uri = "http://"+ appName + "."+getProjectId()+".appspot.com";
		logger.debug("SERVICE URI:"+ uri);;
		return uri;
		
	}
	
	private String getProjectId() {
		
		String GOOGLE_META_URL = "http://metadata.google.internal/computeMetadata/v1/project/project-id";
		HttpHeaders headers = new HttpHeaders();
		headers.set("Metadata-Flavor", "Google");
		ResponseEntity<String> response = restTemplate.exchange(GOOGLE_META_URL,HttpMethod.GET,new HttpEntity<>(headers),String.class);
		return response.getBody();
		
	}

}
