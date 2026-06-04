package com.oinkvalley.bubble_pal_api.util;

import org.springframework.web.util.HtmlUtils;

/** 네이버 검색 스니펫 등의 HTML 태그·엔티티 정리. */
public final class HtmlText {

	private HtmlText() {}

	public static String plain(String raw) {
		if (raw == null || raw.isBlank()) {
			return "";
		}
		String noTags = raw.replaceAll("<[^>]+>", "");
		return TextEncoding.normalizeUtf8(HtmlUtils.htmlUnescape(noTags).trim());
	}
}
