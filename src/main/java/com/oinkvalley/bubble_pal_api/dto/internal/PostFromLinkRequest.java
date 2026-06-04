package com.oinkvalley.bubble_pal_api.dto.internal;

import com.fasterxml.jackson.annotation.JsonProperty;

/** {@code POST /internal/post-from-link} */
public record PostFromLinkRequest(
		@JsonProperty("sourceUrl") String sourceUrl,
		@JsonProperty("characterId") String characterId,
		@JsonProperty("boardId") Long boardId,
		/** false면 생성만, board 미호출. 기본 true. */
		@JsonProperty("publish") Boolean publish) {}
