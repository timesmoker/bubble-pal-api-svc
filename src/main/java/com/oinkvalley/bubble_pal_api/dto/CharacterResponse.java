package com.oinkvalley.bubble_pal_api.dto;

import java.time.Instant;
import java.util.List;

/** REST 조회용 캐릭터 문서 표현. */
public record CharacterResponse(
		String characterId,
		String name,
		List<String> canonFacts,
		String personaPrompt,
		String stylePrompt,
		Long boardAuthorUserId,
		Instant createdAt,
		Instant updatedAt) {
}
