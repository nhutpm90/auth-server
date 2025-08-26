package com.ilogic.microservices.auth.util;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

public class SecurityUtil {
	public static String getCurrentUserName() {
		Authentication auth = SecurityContextHolder.getContext()
				.getAuthentication();
		String username = (auth != null) ? auth.getName()
				: AuthConstant.ILOGIC_SYSTEM;
		return username;
	}
	public static String getCurrentUserName(String potentialUsername) {
		Authentication auth = SecurityContextHolder.getContext()
				.getAuthentication();
		if (auth.isAuthenticated()) {
			return auth.getName();
		}		
		return potentialUsername;
	}
	public static boolean isAuthenticated() {
		boolean isAuthenticated = false;
		Authentication auth = SecurityContextHolder.getContext()
				.getAuthentication();
		if (auth != null && auth.isAuthenticated()) {
			isAuthenticated = true;
		}
		return isAuthenticated;
	}
	public static boolean isAnonymousUser() {
		return AuthConstant.ANONYMOUS_USER.equals(getCurrentUserName());
	}
}
