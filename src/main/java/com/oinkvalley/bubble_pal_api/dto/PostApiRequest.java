package com.oinkvalley.bubble_pal_api.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * 게시글 생성 요청.
 *
 * <ul>
 *   <li>기본: {@code brief} (+ 선택 {@code context} → 생성 요청 notes)
 *   <li>{@code sourceUrl}: 링크 모드 — 본문 수집 후 {@link com.oinkvalley.bubble_pal_api.dto.content.ReferenceContent}
 *   <li>{@code pickHotNews}: RSS 1건 수집 후 생성
 * </ul>
 */
public record PostApiRequest(
		String characterId,
		String brief,
		String context,
		String sourceUrl,
		@JsonProperty("pickHotNews") Boolean pickHotNews) {
}
