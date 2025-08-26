package com.ilogic.microservices.auth.service.file;

import java.util.List;
import java.util.ArrayList;

import org.apache.commons.lang.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.ilogic.microservices.auth.service.external.ExternalDeliveryService;

@Service
public class DhlOddExtraction implements IExtraction{
	// The logger
	private static Logger logger = LoggerFactory.getLogger(DhlOddExtraction.class);
	
	@Autowired 
	ExternalDeliveryService exDeliveryService;
	
	@Override
	public String getDelimiter(){
		return ";";
	}

	@Override
	public int maxFields() {
		return 13;
	}

	@Override
	public int minFields() {
		return 12;
	}
	
	/**
	 * Process records that are same waybill number, consignee & locker. 
	 */
	@Override
	public void extract(String apiKey,
			String[] dataRecords) {
		if ((dataRecords == null) || (dataRecords.length == 0)) {
			return;
		}
		
		List<String[]> ordRecords = new ArrayList<String[]>();
		String waybillNo = "";
		String consigneePhone = "";
		String consigneeEmail = "";
		String dropoffHubCode = "";
		for (String record: dataRecords) {
			String[] extractedFields = this.fields(record);
			if (extractedFields.length >= this.minFields()){
				String wn = extractedFields[0];
				String cp = extractedFields[1];
				String ce = extractedFields[2];
				String dhc = extractedFields[5];
				// New waybill number
				if (StringUtils.isEmpty(waybillNo) || !waybillNo.equals(wn)) {
					if (ordRecords.size() > 0) {
						this.deliverSPToBoxOrder(apiKey, ordRecords);
						ordRecords.clear();
					}
					waybillNo = wn;
					consigneePhone = cp;
				    consigneeEmail = ce;
				    dropoffHubCode = dhc;				    
				} else if (!consigneePhone.equals(cp)){
					logger.warn("Same waybill no {}: Different phone {} & {}",
							waybillNo, consigneePhone , cp);
				} else if (!consigneeEmail.equals(ce)){
					logger.warn("Same waybill no {}: Different email {} & {}",
							waybillNo, consigneeEmail, ce);
				} else if (!dropoffHubCode.equals(dhc)){
					logger.warn("Same waybill no {}: Different hub {} & {}",
							waybillNo, dropoffHubCode, dhc);
				}
				ordRecords.add(extractedFields);
			}
		}
		if (ordRecords.size() > 0) {
			this.deliverSPToBoxOrder(apiKey, ordRecords);
			ordRecords.clear();
		}
	}
	
	private void deliverSPToBoxOrder(String apiKey, List<String[]> ordRecords) {
		String waybillNo = "";
		String consigneePhone = "";
		String consigneeEmail = "";
		String dropoffHubCode = "";
		List<String> parcelIds = new ArrayList<String>();
		for (String[] extractedFields: ordRecords) {			
			if (extractedFields.length >= this.minFields()){
				waybillNo = extractedFields[0];
				consigneePhone = extractedFields[1];
			    consigneeEmail = extractedFields[2];
			    dropoffHubCode = extractedFields[5];
			    logger.info("waybillNo {} - #extractedFields {}",
			    		waybillNo, extractedFields.length);
			}
			if ((extractedFields.length >= this.maxFields()) 
				&& !StringUtils.isEmpty(extractedFields[12])) {
				 logger.info("waybillNo {} - parcel Id {}",
				    		waybillNo, extractedFields[12]);
				parcelIds.add(extractedFields[12]);
			} else {
				parcelIds.add("");
			}
		}
		exDeliveryService.deliverSPToBoxOrder(apiKey, 
				waybillNo, consigneePhone, consigneeEmail, dropoffHubCode, 
				parcelIds);
	}
	
	private String[] fields(String dataRecord) {
		return dataRecord.split(this.getDelimiter(), -1);
	}
}
