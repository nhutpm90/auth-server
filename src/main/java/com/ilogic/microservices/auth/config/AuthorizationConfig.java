package com.ilogic.microservices.auth.config;

import javax.sql.DataSource;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.context.config.annotation.RefreshScope;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.core.io.ClassPathResource;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.oauth2.config.annotation.configurers.ClientDetailsServiceConfigurer;
import org.springframework.security.oauth2.config.annotation.web.configuration.AuthorizationServerConfigurerAdapter;
import org.springframework.security.oauth2.config.annotation.web.configuration.EnableAuthorizationServer;
import org.springframework.security.oauth2.config.annotation.web.configurers.AuthorizationServerEndpointsConfigurer;
import org.springframework.security.oauth2.config.annotation.web.configurers.AuthorizationServerSecurityConfigurer;
import org.springframework.security.oauth2.provider.token.DefaultTokenServices;
import org.springframework.security.oauth2.provider.token.TokenStore;
import org.springframework.security.oauth2.provider.token.store.JwtAccessTokenConverter;
import org.springframework.security.oauth2.provider.token.store.JwtTokenStore;
import org.springframework.security.oauth2.provider.token.store.KeyStoreKeyFactory;

import com.ilogic.microservices.auth.service.AccountService;
import com.ilogic.microservices.auth.service.TokenBlackListService;
import com.ilogic.microservices.auth.service.TokenService;

@RefreshScope
@Configuration
@EnableAuthorizationServer
public class AuthorizationConfig extends AuthorizationServerConfigurerAdapter {

	// The logger
	private static Logger logger = LoggerFactory.getLogger(AuthorizationConfig.class);

	@Value("${security.oauth2.resource.id}")
	private String resourceId;
	
	@Value("${security.oauth2.access.token.time:1800}")            
	private int accessTokenTime;
	
	@Value("${security.oauth2.refresh.token.time:2592000}")
	private int refreshTokenTime;

	@Bean
	public UserDetailsService userDetailsService() {
		return new AccountService();
	}

	@Autowired
	private AuthenticationManager authenticationManager;

	@Autowired
	private DataSource dataSource;

	@Override
	public void configure(AuthorizationServerEndpointsConfigurer endpoints) throws Exception {
		endpoints.authenticationManager(this.authenticationManager).tokenServices(tokenServices())
				.tokenStore(tokenStore()).accessTokenConverter(accessTokenConverter());
	}

	@Override
	public void configure(AuthorizationServerSecurityConfigurer oauthServer) throws Exception {
		oauthServer
				// we're allowing access to the token only for clients with
				// 'ROLE_TRUSTED_CLIENT' authority
				.tokenKeyAccess("hasAuthority('ROLE_TRUSTED_CLIENT')")
				.checkTokenAccess("hasAuthority('ROLE_TRUSTED_CLIENT')");

	}

	@Override
	public void configure(ClientDetailsServiceConfigurer clients) throws Exception {
		logger.debug("Starting ClientDetailsServiceConfigurer");
		//String client = "trusted-app";
		clients.jdbc(dataSource);
//		try {
//			clients.jdbc(dataSource).build().loadClientByClientId(clientId)
//			 .withClient(client)
//			 .authorizedGrantTypes("client_credentials", "password", "refresh_token")
//			 .authorities(Role.ROLE_TRUSTED_CLIENT.toString()).scopes("read",
//			 "write").resourceIds(resourceId)
//			 .secret("secret");
//		}catch(ClientAlreadyExistsException ex) {
//			logger.error(ex.getMessage());
//			clients.jdbc(dataSource);
//		}
		

	}

	@Bean
	public TokenStore tokenStore() {
		return new JwtTokenStore(accessTokenConverter());

	}

	@Bean
	public JwtAccessTokenConverter accessTokenConverter() {
		JwtAccessTokenConverter converter = new JwtAccessTokenConverter();
		KeyStoreKeyFactory keyStoreKeyFactory = new KeyStoreKeyFactory(new ClassPathResource("ilogic.jks"),
				"ilove1log1c".toCharArray());
		converter.setKeyPair(keyStoreKeyFactory.getKeyPair("ilogic"));
		return converter;
	}

	@Autowired
	private TokenBlackListService blackListService;

	@Bean
	@Primary
	public DefaultTokenServices tokenServices() {
		TokenService tokenService = new TokenService(blackListService);
		tokenService.setTokenStore(tokenStore());
		tokenService.setSupportRefreshToken(true);
		tokenService.setTokenEnhancer(accessTokenConverter());
		tokenService.setAccessTokenValiditySeconds(accessTokenTime); // 30 minutes
		tokenService.setRefreshTokenValiditySeconds(refreshTokenTime); // 30 days
		return tokenService;
	}
}
