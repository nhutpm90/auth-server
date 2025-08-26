package com.ilogic.microservices.auth.api;

import java.util.Date;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

import com.ilogic.microservices.ResponseWrapper;
import com.ilogic.microservices.auth.service.StatisticService;
import com.ilogic.microservices.model.order.OrderType;

@RestController
@PreAuthorize("hasRole('ADMIN') or hasRole('LOG_MANAGER') or hasRole('OPERATION_MANAGER') or hasRole('OPERATION_STAFF') or hasRole('CS_MANAGER') or hasRole('CS_STAFF') or hasRole('MARKETING')")
@RequestMapping("/operation/statistic")
public class OperationStatisticApi {

	private static Logger logger = LoggerFactory.getLogger(OperationStatisticApi.class);
	
	@Autowired
	private StatisticService statisticService;
	
	/**
	 * count order based on order status
	 * @param fromDate
	 * @param toDate
	 * @return a list of number of order and order status respectively
	 */
	@GetMapping("/order")
	public @ResponseBody ResponseWrapper orderStatistics(
			@RequestParam @DateTimeFormat(pattern = "dd-MM-yyyy") Date fromDate,
			@RequestParam @DateTimeFormat(pattern = "dd-MM-yyyy") Date toDate,
			@RequestParam(defaultValue="FO") OrderType orderType,
			@RequestParam(required = false, defaultValue="2") int deliveryPeriod,
			@RequestParam(required = false, defaultValue="3") int pendingPeriod) {
		ResponseWrapper resp = new ResponseWrapper(true);
		try {
			resp.setData(statisticService.countOrderByOrderStatus(fromDate, toDate, orderType, deliveryPeriod, pendingPeriod));
		}catch(Exception e) {
			logger.error(e.getMessage(), e);
			resp.setSuccess(false);
		}
		return resp;	
	}
	
	@GetMapping("/driver")
	public @ResponseBody ResponseWrapper driverStatistics(
			@RequestParam @DateTimeFormat(pattern = "dd-MM-yyyy") Date fromDate,
			@RequestParam @DateTimeFormat(pattern = "dd-MM-yyyy") Date toDate) {
		ResponseWrapper resp = new ResponseWrapper(true);
		try {
			resp.setData(statisticService.countDriverByDriverStatus(fromDate, toDate));
		}catch(Exception e) {
			logger.error(e.getMessage(), e);
			resp.setSuccess(false);
		}
		return resp;	
	}
	
	@GetMapping("/customer")
	public @ResponseBody ResponseWrapper customerStatistics(
			@RequestParam @DateTimeFormat(pattern = "dd-MM-yyyy") Date fromDate,
			@RequestParam @DateTimeFormat(pattern = "dd-MM-yyyy") Date toDate) {
		ResponseWrapper resp = new ResponseWrapper(true);
		try {
			resp.setData(statisticService.countCustomer(fromDate, toDate));
		}catch(Exception e) {
			logger.error(e.getMessage(), e);
			resp.setSuccess(false);
		}
		return resp;	
	}
	
	/**
	 * Count Pending, Verified & Completed transactions
	 * @param fromDate
	 * @param toDate
	 * @return
	 */
	@GetMapping("/transaction")
	public @ResponseBody ResponseWrapper transactionStatistics(
			@RequestParam @DateTimeFormat(pattern = "dd-MM-yyyy") Date fromDate,
			@RequestParam @DateTimeFormat(pattern = "dd-MM-yyyy") Date toDate) {
		ResponseWrapper resp = new ResponseWrapper(true);
		try {
			resp.setData(statisticService.countTransactions(fromDate, toDate));
		}catch(Exception e) {
			logger.error(e.getMessage(), e);
			resp.setSuccess(false);
		}
		return resp;	
	}
	
	/**
	 * Count offer campaign
	 * @param fromDate
	 * @param toDate
	 * @return
	 */
	@GetMapping("/campaign")
	public @ResponseBody ResponseWrapper campaignStatistics(
			@RequestParam @DateTimeFormat(pattern = "dd-MM-yyyy") Date fromDate,
			@RequestParam @DateTimeFormat(pattern = "dd-MM-yyyy") Date toDate) {
		ResponseWrapper resp = new ResponseWrapper(true);
		try {
			//resp.setData(statisticService.countOfferCampaign(fromDate, toDate));
		} catch(Exception e) {
			logger.error(e.getMessage(), e);
			resp.setSuccess(false);
		}
		return resp;	
	}
}