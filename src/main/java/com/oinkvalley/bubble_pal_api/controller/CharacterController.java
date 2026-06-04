package com.oinkvalley.bubble_pal_api.controller;

import com.oinkvalley.bubble_pal_api.dto.CharacterPayload;
import com.oinkvalley.bubble_pal_api.dto.CharacterResponse;
import com.oinkvalley.bubble_pal_api.service.CharacterService;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/characters")
public class CharacterController {

	private final CharacterService characterService;

	public CharacterController(CharacterService characterService) {
		this.characterService = characterService;
	}

	@GetMapping("/{characterId}")
	public ResponseEntity<CharacterResponse> get(@PathVariable String characterId) {
		return ResponseEntity.ok(characterService.getCharacter(characterId));
	}

	/** {@link com.oinkvalley.bubble_pal_api.dto.CharacterPayload} (디버그). */
	@GetMapping("/{characterId}/engine-payload")
	public ResponseEntity<CharacterPayload> enginePayload(@PathVariable String characterId) {
		return ResponseEntity.ok(characterService.getEnginePayload(characterId));
	}

	@GetMapping
	public ResponseEntity<List<CharacterResponse>> list() {
		return ResponseEntity.ok(characterService.listAll());
	}
}
