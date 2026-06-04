package com.oinkvalley.bubble_pal_api.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;

@Configuration
public class RestClientConfig {

	@Bean
	RestClient bubblePalEngineRestClient(ServiceProperties services) {
		return RestClient.builder()
				.baseUrl(services.engineBaseUrl())
				.build();
	}

	@Bean
	RestClient contentFetcherRestClient(ServiceProperties services) {
		return RestClient.builder()
				.baseUrl(services.contentFetcherBaseUrl())
				.build();
	}

	@Bean
	RestClient boardRestClient(ServiceProperties services) {
		ServiceProperties.Board board = services.boardOrEmpty();
		return RestClient.builder()
				.baseUrl(board.isConfigured() ? board.baseUrl() : "http://localhost:9")
				.build();
	}
}
