package com.ilogic.microservices.auth.api;

import java.util.List;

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
import com.ilogic.microservices.auth.model.BoxSize;
import com.ilogic.microservices.auth.model.ConditionType;
import com.ilogic.microservices.auth.model.order.GoodsCategory;
import com.ilogic.microservices.auth.model.payment.PaymentType;
import com.ilogic.microservices.auth.model.pricing.BoxPricingType;
import com.ilogic.microservices.auth.model.wrapper.BookingDetailWrapper;
import com.ilogic.microservices.auth.service.BoxService;
import com.ilogic.microservices.auth.service.accountreward.AccountRewardService;
import com.ilogic.microservices.auth.service.booking.BookingService;
import com.ilogic.microservices.auth.service.exception.BoxException;
import com.ilogic.microservices.auth.service.exception.OrderException;

@RestController
@RequestMapping("/booking")
public class BookingApi {
	
	@Autowired
	BookingService bookingService;
	
	@Autowired
	BoxService boxService;
	
	@Autowired
	private AccountRewardService accountRewardService;
	
	//@PreAuthorize("isFullyAuthenticated()")
	@PostMapping("/transaction/{orderCode}")
	public @ResponseBody ResponseWrapper addTransaction(
			@PathVariable String orderCode,
			@RequestParam Long transactionId,
			@RequestParam(defaultValue = "0") Long hours,
			@RequestParam(defaultValue = "0") Long fee,
			@RequestParam(defaultValue = "0") Long vat,
			@RequestParam(defaultValue = "0") Long totalFee,
			@RequestParam(required = false) PaymentType paymentType){
		ResponseWrapper resp = new ResponseWrapper(true);
		try {
			resp.setData(bookingService.addTransaction(
					orderCode, transactionId, hours, fee, vat, totalFee, paymentType));
		} catch (OrderException oex) {
			resp.setError(oex.getErrorCode());
		}
		return resp;
	}
	
	@PreAuthorize("isFullyAuthenticated()")
	@GetMapping("/extend/{orderCode}")
	public @ResponseBody ResponseWrapper getExtendTime(
			@PathVariable String orderCode, 
			@RequestParam String hubCode,
			@RequestParam BoxSize boxSize) {
		ResponseWrapper resp = new ResponseWrapper(true);
		try {
			resp.setData(bookingService.getExtendTime(orderCode, hubCode, boxSize));
		} catch (OrderException oex) {
			resp.setError(oex.getErrorCode());
		}
		return resp;
	}
	
	@PreAuthorize("isFullyAuthenticated()")
	@PostMapping("/box")
	public @ResponseBody ResponseWrapper submitBoxBooking(
			@RequestParam String hubCode,
			@RequestParam BoxSize boxSize,
			@RequestParam(required = false) GoodsCategory goodsCategory,
			@RequestParam String senderName,
			@RequestParam String senderPhone,
			@RequestParam String receiverName,
			@RequestParam String receiverPhone,
			@RequestParam Long hours,
			@RequestParam Long paymentMethodId,
			@RequestParam(required = false) Long transactionId,
			@RequestParam(required = false) String offerCode,
			@RequestParam(required = false, defaultValue = "0") Long discount,
			@RequestParam(defaultValue = "0") Long fee,
			@RequestParam(defaultValue = "0") Long vat,
			@RequestParam(defaultValue = "0") Long preTotalFee,
			@RequestParam(defaultValue = "0") Long totalFee,
			@RequestParam(required = false) List<String> images,
			@RequestParam(required = false) String remark){
		ResponseWrapper resp = new ResponseWrapper(true);
		try {
			BookingDetailWrapper ord = bookingService.submitBoxBooking(hubCode, boxSize, goodsCategory,
					senderName, senderPhone, 
					receiverName, receiverPhone, hours, 
					paymentMethodId, transactionId,
					offerCode, discount, fee, vat, preTotalFee, totalFee, images,
					remark);
			resp.setData(ord);
			// B2CPD-1496: begin
//			this.accountRewardService.onCreateOrder(ord.getId());
			// B2CPD-1496: end
		} catch (OrderException oex) {
			resp.setError(oex.getErrorCode());
		} catch (BoxException bex) {
			resp.setError(bex.getErrorCode());
		}
		return resp;
	}
	
	@PreAuthorize("isFullyAuthenticated()")
	@GetMapping("/box/pricing")
	public @ResponseBody ResponseWrapper getBoxBookingPricing(
		@RequestParam(required = false) String hubCode,
		@RequestParam BoxSize boxSize,
		@RequestParam(required = false, defaultValue = "LESS_OR_EQUAL") ConditionType conditionType){
		ResponseWrapper resp = new ResponseWrapper(true);
		resp.setData(boxService.getPricing(BoxPricingType.RENT_BOX, hubCode, boxSize, conditionType));
		return resp;
	}
	
	//@PreAuthorize("isFullyAuthenticated()")
	@GetMapping("/box/overtime/pricing")
	public @ResponseBody ResponseWrapper getOvertimePricing(
        @RequestParam String orderCode){
		ResponseWrapper resp = new ResponseWrapper(true);
		try {
			resp.setData(bookingService.getOvertimePricing(orderCode));
		} catch (OrderException oex) {
			resp.setError(oex.getErrorCode());
		}
		return resp;
	}
	
	/**
	 * Remaining payment can be Overtime pricing AND/OR COD amount.
	 * @param orderCode
	 * @return
	 */
	//@PreAuthorize("isFullyAuthenticated()")
	@GetMapping("/box/remainingPayment")
	public @ResponseBody ResponseWrapper getRemainingPayment(
        @RequestParam String orderCode){
		ResponseWrapper resp = new ResponseWrapper(true);
		try {
			resp.setData(bookingService.getRemainingPayment(orderCode));
		} catch (OrderException oex) {
			resp.setError(oex.getErrorCode());
		}
		return resp;
	}
	
	@PreAuthorize("isFullyAuthenticated()")
	@GetMapping("/box/{orderCode}")
	public @ResponseBody ResponseWrapper getBoxBooking(
		@PathVariable String orderCode){
		ResponseWrapper resp = new ResponseWrapper(true);
		try {
			resp.setData(bookingService.getBoxBooking(orderCode));
		} catch (OrderException oex) {
			resp.setError(oex.getErrorCode());
		}
		return resp;
	}
	
	@PreAuthorize("isFullyAuthenticated()")
	@GetMapping("/box/recipient/{orderCode}")
	public @ResponseBody ResponseWrapper getDeliveredBoxBooking(
		@PathVariable String orderCode){
		ResponseWrapper resp = new ResponseWrapper(true);
		try {
			resp.setData(bookingService.getDeliveredBoxBooking(orderCode));
		} catch (OrderException oex) {
			resp.setError(oex.getErrorCode());
		}
		return resp;
	}
}
