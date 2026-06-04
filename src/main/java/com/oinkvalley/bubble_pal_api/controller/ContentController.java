package com.oinkvalley.bubble_pal_api.controller;

import com.oinkvalley.bubble_pal_api.dto.PostApiRequest;
import com.oinkvalley.bubble_pal_api.dto.PostApiResponse;
import com.oinkvalley.bubble_pal_api.service.ContentService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

/** MVP: 게시글 생성만. */
@RestController
public class ContentController {

	private final ContentService contentService;

	public ContentController(ContentService contentService) {
		this.contentService = contentService;
	}

	@PostMapping("/post")
	public ResponseEntity<PostApiResponse> post(@RequestBody PostApiRequest body) {
		return ResponseEntity.ok(contentService.post(body));
	}
}
