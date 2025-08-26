package com.ilogic.microservices.auth.service.externalorder;

import java.util.ArrayList;
import java.util.List;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.google.gson.Gson;
import com.ilogic.microservices.auth.model.external.ExternalApiKey;
import com.ilogic.microservices.auth.model.external.ExternalOrderStatusMapping;
import com.ilogic.microservices.auth.model.external.wrapper.ExternalOrderStatusMappingWrapper;
import com.ilogic.microservices.auth.repo.externalapikey.ExternalApiKeyRepo;
import com.ilogic.microservices.auth.repo.externalorder.ExternalOrderStatusMappingRepo;
import com.ilogic.microservices.auth.service.externalapikey.ExternalApiKeyService;
import com.ilogic.microservices.model.order.OrderStatus;

@Service
public class ExternalOrderStatusMappingService {
	
	// The logger
	private static Logger logger = LoggerFactory.getLogger(ExternalOrderStatusMappingService.class);

	@PersistenceContext
	private EntityManager em;
	
	@Autowired
	private Gson gs;

	@Autowired
	ExternalApiKeyRepo externalApiKeyRepo;
	
	@Autowired
	private ExternalOrderStatusMappingRepo externalOrderStatusMappingRepo;
	
	@Autowired
	private ExternalApiKeyService externalApiKeyService;
	
	@Autowired
	private ExternalOrderBookingService externalOrderBookingService;
	
	public boolean createExternalOrderStatusMapping(String serviceId, List<ExternalOrderStatusMapping> statuses) {
		boolean result = false;
		try {
			logger.info("createExternalOrderStatusMapping:: serviceId {} - statuses {}", 
					serviceId, this.gs.toJson(statuses));
			ExternalApiKey externalApiKey = externalApiKeyService.findByServiceId(serviceId);
			if(externalApiKey == null) {
				result = false;
				logger.warn("createExternalOrderStatusMapping:: not found serviceId {}", serviceId);
			} else {
				for(ExternalOrderStatusMapping mapping : statuses) {
					mapping.setExternalApiKey(externalApiKey);
					externalApiKey.getStatusMapping().add(mapping);
				}
				this.externalApiKeyRepo.save(externalApiKey);
				result = true;
			}
		} catch(Exception ex) {
			logger.error("createExternalOrderStatusMapping:: ex {}", ex.getMessage());
		}
		return result;
	}
	
	public List<ExternalOrderStatusMapping> filterExternalOrderStatusMapping(String serviceId) {
		logger.info("filterExternalOrderStatusMapping - serviceId {}", serviceId);
		List<ExternalOrderStatusMapping> ret = new ArrayList<ExternalOrderStatusMapping>();
		ExternalApiKey externalApiKey = externalApiKeyService.findByServiceId(serviceId);
		if (externalApiKey != null) {
			ret = externalApiKey.getStatusMapping();
		}
		return ret;
	}
	
	public boolean removeAllOrderStatusMapping(String serviceId) {
		boolean result = false;
		try {
			logger.info("removeAllOrderStatusMapping - serviceId {}", serviceId);
			ExternalApiKey externalApiKey = externalApiKeyService.findByServiceId(serviceId);
			if(externalApiKey != null) {
				List<ExternalOrderStatusMapping> statuses = externalApiKey.getStatusMapping();
				statuses.clear();
				
				this.externalApiKeyRepo.save(externalApiKey);
				result = true;
			}
		} catch(Exception ex) {
			logger.error("removeAllOrderStatusMapping:: ex {}", ex.getMessage());
		}
		return result;
	}
	
	public boolean removeOrderStatusMapping(String serviceId, Long id) {
		boolean result = false;
		try {
			logger.info("removeOrderStatusMapping - serviceId {} - id {}", serviceId, id);
			ExternalApiKey externalApiKey = externalApiKeyService.findByServiceId(serviceId);
			if(externalApiKey != null) {
				List<ExternalOrderStatusMapping> statuses = externalApiKey.getStatusMapping();
				int deletedItemIdx = -1;
				for(int i=0; i<statuses.size(); i++) {
					ExternalOrderStatusMapping status = statuses.get(i);
					logger.info("removeOrderStatusMapping - checking serviceId {} - statusId {} - ilogicStatus {}", 
							serviceId, status.getId(), status.getFromStatus());
					if(status.getId() == id.longValue()) { 
						deletedItemIdx = i;
						logger.info("removeOrderStatusMapping - found statusId {} - deletedItemIdx {}", status.getId(), deletedItemIdx);
						break;
					}
				}
				if(deletedItemIdx != -1) {
					logger.info("removeOrderStatusMapping - before remove item - status size {}", statuses.size());
					statuses.remove(deletedItemIdx);
					logger.info("removeOrderStatusMapping - after remove item - status size {}", statuses.size());
					this.externalApiKeyRepo.save(externalApiKey);
					result = true;
				}
			}
		} catch(Exception ex) {
			logger.error("removeOrderStatusMapping:: ex {}", ex.getMessage());
		}
		return result;
	}
	
	public ExternalOrderStatusMappingWrapper mapExternalOrderStatus(
			String orderCode, OrderStatus orderStatus,
			List<ExternalOrderStatusMapping> statuses) {	
		ExternalOrderStatusMappingWrapper ret = null;
		try {
			logger.info("B2CPD-1681:: mapExternalOrderStatus:: orderCode {} - orderStatus {} - mappingStatuses size {}", 
					orderCode, orderStatus, statuses.size());
			
			for(ExternalOrderStatusMapping status : statuses) {
				OrderStatus fromStatus = status.getFromStatus();				
				if(fromStatus != null && orderStatus.toString().equalsIgnoreCase(fromStatus.toString())) {
					ret = new ExternalOrderStatusMappingWrapper(status);
					logger.info("B2CPD-1681:: mapExternalOrderStatus:: orderCode {} - mappingStatus {}", 
							orderCode, this.gs.toJson(ret));
					break;
				}
			}
		} catch(Exception ex) {
			ret = null;
			logger.info("B2CPD-1681:: mapExternalOrderStatus:: orderCode {} - error {}", orderCode, ex.getMessage());
		}
		return ret;
	}
}
