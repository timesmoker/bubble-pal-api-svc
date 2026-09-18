package com.oinkvalley.bubble_pal_api.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.oinkvalley.bubble_pal_api.dto.content.ReferenceContent;
import com.oinkvalley.bubble_pal_api.dto.engine.ContentEngineResponse;
import com.oinkvalley.bubble_pal_api.dto.engine.PipelineMeta;
import com.oinkvalley.bubble_pal_api.dto.fetch.FetchResponse;

/**
 * POST /bubble-pal/generations — 파이프라인 단계별 결과.
 *
 * <ul>
 *   <li>{@code content} — 재료(source·reference·notes)
 *   <li>{@code draft} — generation 초안
 *   <li>{@code final} — tone·save 최종 게시글
 * </ul>
 */
public record PostApiResponse(
		@JsonProperty("characterId") String characterId,
		@JsonProperty("characterName") String characterName,
		String brief,
		@JsonProperty("contextMode") String contextMode,
		ContentBlock content,
		DraftBlock draft,
		@JsonProperty("final") FinalBlock fin,
		PipelineMeta pipeline) {

	public static PostApiResponse from(
			String characterId,
			String brief,
			String contextMode,
			SourceSnapshot source,
			ReferenceContent reference,
			String notes,
			ContentEngineResponse engine) {
		String referenceContext =
				engine.referenceContext() != null ? engine.referenceContext() : "";
		return new PostApiResponse(
				characterId,
				engine.characterName(),
				brief,
				contextMode,
				new ContentBlock(source, reference, notes, referenceContext),
				new DraftBlock(engine.draftTitle(), engine.draftText()),
				new FinalBlock(engine.title(), engine.text()),
				engine.pipeline());
	}

	public record ContentBlock(
			SourceSnapshot source,
			ReferenceContent reference,
			String notes,
			@JsonProperty("referenceContext") String referenceContext) {}

	public record DraftBlock(String title, String text) {}

	public record FinalBlock(String title, String text) {}

	public record ResultBlock(
			@JsonProperty("draftTitle") String draftTitle,
			@JsonProperty("draftText") String draftText,
			String title,
			String text) {}

	/** 최종 게시글에 남길 source snapshot. */
	public record SourceSnapshot(
			String type,
			String topic,
			String title,
			String url,
			@JsonProperty("publishedAt") String publishedAt) {

		public static SourceSnapshot fromReference(ReferenceContent ref) {
			return new SourceSnapshot(
					ref.type(), ref.topic(), ref.title(), ref.url(), ref.publishedAt());
		}

		public static SourceSnapshot fromDirectUrl(FetchResponse fetch, String url) {
			return new SourceSnapshot("URL", null, fetch.title(), url, null);
		}
	}

	@Deprecated
	@JsonProperty("sourceNews")
	public SourceSnapshot sourceNews() {
		return content.source();
	}

	@Deprecated
	@JsonProperty("contextSentToEngine")
	public String contextSentToEngine() {
		return content.referenceContext();
	}

	@Deprecated
	@JsonProperty("result")
	public ResultBlock result() {
		return new ResultBlock(draft.title(), draft.text(), fin.title(), fin.text());
	}
}
