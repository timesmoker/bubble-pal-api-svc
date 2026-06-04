package com.oinkvalley.bubble_pal_api.dto.engine;

import com.fasterxml.jackson.annotation.JsonProperty;

public record ContentEngineResponse(
		@JsonProperty("contentKind") String contentKind,
		@JsonProperty("characterId") String characterId,
		@JsonProperty("characterName") String characterName,
		String title,
		String text,
		@JsonProperty("draftTitle") String draftTitle,
		@JsonProperty("draftText") String draftText,
		@JsonProperty("tonedTitle") String tonedTitle,
		@JsonProperty("tonedText") String tonedText,
		@JsonProperty("referenceContext") String referenceContext,
		PipelineMeta pipeline) {
}
