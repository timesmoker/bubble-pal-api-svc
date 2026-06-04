package com.oinkvalley.bubble_pal_api.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

/** 외부 HTTP 연동 base URL (application.properties {@code service.*}). */
@ConfigurationProperties(prefix = "service")
public record ServiceProperties(BubblePalEngine bubblePalEngine, ContentFetcher contentFetcher, Board board) {

	public String engineBaseUrl() {
		return bubblePalEngine != null && bubblePalEngine.baseUrl() != null ? bubblePalEngine.baseUrl() : "";
	}

	public String contentFetcherBaseUrl() {
		return contentFetcher != null && contentFetcher.baseUrl() != null ? contentFetcher.baseUrl() : "";
	}

	public Board boardOrEmpty() {
		return board != null ? board : new Board("", "/internal/posts");
	}

	public record BubblePalEngine(String baseUrl) {}

	public record ContentFetcher(String baseUrl) {}

	/** internal 게시 — base URL·path. */
	public record Board(String baseUrl, String internalPostPath) {

		public boolean isConfigured() {
			return baseUrl != null && !baseUrl.isBlank();
		}

		public String internalPostUri() {
			if (internalPostPath == null || internalPostPath.isBlank()) {
				return "/internal/posts";
			}
			String path = internalPostPath.trim();
			return path.startsWith("/") ? path : "/" + path;
		}
	}
}
