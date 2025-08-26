package com.ilogic.microservices.auth.api;

import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.google.gson.Gson;
import com.ilogic.microservices.ResponseWrapper;
import com.ilogic.microservices.auth.model.audit.ExternalOrderTrackingApi;
import com.ilogic.microservices.auth.model.audit.ExternalOrderTriggerType;
import com.ilogic.microservices.auth.model.external.lel.wrapper.TplToTpsResponseWrapper;
import com.ilogic.microservices.auth.model.external.lel.wrapper.TplToTpsUpdateStatusRequestWrapper;
import com.ilogic.microservices.auth.model.order.OrderBooking;
import com.ilogic.microservices.auth.model.order.ParcelDimension;
import com.ilogic.microservices.auth.model.wrapper.AppInfoWrapper;
import com.ilogic.microservices.auth.service.OrderBookingService;
import com.ilogic.microservices.auth.service.app.AppInfoService;
import com.ilogic.microservices.auth.service.externalorder.ExternalOrderTrackingApiService;
import com.ilogic.microservices.auth.service.file.parser.ExcelDataWrapper;
import com.ilogic.microservices.auth.service.file.parser.ExcelUtils;
import com.ilogic.microservices.auth.service.file.parser.OriflameExcelParser;
import com.ilogic.microservices.auth.util.AuthConstant;
import com.ilogic.microservices.model.order.OrderStatus;
import com.ilogic.microservices.model.order.OrderType;

@RestController
@RequestMapping("/app")
public class AppApi {
	// The logger
	private static Logger logger = LoggerFactory.getLogger(AppApi.class);
	
	@Autowired
	private AppInfoService appInfoService;
	
	@Autowired
	private Gson gs;
	
	@Autowired
	private ExternalOrderTrackingApiService externalOrderTrackingApiService;
	
	@Autowired
	private OrderBookingService orderBookingService;
	
	@GetMapping("/info")
	public @ResponseBody ResponseWrapper getAppInfo(@RequestParam String appName,
			@RequestParam(required = false) String hubCode) {
		logger.info("getAppInfo:: appName {} - hubCode {}", appName, hubCode);
		ResponseWrapper resp = new ResponseWrapper(true);
		AppInfoWrapper app = appInfoService.getAppInfo(appName, hubCode);
		if (app != null) {
			resp.setData(app);
		} else {
			resp.setError(AuthConstant.ERR_NO_ENTITY);
		}
		return resp;
	}
	
	@PostMapping(value = "/excel-to-csv", headers = {"content-type=multipart/*"})
	public @ResponseBody ResponseWrapper excelToCsv(
			@RequestParam(value = "file", required = true) MultipartFile file,
			@RequestParam(value = "sheetIdx", required = false) Integer sheetIdx,
			@RequestParam(value = "startRow", required = false) Integer startRow,
			@RequestParam(value = "colIndexes", required = false) List<Integer> colIndexes,
			@RequestParam(value = "outputFormat", required = false) String outputFormat) {
		ResponseWrapper resp = new ResponseWrapper(true);
		String fileName = file.getOriginalFilename();
		logger.info("excelToCsv:: fileName {}", fileName);
		try {
			InputStream inputStream = file.getInputStream();
			
			OriflameExcelParser oriflameExcelParser = new OriflameExcelParser();
			
			if(sheetIdx != null) {
				oriflameExcelParser.setSheetIdx(sheetIdx);
			}
			if(startRow != null) {
				oriflameExcelParser.setStartRow(startRow);
			}
			if(colIndexes != null) {
				oriflameExcelParser.setColIndexes(colIndexes);
			}
			if(outputFormat != null) {
				oriflameExcelParser.setOutputFormat(outputFormat);
			}
			
	        ExcelDataWrapper excelDataWrapper = ExcelUtils.readExcel(inputStream, 
	        		oriflameExcelParser.getSheetIdx(), oriflameExcelParser.getStartRow(), 
	        		oriflameExcelParser.getColIndexes());
	        
	        if(excelDataWrapper.isSuccess()) {
//	        	String outputFormat = "%s;%s;%s;%s;%s;%s;;%s";
	        	List<String> outputData = oriflameExcelParser.output(
	        			excelDataWrapper.getData(), oriflameExcelParser.getOutputFormat());
	        	oriflameExcelParser.setData(outputData);
//				for (String output : outputData) {
//					System.out.println(output);
//				}
	        }
	        resp.setData(oriflameExcelParser);
		} catch (IOException ex) {
			logger.error("excelToCsv:: ex {}", ex.getMessage());
		}
		return resp;
	}
	
	@PostMapping("/partner-api-v2")
	public @ResponseBody TplToTpsResponseWrapper partnerApiV2(@RequestBody TplToTpsUpdateStatusRequestWrapper data) {
		TplToTpsResponseWrapper resp = null;
		logger.info("partnerApiV2:: data {}", gs.toJson(data));
		try {
			resp = new TplToTpsResponseWrapper();
			resp.setSuccess(true);
		} catch (Exception ex) {
			logger.error("partnerApiV2:: error:: ex {}", ex.getMessage());
		}
		return resp;
    }
	
	@GetMapping("/tracking-api-service")
	public @ResponseBody String trackingApiService(
			@RequestParam(required=false) String orderCode,
			@RequestParam(required=false, defaultValue = "DROPOFF") ExternalOrderTriggerType triggerType) {
		ExternalOrderTrackingApi ret = this.externalOrderTrackingApiService.partnerApiStatus(orderCode, triggerType);
		return this.gs.toJson(ret);
    }
	
	@GetMapping("/debug/orders/by-hub")
	public @ResponseBody List<String> ordersByHub(
			@RequestParam String serviceId,
			@RequestParam(required = false) List<String> hubCodes,
			@RequestParam(required = false) List<OrderType> orderTypes,
			@RequestParam(required = false, defaultValue = "false") Boolean dropOff,
			@RequestParam(required = false, defaultValue = "false") Boolean pickup,
			@RequestParam(required = false) OrderStatus orderStatusExtra,
			@RequestParam(required = false, defaultValue = "false") Boolean onlyOneItem) {
		List<String> orderCodes = new ArrayList<>();		
		try {
			logger.info("ordersByHub:: serviceId {} - hubCodes {} - orderTypes {} - dropOff {} - pickup {}", 
					serviceId, hubCodes, orderTypes, dropOff, pickup);
			List<OrderBooking> orders = null;
			
			OrderStatus orderStatus = null;
			if(dropOff) {
				orderStatus = OrderStatus.BOX_BOOKING_SUBMITTED;
			} else if(pickup) {
				orderStatus = OrderStatus.BOX_BOOKING_AT_HUB_FOR_COLLECTION;
			}
			
			if(orderStatusExtra != null) {
				orderStatus = orderStatusExtra;
			}
			orders = this.orderBookingService.filterOrders("", serviceId, 
					orderTypes, orderStatus, hubCodes, null, 
					"", "", "", "", "", false, "created", 0, 100);
			
			logger.info("ordersByHub:: orders:: size {}", orders.size());
			
			for(OrderBooking ob : orders) {
				String orderCode = ob.getOrderCode();
				if(dropOff) {
					orderCodes.add(orderCode);
				}
				if(pickup) {
					orderCodes.add(orderCode);
				}
				if(onlyOneItem != null && onlyOneItem) {
					orderCodes.add(orderCode);
					break;
				}
			}
		} catch (Exception ex) {
			ex.printStackTrace();
		}
		return orderCodes;
	}
}