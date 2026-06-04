package com.oinkvalley.bubble_pal_api.dto.board;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.oinkvalley.bubble_pal_api.dto.PostApiResponse.SourceSnapshot;
import java.util.LinkedHashMap;
import java.util.Map;

/** internal 게시 metadata — source snapshot·generationType. */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record BoardPostMetadata(
		@JsonProperty("generationType") String generationType, Map<String, Object> source) {

	public static BoardPostMetadata dailyRandomPost(SourceSnapshot snapshot) {
		return new BoardPostMetadata("DAILY_RANDOM_POST", sourceMap(snapshot));
	}

	public static BoardPostMetadata fromLink(SourceSnapshot snapshot) {
		return new BoardPostMetadata("POST_FROM_LINK", sourceMap(snapshot));
	}

	private static Map<String, Object> sourceMap(SourceSnapshot snapshot) {
		if (snapshot == null) {
			return null;
		}
		Map<String, Object> map = new LinkedHashMap<>();
		if (snapshot.type() != null) {
			map.put("type", snapshot.type());
		}
		if (snapshot.topic() != null) {
			map.put("topic", snapshot.topic());
		}
		if (snapshot.title() != null) {
			map.put("title", snapshot.title());
		}
		if (snapshot.url() != null) {
			map.put("url", snapshot.url());
		}
		if (snapshot.publishedAt() != null) {
			map.put("publishedAt", snapshot.publishedAt());
		}
		return map.isEmpty() ? null : map;
	}
}
