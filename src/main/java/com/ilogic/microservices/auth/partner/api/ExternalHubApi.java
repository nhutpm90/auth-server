package com.ilogic.microservices.auth.partner.api;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

import com.ilogic.microservices.ResponseWrapper;
import com.ilogic.microservices.auth.api.ExternalDeliveryApi;
import com.ilogic.microservices.auth.model.BoxSize;
import com.ilogic.microservices.auth.model.HubType;
import com.ilogic.microservices.auth.model.external.ExternalApiKey;
import com.ilogic.microservices.auth.model.external.ExternalPartnerApi;
import com.ilogic.microservices.auth.model.external.standard.wrapper.ExternalPartnerHubTriggerType;
import com.ilogic.microservices.auth.model.external.wrapper.ExternalHubDetailWrapper;
import com.ilogic.microservices.auth.model.external.wrapper.ExternalHubInfoWrapper;
import com.ilogic.microservices.auth.service.BoxService;
import com.ilogic.microservices.auth.service.HubService;
import com.ilogic.microservices.auth.service.external.ExternalHubService;
import com.ilogic.microservices.auth.service.externalapikey.ExternalApiKeyService;
import com.ilogic.microservices.auth.service.externalorder.ExternalPartnerApiService;
import com.ilogic.microservices.auth.util.AuthConstant;
import com.ilogic.microservices.model.order.OrderStatus;

@RestController
@RequestMapping(value = "/api/v1/hub")
public class ExternalHubApi {
	
	private static Logger logger = LoggerFactory.getLogger(ExternalHubApi.class);
	
	@Autowired
	private ExternalApiKeyService externalApiKeyService;
	
	@Autowired
	private ExternalHubService externalHubService;
	
	@Autowired
	private BoxService boxService;
	
	@Autowired
	private ExternalPartnerApiService externalPartnerApiService;
	
	@GetMapping()
	public @ResponseBody ResponseWrapper filterHubs(
			@RequestHeader(value="ilogic-api-key") String apiKey,
			@RequestParam(required=false, defaultValue = "HUB_AUTO") HubType hubType,
			@RequestParam(required=false) Boolean hubStatus,
			@RequestParam(required=false) String province,
			@RequestParam(required=false) Double lat, 
			@RequestParam(required=false) Double lng,
			@RequestParam(defaultValue = "0") int page, 
			@RequestParam(defaultValue = "100") int size) {
		ResponseWrapper resp = new ResponseWrapper(true);
		ExternalApiKey externalApiKey = externalApiKeyService.findByApiKey(apiKey);
		List<ExternalHubInfoWrapper> hubs = externalHubService.filterHubs(externalApiKey, hubType, hubStatus, province, lat, lng, 
				page, size);
		resp.setData(hubs);
		try {
			for(ExternalHubInfoWrapper hub : hubs) {
				String code = hub.getCode();
				String mabc = this.externalPartnerApiService.getVnpostExtraParams(externalApiKey.getExtraParams(), code, AuthConstant.PARTNER_VNPOST_EXTRA_PARAM_MABC);
				hub.setMatinh(mabc);
			}
		} catch(Exception ex) {
			logger.error("filterHubs:: error {}", ex.getMessage());
		}
		return resp;
	}
		
	@GetMapping("/{hubCode}")
	public @ResponseBody ResponseWrapper getDetailByHubCode(
			@RequestHeader(value="ilogic-api-key") String apiKey,
			@PathVariable("hubCode") String hubCode) {
		ResponseWrapper resp = new ResponseWrapper(true);
		ExternalHubDetailWrapper data = externalHubService.getDetailByHubCode(hubCode);
		resp.setData(data);
		try {
			ExternalApiKey externalApiKey = externalApiKeyService.findByApiKey(apiKey);
			String mabc = this.externalPartnerApiService.getVnpostExtraParams(externalApiKey.getExtraParams(), hubCode, AuthConstant.PARTNER_VNPOST_EXTRA_PARAM_MABC);
			data.setMatinh(mabc);
		} catch(Exception ex) {
			logger.error("getDetailByHubCode:: hubCode {} - error {}", hubCode, ex.getMessage());
		}
		return resp;
	}
	
	@GetMapping("/{hubCode}/boxes/available")
	public @ResponseBody Object getAvailableBoxNum(
			@RequestHeader(value="ilogic-api-key") String apiKey,
			@PathVariable(name = "hubCode") String hubCode,
			@RequestParam(required = false) String format) {
		ResponseWrapper resp = new ResponseWrapper(true);
        Map<BoxSize, Integer> numberOfAvailableBoxes = boxService.getNumberOfAvailableBoxes("", hubCode);
        String customFormat = this.convertToPartnerFormat(numberOfAvailableBoxes, format);
        if(customFormat == null) {
            resp.setData(numberOfAvailableBoxes);
            return resp;
        } else {
            return customFormat;
        }
	}
	
    private String convertToPartnerFormat(Map<BoxSize, Integer> numberOfAvailableBoxes, String format) {
        String ret = null;
        if("oriflame".equals(format)) {
            int large = 0;
            if(numberOfAvailableBoxes.containsKey(BoxSize.B_LARGE)) {
                large = numberOfAvailableBoxes.get(BoxSize.B_LARGE);
            }
            int medium = 0;
            if(numberOfAvailableBoxes.containsKey(BoxSize.B_MEDIUM)) {
                medium = numberOfAvailableBoxes.get(BoxSize.B_MEDIUM);
            }
            int small = 0;
            if(numberOfAvailableBoxes.containsKey(BoxSize.B_SMALL)) {
                small = numberOfAvailableBoxes.get(BoxSize.B_SMALL);
            }
            ret = "Available box: \"Large:"+large+"\",\"Medium:"+medium+"\",\"Small:"+small+"\"";
        }
        return ret;
    }
    
    @GetMapping("/random")
	public @ResponseBody ResponseWrapper randomHub(
			@RequestHeader(value="ilogic-api-key") String apiKey) {
    	ExternalApiKey externalApiKey = externalApiKeyService.findByApiKey(apiKey);
    	List<String> autoHubCodes = externalApiKey.getAutoHubCodes();
    	String randomHubCode = this.randomHub(autoHubCodes);
    	ExternalHubDetailWrapper externalHubDetail = null;
    	if(randomHubCode != null) {
    		externalHubDetail = this.externalHubService.getDetailByHubCode(randomHubCode);
    	}

    	ResponseWrapper resp = null;
    	if(externalHubDetail != null) {
    		resp = new ResponseWrapper(true);
    		resp.setData(externalHubDetail);
    	} else {
    		resp = new ResponseWrapper(AuthConstant.ERR_HUB_NOTFOUND);
    	}
		return resp;
	}
    
    private String randomHub(List<String> hubCodes) {
    	Random rand = new Random();
    	int randomIndex = rand.nextInt(hubCodes.size());
        return hubCodes.get(randomIndex);
    }
    
    @GetMapping("/{hubCode}/notify-status")
	public @ResponseBody ResponseWrapper notifyHubStatus(
			@RequestHeader(value="ilogic-api-key") String apiKey,
			@PathVariable("hubCode") String hubCode,
			@RequestParam(required=false, defaultValue = "UPDATE_HUB") ExternalPartnerHubTriggerType triggerType,
			@RequestParam(required = false) List<String> hubCodes) {
		ResponseWrapper resp = new ResponseWrapper(true);
		ExternalApiKey externalApiKey = externalApiKeyService.findByApiKey(apiKey);
		logger.info("notifyHubStatus:: serviceId {} - hubCode {} - triggerType {}", 
				externalApiKey.getServiceId(), hubCode, triggerType);
		if(hubCodes != null && !hubCodes.isEmpty()) {
			Map<String, Object> ret = new HashMap<String, Object>();
			for(String hubCodeTemp : hubCodes) {
				ret.put(hubCodeTemp, this.externalPartnerApiService.notifyHubStatusApi(externalApiKey.getServiceId(), hubCodeTemp, triggerType));
			}
			resp.setData(ret);
		} else {
			resp.setData(this.externalPartnerApiService.notifyHubStatusApi(externalApiKey.getServiceId(), hubCode, triggerType));
		}
		return resp;
	}
}
