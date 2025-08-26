package com.ilogic.microservices.auth.api;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

import com.ilogic.microservices.ResponseWrapper;
import com.ilogic.microservices.auth.model.wrapper.GoodsWrapper;
import com.ilogic.microservices.auth.service.GoodsService;

@RestController
@RequestMapping("/goods")
public class GoodsApi {

	@Autowired
	private GoodsService goodsService;
	
	@PreAuthorize("isFullyAuthenticated()")
	@GetMapping("/categories")
	public @ResponseBody ResponseWrapper getGoodCategories(){
		ResponseWrapper resp = new ResponseWrapper(true);		
		List<GoodsWrapper> lst = this.goodsService.getGoodsCategories();
		resp.setData(lst);
		return resp;
	}	
}