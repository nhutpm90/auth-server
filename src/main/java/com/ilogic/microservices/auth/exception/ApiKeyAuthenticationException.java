package com.ilogic.microservices.auth.exception;

import org.springframework.security.core.AuthenticationException;

public class ApiKeyAuthenticationException extends AuthenticationException {

	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;

	public ApiKeyAuthenticationException(String msg) {
		super(msg);
	}

	public ApiKeyAuthenticationException(String msg, Throwable t)
    {
        super(msg, t);
    }
}
