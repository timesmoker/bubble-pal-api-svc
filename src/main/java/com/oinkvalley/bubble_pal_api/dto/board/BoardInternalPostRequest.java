package com.oinkvalley.bubble_pal_api.dto.board;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.oinkvalley.bubble_pal_api.dto.PostApiResponse;

/**
 * {@code POST /internal/posts} 요청 body.
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record BoardInternalPostRequest(
		@JsonProperty("boardId") long boardId,
		@JsonProperty("authorUserId") long authorUserId,
		String title,
		String text,
		@JsonProperty("sourceUrl") String sourceUrl,
		@JsonProperty("characterId") String characterId,
		@JsonProperty("authorType") String authorType,
		BoardPostMetadata metadata) {

	public static BoardInternalPostRequest fromGeneration(
			long boardId, long authorUserId, String characterId, PostApiResponse generation) {
		PostApiResponse.SourceSnapshot source = generation.content().source();
		String sourceUrl = null;
		if (source != null && source.url() != null && !source.url().isBlank()) {
			sourceUrl = source.url().trim();
		}
		BoardPostMetadata metadata =
				switch (generation.contextMode()) {
					case "hotNews" -> BoardPostMetadata.dailyRandomPost(source);
					case "sourceUrl" -> BoardPostMetadata.fromLink(source);
					default -> null;
				};
		return new BoardInternalPostRequest(
				boardId,
				authorUserId,
				generation.fin().title(),
				generation.fin().text(),
				sourceUrl,
				characterId,
				"CHARACTER",
				metadata);
	}
}
