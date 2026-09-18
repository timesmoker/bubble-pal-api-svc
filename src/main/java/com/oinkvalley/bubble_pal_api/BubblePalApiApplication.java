package com.oinkvalley.bubble_pal_api;

import com.oinkvalley.board.v1.BoardInternalServiceGrpc;
import com.oinkvalley.bubble_pal_api.config.BubbleProperties;
import com.oinkvalley.bubble_pal_engine.v1.BubblePalEngineServiceGrpc;
import com.oinkvalley.content_fetcher.v1.ContentFetcherServiceGrpc;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.grpc.client.ImportGrpcClients;

/** bubble-pal-api 진입점. */
@SpringBootApplication
@EnableConfigurationProperties(BubbleProperties.class)
@ImportGrpcClients(
		target = "board",
		types = BoardInternalServiceGrpc.BoardInternalServiceBlockingStub.class)
@ImportGrpcClients(
		target = "engine",
		types = BubblePalEngineServiceGrpc.BubblePalEngineServiceBlockingStub.class)
@ImportGrpcClients(
		target = "contentFetcher",
		types = ContentFetcherServiceGrpc.ContentFetcherServiceBlockingStub.class)
public class BubblePalApiApplication {

	public static void main(String[] args) {
		SpringApplication.run(BubblePalApiApplication.class, args);
	}
}
