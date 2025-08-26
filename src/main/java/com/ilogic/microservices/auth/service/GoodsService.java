package com.ilogic.microservices.auth.service;

import java.util.ArrayList;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.ilogic.microservices.auth.api.ExternalApi;
import com.ilogic.microservices.auth.model.external.ExternalApiKey;
import com.ilogic.microservices.auth.model.order.GoodsCategory;
import com.ilogic.microservices.auth.model.order.GoodsGroup;
import com.ilogic.microservices.auth.model.wrapper.GoodsWrapper;
import com.ilogic.microservices.auth.service.externalapikey.ExternalApiKeyService;

@Service
public class GoodsService {
	
	private static Logger logger = LoggerFactory.getLogger(GoodsService.class);
	
	private final String ICON_URI = "/";
	
	@Autowired
	private ExternalApiKeyService externalApiKeyService;
	
	public List<GoodsWrapper> getGoodsCategories() {
		List<GoodsWrapper> lst = new ArrayList<GoodsWrapper>();		
		for (GoodsCategory cat: GoodsCategory.values()) {
			GoodsWrapper catWrapper = new GoodsWrapper();
			catWrapper.setCategory(cat);
			String iconURI = ICON_URI + cat.toString().toLowerCase() + ".png";
			catWrapper.setIcon(iconURI);
			//logger.info("Icon URI of {} is {}", cat.toString(), iconURI);
			
			lst.add(catWrapper);
		}
		
		return lst;
	}
	
	public List<GoodsWrapper> getGoodsCategories(String apiKey) {
		List<GoodsWrapper> ret = this.getGoodsCategories();
		ExternalApiKey externalApiKey = externalApiKeyService.findByApiKey(apiKey);
		if(externalApiKey != null) {
			List<String> goodsConfigs = externalApiKey.getGoodsCategories();
			logger.info("getGoodsCategories:: serviceId {} - goodsConfigs {}", 
					externalApiKey.getServiceId(), goodsConfigs);
			if(goodsConfigs != null && !goodsConfigs.isEmpty()) {
				List<GoodsWrapper> partnerGoods = new ArrayList<>();
				for(String goods : goodsConfigs) {
					for(GoodsWrapper wrapper : ret) {
						logger.info("getGoodsCategories:: serviceId {} - goodsConfigs {} - checking {} - {}", 
								externalApiKey.getServiceId(), goodsConfigs, wrapper.getCategory().toString(), goods);
						if(goods.equals(wrapper.getCategory().toString())) {
							partnerGoods.add(wrapper);
							break;
						}
					}
				}
				ret = partnerGoods;
			}
		}
		return ret;
	}
	
	/**
	 * Get Goods group based on category of goods
	 * 
	 * @param goodsCat
	 * @return
	 */
	public GoodsGroup getGoodsGroup(GoodsCategory goodsCat) {
		GoodsGroup ret = GoodsGroup.NORMAL;
		switch (goodsCat) {
		case FASHION:
		case ELECTRONIC:
		case COSMETIC:
		case FOOD:
		//case FMCG:
		case DOCUMENT:
		case HANDLE_WITH_CARE:
		//case TOY:
		case GIFT:
			ret = GoodsGroup.NORMAL;
			break;
		case HOUSING:
		//case OTHERS:
			ret = GoodsGroup.BULKY;
			break;
		default:
			break;
		}

		return ret;
	}
}
