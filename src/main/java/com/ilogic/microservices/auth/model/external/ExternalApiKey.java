package com.ilogic.microservices.auth.model.external;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import javax.persistence.CascadeType;
import javax.persistence.Column;
import javax.persistence.ElementCollection;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.ManyToOne;
import javax.persistence.OneToMany;
import javax.validation.constraints.NotNull;

import org.hibernate.validator.constraints.NotBlank;

import com.ilogic.microservices.auth.model.Contact;
import com.ilogic.microservices.auth.util.AuthConstant;

@Entity
public class ExternalApiKey {
	@Id
	@GeneratedValue(strategy = GenerationType.AUTO)
	private Long id;

	@Column(unique = true)
	private String serviceId;
	@ManyToOne
	private Contact serviceInfo;

	private String serviceName;

	private boolean isActive;

	private Date expiredDate;

	@NotNull
	@NotBlank
	private String apiKey;

	// Default 7 days - 168 hours
	private Long boxUsageTimeInHours = new Long(168);
	// IMMEDIATELY or LATER
	private String reservationMode;
	// MULTI_BOXES or SINGLE_BOX for an order
	private String boxMode = AuthConstant.SINGLE_BOX;	
	// Send SMS/Email to Customer
	private boolean sms = true;
	private boolean email = true;
	// Charge using fee when Customer collects the shipment
	private boolean usingCharge = true;
	// Charge overtime fee when Customer collects the shipment
	private boolean overtimeCharge = true;
	// Send report about the shipments still in Locker
	private boolean lockerReport = false;
	private String reportHour;
	private boolean reminder = false;
	private boolean collectAtIlogic = true;

	// B2CPD-1681: begin
	@OneToMany(cascade = CascadeType.ALL, fetch = FetchType.LAZY, mappedBy = "externalApiKey", orphanRemoval = true)
	private List<ExternalOrderStatusMapping> statusMapping = new ArrayList<ExternalOrderStatusMapping>();

	@OneToMany(cascade = CascadeType.ALL, fetch = FetchType.LAZY, mappedBy = "externalApiKey", orphanRemoval = true)
	private List<ExternalPartnerApi> partnerApi = new ArrayList<ExternalPartnerApi>();
	// B2CPD-1681: end
	
	// Custom Configs for Email - SMS: begin
	@OneToMany(cascade = CascadeType.ALL, fetch = FetchType.LAZY, mappedBy = "externalApiKey", orphanRemoval = true)
	private List<ExternalPartnerCustomConfig> customConfigs = new ArrayList<ExternalPartnerCustomConfig>();
	// Custom Configs for Email - SMS:  end
	

	// API or FTP
	private String integrationMode;
	private String apiVersion;
	private String ftpServer;
	private String ftpPort;
	private String ftpUsername;
	private String ftpPassword;
	private String ftpSource;
	private String ftpDataFormat;
	private String pricingSchema;

	// Enable to add/remove staff
	private boolean manageStaff = false;

	// Locker Configuration
	private Boolean pickupSignature;
	
	// Biz website configuration
	
	private Boolean createOrder;
	private Boolean uploadOrder;
	
	@ElementCollection(targetClass = String.class)
	private List<String> createOrderAccounts = new ArrayList<String>();
	
	// Service Point
    @ElementCollection(targetClass = String.class)
	private List<String> hubCodes;
    
    // Box Booking
    private String autoHubType;
    @ElementCollection(targetClass = String.class)
	private List<String> autoHubCodes;
	
    private Boolean mapPartnerHubCode;
	// po-order - dhl-order begin
	@OneToMany(cascade = CascadeType.ALL, fetch = FetchType.LAZY, mappedBy = "externalApiKey")
	private List<ExternalPartnerHub> partnerHubs = new ArrayList<ExternalPartnerHub>();
	// po-order - dhl-order end
	
	private Boolean useCustomConfig;
	private Boolean autoGenerateWaybill;
	private String waybillPrefix;
	
	private Boolean saasService;
	private Boolean dropOffService;
	private Boolean returnService;

	private Boolean reportRole;
	private Boolean boxRole;
	private Boolean monitorBoxRole;
	private Boolean boxBookingRole;
	private Boolean staffRole;
	private Boolean staffRolePermission;
	
	private Boolean trackApi;
	
	// partner account begin
	@OneToMany(cascade = CascadeType.ALL, fetch = FetchType.LAZY, mappedBy = "externalApiKey")
	private List<ExternalPartnerAccount> partnerAccounts = new ArrayList<ExternalPartnerAccount>();
	// partner account end

	// MULTI_ORDERS or SINGLE_ORDER for an order
	private String orderMode = AuthConstant.SINGLE_ORDER;
	
	private Boolean autoCleanBox;
	private Integer waitingTime;
	
	private Boolean showOtp;
	
	// used for aeon
	private Boolean sameSenderAndReceiver;
	
	private Boolean overdueChecking;
	private Boolean fromReservedDate;
	private Boolean fromDropOffDate;
	
	private Boolean fixedOverdueTime;
	private Long overdueWaitingTime;
	
	// used for partner
	private Boolean collectOverduePartial;
	
	@ElementCollection(targetClass = String.class)
	private List<String> roles;
	
	@ElementCollection(targetClass = String.class)
	private List<String> goodsCategories;
	
	private Boolean showCustomerInfo;
	
	private String signatureFolder;
	
	@Column(columnDefinition = "TEXT")
	private String extraParams;
	
	private Boolean shortenSmsWaybill;
	private Integer shortenSmsLastCharacter;
	
	private Boolean findByLastWaybill;
	private Integer findByLastWaybillCharacter;
	
	private Boolean connectPartnerHub;
	
	@ElementCollection(targetClass = String.class)
	private List<String> ownHubProfiles = new ArrayList<String>();
	
	@ElementCollection(targetClass = String.class)
	private List<String> partnerHubProfiles = new ArrayList<String>();
	
	private Boolean overdueFastCheck;
	
	@ElementCollection(targetClass = String.class)
	private List<String> instantOrderHubCodes = new ArrayList<String>();
	
	private String orderLimitPerDay;
	
	public String getServiceId() {
		return serviceId;
	}

	public void setServiceId(String serviceId) {
		this.serviceId = serviceId;
	}

	public String getApiKey() {
		return apiKey;
	}

	public void setApiKey(String apiKey) {
		this.apiKey = apiKey;
	}

	public String getServiceName() {
		return serviceName;
	}

	public void setServiceName(String serviceName) {
		this.serviceName = serviceName;
	}

	public boolean isActive() {
		return isActive;
	}

	public void setActive(boolean isActive) {
		this.isActive = isActive;
	}

	public Date getExpiredDate() {
		return expiredDate;
	}

	public void setExpiredDate(Date expiredDate) {
		this.expiredDate = expiredDate;
	}

	public Contact getServiceInfo() {
		return serviceInfo;
	}

	public void setServiceInfo(Contact serviceInfo) {
		this.serviceInfo = serviceInfo;
	}

	public boolean isSms() {
		return sms;
	}

	public void setSms(boolean sms) {
		this.sms = sms;
	}

	public boolean isEmail() {
		return email;
	}

	public void setEmail(boolean email) {
		this.email = email;
	}

	public Long getBoxUsageTimeInHours() {
		return boxUsageTimeInHours;
	}

	public void setBoxUsageTimeInHours(Long boxUsageTimeInHours) {
		this.boxUsageTimeInHours = boxUsageTimeInHours;
	}

	public boolean isOvertimeCharge() {
		return overtimeCharge;
	}

	public void setOvertimeCharge(boolean overtimeCharge) {
		this.overtimeCharge = overtimeCharge;
	}

	public boolean isLockerReport() {
		return lockerReport;
	}

	public void setLockerReport(boolean lockerReport) {
		this.lockerReport = lockerReport;
	}

	public String getFtpServer() {
		return ftpServer;
	}

	public void setFtpServer(String ftpServer) {
		this.ftpServer = ftpServer;
	}

	public String getFtpPort() {
		return ftpPort;
	}

	public void setFtpPort(String ftpPort) {
		this.ftpPort = ftpPort;
	}

	public String getFtpUsername() {
		return ftpUsername;
	}

	public void setFtpUsername(String ftpUsername) {
		this.ftpUsername = ftpUsername;
	}

	public String getFtpPassword() {
		return ftpPassword;
	}

	public void setFtpPassword(String ftpPassword) {
		this.ftpPassword = ftpPassword;
	}

	public String getIntegrationMode() {
		return integrationMode;
	}

	public void setIntegrationMode(String integrationMode) {
		this.integrationMode = integrationMode;
	}

	public String getPricingSchema() {
		return pricingSchema;
	}

	public void setPricingSchema(String pricingSchema) {
		this.pricingSchema = pricingSchema;
	}

	public String getReservationMode() {
		return reservationMode;
	}

	public void setReservationMode(String reservationMode) {
		this.reservationMode = reservationMode;
	}

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public List<ExternalOrderStatusMapping> getStatusMapping() {
		return statusMapping;
	}

	public void setStatusMapping(List<ExternalOrderStatusMapping> statusMapping) {
		this.statusMapping = statusMapping;
	}

	public boolean reserveLater() {
		return (this.getReservationMode() != null) && (AuthConstant.RESERVE_LATER.equals(this.getReservationMode()));
	}

	public List<ExternalPartnerApi> getPartnerApi() {
		return partnerApi;
	}

	public void setPartnerApi(List<ExternalPartnerApi> partnerApi) {
		this.partnerApi = partnerApi;
	}

	public boolean isReminder() {
		return reminder;
	}

	public void setReminder(boolean reminder) {
		this.reminder = reminder;
	}

	public boolean isCollectAtIlogic() {
		return collectAtIlogic;
	}

	public void setCollectAtIlogic(boolean collectAtIlogic) {
		this.collectAtIlogic = collectAtIlogic;
	}

	public String getFtpDataFormat() {
		return ftpDataFormat;
	}

	public void setFtpDataFormat(String ftpDataFormat) {
		this.ftpDataFormat = ftpDataFormat;
	}

	public String getFtpSource() {
		return ftpSource;
	}

	public void setFtpSource(String ftpSource) {
		this.ftpSource = ftpSource;
	}

	public String getReportHour() {
		return reportHour;
	}

	public void setReportHour(String reportHour) {
		this.reportHour = reportHour;
	}

	public String getBoxMode() {
		return boxMode;
	}

	public void setBoxMode(String boxMode) {
		this.boxMode = boxMode;
	}

	public boolean isManageStaff() {
		return manageStaff;
	}

	public void setManageStaff(boolean manageStaff) {
		this.manageStaff = manageStaff;
	}

	public Boolean getPickupSignature() {
		return pickupSignature;
	}

	public void setPickupSignature(Boolean pickupSignature) {
		this.pickupSignature = pickupSignature;
	}

	public Boolean getCreateOrder() {
		return createOrder;
	}

	public void setCreateOrder(Boolean createOrder) {
		this.createOrder = createOrder;
	}

	public Boolean getUploadOrder() {
		return uploadOrder;
	}

	public void setUploadOrder(Boolean uploadOrder) {
		this.uploadOrder = uploadOrder;
	}

	public List<String> getHubCodes() {
		return hubCodes;
	}

	public void setHubCodes(List<String> hubCodes) {
		this.hubCodes = hubCodes;
	}

	public List<String> getCreateOrderAccounts() {
		return createOrderAccounts;
	}

	public void setCreateOrderAccounts(List<String> createOrderAccounts) {
		this.createOrderAccounts = createOrderAccounts;
	}

	public List<String> getAutoHubCodes() {
		return autoHubCodes;
	}

	public void setAutoHubCodes(List<String> autoHubCodes) {
		this.autoHubCodes = autoHubCodes;
	}

	public String getApiVersion() {
		return apiVersion;
	}

	public void setApiVersion(String apiVersion) {
		this.apiVersion = apiVersion;
	}

	public List<ExternalPartnerCustomConfig> getCustomConfigs() {
		return customConfigs;
	}

	public void setCustomConfigs(List<ExternalPartnerCustomConfig> customConfigs) {
		this.customConfigs = customConfigs;
	}

	public Boolean getAutoGenerateWaybill() {
		return autoGenerateWaybill;
	}

	public void setAutoGenerateWaybill(Boolean autoGenerateWaybill) {
		this.autoGenerateWaybill = autoGenerateWaybill;
	}

	public Boolean getUseCustomConfig() {
		return useCustomConfig;
	}

	public void setUseCustomConfig(Boolean useCustomConfig) {
		this.useCustomConfig = useCustomConfig;
	}

	public Boolean getSaasService() {
		return saasService;
	}

	public void setSaasService(Boolean saasService) {
		this.saasService = saasService;
	}

	public Boolean getDropOffService() {
		return dropOffService;
	}

	public void setDropOffService(Boolean dropOffService) {
		this.dropOffService = dropOffService;
	}

	public Boolean getReturnService() {
		return returnService;
	}

	public void setReturnService(Boolean returnService) {
		this.returnService = returnService;
	}

	public String getWaybillPrefix() {
		return waybillPrefix;
	}

	public void setWaybillPrefix(String waybillPrefix) {
		this.waybillPrefix = waybillPrefix;
	}

	public Boolean getTrackApi() {
		return trackApi;
	}

	public void setTrackApi(Boolean trackApi) {
		this.trackApi = trackApi;
	}

	public List<ExternalPartnerAccount> getPartnerAccounts() {
		return partnerAccounts;
	}

	public void setPartnerAccounts(List<ExternalPartnerAccount> partnerAccounts) {
		this.partnerAccounts = partnerAccounts;
	}

	public List<ExternalPartnerHub> getPartnerHubs() {
		return partnerHubs;
	}

	public void setPartnerHubs(List<ExternalPartnerHub> partnerHubs) {
		this.partnerHubs = partnerHubs;
	}

	public String getOrderMode() {
		return orderMode;
	}

	public void setOrderMode(String orderMode) {
		this.orderMode = orderMode;
	}

	public Boolean getAutoCleanBox() {
		return autoCleanBox;
	}

	public void setAutoCleanBox(Boolean autoCleanBox) {
		this.autoCleanBox = autoCleanBox;
	}

	public Integer getWaitingTime() {
		return waitingTime;
	}

	public void setWaitingTime(Integer waitingTime) {
		this.waitingTime = waitingTime;
	}

	public Boolean getShowOtp() {
		return showOtp;
	}

	public void setShowOtp(Boolean showOtp) {
		this.showOtp = showOtp;
	}

	public Boolean getReportRole() {
		return reportRole;
	}

	public void setReportRole(Boolean reportRole) {
		this.reportRole = reportRole;
	}

	public Boolean getBoxRole() {
		return boxRole;
	}

	public void setBoxRole(Boolean boxRole) {
		this.boxRole = boxRole;
	}

	public Boolean getBoxBookingRole() {
		return boxBookingRole;
	}

	public void setBoxBookingRole(Boolean boxBookingRole) {
		this.boxBookingRole = boxBookingRole;
	}

	public Boolean getStaffRole() {
		return staffRole;
	}

	public void setStaffRole(Boolean staffRole) {
		this.staffRole = staffRole;
	}

	public Boolean getSameSenderAndReceiver() {
		return sameSenderAndReceiver;
	}

	public void setSameSenderAndReceiver(Boolean sameSenderAndReceiver) {
		this.sameSenderAndReceiver = sameSenderAndReceiver;
	}

	public Boolean getOverdueChecking() {
		return overdueChecking;
	}

	public void setOverdueChecking(Boolean overdueChecking) {
		this.overdueChecking = overdueChecking;
	}

	public boolean isUsingCharge() {
		return usingCharge;
	}

	public void setUsingCharge(boolean usingCharge) {
		this.usingCharge = usingCharge;
	}

	public Boolean getCollectOverduePartial() {
		return collectOverduePartial;
	}

	public void setCollectOverduePartial(Boolean collectOverduePartial) {
		this.collectOverduePartial = collectOverduePartial;
	}

	public Boolean getMonitorBoxRole() {
		return monitorBoxRole;
	}

	public void setMonitorBoxRole(Boolean monitorBoxRole) {
		this.monitorBoxRole = monitorBoxRole;
	}

	public List<String> getRoles() {
		return roles;
	}

	public void setRoles(List<String> roles) {
		this.roles = roles;
	}

	public List<String> getGoodsCategories() {
		return goodsCategories;
	}

	public void setGoodsCategories(List<String> goodsCategories) {
		this.goodsCategories = goodsCategories;
	}

	public Boolean getFromReservedDate() {
		return fromReservedDate;
	}

	public void setFromReservedDate(Boolean fromReservedDate) {
		this.fromReservedDate = fromReservedDate;
	}

	public Boolean getFromDropOffDate() {
		return fromDropOffDate;
	}

	public void setFromDropOffDate(Boolean fromDropOffDate) {
		this.fromDropOffDate = fromDropOffDate;
	}

	public Boolean getFixedOverdueTime() {
		return fixedOverdueTime;
	}

	public void setFixedOverdueTime(Boolean fixedOverdueTime) {
		this.fixedOverdueTime = fixedOverdueTime;
	}

	public Long getOverdueWaitingTime() {
		return overdueWaitingTime;
	}

	public void setOverdueWaitingTime(Long overdueWaitingTime) {
		this.overdueWaitingTime = overdueWaitingTime;
	}

	public Boolean getShowCustomerInfo() {
		return showCustomerInfo;
	}

	public void setShowCustomerInfo(Boolean showCustomerInfo) {
		this.showCustomerInfo = showCustomerInfo;
	}

	public String getSignatureFolder() {
		return signatureFolder;
	}

	public void setSignatureFolder(String signatureFolder) {
		this.signatureFolder = signatureFolder;
	}

	public String getAutoHubType() {
		return autoHubType;
	}

	public void setAutoHubType(String autoHubType) {
		this.autoHubType = autoHubType;
	}

	public Boolean getMapPartnerHubCode() {
		return mapPartnerHubCode;
	}

	public void setMapPartnerHubCode(Boolean mapPartnerHubCode) {
		this.mapPartnerHubCode = mapPartnerHubCode;
	}

	public Boolean getStaffRolePermission() {
		return staffRolePermission;
	}

	public void setStaffRolePermission(Boolean staffRolePermission) {
		this.staffRolePermission = staffRolePermission;
	}

	public String getExtraParams() {
		return extraParams;
	}

	public void setExtraParams(String extraParams) {
		this.extraParams = extraParams;
	}

	public Boolean getShortenSmsWaybill() {
		return shortenSmsWaybill;
	}

	public void setShortenSmsWaybill(Boolean shortenSmsWaybill) {
		this.shortenSmsWaybill = shortenSmsWaybill;
	}

	public Integer getShortenSmsLastCharacter() {
		return shortenSmsLastCharacter;
	}

	public void setShortenSmsLastCharacter(Integer shortenSmsLastCharacter) {
		this.shortenSmsLastCharacter = shortenSmsLastCharacter;
	}

	public Boolean getFindByLastWaybill() {
		return findByLastWaybill;
	}

	public void setFindByLastWaybill(Boolean findByLastWaybill) {
		this.findByLastWaybill = findByLastWaybill;
	}

	public Integer getFindByLastWaybillCharacter() {
		return findByLastWaybillCharacter;
	}

	public void setFindByLastWaybillCharacter(Integer findByLastWaybillCharacter) {
		this.findByLastWaybillCharacter = findByLastWaybillCharacter;
	}

	public Boolean getConnectPartnerHub() {
		return connectPartnerHub;
	}

	public void setConnectPartnerHub(Boolean connectPartnerHub) {
		this.connectPartnerHub = connectPartnerHub;
	}

	public List<String> getOwnHubProfiles() {
		return ownHubProfiles;
	}

	public void setOwnHubProfiles(List<String> ownHubProfiles) {
		this.ownHubProfiles = ownHubProfiles;
	}

	public List<String> getPartnerHubProfiles() {
		return partnerHubProfiles;
	}

	public void setPartnerHubProfiles(List<String> partnerHubProfiles) {
		this.partnerHubProfiles = partnerHubProfiles;
	}

	public Boolean getOverdueFastCheck() {
		return overdueFastCheck;
	}

	public void setOverdueFastCheck(Boolean overdueFastCheck) {
		this.overdueFastCheck = overdueFastCheck;
	}

	public List<String> getInstantOrderHubCodes() {
		return instantOrderHubCodes;
	}

	public void setInstantOrderHubCodes(List<String> instantOrderHubCodes) {
		this.instantOrderHubCodes = instantOrderHubCodes;
	}

	public String getOrderLimitPerDay() {
		return orderLimitPerDay;
	}

	public void setOrderLimitPerDay(String orderLimitPerDay) {
		this.orderLimitPerDay = orderLimitPerDay;
	}
}
