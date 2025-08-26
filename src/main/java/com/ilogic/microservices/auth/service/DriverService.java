package com.ilogic.microservices.auth.service;

import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.apache.commons.lang.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import com.ilogic.microservices.auth.model.Account;
import com.ilogic.microservices.auth.model.AccountStatus;
import com.ilogic.microservices.auth.model.Capacity;
import com.ilogic.microservices.auth.model.Driver;
import com.ilogic.microservices.auth.model.JobType;
import com.ilogic.microservices.auth.model.RelationshipType;
import com.ilogic.microservices.auth.model.Role;
import com.ilogic.microservices.auth.model.Vehicle;
import com.ilogic.microservices.auth.model.VehicleType;
import com.ilogic.microservices.auth.model.wrapper.DriverWrapper;
import com.ilogic.microservices.auth.repo.AccountRepo;
import com.ilogic.microservices.auth.repo.DriverRepo;
import com.ilogic.microservices.auth.repo.VehicleRepo;
import com.ilogic.microservices.auth.repo.order.OrderBookingRepo;
import com.ilogic.microservices.auth.service.exception.DriverNotFoundException;
import com.ilogic.microservices.auth.util.AuthConstant;
import com.ilogic.microservices.auth.util.SecurityUtil;
import com.ilogic.microservices.model.order.OrderType;

@Service
public class DriverService {
	// The logger
	private static Logger logger = LoggerFactory
			.getLogger(DriverService.class);
	
	@Autowired
	private KeyService keyService;

	@Autowired
	private AccountService accountService;
	
	@Autowired
	private AccountRepo accountRepo;
	
	@Autowired
	private DriverRepo driverRepo;
	
	@Autowired
	private VehicleRepo vehicleRepo;
	
	@Autowired
	private OrderBookingRepo orderRepo;
	
	public Account getAccountByDriverCode(String driverCode) {
		Driver drv = driverRepo.findByDriverCode(driverCode);
		if (drv == null) {
			return null;
		}
		return accountRepo.findOne(drv.getId());
	}
	
	public List<Account> filterAccountByDriverCode(String driverCode,
			Role role,
			int page, int size) {
		PageRequest pageRequest = new PageRequest(page, size,
				Sort.Direction.DESC, "id");
		List<Driver> drvLst = driverRepo.filterByDriverCode(driverCode, pageRequest);
		List<Account> acctLst = new ArrayList<Account>();
		if (drvLst != null) {
			for (Driver drv : drvLst) {
				Account acct = accountRepo.findOne(drv.getId());
				if ((role == null) || 
				   ((role != null) && (acct.containRole(role)))) { 
					acctLst.add(acct);
				}
			}
		}		
		return acctLst;
	}
	
	public DriverWrapper getDriverInfo(String username) {
		try {
			Account acct = accountService.findAccountByUsername(username);
			Driver drv = driverRepo.findOne(acct.getId());
			Vehicle vec = null;
			if (drv != null) {
				vec = vehicleRepo.findOne(drv.getVehicleId());				
			}			
			return DriverWrapper.wrapDriverInfo(acct, drv, vec);			
		} catch (UsernameNotFoundException nfEx) {
			logger.error("Not found account of this driver {}", username, nfEx);
		} catch (Exception e) {
			logger.error("Failed to get driver info", e);
		}
		return null;
	}
	
	public Map<String, Object> findDriver(String username) {
		try {
			Account acct = accountService.findAccountByUsername(username);
			return findDriver(acct);		
		} catch (UsernameNotFoundException nfEx) {
			logger.error("Not found account of this driver {}", username, nfEx);
		} catch (Exception e) {
			logger.error("Failed to get driver info", e);
		}
		
		return null;
	}
	
	public Map<String, Object> findDriver(Account acct) {
		try {
			Driver drv = driverRepo.findOne(acct.getId());
			Vehicle vec = null;
			if (drv != null) {
				vec = vehicleRepo.findOne(drv.getVehicleId());
			}			
			return wrapDriverInfo(acct, drv, vec);		
		} catch (UsernameNotFoundException nfEx) {
			logger.error("Not found account of this driver {}", acct.getUsername(), nfEx);
		} catch (Exception e) {
			logger.error("Failed to get driver info", e);
		}		
		return null;
	}	
	
	public Map<String, Object> findMe() {
		String username = SecurityUtil.getCurrentUserName();
		return findDriver(username);		
	}
	
	public Map<String, Object> saveDriver(
			 String username,
			 String imgProfile,
			 String fullName,
			 String phoneNumber,
			 String email,
			 Date dateOfBirth,
			 JobType jobType,
			 String pin,
			 String imgFrontPin,
			 String imgBackPin,
			 String imgFrontDrivingLicence,
			 String imgBackDrivingLicence,
			 String imgTttb,
			 VehicleType vehicleType,
			 Capacity capacity,
			 String plateNumber,
			 String imgFrontRegistrationCard,
			 String imgBackRegistrationCard,
			 String imgPlateNumber,
			 String imgVehicle,
			 String emergencyName,
			 String emergencyPhone,
			 RelationshipType emergencyRel,
			 String remark) {
		try {
			Account acct = accountService.findAccountByUsername(username);
			acct.setFullName(fullName);
			if (imgProfile != null) {
				acct.setImgProfile(imgProfile);
			}
			if (phoneNumber != null) {
				acct.setPhoneNumber(phoneNumber);
			}
			if (email != null) {
				acct.setEmail(email);
			}			
			if (remark != null) {
				acct.setRemark(remark);
			}
			acct.setPin(pin);			
			
			Driver drv = driverRepo.findOne(acct.getId());
			if (drv == null) { 
				drv = new Driver();
				drv.setId(acct.getId());
			} 
			// Driver info
			generateCode(acct, drv);
			acct.setUpdatedBy(SecurityUtil.getCurrentUserName());
			acct = accountService.save(acct);

			drv.setDateOfBirth(dateOfBirth);
			drv.setJobType(jobType);
			drv.setPin(pin);
			if (imgFrontPin != null) {
				drv.setImgFrontPin(imgFrontPin);
			}
			if (imgBackPin != null) {
				drv.setImgBackPin(imgBackPin);
			}
			if (imgFrontDrivingLicence != null) {
				drv.setImgFrontDrivingLicence(imgFrontDrivingLicence);
			}
			if (imgBackDrivingLicence != null) {
				drv.setImgBackDrivingLicence(imgBackDrivingLicence);
			}
			if (imgTttb != null) {
				drv.setImgTttb(imgTttb);
			}
			// Vehicle info
			Vehicle vec = null;
			Long vecId = drv.getVehicleId();
			if (vecId != null) {
				vec = vehicleRepo.findOne(vecId);
			}
			if (vec == null) {
				vec = new Vehicle();
			} 
			vec.setVehicleType(vehicleType);
			vec.setCapacity(capacity);
			vec.setPlateNumber(plateNumber);
			if (imgFrontRegistrationCard != null) {
				vec.setImgFrontRegistrationCard(imgFrontRegistrationCard);
			}
			if (imgBackRegistrationCard != null) {
				vec.setImgBackRegistrationCard(imgBackRegistrationCard);
			}
			if (imgPlateNumber != null) {
				vec.setImgPlateNumber(imgPlateNumber);
			}
			if (imgVehicle != null) {
				vec.setImgVehicle(imgVehicle);
			}

			// Save/update data
			vec = vehicleRepo.save(vec);
			drv.setVehicleId(vec.getId());
			
			if (emergencyName != null) {
				drv.setEmergencyName(emergencyName);
			}
			if (emergencyPhone != null) {
				drv.setEmergencyPhone(emergencyPhone);
			}
			if (emergencyRel != null) {
				drv.setEmergencyRelationship(emergencyRel);
			}			
			
			drv = driverRepo.save(drv);	
			//logger.info("Vehicle {}", vec);
			//logger.info("Driver {}", drv);
			// Driver wrapper
			return wrapDriverInfo(acct, drv, vec);
		} catch (UsernameNotFoundException nfEx) {
			logger.error("Not found account of this driver {}", username, nfEx);
		} catch (Exception e) {
			logger.error("Failed to save driver info", e);
		}
		
		return null;	
	}
	
	private void generateCode(Account acct, Driver drv){
		if (!StringUtils.isEmpty(acct.getStaffCode())) {
			drv.setDriverCode(acct.getStaffCode());
		} else {
			String staffCode = keyService.generateStaffCode();
			acct.setStaffCode(staffCode);
			drv.setDriverCode(staffCode);
		}
	}
		
	public Map<String, Object> saveInfo(
			 String imgProfile,
			 String fullName,
			 String phoneNumber,
			 String email,
			 Date dateOfBirth,
			 JobType jobType,
			 String pin,
			 String imgFrontPin,
			 String imgBackPin,
			 String imgFrontDrivingLicence,
			 String imgBackDrivingLicence,
			 VehicleType vehicleType,
			 Capacity capacity,
			 String plateNumber,
			 String imgFrontRegistrationCard,
			 String imgBackRegistrationCard,
			 String imgPlateNumber,
			 String imgVehicle) {
		String username = SecurityUtil.getCurrentUserName();
		return this.saveDriver(username, imgProfile, fullName, 
				phoneNumber, email,
				dateOfBirth, jobType, pin,
				imgFrontPin, imgBackPin, imgFrontDrivingLicence, imgBackDrivingLicence, null,
				vehicleType, capacity, plateNumber, 
				imgFrontRegistrationCard, imgBackRegistrationCard, imgPlateNumber, imgVehicle,
				null, null, null, null);
	}
	
	private Map<String, Object> wrapDriverInfo(Account account, 
			Driver driver, Vehicle vehicle){
		Map<String, Object> ret = new HashMap<String, Object>();
		ret.put(AuthConstant.ACCOUNT, account);
		if (driver != null) {
			ret.put(AuthConstant.DRIVER, driver);
		}
		if (vehicle != null) {
			ret.put(AuthConstant.VEHICLE, vehicle);
		}
		
		return ret;
	}
	
	public void readyToDrive() {
		accountService.online();
	}
	
	public void unavailable(){
		accountService.offline();
	}
	
	public String filterDispatchingDrivers(
			OrderType orderType,
			List<String> driverList,
			Long totalFee,
			Long codAmount){
		// Filter iLogic driver 
		logger.info("Filter dispatching drivers - hold amount {}", totalFee + codAmount);
		List<Account> drvList = accountRepo.findDriver(
				driverList, 
				Role.ROLE_DRIVER_STAFF,
				Role.ROLE_DRIVER,
				AccountStatus.ONLINE, 
				totalFee + codAmount);
		if (drvList == null) {
			return "";
		}
		List<String> retList = new ArrayList<String>();
		// Begin - [B2CPD-578] - Added Ordertype.EXTERNAL_FO - 25/10/2018
		if (OrderType.getFOTypes().contains(orderType)) {
			// Driver doesn't have any FO order in status Accepted, With driver, In delivery, Delivery fail
			for (Account drv : drvList) {
				if (drv.isiLogicDriver()) {
					logger.info("Dispatching to iLogic driver {}", drv.getUsername());
					retList.add(drv.getUsername());
				} else {
					long count = orderRepo.countFOOrdersByShipper(drv.getUsername(), OrderType.getFOTypes());
					if (count == 0) {
						logger.info("Dispatching to shared-eco driver {} - #in-process orders {}", drv.getUsername(), count);
						retList.add(drv.getUsername());
					}
				}
			}		
		} else {
			retList = drvList.stream().map(d -> d.getUsername()).collect(Collectors.toList());
		}
		
		String ret = retList.stream().collect(Collectors.joining(","));
		logger.info("Filtered dispatching drivers - orderType {} - original #{} - result {}", 
				orderType, driverList.size(), ret);
		return ret;
	}	
	
	public Account reviewAccount(String username, boolean reviewed)
			throws UsernameNotFoundException, DriverNotFoundException {
		Account acct = accountService.findAccountByUsername(username);
		if (reviewed) {
			Driver drv = driverRepo.findOne(acct.getId());
			if (drv == null) {
				throw new DriverNotFoundException(AuthConstant.ERR_DRIVER_NOTFOUND);
			} else {
				acct.setAccountStatus(AccountStatus.ONLINE);
				this.generateCode(acct, drv);
			    drv = driverRepo.save(drv);
			}
		} else {
			acct.setAccountStatus(AccountStatus.WAITING_FOR_REVIEW);
		}
		acct.setUpdatedBy(SecurityUtil.getCurrentUserName());
		return accountRepo.save(acct);
	}
	
	public DriverWrapper getDriverInfoByDriverCode(String driverCode) {
		try {			
			Driver drv = driverRepo.findByDriverCode(driverCode);
			Account acct= accountRepo.findOne(drv.getId());
			
			Vehicle vec = null;
			if (drv != null) {
				vec = vehicleRepo.findOne(drv.getVehicleId());				
			}			
			return DriverWrapper.wrapDriverInfo(acct, drv, vec);			
		} catch (UsernameNotFoundException nfEx) {
			logger.error("Not found account of this driver code {}", driverCode, nfEx);
		} catch (Exception e) {
			logger.error("Failed to get driver info", e);
		}
		return null;
	}
}