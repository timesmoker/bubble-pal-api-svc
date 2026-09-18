package com.oinkvalley.bubble_pal_api.service;

import com.oinkvalley.bubble_pal_api.client.BubblePalEngineClient;
import com.oinkvalley.bubble_pal_api.client.ContentFetcherClient;
import com.oinkvalley.bubble_pal_api.config.BubbleProperties;
import com.oinkvalley.bubble_pal_api.dto.CharacterPayload;
import com.oinkvalley.bubble_pal_api.dto.PostApiRequest;
import com.oinkvalley.bubble_pal_api.dto.PostApiResponse;
import com.oinkvalley.bubble_pal_api.dto.PostApiResponse.SourceSnapshot;
import com.oinkvalley.bubble_pal_api.dto.content.ReferenceContent;
import com.oinkvalley.bubble_pal_api.dto.engine.ContentEngineResponse;
import com.oinkvalley.bubble_pal_api.dto.engine.PostEngineRequest;
import com.oinkvalley.bubble_pal_api.dto.fetch.FetchResponse;
import org.springframework.stereotype.Service;

/** POST /bubble-pal/generations — 캐릭터 조회, 재료 수집, engine HTTP 호출. */
@Service
public class ContentService {

	private final CharacterService characterService;
	private final BubblePalEngineClient engineClient;
	private final ContentFetcherClient contentFetcherClient;
	private final BubbleProperties bubble;

	public ContentService(
			CharacterService characterService,
			BubblePalEngineClient engineClient,
			ContentFetcherClient contentFetcherClient,
			BubbleProperties bubble) {
		this.characterService = characterService;
		this.engineClient = engineClient;
		this.contentFetcherClient = contentFetcherClient;
		this.bubble = bubble;
	}

	public PostApiResponse post(PostApiRequest request) {
		validateModes(request);

		String characterId = resolveCharacterId(request.characterId());
		String notes = request.context() != null ? request.context().trim() : "";

		ResolvedInput resolved = resolveInput(request);
		String brief = resolveBrief(request.brief());

		CharacterPayload character = characterService.getEnginePayload(characterId);
		ContentEngineResponse result =
				engineClient.post(
						new PostEngineRequest(brief, resolved.reference(), notes, character));

		return PostApiResponse.from(
				characterId,
				brief,
				resolved.contextMode(),
				resolved.source(),
				resolved.reference(),
				notes,
				result);
	}

	private static void validateModes(PostApiRequest request) {
		boolean hasUrl = request.sourceUrl() != null && !request.sourceUrl().isBlank();
		boolean pickHot = Boolean.TRUE.equals(request.pickHotNews());
		if (hasUrl && pickHot) {
			throw new IllegalArgumentException("sourceUrl and pickHotNews cannot be used together");
		}
	}

	private ResolvedInput resolveInput(PostApiRequest request) {
		if (request.sourceUrl() != null && !request.sourceUrl().isBlank()) {
			FetchResponse fetch = contentFetcherClient.fetch(request.sourceUrl().trim());
			String url =
					fetch.finalUrl() != null && !fetch.finalUrl().isBlank() ? fetch.finalUrl() : fetch.url();
			SourceSnapshot source = SourceSnapshot.fromDirectUrl(fetch, url);
			ReferenceContent reference = ReferenceContent.fromFetch(fetch, url);
			return new ResolvedInput("sourceUrl", source, reference);
		}
		if (Boolean.TRUE.equals(request.pickHotNews())) {
			ReferenceContent picked = contentFetcherClient.pickContent();
			SourceSnapshot source = SourceSnapshot.fromReference(picked);
			return new ResolvedInput("hotNews", source, picked);
		}
		return new ResolvedInput("manual", null, null);
	}

	private String resolveCharacterId(String characterId) {
		if (characterId != null && !characterId.isBlank()) {
			return characterId.trim();
		}
		String fallback = bubble.defaultCharacterId();
		if (fallback == null || fallback.isBlank()) {
			throw new IllegalArgumentException("characterId is required when bubble.default-character-id is not set");
		}
		return fallback.trim();
	}

	private String resolveBrief(String brief) {
		if (brief != null && !brief.isBlank()) {
			return brief.trim();
		}
		String fallback = bubble.defaultBrief();
		if (fallback == null || fallback.isBlank()) {
			throw new IllegalArgumentException("brief is required when bubble.default-brief is not set");
		}
		return fallback.trim();
	}

	private record ResolvedInput(String contextMode, SourceSnapshot source, ReferenceContent reference) {}
}
