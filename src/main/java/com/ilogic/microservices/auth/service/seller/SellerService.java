package com.ilogic.microservices.auth.service.seller;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import com.ilogic.microservices.auth.model.Account;
import com.ilogic.microservices.auth.model.AccountStatus;
import com.ilogic.microservices.auth.model.Role;
import com.ilogic.microservices.auth.model.payment.BankAccount;
import com.ilogic.microservices.auth.model.seller.ControlScheduleType;
import com.ilogic.microservices.auth.model.seller.ReturnScheduleType;
import com.ilogic.microservices.auth.model.seller.Seller;
import com.ilogic.microservices.auth.model.seller.Warehouse;
import com.ilogic.microservices.auth.model.wrapper.AccountWrapper;
import com.ilogic.microservices.auth.repo.AccountRepo;
import com.ilogic.microservices.auth.repo.seller.SellerRepo;
import com.ilogic.microservices.auth.service.AccountService;
import com.ilogic.microservices.auth.service.KeyService;
import com.ilogic.microservices.auth.service.exception.SellerException;
import com.ilogic.microservices.auth.util.AuthConstant;
import com.ilogic.microservices.auth.util.SecurityUtil;

@Service
public class SellerService {
	// The logger
	private static Logger logger = LoggerFactory.getLogger(SellerService.class);
	
	@Autowired
	SellerRepo sellerRepo;
	
	@Autowired
	AccountRepo accountRepo;
	
	@Autowired
	AccountService accountService;
	
	@Autowired
	PasswordEncoder passwordEncoder;
		
	@Autowired
	KeyService keyService;	
	
	@Autowired
	WarehouseService warehouseService;	
	
	public Map<String, Object> registerSeller(
			String username,
			String password,
			String name, // shop name
			String phoneNumber,
			String email) throws SellerException {
		logger.info("registerSeller - username: {} ", username);
		Optional<Account> account = accountRepo.findByUsername(username);
		if (account.isPresent()) {
			throw new SellerException(AuthConstant.ERR_USERNAME_EXISTING);
		}
		Account acct = new Account(username, Role.ROLE_SELLER);	
		acct = accountService.defaultPaymentMethods(acct);
		acct = accountService.waitingForReview(acct, Role.ROLE_SELLER);
		acct = this.setAccountInfo(acct, password, name, phoneNumber, email);		
		acct.setEnabled(true);
		acct = accountRepo.save(acct);
		
		Seller seller = new Seller();
		seller.setId(acct.getId());
		seller.setCode(this.generateSellerCode());
    	seller = sellerRepo.save(seller);
		return this.wrapSellerAccount(acct, seller);
	}
	
	public Account approveSeller(String username) throws SellerException{
		logger.info("approveSeller - username: {} ", username);
		Optional<Account> account = accountRepo.findByUsername(username);
		if (!account.isPresent()) {
			throw new SellerException(AuthConstant.ERR_USERNAME_NOTFOUND);
		}
		Account acct = account.get();
		if (!acct.containRole(Role.ROLE_SELLER)){
			throw new SellerException(AuthConstant.ERR_ROLE_INVALID);
		}
		// Enable B2B payment method
		acct = accountService.b2b(acct);
		acct.setAccountStatus(AccountStatus.ONLINE);
		return accountRepo.save(acct);
	}
	
	public Map<String, Object> saveSellerInfo(
			String username,
			String password,
			String name, // shop name
			String phoneNumber,
			String email,
			ControlScheduleType controlSchedule,
			ReturnScheduleType innerCityReturnSchedule,
			ReturnScheduleType innerZoneReturnSchedule, 
			ReturnScheduleType interZoneReturnSchedule) throws SellerException{
		Optional<Account> account = accountRepo.findByUsername(username);
		if (!account.isPresent()) {
			throw new SellerException(AuthConstant.ERR_ACCOUNT_NOTFOUND);
		} 
		Account acct = account.get();
		if (!acct.containRole(Role.ROLE_SELLER)){
			acct.addRole(Role.ROLE_SELLER);
		}
		acct = this.setAccountInfo(acct, password, name, phoneNumber, email);
    	acct = accountRepo.save(acct);
    	
    	// Seller info
    	Seller seller = sellerRepo.findOne(acct.getId());
    	if (seller == null) {
    		seller = new Seller();
    		seller.setId(acct.getId());
    		seller.setCode(this.generateSellerCode());
    	}
    	seller = this.setSchedule(seller, controlSchedule, 
				innerCityReturnSchedule, innerZoneReturnSchedule, interZoneReturnSchedule); 	
    	seller = sellerRepo.save(seller);
		return this.wrapSellerAccount(acct, seller);
	}
	public Seller saveSellerInfo(
			String sellerCode,
			ControlScheduleType controlSchedule,
			ReturnScheduleType innerCityReturnSchedule,
			ReturnScheduleType innerZoneReturnSchedule, 
			ReturnScheduleType interZoneReturnSchedule) {
		Seller seller = this.getSellerInfo(sellerCode);
		if (seller == null) {
			return null;
		}
		seller = this.setSchedule(seller, controlSchedule, 
				innerCityReturnSchedule, innerZoneReturnSchedule, interZoneReturnSchedule);
    	return sellerRepo.save(seller);
	}
	private Account setAccountInfo(Account acct, 
			String password,
			String name, // shop name
			String phoneNumber,
			String email){
		if (!StringUtils.isEmpty(password)) {
			acct.setPassword(passwordEncoder.encode(password));
		}
		acct.setFullName(name);
		acct.setPhoneNumber(phoneNumber);
		acct.setEmail(email);  
    	acct.setUpdatedBy(SecurityUtil.getCurrentUserName());    	
    	return acct;
	}
	
	private Map<String, Object> wrapSellerAccount(Account account, Seller seller){
		Map<String, Object> ret = new HashMap<String, Object>();
    	ret.put(AuthConstant.ACCOUNT, new AccountWrapper(account));
    	ret.put(AuthConstant.SELLER, seller);
		return ret;
	}	
	private Seller setSchedule(
			Seller seller,
			ControlScheduleType controlSchedule,
			ReturnScheduleType innerCityReturnSchedule,
			ReturnScheduleType innerZoneReturnSchedule, 
			ReturnScheduleType interZoneReturnSchedule){
		seller.setControlSchedule(controlSchedule);
    	seller.setInnerCityReturnSchedule(innerCityReturnSchedule);
    	seller.setInnerZoneReturnSchedule(innerZoneReturnSchedule);
    	seller.setInterZoneReturnSchedule(interZoneReturnSchedule);  
    	return seller;
	}
	
	public Map<String, Object> getSellerAccountInfo(String sellerCode) {
		logger.info("getSellerAccountInfo - Seller code: {} ", sellerCode);
		if (StringUtils.isEmpty(sellerCode)) {
			return null;
		}
		Seller seller = sellerRepo.findByCode(sellerCode);
		if (seller == null) {
			return null;
		}
		Account acct = accountRepo.findOne(seller.getId());
		return this.wrapSellerAccount(acct, seller);
	}
	
	public Map<String, Object> getMe() throws UsernameNotFoundException{
		Account acct = accountService.findMe();
		Seller seller = sellerRepo.findOne(acct.getId());
		return this.wrapSellerAccount(acct, seller);
	}
	
	private Seller getSellerInfo(String sellerCode) {
		logger.info("getSellerInfo - Seller code: {} ", sellerCode);
		if (StringUtils.isEmpty(sellerCode)) {
			return null;
		}
		return sellerRepo.findByCode(sellerCode);
	}
		
	public List<BankAccount> getBankInfo(String sellerCode) 
			throws SellerException {
		logger.info("getBankInfo - Seller code: {} ", sellerCode);
		Seller seller = this.getSellerInfo(sellerCode);
		if (seller == null) {
			throw new SellerException(AuthConstant.ERR_NO_ENTITY);
		}		
		Account acct = accountRepo.findOne(seller.getId());
		return acct.getBankingInfo();
	}
	
	public List<BankAccount> addBankInfo(String sellerCode, BankAccount bankInfo) 
			throws SellerException {
		logger.info("addBankInfo - Seller code: {} - Bank account ID: {} - Bank: {} - Branch: {} - Holder name: {} - Account no: {}", 
				bankInfo.getId(), bankInfo.getBank(), bankInfo.getBranch(),
				bankInfo.getHolderName(), bankInfo.getAccountNumber());
		Seller seller = this.getSellerInfo(sellerCode);
		if (seller == null) {
			throw new SellerException(AuthConstant.ERR_NO_ENTITY);
		}		
		bankInfo = this.saveBankInfo(bankInfo);
		return accountService.addBankInfo(seller.getId(), bankInfo);
	}
	
	public List<BankAccount> removeBankInfo(String sellerCode, BankAccount bankInfo) 
			throws SellerException {
		Seller seller = this.getSellerInfo(sellerCode);
		if (seller == null) {
			throw new SellerException(AuthConstant.ERR_NO_ENTITY);
		}		
		return accountService.removeBankInfo(seller.getId(), bankInfo);
	}
	
	public BankAccount saveBankInfo(BankAccount bankInfo) 
			throws SellerException {
		logger.info("SaveBankInfo - Bank account ID: {} - Bank: {} - Branch: {} - Holder name: {} - Account no: {}", 
				bankInfo.getId(), bankInfo.getBank(), bankInfo.getBranch(),
				bankInfo.getHolderName(), bankInfo.getAccountNumber());
		return accountService.saveBankInfo(bankInfo);
	}
	
	public List<BankAccount> setBankAccountInfo(Long id, List<BankAccount> bankAccount) 
			throws SellerException {
		logger.info("setBankAccountInfo - Account ID: {} - #bankAccount: {}", 
				id, bankAccount.size());		
		Account acct = accountRepo.findOne(id);
    	if (acct == null) {
    		throw new SellerException(AuthConstant.ERR_NO_ENTITY);
    	}
    	List<BankAccount> ret = new ArrayList<BankAccount>();
    	for (BankAccount ba : bankAccount) {
    		ba = this.saveBankInfo(ba);
    		ret.add(ba);
    	}
    	acct.setBankingInfo(ret);
		acct = accountRepo.save(acct);
		return acct.getBankingInfo();
	}
	
	public List<Warehouse> getWarehouseInfo(String sellerCode) 
			throws SellerException {
		logger.info("getWarehouseInfo - Seller code: {}", sellerCode);
		Seller seller = this.getSellerInfo(sellerCode);
		if (seller == null) {
			throw new SellerException(AuthConstant.ERR_NO_ENTITY);
		}				
		return seller.getWarehouse();
	}
	
	public List<Warehouse> addWarehouseInfo(String sellerCode, Warehouse warehouse) 
			throws SellerException {
		logger.info("addWarehouseInfo - Seller code: {} - Warehouse ID: {} - Name: {} - Phone no: {} - Address: {}", 
				sellerCode, 
				warehouse.getId(), 
				warehouse.getContact().getName(), warehouse.getContact().getPhoneNumber(),
				warehouse.getLocation().getAddress());
		Seller seller = this.getSellerInfo(sellerCode);
		if (seller == null) {
			throw new SellerException(AuthConstant.ERR_NO_ENTITY);
		}		
		warehouse = warehouseService.save(warehouse);
		seller.addWarehouse(warehouse);	
		seller = sellerRepo.save(seller);
		return seller.getWarehouse();
	}
	
	public List<Warehouse> removeWarehouseInfo(String sellerCode, Warehouse warehouse) 
			throws SellerException {
		logger.info("removeWarehouseInfo - Seller code: {} - Warehouse ID: {}", 
				sellerCode, warehouse.getId());				
		Seller seller = this.getSellerInfo(sellerCode);
		if (seller == null) {
			throw new SellerException(AuthConstant.ERR_NO_ENTITY);
		}		
		seller.removeWarehouse(warehouse);
		seller = sellerRepo.save(seller);
		return seller.getWarehouse();
	}
	
	public Warehouse saveWarehouseInfo(Warehouse warehouse) 
			throws SellerException {
		logger.info("saveWarehouseInfo - Warehouse ID: {} - Name: {} - Phone no: {} - Address: {}", 
				warehouse.getId(), 
				warehouse.getContact().getName(), warehouse.getContact().getPhoneNumber(),
				warehouse.getLocation().getAddress());
		return warehouseService.save(warehouse);
	}
	
	public List<Warehouse> setWarehouseInfo(Long id, List<Warehouse> warehouse) 
			throws SellerException {
		logger.info("setWarehouseInfo - ID: {} - #warehouse: {}", 
				id, warehouse.size());		
		Seller seller = sellerRepo.findOne(id);
    	if (seller == null) {
    		throw new SellerException(AuthConstant.ERR_NO_ENTITY);
    	}
    	List<Warehouse> ret = new ArrayList<Warehouse>();
    	for (Warehouse wh : warehouse) {
    		wh = this.saveWarehouseInfo(wh);
    		ret.add(wh);
    		logger.info("warehouse ID: {} - Contact ID: {} - Name: {} - Phone no: {} - Location ID: {} - Address: {} - Lat {} - Lng {}", 
    				wh.getId(), 
    				wh.getContact().getId(), wh.getContact().getName(), wh.getContact().getPhoneNumber(),
    				wh.getLocation().getId(), wh.getLocation().getAddress(), wh.getLocation().getLat(), wh.getLocation().getLng());
    	}
		seller.setWarehouse(ret);
		seller = sellerRepo.save(seller);
		return seller.getWarehouse();
	}
	
	private String generateSellerCode(){
		Long no = sellerRepo.nextSellerNumber(AuthConstant.SELLER_KEYCODE.length() + 1, AuthConstant.SELLER_KEYCODE);
		return keyService.generateCode(AuthConstant.SELLER_KEYCODE, no);
	}
}
