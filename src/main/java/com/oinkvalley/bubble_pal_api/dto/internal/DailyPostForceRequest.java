package com.oinkvalley.bubble_pal_api.dto.internal;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

/** 테스트용: CronDailyPost 를 즉시 강제 실행하기 위한 요청 바디. */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record DailyPostForceRequest(
		/** bubble.default-character-id / bubble.publish.character-id 보다 우선. */
		@JsonProperty("characterId") String characterId,
		/** bubble.publish.board-id 보다 우선. */
		@JsonProperty("boardId") Long boardId,
		/** bubble.publish.author-user-id 보다 우선. 없으면 character.boardAuthorUserId 사용. */
		@JsonProperty("authorUserId") Long authorUserId,
		/** default는 true. false면 publish 단계만 스킵. */
		@JsonProperty("publish") Boolean publish) {}

