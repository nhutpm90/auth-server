package com.ilogic.microservices.auth.api;

import java.lang.reflect.UndeclaredThrowableException;
import java.util.Date;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

import com.ilogic.microservices.ResponseWrapper;
import com.ilogic.microservices.auth.model.BoxActionType;
import com.ilogic.microservices.auth.model.BoxSize;
import com.ilogic.microservices.auth.model.BoxToken;
import com.ilogic.microservices.auth.model.Contact;
import com.ilogic.microservices.auth.model.Role;
import com.ilogic.microservices.auth.model.common.SortingOption;
import com.ilogic.microservices.auth.model.operation.OrderTraceReason;
import com.ilogic.microservices.auth.model.order.OrderBooking;
import com.ilogic.microservices.auth.model.payment.PaymentType;
import com.ilogic.microservices.auth.model.pricing.MileType;
import com.ilogic.microservices.auth.model.wrapper.OrderTraceWrapper;
import com.ilogic.microservices.auth.model.wrapper.ParcelWrapper;
import com.ilogic.microservices.auth.service.BoxService;
import com.ilogic.microservices.auth.service.BoxTokenService;
import com.ilogic.microservices.auth.service.ContactService;
import com.ilogic.microservices.auth.service.OrderBookingService;
import com.ilogic.microservices.auth.service.exception.BoxException;
import com.ilogic.microservices.auth.service.exception.OperationTraceException;
import com.ilogic.microservices.auth.service.exception.OrderException;
import com.ilogic.microservices.auth.service.operation.OrderReportService;
import com.ilogic.microservices.auth.service.operation.OrderTraceService;
import com.ilogic.microservices.auth.util.AuthConstant;
import com.ilogic.microservices.auth.util.SecurityUtil;
import com.ilogic.microservices.model.order.OrderStatus;
import com.ilogic.microservices.model.order.OrderType;

@RestController
@PreAuthorize("hasRole('ADMIN') or hasRole('LOCKER_MANAGER') or hasRole('LOG_MANAGER') or hasRole('OPERATION_MANAGER') or hasRole('OPERATION_STAFF') or hasRole('CS_MANAGER') or hasRole('CS_STAFF') or hasRole('MARKETING')")
@RequestMapping("/operation/orders")
public class OperationOrderApi {

	private static Logger logger = LoggerFactory.getLogger(OperationOrderApi.class);

	@Autowired
	private OrderBookingService orderBookingService;

	@Autowired
	private OrderTraceService orderTraceService;
	
	@Autowired
	private OrderReportService orderReportService;	
	
	@Autowired
	private BoxTokenService boxTokenService;
	
	@Autowired
	private ContactService contactService;
	
	@Autowired
	private BoxService boxService;
	
	@GetMapping("/parcels/{orderCode}")
	public @ResponseBody ResponseWrapper getParcels(
			@PathVariable String orderCode) {
		ResponseWrapper resp = new ResponseWrapper(true);
		resp.setData(orderBookingService.getParcels(orderCode));
		return resp;
	}
	@PostMapping("/parcels/{orderCode}")
	public @ResponseBody ResponseWrapper setParcels(
			@PathVariable String orderCode,
			@RequestBody List<ParcelWrapper> parcels) {
		ResponseWrapper resp = new ResponseWrapper(true);
		orderBookingService.setParcels(orderCode, parcels);
		return resp;
	}
	@PostMapping("/parcel")
	public @ResponseBody ResponseWrapper saveParcel(
			@RequestBody ParcelWrapper parcel) {
		ResponseWrapper resp = new ResponseWrapper(true);
		orderBookingService.saveParcel(parcel);
		return resp;
	}
	
	@GetMapping("/transition/{orderType}")
	public @ResponseBody ResponseWrapper getNextTransition(
			@PathVariable OrderType orderType,
			@RequestParam OrderStatus orderStatus,
			@RequestParam(required = false) MileType mileType) {
		ResponseWrapper resp = new ResponseWrapper(true);
		List<OrderStatus> data = orderBookingService.getNextTransition(orderType, orderStatus, mileType);
		resp.setData(data);
		return resp;
	}

	@GetMapping("/statuses")
	public @ResponseBody ResponseWrapper getOrderStatuses(
			@RequestParam OrderType orderType) {
		ResponseWrapper resp = new ResponseWrapper(true);
		List<OrderStatus> data = orderBookingService.getOperatorOrderStatuses(orderType);
		resp.setData(data);
		return resp;
	}

	@PostMapping("/status/{orderCode}")
	public @ResponseBody ResponseWrapper changeOrderStatus(@PathVariable String orderCode,
			@RequestParam OrderStatus orderStatus, 
			@RequestParam(required = false) @DateTimeFormat(pattern = "dd-MM-yyyy") Date deliveredDate,
			@RequestParam(required = false, defaultValue = "") String shipper,
			@RequestParam(required = false) Role shipperRole,
			@RequestParam(required = false, defaultValue = "false") boolean collectFee,
			@RequestParam(required = false, defaultValue = "false") boolean collectCod,
			@RequestParam(required = false) PaymentType paymentType,
			@RequestParam(required = false, defaultValue = "") String note) {
		ResponseWrapper resp = new ResponseWrapper(true);
		//boolean makeChange = orderBookingService.canMakeChange(orderStatus, Role.ROLE_OPERATION_STAFF);
		//if (makeChange) {
			OrderStatus ret = orderBookingService.updateOrderStatusByOperator(
					orderCode, orderStatus, deliveredDate,
					shipper, shipperRole,
					collectFee, collectCod, paymentType, note);
			if (ret != null) {
				resp.setData(ret);
			} else {
				resp.setError(AuthConstant.ERR_ORDERSTATUS_CHANGED);
			}
		//} else {		
		//	resp.setError(AuthConstant.ERR_ORDER_NOPERMISSION);
		//}
		return resp;
	}

	@GetMapping()
	public @ResponseBody ResponseWrapper getOrderList(@RequestParam(defaultValue = "0") int page,
			@RequestParam(defaultValue = "50") int size) {
		ResponseWrapper resp = new ResponseWrapper(true);
		List<OrderBooking> orderList = orderBookingService.getOrderList(page, size);
		resp.setData(orderList);
		return resp;
	}

	/**
	 * Filter orders based on some given conditions
	 * 
	 * @param orderCode order code or waybill no
	 * @param shipDate
	 * @param sender
	 * @param senderAddress
	 * @param receiver
	 * @param receiverAddress
	 * @param page
	 * @param size
	 * @return
	 */
	@GetMapping("/filter")
	public @ResponseBody ResponseWrapper filterOrders(
			@RequestParam(defaultValue = "") String orderCode,
			@RequestParam(required = false) String createdBy,
			@RequestParam(required = false) List<OrderType> orderTypeList,
			@RequestParam(required = false) OrderStatus orderStatus,
			@RequestParam(required = false) List<String> hubCodes,
			@RequestParam(required = false) @DateTimeFormat(pattern = "dd-MM-yyyy") Date shipDate,
			@RequestParam(required = false, defaultValue = "") String sender,
			@RequestParam(required = false, defaultValue = "") String senderAddress,
			@RequestParam(required = false, defaultValue = "") String receiver,
			@RequestParam(required = false, defaultValue = "") String receiverAddress,
			@RequestParam(required = false, defaultValue = "") String shipper,
			@RequestParam(required = false, defaultValue = "false") Boolean pendingDelivery,
			@RequestParam(required = false, defaultValue = "created") String orderBy,
			@RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "50") int size) {
		ResponseWrapper resp = new ResponseWrapper(true);

		resp.setData(orderBookingService.filterOrders(
				orderCode, createdBy, orderTypeList, orderStatus, hubCodes, shipDate, 
				sender, senderAddress, receiver, receiverAddress, 
				shipper, pendingDelivery, orderBy, page, size));
		return resp;
	}
	
	

	/**
	 * Get order detail with a given orderCode
	 * 
	 * @param orderCode
	 * @return
	 */
	@GetMapping("/{orderCode}")
	public @ResponseBody ResponseWrapper findOrderByCode(@PathVariable String orderCode) {
		ResponseWrapper resp = new ResponseWrapper(true);
		resp.setData(orderBookingService.findOrderByCode(orderCode));
		return resp;
	}

	/**
	 * Filter orders based on some given conditions in order for operators to export
	 * 
	 * @param orderType
	 * @param statusKeyword ie DELIVERED
	 * @param customerName
	 * @param shipStartDate
	 * @param shipEndDate
	 * @param originCode
	 * @param toCode
	 * @param page
	 * @param size
	 * @return
	 */
	@GetMapping("/export/filter")
	public @ResponseBody ResponseWrapper exportOrders(
			@RequestParam(required = false) OrderType orderType,
			@RequestParam(required = false) String statusKeyword,
			@RequestParam(required = false) String customerName,
			@RequestParam(required = false) @DateTimeFormat(pattern = "dd-MM-yyyy") Date shipStartDate,
			@RequestParam(required = false) @DateTimeFormat(pattern = "dd-MM-yyyy") Date shipEndDate,
			@RequestParam(required = false, defaultValue = "") String srcProvince, 
			@RequestParam(required = false, defaultValue = "") String desProvince,
			@RequestParam(defaultValue = "0") int page, 
			@RequestParam(defaultValue = "50") int size) {
		ResponseWrapper resp = new ResponseWrapper(true);
		resp.setData(orderBookingService.exportOrders(orderType, statusKeyword, customerName, 
				shipStartDate, shipEndDate, srcProvince,
				desProvince, page, size));
		return resp;
	}
	
	@GetMapping("/group")
	public @ResponseBody ResponseWrapper groupOrders(
			@RequestParam(required = false) String createdBy,
			@RequestParam(required = false) String keyword,
			@RequestParam(required = false) List<OrderType> orderTypeList,
			@RequestParam(required = false) List<OrderStatus> statusList,
			@RequestParam(required = false, defaultValue = "updated") String orderBy,
			@RequestParam(defaultValue = "0") int page, 
			@RequestParam(defaultValue = "50") int size) {
		ResponseWrapper resp = new ResponseWrapper(true);

		resp.setData(orderBookingService.filterOrders(createdBy, keyword, orderTypeList, statusList, orderBy, page, size));
		return resp;
	}

	/**
	 * Create trace for an given order
	 * 
	 * @param orderId
	 * @return
	 */
	@PostMapping("/traces")
	public @ResponseBody ResponseWrapper createOrderTrace(@RequestParam() Long orderId) {
		ResponseWrapper resp = new ResponseWrapper(true);
		String username = SecurityUtil.getCurrentUserName();
		try {
			OrderTraceWrapper orderTrace = orderTraceService.createOrderTrace(orderId, username);

			if (orderTrace != null) {
				resp.setData(orderTrace);
				return resp;
			}
		} catch (OperationTraceException e) {
			resp.setError(e.getErrorCode());
		}
		resp.setSuccess(false);
		return resp;
	}

	/**
	 * Adding trace detail for a given trace.
	 * 
	 * @param traceId
	 * @param comment
	 * @return
	 */
	@PostMapping("/traces/{traceId}/details")
	public @ResponseBody ResponseWrapper addTraceDetail(@PathVariable("traceId") Long traceId,
			@RequestParam() String comment) {
		ResponseWrapper resp = new ResponseWrapper(true);
		String username = SecurityUtil.getCurrentUserName();
		try {
			OrderTraceWrapper orderTrace = orderTraceService.addTraceDetail(traceId, comment, username);
			if (orderTrace != null) {
				resp.setData(orderTrace);
				return resp;
			}
		} catch (OperationTraceException e) {
			resp.setError(e.getErrorCode());
		}
		resp.setSuccess(false);
		return resp;
	}

	/**
	 * Close a given trace.
	 * 
	 * @param traceId
	 * @param traceReason
	 * @return
	 */
	@PostMapping("/traces/{traceId}/close")
	public @ResponseBody ResponseWrapper closeTrace(@PathVariable("traceId") Long traceId,
			@RequestParam() OrderTraceReason traceReason) {
		ResponseWrapper resp = new ResponseWrapper(true);
		String username = SecurityUtil.getCurrentUserName();
		try {
			OrderTraceWrapper orderTrace = orderTraceService.closeOrderTrace(traceId, traceReason, username);
			if (orderTrace != null) {
				resp.setData(orderTrace);
				return resp;
			}
		} catch (OperationTraceException e) {
			resp.setError(e.getErrorCode());
		}
		resp.setSuccess(false);
		return resp;
	}

	/**
	 * Get trace detail with a given trace code
	 * 
	 * @param traceCode
	 * @return
	 */
    @GetMapping("/traces/{traceCode}")
	public @ResponseBody ResponseWrapper getTrace(@PathVariable("traceCode") String traceCode) {
		ResponseWrapper resp = new ResponseWrapper(true);
		OrderTraceWrapper orderTrace = orderTraceService.findOrderTraceByTraceCode(traceCode);
		resp.setData(orderTrace);
		return resp;
	}

	/**
	 * Get list of pending orders with IN_DELIVERY status and updated time <
	 * (current time - n). n param is configured in property
	 * 
	 * @param page
	 * @param size
	 * @return
	 */
	@GetMapping("/pending")
	public @ResponseBody ResponseWrapper getPendingOrders(
			@RequestParam(defaultValue = "FO") OrderType orderType,
			@RequestParam(defaultValue = "0") int page,
			@RequestParam(defaultValue = "50") int size) {
		ResponseWrapper resp = new ResponseWrapper(true);
		resp.setData(orderTraceService.getPendingOrderInDelivery(orderType, page, size));
		return resp;
	}

	/**
	 * get list of order by username over the given period.
	 * 
	 * @param createdby
	 * @param fromTradingDate
	 * @param toTradingDate
	 * @param page
	 * @param size
	 * @return
	 */
	//Excel Point 2.3
	@GetMapping("/account/{createdby}")
	public @ResponseBody ResponseWrapper filterOrdersByUsername(@PathVariable("createdby") String createdby,
			@RequestParam(required = false) @DateTimeFormat(pattern = "dd-MM-yyyy") Date fromTradingDate,
			@RequestParam(required = false) @DateTimeFormat(pattern = "dd-MM-yyyy") Date toTradingDate,
			@RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "50") int size) {
		ResponseWrapper resp = new ResponseWrapper(true);
		try {
			resp.setData(
					orderBookingService.filterOrdersByUsername(createdby, fromTradingDate, toTradingDate, page, size));
		} catch (Exception e) {
			logger.error(e.getMessage(), e);
			resp.setSuccess(false);
		}
		return resp;
	}
	
	@GetMapping("/shipmentCode/{orderCode}")
	public @ResponseBody ResponseWrapper getShipmentCode(
			@PathVariable("orderCode") String orderCode) {
		ResponseWrapper resp = new ResponseWrapper(true);
		resp.setData(orderBookingService.getShipmentCode(orderCode));
		return resp;
	}
	
    @GetMapping("/report/{orderCode}")
	public @ResponseBody ResponseWrapper getReport(@PathVariable("orderCode") String orderCode) {
		ResponseWrapper resp = new ResponseWrapper(true);
		resp.setData(orderReportService.findByOrderCode(orderCode));
		return resp;
	}

    @GetMapping("/renewOtp/{orderCode}")
	public @ResponseBody ResponseWrapper renewOtpForCollection(@PathVariable("orderCode") String orderCode) {
		ResponseWrapper resp = new ResponseWrapper(true);
		resp.setData(boxService.renewOtpForCollection(orderCode));
		return resp;
	}

    // change box
//    @PostMapping("/{orderCode}/change-box")
//	public @ResponseBody ResponseWrapper changeBox(
//			@PathVariable("orderCode") String orderCode,
//			@RequestParam(required = false) String reason) {
//		ResponseWrapper resp = new ResponseWrapper(true);
//		try {
//			resp.setData(externalBoxBookingService.cancelBooking(
//					apiKey, waybillNo, reason));
//		} catch (OrderException oEx) {
//			resp.setError(oEx.getErrorCode());
//		} catch (UndeclaredThrowableException e) {
//			resp.setError(e.getUndeclaredThrowable().getMessage());
//		}
//		return resp;
//    }
	
    // change locker
	@PostMapping("/{orderCode}/change-hub")
	public @ResponseBody ResponseWrapper changeHub(
			@PathVariable("orderCode") String orderCode,
			@RequestParam String newHubCode) {
		ResponseWrapper resp = new ResponseWrapper(true);
		try {
			boolean changeHub = orderBookingService.changeHub(orderCode, newHubCode);
			resp.setData(changeHub);
		} catch (OrderException oEx) {
			resp.setError(oEx.getErrorCode());
		} catch (UndeclaredThrowableException e) {
			resp.setError(e.getUndeclaredThrowable().getMessage());
		}
		return resp;
    }
	
	@PostMapping("/{orderCode}/force-change-box")
	public @ResponseBody ResponseWrapper forceChangeBox(
			@PathVariable("orderCode") String orderCode,
			@RequestParam("hubCode") String hubCode,
			@RequestParam BoxSize newBoxSize) {
		ResponseWrapper resp = new ResponseWrapper(true);
		try {
			boolean changeHub = orderBookingService.changeBox(hubCode, orderCode, newBoxSize);
			resp.setData(changeHub);
		} catch (OrderException oEx) {
			resp.setError(oEx.getErrorCode());
		}  catch (BoxException bEx) {
			resp.setError(bEx.getErrorCode());
		} catch (UndeclaredThrowableException e) {
			resp.setError(e.getUndeclaredThrowable().getMessage());
		}
		return resp;
    }
	
	@PostMapping("/auto-change-hub")
	public @ResponseBody ResponseWrapper autoChangeHub(
			@RequestParam("orderCodes") String[] orderCodes,
			@RequestParam("hubCodes") String[] hubCodes) {
		ResponseWrapper resp = new ResponseWrapper(true);
		List<String> result = orderBookingService.autoChangeHub(orderCodes, hubCodes);
		resp.setData(result);
		return resp;
    }
	
	@PostMapping("/{orderCode}/skip-payment")
	public @ResponseBody ResponseWrapper skipPayment(
			@PathVariable("orderCode") String orderCode) {
		ResponseWrapper resp = new ResponseWrapper(false);
		try {
			resp = new ResponseWrapper(orderBookingService.skipPayment(orderCode));
		} catch (OrderException oEx) {
			resp.setError(oEx.getErrorCode());
		}
		return resp;
    }
	
	@PostMapping("/generate-manual-openbox-token")
	public @ResponseBody ResponseWrapper generateManualOpenBoxToken(
			@RequestParam("hubCode") String hubCode,
			@RequestParam("boxCode") String boxCode,
			@RequestParam("orderId") Long orderId) {
		ResponseWrapper resp = new ResponseWrapper(true);
		try {
			boolean result = boxTokenService.generateManualOpenBoxToken(hubCode, boxCode, orderId);
			resp.setData(result);
		}  catch (BoxException bEx) {
			resp.setError(bEx.getErrorCode());
		} catch (UndeclaredThrowableException e) {
			resp.setError(e.getUndeclaredThrowable().getMessage());
		}
		return resp;
    }
		
	@PostMapping("/consignee-info/{id}")
	public @ResponseBody ResponseWrapper updateConsigneeInfo(
			@PathVariable Long id,
			@RequestParam(required = false) String phoneNumber,
			@RequestParam(required = false) String name,
			@RequestParam(required = false) String email) {
		ResponseWrapper resp = new ResponseWrapper(true);
		Contact contact = this.contactService.updateConsigneeInfo(id, phoneNumber, name, email);
		resp.setData(contact);
		return resp;
	}
	
	@PostMapping("/consignee-info/change-otp-phoneNumber")
	public @ResponseBody ResponseWrapper changeOtpPhoneNumber(
			@RequestParam String orderCode,
			@RequestParam String phoneNumber,
			@RequestParam BoxActionType boxActionType) {
		ResponseWrapper resp = new ResponseWrapper(true);
		this.boxTokenService.changeBoxTokenPhoneNumber(orderCode, phoneNumber, boxActionType);
		resp.setSuccess(true);
		return resp;
	}
	
	@PostMapping("/{orderCode}/box-token/activate")
	public @ResponseBody ResponseWrapper activateBoxToken(
			@PathVariable String orderCode,
			@RequestParam BoxActionType boxActionType) {
		ResponseWrapper resp = new ResponseWrapper(true);
		this.boxTokenService.activateBoxToken(orderCode, boxActionType);
		resp.setData(true);
		return resp;
    }
	
	@PostMapping("/generate-pickup-token")
	public @ResponseBody ResponseWrapper generatePickupBoxToken(
			@RequestParam("orderCode") String orderCode,
			@RequestParam("phoneNumber") String phoneNumber) {
		ResponseWrapper resp = new ResponseWrapper(true);
		boxTokenService.generatePickupToken(orderCode, phoneNumber);
		resp.setData(true);
		return resp;
    }
	
	@GetMapping("/filter/dropoff-partials")
	public @ResponseBody ResponseWrapper filterDropOffPartials(
			@RequestParam(required = false) String serviceId,
			@RequestParam(required = false) List<String> orderCodes,
			@RequestParam(required = false) List<OrderType> orderTypes,
			@RequestParam(required = false) List<OrderStatus> statuses,
			@RequestParam(required = false) String keyword,
			@RequestParam(required = false, defaultValue = "created") String orderBy,
			@RequestParam(required = false) @DateTimeFormat(pattern = "dd-MM-yyyy") Date fromDate,
			@RequestParam(required = false) @DateTimeFormat(pattern = "dd-MM-yyyy") Date toDate,
			@RequestParam(required = false) List<String> waybills,
			@RequestParam(defaultValue = "0") int page,
			@RequestParam(defaultValue = "50") int size) {
		ResponseWrapper resp = new ResponseWrapper(true);
		resp.setData(orderBookingService.filterDropOffPartials(serviceId, fromDate, toDate, 
				orderCodes, waybills, orderTypes,
				statuses, keyword, orderBy, page, size));
		return resp;
	}
	
	@GetMapping("/report/dropoff-partials")
	public @ResponseBody ResponseWrapper reportDropOffPartials(
			@RequestParam(required = false) String serviceId,
			@RequestParam(required = false) List<String> orderCodes,
			@RequestParam(required = false) List<OrderType> orderTypes,
			@RequestParam(required = false) List<OrderStatus> statuses,
			@RequestParam(required = false) String keyword,
			@RequestParam(required = false, defaultValue = "updated") String orderBy,
			@RequestParam(required = false) @DateTimeFormat(pattern = "dd-MM-yyyy") Date fromDate,
			@RequestParam(required = false) @DateTimeFormat(pattern = "dd-MM-yyyy") Date toDate,
			@RequestParam(required = false) List<String> waybills,
			@RequestParam(required = false) List<String> hubCodes,
			@RequestParam(defaultValue = "0") int page,
			@RequestParam(defaultValue = "5000") int size) {
		ResponseWrapper resp = new ResponseWrapper(true);
		resp.setData(orderBookingService.reportDropOffPartials(serviceId, fromDate, toDate, 
				orderCodes, waybills, orderTypes,
				statuses, hubCodes, keyword, orderBy, page, size));
		return resp;
	}
	@GetMapping("/report/dropoff-instant")
	public @ResponseBody ResponseWrapper reportOrderInstants(
			@RequestParam(required = false) String serviceId,
			@RequestParam(required = false) List<String> orderCodes,
			@RequestParam(required = false) List<OrderStatus> statuses,
			@RequestParam(required = false) String keyword,
			@RequestParam(required = false, defaultValue = "updated") String orderBy,
			@RequestParam(required = false) @DateTimeFormat(pattern = "dd-MM-yyyy") Date fromDate,
			@RequestParam(required = false) @DateTimeFormat(pattern = "dd-MM-yyyy") Date toDate,
			@RequestParam(required = false) List<String> hubCodes,
			@RequestParam(defaultValue = "0") int page,
			@RequestParam(defaultValue = "5000") int size) {
		ResponseWrapper resp = new ResponseWrapper(true);
		resp.setData(orderBookingService.reportOrderInstants(serviceId, fromDate, toDate, 
				orderCodes,statuses, hubCodes, keyword, orderBy, page, size));
		return resp;
	}
}