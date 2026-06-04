package com.oinkvalley.bubble_pal_api.service;

import com.oinkvalley.bubble_pal_api.dto.CharacterPayload;
import com.oinkvalley.bubble_pal_api.dto.CharacterResponse;
import com.oinkvalley.bubble_pal_api.db.domain.Character;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

final class CharacterMapper {

	private CharacterMapper() {
	}

	static CharacterResponse toResponse(Character character) {
		return new CharacterResponse(
				character.getId(),
				character.getName(),
				List.copyOf(character.getCanonFacts()),
				character.getPersonaPrompt(),
				character.getStylePrompt(),
				character.getBoardAuthorUserId(),
				character.getCreatedAt(),
				character.getUpdatedAt());
	}

	static CharacterPayload toEnginePayload(Character character) {
		validateForEngine(character);
		return new CharacterPayload(
				character.getId(),
				character.getName(),
				List.copyOf(character.getCanonFacts()),
				character.getPersonaPrompt(),
				character.getStylePrompt() != null ? character.getStylePrompt() : "",
				null);
	}

	private static void validateForEngine(Character character) {
		String id = character.getId() != null ? character.getId() : "";
		if (character.getName() == null || character.getName().isBlank()) {
			throw invalidCharacterData(id, "name is required");
		}
		if (character.getCanonFacts() == null || character.getCanonFacts().isEmpty()) {
			throw invalidCharacterData(id, "canonFacts must not be empty");
		}
		if (character.getPersonaPrompt() == null || character.getPersonaPrompt().isBlank()) {
			throw invalidCharacterData(id, "personaPrompt is required");
		}
	}

	private static ResponseStatusException invalidCharacterData(String characterId, String reason) {
		return new ResponseStatusException(
				HttpStatus.BAD_REQUEST, "Invalid character data for " + characterId + ": " + reason);
	}
}
