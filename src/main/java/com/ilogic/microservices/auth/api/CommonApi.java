package com.ilogic.microservices.auth.api;

import java.util.Arrays;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

import com.ilogic.microservices.ResponseWrapper;
import com.ilogic.microservices.auth.model.BoxSize;
import com.ilogic.microservices.auth.model.Capacity;
import com.ilogic.microservices.auth.model.ConditionType;
import com.ilogic.microservices.auth.model.District;
import com.ilogic.microservices.auth.model.HubType;
import com.ilogic.microservices.auth.model.JobType;
import com.ilogic.microservices.auth.model.LocationType;
import com.ilogic.microservices.auth.model.RelationshipType;
import com.ilogic.microservices.auth.model.Role;
import com.ilogic.microservices.auth.model.VehicleType;
import com.ilogic.microservices.auth.model.order.ParcelDimension;
import com.ilogic.microservices.auth.model.payment.BankType;
import com.ilogic.microservices.auth.model.pricing.BoxPricingType;
import com.ilogic.microservices.auth.model.pricing.MileType;
import com.ilogic.microservices.auth.model.route.AreaCode;
import com.ilogic.microservices.auth.model.seller.ControlScheduleType;
import com.ilogic.microservices.auth.model.seller.ReturnScheduleType;
import com.ilogic.microservices.auth.model.wrapper.SearchInfoWrapper;
import com.ilogic.microservices.auth.model.wrapper.WardWrapper;
import com.ilogic.microservices.auth.service.AreaCodeService;
import com.ilogic.microservices.auth.service.CommonService;
import com.ilogic.microservices.auth.service.DistrictService;
import com.ilogic.microservices.auth.service.WardService;
import com.ilogic.microservices.auth.service.payment.BankService;
import com.ilogic.microservices.auth.service.payment.PaymentTransactionService;
import com.ilogic.microservices.auth.service.pricing.PricingRuleService;
import com.ilogic.microservices.auth.service.route.RouteService;
import com.ilogic.microservices.auth.util.AuthConstant;
import com.ilogic.microservices.model.location.WardLevel;
import com.ilogic.microservices.model.order.OrderStatus;
import com.ilogic.microservices.model.order.OrderType;

@RestController
public class CommonApi {
	
	@Autowired
	private AreaCodeService areaCodeService;
	
	@Autowired
	private DistrictService districtService;
	
	@Autowired
	private WardService wardService;
	
	@Autowired
	private CommonService commonService;
	
	@Autowired
	private RouteService routeService;
	
	@Autowired
	private BankService bankService;
	
	@Autowired
	private PaymentTransactionService paymentTransService;
	
	@Autowired
	private PricingRuleService pricingRuleService;
		
	@PreAuthorize("isFullyAuthenticated()")
	@GetMapping("/roles")
	public @ResponseBody ResponseWrapper getRoles(){
		ResponseWrapper resp = new ResponseWrapper(true);
		List<Role> roleList = Arrays.asList(Role.values());
		resp.setData(roleList);
		return resp;
	}	
	
	@PreAuthorize("isFullyAuthenticated()")
	@GetMapping("/relations")
	public @ResponseBody ResponseWrapper getRelationshipType(){
		ResponseWrapper resp = new ResponseWrapper(true);
		List<RelationshipType> relList = Arrays.asList(RelationshipType.values());
		resp.setData(relList);
		return resp;
	}	
	
	@PreAuthorize("isFullyAuthenticated()")
	@GetMapping("/wardLevel")
	public @ResponseBody ResponseWrapper getWardLevel(){
		ResponseWrapper resp = new ResponseWrapper(true);
		List<WardLevel> wardLevelList = Arrays.asList(WardLevel.values());
		resp.setData(wardLevelList);
		return resp;
	}	
	
	@PreAuthorize("isFullyAuthenticated()")
	@GetMapping("/area")
	public @ResponseBody ResponseWrapper getArea(
			@RequestParam(required = false) Boolean blocked){
		ResponseWrapper resp = new ResponseWrapper(true);
		List<AreaCode> areaList = areaCodeService.getArea(blocked);
		resp.setData(areaList);
		return resp;
	}	
	
	@PreAuthorize("isFullyAuthenticated()")
	@GetMapping("/area/filter")
	public @ResponseBody ResponseWrapper filterArea(
			@RequestParam(required = false) String name,
			@RequestParam(required = false) String areaCode,
			@RequestParam(required = false) String stampCode,
			@RequestParam(required = false) String region,
			@RequestParam(required = false) String zone,
			@RequestParam(required = false) Boolean blocked,
			@RequestParam(defaultValue = "0") int page, 
			@RequestParam(defaultValue = "50") int size){
		ResponseWrapper resp = new ResponseWrapper(true);
		List<AreaCode> areaList = areaCodeService.filterArea(name, areaCode, stampCode, 
				region, zone, blocked, page, size);
		resp.setData(areaList);
		return resp;
	}	
	
	@PreAuthorize("isFullyAuthenticated()")
	@GetMapping("/province/filter")
	public @ResponseBody ResponseWrapper filterProvince(
			@RequestParam(required = false) String keyword,
			@RequestParam(defaultValue = "0") int page, 
			@RequestParam(defaultValue = "50") int size){
		ResponseWrapper resp = new ResponseWrapper(true);
		List<AreaCode> retList = areaCodeService.filterProvince(keyword, page, size);
		resp.setData(retList);
		return resp;
	}
	
	@PreAuthorize("isFullyAuthenticated()")
	@GetMapping("/district/filter")
	public @ResponseBody ResponseWrapper filterDistrict(
			@RequestParam(required = false) String keyword,
			@RequestParam(required = false) String province,
			@RequestParam(defaultValue = "0") int page, 
			@RequestParam(defaultValue = "50") int size){
		ResponseWrapper resp = new ResponseWrapper(true);
		List<District> retList = districtService.filterDistrict(keyword, province, page, size);
		resp.setData(retList);
		return resp;
	}
	
	@PreAuthorize("isFullyAuthenticated()")
	@GetMapping("/ward/filter")
	public @ResponseBody ResponseWrapper filterWard(
			@RequestParam(required = false) Long districtId,
			@RequestParam(required = false) String keyword,
			@RequestParam(defaultValue = "0") int page, 
			@RequestParam(defaultValue = "50") int size){
		ResponseWrapper resp = new ResponseWrapper(true);
		List<WardWrapper> retList = wardService.filterWard(districtId, keyword, page, size);
		resp.setData(retList);
		return resp;
	}
	
	@PreAuthorize("isFullyAuthenticated()")
	@GetMapping("/paymentCode")
	public @ResponseBody ResponseWrapper getPaymentCodes(){
		ResponseWrapper resp = new ResponseWrapper(true);
		resp.setData(paymentTransService.getPaymentCodes());
		return resp;
	}	
	
	@PreAuthorize("isFullyAuthenticated()")
	@GetMapping("/paymentType")
	public @ResponseBody ResponseWrapper getPaymentTypes(){
		ResponseWrapper resp = new ResponseWrapper(true);
		resp.setData(paymentTransService.getActivePaymentTypes());
		return resp;
	}	
	
	@PreAuthorize("isFullyAuthenticated()")
	@GetMapping("/zone")
	public @ResponseBody ResponseWrapper getZone(){
		ResponseWrapper resp = new ResponseWrapper(true);
		resp.setData(areaCodeService.getZone());
		return resp;
	}	
	
	@PreAuthorize("isFullyAuthenticated()")
	@GetMapping("/region")
	public @ResponseBody ResponseWrapper getRegion(){
		ResponseWrapper resp = new ResponseWrapper(true);
		resp.setData(areaCodeService.getRegion());
		return resp;
	}	

	@PreAuthorize("hasRole('ADMIN') or hasRole('OPERATION_MANAGER') or hasRole('OPERATION_STAFF')")
	@PostMapping("/area/{areaCode}")
	public @ResponseBody ResponseWrapper updateArea(
			@PathVariable String areaCode,
			@RequestParam String areaName,
			@RequestParam(required = false) String unaccentAreaName,
			@RequestParam String licensePlate,
			@RequestParam String region,
			@RequestParam String zone,
			@RequestParam Boolean blocked){
		ResponseWrapper resp = new ResponseWrapper(true);
		AreaCode area = areaCodeService.saveArea(areaCode, areaName, unaccentAreaName,
				licensePlate, region, zone, blocked);
		resp.setData(area);
		return resp;
	}	
	
	@PreAuthorize("isFullyAuthenticated()")
	@GetMapping("/conditionTypes")
	public @ResponseBody ResponseWrapper getConditionTypes(){
		ResponseWrapper resp = new ResponseWrapper(true);		
		resp.setData(Arrays.asList(ConditionType.values()));
		return resp;
	}	

	@PreAuthorize("isFullyAuthenticated()")
	@GetMapping("/jobs")
	public @ResponseBody ResponseWrapper getJobType() {
		ResponseWrapper resp = new ResponseWrapper(true);		
		List<JobType> jTypeList = Arrays.asList(JobType.values());
		resp.setData(jTypeList);
		return resp;
	}
	
	@PreAuthorize("isFullyAuthenticated()")
	@GetMapping("/mileType")
	public @ResponseBody ResponseWrapper getMileType() {
		ResponseWrapper resp = new ResponseWrapper(true);		
		List<MileType> mtList = Arrays.asList(MileType.values());
		resp.setData(mtList);
		return resp;
	}
	
	@PreAuthorize("isFullyAuthenticated()")
	@GetMapping("/vehicles")
	public @ResponseBody ResponseWrapper getVehicleType() {
		ResponseWrapper resp = new ResponseWrapper(true);		
		List<VehicleType> vTypeList = Arrays.asList(VehicleType.values());
		resp.setData(vTypeList);
		return resp;
	}	

	@PreAuthorize("isFullyAuthenticated()")
	@GetMapping("/locationType")
	public @ResponseBody ResponseWrapper getLocationType() {
		ResponseWrapper resp = new ResponseWrapper(true);		
		List<LocationType> lTypeList = Arrays.asList(LocationType.values());
		resp.setData(lTypeList);
		return resp;
	}
	
	@PreAuthorize("isFullyAuthenticated()")
	@GetMapping("/boxPricingType")
	public @ResponseBody ResponseWrapper getBoxPricingType() {
		ResponseWrapper resp = new ResponseWrapper(true);		
		List<BoxPricingType> bptList = Arrays.asList(BoxPricingType.values());
		resp.setData(bptList);
		return resp;
	}
	
	@PreAuthorize("isFullyAuthenticated()")
	@GetMapping("/capacity")
	public @ResponseBody ResponseWrapper getCapacity() {
		ResponseWrapper resp = new ResponseWrapper(true);		
		List<Capacity> cList = Arrays.asList(Capacity.values());
		resp.setData(cList);
		return resp;
	}	
	
	@PreAuthorize("isFullyAuthenticated()")
	@GetMapping("/parcel/size")
	public @ResponseBody ResponseWrapper getParcelDimension() {
		ResponseWrapper resp = new ResponseWrapper(true);		
		List<ParcelDimension> cList = Arrays.asList(ParcelDimension.values());
		resp.setData(cList);
		return resp;
	}
	
	/**
	 * Support to search order or Hub code
	 * @return
	 */
	@GetMapping("/search")
	public @ResponseBody ResponseWrapper searchInfo(
			@RequestParam String code) {
		ResponseWrapper resp = new ResponseWrapper(true);		
		SearchInfoWrapper wrp = commonService.searchInfo(code);
		if (wrp == null) {
			resp.setError(AuthConstant.ERR_NO_DATA);
		} else {
			resp.setData(wrp);
		}
		return resp;
	}
	
	@PreAuthorize("isFullyAuthenticated()")
	@GetMapping("/hubTypes")
	public @ResponseBody ResponseWrapper getHubType() {
		ResponseWrapper resp = new ResponseWrapper(true);		
		resp.setData(Arrays.asList(HubType.values()));
		return resp;
	}
	
	@PreAuthorize("isFullyAuthenticated()")
	@GetMapping("/orderTypes")
	public @ResponseBody ResponseWrapper getOrderType() {
		ResponseWrapper resp = new ResponseWrapper(true);		
		resp.setData(Arrays.asList(OrderType.values()));
		return resp;
	}
	
	@PreAuthorize("isFullyAuthenticated()")
	@GetMapping("/orderStatus")
	public @ResponseBody ResponseWrapper getOrderStatus() {
		ResponseWrapper resp = new ResponseWrapper(true);		
		resp.setData(Arrays.asList(OrderStatus.values()));
		return resp;
	}
	
	@PreAuthorize("isFullyAuthenticated()")
	@GetMapping("/box/size")
	public @ResponseBody ResponseWrapper getBoxSize() {
		ResponseWrapper resp = new ResponseWrapper(true);		
		List<BoxSize> cList = Arrays.asList(BoxSize.values());
		resp.setData(cList);
		return resp;
	}
	
	@PreAuthorize("isFullyAuthenticated()")
	@GetMapping("/province/pickup")
	public @ResponseBody ResponseWrapper getPickupProvince(){
		ResponseWrapper resp = new ResponseWrapper(true);
		List<String> pList = routeService.getOperatingProvince(true);
		resp.setData(pList);
		return resp;
	}	
	
	@PreAuthorize("isFullyAuthenticated()")
	@GetMapping("/province/dropoff")
	public @ResponseBody ResponseWrapper getDropoffProvince(){
		ResponseWrapper resp = new ResponseWrapper(true);
		List<String> pList = routeService.getOperatingProvince(false);
		resp.setData(pList);
		return resp;
	}	
	
	@PreAuthorize("isFullyAuthenticated()")
	@GetMapping("/bankType")
	public @ResponseBody ResponseWrapper bankType(){
		ResponseWrapper resp = new ResponseWrapper(true);
		resp.setData(bankService.getBankType());
		return resp;
	}
	@PreAuthorize("isFullyAuthenticated()")
	@GetMapping("/bank")
	public @ResponseBody ResponseWrapper filterBank(
			@RequestParam(required = false) BankType bankType,
			@RequestParam(required = false) String name,
			@RequestParam(defaultValue = "0") int page, 
			@RequestParam(defaultValue = "50") int size){
		ResponseWrapper resp = new ResponseWrapper(true);
		resp.setData(bankService.filterBankList(bankType, name, page, size));
		return resp;
	}
	
	@PreAuthorize("isFullyAuthenticated()")
	@GetMapping("/distance")
	public @ResponseBody ResponseWrapper estimateDistance(
			@RequestParam Double pickupLat,
			@RequestParam Double pickupLng,
			@RequestParam Double dropOffLat,
			@RequestParam Double dropOffLng){
		ResponseWrapper resp = new ResponseWrapper(true);
		resp.setData(routeService.calculateDistance(pickupLat, pickupLng, dropOffLat, dropOffLng));
		return resp;
	}
	
	@PreAuthorize("isFullyAuthenticated()")
	@GetMapping("/fee")
	public @ResponseBody ResponseWrapper estimateFee(
			@RequestParam String feeName,
			@RequestParam(defaultValue = "0") Long amount){
		ResponseWrapper resp = new ResponseWrapper(true);
		resp.setData(
			pricingRuleService.applySpecialRule(amount,feeName));
		return resp;
	}	
	
	@PreAuthorize("isFullyAuthenticated()")
	@GetMapping("/controlSchedule")
	public @ResponseBody ResponseWrapper getControlScheduleType(){
		ResponseWrapper resp = new ResponseWrapper(true);
		resp.setData(Arrays.asList(ControlScheduleType.values()));
		return resp;
	}	
	@PreAuthorize("isFullyAuthenticated()")
	@GetMapping("/returnSchedule")
	public @ResponseBody ResponseWrapper getReturnScheduleType(){
		ResponseWrapper resp = new ResponseWrapper(true);
		resp.setData(Arrays.asList(ReturnScheduleType.values()));
		return resp;
	}	
	
}