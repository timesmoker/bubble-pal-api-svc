package com.oinkvalley.bubble_pal_api.util;

import java.nio.charset.StandardCharsets;

/** UTF-8이 ISO-8859-1로 잘못 해석된 문자열(모지바케) 복구 시도. */
public final class TextEncoding {

	private TextEncoding() {}

	public static String normalizeUtf8(String raw) {
		if (raw == null || raw.isEmpty()) {
			return raw == null ? "" : raw;
		}
		if (containsHangul(raw) || !looksLikeLatinMojibake(raw)) {
			return raw;
		}
		String fixed = new String(raw.getBytes(StandardCharsets.ISO_8859_1), StandardCharsets.UTF_8);
		return containsHangul(fixed) ? fixed : raw;
	}

	private static boolean containsHangul(String s) {
		return s.chars().anyMatch(c -> c >= 0xAC00 && c <= 0xD7A3);
	}

	private static boolean looksLikeLatinMojibake(String s) {
		int suspicious = 0;
		for (int i = 0; i < s.length(); i++) {
			char c = s.charAt(i);
			if (c == 'ë' || c == 'ì' || c == 'ê' || c == 'í' || c == 'Ã' || c == '©') {
				suspicious++;
			}
		}
		return suspicious >= 2;
	}
}
