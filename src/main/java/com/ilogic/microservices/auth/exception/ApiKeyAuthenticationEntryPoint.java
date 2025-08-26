package com.ilogic.microservices.auth.exception;

import java.io.IOException;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.stereotype.Component;

import com.ilogic.microservices.auth.util.AuthConstant;

@Component( "apiKeyAuthenticationEntryPoint" )
public class ApiKeyAuthenticationEntryPoint implements AuthenticationEntryPoint {

	@Override
	public void commence(HttpServletRequest request, HttpServletResponse response,
			AuthenticationException authException) throws IOException, ServletException {
		response.sendError( HttpServletResponse.SC_FORBIDDEN, AuthConstant.ERR_APIKEY_NOT_FOUND);
	}

}
