package com.oinkvalley.bubble_pal_api.dto.internal;

import com.fasterxml.jackson.annotation.JsonProperty;

/** publish 시도 결과. */
public record PublishResult(
		/** {@code published} | {@code skipped} | {@code failed} */
		String status,
		@JsonProperty("boardId") Long boardId,
		@JsonProperty("postId") Long postId,
		String message) {

	public static PublishResult skipped(String message) {
		return new PublishResult("skipped", null, null, message);
	}

	public static PublishResult published(long boardId, long postId) {
		return new PublishResult("published", boardId, postId, null);
	}

	public static PublishResult failed(String message) {
		return new PublishResult("failed", null, null, message);
	}
}
