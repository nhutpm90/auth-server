package com.ilogic.microservices.auth.service.file;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class ExtractionService {
	// The logger
	private static Logger logger = LoggerFactory.getLogger(ExtractionService.class);
	
	@Autowired
	DhlOddExtraction dhlExtraction;
	
	@Autowired
	DecathlonExtraction decathlonExtraction;
	
	@Autowired
	OriflameExtraction oriflameExtraction;
	
	public void process(
			String apiKey, 
			String type, 
			String[] dataRecords){
		IExtraction extractor = null;
		switch (type){
		case "DHL":
			extractor = dhlExtraction;
			extractor.extract(apiKey, dataRecords);
			break;
		case "Decathlon":
			extractor = decathlonExtraction;
			extractor.extract(apiKey, dataRecords);
			break;
		case "Oriflame":
			extractor = oriflameExtraction;
			extractor.extract(apiKey, dataRecords);
			break;
		default:
			logger.warn("Not support to extract file data {}", type);
			break;
		}
	}
}
