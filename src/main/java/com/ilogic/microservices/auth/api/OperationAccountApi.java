package com.ilogic.microservices.auth.api;

import java.util.Arrays;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.apache.commons.lang.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

import com.ilogic.microservices.ResponseWrapper;
import com.ilogic.microservices.auth.model.Account;
import com.ilogic.microservices.auth.model.Capacity;
import com.ilogic.microservices.auth.model.JobType;
import com.ilogic.microservices.auth.model.RelationshipType;
import com.ilogic.microservices.auth.model.Role;
import com.ilogic.microservices.auth.model.VehicleType;
import com.ilogic.microservices.auth.model.wrapper.HubAccountWrapper;
import com.ilogic.microservices.auth.model.wrapper.HubRegisterAccountWrapper;
import com.ilogic.microservices.auth.service.AccountService;
import com.ilogic.microservices.auth.service.DriverService;
import com.ilogic.microservices.auth.service.HubAccountService;
import com.ilogic.microservices.auth.service.exception.DriverNotFoundException;
import com.ilogic.microservices.auth.util.AuthConstant;

@RestController
@PreAuthorize("hasRole('HR_ADMIN') or hasRole('LOG_MANAGER') or hasRole('ADMIN') or hasRole('OPERATION_MANAGER') or hasRole('OPERATION_STAFF') or hasRole('CS_MANAGER') or hasRole('CS_STAFF')")
@RequestMapping("/operation/accounts")
public class OperationAccountApi {

	private static Logger logger = LoggerFactory.getLogger(OperationAccountApi.class);
	
	@Autowired
	private AccountService accountService;
	
	@Autowired
	private DriverService driverService;	
	
	@Autowired
	private HubAccountService hubAccountService;
	
	@GetMapping()
	public @ResponseBody ResponseWrapper getAccountList(
		@RequestParam(defaultValue = "0") int page, 
		@RequestParam(defaultValue = "50") int size,
		@RequestParam(required = false) String username,
		@RequestParam(required = false) Role role,
		@RequestParam(required = false) boolean kyc) {
		ResponseWrapper resp = new ResponseWrapper(true);		
		List<Account> acctPage = accountService.getAccountList(page, size, username, role, kyc);
		resp.setData(acctPage);
		return resp;
	}
	
	@GetMapping("/total")
	public @ResponseBody ResponseWrapper getTotal(
		@RequestParam(required = false) Role role) {
		ResponseWrapper resp = new ResponseWrapper(true);		
		Long count = accountService.getTotal(role);
		resp.setData(count);
		return resp;
	}
	
	@GetMapping("/{username}")
	public @ResponseBody ResponseWrapper getAccountInfo(@PathVariable String username) {
		ResponseWrapper resp = new ResponseWrapper(true);
		try {
			Account account = accountService.findAccountByUsername(username);
			Map<String, Object> data;
			if ((account.getRoles().contains(Role.ROLE_HUB_MANAGER)) 
			   || (account.getRoles().contains(Role.ROLE_HUB_STAFF))) {
				data = hubAccountService.findHubAccount(account);
			}
			if (account.getRoles().contains(Role.ROLE_DRIVER)
				|| account.getRoles().contains(Role.ROLE_DRIVER_STAFF)
				|| account.getRoles().contains(Role.ROLE_SHUTTLE_STAFF)
			    || account.getRoles().contains(Role.ROLE_LINEHAUL_STAFF)) {
				data = driverService.findDriver(account);
			} else {
				data = new HashMap<String, Object>();
				data.put(AuthConstant.ACCOUNT, account);				
			}			
			resp.setData(data);
		} catch (UsernameNotFoundException ex) {
			resp.setError(AuthConstant.ERR_USERNAME_NOTFOUND);
		}
		return resp;
	}	
	
	@PostMapping("/lock/{username}")
	public @ResponseBody ResponseWrapper lockAccount(@PathVariable String username,
			@RequestParam boolean locked,
			@RequestParam(required=false) String remark) {
		ResponseWrapper resp = new ResponseWrapper(true);
		try {
			Account account = accountService.lockAccount(username, locked, remark);
			resp.setData(account);
		} catch (UsernameNotFoundException ex) {
			resp.setError(AuthConstant.ERR_USERNAME_NOTFOUND);
		}
		return resp;
	}
	
	@PostMapping("/register")
	public @ResponseBody ResponseWrapper registerAccount(
		@RequestParam String username,
		@RequestParam(required = false) String fullName,
		@RequestParam(required = false) String phoneNumber,
		@RequestParam(required = false) String email,
		@RequestParam(defaultValue = "ROLE_USER") Role role,
		@RequestParam(required = false) boolean isEnabled,
		@RequestParam(required = false) String password,
		@RequestParam(required = false) List<String> workingZones) {
		ResponseWrapper resp = new ResponseWrapper(true);
		Account acct = accountService.registerAccount(				
				username, fullName, phoneNumber, email, 
				role, password, isEnabled, workingZones);
		if (acct == null) {
			resp.setError(AuthConstant.ERR_USERNAME_EXISTING);
		} else {
			resp.setData(acct);
		}
		return resp;
	}
	
	@PostMapping("/kyc")
	public @ResponseBody ResponseWrapper updateKyc(
		@RequestParam String username,
		@RequestParam(required = false) String imgKyc,
		@RequestParam(required = false) String pin,
		@RequestParam(required = false) String fullName,
		@RequestParam boolean verifiedKyc,
		@RequestParam(required = false) String note) {
		ResponseWrapper resp = new ResponseWrapper(true);
		Account acct = accountService.updateKyc(username, pin, fullName, imgKyc, 
				verifiedKyc, note);
		if (acct == null) {
			resp.setError(AuthConstant.ERR_ACCOUNT_NOTFOUND);
		} else {
			resp.setData(acct);
		}
		return resp;
	}
	
	@PostMapping
	public @ResponseBody ResponseWrapper updateAccount(
		@RequestParam String username,
		@RequestParam(required = false) String fullName,
		@RequestParam(required = false) String phoneNumber,
		@RequestParam(required = false) String email,
		@RequestParam(required = false) boolean isEnabled,
		@RequestParam(required = false) String password,
		@RequestParam(required = false) List<String> workingZones,
		@RequestParam(required = false) List<String> roles) {
		ResponseWrapper resp = new ResponseWrapper(true);
		Account acct = accountService.updateAccount(
				username, fullName, phoneNumber, email, 
				password, isEnabled, workingZones, roles);
		if (acct == null) {
			resp.setError(AuthConstant.ERR_ACCOUNT_NOTFOUND);
		} else {
			resp.setData(acct);
		}
		return resp;
	}
	
	@PostMapping("/role")
	public @ResponseBody ResponseWrapper changeRole(
			@RequestParam String username,
			@RequestParam Role role,
			@RequestParam boolean add,
			@RequestParam(required=false) String serviceId) {
		ResponseWrapper resp = new ResponseWrapper(true);
		try {
			Account account = accountService.changeRole(username, role, add, serviceId);
			resp.setData(account);
		} catch (UsernameNotFoundException ex) {
			resp.setError(AuthConstant.ERR_USERNAME_NOTFOUND);
		}
		return resp;
	}
	
	@PostMapping("/working/zone/{username}")
	public @ResponseBody ResponseWrapper updateWorkingZone(
			@PathVariable String username,
			@RequestParam List<String> zoneList) {
		ResponseWrapper resp = new ResponseWrapper(true);
		try {
			Account acct = accountService.updateWorkingZone(username, zoneList);
			resp.setData(acct);
		} catch (UsernameNotFoundException ex) {
			resp.setError(AuthConstant.ERR_USERNAME_NOTFOUND);
		}
		
		return resp;
	}
	
	@PostMapping("/working/hub/{username}")
	public @ResponseBody ResponseWrapper updateWorkingHub(
			@PathVariable String username,
			@RequestParam List<String> hubList) {
		ResponseWrapper resp = new ResponseWrapper(true);
		try {
			Account acct = accountService.updateWorkingHub(username, hubList);
			resp.setData(acct);
		} catch (UsernameNotFoundException ex) {
			resp.setError(AuthConstant.ERR_USERNAME_NOTFOUND);
		}
		
		return resp;
	}
	
	@PostMapping("/activate/{username}")
	public @ResponseBody ResponseWrapper enableAccount(@PathVariable String username,
			@RequestParam(required = false) String password,
			@RequestParam boolean enabled) {
		ResponseWrapper resp = new ResponseWrapper(true);
		try {
			Account acct = accountService.enableAccount(username, password, enabled);
			resp.setData(acct);
		} catch (UsernameNotFoundException ex) {
			resp.setError(AuthConstant.ERR_USERNAME_NOTFOUND);
		}
		
		return resp;
	}
	
	@PostMapping("/reviewed/{username}")
	public @ResponseBody ResponseWrapper reviewAccount(@PathVariable String username,
			@RequestParam boolean reviewed) {
		ResponseWrapper resp = new ResponseWrapper(true);
		try {
			Account acct = driverService.reviewAccount(username, reviewed);
			resp.setData(acct);
		} catch (UsernameNotFoundException ex) {
			resp.setError(AuthConstant.ERR_USERNAME_NOTFOUND);
		} catch (DriverNotFoundException dx) {
			resp.setError(dx.getErrorCode());
		}
		
		return resp;
	}
	
	@PostMapping("/driver/{username}")
	public @ResponseBody ResponseWrapper updateDriver(
		@PathVariable String username,
		@RequestParam(required = false) String imgProfile,
		@RequestParam String fullName,
		@RequestParam(required = false) String phoneNumber,
		@RequestParam(required = false) String email,
		@RequestParam(required = false) @DateTimeFormat(pattern="dd-MM-yyyy") Date dateOfBirth,
		@RequestParam(required = false, defaultValue = "J_STUDENT") JobType jobType,
		@RequestParam String pin,
		@RequestParam(required = false) String imgFrontPin,
		@RequestParam(required = false) String imgBackPin,
		@RequestParam(required = false) String imgFrontDrivingLicence,
		@RequestParam(required = false) String imgBackDrivingLicence,
		@RequestParam(required = false) String imgTttb,
		@RequestParam(defaultValue = "V_MOTO") VehicleType vehicleType,
		@RequestParam(required = false, defaultValue = "C_UPTO10KG") Capacity capacity,
		@RequestParam String plateNumber,
		@RequestParam(required = false) String imgFrontRegistrationCard,
		@RequestParam(required = false) String imgBackRegistrationCard,
		@RequestParam(required = false) String imgPlateNumber,
		@RequestParam(required = false) String imgVehicle,
		@RequestParam(required = false) String emergencyName,
		@RequestParam(required = false) String emergencyPhone,
		@RequestParam(required = false) RelationshipType emergencyRel,
		@RequestParam(required = false) String remark) {
		ResponseWrapper resp = new ResponseWrapper(true);
		
		Map<String, Object> drvInfo = driverService.saveDriver(username, imgProfile, fullName, 
				phoneNumber, email, dateOfBirth, 
				jobType, pin, 
				imgFrontPin, imgBackPin, imgFrontDrivingLicence, imgBackDrivingLicence, imgTttb,
				vehicleType, capacity, plateNumber, 
				imgFrontRegistrationCard, imgBackRegistrationCard, imgPlateNumber, imgVehicle,
				emergencyName, emergencyPhone, emergencyRel,
				remark);

		if (drvInfo == null) {
			resp.setError(AuthConstant.ERR_ACCOUNT_NOTFOUND);
		} else {
			resp.setData(drvInfo);
		}
		return resp;
	}
		
	@GetMapping("/filter/customers")
	public @ResponseBody ResponseWrapper filterCustomer(
			@RequestParam(defaultValue = "") String name,
			@RequestParam(defaultValue = "") String phone,
			@RequestParam(required = false) @DateTimeFormat(pattern = "dd-MM-yyyy") Date startTradingDate,
			@RequestParam(required = false) @DateTimeFormat(pattern = "dd-MM-yyyy") Date endTradingDate,
			@RequestParam(defaultValue = "0") int page, 
			@RequestParam(defaultValue = "50") int size
			){
		ResponseWrapper resp = new ResponseWrapper(true);
		try {
			resp.setData(accountService.filterCustomer(name, phone, startTradingDate, endTradingDate, page, size));
		}catch(Exception e) {
			logger.error(e.getMessage(),e);
			resp.setSuccess(false);
		}
		return resp;
	}

	@GetMapping("/filter/drivers")
	public @ResponseBody ResponseWrapper filterDrivers(
			@RequestParam(required = false, defaultValue="ROLE_DRIVER") Role role,
			@RequestParam(defaultValue = "") String driverCode,
			@RequestParam(required = false, defaultValue = "") String phoneNumber,
			@RequestParam(defaultValue = "0") int page, 
			@RequestParam(defaultValue = "50") int size) {
		ResponseWrapper resp = new ResponseWrapper(true);	
		List<Account> acctLst;
		if (!StringUtils.isEmpty(driverCode)) { 
			acctLst = driverService.filterAccountByDriverCode(driverCode, role, page, size);			
		} else {
			acctLst = accountService.getAccountList(page, size, phoneNumber, role, false);
		}
		resp.setData(acctLst);
		return resp;	
	}
	
	@GetMapping("/filter/staffs")
	public @ResponseBody ResponseWrapper filterStaffAccount(
			@RequestParam(required = false, defaultValue="ROLE_DRIVER_STAFF") Role role,
			@RequestParam(defaultValue = "") String staffCode,
			@RequestParam(required = false, defaultValue = "") String phoneNumber,
			@RequestParam(defaultValue = "0") int page, 
			@RequestParam(defaultValue = "50") int size) {
		ResponseWrapper resp = new ResponseWrapper(true);	
		List<Account> acctLst = accountService.filterStaffAccount(role, staffCode, phoneNumber, page, size);
		resp.setData(acctLst);
		return resp;	
	}
	
	@GetMapping("/filter/hubbers")
	public @ResponseBody ResponseWrapper filterHubbers(
			@RequestParam(required = false) String code,
			@RequestParam(required = false) String hubName,
			@RequestParam(required = false) String hubCode,
			@RequestParam(defaultValue = "0") int page, 
			@RequestParam(defaultValue = "50") int size) {
		ResponseWrapper resp = new ResponseWrapper(true);	
		List<HubAccountWrapper> acctLst = hubAccountService.filterHubbers(code, 
				hubName, hubCode, 
				page, size);
		resp.setData(acctLst);
		return resp;	
	}
	
	@PostMapping("/hubber")
	public ResponseWrapper registerHubAccount(
			@RequestParam String phoneNumber,
			@RequestParam String email,
			@RequestParam String fullName,
			@RequestParam(defaultValue="ROLE_HUB_STAFF") Role role, 
			@RequestParam Long hubId ) {
		ResponseWrapper result = new ResponseWrapper(true);
		try {
			HubRegisterAccountWrapper accountWrapper = 
					hubAccountService.registerAccount(
						phoneNumber, phoneNumber,
						email, fullName, role, hubId);
			result.setData(accountWrapper);
		} catch (Exception e) {
			result.setError(AuthConstant.ERR_HUB_ACCOUNT_UNDEFINE, Arrays.asList("Check log for more detail"));
		}
		return result;
	}

	@PostMapping("/hubber/{username}")
	public ResponseWrapper updateHubAccount(
			@PathVariable String username,
			@RequestParam(required = false) String password,
			@RequestParam(required = false) boolean enabled,
			@RequestParam String phoneNumber,
			@RequestParam String email,
			@RequestParam String fullName,
			@RequestParam(defaultValue="ROLE_HUB_STAFF") Role role, 
			@RequestParam Long hubId ) {
		ResponseWrapper result = new ResponseWrapper(true);
		HubAccountWrapper accountWrapper = 
				hubAccountService.updateHubAccount(
					username, password, enabled, phoneNumber,
					email, fullName, role, hubId);
		result.setData(accountWrapper);
		return result;
	}
	
	@GetMapping("/filter/staff")
	public ResponseWrapper findStaff(
			@RequestParam(defaultValue="ROLE_DRIVER_STAFF") Role role,
			@RequestParam String workingZone) {
		ResponseWrapper result = new ResponseWrapper(true);
		List<String> drvList = 
				accountService.filterStaffByWorkingZone(role, workingZone);
		result.setData(drvList);
		return result;
	}
	
	@PostMapping("/pwd/reset")
	public @ResponseBody ResponseWrapper setPassword(
		@RequestParam String username,
		@RequestParam String password) {	
		ResponseWrapper resp = new ResponseWrapper(true);
		try {
			Account acct = accountService.setPassword(username, password, "");
			resp.setData(acct);
		} catch (UsernameNotFoundException ex) {
			resp.setError(AuthConstant.ERR_USERNAME_NOTFOUND);
		}
		return resp;
	}
}