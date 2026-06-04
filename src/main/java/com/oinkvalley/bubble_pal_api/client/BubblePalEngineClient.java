package com.oinkvalley.bubble_pal_api.client;

import com.oinkvalley.bubble_pal_api.dto.engine.ContentEngineResponse;
import com.oinkvalley.bubble_pal_api.dto.engine.PostEngineRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

/** 생성 서비스 internal HTTP — POST /post */
@Component
@RequiredArgsConstructor
public class BubblePalEngineClient {

	private final RestClient bubblePalEngineRestClient;

	public ContentEngineResponse post(PostEngineRequest request) {
		try {
			ContentEngineResponse response = bubblePalEngineRestClient
					.post()
					.uri("/post")
					.body(request)
					.retrieve()
					.body(ContentEngineResponse.class);
			if (response == null) {
				throw new EngineClientException("Empty response from post generation");
			}
			return response;
		} catch (RestClientException e) {
			throw new EngineClientException("Engine request failed: " + e.getMessage(), e);
		}
	}
}
