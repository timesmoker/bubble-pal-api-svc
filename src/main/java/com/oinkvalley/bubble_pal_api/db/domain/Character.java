package com.oinkvalley.bubble_pal_api.db.domain;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import lombok.Getter;
import lombok.Setter;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;

/** Mongo `characters` — 필드 SOT: 이 클래스. */
@Document(collection = "characters")
@Getter
@Setter
public class Character {

	@Id
	private String id;

	private String name;

	@Field("canonFacts")
	private List<String> canonFacts = new ArrayList<>();

	@Field("personaPrompt")
	private String personaPrompt;

	@Field("stylePrompt")
	private String stylePrompt = "";

	/** internal 게시 시 작성자 userId. */
	@Field("boardAuthorUserId")
	private Long boardAuthorUserId;

	@Field("createdAt")
	private Instant createdAt;

	@Field("updatedAt")
	private Instant updatedAt;
}
