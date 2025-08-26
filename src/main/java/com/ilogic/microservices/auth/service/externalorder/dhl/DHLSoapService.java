package com.ilogic.microservices.auth.service.externalorder.dhl;

import java.io.File;
import java.io.IOException;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Base64;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import javax.xml.datatype.DatatypeConfigurationException;
import javax.xml.datatype.DatatypeFactory;
import javax.xml.datatype.XMLGregorianCalendar;

import org.apache.commons.io.FileUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;

import com.google.gson.Gson;
import com.ilogic.microservices.auth.model.external.ExternalPartnerApi;
import com.ilogic.microservices.auth.service.externalorder.ExternalOrderBookingService;
import com.ilogic.microservices.auth.service.externalorder.dhl.model.DatElmntType;
import com.ilogic.microservices.auth.service.externalorder.dhl.model.DatElmntValType;
import com.ilogic.microservices.auth.service.externalorder.dhl.model.DtmUTCType;
import com.ilogic.microservices.auth.service.externalorder.dhl.model.EventCreateAndPublishMultipleCM2;
import com.ilogic.microservices.auth.service.externalorder.dhl.model.EvtMsgType;
import com.ilogic.microservices.auth.service.externalorder.dhl.model.EvtMsgType.Bd;
import com.ilogic.microservices.auth.service.externalorder.dhl.model.EvtMsgType.Bd.BOEvt;
import com.ilogic.microservices.auth.service.externalorder.dhl.model.EvtMsgType.Bd.BOEvt.Evt;
import com.ilogic.microservices.auth.service.externalorder.dhl.model.GenInfo;
import com.ilogic.microservices.auth.service.externalorder.dhl.model.HDR;
import com.ilogic.microservices.auth.service.externalorder.dhl.model.OpsFncIdType;
import com.ilogic.microservices.auth.service.externalorder.dhl.model.ShpIdType;
import com.ilogic.microservices.model.order.OrderStatus;

public class DHLSoapService {

	private static Logger logger = LoggerFactory.getLogger(ExternalOrderBookingService.class);
	
	private String templateFolder;
	private String soapTemplate;
	private String requestTemplate;
	private String logsFolder;
	
//	private String templateFolder = "d:/temp/dhl_template";
//	private String soapTemplate = templateFolder + "/soap.xml";
//	private String requestTemplate = templateFolder + "/request.xml";
//	private String logsFolder = "d:/temp/dhl_template/logs";
	
	public DHLSoapService(String templateFolder, String logsFolder) {
		this.templateFolder = templateFolder;
		this.soapTemplate = this.templateFolder + "/soap.xml";
		this.requestTemplate = this.templateFolder + "/request.xml";
		this.logsFolder = logsFolder;
	}
	
	public String buildRequest(String trackingNumber, RequestType type, String pId, String timezone, DHLRequestEntity requestEntity) {
		logger.info("DHLSoapService:: buildRequest:: trackingNumber {} - type {} - pId {} - timezone {}", 
				trackingNumber, type.toString(), pId, timezone);
		
		XmlProcessor processor = new XmlProcessor();
		EventCreateAndPublishMultipleCM2 templateRequest = processor.readDhlEntity(requestTemplate);
		
		switch (type) {
			case CC:
				this.ccRequest(templateRequest);
				break;
			case ND:
				this.ndRequest(templateRequest);
				break;
			case OK:
				this.okRequest(templateRequest);
				break;
			default:
				break;
		}
		this.updateCommonParams(templateRequest, timezone, requestEntity);
		if(pId != null) {
			this.updatePcdId(templateRequest, pId);
		} else {
			this.updateShpId(templateRequest, trackingNumber);
		}
		String modifiedRequest = processor.objectToXmlString(templateRequest);
		return modifiedRequest;
	}
	
	private void updatePcdId(EventCreateAndPublishMultipleCM2 request, String pId) {
		BOEvt boEvt = request.getEvtMsg().getBd().getBOEvt().get(0);
		boEvt.setPcsId(pId);
	}
	
	private void updateShpId(EventCreateAndPublishMultipleCM2 request, String sId) {
		BOEvt boEvt = request.getEvtMsg().getBd().getBOEvt().get(0);
		// remove pcs
		boEvt.setPcsId(null);
		
		ShpIdType shpId = new ShpIdType();
		shpId.setValue(sId);
		boEvt.setShpId(shpId);
	}
	
	private void ccRequest(EventCreateAndPublishMultipleCM2 request) {
		this.updateRequestType(request, "CC000", "CCPCK");
	}
	
	private void ndRequest(EventCreateAndPublishMultipleCM2 request) {
		this.updateRequestType(request, "DLWLE", "NDSVP");
	}
	
	private void okRequest(EventCreateAndPublishMultipleCM2 request) {
		this.updateRequestType(request, "DLWLC", "OK211");
	}
	
	private void updateRequestType(EventCreateAndPublishMultipleCM2 request, String tycd, String rcd) {
		BOEvt boEvt = request.getEvtMsg().getBd().getBOEvt().get(0);
		Evt evt = boEvt.getEvt().get(0);
		evt.setTyCd(tycd);
		evt.setRCd(rcd);
	}
	
	// ex: 2019-10-07T07:39:19
	private String getTime(String timezone) {
		Calendar cal = Calendar.getInstance();
		cal.setTimeInMillis(System.currentTimeMillis());
		Date date = cal.getTime();
		Instant instant = date.toInstant();
//		LocalDateTime ldt = instant.atOffset(ZoneOffset.UTC).toLocalDateTime();
		LocalDateTime ldt = instant.atOffset(ZoneOffset.of(timezone)).toLocalDateTime();
		DateTimeFormatter fmt = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss");
		return ldt.format(fmt);
    }
	
	private XMLGregorianCalendar getXMLGregorianTime(String timezone) {
		try {
			return DatatypeFactory.newInstance().newXMLGregorianCalendar(this.getTime(timezone));
		} catch (DatatypeConfigurationException e) {
			logger.error(e.getMessage());
		}
		return null;
	}
	
	private void updateCommonParams(EventCreateAndPublishMultipleCM2 request, String timezone, DHLRequestEntity requestEntity) {
		String uuid = UUID.randomUUID().toString();
		EvtMsgType evtMsg = request.getEvtMsg();
		
		XMLGregorianCalendar xmlGregorianTime = getXMLGregorianTime(timezone);
		HDR hdr = evtMsg.getHdr();
		hdr.setId(uuid);
		hdr.setDtm(xmlGregorianTime);
		
		Bd bd = evtMsg.getBd();
		BOEvt boEvt = bd.getBOEvt().get(0);
		boEvt.getGI().setCorrId(uuid);
		
		Evt evt = boEvt.getEvt().get(0);
		
		// Dtm
		DtmUTCType dtm = evt.getDtm();
		dtm.setValue(xmlGregorianTime);
		
		// RecDtm
		DtmUTCType rectDtm = evt.getRecDtm();
		rectDtm.setValue(xmlGregorianTime);
		
		// SDtm
		DtmUTCType sdtm = evt.getSDtm();
		sdtm.setValue(xmlGregorianTime);
		
		evt.setDtm(dtm);
		evt.setRecDtm(rectDtm);
		evt.setSDtm(sdtm);
		
		Map<String, String> partnerConfigs = requestEntity.getPartnerConfigs();
		logger.info("updateCommonParams:: partnerConfigs {}", new Gson().toJson(partnerConfigs));
		
		OpsFncIdType cOpsFncId = evt.getCOpsFncId();
		// OpsFncTyCd
		String key = "OpsFncTyCd";
		String temp = partnerConfigs.get(key);
		if(temp != null) {
			logger.info("updateCommonParams:: key {} - value {}", key, temp);
			cOpsFncId.setOpsFncTyCd(temp);
		} else {
			logger.info("updateCommonParams:: not found {}", key);
		}
		
		// OpsFncId
		key = "OpsFncId";
		temp = partnerConfigs.get(key);
		if(temp != null) {
			logger.info("updateCommonParams:: key {} - value {}", key, temp);
			cOpsFncId.setOpsFncId(temp);
		} else {
			logger.info("updateCommonParams:: not found {}", key);
		}
		
		// OpsFncIdAddDtEl
		List<DatElmntType> opsFncIdAddDtEl = cOpsFncId.getOpsFncIdAddDtEl();
		for(DatElmntType item : opsFncIdAddDtEl) {
			String cd = item.getCd();
			key = cd;
			temp = partnerConfigs.get(key);
			if(temp != null) {
				logger.info("updateCommonParams:: key {} - value {}", key, temp);
				DatElmntValType val = new DatElmntValType();
				val.setValue(temp);
				item.setVal(val);
			} else {
				logger.info("updateCommonParams:: not found {}", key);
			}
		}
		
		GenInfo gi = new GenInfo();
		gi.setCorrId(uuid);
		boEvt.getEvt().get(0).setGI(gi);
	}
	
	public void triggerDhlApi(DHLRequestEntity requestEntity, ExternalPartnerApi partnerApi) {
		String endpoint = partnerApi.getApiEndpoint();
		String username = partnerApi.getUsername();
		String password = partnerApi.getPassword();
		String trackingNumber = requestEntity.getTrackingNumber();
		OrderStatus status = requestEntity.getStatus();
		RequestType requestType = null;
		switch (status) {
		case FO_AT_HUB_FOR_COLLECTION:
			requestType = RequestType.CC;
			break;
		case FO_DELIVERED:
			requestType = RequestType.OK;
			break;
		case FO_DELIVERY_FAIL:
			requestType = RequestType.ND;
			break;
		default:
			break;
		}
		
		Gson gs = new Gson();
		String timezone = partnerApi.getTimezone();
		logger.info("triggerDhlApi:: requestEntity {} - templateFolder {} - soapTemplate {} - requestTemplate {} - logsFolder {} - "
				+ "endpoint {} - username {} - password {} - trackingNumber {} - status {} - requestType {} - timezone {}", 
				gs.toJson(requestEntity), templateFolder, soapTemplate, requestTemplate, logsFolder, 
				endpoint, username, password, trackingNumber, status, requestType, timezone);
		
		if(requestType != null) {
			List<String> pIds = requestEntity.getPieceIds();
			if(pIds != null && !pIds.isEmpty()) {
				// remove duplicated pieceIds
				List<String> uniquePids = new ArrayList<String>();
				for(String pId : pIds) {
					if(!uniquePids.contains(pId)) {
						uniquePids.add(pId);
					}
				}
				
				pIds = uniquePids;
				logger.info("triggerDhlApi:: pIds {}", gs.toJson(pIds));
				for(String pId : pIds) {
					this.triggerDhlApi(endpoint, username, password, requestEntity, trackingNumber, timezone, requestType, pId);
				}
			} else {
				this.triggerDhlApi(endpoint, username, password, requestEntity, trackingNumber, timezone, requestType, null);
			}
		}
	}
	
	private void triggerDhlApi(String endpoint, String username, String password, DHLRequestEntity requestEntity,
			String trackingNumber, String timezone, RequestType type, String pId) {
		
		Integer statusCode = null;
		String responseStr = null;
		
//		String username = "ilogic";
//		String password = "ilogic123";
		String username_password = username + ":" + password;
//		BASE64Encoder enc = new sun.misc.BASE64Encoder();
//		String encodedAuthorization = enc.encode(username_password.getBytes());

		String encodedAuthorization = Base64.getEncoder().encodeToString(username_password.getBytes());
		try {
//			endpoint = "https://wsbexpressuat.dhl.com/bpi/createEvent";
			HttpHeaders headers = new HttpHeaders();
			headers.add("Content-Type", "application/xml");
			headers.add("Authorization", "Basic " + encodedAuthorization);

//			String filePath = "d:/temp/soap_testing/dhl_request_original.xml";
//			String content = FileUtils.readFileToString(new File(filePath), "UTF-8");
			String parameters = this.buildRequest(trackingNumber, type, pId, timezone, requestEntity);
			String soapMessage = this.buildSoapMessage(parameters);
			
			logger.info("triggerDhlApi:: soapMessage {}", soapMessage);
			
			this.logFile(logsFolder + "/" + type.toString() + "_" + trackingNumber + "_" + + System.currentTimeMillis() + "_request.xml", soapMessage);
			String requestBody = soapMessage;
			HttpEntity<String> request = new HttpEntity<String>(requestBody, headers);

			RestTemplate restTemplate = new RestTemplate();
			ResponseEntity<String> responseEntity = restTemplate.exchange(endpoint, HttpMethod.POST, request, String.class);

			statusCode = responseEntity.getStatusCodeValue();
			responseStr = responseEntity.getBody();
			
			this.logFile(logsFolder + "/" + type.toString() + "_" + trackingNumber + "_" + + System.currentTimeMillis() + "_response.xml", responseStr);
		} catch (HttpClientErrorException ex) {
			logger.error(ex.getMessage());
        } catch (Exception ex) {
        	logger.error(ex.getMessage());
		}
		
		int SUCCESS_STATUS = 200;
		if (statusCode != null && statusCode == SUCCESS_STATUS) {
			logger.info("triggerDhlApi:: update successfully - trackingNumber {} - type {}", 
					trackingNumber, type.toString());
		} else {
			logger.info("triggerDhlApi:: update failed {}", responseStr);
		}
	}
	
	private void logFile(String path, String content) {
		try {
			File req = new File(path);
			FileUtils.write(req, content, "utf-8");
		} catch (IOException ex) {
			logger.error(ex.getMessage());
		}
	}
	
	public String buildSoapMessage(String content) {
		try {
			String path = "//eventCreateAndPublishMultipleCM2/EvtMsg/*";
			String request = XmlProcessor.find(content, path);
			String soapMessage = FileUtils.readFileToString(new File(soapTemplate), "UTF-8");
			return soapMessage.replace("{{content}}", request);
		} catch (Exception ex) {
			logger.error(ex.getMessage());
		}
		return null;
	}
	
//	public static void main(String[] args) {
//		String trackingNumber = "P0000000003";
//		DHLSoapService dhlSoapService = new DHLSoapService();
////		dhlSoapService.triggerDhlApi(trackingNumber, RequestType.CC);
//		
//		dhlSoapService.triggerDhlApi(trackingNumber, RequestType.OK);
//	}
}
