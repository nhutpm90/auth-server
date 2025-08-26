package com.ilogic.microservices.auth.api;

import java.lang.reflect.UndeclaredThrowableException;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

import com.ilogic.microservices.ResponseWrapper;
import com.ilogic.microservices.auth.model.BoxActionType;
import com.ilogic.microservices.auth.service.BoxService;
import com.ilogic.microservices.auth.service.BoxTokenService;
import com.ilogic.microservices.auth.service.exception.BoxException;

@RestController
@PreAuthorize("hasRole('ADMIN') or hasRole('LOCKER_MANAGER') or hasRole('LOG_MANAGER') or hasRole('OPERATION_MANAGER')")
@RequestMapping("/operation/box")
public class OperationBoxApi {
	
	@Autowired
	BoxTokenService boxTokenService;
	
	@Autowired
	BoxService boxService;
	
	/**
	 * return an info of a box_token based on a given order code
	 * 
	 * @param orderCode
	 * @return
	 */
	@GetMapping("/token")
	public @ResponseBody ResponseWrapper getBoxTokenByOrderCode(
			@RequestParam String orderCode,
			@RequestParam(defaultValue = "PICKUP") BoxActionType boxActionType) {
		ResponseWrapper resp = new ResponseWrapper(true);
		try {
			resp.setData(boxTokenService.getBoxTokenByOrderCode(orderCode, boxActionType));
		} catch (BoxException e) {
			resp.setError(e.getErrorCode());
		} catch (UndeclaredThrowableException e) {
			resp.setError(e.getUndeclaredThrowable().getMessage());
		}
		return resp;
	}
	
	@PostMapping("/status/{boxId}")
	public @ResponseBody ResponseWrapper saveBoxStatus(
			@PathVariable Long boxId,
			@RequestParam boolean active){
		ResponseWrapper resp = new ResponseWrapper(true);
		resp.setData(boxService.saveStatus(boxId, active));
		return resp;
	}
	
	@GetMapping("/token/history/{orderCode}")
	public @ResponseBody ResponseWrapper getBoxTokenByOrderCode(@PathVariable String orderCode) {
		ResponseWrapper resp = new ResponseWrapper(true);
		try {
			resp.setData(boxTokenService.getBoxTokenHistory(orderCode));
		} catch (BoxException e) {
			resp.setError(e.getErrorCode());
		} catch (UndeclaredThrowableException e) {
			resp.setError(e.getUndeclaredThrowable().getMessage());
		}
		return resp;
	}
}
