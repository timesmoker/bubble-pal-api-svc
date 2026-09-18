package com.oinkvalley.bubble_pal_api.controller;

import com.oinkvalley.bubble_pal_api.dto.PostApiRequest;
import com.oinkvalley.bubble_pal_api.dto.PostApiResponse;
import com.oinkvalley.bubble_pal_api.service.ContentService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** MVP: AI 글 생성 ({@code POST /bubble-pal/generations}). board {@code POST /posts} 와 분리. */
@RestController
@RequestMapping("/bubble-pal")
public class ContentController {

	private final ContentService contentService;

	public ContentController(ContentService contentService) {
		this.contentService = contentService;
	}

	@PostMapping("/generations")
	public ResponseEntity<PostApiResponse> generate(@RequestBody PostApiRequest body) {
		return ResponseEntity.ok(contentService.post(body));
	}
}
