package com.oinkvalley.bubble_pal_api.dto.content;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.oinkvalley.bubble_pal_api.dto.fetch.FetchResponse;

/** 생성 요청용 structured 참고 콘텐츠. */
public record ReferenceContent(
		String type,
		String topic,
		String title,
		String url,
		String summary,
		@JsonProperty("publishedAt") String publishedAt) {

	public static ReferenceContent fromFetch(FetchResponse fetch, String url) {
		String title = fetch.title() != null ? fetch.title() : "";
		String summary = fetch.text() != null ? fetch.text() : "";
		// engine ReferenceContent 는 topic·publishedAt 에 null 불가
		return new ReferenceContent("URL", "", title, url, summary, "");
	}
}
