package com.ilogic.microservices.auth.service.file;

import java.util.ArrayList;
import java.util.List;

import org.apache.commons.lang.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.google.gson.Gson;
import com.ilogic.microservices.auth.model.order.GoodsCategory;
import com.ilogic.microservices.auth.model.order.ParcelDimension;
import com.ilogic.microservices.auth.service.external.ExternalBoxBookingService;
import com.ilogic.microservices.auth.service.external.ExternalDeliveryService;

@Service
public class OriflameExtraction implements IExtraction {
	
	private static Logger logger = LoggerFactory.getLogger(OriflameExtraction.class);

	@Autowired
	ExternalDeliveryService exDeliveryService;

	@Autowired
	ExternalBoxBookingService externalBoxBookingService;

	@Autowired
	Gson gs;

	@Override
	public String getDelimiter() {
		return ";";
	}

	@Override
	public int maxFields() {
		return 6;
	}

	@Override
	public int minFields() {
		return 5;
	}

	/**
	 * Process records that are same waybill number, consignee & locker.
	 */
	@Override
	public void extract(String apiKey, String[] dataRecords) {
		if ((dataRecords == null) || (dataRecords.length == 0)) {
			return;
		}

		List<DecathlonCsvModel> orders = new ArrayList<DecathlonCsvModel>();
		for (String record : dataRecords) {
			String[] extractedFields = this.fields(record);
			logger.info("OriflameExtraction:: record {} - fields {}", record, this.gs.toJson(extractedFields));
			if (extractedFields.length >= this.minFields()) {
				String waybillNo = extractedFields[0];
				String consigneeName = extractedFields[1];
				String consigneePhone = extractedFields[2];
				String consigneeEmail = extractedFields[3];
				String dropoffHubCode = extractedFields[4];
				ParcelDimension parcelSize = ParcelDimension.SMALL_SIZED;
				String parcelDimension = extractedFields[5];
				String codAmount = extractedFields[6];
				String employeeNo = extractedFields[7];
				
				if (!StringUtils.isEmpty(waybillNo) && !StringUtils.isEmpty(consigneePhone)
						&& !StringUtils.isEmpty(dropoffHubCode)) {
					DecathlonCsvModel decathlonCsvModel = new DecathlonCsvModel(waybillNo, consigneeName,
							consigneePhone, consigneeEmail, dropoffHubCode);
					if (!StringUtils.isEmpty(codAmount)) {
						decathlonCsvModel.setCodAmount(Long.parseLong(codAmount));
					}
					if (!StringUtils.isEmpty(parcelDimension)) {
						parcelSize = ParcelDimension.valueOf(parcelDimension);
					}
					decathlonCsvModel.setParcelSize(parcelSize);
					orders.add(decathlonCsvModel);
				}
			}
		}

		logger.info("extract:: apiKey {} - orders {}", apiKey, this.gs.toJson(orders));

		for(DecathlonCsvModel order : orders) {
			try {
				externalBoxBookingService.submitBoxBooking(apiKey, null, order.getWaybillNo(), order.getParcelSize(), GoodsCategory.FASHION, 
						null, null, null, null, null, order.getConsigneeName(), order.getConsigneePhone(), order.getConsigneeEmail(),
						null, null, null, order.getDropoffHubCode(), null, null, null,
						null, null, null, null, null, null,
						0L, 0L, 0L, 0L, 0L, order.getCodAmount(), null, null);
			} catch(Exception ex) {
				logger.error("extract:: error {}", ex.getMessage());
			}
		}
	}

	private String[] fields(String dataRecord) {
		return dataRecord.split(this.getDelimiter(), -1);
	}
	
	public static void main(String[] args) {
		System.out.println(ParcelDimension.valueOf("SMALL_SIZED"));
	}
}
