package com.oinkvalley.bubble_pal_api.client;

import com.oinkvalley.bubble_pal_api.dto.CharacterPayload;
import com.oinkvalley.bubble_pal_api.dto.content.ReferenceContent;
import com.oinkvalley.bubble_pal_api.dto.engine.ContentEngineResponse;
import com.oinkvalley.bubble_pal_api.dto.engine.PipelineMeta;
import com.oinkvalley.bubble_pal_api.dto.engine.PostEngineRequest;
import com.oinkvalley.bubble_pal_engine.v1.BubblePalEngineServiceGrpc;
import com.oinkvalley.bubble_pal_engine.v1.CharacterInput;
import com.oinkvalley.bubble_pal_engine.v1.ContentResponse;
import com.oinkvalley.bubble_pal_engine.v1.CreatePostRequest;
import io.grpc.StatusRuntimeException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/** engine CreatePost gRPC — 기존 {@code POST /post} 대체. */
@Component
@RequiredArgsConstructor
public class BubblePalEngineClient {

	private final BubblePalEngineServiceGrpc.BubblePalEngineServiceBlockingStub engineStub;

	public ContentEngineResponse post(PostEngineRequest request) {
		try {
			ContentResponse response = engineStub.createPost(toProto(request));
			return toDto(response);
		} catch (StatusRuntimeException e) {
			throw new EngineClientException(
					"Engine gRPC " + e.getStatus().getCode() + ": " + e.getStatus().getDescription(), e);
		} catch (Exception e) {
			throw new EngineClientException("Engine request failed: " + e.getMessage(), e);
		}
	}

	private static CreatePostRequest toProto(PostEngineRequest request) {
		CreatePostRequest.Builder b = CreatePostRequest.newBuilder()
				.setBrief(nullToEmpty(request.brief()))
				.setNotes(nullToEmpty(request.notes()))
				.setCharacter(toCharacter(request.character()));
		if (request.content() != null) {
			b.setContent(toReference(request.content()));
		}
		return b.build();
	}

	private static CharacterInput toCharacter(CharacterPayload c) {
		CharacterInput.Builder b = CharacterInput.newBuilder()
				.setCharacterId(nullToEmpty(c.characterId()))
				.setName(nullToEmpty(c.name()))
				.setPersonaPrompt(nullToEmpty(c.personaPrompt()))
				.setStylePrompt(nullToEmpty(c.stylePrompt()));
		if (c.canonFacts() != null) {
			b.addAllCanonFacts(c.canonFacts());
		}
		if (c.admittedCanonFacts() != null) {
			b.addAllAdmittedCanonFacts(c.admittedCanonFacts());
		}
		return b.build();
	}

	private static com.oinkvalley.bubble_pal_engine.v1.ReferenceContent toReference(ReferenceContent c) {
		return com.oinkvalley.bubble_pal_engine.v1.ReferenceContent.newBuilder()
				.setType(nullToEmpty(c.type()))
				.setTopic(nullToEmpty(c.topic()))
				.setTitle(nullToEmpty(c.title()))
				.setUrl(nullToEmpty(c.url()))
				.setSummary(nullToEmpty(c.summary()))
				.setPublishedAt(nullToEmpty(c.publishedAt()))
				.build();
	}

	private static ContentEngineResponse toDto(ContentResponse r) {
		PipelineMeta pipeline = null;
		if (r.hasPipeline()) {
			pipeline = new PipelineMeta(
					r.getPipeline().getStagesUsedList(),
					r.getPipeline().getModelsUsedList(),
					r.getPipeline().getSkipReasonsList(),
					r.getPipeline().getTraceList());
		}
		return new ContentEngineResponse(
				r.getContentKind(),
				r.getCharacterId(),
				r.getCharacterName(),
				r.getTitle(),
				r.getText(),
				r.getDraftTitle(),
				r.getDraftText(),
				r.getTonedTitle(),
				r.getTonedText(),
				r.getReferenceContext(),
				pipeline);
	}

	private static String nullToEmpty(String value) {
		return value == null ? "" : value;
	}
}
