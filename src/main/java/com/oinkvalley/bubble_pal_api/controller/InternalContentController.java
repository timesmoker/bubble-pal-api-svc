package com.oinkvalley.bubble_pal_api.controller;

import com.oinkvalley.bubble_pal_api.dto.internal.InternalPublishResponse;
import com.oinkvalley.bubble_pal_api.dto.internal.DailyPostForceRequest;
import com.oinkvalley.bubble_pal_api.dto.internal.PostFromLinkRequest;
import com.oinkvalley.bubble_pal_api.service.PublishService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** 내부 전용 — Cron·운영 스크립트. ingress 에 노출하지 않는다. */
@RestController
@RequestMapping("/internal")
public class InternalContentController {

	private final PublishService publishService;

	public InternalContentController(PublishService publishService) {
		this.publishService = publishService;
	}

	/** 매일 1회: {@code pickHotNews} + 기본 캐릭터·게시판(env). */
	@PostMapping("/cron/daily-post")
	public ResponseEntity<InternalPublishResponse> cronDailyPost() {
		return ResponseEntity.ok(publishService.cronDailyPost());
	}

	/** 테스트용: 캐릭터·게시판·작성자(userId) 를 강제로 넣어 즉시 실행. */
	@PostMapping("/cron/daily-post/force")
	public ResponseEntity<InternalPublishResponse> cronDailyPostForce(
			@RequestBody(required = false) DailyPostForceRequest body) {
		return ResponseEntity.ok(publishService.cronDailyPostForce(body));
	}

	/** sourceUrl 생성 + 선택 publish. */
	@PostMapping("/post-from-link")
	public ResponseEntity<InternalPublishResponse> postFromLink(@RequestBody PostFromLinkRequest body) {
		return ResponseEntity.ok(publishService.postFromLink(body));
	}
}
