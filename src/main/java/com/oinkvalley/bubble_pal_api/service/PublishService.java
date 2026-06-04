package com.oinkvalley.bubble_pal_api.service;

import com.oinkvalley.bubble_pal_api.client.BoardClient;
import com.oinkvalley.bubble_pal_api.client.BoardClientException;
import com.oinkvalley.bubble_pal_api.config.BubbleProperties;
import com.oinkvalley.bubble_pal_api.dto.PostApiRequest;
import com.oinkvalley.bubble_pal_api.dto.PostApiResponse;
import com.oinkvalley.bubble_pal_api.dto.board.BoardInternalPostRequest;
import com.oinkvalley.bubble_pal_api.dto.board.BoardInternalPostResponse;
import com.oinkvalley.bubble_pal_api.dto.internal.InternalPublishResponse;
import com.oinkvalley.bubble_pal_api.dto.internal.DailyPostForceRequest;
import com.oinkvalley.bubble_pal_api.dto.internal.PostFromLinkRequest;
import com.oinkvalley.bubble_pal_api.dto.internal.PublishResult;
import com.oinkvalley.bubble_pal_api.db.domain.Character;
import org.springframework.stereotype.Service;

/** internal — 생성 후 선택적 게시 HTTP. */
@Service
public class PublishService {

	private final ContentService contentService;
	private final CharacterService characterService;
	private final BoardClient boardClient;
	private final BubbleProperties bubble;

	public PublishService(
			ContentService contentService,
			CharacterService characterService,
			BoardClient boardClient,
			BubbleProperties bubble) {
		this.contentService = contentService;
		this.characterService = characterService;
		this.boardClient = boardClient;
		this.bubble = bubble;
	}

	/** Cron: pickHotNews 생성 + 선택 publish. */
	public InternalPublishResponse cronDailyPost() {
		String characterId = resolveCharacterId(null);
		PostApiRequest request = new PostApiRequest(characterId, null, null, null, true);
		PostApiResponse generation = contentService.post(request);
		PublishResult publish = maybePublish(characterId, null, generation, shouldPublishByDefault(), null);
		return new InternalPublishResponse(generation, publish);
	}

	/** 테스트용: 캐릭터·게시판·작성자(userId) 를 강제로 넣어 실행. */
	public InternalPublishResponse cronDailyPostForce(DailyPostForceRequest request) {
		String characterId = resolveCharacterId(request != null ? request.characterId() : null);
		PostApiRequest genRequest = new PostApiRequest(characterId, null, null, null, true);
		PostApiResponse generation = contentService.post(genRequest);

		boolean publish = request == null || request.publish() == null ? true : request.publish();
		Long boardIdOverride = request != null ? request.boardId() : null;
		Long authorUserIdOverride = request != null ? request.authorUserId() : null;

		PublishResult publishResult =
				maybePublish(characterId, boardIdOverride, generation, publish, authorUserIdOverride);
		return new InternalPublishResponse(generation, publishResult);
	}

	/** sourceUrl 생성 + 선택 publish. */
	public InternalPublishResponse postFromLink(PostFromLinkRequest request) {
		if (request.sourceUrl() == null || request.sourceUrl().isBlank()) {
			throw new IllegalArgumentException("sourceUrl is required");
		}
		String characterId = resolveCharacterId(request.characterId());
		PostApiRequest genRequest =
				new PostApiRequest(characterId, null, null, request.sourceUrl().trim(), false);
		PostApiResponse generation = contentService.post(genRequest);
		boolean publish = request.publish() == null || request.publish();
		PublishResult publishResult =
				maybePublish(characterId, request.boardId(), generation, publish, null);
		return new InternalPublishResponse(generation, publishResult);
	}

	private boolean shouldPublishByDefault() {
		return bubble.publishOrDefault().enabled();
	}

	private String resolveCharacterId(String override) {
		if (override != null && !override.isBlank()) {
			return override.trim();
		}
		String fallback = bubble.publishOrDefault().resolvedCharacterId(bubble.defaultCharacterId());
		if (fallback != null && !fallback.isBlank()) {
			return fallback.trim();
		}
		fallback = bubble.defaultCharacterId();
		if (fallback == null || fallback.isBlank()) {
			throw new IllegalArgumentException(
					"characterId is required when bubble.publish.character-id and bubble.default-character-id are not set");
		}
		return fallback.trim();
	}

	private long resolveBoardId(Long override) {
		if (override != null && override > 0) {
			return override;
		}
		BubbleProperties.Publish publish = bubble.publishOrDefault();
		if (!publish.hasBoardId()) {
			throw new IllegalArgumentException(
					"boardId is required when bubble.publish.board-id is not set");
		}
		return publish.boardId();
	}

	private PublishResult maybePublish(
			String characterId,
			Long boardIdOverride,
			PostApiResponse generation,
			boolean publish,
			Long authorUserIdOverride) {
		if (!publish) {
			return PublishResult.skipped("publish=false");
		}
		if (!boardClient.isConfigured()) {
			return PublishResult.skipped("SERVICE_BOARD_BASE_URL is not configured");
		}

		Character character = characterService.requireById(characterId);
		BubbleProperties.Publish publishConfig = bubble.publishOrDefault();

		Long authorUserId;
		if (authorUserIdOverride != null) {
			authorUserId = authorUserIdOverride;
		} else if (publishConfig.authorUserId() != null) {
			authorUserId = publishConfig.authorUserId();
		} else {
			authorUserId = character.getBoardAuthorUserId();
		}

		if (authorUserId == null || authorUserId <= 0) {
			return PublishResult.failed(
					"authorUserId is required for publish (override or bubble.publish.author-user-id, or character.boardAuthorUserId)");
		}

		long boardId = resolveBoardId(boardIdOverride);
		try {
			BoardInternalPostResponse created = boardClient.createPost(
					BoardInternalPostRequest.fromGeneration(boardId, authorUserId, characterId, generation));
			return PublishResult.published(boardId, created.postId());
		} catch (BoardClientException e) {
			return PublishResult.failed(e.getMessage());
		}
	}
}
