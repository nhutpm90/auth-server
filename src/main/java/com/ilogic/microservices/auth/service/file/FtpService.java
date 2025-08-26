package com.ilogic.microservices.auth.service.file;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import com.ilogic.microservices.auth.model.external.ExternalApiKey;
import com.ilogic.microservices.auth.repo.externalapikey.ExternalApiKeyRepo;
import com.ilogic.microservices.auth.util.AuthConstant;
import com.ilogic.microservices.auth.util.RestUtil;

@Service
public class FtpService {
	// The logger
	private static Logger logger = LoggerFactory.getLogger(FtpService.class);
	
	@Autowired
	ExternalApiKeyRepo apiKeyRepo;
	
	@Autowired
	ExtractionService extractionService;
	
	@Autowired
	RestUtil restUtil;
	
	public void processFiles(){
		// Active external service 
		List<ExternalApiKey> apiKeyList = apiKeyRepo.findActive();		
		for (ExternalApiKey apiKey : apiKeyList) {
			if (AuthConstant.INTEGRATION_FTP.equalsIgnoreCase(apiKey.getIntegrationMode())) {
				String serviceId = apiKey.getServiceId();
				logger.info("processFiles: serviceId {} ...", serviceId);
				
				String ftpServer = apiKey.getFtpServer();
				String ftpPort = apiKey.getFtpPort();
				String ftpUsername = apiKey.getFtpUsername();
				String ftpPassword = apiKey.getFtpPassword();
				String ftpSource = apiKey.getFtpSource();
				
				// Access to FTP Client
				if(!StringUtils.isEmpty(ftpServer) && !StringUtils.isEmpty(ftpPort)
						&& !StringUtils.isEmpty(ftpUsername) && !StringUtils.isEmpty(ftpPassword) 
						&& !StringUtils.isEmpty(ftpSource)) {
					String[] dataRecords = restUtil.readFtpData(apiKey.getServiceId(), 
							ftpServer, ftpPort, 
							ftpUsername, ftpPassword, ftpSource);
					extractionService.process(apiKey.getApiKey(), apiKey.getFtpDataFormat(), dataRecords);
				} else {
					logger.info("processFiles: skip partner - serviceId {} ...", serviceId);
				}
			}
		}
	}
}
