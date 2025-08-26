package com.ilogic.microservices.auth.service;

import java.util.ArrayList;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.ilogic.microservices.auth.model.BoxConfig;
import com.ilogic.microservices.auth.model.BoxConfigDetail;
import com.ilogic.microservices.auth.model.Hub;
import com.ilogic.microservices.auth.model.HubType;
import com.ilogic.microservices.auth.model.wrapper.HubDetailWrapper;
import com.ilogic.microservices.auth.repo.BoxConfigRepo;
import com.ilogic.microservices.auth.repo.HubRepo;

@Service
public class BoxConfigService {

	private static Logger logger = LoggerFactory.getLogger(BoxConfigService.class);

	@Autowired
	private HubService hubService;
	
	@Autowired
	private BoxConfigRepo boxConfigRepo;
	
	@Autowired
	private HubRepo hubRepo;
	
	public List<BoxConfig> boxConfigs() {
		return this.boxConfigRepo.findAll();
	}
	
	public BoxConfig boxConfigById(Long boxConfigId) {
		return this.boxConfigRepo.findOne(boxConfigId);
	}
	
	public BoxConfig addOrUpdateBoxConfig(BoxConfig boxConfig) {
		List<BoxConfigDetail> details = boxConfig.getBoxConfigDetails();
		for(BoxConfigDetail detail : details) {
			detail.setBoxConfig(boxConfig);
		}
		boxConfig = this.boxConfigRepo.save(boxConfig);
		return boxConfig;
	}
	
	public Boolean updateHubBoxConfig(Long boxConfigId, String[] hubCodes) {
		boolean result = true;
		BoxConfig boxConfig = this.boxConfigById(boxConfigId);
		if(boxConfig == null) {
			logger.warn("updateHubBoxConfig:: not found boxConfigId {}", boxConfigId);
			return null;
		}
		for(String hubCode : hubCodes) {
			Hub hub = this.hubService.findByHubCode(hubCode);
			if(hub != null) {
				List<BoxConfig> boxConfigs = hub.getBoxConfig();
				boxConfigs.clear();
				boxConfigs.add(boxConfig);
				this.hubRepo.save(hub);
			} else {
				result = false;
				logger.warn("updateHubBoxConfig:: not found hubCode {}", hubCode);
			}
		}
		return result;
	}
	
	public List<HubDetailWrapper> filterHubConfigs() {
		logger.info("filterHubConfigs");
		List<HubDetailWrapper> ret = new ArrayList<HubDetailWrapper>();
		List<Hub> autoHubs = this.hubRepo.findHub(HubType.HUB_AUTO);
		for(Hub hub : autoHubs) {
			HubDetailWrapper wrapper = new HubDetailWrapper(hub.getId(), hub.getCode(), hub.getHubType(), hub.getName(), hub.getImage(), hub.getPhone(),
					hub.getDescription(), hub.getLocation(), hub.getStartWorkingHour(), hub.getEndWorkingHour());
			wrapper.setHubRegion(hub.getHubRegion());
			List<BoxConfig> boxConfig = hub.getBoxConfig();
			if(boxConfig != null && !boxConfig.isEmpty()) {
				wrapper.setBoxConfigs(boxConfig.get(0).getBoxConfigDetails());
				ret.add(wrapper);
			}
		}
		return ret;
	}
}
