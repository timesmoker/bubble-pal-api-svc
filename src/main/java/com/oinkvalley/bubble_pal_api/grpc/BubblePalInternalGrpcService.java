package com.oinkvalley.bubble_pal_api.grpc;

import com.google.protobuf.Empty;
import com.google.protobuf.Struct;
import com.google.protobuf.util.JsonFormat;
import com.oinkvalley.bubble_pal_api.dto.internal.DailyPostForceRequest;
import com.oinkvalley.bubble_pal_api.dto.internal.InternalPublishResponse;
import com.oinkvalley.bubble_pal_api.dto.internal.PostFromLinkRequest;
import com.oinkvalley.bubble_pal_api.dto.internal.PublishResult;
import com.oinkvalley.bubble_pal_api.service.PublishService;
import com.oinkvalley.bubble_pal_api.v1.BubblePalInternalServiceGrpc;
import io.grpc.Status;
import io.grpc.stub.StreamObserver;
import lombok.RequiredArgsConstructor;
import org.springframework.grpc.server.service.GrpcService;
import tools.jackson.databind.json.JsonMapper;

/** 기존 {@code /internal/cron/*}, {@code /internal/post-from-link} 대체. */
@GrpcService
@RequiredArgsConstructor
public class BubblePalInternalGrpcService extends BubblePalInternalServiceGrpc.BubblePalInternalServiceImplBase {

	private static final JsonMapper JSON = JsonMapper.shared();

	private final PublishService publishService;

	@Override
	public void cronDailyPost(
			Empty request, StreamObserver<com.oinkvalley.bubble_pal_api.v1.InternalPublishResponse> responseObserver) {
		respond(() -> publishService.cronDailyPost(), responseObserver);
	}

	@Override
	public void cronDailyPostForce(
			com.oinkvalley.bubble_pal_api.v1.DailyPostForceRequest request,
			StreamObserver<com.oinkvalley.bubble_pal_api.v1.InternalPublishResponse> responseObserver) {
		respond(() -> publishService.cronDailyPostForce(toForceDto(request)), responseObserver);
	}

	@Override
	public void postFromLink(
			com.oinkvalley.bubble_pal_api.v1.PostFromLinkRequest request,
			StreamObserver<com.oinkvalley.bubble_pal_api.v1.InternalPublishResponse> responseObserver) {
		respond(() -> publishService.postFromLink(toLinkDto(request)), responseObserver);
	}

	private void respond(
			Publisher call,
			StreamObserver<com.oinkvalley.bubble_pal_api.v1.InternalPublishResponse> responseObserver) {
		try {
			responseObserver.onNext(toProto(call.run()));
			responseObserver.onCompleted();
		} catch (IllegalArgumentException e) {
			responseObserver.onError(
					Status.INVALID_ARGUMENT.withDescription(e.getMessage()).asRuntimeException());
		} catch (Exception e) {
			responseObserver.onError(
					Status.INTERNAL.withDescription(e.getMessage()).withCause(e).asRuntimeException());
		}
	}

	private static DailyPostForceRequest toForceDto(
			com.oinkvalley.bubble_pal_api.v1.DailyPostForceRequest request) {
		return new DailyPostForceRequest(
				request.hasCharacterId() ? request.getCharacterId() : null,
				request.hasBoardId() ? request.getBoardId() : null,
				request.hasAuthorUserId() ? request.getAuthorUserId() : null,
				request.hasPublish() ? request.getPublish() : null);
	}

	private static PostFromLinkRequest toLinkDto(
			com.oinkvalley.bubble_pal_api.v1.PostFromLinkRequest request) {
		return new PostFromLinkRequest(
				request.getSourceUrl(),
				request.hasCharacterId() ? request.getCharacterId() : null,
				request.hasBoardId() ? request.getBoardId() : null,
				request.hasPublish() ? request.getPublish() : null);
	}

	private static com.oinkvalley.bubble_pal_api.v1.InternalPublishResponse toProto(InternalPublishResponse dto)
			throws Exception {
		Struct.Builder generation = Struct.newBuilder();
		JsonFormat.parser().ignoringUnknownFields().merge(JSON.writeValueAsString(dto.generation()), generation);

		com.oinkvalley.bubble_pal_api.v1.PublishResult.Builder publish =
				com.oinkvalley.bubble_pal_api.v1.PublishResult.newBuilder()
						.setStatus(nullToEmpty(dto.publish().status()));
		PublishResult p = dto.publish();
		if (p.boardId() != null) {
			publish.setBoardId(p.boardId());
		}
		if (p.postId() != null) {
			publish.setPostId(p.postId());
		}
		if (p.message() != null && !p.message().isBlank()) {
			publish.setMessage(p.message());
		}
		return com.oinkvalley.bubble_pal_api.v1.InternalPublishResponse.newBuilder()
				.setGeneration(generation)
				.setPublish(publish)
				.build();
	}

	private static String nullToEmpty(String value) {
		return value == null ? "" : value;
	}

	@FunctionalInterface
	private interface Publisher {
		InternalPublishResponse run();
	}
}
