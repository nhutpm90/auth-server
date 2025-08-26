package com.ilogic.microservices.auth.service;

import java.util.concurrent.ExecutionException;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.simp.stomp.StompSession;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.messaging.WebSocketStompClient;

import com.ilogic.microservices.auth.util.AuthConstant;
import com.ilogic.microservices.auth.util.RestUtil;
import com.ilogic.microservices.model.order.OrderStatus;
import com.ilogic.microservices.stomp.message.ClientMessage;
import com.ilogic.microservices.stomp.message.MessageType;
import com.ilogic.microservices.stomp.message.wrapper.OrderMessageWrapper;

@Component
public class SocketService {
	// The logger
	private static Logger logger = LoggerFactory.getLogger(SocketService.class);
	
	@Autowired
	private RestUtil restUtil;
	
	@Autowired
	private WebSocketStompClient stompClient;
	
	private StompSessionHandler stompSessionHandler;
	private StompSession stompSession;
	
	protected final String APP_STOMP = "stomp";		
	
	/**
	 * 
	 * @param topic broadcast or {username}
	 * @param orderId
	 * @param orderCode
	 * @param orderStatus
	 * @param assignee
	 */
	public void orderStatusChanged(String topic, Long orderId, String orderCode, OrderStatus orderStatus, String assignee,
			String hubCode, String hubName) {         
        this.validateStompSession();
        if ((stompSession != null) && stompSession.isConnected()) {
        	try {
        		OrderMessageWrapper wrp = new OrderMessageWrapper(orderId, orderCode, 
        				orderStatus, assignee, hubCode, hubName);
	        	ClientMessage msgText = new ClientMessage(AuthConstant.ILOGIC_SYSTEM, 
	        			MessageType.MSG_ORDER_STATUS_CHANGED, wrp.toJson());
	    		this.stompSession.send("/app/" + topic, msgText);	   
    		    logger.info("Notify topic {} - order {} - order code {} - status changed {} - assignee {} - hubCode {} - hubName {}", 
    	        		topic, orderId, orderCode, orderStatus, assignee, hubCode, hubName);     
            } catch (Exception ex) {
        		logger.error("Failed to notify order status changed via socket", ex);
        	}
        }
	}
	
	private void validateStompSession(){
		if (this.stompSessionHandler == null) {
			this.stompSessionHandler = new StompSessionHandler(AuthConstant.ILOGIC_SYSTEM);
		}
		
		try {
			if ((stompSession == null) || (!stompSession.isConnected())) {				
				String stompServer = restUtil.getURIWithoutHttp(APP_STOMP);
				//logger.info("Socket STOMP server {} - isConnected {}", 
				//		stompServer, (stompSession != null ? stompSession.isConnected() : "No session"));
				if (stompServer != null) {
					String url = "ws://" + stompServer + "/ilogic";
					logger.info("Socket URL {}", url);
					this.stompSession = stompClient.connect(url, this.stompSessionHandler).get();
					logger.info("Socket connected {}", stompSession.isConnected());
				}
			} 
		} catch (InterruptedException ie) {
			logger.error("Failed to connect Socket server", ie);
		} catch (ExecutionException ee) {
			logger.error("Failed to connect Socket server", ee);
		} catch (Exception ex){
			logger.error("Failed to connect Socket server", ex);
		}
	}
	

}
