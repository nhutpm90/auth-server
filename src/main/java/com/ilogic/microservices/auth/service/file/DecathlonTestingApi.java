package com.ilogic.microservices.auth.service.file;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.List;

import org.apache.commons.io.input.BOMInputStream;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.google.gson.Gson;
import com.ilogic.microservices.ResponseWrapper;
import com.ilogic.microservices.auth.model.external.ExternalApiKey;
import com.ilogic.microservices.auth.repo.externalapikey.ExternalApiKeyRepo;
import com.ilogic.microservices.auth.service.file.parser.ExcelDataWrapper;
import com.ilogic.microservices.auth.service.file.parser.ExcelUtils;
import com.ilogic.microservices.auth.service.file.parser.OriflameExcelParser;
import com.ilogic.microservices.auth.service.operation.ExternalOrderReportService;
import com.ilogic.microservices.auth.util.AuthConstant;
import com.ilogic.microservices.auth.util.RestUtil;
import com.ilogic.microservices.model.ftp.FtpRequest;

@RestController
//@RequestMapping(value = "/testing/decathlon")
@RequestMapping(value = "/api/v1/decathlon")
public class DecathlonTestingApi {
	
	private static Logger logger = LoggerFactory.getLogger(DecathlonTestingApi.class);
	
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
	Gson gs;
	
	@PostMapping(value = "/trigger-create-order", headers = {"content-type=multipart/*"})
	public @ResponseBody ResponseWrapper testingCreateDecathlonOrder(
			@RequestParam(value = "file", required = true) MultipartFile file,
			@RequestParam String serviceId, 
			@RequestParam(required = false, defaultValue = "0") String trigger) {
		ResponseWrapper resp = new ResponseWrapper(true);
		String fileName = file.getOriginalFilename();
		List<String> lines = null;
		try {
			lines = readFile(file.getInputStream());
			resp.setData(lines);
		} catch (Exception ex) {
			logger.error("testingCreateDecathlonOrder:: fileName {} - error {}", fileName, ex);
			resp.setError(AuthConstant.ERR_ASSET_UPLOAD);
		}
		logger.info("testingCreateDecathlonOrder:: fileName {} - size {}", fileName, lines.size());
		
		
		ExternalApiKey apiKey = this.apiKeyRepo.findByServiceId(serviceId);
		if("1".equals(trigger) && apiKey != null) {
			String[] data = lines.toArray(new String[lines.size()]);
			extractionService.process(apiKey.getApiKey(), apiKey.getFtpDataFormat(), data);
		}
		return resp;
	}
	
	public static List<String> readFile(InputStream inputStream) {
		List<String> ret = new ArrayList<String>();
		BufferedReader br = null;

		InputStreamReader isr = null;
		try {
			boolean includeBOM = false;
			BOMInputStream bomIs = new BOMInputStream(inputStream, includeBOM);
			isr = new InputStreamReader(bomIs, "UTF-8");
			br = new BufferedReader(isr);
			String line;
			while ((line = br.readLine()) != null) {
				ret.add(line);
			}
		} catch (Exception ex) {
			logger.error("FileUtil:: readFile:: error {}", ex.getMessage());
		} finally {
			try {
				if (isr != null)
					isr.close();
				
				if (br != null)
					br.close();
			} catch (IOException ex) {
				logger.error("FileUtil:: readFile:: error {}", ex.getMessage());
			}
		}
		return ret;
	}
	
	@PostMapping(value = "/trigger-create-order-new", headers = {"content-type=multipart/*"})
	public @ResponseBody ResponseWrapper testingCreateDecathlonOrderNew(
			@RequestParam(value = "file", required = true) MultipartFile file,
			@RequestParam String serviceId, 
			@RequestParam(required = false, defaultValue = "0") String trigger) {
		ResponseWrapper resp = new ResponseWrapper(true);
		String fileName = file.getOriginalFilename();
		logger.info("excelToCsv:: fileName {}", fileName);
		try {
			InputStream inputStream = file.getInputStream();
			
			OriflameExcelParser oriflameExcelParser = new OriflameExcelParser();
			
	        ExcelDataWrapper excelDataWrapper = ExcelUtils.readExcel(inputStream, 
	        		oriflameExcelParser.getSheetIdx(), oriflameExcelParser.getStartRow(), 
	        		oriflameExcelParser.getColIndexes());
	        List<String> outputData = new ArrayList<String>();
	        if(excelDataWrapper.isSuccess()) {
	        	 outputData = oriflameExcelParser.output(
	        			excelDataWrapper.getData(), oriflameExcelParser.getOutputFormat());
	        	ExternalApiKey apiKey = this.apiKeyRepo.findByServiceId(serviceId);
	        	if("1".equals(trigger) && apiKey != null) {
	        	String[] data = outputData.toArray(new String[outputData.size()]);
	        	  extractionService.process(apiKey.getApiKey(), apiKey.getFtpDataFormat(), data);
	        	}
	        }
	        resp.setData(outputData);
		} catch (IOException ex) {
			logger.error("excelToCsv:: ex {}", ex.getMessage());
		}
		return resp;
	}
	
	public static void main(String[] args) {
		String a = "543559;Hoàng Phạm;903528730;namphongp@yahoo.com;HQ1-03;;";
		System.out.println(new Gson().toJson(a.split(";", -1)));
	}
	
}
