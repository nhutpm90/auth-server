package com.ilogic.microservices.auth.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.builders.WebSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configuration.WebSecurityConfigurerAdapter;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;

import com.ilogic.microservices.auth.exception.ApiKeyAuthenticationEntryPoint;
import com.ilogic.microservices.auth.model.external.ExternalApiKey;
import com.ilogic.microservices.auth.service.externalapikey.ExternalApiKeyService;

@Configuration
@EnableWebSecurity
@Order(1)
public class APISecurityConfig extends WebSecurityConfigurerAdapter {

	private static Logger logger = LoggerFactory.getLogger(APISecurityConfig.class);
	
    @Value("${ilogic.api-key-header-name}")
    private String principalRequestHeader;
    
    @Value("${ilogic.api.version}")
    private String versionAPI;
    
    @Autowired
    ExternalApiKeyService externalApiKeyService;
    
    @Autowired
    ApiKeyAuthenticationEntryPoint apiKeyAuthenticationEntryPoint;
    
    @Override
    protected void configure(HttpSecurity httpSecurity) throws Exception {
        APIKeyAuthFilter filter = new APIKeyAuthFilter(principalRequestHeader);
        filter.setAuthenticationManager(new AuthenticationManager() {

            @Override
            public Authentication authenticate(Authentication authentication) throws AuthenticationException {
                String principal = (String) authentication.getPrincipal();
                
                logger.info("APISecurityConfig:: authenticate - principal {}", principal);
                ExternalApiKey externalApiKey = externalApiKeyService.findByApiKey(principal);
                if (externalApiKey == null || 
                		(externalApiKey != null && !externalApiKeyService.checkActiveAndExpiredApiKey(externalApiKey))) {
                	 throw new BadCredentialsException("The API key is not found or expired.");
                }
                authentication.setAuthenticated(true);
                return authentication;
            }
        });
        httpSecurity.
            antMatcher("/api/" + versionAPI  + "/**").
            csrf().disable().
            sessionManagement().sessionCreationPolicy(SessionCreationPolicy.STATELESS).
            and().addFilter(filter).authorizeRequests().anyRequest().authenticated()
            ;
        httpSecurity.exceptionHandling().authenticationEntryPoint(apiKeyAuthenticationEntryPoint);
    }

    @Override
    public void configure(WebSecurity web) throws Exception {
        web.ignoring().antMatchers("/api/"  + versionAPI  + "/api-key/**");
    }
}

