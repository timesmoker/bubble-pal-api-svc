package com.oinkvalley.bubble_pal_api.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;

/** 생성 HTTP character 필드 (camelCase JSON). */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record CharacterPayload(
		@JsonProperty("characterId") String characterId,
		String name,
		@JsonProperty("canonFacts") List<String> canonFacts,
		@JsonProperty("personaPrompt") String personaPrompt,
		@JsonProperty("stylePrompt") String stylePrompt,
		@JsonProperty("admittedCanonFacts") List<String> admittedCanonFacts) {
}
