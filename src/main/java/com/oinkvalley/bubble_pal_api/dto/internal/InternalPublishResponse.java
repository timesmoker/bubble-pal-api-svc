package com.oinkvalley.bubble_pal_api.dto.internal;

import com.oinkvalley.bubble_pal_api.dto.PostApiResponse;

/** internal 생성 + (선택) publish 응답. */
public record InternalPublishResponse(PostApiResponse generation, PublishResult publish) {}
