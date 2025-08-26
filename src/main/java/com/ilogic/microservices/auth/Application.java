package com.ilogic.microservices.auth;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.web.client.RestTemplateBuilder;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.cloud.context.config.annotation.RefreshScope;
import org.springframework.cloud.netflix.eureka.EnableEurekaClient;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Import;
import org.springframework.context.annotation.Profile;
import org.springframework.core.env.Environment;
import org.springframework.messaging.converter.MappingJackson2MessageConverter;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.socket.client.WebSocketClient;
import org.springframework.web.socket.client.standard.StandardWebSocketClient;
import org.springframework.web.socket.messaging.WebSocketStompClient;
import org.springframework.web.socket.sockjs.client.SockJsClient;
import org.springframework.web.socket.sockjs.client.Transport;
import org.springframework.web.socket.sockjs.client.WebSocketTransport;

import com.ilogic.microservices.CommonConfiguration;
import com.ilogic.microservices.auth.aspect.ActionAspect;
import com.ilogic.microservices.auth.model.Account;
import com.ilogic.microservices.auth.model.Role;
import com.ilogic.microservices.auth.repo.AccountRepo;
import com.ilogic.microservices.auth.service.AccountService;
import com.ilogic.microservices.auth.util.CloudRestUtil;
import com.ilogic.microservices.auth.util.RestUtil;
import com.ilogic.microservices.auth.util.SSLComputeRestUtil;

@ComponentScan
@EnableAutoConfiguration
@EnableEurekaClient
@SpringBootApplication
@EnableCaching
@Import(CommonConfiguration.class)
public class Application {	
	// The logger
	private static Logger logger = LoggerFactory.getLogger(Application.class);
	
	@Autowired
	Environment environment;
	
	@Bean
	public BCryptPasswordEncoder passwordEncoder() {
		return new BCryptPasswordEncoder();
	}

	public static void main(String[] args) {
		SpringApplication.run(Application.class, args);
	}		
    
	@Bean
	public RestTemplate restTemplate(RestTemplateBuilder builder) {
	   // Do any additional configuration here
	   return builder.build();
	}
	
		
	@Bean
	@Qualifier("restUtil")
	@Profile({"development"})
	@RefreshScope
	public RestUtil restUtil() {
	   return new RestUtil();
	}
	
	@Bean
	@Qualifier("restUtil")
	@Profile({"cloud_test","production","cloud_beta"})
	@RefreshScope
	public RestUtil cloudRestUtil() {
	   return new CloudRestUtil();
	}
	
	@Bean
	@Qualifier("restUtil")
	@Profile({"compute_live","compute_beta"})
	@RefreshScope
	public RestUtil sslComputeRestUtil() {
	   return new SSLComputeRestUtil();
	}
	
	@Bean
	public WebSocketStompClient stompClient() {
		WebSocketClient simpleWebSocketClient = new StandardWebSocketClient();
		List<Transport> transports = new ArrayList<>(1);
		transports.add(new WebSocketTransport(simpleWebSocketClient));

		SockJsClient sockJsClient = new SockJsClient(transports);
		WebSocketStompClient stompClient = new WebSocketStompClient(
				sockJsClient);
		stompClient.setMessageConverter(new MappingJackson2MessageConverter());

		return stompClient;
	}
	
	
	@Bean
	public ThreadPoolTaskExecutor taskExecutor() {
		ThreadPoolTaskExecutor pool = new ThreadPoolTaskExecutor();
		pool.setCorePoolSize(50);
		pool.setMaxPoolSize(200);
		pool.setWaitForTasksToCompleteOnShutdown(true);
		pool.setThreadNamePrefix("ILOGIC Thread Pool");
		return pool;
	}
	
	@Bean
	public ActionAspect actionAspect() {
	   return new ActionAspect();
	}

	@Bean
	CommandLineRunner init(AccountService accountService) {
		//return (evt) -> Arrays.asList("proxy,user,admin,driver1,driver2,sorting,om,linehaul".split(","))
		return (evt) -> Arrays.asList("om,proxy".split(","))
				.forEach(username -> {
					if (username.equals("proxy")) {
						accountService.registerAccount(username, "", "", "", Role.ROLE_USER,
								"0ca9e703-d361-4800-a135-43ba3a6c6599", true, null);
//						accountService.registerAccount("0909678675", "", "", "", Role.ROLE_USER,
//								"123456", true, null);
//						accountService.registerAccount("0909678676", "", "", "", Role.ROLE_USER,
//								"123456", true, null);
//						accountService.registerAccount("0909678677", "", "", "", Role.ROLE_USER,
//								"123456", true, null);
//						accountService.registerAccount("0909678678", "", "", "", Role.ROLE_USER,
//								"123456", true, null);
//						accountService.registerAccount("0909678679", "", "", "", Role.ROLE_USER,
//								"123456", true, null);
					} else if (username.equals("om")) {
						accountService.registerAccount(username, "", "", "", Role.ROLE_OPERATION_MANAGER,
								"ilove1log1c", true, null);
					}
				});
	}
}
