package com.ilogic.microservices.auth.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.oauth2.common.OAuth2AccessToken;
import org.springframework.security.oauth2.provider.OAuth2Authentication;
import org.springframework.security.oauth2.provider.TokenRequest;
import org.springframework.security.oauth2.provider.token.DefaultTokenServices;

import com.ilogic.microservices.auth.exception.TokenNotFoundException;
import com.ilogic.microservices.auth.model.Account;

public class TokenService extends DefaultTokenServices{
	// The logger
	private static Logger logger = LoggerFactory.getLogger(TokenService.class);

	private TokenBlackListService blackListService;

    public TokenService(TokenBlackListService blackListService) {
        this.blackListService = blackListService;
    }

    @Override
    public OAuth2AccessToken readAccessToken(String accessToken) {
        return super.readAccessToken(accessToken);
    }

    @Override
    public OAuth2AccessToken createAccessToken(OAuth2Authentication authentication) throws AuthenticationException {
        OAuth2AccessToken token = super.createAccessToken(authentication);
        Account account = (Account) authentication.getPrincipal();
        String jti = (String) token.getAdditionalInformation().get("jti");

        blackListService.addToEnabledList(
                account.getId(),
                jti,
                token.getExpiration().getTime() );
        
        //logger.info("createAccessToken {}" + token.getValue());
        return token;
    }

    @Override
    public OAuth2AccessToken refreshAccessToken(String refreshTokenValue, TokenRequest tokenRequest) throws AuthenticationException {
        //logger.info("refreshAccessToken {}", refreshTokenValue);
        String jti = tokenRequest.getRequestParameters().get("jti");
        try {
            if ((jti != null ) && ( blackListService.isBlackListed(jti))) return null;

            OAuth2AccessToken token = super.refreshAccessToken(refreshTokenValue, tokenRequest);
            blackListService.addToBlackList(jti);
            return token;
        } catch (TokenNotFoundException e) {
        	logger.error("Not found refreshAccessToken {}", refreshTokenValue, e);
            return null;
        }
    }
}
