package com.oinkvalley.bubble_pal_api.db.repository;

import com.oinkvalley.bubble_pal_api.db.domain.Character;
import java.util.List;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface CharacterRepository extends MongoRepository<Character, String> {

	List<Character> findAllByOrderByNameAsc();
}
