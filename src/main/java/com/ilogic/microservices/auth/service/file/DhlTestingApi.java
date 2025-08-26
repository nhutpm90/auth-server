package com.ilogic.microservices.auth.service.file;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

import com.google.gson.Gson;
import com.ilogic.microservices.auth.model.external.ExternalApiKey;
import com.ilogic.microservices.auth.model.order.OrderBooking;
import com.ilogic.microservices.auth.repo.externalapikey.ExternalApiKeyRepo;
import com.ilogic.microservices.auth.repo.order.OrderBookingRepo;
import com.ilogic.microservices.auth.service.OrderBookingService;
import com.ilogic.microservices.auth.service.external.ExternalBoxBookingService;
import com.ilogic.microservices.auth.service.external.ExternalDeliveryService;
import com.ilogic.microservices.auth.service.externalorder.ExternalPartnerApiService;
import com.ilogic.microservices.auth.service.operation.ExternalOrderReportService;
import com.ilogic.microservices.auth.service.schedule.BookingScheduledService;
import com.ilogic.microservices.auth.service.schedule.POScheduledService;
import com.ilogic.microservices.auth.util.AuthConstant;
import com.ilogic.microservices.auth.util.RestUtil;
import com.ilogic.microservices.model.ftp.FtpRequest;

@RestController
@RequestMapping(value = "/testing/dhl")
public class DhlTestingApi {
	
	private static Logger logger = LoggerFactory.getLogger(DhlTestingApi.class);
	
	@Autowired
	ExternalApiKeyRepo apiKeyRepo;
	
	@Autowired
	ExtractionService extractionService;
	
	@Autowired
	FtpService ftpService;
	
	@Autowired
	RestUtil restUtil;
	
	@Autowired
	ExternalOrderReportService reportService;
	
	@Autowired
	BookingScheduledService bookingScheduledService;
	
	@Autowired
	ExternalPartnerApiService externalPartnerApiService;
	
	@Autowired
	OrderBookingRepo orderBookingRepo;
	
	@Autowired
	POScheduledService poScheduledService;
	
	@Autowired
	OrderBookingService orderBookingService;
	
	@Autowired
	ExternalDeliveryService externalDeliveryService;
	
	@Autowired
	Gson gs;
	
	@Autowired
	ExternalBoxBookingService externalBoxBookingService;
	
	@PostMapping("/trigger-create-order")
	public @ResponseBody String[] testingTriggerDhl(
			@RequestParam String serviceId, 
			@RequestBody FtpRequest ftpRequest,
			@RequestParam(required = false, defaultValue = "0") String trigger) {
		String[] dataRecords = null;
		String host = ftpRequest.getHost();
		String port = ftpRequest.getPort();
		String username = ftpRequest.getUsername();
		String password = ftpRequest.getPassword();
		String source = ftpRequest.getSource();
		logger.info("testingTriggerDhl:: serviceId {} - host {} - port {} - username {} - password {} - source {} - trigger {}", 
				serviceId, host, port, username, password, source, trigger);

		ExternalApiKey apiKey = this.apiKeyRepo.findByServiceId(serviceId);
		if (AuthConstant.INTEGRATION_FTP.equalsIgnoreCase(apiKey.getIntegrationMode())) {
			// Access to FTP Client
			dataRecords = restUtil.readFtpData(apiKey.getServiceId(), 
					host, port, username, password, source);
			logger.info("testingTriggerDhl:: processFiles: serviceId {} - data {}", apiKey.getServiceId(), gs.toJson(dataRecords));
			if("1".equals(trigger)) {
				extractionService.process(apiKey.getApiKey(), apiKey.getFtpDataFormat(), dataRecords);
			}
		}
		return dataRecords;
	}

	@PostMapping("/trigger-reminder")
	public @ResponseBody void testingTriggerDhlReminder() {
		this.reportService.shipmentInDropoffLocker();
	}
	
	@PostMapping("/trigger-overdue")
	public @ResponseBody void testingTriggerDhlOverdue() {
		this.reportService.overdue();
	}
	
	@PostMapping("/trigger-overdue/{orderCode}")
	public @ResponseBody void testingTriggerDhlOverdue(@PathVariable(name = "orderCode") String orderCode) {
		this.orderBookingService.overdueParcel(orderCode);
	}
	
	@PostMapping("/trigger-near-overtime")
	public @ResponseBody void testingTriggerNearOvertime() {
		this.bookingScheduledService.process();
	}
	
	@PostMapping("/trigger-partner-update-status")
	public @ResponseBody void testingTriggerPartnerUpdateStatus(
			@RequestParam String orderCode) {
		OrderBooking ord = orderBookingRepo.findByOrderCode(orderCode);
		logger.info("testingTriggerPartnerUpdateStatus:: orderCode {} - createdBy {}", orderCode, ord.getCreatedBy());
		String signature = null;
		List<String> signatureImages = ord.getSignatureImages();
		if(signatureImages != null && !signatureImages.isEmpty()) {
			signature = signatureImages.get(0);
		}
		
		String result = this.externalPartnerApiService.triggerPartnerApi(ord.getCreatedBy(), 
				ord.getOrderCode(), ord.getPartnerWaybill(),
				ord.getOrderStatus(), ord.getParcels(), signature, false);
		logger.info("testingTriggerPartnerUpdateStatus:: orderCode {} - result {}", result);
	}
	
	@PostMapping("/trigger-po-dispatch")
	public @ResponseBody void testingTriggerPODispatch(
			@RequestParam(required=false) String orderCode) {
		this.externalDeliveryService.assignDrivers(orderCode);
	}
	
	@PostMapping("/trigger-clean-external-box-booking")
	public @ResponseBody void testingTriggerCleanExternalBoxBooking() {
		this.externalBoxBookingService.partnerBoxBookingCron();
	}
}
