package com.ilogic.microservices.auth.api;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

import com.ilogic.microservices.ResponseWrapper;
import com.ilogic.microservices.auth.model.payment.BankType;
import com.ilogic.microservices.auth.service.payment.BankService;

@RestController
@PreAuthorize("hasRole('ADMIN') or hasRole('LOG_MANAGER') or hasRole('OPERATION_MANAGER') or hasRole('OPERATION_STAFF') or hasRole('CS_MANAGER') or hasRole('CS_STAFF')")
@RequestMapping("/operation/bank")
public class OperationBankApi {
	private static Logger logger = LoggerFactory.getLogger(OperationBankApi.class);
	
	@Autowired
	private BankService bankService;
		
    @PostMapping("/add")
	public @ResponseBody ResponseWrapper addBank(
			@RequestParam String name, 
			@RequestParam String code, 
			@RequestParam String logo, 
			@RequestParam(defaultValue="JOINT_STOCK_COMMERCIAL") BankType bankType) {
		ResponseWrapper resp = new ResponseWrapper(true);		
		resp.setData(bankService.addBank(name, code, logo, bankType));
		return resp;
	}
    
    @PostMapping("/{id}")
	public @ResponseBody ResponseWrapper updateBank(
			@PathVariable Long id,
			@RequestParam String name, 
			@RequestParam String code, 
			@RequestParam String logo, 
			@RequestParam(defaultValue="JOINT_STOCK_COMMERCIAL") BankType bankType) {
		ResponseWrapper resp = new ResponseWrapper(true);		
		resp.setData(bankService.updateBank(id, name, code, logo, bankType));
		return resp;
	}
}