package com.ilogic.microservices.auth.service.external;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import javax.persistence.ElementCollection;
import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import javax.persistence.Query;
import javax.validation.constraints.NotNull;

import org.apache.commons.lang.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.google.gson.Gson;
import com.ilogic.microservices.auth.model.Hub;
import com.ilogic.microservices.auth.model.HubType;
import com.ilogic.microservices.auth.model.external.ExternalApiKey;
import com.ilogic.microservices.auth.model.external.ExternalPartnerHubProfile;
import com.ilogic.microservices.auth.model.external.ExternalStation;
import com.ilogic.microservices.auth.model.external.wrapper.ExternalHubDetailWrapper;
import com.ilogic.microservices.auth.model.external.wrapper.ExternalHubInfoWrapper;
import com.ilogic.microservices.auth.model.external.wrapper.ExternalHubProfileWrapper;
import com.ilogic.microservices.auth.repo.HubRepo;
import com.ilogic.microservices.auth.repo.externalapikey.ExternalPartnerHubProfileRepo;
import com.ilogic.microservices.auth.repo.externalapikey.ExternalStationRepo;
import com.ilogic.microservices.auth.util.AuthConstant;

@Service
public class ExternalHubService {
	// The logger
	private static Logger logger = LoggerFactory.getLogger(ExternalHubService.class);
	
	@PersistenceContext
	private EntityManager em;
	
	@Autowired
	HubRepo hubRepo;
	
	@Autowired
	ExternalStationRepo stationRepo;
	
	@Value("${live.minutes}")
	protected int liveMinutes;
	
	@Autowired
	private Gson gs;
	
	@Autowired
	private ExternalPartnerHubProfileRepo externalPartnerHubProfileRepo;
	
	public ExternalStation saveStation(
			String serviceId, String hubCode, String partnerHubName){
		if (StringUtils.isEmpty(partnerHubName)) {
			return null;
		}
		ExternalStation es = stationRepo.findByServiceIdAndHubCode(serviceId, hubCode);
		if (es == null) {
			es = new ExternalStation();
			es.setServiceId(serviceId);
			es.setHubCode(hubCode);
		}
		es.setPartnerHubName(partnerHubName);
		return stationRepo.save(es);
	}
	
	public List<ExternalStation> getStationMapping(String serviceId){
		return stationRepo.findByServiceId(serviceId);
	}		
	
	public String getStationName(String serviceId, String hubCode, String hubName){
		if (StringUtils.isEmpty(serviceId)) {
			return hubName;
		}
		if (StringUtils.isEmpty(hubCode)) {
			return hubName;
		}
		
		ExternalStation es = stationRepo.findByServiceIdAndHubCode(serviceId, hubCode);
		if ((es == null) || StringUtils.isEmpty(es.getPartnerHubName())) {
			return hubName;
		}
		
		return es.getPartnerHubName();
	}
	
	public ExternalHubDetailWrapper getDetailByHubCode(@NotNull String hubCode) {
		Hub hub = hubRepo.findHubByHubCode(hubCode);
		if (hub == null) {
			return null;
		}
		logger.info("Get hub detail {}", hubCode);
		return new ExternalHubDetailWrapper(hub);
	}
	
	public ExternalHubProfileWrapper hubProfileData(ExternalApiKey externalApiKey) {
		List<String> ownHubProfiles = externalApiKey.getOwnHubProfiles();
		List<String> ownHubs = this.getHubCodesFromProfiles(ownHubProfiles);
		
		List<String> partnerHubProfiles = externalApiKey.getPartnerHubProfiles();
		List<String> partnerHubs = this.getHubCodesFromProfiles(partnerHubProfiles);
		
		List<String> allHubs = new ArrayList<>();
		allHubs.addAll(ownHubs);
		allHubs.addAll(partnerHubs);
		Set<String> set = new HashSet<>(allHubs);
		allHubs.clear();
		allHubs.addAll(set);
		
		ExternalHubProfileWrapper ret = new ExternalHubProfileWrapper(
				ownHubProfiles, ownHubs, 
				partnerHubProfiles, partnerHubs, allHubs);
		
		logger.info("hubProfileData:: serviceId {} - ret {}", externalApiKey.getServiceId(), this.gs.toJson(ret));
		return ret;
	}
	
	private List<String> getHubCodesFromProfiles(List<String> profileCodes) {
		List<String> ret = new ArrayList<>();
		for(String profileCode : profileCodes) {
			ExternalPartnerHubProfile profile = this.externalPartnerHubProfileRepo.findByProfileCode(profileCode);
			logger.info("getHubCodesFromProfiles:: profileCode {} - profile {}", profileCode, this.gs.toJson(profile));
			if(profile != null && profile.getHubCodes() != null && !profile.getHubCodes().isEmpty()) {
				ret.addAll(profile.getHubCodes());
			}
		}
		
		Set<String> set = new HashSet<>(ret);
		ret.clear();
		ret.addAll(set);
		return ret;
	}
	
	public List<ExternalHubInfoWrapper> filterHubs(
			ExternalApiKey externalApiKey,
			HubType hubType,
			Boolean hubStatus,
			String province,
			Double lat, 
			Double lng,
			int page, 
			int size) {
		
		logger.info("filterHubs - hubType {} - hubStatus {} - province {} - lat {} - lng {} - page {} - size {}", 
				hubType, hubStatus, province, lat, lng, page, size);
		String cdPartnerHubType = "";
		String cdHubCodes = "";
		if(externalApiKey != null) {
			Boolean connectPartnerHub = externalApiKey.getConnectPartnerHub();
			logger.info("filterHubs:: connectPartnerHub {}", connectPartnerHub);
			if(connectPartnerHub != null && connectPartnerHub) {
				ExternalHubProfileWrapper hubProfileWrapper = this.hubProfileData(externalApiKey);
				List<String> autoHubCodes = hubProfileWrapper.getAllHubs();
				if(autoHubCodes != null && !autoHubCodes.isEmpty()) {
					cdHubCodes = " AND h.code in (";
					for(int i=0; i<autoHubCodes.size(); i++) {
						cdHubCodes += "\'"+autoHubCodes.get(i)+"\'";
						if(i < autoHubCodes.size() - 1) {
							// last item
							cdHubCodes += ",";
						}
					}
					cdHubCodes += ") ";
				}
				logger.info("filterHubs - externalApiKey:: serviceId {} - connectPartnerHub {} - cdHubCodes {} - cdPartnerHubType {}", 
						externalApiKey.getServiceId(), connectPartnerHub, cdHubCodes, cdPartnerHubType);
			} else {
				String autoHubType = externalApiKey.getAutoHubType();
				if(autoHubType != null && !AuthConstant.PARTNER_ALL_HUB.equals(autoHubType)) {
					cdPartnerHubType = " AND h.partner_hub = TRUE";
					List<String> autoHubCodes = externalApiKey.getAutoHubCodes();
					if(autoHubCodes != null && !autoHubCodes.isEmpty()) {
						cdHubCodes = " AND h.code in (";
						for(int i=0; i<autoHubCodes.size(); i++) {
							cdHubCodes += "\'"+autoHubCodes.get(i)+"\'";
							if(i < autoHubCodes.size() - 1) {
								// last item
								cdHubCodes += ",";
							}
						}
						cdHubCodes += ") ";
					}
					logger.info("filterHubs - externalApiKey:: serviceId {} - autoHubType {} - autoHubCodes {} - cdHubCodes {} - cdPartnerHubType {}", 
							externalApiKey.getServiceId(), autoHubType, this.gs.toJson(autoHubCodes), cdHubCodes, cdPartnerHubType);
				}
			}
			
		}
		
		String cdHubStatus = "";
		if (hubStatus != null) {
			cdHubStatus = " AND h.is_active = '" + hubStatus.toString() + "'";
		}		
		
		String cdHubType = "";
		if (hubType != null) {
			cdHubType = " AND h.hub_type = '" + hubType.name() + "'";
		}		
		String cdProvince = "";
		if (!StringUtils.isEmpty(province)){
			cdProvince = " AND l.level1 like '%" + province.trim() + "%'";
		}
		
		boolean nearbyChecking = (lat != null) && (lng != null);
		String calDistance = "";
		String orderBy = "";
		if (nearbyChecking) {
			calDistance = ", (((acos(sin((:lat*pi()/180)) * sin((l.lat*pi()/180)) + cos((:lat*pi()/180)) * cos((l.lat*pi()/180)) * cos(((:lng - l.lng)*pi()/180))))*180/pi())*60*1.1515*1.609344) as distance";
			orderBy = " ORDER BY t.distance ASC";
		}
		String paging = "";
		if ((page >=0) && (size > 0)) {
			paging = " LIMIT " + size + " OFFSET " + page * size;
		}

//		String queryStr = "SELECT t.positionType, t.hubType, t.code, t.name, t.address, t.level1, t.lat, t.lng, t.startTime, t.endTime, t.liveUpdated"
//				+ " FROM ( SELECT h.position_type as positionType, h.hub_type as hubType, h.code, h.name, l.address, l.level1, l.lat, l.lng" + calDistance + ", h.live_updated as liveUpdated, h.start_working_hour as startTime, h.end_working_hour as endTime"
//				+ "        FROM hub h, location l" 
//				+          " WHERE h.is_active = TRUE AND h.partner_hub = TRUE " 
//				+ 			cdHubType 
//				+ 			cdHubCodes
//				+          " AND h.location_id = l.id " + cdProvince + ") t"
//				+ orderBy + paging;
		
		String queryStr = "SELECT t.positionType, t.hubType, t.code, t.name, t.address, t.level1, t.lat, t.lng, t.startTime, t.endTime, t.liveUpdated, t.level2, t.placeName"
				+ " FROM ( SELECT h.position_type as positionType, h.hub_type as hubType, h.code, h.name, h.place_name as placeName, l.address, l.level1, l.level2, l.lat, l.lng" + calDistance + ", h.live_updated as liveUpdated, h.start_working_hour as startTime, h.end_working_hour as endTime"
				+ "        FROM hub h, location l" 
				+          " WHERE h.location_id = l.id"
				+ 			cdHubStatus 
				+ 			cdPartnerHubType
				+ 			cdHubCodes
				+ 			cdHubType 
				+           cdProvince + ") t"
				+ orderBy + paging;
		
		logger.info("nearbyHub - queryStr {}", queryStr);
		try {
			Query query = em.createNativeQuery(queryStr);
			if (nearbyChecking) {
				query.setParameter("lat", lat);
				query.setParameter("lng", lng);
			}

			logger.info("First result {} - max results {}", page * size, size );

			@SuppressWarnings("unchecked")
			List<Object[]> results = query.getResultList();
			logger.info("filterHubs - #results {}", (results != null ? results.size() : 0));
			return results.stream().map(record -> new ExternalHubInfoWrapper(record, this.liveMinutes)).collect(Collectors.toList());
		} catch (Exception e) {
			logger.error("Failed to filter hubs", e);
		}

		return null;
	}

}
