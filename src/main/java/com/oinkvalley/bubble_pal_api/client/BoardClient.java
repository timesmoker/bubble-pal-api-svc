package com.oinkvalley.bubble_pal_api.client;

import com.oinkvalley.bubble_pal_api.config.ServiceProperties;
import com.oinkvalley.bubble_pal_api.dto.board.BoardInternalPostRequest;
import com.oinkvalley.bubble_pal_api.dto.board.BoardInternalPostResponse;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

/**
 * internal 게시글 생성 — {@code POST /internal/posts}.
 *
 * <p>{@code service.board.base-url} 미설정 시 {@link #isConfigured()} false.
 */
@Component
public class BoardClient {

	private final RestClient boardRestClient;
	private final ServiceProperties services;

	public BoardClient(RestClient boardRestClient, ServiceProperties services) {
		this.boardRestClient = boardRestClient;
		this.services = services;
	}

	public boolean isConfigured() {
		return services.boardOrEmpty().isConfigured();
	}

	public BoardInternalPostResponse createPost(BoardInternalPostRequest request) {
		if (!isConfigured()) {
			throw new BoardClientException("Board service base URL is not configured");
		}
		try {
			BoardInternalPostResponse response = boardRestClient
					.post()
					.uri(services.boardOrEmpty().internalPostUri())
					.contentType(MediaType.APPLICATION_JSON)
					.body(request)
					.retrieve()
					.onStatus(status -> status.is4xxClientError() || status.is5xxServerError(), (req, res) -> {
						throw new BoardClientException("Board HTTP " + res.getStatusCode().value());
					})
					.body(BoardInternalPostResponse.class);
			if (response == null || response.postId() == null || response.postId() <= 0) {
				throw new BoardClientException("Board returned no postId");
			}
			return response;
		} catch (BoardClientException e) {
			throw e;
		} catch (RestClientException e) {
			throw new BoardClientException("Board request failed: " + e.getMessage(), e);
		}
	}
}
