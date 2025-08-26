package com.ilogic.microservices.auth.util;

import org.springframework.beans.factory.annotation.Value;
import com.netflix.appinfo.InstanceInfo;

public class SSLComputeRestUtil extends RestUtil {
	
    protected final String APP_STOMP = "stomp";
	
	@Value("${stomp.non.ssl.port:0}")
	private int stompServicePort;
	/**
	 * The service port returned from eureka is ssl port, can not be used to lookup service on internal side.
	 * Internal port of the service is assgined from [service-name].properties file 
	 */
	@Override
	public String getURIWithoutHttp(String appName) {
		InstanceInfo inst = this.getInstanceInfo(appName);
		String uri = null;
		if (inst != null) {
			uri = inst.getIPAddr() + ":" + getPort(appName, inst);
		}
		//logger.info("URI of appName {} is {}", appName, uri);
		return uri;
	}
	
	@Override
	public String getURI(String appName) {
		InstanceInfo inst = this.getInstanceInfo(appName);
		String uri = null;
		if (inst != null) {
			uri = "http://" + inst.getIPAddr() + ":" + getPort(appName, inst);
		}
		//logger.info("URI of appName {} is {}", appName, uri);
		return uri;
	}
	
	
	private int getPort(String appName, InstanceInfo instanceInfo) {
		if(APP_STOMP.equalsIgnoreCase(appName)) {
			if(stompServicePort!=0) {
				return stompServicePort;
			}
		}
		return instanceInfo.getPort();
	}
}
