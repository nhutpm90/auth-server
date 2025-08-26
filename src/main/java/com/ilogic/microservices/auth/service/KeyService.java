package com.ilogic.microservices.auth.service;

import java.math.BigInteger;
import java.security.SecureRandom;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.context.config.annotation.RefreshScope;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import com.google.maps.model.AddressComponent;
import com.google.maps.model.AddressComponentType;
import com.google.maps.model.GeocodingResult;
import com.ilogic.microservices.auth.model.order.OrderBooking;
import com.ilogic.microservices.auth.model.route.AreaCode;
import com.ilogic.microservices.auth.model.route.Location;
import com.ilogic.microservices.auth.model.secure.SecretKey;
import com.ilogic.microservices.auth.model.selling.SellingOrder;
import com.ilogic.microservices.auth.model.stamp.Stamp;
import com.ilogic.microservices.auth.model.wrapper.DetailLocationWrapper;
import com.ilogic.microservices.auth.repo.AccountRepo;
import com.ilogic.microservices.auth.repo.location.AreaCodeRepo;
import com.ilogic.microservices.auth.repo.route.LocationRepo;
import com.ilogic.microservices.auth.repo.secure.SecretKeyRepo;
import com.ilogic.microservices.auth.service.map.GoogleMapService;
import com.ilogic.microservices.auth.service.stamp.StampService;
import com.ilogic.microservices.auth.util.AuthConstant;
import com.ilogic.microservices.auth.util.StringUtil;

@RefreshScope
@Service
public class KeyService {
	// The logger
	private static Logger logger = LoggerFactory.getLogger(KeyService.class);
	
	@Value("${location.nearby.lat}")
	protected double nearbyLat;	
	@Value("${location.nearby.lng}")
	protected double nearbyLng;	
	
	@Value("${secretKey.length}")
	private int secretKeyLength;	
	
	@Autowired
	private GoogleMapService googleMapService;
	
	@Autowired
	private LocationRepo locationRepo;	
	@Autowired
	private LocationService locationService;	
	
	@Autowired
	private AreaCodeRepo areaCodeRepo;
	
	@Autowired
	private AccountRepo accountRepo;
	
	@Autowired
	SecretKeyRepo secretKeyRepo;
	
	@Autowired
	StampService stampService;
	
	private final String ADMINISTRATIVE_AREA_LEVEL_2 = "ADMINISTRATIVE_AREA_LEVEL_2";
	private final String ADMINISTRATIVE_AREA_LEVEL_1 = "ADMINISTRATIVE_AREA_LEVEL_1";
	private final String ROUTE = "ROUTE";
	private final String DIRECTION = " > ";
	private final long DIGIT_12 = 1000000000000L;
	private final int MAX_RETRY = 3;

	/**
	 * OTP secure random.
	 * @param length
	 * @return
	 */
	public String generateOtp(int length) {
		SecureRandom r = new SecureRandom();
		String otp = String.format("%0" + length + "d", r.nextInt((int) Math.pow(10, length)));
		return otp;
	}
	
	public String generateRandomKey(int length){
		SecureRandom secureRandom = new SecureRandom();
	    byte[] token = new byte[length];
	    secureRandom.nextBytes(token);
	    String generatedKey = new BigInteger(1, token).toString(); 
	    return generatedKey.substring(0, length);
	}
	
	public String generateSecretKey(int length, String orderCode){
		int retry = 0;
		boolean generated = false;
		String secretKey = "";
		while ((!generated) && (retry <= MAX_RETRY)) {
			retry++;			
			try {
				SecureRandom secureRandom = new SecureRandom();
			    byte[] token = new byte[length];
			    secureRandom.nextBytes(token);
			    String generatedKey = new BigInteger(1, token).toString(16); //HEX encode
			    secretKey = generatedKey.substring(0, length).toUpperCase();
			    
			    SecretKey k = new SecretKey();
			    k.setOrderCode(orderCode);
			    k.setSecretKey(secretKey);
			    secretKeyRepo.save(k);
			    generated = true;
			} catch (Exception ex) {
				logger.error("Failed to generate secret key {}- exception '{}'",
						secretKey, ex.getMessage());
			}
		}
		logger.info("Generated secret key {} for order {}", secretKey, orderCode);
		return secretKey;
		
	}
		
	/**
	 * Stamp Label Format: <YY-2 digits><Province code-2 digits><Type-2 digits><Random 12 digits>
	 * 
	 * @param provinceCode
	 * @param type ie S: Shop; C: On-demand Customer
	 * @return
	 */
	public List<String> generateStampLabel(String provinceCode, String type, int numLabel){
		List<String> lst = new ArrayList<String>();
		for (int i = 0; i< numLabel; i++){
			int retry = 0;
			boolean generated = false;
			// Retry Stamp generation if stamp code is NOT unique
			while ((!generated) && (retry <= MAX_RETRY)) {
				retry++;
				Stamp stamp = this.generateStampCode(provinceCode, type);
				if (stamp != null) {
					generated = true;
					lst.add(stamp.getStampId());
				}
			}
		}
		return lst;
	}
	
	private Stamp generateStampCode(String provinceCode, String type){
		BigInteger bigInt = new BigInteger(type.getBytes());
		String prefix = new SimpleDateFormat("yy").format(new Date())
				+ provinceCode + bigInt.toString();
        long lPrefix = Long.parseLong(prefix);
		String stampId = Long.toString(lPrefix * DIGIT_12 + (long) (Math.random() * DIGIT_12));
		return stampService.generateStamp(stampId);
	}
	
	public String generateStaffCode(){
		String ym = new SimpleDateFormat("yyMM").format(new Date());
		String prefix =  String.format("%s%s", AuthConstant.STAFF_KEYCODE, ym);
		Long no = accountRepo.nextAccountNumber(prefix.length() + 1, prefix);
		if (no == null) {
			no = new Long(0);
		}
		no++;
		logger.info("Intend to generate staff code {}- no {}", ym, no);
		int length= no.toString().length();	
		String ret = String.format("%s%03d", prefix, no);
		if (length > 3) {
			ret = String.format("%s%s%0" + length + "d", AuthConstant.STAFF_KEYCODE, ym, no);
		}
        return ret;
	}
	
	public String generateCode(String keyCode, Long no){
		if (no == null) {	
			no = new Long(0);
		}
		
		no++;
		int length= no.toString().length();		
		String ret = String.format("%s%04d", keyCode, no);
		if (length > 4) {
			ret = String.format("%s%0" + length + "d", keyCode, no);
		}
        return ret;
	}
	
	public String retrieveOrderCode(String orderNo){
		if (StringUtils.isEmpty(orderNo)){
			return orderNo;
		}		
		try {
			orderNo = orderNo.trim();
			long orderId = Long.parseLong(orderNo);
			return this.formatOrderCode(orderId);
		} catch (NumberFormatException ex){
			return orderNo;
		}
	}	
	
	private String formatOrderCode(long orderId, String prefix){
		if(prefix == null) {
			prefix = "ILG";
		}
		Long fourDigit = new Long(10000);
		Long aa = orderId / fourDigit;
		Long nnnn = orderId - (aa * 10000);			
		String ret = String.format(prefix+"%02X%04d", aa ,nnnn);
		logger.info("Format order code {} for order {}", ret, orderId);
		return ret;
	}
	
	private String formatOrderCode(long orderId){
		return formatOrderCode(orderId, null);
	}
	
//	private String formatOrderCode(long orderId){
//		Long fourDigit = new Long(10000);
//		Long aa = orderId / fourDigit;
//		Long nnnn = orderId - (aa * 10000);			
//		String ret = String.format("ILG%02X%04d", aa ,nnnn);
//		logger.info("Format order code {} for order {}", ret, orderId);
//		return ret;
//	}
		
	public String generateOrderCode(OrderBooking order) {
		if (order == null) {
			return "";
		}
		return this.formatOrderCode(order.getId());		
	}
	
	public String generateOrderCode(SellingOrder order) {
		if (order == null) {
			return "";
		}
		return this.formatOrderCode(order.getId(), "POS");		
	}
	
	public String generateExternalTrackingCode(String serviceId) {
		// <Service Id><DDMMYY><random digits>
		return String.format("%s%s%s", serviceId, 
				new SimpleDateFormat("ddMMyy").format(new Date()), this.generateRandomKey(secretKeyLength));
	}
	
	public String generateRoute(OrderBooking order) {	
		return this.generateRoute(order.getPickupLocation(), order.getDropOffLocation());
	}
	
	public String generateRoute(Location src, Location dest) {	
		if(src != null && dest != null) {
			// Level 1
			if ((src.getLevel1() != null) && (dest.getLevel1() != null)
					&& (!src.getLevel1().equals(dest.getLevel1()))){
				return src.getLevel1() + DIRECTION + dest.getLevel1();
			}
			// Level 2
			if ((src.getLevel2() != null) && (dest.getLevel2() != null)
					&& (!src.getLevel2().equals(dest.getLevel2()))){
				return src.getLevel2() + DIRECTION + dest.getLevel2();
			}
			// Street
			if ((src.getStreet() != null) && (dest.getStreet() != null)) {
				return src.getStreet() + DIRECTION + dest.getStreet();
			}
			
			String srcStreet = src.getAddress().substring(0, src.getAddress().indexOf(","));
			String desStreet = dest.getAddress().substring(0, dest.getAddress().indexOf(","));
			return srcStreet + DIRECTION + desStreet;
		}
		return null;
	}
	

	
	public String getShortenOrderID(Long orderId){
		if (orderId != null) {
			String ret = String.format("%04d", orderId.longValue());
			//logger.info("getShortenOrderID - id {} - shorten code {}", orderId, ret);
			return ret;
		}
		return "";
	}
	
	private boolean isMatchingAddressType(AddressComponentType[] types, String level){
		for (AddressComponentType t: types) {
			if (t.name().indexOf(level) >= 0) {
				//logger.info("Matching level {} with address type {}", level, t.name());
				return true;
			}
		}
	
		return false;
	}
	
	private Location retrieveCode(Location location, AddressComponent addComp) {
		AddressComponentType[] types = addComp.types;
		if (types != null) {
			//logger.info("Address shortName {}",addComp.shortName );
			if (isMatchingAddressType(types, ADMINISTRATIVE_AREA_LEVEL_2)) {
				location.setLevel2(addComp.shortName);
			} else if (isMatchingAddressType(types, ADMINISTRATIVE_AREA_LEVEL_1)) {
				location.setLevel1(addComp.shortName);
			} else if (isMatchingAddressType(types, ROUTE)) {
				location.setStreet(addComp.shortName);
			}
		}
		return location;
	}
	
	public Location correctLocation(Location location) {
		if (location != null) {
			if (StringUtils.isEmpty(location.getLevel1())) {		
				GeocodingResult parsedAddress = googleMapService.parseAddress(location.getAddress());
				if ((parsedAddress != null) && (parsedAddress.geometry.location != null)) {
					//logger.info("Set LatLng - Lat {} - Lng {}", 
					//		parsedAddress.geometry.location.lat, parsedAddress.geometry.location.lng);
					location.setLat(parsedAddress.geometry.location.lat);
					location.setLng(parsedAddress.geometry.location.lng);
				}
				if ((parsedAddress != null) && (parsedAddress.addressComponents != null)) {
					//logger.info("Extract #address component {}", 
					//		parsedAddress.addressComponents.length); 
					for (AddressComponent addComp : parsedAddress.addressComponents){					
						location = retrieveCode(location, addComp);
					}
				}
				
				if (StringUtils.isEmpty(location.getLevel1())) {
					location = retrieveLevel1(location);
				} else {
					location = correctLevel1(location);
				}
			}				
			location = locationRepo.save(location);
		}
		
		return location;		
	}
	
	private Location correctLevel1(Location loc){
		String level1 = loc.getLevel1();
		if ((level1.indexOf(' ') < 0)) {			
			List<AreaCode> lst = areaCodeRepo.similarAreaName(StringUtil.unAccent(level1));
			if ((lst != null) && (lst.size() > 0)) {
				loc.setLevel1(lst.get(0).getAreaName());
				logger.info("CORRECT level1 {}", loc.getLevel1());
			}
		}
		return loc;
	}
	
	private Location retrieveLevel1(Location loc){
		// Find nearby Location
		List<DetailLocationWrapper> nearbyLst = locationService.nearbyLocation(
				loc.getLat(), loc.getLng(), this.nearbyLat, this.nearbyLng, 1);
		if ((nearbyLst != null) && (nearbyLst.size() > 0)) {
			DetailLocationWrapper nearby = nearbyLst.get(0);
			loc.setLevel1(nearby.getLevel1());
			loc.setLevel2(nearby.getLevel2());
			//loc.setStreet(nearby.getStreet());
			logger.info("RETRIEVE nearby location - level1 {} - level2 {} - nearby street {} - nearby address {}", 
					loc.getLevel1(), loc.getLevel2(), nearby.getStreet(), nearby.getAddress());
		} else {
			String address = loc.getAddress();
			//logger.info("CORRECT parsed address - address {}", address);
			List<AreaCode> lst = areaCodeRepo.lookupByAddress(StringUtil.unAccent(address));
			if ((lst != null) && (lst.size() > 0)) {		
				loc.setLevel1(lst.get(0).getAreaName());
				logger.info("RETRIEVE level1 {}", loc.getLevel1());
			}
		}
		
		return loc;
	}
	
	public Location extractLocationFromAddress(String address) {
		Location location = this.getLocationFromAddress(address);
		if(location == null) {
			location = new Location();
			GeocodingResult parsedAddress = googleMapService.parseAddress(address);
			if ((parsedAddress != null) && (parsedAddress.geometry.location != null)) {
				location.setLat(parsedAddress.geometry.location.lat);
				location.setLng(parsedAddress.geometry.location.lng);
			}
			if ((parsedAddress != null) && (parsedAddress.addressComponents != null)) {
				for (AddressComponent addComp : parsedAddress.addressComponents){					
					location = retrieveCode(location, addComp);
				}
			}
			
			if (StringUtils.isEmpty(location.getLevel1())) {
				location = retrieveLevel1(location);
			} else {
				location = correctLevel1(location);
			}
			location = locationRepo.save(location);
		}
		return location;		
	}
	
	private Location getLocationFromAddress(String address) {
		List<Location> retList = locationRepo.findByAddress(address);
	    if ((retList != null) && (retList.size() > 0)){
	    	return retList.get(0);
	    }
	    return null;
	}
}
