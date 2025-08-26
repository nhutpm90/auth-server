package com.ilogic.microservices.auth.service.app;

import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import javax.persistence.criteria.CriteriaBuilder;
import javax.persistence.criteria.CriteriaQuery;
import javax.persistence.criteria.Predicate;
import javax.persistence.criteria.Root;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import com.ilogic.microservices.auth.model.Hub;
import com.ilogic.microservices.auth.model.app.AppInfo;
import com.ilogic.microservices.auth.model.external.ExternalPartnerResourceProfile;
import com.ilogic.microservices.auth.model.wrapper.AppInfoWrapper;
import com.ilogic.microservices.auth.repo.HubRepo;
import com.ilogic.microservices.auth.repo.app.AppInfoRepo;
import com.ilogic.microservices.auth.repo.externalapikey.ExternalPartnerResourceProfileRepo;
import com.ilogic.microservices.auth.service.HubService;
import com.ilogic.microservices.auth.util.SecurityUtil;

@Service
public class AppInfoService {
	// The logger
	private static Logger logger = LoggerFactory.getLogger(AppInfoService.class);
		
	@Autowired
	private AppInfoRepo appInfoRepo;
	
	@Autowired
	private HubService hubService;
	
	@PersistenceContext
	private EntityManager em;
	
	@Value("${sender.address.option}")
	private boolean senderAddress;
	
	@Autowired
	private Gson gs;
	
	public AppInfoWrapper getAppInfo(String appName, String hubCode) {
		AppInfo info = appInfoRepo.findByAppName(appName);
		AppInfoWrapper ret = new AppInfoWrapper(info, senderAddress);
		
//		logger.info("getAppInfo:: appName {} - hubCode {} - appInfo {}",
//				appName, hubCode, gs.toJson(info));
		
		Map<String, String> apkInfo = ret.getApkUpdate();
		apkInfo.put("version", info.getVersion());
		apkInfo.put("downloadUrl", info.getUrl());
		
		Map<String, String> resInfo = ret.getResPublic();
		resInfo.put("version", info.getResourceVersion());
		resInfo.put("downloadUrl", info.getResourceUrl());
		
		Map<String, String> resAssets = ret.getResAssets();
		resAssets.put("version", info.getResAssetsVersion());
		resAssets.put("downloadUrl", info.getResAssets());
		
		if(hubCode != null) {
			ExternalPartnerResourceProfile resourceProfile = this.hubService.findResourceProfile(hubCode);
			if(resourceProfile != null) {
				logger.info("getAppInfo:: resourceProfile:: id {} - hubCode {}", resourceProfile.getId(), hubCode);
				
				Map<String, String> customResInfo = ret.getResPrivate();
				String resourceVersion = resourceProfile.getResourceVersion();
				if(resourceVersion != null && !resourceVersion.isEmpty()) {
					customResInfo.put("version", resourceVersion);
				}
				String resourceUrl = resourceProfile.getResourceUrl();
				if(resourceUrl != null && !resourceUrl.isEmpty()) {
					customResInfo.put("downloadUrl", resourceUrl);
				}
				
				String apkVersion = resourceProfile.getApkVersion();
				if(apkVersion != null && !apkVersion.isEmpty()) {
					apkInfo.put("version", apkVersion);
				}
				
				String apkDownloadUrl = resourceProfile.getApkUrl();
				if(apkDownloadUrl != null && !apkDownloadUrl.isEmpty()) {
					apkInfo.put("downloadUrl", apkDownloadUrl);
				}
				
				String lockerConfig = resourceProfile.getLockerConfig();
				ret.setLockerConfig(lockerConfig);
				
			} else {
				AppInfo customConfig = this.findCustomConfig(info, hubCode);
				if(customConfig != null) {
//				String resourceVersion = customConfig.getResourceVersion();
//				if(resourceVersion != null && !resourceVersion.isEmpty()) {
//					ret.setResourceVersion(resourceVersion);
//				}
//				String resourceUrl = customConfig.getResourceUrl();
//				if(resourceUrl != null && !resourceUrl.isEmpty()) {
//					ret.setResourceUrl(resourceUrl);
//				}
					Map<String, String> customResInfo = ret.getResPrivate();
					String resourceVersion = customConfig.getResourceVersion();
					if(resourceVersion != null && !resourceVersion.isEmpty()) {
						customResInfo.put("version", resourceVersion);
					}
					String resourceUrl = customConfig.getResourceUrl();
					if(resourceUrl != null && !resourceUrl.isEmpty()) {
						customResInfo.put("downloadUrl", resourceUrl);
					}
					
					String apkVersion = customConfig.getVersion();
					if(apkVersion != null && !apkVersion.isEmpty()) {
						apkInfo.put("version", apkVersion);
					}
					
					String apkDownloadUrl = customConfig.getUrl();
					if(apkDownloadUrl != null && !apkDownloadUrl.isEmpty()) {
						apkInfo.put("downloadUrl", apkDownloadUrl);
					}
				}
			}
		}
		
		ret.setCustomConfigs(info.getCustomConfigs());
		
		if(ret.getLockerConfig() == null) {
			ret.setLockerConfig("");
		}
//		logger.info("getAppInfo:: appName {} - hubCode {} - ret {}",
//				appName, hubCode, gs.toJson(ret));
 		return ret;
	}
	
	private AppInfo findCustomConfig(AppInfo appInfo, String hubCode) {
		AppInfo ret = null;
		try {
			String customConfigsJSON = appInfo.getCustomConfigs();
//			logger.info("findCustomConfig:: hubCode {} - customConfigsJSON {}",
//					hubCode, customConfigsJSON);
			if(customConfigsJSON != null && !customConfigsJSON.isEmpty()) {
				Type type = new TypeToken<HashMap<String, AppInfo>>() {}.getType();
				Map<String, AppInfo> customConfigs = gs.fromJson(customConfigsJSON, type);
				if(customConfigs.containsKey(hubCode)) {
					ret = customConfigs.get(hubCode);
//					logger.info("findCustomConfig:: found customConfig:: hubCode {} - config {}",
//							hubCode, gs.toJson(ret));
				}
			}
		} catch(Exception ex) {
			logger.info("findCustomConfig:: hubCode {} - ex {}", hubCode, ex.getMessage());
		}
		return ret;
	}
	
	public AppInfo saveAppInfo(String appName, String version, 
			String url, Boolean forceUpdate){
		AppInfo app = appInfoRepo.findByAppName(appName);
		if (app == null) {
			app = new AppInfo();
			app.setAppName(appName);
		}		
		if (!StringUtils.isEmpty(version)) {
			app.setVersion(version);
		}
		if (!StringUtils.isEmpty(url)) {
			app.setUrl(url);
		}
		app.setForceUpdate(forceUpdate);
		app.setUpdatedBy(SecurityUtil.getCurrentUserName());
		return appInfoRepo.save(app);		
	}
	
	public AppInfo updateResource(String appName, 
			String resourceVersion, String resourceUrl, 
			String resAssetsVersion, String resAssetsUrl, 
			String apkVersion, String apkUrl, String customConfigs, String ready,
			String monitorHubMaxCount, String skipKyc,String spamEmail, String disableBoxBookingSms, 
			String autoRetriggerApi, String retryFailedApiMaxCount, String cachedReportPartners) {
		AppInfo app = appInfoRepo.findByAppName(appName);
		if (app != null) {
			if(!StringUtils.isEmpty(resourceVersion)) {
				app.setResourceVersion(resourceVersion);
			}
			if(!StringUtils.isEmpty(resourceUrl)) {
				app.setResourceUrl(resourceUrl);
			}
			if(!StringUtils.isEmpty(resAssetsVersion)) {
				app.setResAssetsVersion(resAssetsVersion);		
			}
			if(!StringUtils.isEmpty(resAssetsUrl)) {
				app.setResAssets(resAssetsUrl);
			}
			if(!StringUtils.isEmpty(apkVersion)) {
				app.setVersion(apkVersion);
			}
			if(!StringUtils.isEmpty(apkUrl)) {
				app.setUrl(apkUrl);
			}
			if(!StringUtils.isEmpty(customConfigs)) {
				app.setCustomConfigs(customConfigs);
			}
			if(!StringUtils.isEmpty(ready)) {
				app.setReady(Boolean.parseBoolean(ready));
			}
			if(!StringUtils.isEmpty(monitorHubMaxCount)) {
				app.setMonitorHubMaxCount(Integer.parseInt(monitorHubMaxCount));
			}
			if(!StringUtils.isEmpty(skipKyc)) {
				app.setSkipKyc(Boolean.parseBoolean(skipKyc));
			}
			if(!StringUtils.isEmpty(spamEmail)) {
				List<String> spamEmails = new ArrayList<String>(Arrays.asList(spamEmail.split(",")));
				app.setSpamEmail(spamEmails);
			}
			if(!StringUtils.isEmpty(disableBoxBookingSms)) {
				List<String> disableBoxBookingSmsList = new ArrayList<String>(Arrays.asList(disableBoxBookingSms.split(",")));
				app.setDisableBoxBookingSms(disableBoxBookingSmsList);
			}
			if(!StringUtils.isEmpty(autoRetriggerApi)) {
				app.setAutoRetriggerApi(Boolean.parseBoolean(autoRetriggerApi));
			}
			if(!StringUtils.isEmpty(retryFailedApiMaxCount)) {
				app.setRetryFailedApiMaxCount(Integer.parseInt(retryFailedApiMaxCount));
			}
			if(!StringUtils.isEmpty(cachedReportPartners)) {
				List<String> cachedReportPartnersList = new ArrayList<String>(Arrays.asList(cachedReportPartners.split(",")));
				app.setCachedReportPartners(cachedReportPartnersList);
			}
			app.setUpdatedBy(SecurityUtil.getCurrentUserName());
			app = appInfoRepo.save(app);	
		}
		return app;
	}
	
	public List<AppInfo> filterAppInfo(String keyword, Boolean forceUpdate) {
		logger.info("filterAppInfo - keyword {} - forceUpdate {}", 
				keyword, forceUpdate);
		final CriteriaBuilder cb = em.getCriteriaBuilder();
		final CriteriaQuery<AppInfo> query = cb.createQuery(AppInfo.class);
		final Root<AppInfo> root = query.from(AppInfo.class);

		List<Predicate> conditions = new ArrayList<Predicate>();
		if (!StringUtils.isEmpty(keyword)) {
			String cKeyword = "%" + keyword + "%";
			conditions.add(cb.or(cb.like(root.get("appName"), cKeyword),
					cb.like(root.get("version"), cKeyword),
					cb.like(root.get("url"), cKeyword)));
		}
		if (forceUpdate != null) {
			conditions.add(cb.equal(root.get("forceUpdate"), forceUpdate));
		}
	
		query.where(cb.and(conditions.toArray(new Predicate[0]))).orderBy(cb.asc(root.get("code")));
		return em.createQuery(query).getResultList();		
	}
	
	public AppInfoWrapper getSystemInfo() {
		AppInfoWrapper ret = null;
		String appName = "SYSTEM";
		AppInfo info = appInfoRepo.findByAppName(appName);
		if(info != null) {
			ret = new AppInfoWrapper(info.getAppName(), info.getReady());
		}
		return ret;
	}
	
	public static void main(String[] args) {
//		INSERT INTO hub(hub_type, code, name, is_active, is_box_booking, live_updated, location_type) VALUES ('HUB_AUTO', 'VPHQ3-01', 'Post Smart - VNPOST Bà Huyện Thanh Quan', true, true, NOW(), 'APARTMENT');
//		INSERT INTO location(address, lat, lng, place_name, street, level1, level2) VALUES ('02 Bà Huyện Thanh Quan, phường Võ Thị Sáu, Quận 3, Hồ Chí Minh', 10.801596, 106.718079, 'Post Smart - VNPOST Bà Huyện Thanh Quan', 'Bà Huyện Thanh Quan', 'Hồ Chí Minh', 'Quận 3');
//		UPDATE hub SET location_id = (SELECT id FROM location WHERE place_name = 'Post Smart - VNPOST Bà Huyện Thanh Quan') WHERE code = 'VPHQ3-01';

//		String hubCode = "VPHQ10-01";
//		String name = "Post Smart - VNPOST Lý Thường Kiệt";
//		String address = "270Bis Lý Thường Kiệt, phường 14, Quận 10, Hồ Chí Minh";
//		String street = "Lý Thường Kiệt";
//		String city = "Hồ Chí Minh"; 
//		String district = "Quận 10";
//		String hubRegion = "HCM";
		
//		String hubCode = "VPHQ7-05";
//		String name = "Post Smart - VNPOST Nam Sài Gòn";
//		String address = "1441 Huỳnh Tấn Phát, phường Phú Mỹ, Quận 7, Hồ Chí Minh";
//		String street = "Huỳnh Tấn Phát";
//		String city = "Hồ Chí Minh"; 
//		String district = "Quận 7";
//		String hubRegion = "HCM";
		
//		String hubCode = "VPHTD-02";
//		String name = "Post Smart - VNPOST Kha Vạn Cân";
//		String address = "128A Kha Vạn Cân, Phường Trường Thọ, Hồ Chí Minh";
//		String street = "Kha Vạn Cân";
//		String city = "Hồ Chí Minh"; 
//		String district = "Thủ Đức";
//		String hubRegion = "HCM";
				
		String hubCode = "VPHCG-03";
		String name = "Post Smart - VNPOST Lương Văn Nho";
		String address = "Lương Văn Nho, Phường Cần Thạnh, Huyện Cần Giờ";
		String street = "Lương Văn Nho";
		String city = "Hồ Chí Minh"; 
		String district = "Cần Giờ";
		String hubRegion = "HCM";
		
//		String hubCode = "VPHBT-12";
//		String name = "Post Smart - VNPOST Lộ Tẻ";
//		String address = "27 Lộ Tẻ, phường Tân Tạo A, Quận Bình Tân, Hồ Chí Minh";
//		String street = "Lộ Tẻ Văn Nho";
//		String city = "Hồ Chí Minh"; 
//		String district = "Bình Tân";
//		String hubRegion = "HCM";
		
//		String hubCode = "VPHHM-01";
//		String name = "Post Smart - VNPOST Lý Nam Đế";
//		String address = "57/7 Lý Nam Đế, Hóc Môn, Hồ Chí Minh";
//		String street = "Lý Nam Đế";
//		String city = "Hồ Chí Minh"; 
//		String district = "Hóc Môn";
//		String hubRegion = "HCM";
		
//		String hubCode = "VPHCC-01";
//		String name = "Post Smart - VNPOST Củ Chi";
//		String address = "174 Tỉnh Lộ 8, Củ Chi, Hồ Chí Minh";
//		String street = "Tỉnh Lộ 8";
//		String city = "Hồ Chí Minh"; 
//		String district = "Củ Chi";
//		String hubRegion = "HCM";
		
//		String hubCode = "VPHCC-01";
//		String name = "Post Smart - VNPOST Củ Chi";
//		String address = "174 Tỉnh Lộ 8, Củ Chi, Hồ Chí Minh";
//		String street = "Tỉnh Lộ 8";
//		String city = "Hồ Chí Minh"; 
//		String district = "Củ Chi";
//		String hubRegion = "HCM";
		
//		String hubCode = "VPHHD-05";
//		String name = "Post Smart - VNPOST Quang Trung";
//		String address = "4 Quang Trung, phường Yết Kiêu, quận Hà Đông, Hà Nội";
//		String street = "Quang Trung";
//		String city = "Hà Nội"; 
//		String district = "Hà Đông";
//		String hubRegion = "HN";
		
//		String hubCode = "VPHHK-01";
//		String name = "Post Smart - VNPOST Đinh Lễ";
//		String address = "6 Đinh Lễ, phường Tràng Tiền, quận Hoàn Kiếm, Hà Nội";
//		String street = "Đinh Lễ";
//		String city = "Hà Nội"; 
//		String district = "Hoàn Kiếm";
//		String hubRegion = "HN";
		
//		String hubCode = "VPHCG-06";
//		String name = "Post Smart - VNPOST Cầu Giấy";
//		String address = "165 Cầu Giấy, phường Dịch Vọng, quận Cầu Giấy, Hà Nội";
//		String street = "Cầu Giấy";
//		String city = "Hà Nội"; 
//		String district = "Cầu Giấy";
//		String hubRegion = "HN";
		
//		String hubCode = "VPHCD-01";
//		String name = "Post Smart - VNPOST Hồ Tùng Mậu";
//		String address = "149 Hồ Tùng Mậu, phường Cầu Diễn, quận Nam Từ Liêm, Hà Nội";
//		String street = "Hồ Tùng Mậu";
//		String city = "Hà Nội"; 
//		String district = "Nam Từ Liêm";
//		String hubRegion = "HN";
		
//		String hubCode = "VPHLB-05";
//		String name = "Post Smart - VNPOST Ngô Gia Tự";
//		String address = "79 Ngô Gia Tự, phường Đức Giang, quận Long Biên, Hà Nội";
//		String street = "Ngô Gia Tự";
//		String city = "Hà Nội"; 
//		String district = "Long Biên";
//		String hubRegion = "HN";
		
		// error
//		String hubCode = "VPHHM-02";
//		String name = "Post Smart - VNPOST Bắc Linh Đàm";
//		String address = "KĐT Bắc Linh Đàm, phường Đại Kim, quận Hoàng Mai, Hà Nội";
//		String street = "Bắc Linh Đàm";
//		String city = "Hà Nội"; 
//		String district = "Hoàng Mai";
//		String hubRegion = "HN";
//		generateHubConfig(hubCode, name, address, street, city, district, hubRegion);
		
//		String hubCode = "VPHDA-01";
//		String name = "Post Smart - VNPOST KCN Thăng Long";
//		String address = "KCN Thăng Long, xã Kim Chung, huyện Đông Anh, Hà Nội";
//		String street = "KCN Thăng Long";
//		String city = "Hà Nội"; 
//		String district = "Đông Anh";
//		String hubRegion = "HN";
		
//		String hubCode = "VPHST-01";
//		String name = "Post Smart - VNPOST Phùng Khắc Khoan";
//		String address = "1 Phùng Khắc Khoan, phường Quang Trung, thị xã Sơn Tây, Hà Nội";
//		String street = "Phùng Khắc Khoan";
//		String city = "Hà Nội"; 
//		String district = "thị xã Sơn Tây";
//		String hubRegion = "HN";
		
//		String hubCode = "VPHHD-08";
//		String name = "Post Smart - VNPOST Hoài Đức";
//		String address = "Khu 6, thị trấn Trạm Trôi, Hoài Đức, Hà Nội";
//		String street = "Khu 6";
//		String city = "Hà Nội"; 
//		String district = "Hoài Đức";
//		String hubRegion = "HN";
		
//		String hubCode = "VPHVD-01";
//		String name = "Post Smart - VNPOST Thanh Trì";
//		String address = "tổ 11 khu Ga,thị trấn Văn Điển, Thanh Trì, Hà Nội";
//		String street = "tổ 11 khu Ga";
//		String city = "Hà Nội"; 
//		String district = "Thanh Trì";
//		String hubRegion = "HN";
		
//		String hubCode = "VPHHC-01";
//		String name = "Post Smart - VNPOST Thanh Khê";
//		String address = "50B Nguyễn Du, phường Thạch Thang, Quận Hải Châu, Đà Nẵng";
//		String street = "Nguyễn Du";
//		String city = "Đà Nẵng"; 
//		String district = "Hải Châu";
//		String hubRegion = "DN";
		
//		String hubCode = "VPHBN-01";
//		String name = "Post Smart - VNPOST Lý Thái Tổ";
//		String address = "16 Lý Thái Tổ, phường Suối Hoa, TP Bắc Ninh, Bắc Ninh";
//		String street = "Lý Thái Tổ";
//		String city = "Bắc Ninh"; 
//		String district = "Bắc Ninh";
//		String hubRegion = "BN";
		
//		String hubCode = "VPHHB-01";
//		String name = "Post Smart - VNPOST Nguyễn Tri Phương";
//		String address = "5 Nguyễn Tri Phương, phường Minh Khai, Quận Hồng Bàng, Hải Phòng";
//		String street = "Nguyễn Tri Phương";
//		String city = "Hải Phòng"; 
//		String district = "Hồng Bàng";
//		String hubRegion = "HP";
		
//		String hubCode = "VPHTN-01";
//		String name = "Post Smart - VNPOST Cách Mạng Tháng 8";
//		String address = "10 Cách Mạng Tháng 8, phường Phan Đình Phùng, TP Thái Nguyên, Thái Nguyên";
//		String street = "Cách Mạng Tháng 8";
//		String city = "Thái Nguyên"; 
//		String district = "Thái Nguyên";
//		String hubRegion = "TN";
		
//		String hubCode = "VPHDN-02";
//		String name = "Post Smart - VNPOST 2A KCN Biên Hòa 2";
//		String address = "27 đường 2A, phường An Bình, TP Biên Hòa, Đồng Nai";
//		String street = "Cách Mạng Tháng 8";
//		String city = "Đồng Nai"; 
//		String district = "Biên Hòa";
//		String hubRegion = "TN";
		
//		String hubCode = "VPHBD-02";
//		String name = "Post Smart - VNPOST Đại lộ Bình Dương";
//		String address = "Đại lộ Bình Dương, phường Bình Hoà, TP Thuận An, Bình Dương";
//		String street = "Đại lộ Bình Dương";
//		String city = "Bình Dương"; 
//		String district = "Thuận An";
//		String hubRegion = "BD";
		
//		String hubCode = "VPHLA-01";
//		String name = "Post Smart - VNPOST Quốc lộ 1";
//		String address = "1 Quốc lộ 1, phường 2, TP Tân An, Long An";
//		String street = "Quốc lộ 1";
//		String city = "Long An"; 
//		String district = "Tân An";
//		String hubRegion = "BD";
		
//		String hubCode = "VPHNK-01";
//		String name = "Post Smart - VNPOST Hòa Bình";
//		String address = "02 Hòa Bình, phường Tân An, Quận Ninh Kiều, Cần Thơ";
//		String street = "Hòa Bình";
//		String city = "Cần Thơ"; 
//		String district = "Ninh Kiều";
//		String hubRegion = "CT";
		
//		String hubCode = "VPHKG-01";
//		String name = "Post Smart - VNPOST Mạc Cửu";
//		String address = "01 Mạc Cửu, phường Vĩnh Thanh, TP Rạch Giá, Kiên Giang";
//		String street = "Mạc Cửu";
//		String city = "Kiên Giang"; 
//		String district = "Rạch Giá";
//		String hubRegion = "KG";
		
//		String hubCode = "VPHVP-01";
//		String name = "Post Smart - VNPOST Vĩnh Yên";
//		String address = "4 Lê Xoay, phường Ngô Quyền, TP Vĩnh Yên, Vĩnh Phúc";
//		String street = "Lê Xoay";
//		String city = "Vĩnh Phúc"; 
//		String district = "Vĩnh Yên";
//		String hubRegion = "VP";
//		generateHubConfig(hubCode, name, address, street, city, district, hubRegion);
		
		
//		for(int i=3216; i<=3300; i++) {
//			System.out.println(i);
//		}
//		generateBoxConfig(3268, 75, "Post Smart - VNPOST Bà Huyện Thanh Quan");
//		generateBoxConfig(3320, 76, "Post Smart - VNPOST Chợ Lớn");
//		generateBoxConfig(3372, 77, "Post Smart - VNPOST Phan Đăng Lưu");
//		generateBoxConfig(3424, 78, "VNPOST Lý Thường Kiệt");
//		generateBoxConfig(3528, 80, "Post Smart - VNPOST Kha Vạn Cân");
//		generateBoxConfig(3580, 82, "Post Smart - VNPOST Lộ Tẻ");
//		generateBoxConfig(3632, 83, "Post Smart - VNPOST Lý Nam Đế");
		
//		generateBoxConfig(3684, 84, "Post Smart - VNPOST Củ Chi");
//		String a = "select id, code from hub where code='VPHHC-01';";
//			VPHCC-01
		
//		generateBoxConfig(3736, 86, "Post Smart - VNPOST Đinh Lễ");
//		generateBoxConfig(3788, 87, "Post Smart - VNPOST Cầu Giấy");
//		generateBoxConfig(3840, 89, "Post Smart - VNPOST Hồ Tùng Mậu");
//		generateBoxConfig(3892, 90, "Post Smart - VNPOST Ngô Gia Tự");
		
//		generateBoxConfig(3944, 92, "Post Smart - VNPOST Bắc Linh Đàm");
//		generateBoxConfig(3996, 93, "Post Smart - VNPOST KCN Thăng Long");
//		generateBoxConfig(4048, 94, "Post Smart - VNPOST Phùng Khắc Khoan");
//		generateBoxConfig(4100, 95, "Post Smart - VNPOST Hoài Đức");
//		generateBoxConfig(4152, 96, "Post Smart - VNPOST Thanh Trì");
//		generateBoxConfig(4204, 97, "Post Smart - VNPOST Thanh Khê");
		
//		generateBoxConfig(4256, 98, "Post Smart - VNPOST Lý Thái Tổ");
//		generateBoxConfig(4308, 99, "Post Smart - VNPOST Nguyễn Tri Phương");
//		generateBoxConfig(4360, 100, "Post Smart - VNPOST Cách Mạng Tháng 8");
//		generateBoxConfig(4412, 101, "Post Smart - VNPOST 2A KCN Biên Hòa 2");
//		generateBoxConfig(4464, 102, "Post Smart - VNPOST Đại lộ Bình Dương");
//		generateBoxConfig(4516, 103, "Post Smart - VNPOST Quốc lộ 1");
//		generateBoxConfig(4568, 104, "Post Smart - VNPOST Hòa Bình");
//		generateBoxConfig(4620, 105, "Post Smart - VNPOST Mạc Cửu");
//		generateBoxConfig(4672, 106, "Post Smart - VNPOST Vĩnh Yên");
		
		generateBoxConfig(4847, 107, "Post Smart - VNPOST Lương Văn Nho");
		
//		System.out.println(String.format("%02d", 11));
		
//		generateBoxConfigAeonSAMHP01(4724, 62, "SAMHP-01 - New Config");
//		generateBoxConfigAeonSAMHP02(4769, 63, "SAMHP-02 - New Config");
//		generateBoxConfigAeonSAMHP03(4814, 64, "SAMHP-03 - New Config");
	}
	
	private static void generateHubConfig(String hubCode, String name, String address, String street, String city, String district, String hubRegion) {
		String template1 = "INSERT INTO hub(hub_type, code, name, is_active, is_box_booking, live_updated, location_type) VALUES ('HUB_AUTO', '"+hubCode+"', '"+name+"', true, true, NOW(), 'APARTMENT');";
		String template2 = "INSERT INTO location(address, lat, lng, place_name, street, level1, level2) VALUES ('"+address+"', 10.801596, 106.718079, '"+name+"', '"+street+"', '"+city+"', '"+district+"');";
		String template3 = "UPDATE hub SET location_id = (SELECT id FROM location WHERE place_name = '"+name+"') WHERE code = '"+hubCode+"';";
		String template4 = "UPDATE hub SET hub_region = '"+hubRegion+"' where code='"+hubCode+"';";
		System.out.println(template1);
		System.out.println(template2);
		System.out.println(template3);
		System.out.println(template4);
	}
	
	private static void generateBoxConfig(int fromId, int hubId, String name) {
		
		List<String> boxes = new ArrayList<>(Arrays.asList(
				"INSERT INTO box(id, box_capacity, box_goods_status, box_open_status,box_size,box_type,code,driver_board) VALUES (yyyyyy,1,'NOTHING','CLOSE','B_LARGE','HUB_AUTO','01','xxxxxx'); ",
				"INSERT INTO box(id, box_capacity, box_goods_status, box_open_status,box_size,box_type,code,driver_board) VALUES (yyyyyy,1,'NOTHING','CLOSE','B_SMALL','HUB_AUTO','02','xxxxxx'); ",
				"INSERT INTO box(id, box_capacity, box_goods_status, box_open_status,box_size,box_type,code,driver_board) VALUES (yyyyyy,1,'NOTHING','CLOSE','B_SMALL','HUB_AUTO','03','xxxxxx'); ",
				"INSERT INTO box(id, box_capacity, box_goods_status, box_open_status,box_size,box_type,code,driver_board) VALUES (yyyyyy,1,'NOTHING','CLOSE','B_SMALL','HUB_AUTO','04','xxxxxx'); ",
				"INSERT INTO box(id, box_capacity, box_goods_status, box_open_status,box_size,box_type,code,driver_board) VALUES (yyyyyy,1,'NOTHING','CLOSE','B_SMALL','HUB_AUTO','05','xxxxxx'); ",
				"INSERT INTO box(id, box_capacity, box_goods_status, box_open_status,box_size,box_type,code,driver_board) VALUES (yyyyyy,1,'NOTHING','CLOSE','B_SMALL','HUB_AUTO','06','xxxxxx'); ",
				"INSERT INTO box(id, box_capacity, box_goods_status, box_open_status,box_size,box_type,code,driver_board) VALUES (yyyyyy,1,'NOTHING','CLOSE','B_SMALL','HUB_AUTO','07','xxxxxx'); ",
				"INSERT INTO box(id, box_capacity, box_goods_status, box_open_status,box_size,box_type,code,driver_board) VALUES (yyyyyy,1,'NOTHING','CLOSE','B_MEDIUM','HUB_AUTO','08','xxxxxx');",
				"INSERT INTO box(id, box_capacity, box_goods_status, box_open_status,box_size,box_type,code,driver_board) VALUES (yyyyyy,1,'NOTHING','CLOSE','B_MEDIUM','HUB_AUTO','09','xxxxxx');",
				"INSERT INTO box(id, box_capacity, box_goods_status, box_open_status,box_size,box_type,code,driver_board) VALUES (yyyyyy,1,'NOTHING','CLOSE','B_MEDIUM','HUB_AUTO','10','xxxxxx');",
				"INSERT INTO box(id, box_capacity, box_goods_status, box_open_status,box_size,box_type,code,driver_board) VALUES (yyyyyy,1,'NOTHING','CLOSE','B_SMALL','HUB_AUTO','11','xxxxxx'); ",
				"INSERT INTO box(id, box_capacity, box_goods_status, box_open_status,box_size,box_type,code,driver_board) VALUES (yyyyyy,1,'NOTHING','CLOSE','B_SMALL','HUB_AUTO','12','xxxxxx'); ",
				"INSERT INTO box(id, box_capacity, box_goods_status, box_open_status,box_size,box_type,code,driver_board) VALUES (yyyyyy,1,'NOTHING','CLOSE','B_SMALL','HUB_AUTO','13','xxxxxx'); ",
				"INSERT INTO box(id, box_capacity, box_goods_status, box_open_status,box_size,box_type,code,driver_board) VALUES (yyyyyy,1,'NOTHING','CLOSE','B_SMALL','HUB_AUTO','14','xxxxxx'); ",
				"INSERT INTO box(id, box_capacity, box_goods_status, box_open_status,box_size,box_type,code,driver_board) VALUES (yyyyyy,1,'NOTHING','CLOSE','B_SMALL','HUB_AUTO','15','xxxxxx'); ",
				"INSERT INTO box(id, box_capacity, box_goods_status, box_open_status,box_size,box_type,code,driver_board) VALUES (yyyyyy,1,'NOTHING','CLOSE','B_SMALL','HUB_AUTO','16','xxxxxx'); ",
				"INSERT INTO box(id, box_capacity, box_goods_status, box_open_status,box_size,box_type,code,driver_board) VALUES (yyyyyy,1,'NOTHING','CLOSE','B_SMALL','HUB_AUTO','17','xxxxxx'); ",
				"INSERT INTO box(id, box_capacity, box_goods_status, box_open_status,box_size,box_type,code,driver_board) VALUES (yyyyyy,1,'NOTHING','CLOSE','B_MEDIUM','HUB_AUTO','18','xxxxxx');",
				"INSERT INTO box(id, box_capacity, box_goods_status, box_open_status,box_size,box_type,code,driver_board) VALUES (yyyyyy,1,'NOTHING','CLOSE','B_MEDIUM','HUB_AUTO','19','xxxxxx');",
				"INSERT INTO box(id, box_capacity, box_goods_status, box_open_status,box_size,box_type,code,driver_board) VALUES (yyyyyy,1,'NOTHING','CLOSE','B_LARGE','HUB_AUTO','20','xxxxxx'); ",
				"INSERT INTO box(id, box_capacity, box_goods_status, box_open_status,box_size,box_type,code,driver_board) VALUES (yyyyyy,1,'NOTHING','CLOSE','B_SMALL','HUB_AUTO','21','xxxxxx'); ",
				"INSERT INTO box(id, box_capacity, box_goods_status, box_open_status,box_size,box_type,code,driver_board) VALUES (yyyyyy,1,'NOTHING','CLOSE','B_MEDIUM','HUB_AUTO','22','xxxxxx');",
				"INSERT INTO box(id, box_capacity, box_goods_status, box_open_status,box_size,box_type,code,driver_board) VALUES (yyyyyy,1,'NOTHING','CLOSE','B_MEDIUM','HUB_AUTO','23','xxxxxx');",
				"INSERT INTO box(id, box_capacity, box_goods_status, box_open_status,box_size,box_type,code,driver_board) VALUES (yyyyyy,1,'NOTHING','CLOSE','B_MEDIUM','HUB_AUTO','24','xxxxxx');",
				"INSERT INTO box(id, box_capacity, box_goods_status, box_open_status,box_size,box_type,code,driver_board) VALUES (yyyyyy,1,'NOTHING','CLOSE','B_SMALL','HUB_AUTO','25','xxxxxx'); ",
				"INSERT INTO box(id, box_capacity, box_goods_status, box_open_status,box_size,box_type,code,driver_board) VALUES (yyyyyy,1,'NOTHING','CLOSE','B_SMALL','HUB_AUTO','26','xxxxxx'); ",
				"INSERT INTO box(id, box_capacity, box_goods_status, box_open_status,box_size,box_type,code,driver_board) VALUES (yyyyyy,1,'NOTHING','CLOSE','B_SMALL','HUB_AUTO','27','xxxxxx'); ",
				"INSERT INTO box(id, box_capacity, box_goods_status, box_open_status,box_size,box_type,code,driver_board) VALUES (yyyyyy,1,'NOTHING','CLOSE','B_SMALL','HUB_AUTO','28','xxxxxx'); ",
				"INSERT INTO box(id, box_capacity, box_goods_status, box_open_status,box_size,box_type,code,driver_board) VALUES (yyyyyy,1,'NOTHING','CLOSE','B_SMALL','HUB_AUTO','29','xxxxxx'); ",
				"INSERT INTO box(id, box_capacity, box_goods_status, box_open_status,box_size,box_type,code,driver_board) VALUES (yyyyyy,1,'NOTHING','CLOSE','B_SMALL','HUB_AUTO','30','xxxxxx'); ",
				"INSERT INTO box(id, box_capacity, box_goods_status, box_open_status,box_size,box_type,code,driver_board) VALUES (yyyyyy,1,'NOTHING','CLOSE','B_SMALL','HUB_AUTO','31','xxxxxx'); ",
				"INSERT INTO box(id, box_capacity, box_goods_status, box_open_status,box_size,box_type,code,driver_board) VALUES (yyyyyy,1,'NOTHING','CLOSE','B_MEDIUM','HUB_AUTO','32','xxxxxx');",
				"INSERT INTO box(id, box_capacity, box_goods_status, box_open_status,box_size,box_type,code,driver_board) VALUES (yyyyyy,1,'NOTHING','CLOSE','B_MEDIUM','HUB_AUTO','33','xxxxxx');",
				"INSERT INTO box(id, box_capacity, box_goods_status, box_open_status,box_size,box_type,code,driver_board) VALUES (yyyyyy,1,'NOTHING','CLOSE','B_LARGE','HUB_AUTO','34','xxxxxx'); ",
				"INSERT INTO box(id, box_capacity, box_goods_status, box_open_status,box_size,box_type,code,driver_board) VALUES (yyyyyy,1,'NOTHING','CLOSE','B_SMALL','HUB_AUTO','35','xxxxxx'); ",
				"INSERT INTO box(id, box_capacity, box_goods_status, box_open_status,box_size,box_type,code,driver_board) VALUES (yyyyyy,1,'NOTHING','CLOSE','B_SMALL','HUB_AUTO','36','xxxxxx'); ",
				"INSERT INTO box(id, box_capacity, box_goods_status, box_open_status,box_size,box_type,code,driver_board) VALUES (yyyyyy,1,'NOTHING','CLOSE','B_SMALL','HUB_AUTO','37','xxxxxx'); ",
				"INSERT INTO box(id, box_capacity, box_goods_status, box_open_status,box_size,box_type,code,driver_board) VALUES (yyyyyy,1,'NOTHING','CLOSE','B_SMALL','HUB_AUTO','38','xxxxxx'); ",
				"INSERT INTO box(id, box_capacity, box_goods_status, box_open_status,box_size,box_type,code,driver_board) VALUES (yyyyyy,1,'NOTHING','CLOSE','B_SMALL','HUB_AUTO','39','xxxxxx'); ",
				"INSERT INTO box(id, box_capacity, box_goods_status, box_open_status,box_size,box_type,code,driver_board) VALUES (yyyyyy,1,'NOTHING','CLOSE','B_SMALL','HUB_AUTO','40','xxxxxx'); ",
				"INSERT INTO box(id, box_capacity, box_goods_status, box_open_status,box_size,box_type,code,driver_board) VALUES (yyyyyy,1,'NOTHING','CLOSE','B_MEDIUM','HUB_AUTO','41','xxxxxx');",
				"INSERT INTO box(id, box_capacity, box_goods_status, box_open_status,box_size,box_type,code,driver_board) VALUES (yyyyyy,1,'NOTHING','CLOSE','B_MEDIUM','HUB_AUTO','42','xxxxxx');",
				"INSERT INTO box(id, box_capacity, box_goods_status, box_open_status,box_size,box_type,code,driver_board) VALUES (yyyyyy,1,'NOTHING','CLOSE','B_MEDIUM','HUB_AUTO','43','xxxxxx');",
				"INSERT INTO box(id, box_capacity, box_goods_status, box_open_status,box_size,box_type,code,driver_board) VALUES (yyyyyy,1,'NOTHING','CLOSE','B_SMALL','HUB_AUTO','44','xxxxxx'); ",
				"INSERT INTO box(id, box_capacity, box_goods_status, box_open_status,box_size,box_type,code,driver_board) VALUES (yyyyyy,1,'NOTHING','CLOSE','B_SMALL','HUB_AUTO','45','xxxxxx'); ",
				"INSERT INTO box(id, box_capacity, box_goods_status, box_open_status,box_size,box_type,code,driver_board) VALUES (yyyyyy,1,'NOTHING','CLOSE','B_SMALL','HUB_AUTO','46','xxxxxx'); ",
				"INSERT INTO box(id, box_capacity, box_goods_status, box_open_status,box_size,box_type,code,driver_board) VALUES (yyyyyy,1,'NOTHING','CLOSE','B_SMALL','HUB_AUTO','47','xxxxxx'); ",
				"INSERT INTO box(id, box_capacity, box_goods_status, box_open_status,box_size,box_type,code,driver_board) VALUES (yyyyyy,1,'NOTHING','CLOSE','B_SMALL','HUB_AUTO','48','xxxxxx'); ",
				"INSERT INTO box(id, box_capacity, box_goods_status, box_open_status,box_size,box_type,code,driver_board) VALUES (yyyyyy,1,'NOTHING','CLOSE','B_SMALL','HUB_AUTO','49','xxxxxx'); ",
				"INSERT INTO box(id, box_capacity, box_goods_status, box_open_status,box_size,box_type,code,driver_board) VALUES (yyyyyy,1,'NOTHING','CLOSE','B_SMALL','HUB_AUTO','50','xxxxxx'); ",
				"INSERT INTO box(id, box_capacity, box_goods_status, box_open_status,box_size,box_type,code,driver_board) VALUES (yyyyyy,1,'NOTHING','CLOSE','B_MEDIUM','HUB_AUTO','51','xxxxxx');",
				"INSERT INTO box(id, box_capacity, box_goods_status, box_open_status,box_size,box_type,code,driver_board) VALUES (yyyyyy,1,'NOTHING','CLOSE','B_MEDIUM','HUB_AUTO','52','xxxxxx');"
		));
		
		int count = fromId;
		for(int i=0; i<boxes.size(); i++) {
			String temp = boxes.get(i).replace("yyyyyy", count+"");
			temp = temp.replace("xxxxxx", name);
			System.out.println(temp);
			count++;
		}
		
		count = fromId;
		String temp = "";
		for(int i=0; i<boxes.size(); i++) {
			System.out.println("INSERT INTO hub_boxes(hub_id, boxes_id) VALUES ("+hubId+","+count+");");
			count++;
		}
		
		System.out.println("UPDATE box set active=true where id>="+fromId+";");
		
	}
	
	
	private static void generateBoxConfigAeonSAMHP01(int fromId, int hubId, String name) {
		
		List<String> boxes = new ArrayList<>(Arrays.asList(
				"box_open_status,box_size,box_type,code,driver_board) VALUES (yyyyyy,1,'NOTHING','CLOSE','B_SMALL','HUB_AUTO','zzzzzz','xxxxxx'); ",
				"box_open_status,box_size,box_type,code,driver_board) VALUES (yyyyyy,1,'NOTHING','CLOSE','B_MEDIUM','HUB_AUTO','zzzzzz','xxxxxx');",
				"box_open_status,box_size,box_type,code,driver_board) VALUES (yyyyyy,1,'NOTHING','CLOSE','B_SMALL','HUB_AUTO','zzzzzz','xxxxxx'); ",
				"box_open_status,box_size,box_type,code,driver_board) VALUES (yyyyyy,1,'NOTHING','CLOSE','B_MEDIUM','HUB_AUTO','zzzzzz','xxxxxx');",
				"box_open_status,box_size,box_type,code,driver_board) VALUES (yyyyyy,1,'NOTHING','CLOSE','B_MEDIUM','HUB_AUTO','zzzzzz','xxxxxx');",
				"box_open_status,box_size,box_type,code,driver_board) VALUES (yyyyyy,1,'NOTHING','CLOSE','B_LARGE','HUB_AUTO','zzzzzz','xxxxxx'); ",
				"box_open_status,box_size,box_type,code,driver_board) VALUES (yyyyyy,1,'NOTHING','CLOSE','B_SMALL','HUB_AUTO','zzzzzz','xxxxxx'); ",
				"box_open_status,box_size,box_type,code,driver_board) VALUES (yyyyyy,1,'NOTHING','CLOSE','B_MEDIUM','HUB_AUTO','zzzzzz','xxxxxx');",
				"box_open_status,box_size,box_type,code,driver_board) VALUES (yyyyyy,1,'NOTHING','CLOSE','B_SMALL','HUB_AUTO','zzzzzz','xxxxxx'); ",
				"box_open_status,box_size,box_type,code,driver_board) VALUES (yyyyyy,1,'NOTHING','CLOSE','B_MEDIUM','HUB_AUTO','zzzzzz','xxxxxx');",
				"box_open_status,box_size,box_type,code,driver_board) VALUES (yyyyyy,1,'NOTHING','CLOSE','B_MEDIUM','HUB_AUTO','zzzzzz','xxxxxx');",
				"box_open_status,box_size,box_type,code,driver_board) VALUES (yyyyyy,1,'NOTHING','CLOSE','B_LARGE','HUB_AUTO','zzzzzz','xxxxxx'); ",
				"box_open_status,box_size,box_type,code,driver_board) VALUES (yyyyyy,1,'NOTHING','CLOSE','B_SMALL','HUB_AUTO','zzzzzz','xxxxxx'); ",
				"box_open_status,box_size,box_type,code,driver_board) VALUES (yyyyyy,1,'NOTHING','CLOSE','B_LARGE','HUB_AUTO','zzzzzz','xxxxxx'); ",
				"box_open_status,box_size,box_type,code,driver_board) VALUES (yyyyyy,1,'NOTHING','CLOSE','B_LARGE','HUB_AUTO','zzzzzz','xxxxxx'); ",
				"box_open_status,box_size,box_type,code,driver_board) VALUES (yyyyyy,1,'NOTHING','CLOSE','B_SMALL','HUB_AUTO','zzzzzz','xxxxxx'); ",
				"box_open_status,box_size,box_type,code,driver_board) VALUES (yyyyyy,1,'NOTHING','CLOSE','B_MEDIUM','HUB_AUTO','zzzzzz','xxxxxx');",
				"box_open_status,box_size,box_type,code,driver_board) VALUES (yyyyyy,1,'NOTHING','CLOSE','B_SMALL','HUB_AUTO','zzzzzz','xxxxxx'); ",
				"box_open_status,box_size,box_type,code,driver_board) VALUES (yyyyyy,1,'NOTHING','CLOSE','B_MEDIUM','HUB_AUTO','zzzzzz','xxxxxx');",
				"box_open_status,box_size,box_type,code,driver_board) VALUES (yyyyyy,1,'NOTHING','CLOSE','B_MEDIUM','HUB_AUTO','zzzzzz','xxxxxx');",
				"box_open_status,box_size,box_type,code,driver_board) VALUES (yyyyyy,1,'NOTHING','CLOSE','B_LARGE','HUB_AUTO','zzzzzz','xxxxxx'); ",
				"box_open_status,box_size,box_type,code,driver_board) VALUES (yyyyyy,1,'NOTHING','CLOSE','B_SMALL','HUB_AUTO','zzzzzz','xxxxxx'); ",
				"box_open_status,box_size,box_type,code,driver_board) VALUES (yyyyyy,1,'NOTHING','CLOSE','B_MEDIUM','HUB_AUTO','zzzzzz','xxxxxx');",
				"box_open_status,box_size,box_type,code,driver_board) VALUES (yyyyyy,1,'NOTHING','CLOSE','B_SMALL','HUB_AUTO','zzzzzz','xxxxxx'); ",
				"box_open_status,box_size,box_type,code,driver_board) VALUES (yyyyyy,1,'NOTHING','CLOSE','B_MEDIUM','HUB_AUTO','zzzzzz','xxxxxx');",
				"box_open_status,box_size,box_type,code,driver_board) VALUES (yyyyyy,1,'NOTHING','CLOSE','B_MEDIUM','HUB_AUTO','zzzzzz','xxxxxx');",
				"box_open_status,box_size,box_type,code,driver_board) VALUES (yyyyyy,1,'NOTHING','CLOSE','B_LARGE','HUB_AUTO','zzzzzz','xxxxxx'); ",
				"box_open_status,box_size,box_type,code,driver_board) VALUES (yyyyyy,1,'NOTHING','CLOSE','B_SMALL','HUB_AUTO','zzzzzz','xxxxxx'); ",
				"box_open_status,box_size,box_type,code,driver_board) VALUES (yyyyyy,1,'NOTHING','CLOSE','B_MEDIUM','HUB_AUTO','zzzzzz','xxxxxx');",
				"box_open_status,box_size,box_type,code,driver_board) VALUES (yyyyyy,1,'NOTHING','CLOSE','B_SMALL','HUB_AUTO','zzzzzz','xxxxxx'); ",
				"box_open_status,box_size,box_type,code,driver_board) VALUES (yyyyyy,1,'NOTHING','CLOSE','B_MEDIUM','HUB_AUTO','zzzzzz','xxxxxx');",
				"box_open_status,box_size,box_type,code,driver_board) VALUES (yyyyyy,1,'NOTHING','CLOSE','B_MEDIUM','HUB_AUTO','zzzzzz','xxxxxx');",
				"box_open_status,box_size,box_type,code,driver_board) VALUES (yyyyyy,1,'NOTHING','CLOSE','B_LARGE','HUB_AUTO','zzzzzz','xxxxxx'); ",
				"box_open_status,box_size,box_type,code,driver_board) VALUES (yyyyyy,1,'NOTHING','CLOSE','B_SMALL','HUB_AUTO','zzzzzz','xxxxxx'); ",
				"box_open_status,box_size,box_type,code,driver_board) VALUES (yyyyyy,1,'NOTHING','CLOSE','B_MEDIUM','HUB_AUTO','zzzzzz','xxxxxx');",
				"box_open_status,box_size,box_type,code,driver_board) VALUES (yyyyyy,1,'NOTHING','CLOSE','B_SMALL','HUB_AUTO','zzzzzz','xxxxxx'); ",
				"box_open_status,box_size,box_type,code,driver_board) VALUES (yyyyyy,1,'NOTHING','CLOSE','B_MEDIUM','HUB_AUTO','zzzzzz','xxxxxx');",
				"box_open_status,box_size,box_type,code,driver_board) VALUES (yyyyyy,1,'NOTHING','CLOSE','B_MEDIUM','HUB_AUTO','zzzzzz','xxxxxx');",
				"box_open_status,box_size,box_type,code,driver_board) VALUES (yyyyyy,1,'NOTHING','CLOSE','B_LARGE','HUB_AUTO','zzzzzz','xxxxxx'); ",
				"box_open_status,box_size,box_type,code,driver_board) VALUES (yyyyyy,1,'NOTHING','CLOSE','B_SMALL','HUB_AUTO','zzzzzz','xxxxxx'); ",
				"box_open_status,box_size,box_type,code,driver_board) VALUES (yyyyyy,1,'NOTHING','CLOSE','B_MEDIUM','HUB_AUTO','zzzzzz','xxxxxx');",
				"box_open_status,box_size,box_type,code,driver_board) VALUES (yyyyyy,1,'NOTHING','CLOSE','B_SMALL','HUB_AUTO','zzzzzz','xxxxxx'); ",
				"box_open_status,box_size,box_type,code,driver_board) VALUES (yyyyyy,1,'NOTHING','CLOSE','B_MEDIUM','HUB_AUTO','zzzzzz','xxxxxx');",
				"box_open_status,box_size,box_type,code,driver_board) VALUES (yyyyyy,1,'NOTHING','CLOSE','B_MEDIUM','HUB_AUTO','zzzzzz','xxxxxx');",
				"box_open_status,box_size,box_type,code,driver_board) VALUES (yyyyyy,1,'NOTHING','CLOSE','B_LARGE','HUB_AUTO','zzzzzz','xxxxxx'); "
				));
		
		int count = fromId;
		for(int i=0; i<boxes.size(); i++) {
			String temp = boxes.get(i).replace("yyyyyy", count+"");
			temp = temp.replace("xxxxxx", name);
			// box number
			temp = temp.replace("zzzzzz", String.format("%02d", i+1));
			
			System.out.println(temp);
			count++;
		}
		
		count = fromId;
		String temp = "";
		for(int i=0; i<boxes.size(); i++) {
			System.out.println("INSERT INTO hub_boxes(hub_id, boxes_id) VALUES ("+hubId+","+count+");");
			count++;
		}
		
		System.out.println("UPDATE box set active=true where id>="+fromId+";");
		
	}
	
	private static void generateBoxConfigAeonSAMHP02(int fromId, int hubId, String name) {
		
		List<String> boxes = new ArrayList<>(Arrays.asList("INSERT INTO box(id, box_capacity, box_goods_status, box_open_status,box_size,box_type,code,driver_board) VALUES (yyyyyy,1,'NOTHING','CLOSE','B_SMALL','HUB_AUTO','zzzzzz','xxxxxx'); ",
				"INSERT INTO box(id, box_capacity, box_goods_status, box_open_status,box_size,box_type,code,driver_board) VALUES (yyyyyy,1,'NOTHING','CLOSE','B_MEDIUM','HUB_AUTO','zzzzzz','xxxxxx');",
				"INSERT INTO box(id, box_capacity, box_goods_status, box_open_status,box_size,box_type,code,driver_board) VALUES (yyyyyy,1,'NOTHING','CLOSE','B_SMALL','HUB_AUTO','zzzzzz','xxxxxx'); ",
				"INSERT INTO box(id, box_capacity, box_goods_status, box_open_status,box_size,box_type,code,driver_board) VALUES (yyyyyy,1,'NOTHING','CLOSE','B_MEDIUM','HUB_AUTO','zzzzzz','xxxxxx');",
				"INSERT INTO box(id, box_capacity, box_goods_status, box_open_status,box_size,box_type,code,driver_board) VALUES (yyyyyy,1,'NOTHING','CLOSE','B_MEDIUM','HUB_AUTO','zzzzzz','xxxxxx');",
				"INSERT INTO box(id, box_capacity, box_goods_status, box_open_status,box_size,box_type,code,driver_board) VALUES (yyyyyy,1,'NOTHING','CLOSE','B_LARGE','HUB_AUTO','zzzzzz','xxxxxx'); ",
				"INSERT INTO box(id, box_capacity, box_goods_status, box_open_status,box_size,box_type,code,driver_board) VALUES (yyyyyy,1,'NOTHING','CLOSE','B_SMALL','HUB_AUTO','zzzzzz','xxxxxx'); ",
				"INSERT INTO box(id, box_capacity, box_goods_status, box_open_status,box_size,box_type,code,driver_board) VALUES (yyyyyy,1,'NOTHING','CLOSE','B_MEDIUM','HUB_AUTO','zzzzzz','xxxxxx');",
				"INSERT INTO box(id, box_capacity, box_goods_status, box_open_status,box_size,box_type,code,driver_board) VALUES (yyyyyy,1,'NOTHING','CLOSE','B_SMALL','HUB_AUTO','zzzzzz','xxxxxx'); ",
				"INSERT INTO box(id, box_capacity, box_goods_status, box_open_status,box_size,box_type,code,driver_board) VALUES (yyyyyy,1,'NOTHING','CLOSE','B_MEDIUM','HUB_AUTO','zzzzzz','xxxxxx');",
				"INSERT INTO box(id, box_capacity, box_goods_status, box_open_status,box_size,box_type,code,driver_board) VALUES (yyyyyy,1,'NOTHING','CLOSE','B_MEDIUM','HUB_AUTO','zzzzzz','xxxxxx');",
				"INSERT INTO box(id, box_capacity, box_goods_status, box_open_status,box_size,box_type,code,driver_board) VALUES (yyyyyy,1,'NOTHING','CLOSE','B_LARGE','HUB_AUTO','zzzzzz','xxxxxx'); ",
				"INSERT INTO box(id, box_capacity, box_goods_status, box_open_status,box_size,box_type,code,driver_board) VALUES (yyyyyy,1,'NOTHING','CLOSE','B_SMALL','HUB_AUTO','zzzzzz','xxxxxx'); ",
				"INSERT INTO box(id, box_capacity, box_goods_status, box_open_status,box_size,box_type,code,driver_board) VALUES (yyyyyy,1,'NOTHING','CLOSE','B_MEDIUM','HUB_AUTO','zzzzzz','xxxxxx');",
				"INSERT INTO box(id, box_capacity, box_goods_status, box_open_status,box_size,box_type,code,driver_board) VALUES (yyyyyy,1,'NOTHING','CLOSE','B_SMALL','HUB_AUTO','zzzzzz','xxxxxx'); ",
				"INSERT INTO box(id, box_capacity, box_goods_status, box_open_status,box_size,box_type,code,driver_board) VALUES (yyyyyy,1,'NOTHING','CLOSE','B_MEDIUM','HUB_AUTO','zzzzzz','xxxxxx');",
				"INSERT INTO box(id, box_capacity, box_goods_status, box_open_status,box_size,box_type,code,driver_board) VALUES (yyyyyy,1,'NOTHING','CLOSE','B_MEDIUM','HUB_AUTO','zzzzzz','xxxxxx');",
				"INSERT INTO box(id, box_capacity, box_goods_status, box_open_status,box_size,box_type,code,driver_board) VALUES (yyyyyy,1,'NOTHING','CLOSE','B_LARGE','HUB_AUTO','zzzzzz','xxxxxx'); ",
				"INSERT INTO box(id, box_capacity, box_goods_status, box_open_status,box_size,box_type,code,driver_board) VALUES (yyyyyy,1,'NOTHING','CLOSE','B_SMALL','HUB_AUTO','zzzzzz','xxxxxx'); ",
				"INSERT INTO box(id, box_capacity, box_goods_status, box_open_status,box_size,box_type,code,driver_board) VALUES (yyyyyy,1,'NOTHING','CLOSE','B_MEDIUM','HUB_AUTO','zzzzzz','xxxxxx');",
				"INSERT INTO box(id, box_capacity, box_goods_status, box_open_status,box_size,box_type,code,driver_board) VALUES (yyyyyy,1,'NOTHING','CLOSE','B_SMALL','HUB_AUTO','zzzzzz','xxxxxx'); ",
				"INSERT INTO box(id, box_capacity, box_goods_status, box_open_status,box_size,box_type,code,driver_board) VALUES (yyyyyy,1,'NOTHING','CLOSE','B_MEDIUM','HUB_AUTO','zzzzzz','xxxxxx');",
				"INSERT INTO box(id, box_capacity, box_goods_status, box_open_status,box_size,box_type,code,driver_board) VALUES (yyyyyy,1,'NOTHING','CLOSE','B_MEDIUM','HUB_AUTO','zzzzzz','xxxxxx');",
				"INSERT INTO box(id, box_capacity, box_goods_status, box_open_status,box_size,box_type,code,driver_board) VALUES (yyyyyy,1,'NOTHING','CLOSE','B_LARGE','HUB_AUTO','zzzzzz','xxxxxx'); ",
				"INSERT INTO box(id, box_capacity, box_goods_status, box_open_status,box_size,box_type,code,driver_board) VALUES (yyyyyy,1,'NOTHING','CLOSE','B_SMALL','HUB_AUTO','zzzzzz','xxxxxx'); ",
				"INSERT INTO box(id, box_capacity, box_goods_status, box_open_status,box_size,box_type,code,driver_board) VALUES (yyyyyy,1,'NOTHING','CLOSE','B_MEDIUM','HUB_AUTO','zzzzzz','xxxxxx');",
				"INSERT INTO box(id, box_capacity, box_goods_status, box_open_status,box_size,box_type,code,driver_board) VALUES (yyyyyy,1,'NOTHING','CLOSE','B_SMALL','HUB_AUTO','zzzzzz','xxxxxx'); ",
				"INSERT INTO box(id, box_capacity, box_goods_status, box_open_status,box_size,box_type,code,driver_board) VALUES (yyyyyy,1,'NOTHING','CLOSE','B_MEDIUM','HUB_AUTO','zzzzzz','xxxxxx');",
				"INSERT INTO box(id, box_capacity, box_goods_status, box_open_status,box_size,box_type,code,driver_board) VALUES (yyyyyy,1,'NOTHING','CLOSE','B_MEDIUM','HUB_AUTO','zzzzzz','xxxxxx');",
				"INSERT INTO box(id, box_capacity, box_goods_status, box_open_status,box_size,box_type,code,driver_board) VALUES (yyyyyy,1,'NOTHING','CLOSE','B_LARGE','HUB_AUTO','zzzzzz','xxxxxx'); ",
				"INSERT INTO box(id, box_capacity, box_goods_status, box_open_status,box_size,box_type,code,driver_board) VALUES (yyyyyy,1,'NOTHING','CLOSE','B_SMALL','HUB_AUTO','zzzzzz','xxxxxx'); ",
				"INSERT INTO box(id, box_capacity, box_goods_status, box_open_status,box_size,box_type,code,driver_board) VALUES (yyyyyy,1,'NOTHING','CLOSE','B_MEDIUM','HUB_AUTO','zzzzzz','xxxxxx');",
				"INSERT INTO box(id, box_capacity, box_goods_status, box_open_status,box_size,box_type,code,driver_board) VALUES (yyyyyy,1,'NOTHING','CLOSE','B_SMALL','HUB_AUTO','zzzzzz','xxxxxx'); ",
				"INSERT INTO box(id, box_capacity, box_goods_status, box_open_status,box_size,box_type,code,driver_board) VALUES (yyyyyy,1,'NOTHING','CLOSE','B_MEDIUM','HUB_AUTO','zzzzzz','xxxxxx');",
				"INSERT INTO box(id, box_capacity, box_goods_status, box_open_status,box_size,box_type,code,driver_board) VALUES (yyyyyy,1,'NOTHING','CLOSE','B_MEDIUM','HUB_AUTO','zzzzzz','xxxxxx');",
				"INSERT INTO box(id, box_capacity, box_goods_status, box_open_status,box_size,box_type,code,driver_board) VALUES (yyyyyy,1,'NOTHING','CLOSE','B_LARGE','HUB_AUTO','zzzzzz','xxxxxx'); ",
				"INSERT INTO box(id, box_capacity, box_goods_status, box_open_status,box_size,box_type,code,driver_board) VALUES (yyyyyy,1,'NOTHING','CLOSE','B_SMALL','HUB_AUTO','zzzzzz','xxxxxx'); ",
				"INSERT INTO box(id, box_capacity, box_goods_status, box_open_status,box_size,box_type,code,driver_board) VALUES (yyyyyy,1,'NOTHING','CLOSE','B_LARGE','HUB_AUTO','zzzzzz','xxxxxx'); ",
				"INSERT INTO box(id, box_capacity, box_goods_status, box_open_status,box_size,box_type,code,driver_board) VALUES (yyyyyy,1,'NOTHING','CLOSE','B_LARGE','HUB_AUTO','zzzzzz','xxxxxx'); ",
				"INSERT INTO box(id, box_capacity, box_goods_status, box_open_status,box_size,box_type,code,driver_board) VALUES (yyyyyy,1,'NOTHING','CLOSE','B_SMALL','HUB_AUTO','zzzzzz','xxxxxx'); ",
				"INSERT INTO box(id, box_capacity, box_goods_status, box_open_status,box_size,box_type,code,driver_board) VALUES (yyyyyy,1,'NOTHING','CLOSE','B_MEDIUM','HUB_AUTO','zzzzzz','xxxxxx');",
				"INSERT INTO box(id, box_capacity, box_goods_status, box_open_status,box_size,box_type,code,driver_board) VALUES (yyyyyy,1,'NOTHING','CLOSE','B_SMALL','HUB_AUTO','zzzzzz','xxxxxx'); ",
				"INSERT INTO box(id, box_capacity, box_goods_status, box_open_status,box_size,box_type,code,driver_board) VALUES (yyyyyy,1,'NOTHING','CLOSE','B_MEDIUM','HUB_AUTO','zzzzzz','xxxxxx');",
				"INSERT INTO box(id, box_capacity, box_goods_status, box_open_status,box_size,box_type,code,driver_board) VALUES (yyyyyy,1,'NOTHING','CLOSE','B_MEDIUM','HUB_AUTO','zzzzzz','xxxxxx');",
				"INSERT INTO box(id, box_capacity, box_goods_status, box_open_status,box_size,box_type,code,driver_board) VALUES (yyyyyy,1,'NOTHING','CLOSE','B_LARGE','HUB_AUTO','zzzzzz','xxxxxx'); "
				));
		
		int count = fromId;
		for(int i=0; i<boxes.size(); i++) {
			String temp = boxes.get(i).replace("yyyyyy", count+"");
			temp = temp.replace("xxxxxx", name);
			// box number
			temp = temp.replace("zzzzzz", String.format("%02d", i+1));
			
			System.out.println(temp);
			count++;
		}
		
		count = fromId;
		String temp = "";
		for(int i=0; i<boxes.size(); i++) {
			System.out.println("INSERT INTO hub_boxes(hub_id, boxes_id) VALUES ("+hubId+","+count+");");
			count++;
		}
		
		System.out.println("UPDATE box set active=true where id>="+fromId+";");
		
	}
	
	private static void generateBoxConfigAeonSAMHP03(int fromId, int hubId, String name) {
		
		List<String> boxes = new ArrayList<>(Arrays.asList(
				"INSERT INTO box(id, box_capacity, box_goods_status, box_open_status,box_size,box_type,code,driver_board) VALUES (yyyyyy,1,'NOTHING','CLOSE','B_SMALL','HUB_AUTO','zzzzzz','xxxxxx'); ",
				"INSERT INTO box(id, box_capacity, box_goods_status, box_open_status,box_size,box_type,code,driver_board) VALUES (yyyyyy,1,'NOTHING','CLOSE','B_MEDIUM','HUB_AUTO','zzzzzz','xxxxxx');",
				"INSERT INTO box(id, box_capacity, box_goods_status, box_open_status,box_size,box_type,code,driver_board) VALUES (yyyyyy,1,'NOTHING','CLOSE','B_SMALL','HUB_AUTO','zzzzzz','xxxxxx'); ",
				"INSERT INTO box(id, box_capacity, box_goods_status, box_open_status,box_size,box_type,code,driver_board) VALUES (yyyyyy,1,'NOTHING','CLOSE','B_MEDIUM','HUB_AUTO','zzzzzz','xxxxxx');",
				"INSERT INTO box(id, box_capacity, box_goods_status, box_open_status,box_size,box_type,code,driver_board) VALUES (yyyyyy,1,'NOTHING','CLOSE','B_MEDIUM','HUB_AUTO','zzzzzz','xxxxxx');",
				"INSERT INTO box(id, box_capacity, box_goods_status, box_open_status,box_size,box_type,code,driver_board) VALUES (yyyyyy,1,'NOTHING','CLOSE','B_LARGE','HUB_AUTO','zzzzzz','xxxxxx'); ",
				"INSERT INTO box(id, box_capacity, box_goods_status, box_open_status,box_size,box_type,code,driver_board) VALUES (yyyyyy,1,'NOTHING','CLOSE','B_SMALL','HUB_AUTO','zzzzzz','xxxxxx'); ",
				"INSERT INTO box(id, box_capacity, box_goods_status, box_open_status,box_size,box_type,code,driver_board) VALUES (yyyyyy,1,'NOTHING','CLOSE','B_MEDIUM','HUB_AUTO','zzzzzz','xxxxxx');",
				"INSERT INTO box(id, box_capacity, box_goods_status, box_open_status,box_size,box_type,code,driver_board) VALUES (yyyyyy,1,'NOTHING','CLOSE','B_SMALL','HUB_AUTO','zzzzzz','xxxxxx'); ",
				"INSERT INTO box(id, box_capacity, box_goods_status, box_open_status,box_size,box_type,code,driver_board) VALUES (yyyyyy,1,'NOTHING','CLOSE','B_MEDIUM','HUB_AUTO','zzzzzz','xxxxxx');",
				"INSERT INTO box(id, box_capacity, box_goods_status, box_open_status,box_size,box_type,code,driver_board) VALUES (yyyyyy,1,'NOTHING','CLOSE','B_MEDIUM','HUB_AUTO','zzzzzz','xxxxxx');",
				"INSERT INTO box(id, box_capacity, box_goods_status, box_open_status,box_size,box_type,code,driver_board) VALUES (yyyyyy,1,'NOTHING','CLOSE','B_LARGE','HUB_AUTO','zzzzzz','xxxxxx'); ",
				"INSERT INTO box(id, box_capacity, box_goods_status, box_open_status,box_size,box_type,code,driver_board) VALUES (yyyyyy,1,'NOTHING','CLOSE','B_SMALL','HUB_AUTO','zzzzzz','xxxxxx'); ",
				"INSERT INTO box(id, box_capacity, box_goods_status, box_open_status,box_size,box_type,code,driver_board) VALUES (yyyyyy,1,'NOTHING','CLOSE','B_MEDIUM','HUB_AUTO','zzzzzz','xxxxxx');",
				"INSERT INTO box(id, box_capacity, box_goods_status, box_open_status,box_size,box_type,code,driver_board) VALUES (yyyyyy,1,'NOTHING','CLOSE','B_SMALL','HUB_AUTO','zzzzzz','xxxxxx'); ",
				"INSERT INTO box(id, box_capacity, box_goods_status, box_open_status,box_size,box_type,code,driver_board) VALUES (yyyyyy,1,'NOTHING','CLOSE','B_MEDIUM','HUB_AUTO','zzzzzz','xxxxxx');",
				"INSERT INTO box(id, box_capacity, box_goods_status, box_open_status,box_size,box_type,code,driver_board) VALUES (yyyyyy,1,'NOTHING','CLOSE','B_MEDIUM','HUB_AUTO','zzzzzz','xxxxxx');",
				"INSERT INTO box(id, box_capacity, box_goods_status, box_open_status,box_size,box_type,code,driver_board) VALUES (yyyyyy,1,'NOTHING','CLOSE','B_LARGE','HUB_AUTO','zzzzzz','xxxxxx'); ",
				"INSERT INTO box(id, box_capacity, box_goods_status, box_open_status,box_size,box_type,code,driver_board) VALUES (yyyyyy,1,'NOTHING','CLOSE','B_SMALL','HUB_AUTO','zzzzzz','xxxxxx'); ",
				"INSERT INTO box(id, box_capacity, box_goods_status, box_open_status,box_size,box_type,code,driver_board) VALUES (yyyyyy,1,'NOTHING','CLOSE','B_MEDIUM','HUB_AUTO','zzzzzz','xxxxxx');",
				"INSERT INTO box(id, box_capacity, box_goods_status, box_open_status,box_size,box_type,code,driver_board) VALUES (yyyyyy,1,'NOTHING','CLOSE','B_SMALL','HUB_AUTO','zzzzzz','xxxxxx'); ",
				"INSERT INTO box(id, box_capacity, box_goods_status, box_open_status,box_size,box_type,code,driver_board) VALUES (yyyyyy,1,'NOTHING','CLOSE','B_MEDIUM','HUB_AUTO','zzzzzz','xxxxxx');",
				"INSERT INTO box(id, box_capacity, box_goods_status, box_open_status,box_size,box_type,code,driver_board) VALUES (yyyyyy,1,'NOTHING','CLOSE','B_MEDIUM','HUB_AUTO','zzzzzz','xxxxxx');",
				"INSERT INTO box(id, box_capacity, box_goods_status, box_open_status,box_size,box_type,code,driver_board) VALUES (yyyyyy,1,'NOTHING','CLOSE','B_LARGE','HUB_AUTO','zzzzzz','xxxxxx'); ",
				"INSERT INTO box(id, box_capacity, box_goods_status, box_open_status,box_size,box_type,code,driver_board) VALUES (yyyyyy,1,'NOTHING','CLOSE','B_SMALL','HUB_AUTO','zzzzzz','xxxxxx'); ",
				"INSERT INTO box(id, box_capacity, box_goods_status, box_open_status,box_size,box_type,code,driver_board) VALUES (yyyyyy,1,'NOTHING','CLOSE','B_LARGE','HUB_AUTO','zzzzzz','xxxxxx'); ",
				"INSERT INTO box(id, box_capacity, box_goods_status, box_open_status,box_size,box_type,code,driver_board) VALUES (yyyyyy,1,'NOTHING','CLOSE','B_LARGE','HUB_AUTO','zzzzzz','xxxxxx'); ",
				"INSERT INTO box(id, box_capacity, box_goods_status, box_open_status,box_size,box_type,code,driver_board) VALUES (yyyyyy,1,'NOTHING','CLOSE','B_SMALL','HUB_AUTO','zzzzzz','xxxxxx'); ",
				"INSERT INTO box(id, box_capacity, box_goods_status, box_open_status,box_size,box_type,code,driver_board) VALUES (yyyyyy,1,'NOTHING','CLOSE','B_MEDIUM','HUB_AUTO','zzzzzz','xxxxxx');",
				"INSERT INTO box(id, box_capacity, box_goods_status, box_open_status,box_size,box_type,code,driver_board) VALUES (yyyyyy,1,'NOTHING','CLOSE','B_SMALL','HUB_AUTO','zzzzzz','xxxxxx'); ",
				"INSERT INTO box(id, box_capacity, box_goods_status, box_open_status,box_size,box_type,code,driver_board) VALUES (yyyyyy,1,'NOTHING','CLOSE','B_MEDIUM','HUB_AUTO','zzzzzz','xxxxxx');",
				"INSERT INTO box(id, box_capacity, box_goods_status, box_open_status,box_size,box_type,code,driver_board) VALUES (yyyyyy,1,'NOTHING','CLOSE','B_MEDIUM','HUB_AUTO','zzzzzz','xxxxxx');",
				"INSERT INTO box(id, box_capacity, box_goods_status, box_open_status,box_size,box_type,code,driver_board) VALUES (yyyyyy,1,'NOTHING','CLOSE','B_LARGE','HUB_AUTO','zzzzzz','xxxxxx'); "
				));
		
		int count = fromId;
		for(int i=0; i<boxes.size(); i++) {
			String temp = boxes.get(i).replace("yyyyyy", count+"");
			temp = temp.replace("xxxxxx", name);
			// box number
			temp = temp.replace("zzzzzz", String.format("%02d", i+1));
			
			System.out.println(temp);
			count++;
		}
		
		count = fromId;
		String temp = "";
		for(int i=0; i<boxes.size(); i++) {
			System.out.println("INSERT INTO hub_boxes(hub_id, boxes_id) VALUES ("+hubId+","+count+");");
			count++;
		}
		
		System.out.println("UPDATE box set active=true where id>="+fromId+";");
		
	}
}
