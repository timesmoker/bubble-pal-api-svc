package com.oinkvalley.bubble_pal_api.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

/** bubble-pal 도메인·운영 설정 ({@code bubble.*} — Helm chart env SOT: infra/k3s/values/bubble-pal-api/). */
@ConfigurationProperties(prefix = "bubble")
public record BubbleProperties(
		String defaultCharacterId,
		String defaultBrief,
		Publish publish) {

	public Publish publishOrDefault() {
		return publish != null ? publish : new Publish(0L, "", null, true);
	}

	/** internal publish 기본값 — Helm chart env. */
	public record Publish(Long boardId, String characterId, Long authorUserId, boolean enabled) {

		public boolean hasBoardId() {
			return boardId != null && boardId > 0;
		}

		public String resolvedCharacterId(String defaultCharacterId) {
			if (characterId != null && !characterId.isBlank()) {
				return characterId.trim();
			}
			return defaultCharacterId;
		}
	}
}
