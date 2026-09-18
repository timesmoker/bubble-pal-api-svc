package com.oinkvalley.bubble_pal_api.client;

import com.google.protobuf.Empty;
import com.oinkvalley.bubble_pal_api.dto.content.ReferenceContent;
import com.oinkvalley.bubble_pal_api.dto.fetch.FetchResponse;
import com.oinkvalley.content_fetcher.v1.ContentFetcherServiceGrpc;
import com.oinkvalley.content_fetcher.v1.FetchRequest;
import com.oinkvalley.content_fetcher.v1.PickedContentResponse;
import io.grpc.StatusRuntimeException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/** content-fetcher Fetch/Pick gRPC. */
@Component
@RequiredArgsConstructor
public class ContentFetcherClient {

	private final ContentFetcherServiceGrpc.ContentFetcherServiceBlockingStub contentFetcherStub;

	public FetchResponse fetch(String url) {
		try {
			var response = contentFetcherStub.fetch(FetchRequest.newBuilder().setUrl(url).build());
			return new FetchResponse(response.getUrl(), response.getFinalUrl(), response.getTitle(), response.getText());
		} catch (StatusRuntimeException e) {
			throw new FetchClientException(
					"content fetch gRPC " + e.getStatus().getCode() + ": " + e.getStatus().getDescription(), e);
		} catch (Exception e) {
			throw new FetchClientException("content fetch request failed: " + e.getMessage(), e);
		}
	}

	public ReferenceContent pickContent() {
		try {
			PickedContentResponse response = contentFetcherStub.pick(Empty.getDefaultInstance());
			return new ReferenceContent(
					response.getType(),
					response.getTopic(),
					response.getTitle(),
					response.getUrl(),
					response.getSummary(),
					response.getPublishedAt());
		} catch (StatusRuntimeException e) {
			throw new FetchClientException(
					"pick gRPC " + e.getStatus().getCode() + ": " + e.getStatus().getDescription(), e);
		} catch (Exception e) {
			throw new FetchClientException("pick request failed: " + e.getMessage(), e);
		}
	}
}
