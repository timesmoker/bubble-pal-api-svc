package com.oinkvalley.bubble_pal_api.dto.engine;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.oinkvalley.bubble_pal_api.dto.CharacterPayload;
import com.oinkvalley.bubble_pal_api.dto.content.ReferenceContent;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record PostEngineRequest(
		String brief,
		ReferenceContent content,
		String notes,
		CharacterPayload character) {

	public PostEngineRequest(String brief, ReferenceContent content, String notes, CharacterPayload character) {
		this.brief = brief;
		this.content = content;
		this.notes = notes != null ? notes : "";
		this.character = character;
	}
}
