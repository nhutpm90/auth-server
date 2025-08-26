package com.ilogic.microservices.auth.service.operation;

import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import com.ilogic.microservices.auth.model.operation.OrderLinehaulReport;
import com.ilogic.microservices.auth.model.operation.OrderReport;
import com.ilogic.microservices.auth.model.order.MileInfo;
import com.ilogic.microservices.auth.model.order.OrderBooking;
import com.ilogic.microservices.auth.model.payment.PaymentType;
import com.ilogic.microservices.auth.model.report.OrderPaymentReport;
import com.ilogic.microservices.auth.model.wrapper.OrderReportWrapper;
import com.ilogic.microservices.auth.repo.operation.OrderLinehaulReportRepo;
import com.ilogic.microservices.auth.repo.operation.OrderReportRepo;
import com.ilogic.microservices.auth.repo.order.OrderBookingRepo;
import com.ilogic.microservices.auth.util.SecurityUtil;
import com.ilogic.microservices.model.order.OrderStatus;
import com.ilogic.microservices.model.order.OrderType;

@Service
public class OrderReportService {

	private static Logger logger = LoggerFactory.getLogger(OrderReportService.class);

	@Autowired
	OrderReportRepo reportRepo;
	
	@Autowired
	OrderLinehaulReportRepo linehaulReportRepo;

	@Autowired
	OrderBookingRepo orderRepo;

	@Autowired
	ThreadPoolTaskExecutor executor;

	public OrderReportWrapper findByOrderCode(String orderCode) {		
		OrderBooking ord = orderRepo.findByOrderCode(orderCode);
		if (ord == null) {
			return null;
		}
		return this.findByOrder(ord, false);
	}
	
	
	public OrderReportWrapper findByOrder(OrderBooking ord, boolean boxDataOnly) {
		logger.info("Looking report of order {}", ord.getOrderCode());
		OrderReport rpt= reportRepo.findByOrderCode(ord.getOrderCode());
		return new OrderReportWrapper(rpt, ord, boxDataOnly);
	}
	
	public Date getPutDropoffBoxTime(String orderCode) {
		OrderReport rpt= reportRepo.findByOrderCode(orderCode);
		if (rpt == null){
			return null;
		}
		
		return rpt.getPutDropoffBoxTime();
	}
	
	public OrderReport retrieveReport(String orderCode) {
		OrderReport rpt = reportRepo.findByOrderCode(orderCode);
		if (rpt == null) {
			rpt = new OrderReport();
		}
		return rpt;
	}
	
	public void reportOrder(String orderCode, OrderType orderType, 
			OrderStatus orderStatus, OrderStatus previousStatus, 
			MileInfo currentMile, String lostReason, String updatedBy) {
		executor.execute(() -> {
			try {
				logger.info("reportOrder: code {} - status {}", orderCode, orderStatus);
				OrderReport rpt = this.retrieveReport(orderCode);				
				switch (orderStatus) {
				case FO_WITH_RIDER:
				case SO_WITH_PICKUP:
				case EO_WITH_PICKUP:
					rpt.setCollectTime(new Date());
					break;
				case SO_WITH_LINEHAUL:
				case EO_WITH_LINEHAUL:
					this.saveLinehaulTime(rpt, currentMile.getId(), new Date(), true);
					break;
				case SO_WITH_SORTING:
				case EO_WITH_SORTING:
				case SO_AT_HUB:
				case EO_AT_HUB:
				case SO_AT_HUB_WAITING_FOR_COLLECT:
				case EO_AT_HUB_WAITING_FOR_COLLECT:
					if ((previousStatus != null) && 
						(OrderStatus.SO_WITH_LINEHAUL.equals(previousStatus) || OrderStatus.EO_WITH_LINEHAUL.equals(previousStatus))) {
						this.saveLinehaulTime(rpt, currentMile.getId(), new Date(), false);
					}
					break;
				case FO_LOST:
				case SO_LOST_DRIVER:
				case SO_LOST_HUB:
				case SO_LOST_ILOGIC:
				case SO_LOST_LINEHAUL:
				case SO_LOST_PICKUP:
				case SO_LOST_SHUTTLE:
				case SO_LOST_SORTING:
				case EO_LOST_DRIVER:
				case EO_LOST_HUB:
				case EO_LOST_ILOGIC:
				case EO_LOST_LINEHAUL:
				case EO_LOST_PICKUP:
				case EO_LOST_SHUTTLE:
				case EO_LOST_SORTING:
					rpt.setLostTime(new Date());
					rpt.setPersonIncharge(updatedBy);
					break;
				case FO_LOST_CONFIRMED:
				case SO_LOST_CONFIRMED:
				case EO_LOST_CONFIRMED:
					rpt.setLostConfirmedTime(new Date());
					rpt.setLostReason(lostReason);
			        rpt.setPersonIncharge(updatedBy);
					break;
				case FO_RETURNED_TO_SENDER:
				case SO_RETURNED_TO_SENDER:
				case EO_RETURNED_TO_SENDER:
					rpt.setReturnTime(new Date());
					rpt.setPersonIncharge(updatedBy);
					break;
				default:
					break;
				}
				
				this.saveReport(orderCode, rpt);
			} catch (Exception e) {
				logger.error(e.getMessage(), e);
			}
		});	
	}
	
	private void saveReport(String orderCode, OrderReport rpt) {
		if (StringUtils.isEmpty(rpt.getOrderCode())) {
			rpt.setOrderCode(orderCode);
		}
		reportRepo.save(rpt);
	}
	
	private void saveLinehaulTime(OrderReport rpt, Long mileId, Date time, boolean sendTo){
		OrderLinehaulReport linehaulRpt = rpt.addLinehaulTime(mileId, new Date(), false);
		linehaulReportRepo.save(linehaulRpt);
	}
	
	public void reserveBox(String orderCode, 
			String pickupHubCode, String dropoffHubCode, String hubCode) {
		executor.execute(() -> {
			try {
				logger.info("reserveBox: order {} - hub {}", orderCode, hubCode);
				OrderReport rpt = this.retrieveReport(orderCode);
				if ((pickupHubCode != null) && (hubCode.equals(pickupHubCode))) {
					rpt.setReservedPickupBoxTime(new Date());
				}
				if ((dropoffHubCode != null) && (hubCode.equals(dropoffHubCode))) {
					rpt.setReservedDropoffBoxTime(new Date());
				}
				this.saveReport(orderCode, rpt);
			} catch (Exception e) {
				logger.error(e.getMessage(), e);
			}
		});	
	}
	
	public void putToBox(String orderCode, 
			String pickupHubCode, String dropoffHubCode, String hubCode) {
		executor.execute(() -> {
			try {
				logger.info("putToBox: order {} - hub {}", orderCode, hubCode);
				OrderReport rpt = this.retrieveReport(orderCode);
				if ((pickupHubCode != null) && (hubCode.equals(pickupHubCode))) {
					rpt.setPutPickupBoxTime(new Date());
				}
				if ((dropoffHubCode != null) && (hubCode.equals(dropoffHubCode))) {
					rpt.setPutDropoffBoxTime(new Date());
				}
				this.saveReport(orderCode, rpt);
			} catch (Exception e) {
				logger.error(e.getMessage(), e);
			}
		});	
	}
	
	public void collectFromBox(String orderCode, 
			String pickupHubCode, String dropoffHubCode, String hubCode) {
		executor.execute(() -> {
			try {
				logger.info("collectFromBox: order {} - hub {}", orderCode, hubCode);
				OrderReport rpt = this.retrieveReport(orderCode);
				if ((pickupHubCode != null) && (hubCode.equals(pickupHubCode))) {
					rpt.setCollectPickupBoxTime(new Date());
				}
				if ((dropoffHubCode != null) && (hubCode.equals(dropoffHubCode))) {
					rpt.setCollectDropoffBoxTime(new Date());
				}
				this.saveReport(orderCode, rpt);
			} catch (Exception e) {
				logger.error(e.getMessage(), e);
			}
		});	
	}
	
	public void returnedParcel(String orderCode, String updatedBy) {
		executor.execute(() -> {
			try {
				logger.info("RETURNED parcel: order {} - username {}", 
					orderCode, SecurityUtil.getCurrentUserName());
				OrderReport rpt = this.retrieveReport(orderCode);
	            rpt.setReturnTime(new Date());
	            rpt.setPersonIncharge(updatedBy);
				this.saveReport(orderCode, rpt);
			} catch (Exception e) {
				logger.error(e.getMessage(), e);
			}
		});	
	}	
	
	public void lostParcel(String orderCode, String updatedBy) {
		executor.execute(() -> {
			try {
				logger.info("LOST parcel: order {} - username {}", 
					orderCode, updatedBy);
				OrderReport rpt = this.retrieveReport(orderCode);
	            rpt.setLostTime(new Date());
	            rpt.setPersonIncharge(updatedBy);
				this.saveReport(orderCode, rpt);
			} catch (Exception e) {
				logger.error(e.getMessage(), e);
			}
		});	
	}
	
	public void lostConfirmedParcel(String orderCode, String lostReason, String updatedBy) {		
		executor.execute(() -> {
			try {
				logger.info("LOST CONFIRMED parcel: order {} - lostReason {} - username {}", 
					orderCode, lostReason, updatedBy);
				OrderReport rpt = this.retrieveReport(orderCode);
	            rpt.setLostConfirmedTime(new Date());
	            rpt.setLostReason(lostReason);
	            rpt.setPersonIncharge(updatedBy);
				this.saveReport(orderCode, rpt);
			} catch (Exception e) {
				logger.error(e.getMessage(), e);
			}
		});	
	}
	
	
	public List<OrderPaymentReport> paymentReport(PaymentType paymentType, String month, String year){
		logger.info("paymentReport: paymentType {} month {} year {}",
				paymentType, month, year);
		List<Object[]> retList = null;
		if (PaymentType.CASH.equals(paymentType)) {
			retList = orderRepo.cashReport(month, year);
		} else {
			retList = orderRepo.paymentReport(paymentType.name(), month, year);
		}
		return retList.stream().map(objArr -> new OrderPaymentReport(objArr)).collect(Collectors.toList());
	} 
}