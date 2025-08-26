package com.ilogic.microservices.auth.api;

import java.security.Principal;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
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
import com.ilogic.microservices.auth.model.Role;
import com.ilogic.microservices.auth.model.payment.BankAccount;
import com.ilogic.microservices.auth.model.payment.PaymentMethod;
import com.ilogic.microservices.auth.model.wrapper.OtpWrapper;
import com.ilogic.microservices.auth.model.wrapper.RegisterAccountWrapper;
import com.ilogic.microservices.auth.partner.service.ExternalAccountService;
import com.ilogic.microservices.auth.service.AccountService;
import com.ilogic.microservices.auth.service.payment.BankService;
import com.ilogic.microservices.auth.util.AuthConstant;

@RestController
@RequestMapping("/account")
public class AccountApi {
	
	@Autowired
	private AccountService accountService;
	
	@Autowired
	private BankService bankService;
	
	@Autowired
	private ExternalAccountService externalAccountService;
	
	@RequestMapping("/user")
	public Principal user(Principal user) {
		return user;
	}
	
	@PreAuthorize("isFullyAuthenticated()")
	@PostMapping("/info")
	public @ResponseBody ResponseWrapper updateAccount(
		@RequestParam(required = false) String imgProfile,
		@RequestParam String fullName,
		@RequestParam String email,
		@RequestParam String phoneNumber,
		@RequestParam(required = false) String referralCode) {
		ResponseWrapper resp = new ResponseWrapper(true);
		Account acct = accountService.updateInfo(
				imgProfile, fullName, email, phoneNumber, referralCode);
		resp.setData(acct);
		return resp;
	}

	@PreAuthorize("isFullyAuthenticated()")
	@PostMapping("/kyc")
	public @ResponseBody ResponseWrapper updateKyc(
		@RequestParam(required=false) String pin,
		@RequestParam(required=false) String fullName,
		@RequestParam String imgKyc) {
		ResponseWrapper resp = new ResponseWrapper(true);
		Account acct = accountService.updateKyc(pin, fullName, imgKyc);
		if (acct.isVerifiedKyc()) {
			resp.setError(AuthConstant.ERR_KYC_APRROVED);
		} else {
			resp.setData(acct);
		}
		return resp;
	}
	
	@GetMapping("/existent")
	public @ResponseBody ResponseWrapper existentAccount(@RequestParam String phoneNumber) {
		ResponseWrapper resp = new ResponseWrapper(true);
		boolean existent = accountService.existentAccount(phoneNumber);
		if (!existent) {
			resp.setError(AuthConstant.ERR_ACCOUNT_NOTFOUND);
		} 
		return resp;
	}
	
	@PostMapping("/register")
	public @ResponseBody ResponseWrapper registerAccount(
		@RequestParam String phoneNumber,
		@RequestParam(defaultValue = "ROLE_USER") Role role) {
		ResponseWrapper resp = new ResponseWrapper(true);
		RegisterAccountWrapper acct = accountService.registerAccount(phoneNumber, role);
		if (acct == null) {
			resp.setError(AuthConstant.ERR_USERNAME_EXISTING);
		} else {
			resp.setData(acct);
		}
		return resp;
	}
	
	@PostMapping("/otp/verify")
	public @ResponseBody ResponseWrapper verifyOtp(
		@RequestParam String username,
		@RequestParam String otp) {	
		ResponseWrapper resp = new ResponseWrapper(true);
		try {
			boolean matched = accountService.verifyOtp(username, otp);
			resp.setData(matched);
		} catch (UsernameNotFoundException ex) {
			resp.setError(AuthConstant.ERR_USERNAME_NOTFOUND);
		}
		return resp;
	}
	
	@PostMapping("/pwd/set")
	public @ResponseBody ResponseWrapper setPassword(
		@RequestParam String username,
		@RequestParam String password,
		@RequestParam(required = false) String otp) {	
		ResponseWrapper resp = new ResponseWrapper(true);
		try {
			Account acct = accountService.setPassword(username, password, otp);
			if (acct == null) {
				resp.setError(AuthConstant.ERR_OTP_NOTMATCH);
			}
			resp.setData(acct);
		} catch (UsernameNotFoundException ex) {
			resp.setError(AuthConstant.ERR_USERNAME_NOTFOUND);
		}
		return resp;
	}
	
	@PreAuthorize("isFullyAuthenticated()")
	@PostMapping("/pwd/verify")
	public @ResponseBody ResponseWrapper verifyPassword(
		@RequestParam String password) {	
		ResponseWrapper resp = new ResponseWrapper(true);
		try {
			boolean matched = accountService.verifyPassword(password);
			resp.setData(matched);
		} catch (UsernameNotFoundException ex) {
			resp.setError(AuthConstant.ERR_USERNAME_NOTFOUND);
		}
		return resp;
	}
	
	@PostMapping("/pwd/change")
	public @ResponseBody ResponseWrapper changePassword(
		@RequestParam String username,
		@RequestParam String resetToken,
		@RequestParam String password) {	
		ResponseWrapper resp = new ResponseWrapper(true);
		try {
			String err = accountService.changePassword(username, resetToken, password);
			if (err != null) {
				resp.setError(err);
			}
		} catch (UsernameNotFoundException ex) {
			resp.setError(AuthConstant.ERR_USERNAME_NOTFOUND);
		}
		return resp;
	}
	
	@PreAuthorize("isFullyAuthenticated()")
	@PostMapping("/pwd/update")
	public @ResponseBody ResponseWrapper updatePassword(
		@RequestParam(required = false) String username,
		@RequestParam String currentPassword,
		@RequestParam String newPassword) {	
		ResponseWrapper resp = new ResponseWrapper(true);
		try {
			String err = accountService.updatePassword(username, currentPassword, newPassword);
			if (err != null) {
				resp.setError(err);
			}
		} catch (UsernameNotFoundException ex) {
			resp.setError(AuthConstant.ERR_ACCOUNT_NOTFOUND);
		}
		return resp;
	}
	
	@PreAuthorize("isFullyAuthenticated()")
	@PostMapping("/pwd/reset")
	public @ResponseBody ResponseWrapper updatePassword(
			@RequestParam String username,
			@RequestParam String newPassword) {	
		ResponseWrapper resp = new ResponseWrapper(true);
		try {
			String err = accountService.resetPassword(username, newPassword);
			if (err != null) {
				resp.setError(err);
			}
		} catch (UsernameNotFoundException ex) {
			resp.setError(AuthConstant.ERR_ACCOUNT_NOTFOUND);
		}
		return resp;
	}
	
	@PostMapping("/pwd/forgot")
	public @ResponseBody ResponseWrapper forgotPassword(
		@RequestParam String username,
		@RequestParam String email) {	
		ResponseWrapper resp = new ResponseWrapper(true);
		try {
			String err = accountService.forgotPassword(username, email);
			if (err != null) {
				resp.setError(err);
			}
		} catch (UsernameNotFoundException ex) {
			resp.setError(AuthConstant.ERR_USERNAME_NOTFOUND);
		}
		return resp;
	}
	
	@PostMapping("/otp/send")
	public @ResponseBody ResponseWrapper sendOtp(
		@RequestParam String phoneNumber) {	
		ResponseWrapper resp = new ResponseWrapper(true);
		try {
			OtpWrapper otp = accountService.resendOtp(phoneNumber);
			if (otp == null) {
				resp.setError(AuthConstant.ERR_OTP_EXCEEDRETRYLIMIT);
			} 
			else {
				resp.setData(otp);
			}
				
		} catch (UsernameNotFoundException ex){
			resp.setError(AuthConstant.ERR_ACCOUNT_NOTFOUND);
		}
		return resp;
	}
	
	@PreAuthorize("isFullyAuthenticated()")
	@GetMapping("/me")
	public @ResponseBody ResponseWrapper findMe(Principal principal) {
		ResponseWrapper resp = new ResponseWrapper(true);
		try {
			Account account = accountService.findMe();
			resp.setData(account);
		} catch (UsernameNotFoundException ex) {
			resp.setError(AuthConstant.ERR_USERNAME_NOTFOUND);
		}
		return resp;
	}
	
	@PreAuthorize("isFullyAuthenticated()")
	@GetMapping("/paymentMethods")
	public @ResponseBody ResponseWrapper getPaymentMethods() {
		ResponseWrapper resp = new ResponseWrapper(true);
		List<PaymentMethod> lst = accountService.getPaymentMethods();
		resp.setData(lst);
		return resp;
	}	
	
	@PreAuthorize("isFullyAuthenticated()")
	@GetMapping("/bank")
	public @ResponseBody ResponseWrapper getBankingInfo() {
		ResponseWrapper resp = new ResponseWrapper(true);	
		resp.setData(bankService.getBankingInfo());
		return resp;
	}
	
	@PreAuthorize("isFullyAuthenticated()")
	@PostMapping("/bank/add")
	public @ResponseBody ResponseWrapper addBankAccount(
			@RequestParam String bank,
			@RequestParam String branch,
			@RequestParam String holderName,
			@RequestParam String accountNumber) {
		ResponseWrapper resp = new ResponseWrapper(true);	
		BankAccount bi = bankService.addBankAccount(bank, branch, holderName, accountNumber);
		resp.setData(bi);
		return resp;
	}
	@PreAuthorize("isFullyAuthenticated()")
	@PostMapping("/bank/default/{id}")
	public @ResponseBody ResponseWrapper defaultBankAccount(
			@PathVariable Long id) {
		ResponseWrapper resp = new ResponseWrapper(true);	
		BankAccount bi = bankService.defaultBankAccount(id);
		if (bi == null) {
			resp.setError(AuthConstant.ERR_NO_ENTITY);
		} else {
			resp.setData(bi);
		}
		return resp;
	}
	@PreAuthorize("isFullyAuthenticated()")
	@PostMapping("/bank/{id}")
	public @ResponseBody ResponseWrapper updateBankAccount(
			@PathVariable Long id,
			@RequestParam String bank,
			@RequestParam String branch,
			@RequestParam String holderName,
			@RequestParam String accountNumber) {
		ResponseWrapper resp = new ResponseWrapper(true);	
		BankAccount bi = bankService.updateBankAccount(id, bank, branch, holderName, accountNumber);
		if (bi == null) {
			resp.setError(AuthConstant.ERR_NO_ENTITY);
		} else {
			resp.setData(bi);
		}
		return resp;
	}
	
	@PreAuthorize("isFullyAuthenticated()")
	@PostMapping("/bank/remove/{id}")
	public @ResponseBody ResponseWrapper removeBankAccount(@PathVariable Long id) {
		ResponseWrapper resp = new ResponseWrapper(true);	
		BankAccount bi = bankService.removeBankAccount(id);
		if (bi == null) {
			resp.setError(AuthConstant.ERR_NO_ENTITY);
		} 
		return resp;
	}
	
	
	@PreAuthorize("isFullyAuthenticated()")
	@GetMapping("/partner/staff")
	public @ResponseBody ResponseWrapper isPartnerStaff() {
		ResponseWrapper resp = new ResponseWrapper(true);	
		resp.setData(accountService.isPartnerStaff());
		return resp;
	}
	
	@PreAuthorize("isFullyAuthenticated()")
	@GetMapping("/partner/hub")
	public @ResponseBody ResponseWrapper getPartnerHub() {
		ResponseWrapper resp = new ResponseWrapper(true);	
		resp.setData(accountService.getPartnerHubs());
		return resp;
	}
}