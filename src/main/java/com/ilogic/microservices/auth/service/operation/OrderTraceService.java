package com.ilogic.microservices.auth.service.operation;

import java.util.Calendar;
import java.util.Date;
import java.util.List;

import javax.persistence.EntityManager;
import javax.transaction.Transactional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.context.config.annotation.RefreshScope;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import com.ilogic.microservices.auth.model.operation.OrderTrace;
import com.ilogic.microservices.auth.model.operation.OrderTraceDetail;
import com.ilogic.microservices.auth.model.operation.OrderTraceReason;
import com.ilogic.microservices.auth.model.order.OrderBooking;
import com.ilogic.microservices.auth.model.wrapper.OrderTraceWrapper;
import com.ilogic.microservices.auth.model.wrapper.OrderWrapper;
import com.ilogic.microservices.auth.repo.operation.OrderTraceRepo;
import com.ilogic.microservices.auth.service.exception.OperationTraceException;
import com.ilogic.microservices.auth.util.AuthConstant;
import com.ilogic.microservices.locale.service.LocaleMessageService;
import com.ilogic.microservices.model.order.OrderStatus;
import com.ilogic.microservices.model.order.OrderType;

@RefreshScope
@Service
public class OrderTraceService {

	private static Logger logger = LoggerFactory.getLogger(OrderTraceService.class);

	@Autowired
	OrderTraceRepo traceRepo;

	@Autowired
	LocaleMessageService msgService;

	@Autowired
	EntityManager em;
	
	@Value("${order.pending.limited.time:3}")
	private int pendingLimitedTime;

	@Transactional
	public OrderTraceWrapper createOrderTrace(Long orderId, String username) throws OperationTraceException {

		OrderBooking order = em.getReference(OrderBooking.class, orderId);
		if (order == null) {
			throw new OperationTraceException(AuthConstant.ERR_ORDER_NOT_FOUND);
		}
		try {
			OrderTrace orderTrace = new OrderTrace();
			orderTrace.setOrder(order);
			orderTrace.setCreatedBy(username);

			// create default traceDetail
			OrderTraceDetail orderTraceDetail = new OrderTraceDetail();
			orderTraceDetail.setCreatedBy(username);
			String startHandlingMessage = msgService.getMessage("operation.tracing.startHandling");
			orderTraceDetail.setComment(startHandlingMessage);

			orderTrace.getOrderTraceDetails().add(orderTraceDetail);
			orderTrace.setComment(startHandlingMessage);

			orderTrace = traceRepo.save(orderTrace);
			return OrderTraceWrapper.wrapOrderTrace(orderTrace);

		} catch (Exception e) {
			logger.error(e.getMessage(), e);
			return null;
		}
	}

	@Transactional
	public OrderTraceWrapper addTraceDetail(Long traceId, String traceComment, String username)
			throws OperationTraceException {

		OrderTrace orderTrace = traceRepo.findOne(traceId);
		if (orderTrace == null) {
			throw new OperationTraceException(AuthConstant.ERR_OPERATION_TRACE_NOTFOUND);
		}
		if (orderTrace.isClosed()) {
			throw new OperationTraceException(AuthConstant.ERR_OPERATION_TRACE_CLOSED);
		}
		try {
			Date currentDate = new Date();

			OrderTraceDetail traceDetail = new OrderTraceDetail();
			traceDetail.setComment(traceComment);
			traceDetail.setCreatedBy(username);
			traceDetail.setCreatedDate(currentDate);

			orderTrace.setUpdated(currentDate);
			orderTrace.setUpdatedBy(username);
			orderTrace.setComment(traceComment);
			orderTrace.getOrderTraceDetails().add(traceDetail);

			return OrderTraceWrapper.wrapOrderTrace(traceRepo.save(orderTrace));

		} catch (Exception e) {
			logger.error(e.getMessage(), e);
			return null;
		}
	}

	@Transactional
	public OrderTraceWrapper closeOrderTrace(Long traceId, OrderTraceReason reason, String username)
			throws OperationTraceException {

		OrderTrace orderTrace = traceRepo.findOne(traceId);
		if (orderTrace == null) {
			throw new OperationTraceException(AuthConstant.ERR_OPERATION_TRACE_NOTFOUND);
		}
		if (orderTrace.isClosed()) {
			throw new OperationTraceException(AuthConstant.ERR_OPERATION_TRACE_CLOSED_ALREADY);
		}
		try {
			orderTrace.setClosed(true);
			orderTrace.setReason(reason);

			String completeMessage = msgService.getMessage("operation.tracing.completeHandling");

			OrderTraceDetail orderDetail = new OrderTraceDetail();
			orderDetail.setCreatedBy(username);
			orderDetail.setCreatedDate(new Date());
			orderDetail.setComment(completeMessage);

			orderTrace.getOrderTraceDetails().add(orderDetail);
			orderTrace.setUpdated(new Date());
			orderTrace.setUpdatedBy(username);
			orderTrace.setComment(completeMessage);

			return OrderTraceWrapper.wrapOrderTrace(traceRepo.save(orderTrace));

		} catch (Exception e) {
			logger.error(e.getMessage(), e);
			return null;
		}
	}
	
	/**
	 * get pending order with updated time less than (current time - n hours ) and in_delivery status 
	 * @param page
	 * @param size
	 * @return
	 */
	public List<OrderBooking> getPendingOrderInDelivery(OrderType orderType, int page, int size) {
		PageRequest pageRequest = new PageRequest(page, size, Sort.Direction.DESC, "created");
		Calendar cal = Calendar.getInstance();
		cal.add(Calendar.HOUR, -pendingLimitedTime);
		//logger.info("getPendingOrderInDelivery: order status: IN_DEVLIVERY, pendingLimitedTime:"+pendingLimitedTime);
		List<OrderBooking> result = traceRepo.findPendingOrderInDelivery(orderType, OrderStatus.FO_IN_DELIVERY, cal.getTime(), pageRequest);
		return result;
	}
	
	
	public OrderTraceWrapper findOrderTraceByTraceCode(String traceCode){
		OrderTrace orderTrace= traceRepo.findOrderTraceByTraceCode(traceCode);
		OrderWrapper orderWrapper = new OrderWrapper(orderTrace.getOrder());
		return OrderTraceWrapper.wrapOrderTrace(orderTrace, orderWrapper);
	}
	

}