package com.ilogic.microservices.auth.api;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

import com.ilogic.microservices.ResponseWrapper;
import com.ilogic.microservices.auth.model.bag.Bag;
import com.ilogic.microservices.auth.model.wrapper.OrderBagWrapper;
import com.ilogic.microservices.auth.service.bag.BagService;

@RestController
@PreAuthorize("hasRole('ADMIN') or hasRole('LOG_MANAGER') or hasRole('OPERATION_MANAGER') or hasRole('OPERATION_STAFF') or hasRole('CS_MANAGER') or hasRole('CS_STAFF')")
@RequestMapping("/operation/bag")
public class OperationBagApi {
	@Autowired
	private BagService bagService;

	@PostMapping()
	public @ResponseBody ResponseWrapper newBag(
			@RequestParam String bagCode,
			@RequestParam(required = false) String source,
			@RequestParam(required = false) String destination,
			@RequestParam(required = false) List<String> orders,
			@RequestParam(required = false) String note,
			@RequestParam(required = false, defaultValue = "") String serviceId) {
		ResponseWrapper resp = new ResponseWrapper(true);
		Bag bag = bagService.addOrUpdateBag(bagCode, 
				source, destination, orders, note, serviceId);
		resp.setData(bag);
		return resp;
	}
	
	@GetMapping()
	public @ResponseBody ResponseWrapper getBagInfo(
			@RequestParam String bagCode) {
		ResponseWrapper resp = new ResponseWrapper(true);
		Bag bag = bagService.getBagInfo(bagCode);
		resp.setData(bag);
		return resp;
	}
	
	@GetMapping("/distinctCode")
	public @ResponseBody ResponseWrapper getDistinctBagCode() {
		ResponseWrapper resp = new ResponseWrapper(true);
		resp.setData(bagService.getDistinctBagCode());
		return resp;
	}
		
	@GetMapping("/list")
	public @ResponseBody ResponseWrapper filterBag(
			@RequestParam(required = false) String text,
			@RequestParam(defaultValue = "0") int page, 
			@RequestParam(defaultValue = "50") int size) {
		ResponseWrapper resp = new ResponseWrapper(true);
		List<Bag> bagList = bagService.filterBag(text, page, size);
		resp.setData(bagList);
		return resp;
	}
	/**
	 * Filter SO/EO orders that current mile is same source & destination province code 
	 * @param srcProvinceCode
	 * @param desProvinceCode
	 * @param page
	 * @param size
	 * @return
	 */
	@GetMapping("/order")
	public @ResponseBody ResponseWrapper filterOrders(
			@RequestParam(required = false) String bagCode,
			@RequestParam(required = false) String srcProvinceCode,
			@RequestParam(required = false) String desProvinceCode,
			@RequestParam(required = false) String partner,
			@RequestParam(defaultValue = "0") int page, 
			@RequestParam(defaultValue = "50") int size) {
		ResponseWrapper resp = new ResponseWrapper(true);
		List<OrderBagWrapper> ordList = bagService.filterOrders(bagCode, srcProvinceCode, desProvinceCode, partner, page, size);
		resp.setData(ordList);
		return resp;
	}

	@PostMapping("/create3PLOrder")
	public @ResponseBody ResponseWrapper create3PLOrder(
			@RequestParam String bagCode) {
		ResponseWrapper resp = new ResponseWrapper(true);
		Bag bag = bagService.create3PLOrder(bagCode);
		resp.setData(bag);
		return resp;
	}
}