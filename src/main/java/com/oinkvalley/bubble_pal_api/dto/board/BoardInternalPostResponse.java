package com.oinkvalley.bubble_pal_api.dto.board;

import com.fasterxml.jackson.annotation.JsonProperty;

/** {@code POST /internal/posts} 응답. */
public record BoardInternalPostResponse(@JsonProperty("postId") Long postId) {}
