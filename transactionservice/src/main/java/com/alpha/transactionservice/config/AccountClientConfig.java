package com.alpha.transactionservice.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;

@Configuration
public class AccountClientConfig {

	@Bean
	public RestClient accountRestClient() {
		return RestClient.builder().baseUrl("http://localhost:8083").build();
	}
	
	@Bean
	public RestClient customerRestClient()
	{
		return RestClient.builder().baseUrl("http://localhost:8082").build();
	}
}
