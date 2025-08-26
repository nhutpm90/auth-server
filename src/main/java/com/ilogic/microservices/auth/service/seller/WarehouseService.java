package com.ilogic.microservices.auth.service.seller;

import java.util.ArrayList;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import com.ilogic.microservices.auth.model.Contact;
import com.ilogic.microservices.auth.model.route.Location;
import com.ilogic.microservices.auth.model.seller.Warehouse;
import com.ilogic.microservices.auth.repo.seller.WarehouseRepo;
import com.ilogic.microservices.auth.service.ContactService;
import com.ilogic.microservices.auth.service.KeyService;
import com.ilogic.microservices.auth.service.LocationService;
import com.ilogic.microservices.auth.util.AuthConstant;

@Service
public class WarehouseService {
	// The logger
	private static Logger logger = LoggerFactory.getLogger(WarehouseService.class);
	
	@Autowired
	WarehouseRepo warehouseRepo;
	
	@Autowired
	KeyService keyService;
	
	@Autowired
	ContactService contactService;	
	
	@Autowired
	LocationService locationService;	
	
	public Warehouse save(String name, String phoneNumber,
			String address){
		Warehouse warehouse = new Warehouse();
		Contact contact = contactService.saveContact(name, phoneNumber);
		warehouse.setContact(contact);
		Location loc = keyService.extractLocationFromAddress(address);
		warehouse.setLocation(loc);
		warehouse = this.save(warehouse);
		return warehouse;
	}
	
	public Warehouse save(Warehouse warehouse){	
		Contact ct = contactService.saveContact(warehouse.getContact().getName(), 
				warehouse.getContact().getPhoneNumber());
		warehouse.setContact(ct);
		Location loc = locationService.saveLocation(warehouse.getLocation().getAddress());
		warehouse.setLocation(loc);
		if (StringUtils.isEmpty(warehouse.getCode())) {
			warehouse.setCode(this.generateWarehouseCode());
		}
		return warehouseRepo.save(warehouse);
	}

	public List<Warehouse> save(List<Warehouse> warehouseInfo){
		if ((warehouseInfo == null) || warehouseInfo.isEmpty()) {
			return warehouseInfo;
		}
		List<Warehouse> ret = new ArrayList<Warehouse>();
		for (Warehouse wh : warehouseInfo){
			wh = this.save(wh);
			ret.add(wh);
		}
		return ret;
	}
	
	private String generateWarehouseCode(){
		Long no = warehouseRepo.nextSellerNumber(AuthConstant.WAREHOUSE_KEYCODE.length() + 1, AuthConstant.WAREHOUSE_KEYCODE);
		logger.info("GenerateWarehouseCode - no {}", no);
		return keyService.generateCode(AuthConstant.WAREHOUSE_KEYCODE, no);
	}
}
