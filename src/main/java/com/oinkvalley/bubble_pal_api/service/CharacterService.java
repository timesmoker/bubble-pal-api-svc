package com.oinkvalley.bubble_pal_api.service;

import com.oinkvalley.bubble_pal_api.dto.CharacterPayload;
import com.oinkvalley.bubble_pal_api.dto.CharacterResponse;
import com.oinkvalley.bubble_pal_api.db.domain.Character;
import com.oinkvalley.bubble_pal_api.db.repository.CharacterRepository;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

/** Mongo `characters` 조회 · {@link com.oinkvalley.bubble_pal_api.dto.CharacterPayload} 조립. */
@Service
public class CharacterService {

	private final CharacterRepository characterRepository;

	public CharacterService(CharacterRepository characterRepository) {
		this.characterRepository = characterRepository;
	}

	public Character requireById(String characterId) {
		return characterRepository
				.findById(characterId)
				.orElseThrow(() -> new ResponseStatusException(
						HttpStatus.NOT_FOUND, "Character not found: " + characterId));
	}

	public CharacterResponse getCharacter(String characterId) {
		return CharacterMapper.toResponse(requireById(characterId));
	}

	/** 생성 HTTP 요청의 character 객체. */
	public CharacterPayload getEnginePayload(String characterId) {
		return CharacterMapper.toEnginePayload(requireById(characterId));
	}

	public List<CharacterResponse> listAll() {
		return characterRepository.findAllByOrderByNameAsc().stream()
				.map(CharacterMapper::toResponse)
				.toList();
	}
}
