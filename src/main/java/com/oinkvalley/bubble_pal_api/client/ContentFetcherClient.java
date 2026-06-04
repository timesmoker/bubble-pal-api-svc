package com.oinkvalley.bubble_pal_api.client;

import com.oinkvalley.bubble_pal_api.dto.content.ReferenceContent;
import com.oinkvalley.bubble_pal_api.dto.fetch.FetchRequest;
import com.oinkvalley.bubble_pal_api.dto.fetch.FetchResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

/** 본문·RSS 수집 internal HTTP. */
@Component
@RequiredArgsConstructor
public class ContentFetcherClient {

	private final RestClient contentFetcherRestClient;

	public FetchResponse fetch(String url) {
		try {
			FetchResponse response = contentFetcherRestClient
					.post()
					.uri("/fetch")
					.body(new FetchRequest(url))
					.retrieve()
					.body(FetchResponse.class);
			if (response == null) {
				throw new FetchClientException("Empty response from content fetch");
			}
			return response;
		} catch (RestClientException e) {
			throw new FetchClientException("content fetch request failed: " + e.getMessage(), e);
		}
	}

	public ReferenceContent pickContent() {
		try {
			ReferenceContent response =
					contentFetcherRestClient.post().uri("/pick").retrieve().body(ReferenceContent.class);
			if (response == null) {
				throw new FetchClientException("Empty response from pick");
			}
			return response;
		} catch (RestClientException e) {
			throw new FetchClientException("pick request failed: " + e.getMessage(), e);
		}
	}
}
