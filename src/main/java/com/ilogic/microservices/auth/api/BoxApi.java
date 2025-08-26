package com.ilogic.microservices.auth.api;

import java.util.Arrays;

import javax.annotation.Nonnull;
import javax.persistence.EntityNotFoundException;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

import com.ilogic.microservices.ResponseWrapper;
import com.ilogic.microservices.auth.model.BoxGoodsStatus;
import com.ilogic.microservices.auth.model.BoxOpenStatus;
import com.ilogic.microservices.auth.model.BoxSize;
import com.ilogic.microservices.auth.model.order.ParcelDimension;
import com.ilogic.microservices.auth.service.BoxService;
import com.ilogic.microservices.auth.service.BoxTokenService;
import com.ilogic.microservices.auth.service.exception.BoxException;
import com.ilogic.microservices.auth.util.AuthConstant;

@RestController
@RequestMapping("/box")
public class BoxApi {

	private static Logger logger = LoggerFactory.getLogger(BoxApi.class);

	@Autowired
	private BoxService boxService;

	@Autowired
	private BoxTokenService boxTokenService;
	/**
	 * Update box info
	 * 
	 * @param boxId
	 * @param code
	 * @param boxSize
	 * @param driverBoard
	 * @param boxGoodsStatus
	 * @param boxOpenStatus
	 * @return
	 */
	@PostMapping("/{boxId}/update")
	@PreAuthorize("isFullyAuthenticated()")
	public @ResponseBody ResponseWrapper updateBox(@PathVariable("boxId") Long boxId,
			@RequestParam(name = "boxCode") String code, @RequestParam(name = "boxSize") @Nonnull BoxSize boxSize,
			@RequestParam(name = "driverBoard") @Nonnull String driverBoard,
			@RequestParam(name = "boxGoodsStatus", defaultValue = "NOTHING") BoxGoodsStatus boxGoodsStatus,
			@RequestParam(name = "boxOpenStatus", defaultValue = "CLOSE") BoxOpenStatus boxOpenStatus) {
		ResponseWrapper resp = new ResponseWrapper(true);
		try {
			resp.setData(boxService.updateBox(boxId, code, boxSize, driverBoard, boxGoodsStatus, boxOpenStatus));
		} catch (EntityNotFoundException e) {
			logger.error(e.getMessage());
			resp.setSuccess(false);
			resp.setError(AuthConstant.ERR_NO_ENTITY);
		}
		return resp;
	}
	/**
	 * Remove a box
	 * 
	 * @param boxId
	 * @return
	 */
	@DeleteMapping("/{boxId}")
	@PreAuthorize("isFullyAuthenticated()")
	public @ResponseBody ResponseWrapper remove(@PathVariable("boxId") Long boxId) {
		ResponseWrapper resp = new ResponseWrapper(true);
		try {
			resp.setData(boxService.deleteBox(boxId));
		} catch (EntityNotFoundException e) {
			logger.error(e.getMessage());
			resp.setError(AuthConstant.ERR_NO_ENTITY);
		} catch (BoxException e) {
			logger.error("Box is not empty", e);
			resp.setSuccess(false);
			resp.setError(e.getErrorCode());
		}
		return resp;
	}

	/**
	 * Generate box token for an given order
	 * 
	 * @param orderCode
	 * @return
	 */	
	@PostMapping("/token/generate")
	@PreAuthorize("isFullyAuthenticated()")
	public @ResponseBody ResponseWrapper generateOrderToken(
			@RequestParam(name = "orderCode") @Nonnull String orderCode, @RequestParam(name = "hubCode") @Nonnull String hubCode ) {
		ResponseWrapper resp = new ResponseWrapper(true);
		try {
			resp.setData(boxTokenService.generateBoxToken(orderCode, hubCode));
		} catch (EntityNotFoundException e) {
			logger.error(e.getMessage());
			resp.setError(AuthConstant.ERR_NO_ENTITY);
		} catch (BoxException e) {
			logger.error(e.getMessage());
			resp.setError(e.getErrorCode());
		}
		return resp;
	}
	/**
	 * Verify an box token
	 * 
	 * @param token
	 * @return
	 */
	@PostMapping("/token/verify/{hubCode}")
	@PreAuthorize("isFullyAuthenticated()")
	public @ResponseBody ResponseWrapper verifyBoxToken(
			@PathVariable(name = "hubCode") String hubCode,
			@RequestParam(name = "token") String token,
			@RequestParam(name = "phoneNumber", required = false) String phoneNumber,
			@RequestParam(name = "orderCode", required = false) String orderCode) {
		ResponseWrapper resp = new ResponseWrapper(true);
		try {
			resp.setData(boxTokenService.verifyBoxToken(hubCode, phoneNumber, token, orderCode));
		} catch (EntityNotFoundException e) {
			logger.error(e.getMessage(), e);
			resp.setError(AuthConstant.ERR_NO_ENTITY);
		} catch (BoxException e) {
			logger.error(e.getMessage(), e);
			resp.setError(e.getErrorCode(), Arrays.asList(e.getMessage()));
		}
		return resp;
	}
	/**
	 * Resend a box token for a given order
	 * 
	 * @param orderCode
	 * @return
	 */
	
	@PostMapping("/token/otp/resend")
	@PreAuthorize("isFullyAuthenticated()")
	public @ResponseBody ResponseWrapper resendBoxToken(@RequestParam(name = "orderCode") String orderCode) {
		ResponseWrapper resp = new ResponseWrapper(true);
		try {
			resp.setData(boxTokenService.resendBoxToken(orderCode));
		} catch (EntityNotFoundException e) {
			logger.error(e.getMessage(), e);
			resp.setError(AuthConstant.ERR_NO_ENTITY, Arrays.asList(e.getMessage()));
		} catch (BoxException e) {
			logger.error(e.getMessage(), e);
			resp.setError(AuthConstant.ERR_BOX_TOKEN_EXPIRED);
		}
		return resp;
	}
	
	/**
	 * Drop-off an order to a manual box
	 * @param hubCode
	 * @param boxCode
	 * @param orderCode may be order code or stamp ID
	 * @param parcelDimension
	 * @return
	 */
	
	@PostMapping("/manual/{hubCode}/{boxCode}/dropoff")
	@PreAuthorize("isFullyAuthenticated()")
	public @ResponseBody ResponseWrapper dropOffOrderManual(
			@PathVariable(name = "hubCode") String hubCode, 
			@PathVariable(name = "boxCode") String boxCode, 
			@RequestParam String orderCode, 
			@RequestParam ParcelDimension parcelDimension) {
		ResponseWrapper resp = new ResponseWrapper(true);
		logger.info("Drop off order into Service-Point {} - box {} - order {} - parcel size {}", 
				hubCode, boxCode, orderCode, parcelDimension);
		try {
			resp.setData(boxService.dropOffOrderManual(hubCode, boxCode, orderCode, parcelDimension));
		} catch (EntityNotFoundException e) {
			resp.setError(e.getMessage());
		} catch (BoxException e) {
			resp.setError(e.getErrorCode() );
		}
		return resp;
	}

	/**
	 * Pick up an order from a manual box.
	 * @param hubCode
	 * @param boxCode
	 * @param orderCode may be order code or stamp ID
	 * @return
	 */
	@PostMapping("/manual/{hubCode}/{boxCode}/pickup")
	@PreAuthorize("isFullyAuthenticated()")
	public @ResponseBody ResponseWrapper pickupOrderManual(
			@PathVariable(name = "hubCode") String hubCode, 
			@PathVariable(name = "boxCode") String boxCode, 
			@RequestParam String orderCode) {
		ResponseWrapper resp = new ResponseWrapper(true);
		logger.info("Pick up order out of Service-Point {} - box {} - order {}", hubCode, boxCode, orderCode);
		try {
			resp.setData(boxService.pickUpOrderManual(hubCode, boxCode, orderCode));
		} catch (EntityNotFoundException e) {
			resp.setError(e.getMessage());
		}
		return resp;
	}
	
	/**
	 * Return boxes containing a given oder with appropriate order code
	 * 
	 * @param orderCode
	 * @param hubCode
	 * @return
	 */
	@GetMapping("/order/search")
	@PreAuthorize("isFullyAuthenticated()")
	public @ResponseBody ResponseWrapper getBoxInfoByOrderCode(
			@RequestParam(name = "orderCode", required = true) String orderCode,
			@RequestParam(name = "hubCode", required = true) String hubCode) {
		ResponseWrapper resp = new ResponseWrapper(true);
		resp.setData(boxService.searchOrder(orderCode, hubCode));
		return resp;
	}
	
	@GetMapping("/{boxId}/orderInfo/list")
	@PreAuthorize("isFullyAuthenticated()")
	public @ResponseBody ResponseWrapper getOrdersInBox(@PathVariable(name = "boxId") Long boxId){
		ResponseWrapper resp = new ResponseWrapper(true);
		resp.setData(boxService.getOrderInfoInBox(boxId));
		return resp;
	}
	
	
	/**
	 * Change status of box
	 * 
	 * @param boxId
	 * @param boxGoodStatus
	 * @param boxOpenStatus
	 * @return
	 */
//	@PostMapping("/{boxId}/status/change")
//	@PreAuthorize("isFullyAuthenticated()")
//	public @ResponseBody ResponseWrapper changeBoxStatus(@PathVariable("boxId")Long boxId, 
//			@RequestParam() BoxGoodsStatus boxGoodStatus, @RequestParam() BoxOpenStatus boxOpenStatus) {
//		ResponseWrapper resp = new ResponseWrapper(true);
//		resp.setData(boxService.changeBoxStatus(boxId, boxGoodStatus, boxOpenStatus));
//		return resp;
//	}

}
