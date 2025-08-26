package com.ilogic.microservices.auth.api;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

import com.ilogic.microservices.ResponseWrapper;
import com.ilogic.microservices.auth.model.BoxConfig;
import com.ilogic.microservices.auth.service.BoxConfigService;

@RestController
@RequestMapping("/box-config")
public class BoxConfigApi {

	private static Logger logger = LoggerFactory.getLogger(BoxConfigApi.class);

	@Autowired
	private BoxConfigService boxConfigService;
	
	@GetMapping("/filter")
	public @ResponseBody ResponseWrapper boxConfigs() {
		ResponseWrapper resp = new ResponseWrapper(true);
		resp.setData(this.boxConfigService.boxConfigs());
		return resp;
	}
	
	@GetMapping("/{id}")
	public @ResponseBody ResponseWrapper boxConfigById(@PathVariable Long id) {
		ResponseWrapper resp = new ResponseWrapper(true);
		resp.setData(this.boxConfigService.boxConfigById(id));
		return resp;
	}
	
	@PostMapping("/add")
	public @ResponseBody ResponseWrapper addOrUpdateBoxConfig(@RequestBody BoxConfig boxConfig) {
		ResponseWrapper resp = new ResponseWrapper(true);
		resp.setData(boxConfigService.addOrUpdateBoxConfig(boxConfig));
		return resp;
	}
	
	@PostMapping("/hub/update")
	public @ResponseBody ResponseWrapper updateHubBoxConfig(
			@RequestParam Long boxConfigId,
			@RequestParam String[] hubCodes) {
		ResponseWrapper resp = new ResponseWrapper(true);
		resp.setData(boxConfigService.updateHubBoxConfig(boxConfigId, hubCodes));
		return resp;
	}
	
	@GetMapping("/hub/filter")
	public @ResponseBody ResponseWrapper filterHubBoxConfig() {
		ResponseWrapper resp = new ResponseWrapper(true);
		resp.setData(boxConfigService.filterHubConfigs());
		return resp;
	}
	
	public static void main(String[] args) {
	for(int i=6324;i<=6500;i++) {
		System.out.println(i);
	}
	}
}