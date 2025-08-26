package com.ilogic.microservices.auth.api;

import java.util.Arrays;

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
import com.ilogic.microservices.auth.model.Role;
import com.ilogic.microservices.auth.model.wrapper.HubRegisterAccountWrapper;
import com.ilogic.microservices.auth.model.wrapper.OtpWrapper;
import com.ilogic.microservices.auth.service.HubAccountService;
import com.ilogic.microservices.auth.service.exception.HubException;
import com.ilogic.microservices.auth.util.AuthConstant;

@RestController
@RequestMapping("/hub/account")
public class HubAccountApi {

	@Autowired
	HubAccountService hubAccountService;	
	
	@PostMapping("/{hubId}")
	@PreAuthorize("isFullyAuthenticated()")
	public ResponseWrapper registerHubAccount(@PathVariable("hubId") Long hubId , @RequestParam(required = false, defaultValue = "") String phoneNumber,
			@RequestParam(required = true) String email,
			@RequestParam(required = false, defaultValue = "") String fullName,
			@RequestParam(required = true) Role role) {
		ResponseWrapper result = new ResponseWrapper(true);
		try {
			HubRegisterAccountWrapper accountWrapper = hubAccountService.registerAccount(phoneNumber, phoneNumber,
					email, fullName, role, hubId);
			result.setData(accountWrapper);

		} catch(HubException e) {
			result.setError(e.getErrorCode());
		}
		return result;
	}

	@GetMapping("/activate")
	public ResponseWrapper activeAccount(@RequestParam("a") String activateToken) {
		ResponseWrapper result = new ResponseWrapper(true);
		boolean isActivated = hubAccountService.activateAccount(activateToken);
		if (isActivated == false) {
			result.setError(AuthConstant.ERR_HUB_ACTIVATE_ACCOUNT_EXPIRED);
		}
		return result;
	}
	
	@GetMapping("/info")
	public ResponseWrapper getHubAccountInfo(@RequestParam("username") String username) {
		ResponseWrapper result = new ResponseWrapper(true);
		try {
			result.setData(hubAccountService.getHubAccountByUsername(username));
		}catch(Exception e) {
			result.setError(AuthConstant.ERR_USERNAME_NOTFOUND, Arrays.asList("This account is not existed or not a hub account"));
		}
		return result;
	}

	@PostMapping("/otp/send")
	@PreAuthorize("isFullyAuthenticated()")
	public @ResponseBody ResponseWrapper sendOtp(@RequestParam String phoneNumber) {
		ResponseWrapper resp = new ResponseWrapper(true);
		try {
			OtpWrapper otp = hubAccountService.resendOtp(phoneNumber);
			if (otp == null) {
				resp.setError(AuthConstant.ERR_OTP_EXCEEDRETRYLIMIT);
			} else {
				resp.setData(otp);
			}
		} catch (Exception ex) {
			resp.setError(AuthConstant.ERR_HUB_ERR_ACCOUNT_NOTFOUND_OR_NOT_ACTIVATE);
		}
		return resp;
	}

	@PostMapping("/otp/verify")
	@PreAuthorize("isFullyAuthenticated()")
	public @ResponseBody ResponseWrapper verifyOtp(@RequestParam String username, @RequestParam String otp) {
		ResponseWrapper resp = new ResponseWrapper(true);
		try {
			boolean matched = hubAccountService.verifyOtp(username, otp);
			resp.setData(matched);
		} catch (Exception ex) {
			resp.setError(AuthConstant.ERR_HUB_ERR_ACCOUNT_NOTFOUND_OR_NOT_ACTIVATE);
		}
		return resp;
	}

	

}
