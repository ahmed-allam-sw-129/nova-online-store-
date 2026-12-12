package com.nova.orders_service.client;

import org.springframework.cloud.client.loadbalancer.LoadBalanced;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;

@Configuration
public class ClientConfig {

	public static final String LOAD_BALANCED_BUILDER = "loadBalancedRestClientBuilder";

	@Bean(name = LOAD_BALANCED_BUILDER)
	@LoadBalanced
	RestClient.Builder loadBalancedRestClientBuilder() {
		return RestClient.builder();
	}
}
