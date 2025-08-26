package com.ilogic.microservices.auth.service.dispatching;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import com.ilogic.microservices.auth.model.Role;
import com.ilogic.microservices.auth.model.order.OrderBooking;
import com.ilogic.microservices.auth.repo.order.OrderBookingRepo;
import com.ilogic.microservices.auth.service.AccountService;
import com.ilogic.microservices.auth.service.MileInfoService;
import com.ilogic.microservices.auth.service.OrderBookingService;
import com.ilogic.microservices.auth.util.AuthConstant;
import com.ilogic.microservices.auth.util.RestUtil;
import com.ilogic.microservices.model.order.OrderStatus;

@Service
public class DispatchingService {
	// The logger
	private static Logger logger = LoggerFactory
			.getLogger(DispatchingService.class);
 
	@Autowired
	AccountService accountService;
	
	@Autowired
	OrderBookingRepo orderBookingRepo;
	
	@Autowired
	OrderBookingService orderBookingService;
	
	@Autowired
	MileInfoService mileInfoService;
	
	@Autowired
	private RestUtil restUtil;

	public void dispatchWorkingZone(Role role, String workingZone,
			OrderBooking ord, OrderStatus newStatus) {
		List<String> drvList = 
				accountService.filterStaffByWorkingZone(role, workingZone);
		if ((drvList != null) && (drvList.size() > 0)) {
			String assignee = drvList.stream().map(d -> d)
					.collect(Collectors.joining(","));
			logger.info(
					"Dispatch base on working zone {} - role {} - orderCode {} - newStatus {}",
					workingZone, role, ord.getOrderCode(), newStatus);
			this.dispatchedOrder(ord, newStatus, assignee);
			String driverPrefix = restUtil.getFcmDriverPrefix();
			// Dispatch to these drivers
			for (String dUsername : drvList) {
				restUtil.dispatchDriver(driverPrefix + dUsername, ord.getOrderCode());
			}
		}
	}
	
	public boolean dispatchWorkingHub(Role role, String workingHub,
			Long orderId, String orderCode, OrderStatus newStatus) {
		logger.info("dispatchWorkingHub - Role {} - Hub {} - order ID '{}' code '{}' - new status {}",
				role, workingHub, orderId, orderCode, newStatus);
		List<String> drvList = 
				accountService.filterStaffByWorkingHub(role, workingHub);
		if ((drvList != null) && (drvList.size() > 0)) {
			String assignees = "";
			List<OrderStatus> statusDriver = Arrays.asList(
					OrderStatus.FO_ACCEPTED,
					OrderStatus.FO_WITH_RIDER,
					OrderStatus.FO_IN_DELIVERY,
					//OrderStatus.FO_DELIVERY_FAIL,
					OrderStatus.SO_PICKUP_ACCEPTED,
					OrderStatus.SO_WITH_PICKUP,
					OrderStatus.SO_ACCEPTED,
					OrderStatus.SO_WITH_DRIVER,
					OrderStatus.SO_IN_DELIVERY,
					// OrderStatus.SO_DELIVERY_FAIL,					
					OrderStatus.EO_PICKUP_ACCEPTED,
					OrderStatus.EO_WITH_PICKUP, 
					OrderStatus.EO_ACCEPTED, 
					OrderStatus.EO_WITH_DRIVER,
					OrderStatus.EO_IN_DELIVERY); 
					//OrderStatus.EO_DELIVERY_FAIL);
			// Check no assignment
			List<String> assignedDrivers = orderBookingRepo.filterAssignment(statusDriver);
			List<String> freeDrvList = drvList.stream().filter(d -> !assignedDrivers.contains(d)).collect(Collectors.toList());
			if ((freeDrvList != null) && (freeDrvList.size() > 0)) {
				drvList = freeDrvList;
			}
			// No free driver. Dispatch all matching drivers
			assignees = drvList.stream().map(d -> d)
					.collect(Collectors.joining(","));
			logger.info(
					"Dispatch {} base on working hub {} - role {} - orderCode {} - newStatus {}",
					assignees, workingHub, role, orderCode, newStatus);
			this.dispatchedOrder(orderId, newStatus, assignees);
			String driverPrefix = restUtil.getFcmDriverPrefix();
			// Dispatch to these drivers
			for (String dUsername : drvList) {
				restUtil.dispatchDriver(driverPrefix + dUsername, orderCode);
			}
			return true;			
		}
		return false;
	}
	
	/**
	 * Update dispatching status by system
	 * 
	 * @param orderId
	 * @param newStatus
	 * @param assignee
	 * @return
	 */
	public String dispatchedOrder(Long orderId, OrderStatus newStatus,
			String assignee) {
		OrderBooking ord = orderBookingRepo.findOne(orderId);
		if (ord == null) {
			return AuthConstant.ERR_ORDER_NOT_FOUND;
		}
		return this.dispatchedOrder(ord, newStatus, assignee);
	}
	
	public String dispatchedOrder(OrderBooking ord, OrderStatus newStatus,
			String assignee) {
		newStatus = orderBookingService.validOrderStatusTransition(ord.getOrderType(),
				ord.getOrderStatus(), newStatus);
		if (newStatus == null) {
			return AuthConstant.ERR_ORDERSTATUS_CHANGED;
		}

		logger.info("Dispatch order {} - from status {} to {} - shippers {}",
				ord.getOrderCode(), ord.getOrderStatus(), newStatus, assignee);
		ord.setOrderStatus(newStatus);
		ord.setUpdatedBy(AuthConstant.ILOGIC_SYSTEM);
		// Shippers may be empty or list of assignees
		if (!StringUtils.isEmpty(assignee)) {
			ord.setShipper(assignee);
			mileInfoService.setAssignee(ord, assignee, null);
		}
		ord = orderBookingRepo.save(ord);
		logger.info("Dispatched order {} - new status {}",ord.getOrderCode(), ord.getOrderStatus());
		return null;
	}
}
