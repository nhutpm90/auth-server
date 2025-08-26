package com.ilogic.microservices.auth.service.file;

public interface IExtraction {
	String getDelimiter();
	int minFields();
	int maxFields();
	
	void extract(String apiKey, String[] dataRecords);
}
