package com.ilogic.microservices.auth.service;

import java.lang.reflect.Type;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.messaging.simp.stomp.ConnectionLostException;
import org.springframework.messaging.simp.stomp.StompFrameHandler;
import org.springframework.messaging.simp.stomp.StompHeaders;
import org.springframework.messaging.simp.stomp.StompSession;
import org.springframework.messaging.simp.stomp.StompSessionHandlerAdapter;

import com.ilogic.microservices.stomp.message.ServerMessage;

public class StompSessionHandler extends StompSessionHandlerAdapter {
	// The logger
	private static Logger logger = LoggerFactory
			.getLogger(StompSessionHandler.class);
	
	private String userName;

	public StompSessionHandler(String userName) {
		this.userName = userName;
	}

	private void showHeaders(StompHeaders headers) {

	}

	public void subscribeTopic(String topic, StompSession session) {
		session.subscribe(topic, new StompFrameHandler() {
			@Override
			public Type getPayloadType(StompHeaders headers) {
				return ServerMessage.class;
			}

			@Override
			public void handleFrame(StompHeaders headers, Object payload) {
				// Receive message
			}
		});
	}

	@Override
	public void afterConnected(StompSession session,
			StompHeaders connectedHeaders) {
		logger.info("{} connected STOMP WS ....", this.userName);
		showHeaders(connectedHeaders);
	}
	
	@Override
    public void handleTransportError(StompSession stompSession, Throwable throwable) {
        if (throwable instanceof ConnectionLostException) {
            // if connection lost, call this
        }
    }
}