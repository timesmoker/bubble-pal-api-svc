package com.oinkvalley.bubble_pal_api.client;

import com.google.protobuf.InvalidProtocolBufferException;
import com.google.protobuf.Struct;
import com.google.protobuf.util.JsonFormat;
import com.oinkvalley.board.v1.BoardInternalServiceGrpc;
import com.oinkvalley.board.v1.CreatePostRequest;
import com.oinkvalley.board.v1.CreatePostResponse;
import com.oinkvalley.bubble_pal_api.dto.board.BoardInternalPostRequest;
import com.oinkvalley.bubble_pal_api.dto.board.BoardInternalPostResponse;
import io.grpc.StatusRuntimeException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import tools.jackson.databind.json.JsonMapper;

/** board CreatePost gRPC — 기존 {@code POST /internal/posts} 대체. */
@Component
@RequiredArgsConstructor
public class BoardClient {

	private static final JsonMapper JSON = JsonMapper.shared();

	private final BoardInternalServiceGrpc.BoardInternalServiceBlockingStub boardStub;

	public BoardInternalPostResponse createPost(BoardInternalPostRequest request) {
		try {
			CreatePostResponse response = boardStub.createPost(toProto(request));
			if (response.getPostId() <= 0) {
				throw new BoardClientException("Board returned no postId");
			}
			return new BoardInternalPostResponse(response.getPostId());
		} catch (BoardClientException e) {
			throw e;
		} catch (StatusRuntimeException e) {
			throw new BoardClientException("Board gRPC " + e.getStatus().getCode() + ": " + e.getStatus().getDescription(), e);
		} catch (Exception e) {
			throw new BoardClientException("Board request failed: " + e.getMessage(), e);
		}
	}

	private static CreatePostRequest toProto(BoardInternalPostRequest request)
			throws InvalidProtocolBufferException {
		CreatePostRequest.Builder b = CreatePostRequest.newBuilder()
				.setBoardId(request.boardId())
				.setAuthorUserId(request.authorUserId())
				.setTitle(nullToEmpty(request.title()))
				.setText(nullToEmpty(request.text()));
		if (request.sourceUrl() != null && !request.sourceUrl().isBlank()) {
			b.setSourceUrl(request.sourceUrl());
		}
		if (request.characterId() != null && !request.characterId().isBlank()) {
			b.setCharacterId(request.characterId());
		}
		if (request.authorType() != null && !request.authorType().isBlank()) {
			b.setAuthorType(request.authorType());
		}
		if (request.metadata() != null) {
			Struct.Builder struct = Struct.newBuilder();
			JsonFormat.parser().merge(JSON.writeValueAsString(request.metadata()), struct);
			b.setMetadata(struct);
		}
		return b.build();
	}

	private static String nullToEmpty(String value) {
		return value == null ? "" : value;
	}
}
