package com.ilogic.microservices.auth.api;

import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

import com.ilogic.microservices.ResponseWrapper;
import com.ilogic.microservices.auth.model.common.SortingOption;
import com.ilogic.microservices.auth.model.payment.BankAccount;
import com.ilogic.microservices.auth.model.seller.ControlScheduleType;
import com.ilogic.microservices.auth.model.seller.ReturnScheduleType;
import com.ilogic.microservices.auth.model.seller.Seller;
import com.ilogic.microservices.auth.model.seller.Warehouse;
import com.ilogic.microservices.auth.model.wrapper.SellerOrderWrapper;
import com.ilogic.microservices.auth.service.exception.SellerException;
import com.ilogic.microservices.auth.service.seller.CustomerService;
import com.ilogic.microservices.auth.service.seller.OrderService;
import com.ilogic.microservices.auth.service.seller.SellerService;
import com.ilogic.microservices.auth.util.AuthConstant;
import com.ilogic.microservices.model.order.OrderType;

@RestController
@RequestMapping("/seller")
public class SellerApi {
	
	@Autowired
	SellerService sellerService;
	
	@Autowired
	CustomerService customerService;
	
	@Autowired
	OrderService orderService;
	
	@PostMapping("/register")
	public @ResponseBody ResponseWrapper registerSeller(
			@RequestParam String username,
			@RequestParam String password,
			@RequestParam String name, // shop name
			@RequestParam String phoneNumber,
			@RequestParam String email){
		ResponseWrapper resp = new ResponseWrapper(true);	
		try {
			resp.setData(this.sellerService.registerSeller(
					username, password, 
					name, phoneNumber, email));
		} catch (SellerException sex){
			resp.setError(sex.getErrorCode());
		}
		return resp;
	}
	
	@PreAuthorize("hasRole('ADMIN') or hasRole('LOG_MANAGER') or hasRole('OPERATION_MANAGER') or hasRole('OPERATION_STAFF')")
	@PostMapping("/approve/{username}")
	public @ResponseBody ResponseWrapper approveSeller(
			@PathVariable String username){
		ResponseWrapper resp = new ResponseWrapper(true);	
		try {
			resp.setData(this.sellerService.approveSeller(username));
		} catch (SellerException sex){
			resp.setError(sex.getErrorCode());
		}
		return resp;
	}
	
	@PreAuthorize("hasRole('ADMIN') or hasRole('LOG_MANAGER') or hasRole('OPERATION_MANAGER') or hasRole('OPERATION_STAFF')")
	@GetMapping("/info/{sellerCode}")
	public @ResponseBody ResponseWrapper getSellerInfo(
			@PathVariable String sellerCode){
		ResponseWrapper resp = new ResponseWrapper(true);		
		Map<String, Object> data = this.sellerService.getSellerAccountInfo(sellerCode);
		if (data == null) {
			resp.setError(AuthConstant.ERR_NO_ENTITY);
		} else {
			resp.setData(data);
		}
		return resp;
	}
	
	
	@PreAuthorize("hasRole('ADMIN') or hasRole('SELLER')")
	@PostMapping
	public @ResponseBody ResponseWrapper saveSellerInfo(
			@RequestParam String username,
			@RequestParam(required = false) String password,
			@RequestParam String name, // shop name
			@RequestParam String phoneNumber,
			@RequestParam String email,
			@RequestParam ControlScheduleType controlSchedule,
			@RequestParam ReturnScheduleType innerCityReturnSchedule,
			@RequestParam ReturnScheduleType innerZoneReturnSchedule, 
			@RequestParam ReturnScheduleType interZoneReturnSchedule){
		ResponseWrapper resp = new ResponseWrapper(true);	
		try {
			resp.setData(this.sellerService.saveSellerInfo(username, password, 
					name, phoneNumber, email, 
					controlSchedule, 
					innerCityReturnSchedule, innerZoneReturnSchedule, interZoneReturnSchedule));
		} catch (SellerException sex){
			resp.setError(sex.getErrorCode());
		}
		return resp;
	}	
	
	@PreAuthorize("hasRole('ADMIN') or hasRole('SELLER')")
	@PostMapping("/{sellerCode}")
	public @ResponseBody ResponseWrapper saveSellerInfo(
			@PathVariable String sellerCode,
			@RequestParam ControlScheduleType controlSchedule,
			@RequestParam ReturnScheduleType innerCityReturnSchedule,
			@RequestParam ReturnScheduleType innerZoneReturnSchedule, 
			@RequestParam ReturnScheduleType interZoneReturnSchedule){
		ResponseWrapper resp = new ResponseWrapper(true);		
		Seller seller = this.sellerService.saveSellerInfo(sellerCode,
				controlSchedule, 
				innerCityReturnSchedule, innerZoneReturnSchedule, interZoneReturnSchedule);
		if (seller == null) {
			resp.setError(AuthConstant.ERR_NO_ENTITY);
		} else {
			resp.setData(seller);
		}
		return resp;
	}
	
	@PreAuthorize("hasRole('ADMIN') or hasRole('SELLER')")
	@PostMapping("/bankInfo/{id}")
	public @ResponseBody ResponseWrapper bankAccountInfo(
			@PathVariable Long id,
			@RequestBody List<BankAccount> bankInfo){
		ResponseWrapper resp = new ResponseWrapper(true);		
		try {
			resp.setData(this.sellerService.setBankAccountInfo(id, bankInfo));
		} catch (SellerException sex){
			resp.setError(sex.getErrorCode());
		}
		return resp;
	}
	
	@PreAuthorize("hasRole('ADMIN') or hasRole('SELLER')")
	@PostMapping("/bankInfo/{sellerCode}/add")
	public @ResponseBody ResponseWrapper addBankInfo(
			@PathVariable String sellerCode,
			@RequestBody BankAccount bankInfo){
		ResponseWrapper resp = new ResponseWrapper(true);		
		try {
			resp.setData(this.sellerService.addBankInfo(sellerCode, bankInfo));
		} catch (SellerException sex){
			resp.setError(sex.getErrorCode());
		}
		return resp;
	}
	
	@PreAuthorize("hasRole('ADMIN') or hasRole('SELLER')")
	@PostMapping("/bankInfo/{sellerCode}/remove")
	public @ResponseBody ResponseWrapper removeBankInfo(
			@PathVariable String sellerCode,
			@RequestBody BankAccount bankInfo){
		ResponseWrapper resp = new ResponseWrapper(true);		
		try {
			resp.setData(this.sellerService.removeBankInfo(sellerCode, bankInfo));
		} catch (SellerException sex){
			resp.setError(sex.getErrorCode());
		}
		return resp;
	}	

	@PreAuthorize("hasRole('ADMIN') or hasRole('SELLER')")
	@PostMapping("/warehouse/{id}")
	public @ResponseBody ResponseWrapper warehouseInfo(
			@PathVariable Long id,
			@RequestBody List<Warehouse> warehouse){
		ResponseWrapper resp = new ResponseWrapper(true);		
		try {
			resp.setData(this.sellerService.setWarehouseInfo(id, warehouse));
		} catch (SellerException sex){
			resp.setError(sex.getErrorCode());
		}
		return resp;
	}
	
	@PreAuthorize("hasRole('ADMIN') or hasRole('SELLER')")
	@PostMapping("/warehouse/{sellerCode}/add")
	public @ResponseBody ResponseWrapper addWarehouseInfo(
			@PathVariable String sellerCode,
			@RequestBody Warehouse warehouse){
		ResponseWrapper resp = new ResponseWrapper(true);		
		try {
			resp.setData(this.sellerService.addWarehouseInfo(sellerCode, warehouse));
		} catch (SellerException sex){
			resp.setError(sex.getErrorCode());
		}
		return resp;
	}
	
	@PreAuthorize("hasRole('ADMIN') or hasRole('SELLER')")
	@PostMapping("/warehouse/{sellerCode}/remove")
	public @ResponseBody ResponseWrapper removeWarehouseInfo(
			@PathVariable String sellerCode,
			@RequestBody Warehouse warehouse){
		ResponseWrapper resp = new ResponseWrapper(true);		
		try {
			resp.setData(this.sellerService.removeWarehouseInfo(sellerCode, warehouse));
		} catch (SellerException sex){
			resp.setError(sex.getErrorCode());
		}
		return resp;
	}

	@PreAuthorize("hasRole('SELLER')")
	@GetMapping("/me")
	public @ResponseBody ResponseWrapper getMe(){
		ResponseWrapper resp = new ResponseWrapper(true);	
		try {
			resp.setData(this.sellerService.getMe());
		} catch (UsernameNotFoundException uex) {
			resp.setError(AuthConstant.ERR_NO_ENTITY);
		}
		return resp;
	}
	
	@PreAuthorize("hasRole('SELLER') or hasRole('ADMIN')")
	@GetMapping("/customer/{id}")
	public @ResponseBody ResponseWrapper filterCustomer(
			@PathVariable Long id,
			@RequestParam(required = false) String keyword,
			@RequestParam(required = false) SortingOption sortingOption,
			@RequestParam(defaultValue = "0") int page, 
			@RequestParam(defaultValue = "50") int size){
		ResponseWrapper resp = new ResponseWrapper(true);	
		resp.setData(this.customerService.filterCustomer(id, keyword, 
				sortingOption, page, size));
		return resp;
	}
	
	@PreAuthorize("hasRole('ADMIN')")
	@GetMapping("/customer/add/{id}")
	public @ResponseBody ResponseWrapper addCustomer(
			@PathVariable Long id,
			@RequestParam String name,
			@RequestParam String phoneNumber, 
			@RequestParam String address){
		ResponseWrapper resp = new ResponseWrapper(true);	
		resp.setData(this.customerService.save(id, name, phoneNumber, address));
		return resp;
	}
	
	@PreAuthorize("hasRole('SELLER') or hasRole('ADMIN')")
	@GetMapping("/order/{username}")
	public @ResponseBody ResponseWrapper filterOrder(
			@PathVariable String username,
			@RequestParam(required = false) OrderType orderType,
			@RequestParam(required = false) String keyword,
			@RequestParam(required = false) String statusKeyword,
			@RequestParam(required = false) SortingOption sortingOption,
			@RequestParam(defaultValue = "0") int page, 
			@RequestParam(defaultValue = "50") int size){
		ResponseWrapper resp = new ResponseWrapper(true);	
		resp.setData(this.orderService.filterOrder(username, orderType, 
				keyword, statusKeyword,
				sortingOption, page, size));
		return resp;
	}
	
	@PreAuthorize("hasRole('ADMIN') or hasRole('SELLER')")
	@PostMapping("/order/{username}")
	public @ResponseBody ResponseWrapper submitOrders(
			@PathVariable String username,
			@RequestBody List<SellerOrderWrapper> orderList){
		ResponseWrapper resp = new ResponseWrapper(true);		
		List<SellerOrderWrapper> failedOrders = this.orderService.submitOrders(username, orderList);
		if (failedOrders.size() > 0) {
			resp.setSuccess(false);
			resp.setData(failedOrders);
		}
		return resp;
	}
}
