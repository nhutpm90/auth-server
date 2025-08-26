package com.ilogic.microservices.auth.exception;

public class TokenNotFoundException extends Exception {
	/**
	 * 
	 */
	private static final long serialVersionUID = -441461154680315287L;
	public String jti;
    public String message;
    public TokenNotFoundException(String jti) {
        super();
        this.jti = jti;
        message = String.format("Token with jti[%s] not found.",jti);
    }
}
